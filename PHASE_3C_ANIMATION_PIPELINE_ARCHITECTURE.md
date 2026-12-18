# RANGER SAGA — PHASE 3C ANIMATION PIPELINE MODERNIZATION
## Batch 0: Architecture Audit, Memory Feasibility, Recommended Pipeline & Staged Migration Plan

**Document Status:** Batch 0 Authoritative Engineering Specification (Read-Only Audit + Architecture Design)
**Companion Art Standard:** `/RANGER_SAGA_ART_BIBLE.md` (`v2.7 Consolidated — Illustrated Animation Production Standard`)
**Scope Compliance:** Zero production Kotlin code, manifests, UI, VFX, or PNG/drawable assets were modified in Batch 0. Classic MMPR Green's approved master (`img_ranger_mmpr_green_option_b.png`) and all 1,856 `res/drawable-nodpi/` assets remain byte-for-byte unchanged.

---

## 1. Executive Summary & Core Production Decision

Ranger Saga is transitioning from procedurally warped / rig-constructed animation sheets to **individually illustrated 1990s arcade fighting-game poses and sequences** (Art Bible `v2.7`, Section 9) while preserving every approved Option B character master and all existing combat/VFX/presentation gameplay systems.

### Key Empirical Conclusions From This Audit
1. **The Existing Playback & State Architecture Is Largely Reusable, But Asset Loading & Memory Management Have Critical Scaling Defects:**
   - Core state taxonomies (`HdRangerAnimState`, `HdZordAnimState`, `HdMegazordAnimState`, `HdEnemyAnimState`), deterministic timing (`HdSpriteAnimController`), pivot/ground alignment (`HdPivotPoint`), and decoupled VFX hooks (`HdVfxCueType`, `PixelVfxEngine`) are solid and should be **retained or minimally extended**.
   - However, `HdSpriteAtlasStore` uses a **fixed 64 MB `LruCache`** (not scaled to device RAM), decodes PNGs **synchronously on the UI/draw thread** (`Hd2dBattleSpriteRenderer`, `Hd2dZordRenderer`, `CombatSpriteRenderer`, `LivingGraphicNovelSceneCanvas`), and competes against **5 other independent bitmap caches** totaling `128 MB` of fixed byte ceilings plus 2 unbounded-byte count caches (`OptionBPixelBuffer(180)`, `SpecOpsWeaponIconProcessor(32)`).
   - `CombatStageCanvas` preloads **5 sequences per combatant** into that `64 MB` cache (`12 combatants × 5 = 60 atlases ≈ 200–250 MB` in a 6v6 battle), causing **immediate self-eviction and cache thrashing before turn 1**, and `onDispose` only releases **enemy** packages—**never releasing allied Ranger or Zord atlases on battle exit**.
2. **Illustrated Sprite-Sheet Animation Is Memory-Feasible at 500+ Characters ONLY If Paired With Four Mandatory Architectural Upgrades:**
   - **Quality-driven arcade frame counts** (Art Bible `v2.7` Section 9.C: 6–12f idles, 8–16f attacks, 14–24f specials/combos) instead of padded 20–32f procedural quotas.
   - **Trimmed, tight-packed frame-rect atlases** (empirically eliminating `65.6%–69.7%` empty transparent pixels and cutting decoded RGBA8888 RAM by **24.9%–40.5% per sheet** with zero visual pixel loss).
   - **Strict on-demand async loading + active-combat-only working set + explicit full battle-exit eviction** (keeping active 6v6 decoded character RAM inside `~22–45 MB` regardless of whether the total roster has 100 or 500 characters).
   - **Lossless WebP storage + Android Play Asset Delivery (PAD)** to solve APK/AAB size scaling: `app/src/main/res/drawable-nodpi/` is **already `360.94 MB` on disk** (`293.90 MB` from 1,305 animation sheets), which **already exceeds Google Play's `200 MB` base AAB module limit** before adding a single new character.

---

## 2. Deliverable 2: Existing Animation Architecture Audit (A / B / C / D / E Classification)

Every animation, rendering, caching, manifest, presentation, VFX-bridge, and test component inspected in `app/src/main/java` and `app/src/test/java` is classified below using the strict five-category scale:

- **A** — Retain unchanged
- **B** — Retain with modifications
- **C** — Replace with a new implementation
- **D** — Deprecate after migration
- **E** — Requires further investigation (runtime profiling or product decision)

| Area | Component / File(s) | Class | Findings & Architectural Rationale |
| :--- | :--- | :---: | :--- |
| **1. Core Contracts & Playback** | `ui/hd2d/anim/HdSpriteAnimationCore.kt` (`HdEntityClass`, `HdRangerAnimState`, `HdZordAnimState`, `HdMegazordAnimState`, `HdEnemyAnimState`, `HdPivotPoint`, `HdSpriteAnimController`, `HdAnimFrameMeta`) | **B** | Strong entity separation, deterministic variable-`durationMs` playback, clean `looping`/`holdLastFrame`/`nextStateKey` semantics. **Modification needed:** extend `HdAtlasSheetMeta` + `HdAnimFrameMeta` with optional trimmed-frame `srcRect` + `trimOffsetX/Y` (backward-compatible with uniform `256×256` grids) and multi-page/packed-state atlas support; add explicit `ApprovalTier` (`PROTOTYPE` vs `ARTISTICALLY_APPROVED`). |
| **2. Atlas Cache & Decode Store** | `ui/hd2d/anim/HdSpriteAtlasStore.kt` | **C** | Hardcoded `64 MB` `LruCache<Int, ImageBitmap>`, synchronous `BitmapFactory.decodeResource` callable from UI `DrawScope`, no device-tier RAM scaling, no in-flight async deduplication, no pinned-active-set protection against thrashing, no multi-format/asset-pack source abstraction. **Replace** with a memory-tiered, async-decoding, lease-pinned `SpriteAtlasManager` backed by a unified app image-memory budget. |
| **3. Sprite Draw Pipeline** | `ui/hd2d/anim/HdSpriteAnimationRenderer.kt` (`drawHdAnimatedSpriteFrame`) | **B** | Clean nearest-neighbor (`FilterQuality.None`) sub-rect draw with `HdPivotPoint` ground alignment and horizontal flip. **Modification needed:** (1) support trimmed frame source rects & trim-offset placement alongside legacy uniform grid cells; (2) split out the ~500 lines of inline procedural Compose Canvas VFX (`drawHdSpriteVfxCue`, `drawControlledCueBloom` which allocates `Brush.radialGradient` per frame) into a separate file so sprite rendering stays lean. |
| **4. Combat State & Kinematics** | `ui/hd2d/anim/CharacterAnimationStateMachine.kt` | **A** | Clean 12-state combat lifecycle (`CharacterCombatAnimState`) and deterministic attack phase thresholds (`0.20 / 0.54 / 0.78`). Retain unchanged for state resolution and fallback/non-migrated entity kinematics; ensure migrated illustrated animations do not get double-shifted by procedural squash/tilt offsets. |
| **5. Registry & Manifest Wiring** | `ui/hd2d/anim/HdSpriteAnimationRegistry.kt` | **B** | Clean `resolveRangerPackage` / `resolveZordPackage` / `resolveEnemyPackage` / `resolveRangerDrawScale` contracts and `runtimeOverrides` drop-in seam. **Critical defect:** eagerly initializes all 99 non-enemy packages (`builtInPackages`) + applies `HdExistingRangerParitySheets` & `HdRangerChoreoHelper` transformations on static class init (`~119` packages, tens of thousands of frame metadata objects allocated at startup). **Modify** to lazy per-entity package resolution + data-driven manifest loading so scaling to 500+ characters does not bloat startup time or DEX/heap metadata. |
| **6. Pilot Manifest** | `ui/hd2d/anim/HdMmprGreenAndDragonzordFullBodyManifest.kt` | **B** | Clean Phase 3B separation of Classic Green, Metallic Green, and Dragonzord with direct 14-state ownership and `by lazy` construction. **Modify in later batches** to host Classic MMPR Green & Dragonzord illustrated PoC/production sequences (supporting trimmed rects + quality-driven frame counts) while keeping Metallic Green untouched until scheduled. |
| **7. Roster Manifests (Scale Risk)** | `HdMmprAndDinoSpritePackages.kt`, `HdThunderSpritePackages.kt`, `HdNinjaStormSpritePackages.kt`, `HdTurboSpritePackages.kt`, `HdInSpaceAndGalaxySpritePackages.kt`, `HdMysticSpaceSpdSpritePackages.kt`, `HdAlienZeoAndSpecialSpritePackages.kt`, `HdAlternateSuitSpritePackages.kt`, `HdMysticRedFullBodyManifest.kt`, `HdTimeForcePinkFullBodyManifest.kt`, `HdThundersaurusSpritePackage.kt`, `HdUniversalCanonicalBounds.kt` | **B -> D** | Hardcoded Kotlin boilerplate files holding 1,293 sheet definitions + static MD5 hashes. Retain untouched during early migration so non-migrated characters keep working identically; **transition** to compact external JSON/binary animation descriptors (or generated asset-pack manifests) as roster scales toward 250–500+ characters. |
| **8. Enemy/Boss Packing Pattern** | `ui/hd2d/anim/HdMachineMoonBaseEnemyPackages.kt` | **B** | **Valuable existing pattern:** packs all states of an enemy/boss into ONE shared `1536×1024` (`6 MB`) or `1536×1536` (`9 MB`) atlas (`12` files = `3.12 MB` disk covering `20` packages), avoiding per-state atlas explosion. **Modify** only when upgrading individual enemies/bosses to illustrated trimmed atlases. |
| **9. Parity & Generic Choreo Overlays** | `HdUniversalRangerSheetBuilder.kt`, `HdExistingRangerParitySheets.kt`, `HdRangerChoreoHelper.kt` | **D** | Auto-generates uniform `10–20f` grid layouts and overwrites per-frame timing/anchors/cues with 7 generic archetype formulas (`SWORDSMAN_SLASH`, etc.), plus synthesizes missing `BLOCK`/`COMBO`/`MODE_TRANSFORM` states by reusing other sheets. Incompatible with Art Bible `v2.7` character-specific illustrated choreography. **Keep untouched for non-migrated legacy characters; deprecate and remove per character as illustrated manifests replace them.** |
| **10. Battle Stage & Sprite Callers** | `combat/CombatStageCanvas.kt`, `combat/CombatSpriteRenderer.kt`, `ui/hd2d/Hd2dBattleSpriteRenderer.kt`, `ui/hd2d/Hd2dZordRenderer.kt`, `combat/VictoryPresentationCard.kt`, `ui/components/ExpeditionPixelSceneCanvas.kt` | **B** | **Four high-severity runtime defects found:** (1) `CombatStageCanvas` preloads `5 sequences × up to 12 units = 60 atlases` into a `64 MB` cache (guaranteed thrashing); (2) `DisposableEffect` releases `encounterEnemyHdPackages` only—**allied Rangers and Zords are never released on battle exit**; (3) all four sprite draw functions call `HdSpriteAtlasStore.loadAtlas(...)` **synchronously inside `DrawScope`** (main-thread frame drops on cache miss); (4) `Hd2dZordRenderer.kt` (`3,909` lines) mixes procedural legacy Zord vector drawing with HD sprite rendering. **Modify** to async prefetch + pinned active-state leases + non-blocking placeholder/idle-frame fallback during decode + full ally/enemy/Zord release on combat exit. |
| **11. Legacy Procedural & Static Fallback Pipelines** | `ui/hd2d/RangerAnimationSystem.kt` (`28×30` procedural sheets), `ui/hd2d/OptionBRangerChibiRenderer.kt`, `ui/hd2d/OptionBEnemyRenderer.kt`, `ui/hd2d/OptionBChoreographyRenderer.kt`, `ui/hd2d/OptionBPixelBuffer.kt` (`LruCache(180)`) | **D** | Legacy cutout/procedural `28×30` and single-PNG tweening systems. Retain untouched for non-migrated characters, Zords without sheets (e.g., Solar Streak / Mega Winger / Delta Squad), and emergency fallback; **deprecate** after illustrated migration covers all active entities. Note: `OptionBPixelBuffer` uses an unbounded-byte `LruCache(180)` that is **not cleared in `MainActivity.onTrimMemory`**. |
| **12. Static Master Artwork & Cache** | `ui/hd2d/ApprovedRangerArtworkRegistry.kt` (`ApprovedRangerBitmapStore` — `32 MB`), `ui/hd2d/SpecOpsWeaponIconProcessor.kt` (`LruCache(32)`) | **B** | `ApprovedRangerArtworkRegistry` is the authoritative master catalog (`img_ranger_*` etc. — **retain master assets unchanged**). However, `ApprovedRangerBitmapStore` (`32 MB` fixed) and `SpecOpsWeaponIconProcessor` (`32` count-based, never trimmed on `onTrimMemory`) run as isolated caches with synchronous `BitmapFactory.decodeResource`. **Modify** to join the unified memory coordinator and support downsampled thumbnail decoding (`inSampleSize`) for small roster cards/icons instead of decoding full `1024×1024` (`4 MB`) masters into small UI tiles. |
| **13. Living Graphic Novel Presentation** | `ui/presentation/PresentationAssetResolver.kt` (`PresentationResourceLease`), `ui/presentation/LivingGraphicNovelSceneCanvas.kt` | **B** | `PresentationResourceLease` is a **good ownership pattern** (tracks newly acquired atlas IDs and releases them on presentation end), though its miss-detection heuristic (`afterMisses > beforeMisses`) is racy under concurrent combat preloads, and `LivingGraphicNovelSceneCanvas.kt:367` still decodes synchronously in `DrawScope` (and line `262` calls raw `BitmapFactory.decodeResource` directly for backdrops). **Modify** to use the new reference-counted `SpriteAtlasManager` lease API. |
| **14. Combat VFX Pipeline Integration** | `combat/vfx/HdPixelVfxCanvasRenderer.kt`, `combat/vfx/CombatVfxEventBridge.kt` (`VfxSpriteSheetStore` — `16 MB`), `combat/vfx/pixel/PixelVfxAssetLibrary.kt` (`16 MB`) | **A (VFX) / B (Cache Coordination)** | **Retain VFX architecture & art unchanged** per Art Bible `v2.7` Section 9.F. Only coordinate their combined `32 MB` bitmap caches under the unified `MainActivity.onTrimMemory` / memory-tier manager (and ensure VFX anchor reading supports illustrated sequence anchors cleanly). |
| **15. App Lifecycle Memory Hooks** | `MainActivity.kt` (`onTrimMemory`) | **B** | Currently clears 4 caches only at `level >= TRIM_MEMORY_RUNNING_LOW`, ignoring `TRIM_MEMORY_RUNNING_MODERATE` and `TRIM_MEMORY_UI_HIDDEN`, and misses `OptionBPixelBuffer` and `SpecOpsWeaponIconProcessor`. Also `AndroidManifest.xml` sets `android:largeHeap="true"` (masking leaks rather than bounding footprint). **Modify** to tiered trim levels (`RUNNING_MODERATE` -> trim to 50%; `UI_HIDDEN` / `RUNNING_LOW` -> evict all non-pinned; `RUNNING_CRITICAL` -> hard clear all caches). |
| **16. Art Bible & Identity Registries** | `ui/hd2d/ArtBibleStandardRegistry.kt`, `ui/hd2d/anim/RangerAnimationIdentityStandards.kt` | **B** | Currently hardcode `ART_BIBLE_VERSION = "v2.6"`, `Phase3CFrameTargetSpec` (with rigid `24–32f` / `32–40f` targets), and mark `mmprGreenIdentitySpec.approvalChecklist.passesStrictApproval = true` (conflating technical presence with artistic approval!). **Modify in Batch 1/2** to reflect `v2.7` and strictly separate `technicalValidationPassed` from `artisticApprovalStatus` (`PROTOTYPE` / `PENDING_REVIEW` / `APPROVED`). |
| **17. Automated Tests & Guardrails** | `HdSpriteAnimationFrameworkTest.kt`, `Phase3BAnimationArchitectureTest.kt`, `Phase3CBatch1ClassicMmprGreenTest.kt`, `AllRangersAnimationParityTest.kt` | **B** | Currently hardcode exact `md5Hash` values, `256×256` uniform grid math, `MAX_CACHE_BYTES == 64 MB`, exact legacy frame counts (`300f` / `280f` / `212f`), and `passesStrictApproval == true`. **Modify alongside code migration batches** so tests enforce Gate 1 technical invariants (dimensions, alpha, anchors, memory ceilings, non-blocking decode, leak-free release) without blocking quality-driven illustrated frame counts or tight-packed atlases. |
| **18. Live Android Memory / GPU Profile** | Real Android device/emulator PSS, Native Heap, Skia/HWUI GPU upload memory, ARM decode latency | **E** | **Requires live Android profiling outside this headless container** (no ADB/emulator available here). See Section 5 for the exact profiling plan. |

---

## 3. Deliverable 3: Current Animation Memory & Storage Baseline

> **Measurement Discipline:** Every figure below is explicitly tagged:
> - **`[MEASURED]`** — Directly measured from files on disk in this workspace (`app/src/main/res/drawable-nodpi/` and Kotlin source constants).
> - **`[CALCULATED]`** — Arithmetically derived from `[MEASURED]` pixel dimensions (`width × height × 4` bytes for Android `Bitmap.Config.ARGB_8888`) or counts.
> - **`[ASSUMPTION]`** — Explicitly stated engineering assumption used only where live device telemetry is unavailable.

### 3.1 Complete `app/src/main/res/drawable-nodpi/` Inventory `[MEASURED]` / `[CALCULATED]`

| Asset Category | File Count `[MEASURED]` | On-Disk Size `[MEASURED]` | Share of Disk `[CALCULATED]` | Full Uncompressed RGBA8888 (`W×H×4`) `[CALCULATED]` |
| :--- | ---: | ---: | ---: | ---: |
| `hd_anim_*` — Base Rangers | 710 | 132.47 MB | 36.7% | 2,669.45 MB |
| `hd_anim_*` — Alternate Suits / Battlizers | 316 | 110.65 MB | 30.7% | 1,193.50 MB |
| `hd_anim_*` — Zords & Megazords | 267 | 47.66 MB | 13.2% | 851.89 MB |
| `hd_sheet_mmb_*` — Machine Moon Base Enemies/Bosses | 12 | 3.12 MB | 0.9% | 67.00 MB |
| **Subtotal: All Character/Zord/Enemy Animation Sheets** | **1,305** | **293.90 MB** | **81.4%** | **4,781.84 MB (4.67 GB)** |
| `img_ranger_*` / `img_suit_*` Static Masters (`1024×1024`) | 76 | 20.73 MB | 5.7% | 304.00 MB |
| `img_zord_*` / `img_megazord_*` Static Masters | 68 | 14.42 MB | 4.0% | 269.00 MB |
| `img_enemy_*` / `img_boss_*` Static Masters | 69 | 14.57 MB | 4.0% | 270.00 MB |
| `img_weapon_*` / `img_helmet_*` Static Masters | 142 | 3.44 MB | 1.0% | 88.75 MB |
| `vfx_*` Combat VFX Sheets | 149 | 1.55 MB | 0.4% | 94.30 MB |
| Other Drawables (Backgrounds, Environments, UI — excl. 12 MMB sheets) | 47 | 12.32 MB | 3.4% | 29.00 MB |
| **GRAND TOTAL (`drawable-nodpi/`)** | **1,856** | **360.94 MB (378,474,096 B)** | **100.0%** | **5,836.90 MB (5.70 GB)** |

**Registered Entity Counts in `HdSpriteAnimationRegistry` `[MEASURED]`:**
- **119 total packages:** 53 Base Rangers + 24 Alternate Suits/Variants + 22 Zords/Megazords + 20 Machine Moon Base Enemies/Bosses (sharing 12 `hd_sheet_mmb_*` atlases).

### 3.2 PNG Format & Encoding Breakdown `[MEASURED]`
- Across all `1,856` `drawable-nodpi/` files:
  - **1,533 files** are 8-bit indexed palette PNG (`bit_depth=8, color_type=3`), **40** are 4-bit indexed (`color_type=3`), **27** are 2-bit indexed (`color_type=3`).
  - **217 files** are 32-bit truecolor RGBA PNG (`bit_depth=8, color_type=6`).
- **Critical storage skew inside `hd_anim_*` `[MEASURED]`:**
  - `ranger_alt_suit`: `120` RGBA32 sheets consume **73.28 MB** (`610.7 KB/sheet` avg), whereas `196` PNG8 sheets consume only **37.37 MB** (`190.7 KB/sheet` avg — **3.2× smaller**).
  - `zord_megazord`: `40` RGBA32 sheets consume **20.82 MB** (`520.5 KB/sheet` avg), whereas `227` PNG8 sheets consume only **26.84 MB** (`118.2 KB/sheet` avg — **4.4× smaller**).
  - `ranger_base`: `22` RGBA32 sheets consume **12.48 MB** (`567.3 KB/sheet` avg), whereas `688` PNG8 sheets consume **120.00 MB** (`174.4 KB/sheet` avg — **3.3× smaller**).
- **Critical RAM fact:** Regardless of whether a PNG is indexed PNG8 or truecolor RGBA32 on disk, `HdSpriteAtlasStore` decodes with `Bitmap.Config.ARGB_8888`, expanding **every pixel to 4 bytes in native RAM**.

### 3.3 Sprite-Sheet Dimensions & Per-Entity Footprints `[MEASURED]` / `[CALCULATED]`

| Atlas Dimensions `[MEASURED]` | Sheet Count (`hd_anim_*`) `[MEASURED]` | Avg Disk Size `[MEASURED]` | Decoded RGBA8888 / Sheet `[CALCULATED]` |
| :--- | ---: | ---: | ---: |
| `1024×1024` (16 cells) | 586 | 262.3 KB | **4.00 MB** |
| `1024×768` (12 cells) | 339 | 188.9 KB | **3.00 MB** |
| `1024×512` (8 cells) | 121 | 106.1 KB | **2.00 MB** |
| `1280×512` (10 cells) | 95 | 126.3 KB | **2.50 MB** |
| `1280×1024` (20 cells) | 54 | 407.8 KB | **5.00 MB** |
| `1536×768` (18 cells) | 30 | 265.7 KB | **4.50 MB** |
| `1024×1536` (24 cells) | 30 | 335.3 KB | **6.00 MB** |
| `1536×1024` (24 cells) | 15 | 351.6 KB | **6.00 MB** |
| `2048×1024` (32 cells) | 8 | 545.8 KB | **8.00 MB** |
| `1728×1728` (large) | 6 | 232.8 KB | **11.39 MB** |
| `1536×1536` (36 cells / giant) | 2 | 493.3 KB | **9.00 MB** |
| `2048×1280` (40 cells) | 2 | 622.1 KB | **10.00 MB** |
| `2048×1536` (48 cells) | 1 | 838.4 KB | **12.00 MB** |

| Representative Entity `[MEASURED]` | Sheets `[MEASURED]` | On-Disk Total `[MEASURED]` | All-Sheets RGBA8888 `[CALCULATED]` | Min / Max Single Sheet RAM `[CALCULATED]` |
| :--- | ---: | ---: | ---: | ---: |
| **MMPR Green Classic** *(incl. unapproved Batch 1 prototypes)* | 15 | 5.03 MB | **83.00 MB** | 3.00 MB / 8.00 MB |
| **MMPR Green Metallic** | 13 | 3.60 MB | **62.00 MB** | 3.00 MB / 8.00 MB |
| **Dragonzord** | 10 | 3.49 MB | **53.00 MB** | 4.00 MB / 8.00 MB |
| **Mystic Red Base** | 14 | 5.02 MB | **88.50 MB** | 4.00 MB / 12.00 MB |
| **MMPR Red Base** | 14 | 2.83 MB | **52.00 MB** | 3.00 MB / 5.00 MB |
| **S.P.D. Red Base** | 13 | 2.58 MB | **46.00 MB** | 2.00 MB / 6.00 MB |
| **Machine Moon Base Enemy/Boss (avg, single packed sheet)** | 1 | 0.26 MB | **5.58 MB** | 2.00 MB / 9.00 MB |

### 3.4 Measured Wasted Transparent Pixels & Compression Experiments (Read-Only in `/tmp`) `[MEASURED]` / `[CALCULATED]`

Eight representative production files were analyzed pixel-by-pixel via Java `BufferedImage` and tested against **lossless WebP** (`convert -define webp:lossless=true -define webp:method=6`, 100% bit-exact pixel preservation, natively supported on Android API 18+, whereas Ranger Saga targets `minSdk = 24`):

| File `[MEASURED]` | Dims (Cells) `[MEASURED]` | Current PNG `[MEASURED]` | Lossless WebP `[MEASURED]` | Disk Savings `[CALCULATED]` | Empty `alpha=0` Pixels `[MEASURED]` | Raw Grid RAM `[CALCULATED]` | Tight-Packed Trimmed RAM (`+2px pad, +12% pack`) `[CALCULATED]` | RAM Savings `[CALCULATED]` |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| `hd_anim_mmpr_green_battle_idle` | `1280×1024` (20) | 312.9 KB | 275.0 KB | **-12.1%** | **66.7%** | 5.00 MB | 3.49 MB | **-30.2%** |
| `hd_anim_mmpr_green_basic_attack` | `1280×1024` (20) | 281.8 KB | 249.1 KB | **-11.6%** | **67.6%** | 5.00 MB | 3.15 MB | **-36.9%** |
| `hd_anim_mmpr_green_weapon_attack` | `1536×1024` (24) | 334.9 KB | 314.5 KB | **-6.1%** | **69.1%** | 6.00 MB | 3.68 MB | **-38.6%** |
| `hd_anim_mmpr_green_combo_sequence` *(RGBA32)* | `2048×1024` (32) | 663.4 KB | 350.7 KB | **-47.1%** | **66.0%** | 8.00 MB | 5.38 MB | **-32.7%** |
| `hd_anim_mmpr_green_mode_transform` *(RGBA32)* | `2048×1024` (32) | 649.7 KB | 358.5 KB | **-44.8%** | **65.6%** | 8.00 MB | 5.37 MB | **-32.8%** |
| `hd_anim_mmpr_green_defeat` *(RGBA32)* | `1280×1024` (20) | 373.8 KB | 208.4 KB | **-44.2%** | **69.7%** | 5.00 MB | 2.97 MB | **-40.5%** |
| `hd_anim_zord_dragonzord_battle_stance` | `1024×1024` (16) | 309.1 KB | — | — | **66.0%** | 4.00 MB | 2.97 MB | **-25.7%** |
| `hd_anim_zord_dragonzord_special_attack` | `2048×1024` (32) | 511.7 KB | 477.6 KB | **-6.7%** | **66.1%** | 8.00 MB | 6.01 MB | **-24.9%** |
| `img_ranger_mmpr_green_option_b` *(Master)* | `1024×1024` (1) | 131.1 KB | 107.0 KB | **-18.4%** | **54.1%** | 4.00 MB | — | — |

### 3.5 Competing In-Memory Image Caches in Current Codebase `[MEASURED]`

| Cache Owner | Current Limit `[MEASURED]` | Cleared in `MainActivity.onTrimMemory`? `[MEASURED]` | Sync Decode in UI `DrawScope`? `[MEASURED]` |
| :--- | :--- | :---: | :---: |
| `HdSpriteAtlasStore` | `64 MB` fixed | Only at `>= RUNNING_LOW` | **Yes (critical)** |
| `ApprovedRangerBitmapStore` | `32 MB` fixed | Only at `>= RUNNING_LOW` | **Yes** |
| `PixelVfxAssetLibrary` | `16 MB` fixed | Only at `>= RUNNING_LOW` | Yes |
| `VfxSpriteSheetStore` | `16 MB` fixed | Only at `>= RUNNING_LOW` | Yes |
| `OptionBPixelBuffer` | `180` entries (unbounded bytes!) | **No** | Yes |
| `SpecOpsWeaponIconProcessor` | `32` entries (unbounded bytes!) | **No** | No (background) |
| **Combined Ceiling** | **`128 MB` fixed + 2 unbounded count caches** | Partial, all-or-nothing only | Main-thread stalls |

*Note on APK build artifact `[MEASURED]`:* No pre-built `app-debug.apk` currently resides in `app/build/outputs/` after the prior container restart (and per Batch 0 guardrails no unnecessary build was launched); however, because `res/drawable-nodpi/` alone is **`360.94 MB` `[MEASURED]`** and `app/build.gradle.kts` sets `isCrunchPngs = false` (PNGs are stored uncompressed/re-compressed minimally inside APKs/AABs), the resource payload alone is already **1.80× Google Play's 200 MB base AAB module limit**.

---

## 4. Deliverable 4: Illustrated-Animation Memory Feasibility Assessment

### 4.1 Critical Distinction: Total Roster Storage vs. Active Runtime RAM
A common fallacy is conflating **total roster size** (500 characters on disk / CDN) with **runtime RAM**. In a turn-based portrait RPG like Ranger Saga, **at most 12 entities (6v6)** exist on the battle stage simultaneously—and at any instant only **1–2 entities are executing active attack/reaction sequences** while the remaining 10–11 entities loop `BATTLE_IDLE` / `ALERT_READY`.
- **Total Roster Size drives Storage / Packaging / Delivery** (APK/AAB + Play Asset Delivery packs).
- **Simultaneous Combatants × Active Sequence Residency drives Runtime RAM & GPU Texture Memory.**

### 4.2 Realistic Runtime Scenario Modeling (Current Pipeline vs. Modernized Illustrated Pipeline)

Below we model all **6 required gameplay scenarios** comparing:
- **Current Pipeline `[MEASURED]`/`[CALCULATED]`:** Uniform `256×256` grids, inflated `16–32f` counts (`3.0–8.0 MB/sheet`), `CombatStageCanvas` 5-key preload per combatant (`60` sheets in 6v6), enemy-only exit release.
- **Modernized Illustrated Pipeline `[CALCULATED]` + `[ASSUMPTION]`:** Art Bible `v2.7` quality-driven frame counts (e.g., `8f` Battle Idle, `12f` Attacks, `16f` Specials/Combos, `6f` Hit/Block), tight-packed trimmed atlases (`~0.165 MB/frame` RGBA8888 `[CALCULATED]` from measured `200×220` bbox + 12% pack overhead), strict active-state residency (`BATTLE_IDLE` pinned for active combatants + on-demand attack/hit sheets decoded asynchronously off main thread and LRU-evicted after use).

| # | Gameplay Scenario | Current Pipeline Decoded Working Set `[CALCULATED]` | Current Pipeline Behavior Against 64 MB Cache | Modernized Illustrated Pipeline Decoded Working Set `[CALCULATED]` | Modernized Pipeline Behavior |
| :-: | :--- | :--- | :--- | :--- | :--- |
| **1** | **Single Ranger in battle** (e.g., Classic MMPR Green vs. 1 enemy) | Preloads 5 Ranger sheets (`~25 MB`) + 1 enemy sheet (`6 MB`) = **`31.0 MB`** (plus up to `8 MB` on Combo/Transform miss -> **`39.0 MB`**) | Fits in 64 MB, but Combo/Transform/Ultimate still stall main thread on cache miss. | 1 pinned Ranger idle (`1.3 MB`) + 1 enemy packed idle/core (`2.5 MB`) + 1–2 active move sheets (`2.0–3.0 MB`) = **`5.8–6.8 MB`** | Trivial footprint; zero stalls; instant transition. |
| **2** | **Full 6v6 battle** (6 Rangers vs. 6 Rangers/Enemies) | `CombatStageCanvas` preloads `12 × 5 = 60` sheets: `6 Rangers × 5 × ~4.2 MB (126 MB)` + `6 enemies/Rangers × ~6–21 MB` = **`162–252 MB`** demanded immediately! | **SEVERE FAILURE:** Exceeds 64 MB by **2.5×–4.0×**; cache thrashes during preload itself, then **synchronously re-decodes PNGs on UI thread** during combat turns. | 12 pinned combat idles (`12 × 1.3–1.8 MB = 15.6–21.6 MB`) + 2–4 active attacker/target action sheets (`4.0–9.0 MB`) + next-turn prefetch (`2.0–4.0 MB`) = **`21.6–34.6 MB`** | Fits comfortably inside even a **36–48 MB low-RAM tier** with zero thrashing! |
| **3** | **Multiple simultaneous animations** (AoE / Assist / Combo + 4 targets in `HIT_REACTION` + VFX) | 12 idles (`~40 MB`) + 1 Combo (`8 MB`) + 1–2 Assists (`10 MB`) + 4 Hit sheets (`12 MB`) + VFX (`16–32 MB`) = **`86–102 MB`** | Exceeds `64 MB` sprite cache -> mid-combo evictions of idle sheets -> hitch when combo ends and units return to `BATTLE_IDLE`. | 12 pinned idles (`~18 MB`) + 1 Combo (`2.8 MB`) + 2 Assists (`4.0 MB`) + 4 Hit sheets (`4 × 1.0 MB = 4.0 MB`) = **`28.8 MB`** sprite RAM (+ `16 MB` VFX budget = **`44.8 MB`** total) | Smooth 60 FPS; idles are **pinned** so they are never evicted by one-shot attacks. |
| **4** | **Multi-Zord / Megazord encounters** (e.g., 3 Zords vs. Giant Boss + Megazord swap) | 3 Zords × 5 preloaded sheets (`~60 MB`) + Giant King Mondo (`9 MB`) + Megazord swap (`~20 MB`) = **`89 MB`** | Evicts earlier Zord stances during Megazord transition; Giant `9–12 MB` sheets cause noticeable main-thread decode hitch. | 3 Zord/Megazord pinned stances (`3 × 2.0 MB = 6.0 MB`) + Giant Boss core (`4.5 MB`) + 2 active Zord/Giant special sheets (`6.0 MB`) = **`16.5–22.0 MB`** | Clean fit; Zord stances stay pinned while heavy finishers stream on demand. |
| **5** | **Repeated character / animation switching** (Roster, Codex, Battle Tower Blades, Mode Change previews) | Switching through 20 Rangers decodes `20 × 4 MB` (`80 MB`) static masters in `ApprovedRangerBitmapStore` (`32 MB` cap) + `20 × 3–5 MB` (`80 MB`) idles in `HdSpriteAtlasStore` (`64 MB` cap). | Constant churn; roster preview still decodes full `1024×1024` (`4 MB`) masters even for small thumbnails; old battle Ranger atlases remain pinned in LRU forever. | Roster thumbnails use `inSampleSize = 2/4` (`0.25–1.0 MB` each); preview screen binds a scoped `AssetLease` that releases non-active character sheets on swipe/exit -> steady **`8–16 MB`**. | Bounded peak regardless of how many characters the user inspects. |
| **6** | **Extended gameplay with repeated battles** (10+ floors of Battle Tower / Grid Dungeon run) | **Memory retention bug confirmed in `CombatStageCanvas.kt:250`:** enemy packages are released on `onDispose`, but allied Rangers, Zords, and swapped Mode Change forms stay in `HdSpriteAtlasStore` (`64 MB`) and `ApprovedRangerBitmapStore` (`32 MB`) + `OptionBPixelBuffer` (`180` unbounded entries) indefinitely until `TRIM_MEMORY_RUNNING_LOW`. | Cache stays pinned near `100%` (`~128+ MB` combined) across the entire session, elevating native allocator fragmentation and Android LMK (Low Memory Killer) background termination risk. | Scoped `CombatAssetSession` explicitly unpins & releases **all** non-party battle assets on battle exit, trims idle cache to party-only (`~8–12 MB`), and honors tiered `onTrimMemory`. | Flat sawtooth memory profile across 100+ consecutive battles. |

### 4.3 Long-Term Roster Scaling Projections (100 / 250 / 500+ Entities) `[CALCULATED]` / `[ASSUMPTION]`

**Assumptions stated explicitly `[ASSUMPTION]`:**
- Average migrated illustrated entity has `12` combat/presentation states averaging `~12` frames each (`~144` illustrated frames per entity, vs. `260–300` frames in current procedural pilots).
- Measured lossless WebP size for tight-packed illustrated frames: `~14–22 KB/frame` (`[CALCULATED]` from measured lossless WebP `~11–18 KB/frame` on current 256×256 cells, accounting for higher illustrated detail balanced by tight-trimming).
- Per-entity storage `[CALCULATED]`: `~2.2–3.0 MB` (tight-packed lossless WebP) vs. `~3.8–5.0 MB` (current uniform PNG).

| Roster Scale | Current Uniform PNG Storage `[CALCULATED]` | Tight-Packed Lossless WebP Storage `[CALCULATED]` | Active 6v6 Runtime Sprite RAM (Modernized) `[CALCULATED]` | Packaging / Delivery Verdict |
| :--- | ---: | ---: | ---: | :--- |
| **Current (~119 packages)** | **293.90 MB** `[MEASURED]` *(+67 MB non-anim = 360.9 MB)* | **~160–210 MB** *(estimated migration)* | **22–35 MB** | Already exceeds `200 MB` Google Play base AAB limit -> **Play Asset Delivery required.** |
| **150 Entities** | ~570–750 MB | ~330–450 MB | **22–35 MB** *(constant!)* | Base AAB `<120 MB` (core UI + starter teams) + on-demand / fast-follow PAD packs. |
| **250 Entities** | ~950–1,250 MB | ~550–750 MB | **22–35 MB** *(constant!)* | Season/Team PAD packs (`install-time` starter + `on-demand` by season/dungeon). |
| **500 Entities** | ~1,900–2,500 MB | ~1,100–1,500 MB | **22–35 MB** *(constant!)* | Feasible **only** with Play Asset Delivery / CDN on-demand packs + local disk LRU cache (e.g., `500 MB` cap). |

### 4.4 Honest Architecture Comparison: Illustrated Frame Atlases vs. Skeletal Rigs vs. Per-Frame Streaming

| Dimension | Tight-Packed Illustrated Atlases *(Recommended)* | Runtime Skeletal / Cutout Rigs (Spine / DragonBones / Custom) | Individual Per-Frame PNG/WebP Streaming |
| :--- | :--- | :--- | :--- |
| **1990s Arcade Visual Quality** | **Highest.** True CPS-2 / Neo Geo foreshortening, crisp `2px` pixel outlines, smear frames, redrawing helmets/hands/weapons per pose. | **Fails Art Bible `v2.7`.** Rotated/sheared pixel parts cause pixel-staircase distortion, detached joints, flat "paper-doll" motion, and broken 4-tone cel lighting. | Same visual quality as packed atlases. |
| **Active 6v6 Runtime RAM** | **`~22–35 MB`** (pinned idles + on-demand action atlases, tight-packed). | **`~15–25 MB`** (still requires high-res RGBA body/weapon/cape part atlases per character + mesh vertex buffers + bone hierarchy state — **NOT zero-RAM**, only ~30–40% smaller than tight-packed illustrated!). | **`~8–14 MB`** if decoding only current + next 2 frames, **BUT** causes severe continuous CPU/IO decode thrashing every 50–80 ms. |
| **CPU & Frame Pacing (60 FPS)** | **Lowest draw cost:** 1 GPU texture bind + 1 `drawImage` sub-rect call per character; async decode happens once per turn/action. | Moderate CPU skinning/matrix math per bone × 12 units + heavy pixel overdraw from layered overlapping limbs. | **Unacceptable:** 12 characters × 12–20 FPS = 144–240 image decodes/sec -> battery drain, GC churn, frame drops. |
| **Storage at 500 Characters** | `~1.1–1.5 GB` lossless WebP (solved cleanly via Play Asset Delivery packs). | `~250–400 MB` (smallest storage, but unusable for finished 1990s pixel art). | `~1.4–1.8 GB` (worse compression than packed sheets because shared palettes/headers duplicate across every frame). |
| **Engineering Risk** | **Low.** Extends existing `HdSpriteAnimController` + `drawHdAnimatedSpriteFrame` directly. | **Very High.** Requires new rigging tool, runtime mesh renderer, art-pipeline rewrite, and still violates Art Bible `v2.7` artistic goals. | **High.** Decode latency spikes and Android `AssetManager`/zip entry overhead across 70,000+ individual files. |

**Verdict:** **Tight-packed illustrated sequence/state-group atlases (stored as lossless WebP, loaded asynchronously on demand)** are conclusively the right architecture for Ranger Saga. Skeletal rigs save far less active RAM than intuition suggests while destroying the exact 1990s arcade pixel-art aesthetic Ranger Saga is built on.

---

## 5. Deliverable 5: Proposed Memory Budgets & Measurement Methodology

> **Important Distinction:** Section 3 contains **`[MEASURED]`** workspace baseline values. The tables below are **PROPOSED TARGET BUDGETS** (`[PROPOSED TARGET]`) to be enforced in code during Batch 2 and validated on physical Android hardware / emulators once available.

### 5.1 Proposed Unified Device-Tier Image Memory Budgets `[PROPOSED TARGET]`

Instead of `128 MB` of hardcoded competing caches + `largeHeap="true"`, Ranger Saga should derive its cache ceilings at startup from `ActivityManager.getMemoryClass()` / `isLowRamDevice`:

| Device Tier | Android Heuristic | Character Sprite Atlas Cache (`SpriteAtlasManager`) | Static Master / UI Cache (`ApprovedRangerBitmapStore`) | Combined VFX Cache (`PixelVfx` + `VfxSheets`) | **Total App Bitmap Cache Ceiling** |
| :--- | :--- | ---: | ---: | ---: | ---: |
| **Tier 1 — Low-RAM** (2–3 GB devices) | `isLowRamDevice` or `memoryClass <= 192 MB` | **36 MB** | **12 MB** *(downsampled thumbnails)* | **12 MB** | **60 MB** |
| **Tier 2 — Standard** (4–6 GB devices) | `memoryClass 193–384 MB` | **56 MB** | **20 MB** | **16 MB** | **92 MB** |
| **Tier 3 — High-RAM** (8+ GB devices) | `memoryClass > 384 MB` | **80 MB** | **28 MB** | **24 MB** | **132 MB** |

**Per-Asset Guardrails `[PROPOSED TARGET]`:**
- Max decoded RGBA8888 size for a single Ranger illustrated sequence atlas: **`<= 4.0 MB`** (target `1.2–2.8 MB` trimmed).
- Max decoded RGBA8888 size for a single Zord / Giant Boss illustrated sequence atlas: **`<= 6.0 MB`** (target `2.0–4.5 MB` trimmed).
- Max active 6v6 pinned combat-idle baseline (all 12 units): **`<= 24.0 MB`** (leaves `>= 12 MB` headroom even on Tier 1 Low-RAM for active attacks, reactions, and next-turn prefetch).
- `OptionBPixelBuffer` and `SpecOpsWeaponIconProcessor`: convert from count-based to **byte-bounded** (`<= 4 MB` each) and register with the central trim coordinator.

### 5.2 What CANNOT Be Measured in This Headless Environment (Honest Disclosure)

Because this cloud container has **no Android Emulator, no physical ARM GPU, and no ADB**, the following critical runtime metrics **cannot be measured today** and MUST NOT be fabricated:
1. **Android Process PSS / RSS / Private Dirty Memory** (actual Linux kernel page accounting across Dalvik/ART heap + Native heap + Graphics).
2. **GPU / Skia / HWUI Texture Upload Duplication:** On Android 8+ (`HardwareBitmap` vs software `ARGB_8888` `Bitmap`), a Compose `ImageBitmap` created via `BitmapFactory` (software `ARGB_8888`) can occupy **both** CPU native heap AND an uploaded GPU texture copy (`2×` memory for active textures) unless `Bitmap.Config.HARDWARE` is used safely with Compose `drawImage`.
3. **Real ARM Device Decode Latency (ms per atlas):** Container x86 JVM `ImageIO` timings (`9–292 ms` measured above) do **not** reflect Android's native `libpng`/`libwebp` + `ImageDecoder` on mid/low-end ARM SoCs.
4. **Main-Thread Frame Jank (`JankyFrames %`, P95/P99 frame times)** during 6v6 combat turn transitions, Mode Changes, and Zord summons.
5. **Native Allocator Fragmentation & GC Pressure** over 30–60 minute sessions / 50+ consecutive Battle Tower floors.

### 5.3 Future Android Device Profiling & Verification Methodology
Once a real Android device or local emulator is attached, run the following exact verification protocol before approving Batch 2 (Loader Upgrade) and before any roster-wide rollout:
1. **Memory Snapshots (`dumpsys meminfo`):**
   - Run `adb shell dumpsys meminfo com.aistudio.rangersaga.kxmpzq` at 6 checkpoints: (a) Cold Title Screen, (b) Roster scrolling 30 Rangers, (c) Single Ranger Battle start/mid/end, (d) 6v6 Battle start/AoE peak/end, (e) Multi-Zord + Megazord Boss peak, (f) After 10 consecutive battles + returning to Hub.
   - Record **Java Heap**, **Native Heap**, **Graphics**, **Total PSS**, and verify **Graphics + Native Heap returns within `±5 MB` of pre-battle baseline** within 5 seconds of combat exit.
2. **Android Studio Memory Profiler & Perfetto Trace:**
   - Capture allocation + `Choreographer#doFrame` trace during 6v6 turn transitions and Mode Changes; assert **zero `BitmapFactory.decode*` / `ImageDecoder.decodeBitmap` calls on the main thread** and **P99 frame time `< 16.6 ms`** (60 FPS).
3. **Hardware Bitmap (`Bitmap.Config.HARDWARE`) A/B Benchmark:**
   - Test decoding immutable animation atlases with `inPreferredConfig = Bitmap.Config.HARDWARE` (API 26+) vs `ARGB_8888` to verify whether Compose `Canvas.drawImage(..., FilterQuality.None)` eliminates CPU+GPU duplicate copies without visual artifacts or Robolectric breakage.
4. **Automated JVM/Robolectric Memory Accounting Guardrails (Runnable in CI):**
   - Add deterministic tests asserting `SpriteAtlasManager` resident bytes never exceed tier budget during simulated 6v6 + 20-battle loops, pinned idle atlases are never evicted by one-shot attack loads, and `endCombatSession()` drops active battle ref-counts to `0`.

---

## 6. Deliverable 6: Recommended Rendering & Asset-Loading Architecture

### 6.1 Core Architectural Principles
1. **On-Demand, Combat-Scoped Loading — Never Preload Whole Characters:**
   - Entering a battle pins **ONLY** each combatant's combat-idle atlas (`BATTLE_IDLE` / `BATTLE_STANCE` / `ALERT_READY`) — `12` small tight-packed idle atlases (`~16–22 MB` total in 6v6), NOT `5` sequences per unit (`60` atlases).
   - Attack, special, ultimate, combo, hit, block, transform, victory, and defeat atlases load **on demand** (with smart 1-turn lookahead when the active turn unit is selected or an ability button is hovered/queued).
2. **Zero Main-Thread Decoding (Strict Async Decode + In-Flight Deduplication):**
   - `DrawScope` renderers (`Hd2dBattleSpriteRenderer`, `Hd2dZordRenderer`, `CombatSpriteRenderer`, `LivingGraphicNovelSceneCanvas`) must call **non-blocking `getIfResident(atlasKey)` ONLY**.
   - On a cache miss, enqueue a deduplicated background decode (`Dispatchers.IO.limitedParallelism(2)` to avoid CPU contention with render threads), while rendering the combatant's **already-pinned `BATTLE_IDLE` frame** (or static fallback) for the 1–2 frames until ready — **zero UI thread stalls, zero blank flashes, zero duplicate decodes**.
3. **Two-Zone Memory Cache (`Pinned Active Set` + `Bounded LRU`):**
   - **Zone A — Pinned Leases (`CombatAssetSession` / `PresentationAssetSession`):** Reference-counted leases held by active combat/presentation screens. Pinned combat-idle atlases **cannot be evicted** by transient attack/AoE spikes (eliminating mid-battle idle thrashing).
   - **Zone B — Transient Action LRU:** Holds recently played attack/hit/special/victory atlases within `totalBudget - pinnedBytes`. Automatically evicts least-recently-used one-shot sequences cleanly.
   - **Transition Spike Protection (Mode Change / Wave Swap):** During a Mode Change (`Classic -> Metallic`) or Wave Transition, decode the incoming idle atlas asynchronously first, swap the active lease pointer atomically, and **immediately unpin/evict the outgoing form's atlases** so old and new forms never accumulate across waves.
4. **Explicit Lifecycle Cleanup:**
   - `CombatStageCanvas` creates a `CombatAssetSession` covering **ALL** combatants (**allies, Zords, Megazords, AND enemies/bosses**). `DisposableEffect.onDispose` releases the entire session (optionally keeping only the player's 1–3 hub/party preview idles if returning to Hub).
   - `MainActivity.onTrimMemory(level)` routes through a central `AppImageMemoryCoordinator` governing all 6 bitmap caches (`SpriteAtlasManager`, `ApprovedRangerBitmapStore`, `PixelVfxAssetLibrary`, `VfxSpriteSheetStore`, `OptionBPixelBuffer`, `SpecOpsWeaponIconProcessor`) with graduated eviction (`RUNNING_MODERATE` -> 50% trim; `UI_HIDDEN` / `RUNNING_LOW` -> evict all non-pinned; `RUNNING_CRITICAL` -> hard clear).
5. **Tight-Packed Trimmed Frame-Rect Atlases (Backward-Compatible Renderer):**
   - Extend `HdAnimFrameMeta` with optional `trimRect: HdFrameRect?` (`srcX, srcY, srcW, srcH, offsetX, offsetY, logicalW, logicalH`).
   - When `trimRect == null`, `drawHdAnimatedSpriteFrame` uses existing uniform grid math (`col = idx % cols`, `row = idx / cols`) — **100% backward compatible with all 1,305 existing sheets!**
   - When `trimRect != null`, `drawHdAnimatedSpriteFrame` draws the tight source rect offset cleanly into the logical `256×256` pivot space — saving **25%–40% decoded RAM** with zero pixel difference and identical `HdPivotPoint` ground alignment.
   - **Atlas Grouping Recommendation:** Pack **per-sequence** (or pair lightweight short reactions like `HIT_REACTION + BLOCK_REACTION` into one `~1.8 MB` sheet, and `STANDARD_IDLE + BATTLE_IDLE` into one `~2.2 MB` sheet) rather than monolithic per-character mega-atlases (which would force 40+ MB residency just to idle) and rather than individual per-frame files (which hurt compression and decode scheduling).
6. **Asset Format, Storage & Delivery Scaling:**
   - **Format:** Convert new/migrated illustrated atlases to **Lossless WebP** (`-lossless`, `alpha=0` clean, supported natively on `minSdk 24`). Saves **44–47%** vs RGBA32 PNG and **6–18%** vs already-indexed PNG8 with **zero visual degradation**. (For legacy PNG8 sheets left untouched during migration, keep as-is until replaced.)
   - **Delivery Scaling (Play Asset Delivery):** Move character animation packs out of the monolithic `res/drawable-nodpi/` base module into **Play Asset Delivery (PAD)** packs grouped by Season / Team / Dungeon (`install-time` pack for starter Rangers + core UI; `fast-follow` / `on-demand` packs for additional seasons & dungeons) loaded via a clean `AtlasByteSource` abstraction (`ResourceDrawableSource` for legacy/bundled assets, `AssetPackStreamSource` for PAD packs).
   - **Data-Driven Manifests:** Replace hardcoded Kotlin per-frame lists for new illustrated characters with lightweight JSON/binary `.anim.json` manifests inside the asset pack, parsed lazily on first character lookup (eliminating startup object bloat at 500+ characters).
7. **Reuse Shared Playback & VFX Infrastructure:**
   - Keep `HdSpriteAnimController`, `HdSpriteAnimationRegistry` lookup signatures, `HdPivotPoint` grounding, `CharacterAnimationStateMachine` state resolution, and `PixelVfxEngine` (`CombatVfxManager` / `HdPixelVfxCanvasRenderer`) completely intact so zero gameplay/combat mechanics need rewriting.

---

## 7. Deliverable 7: Staged Migration Plan

This migration is deliberately incremental, reversible, and non-disruptive. **Non-migrated characters remain 100% functional on existing assets and renderers at every step.**

| Stage | Scope & Subjects | Key Deliverables | Exit Criteria (Must Pass Before Next Stage) |
| :--- | :--- | :--- | :--- |
| **Batch 0 *(Completed Here)*** | Art Bible `v2.7`, Architecture Audit, Memory Feasibility & Migration Plan | Updated `/RANGER_SAGA_ART_BIBLE.md` (`v2.7`), `/PHASE_3C_ANIMATION_PIPELINE_ARCHITECTURE.md`, verified pre/post durable checkpoints. | User approves Batch 0 standards, architecture direction, and open decisions (Section 8). |
| **Batch 1 — Illustrated Animation Proof-of-Concept (Visual Craft First)** | **Classic MMPR Green** (`mmpr_green`, preserving `img_ranger_mmpr_green_option_b.png` unchanged) + **Dragonzord** (`zord_dragonzord`) | **Classic MMPR Green PoC (4 core sequences):** (1) `BATTLE_IDLE`, (2) unique Dragon Dagger attack (`WEAPON_ATTACK`), (3) distinct unarmed kick attack (`BASIC_GRID_ATTACK`), (4) convincing recovery transitions back to `BATTLE_IDLE`. **Dragonzord PoC (2–3 core sequences):** `BATTLE_STANCE`, signature attack (`TAIL_ATTACK` or `DRILL_ATTACK`), `HIT_REACTION`. Produced as individually illustrated 1990s arcade frames (wireframes/guides used strictly for optional rough planning only). | **Gate 1 (Technical Validation)** AND **Gate 2 (Artistic Approval)** via direct frame-by-frame visual inspection + no-VFX playback review + live in-game playback at `1×/2×/3×`. Metallic Green stays deferred. |
| **Batch 2 — Memory-Aware Loader & Trimmed-Atlas Runtime Upgrade** | Core runtime infrastructure (`SpriteAtlasManager`, `HdSpriteAnimationCore`, `HdSpriteAnimationRenderer`, `CombatStageCanvas`, `MainActivity`, `ArtBibleStandardRegistry`, `RangerAnimationIdentityStandards`) | Implement: (1) trimmed `srcRect` + `trimOffset` support alongside uniform grids; (2) async non-blocking `SpriteAtlasManager` with device-tier budgets + pinned `CombatAssetSession` + full ally/Zord/enemy release on battle exit; (3) unified `AppImageMemoryCoordinator` wired to tiered `onTrimMemory`; (4) lazy package resolution in `HdSpriteAnimationRegistry`; (5) separate `technicalValidationPassed` vs `artisticApprovalStatus` in registries; (6) lossless WebP support. | All JVM/Robolectric unit & memory-accounting tests pass; zero main-thread decode calls in `DrawScope`; live Android `dumpsys meminfo` & Perfetto profiling confirms 6v6 fits Tier 1/2 budgets and returns to baseline on combat exit. |
| **Batch 3 — Complete Pilot Subjects (Classic MMPR Green & Dragonzord)** | Remaining Classic MMPR Green states (`STANDARD_IDLE`, `UNIQUE_ABILITY` Flute Melody, `ULTIMATE_ABILITY`, `COMBO_SEQUENCE`, `BLOCK_REACTION`, `HIT_REACTION`, `VICTORY`, `DEFEAT`, `ENTRANCE`, `ROLL_CALL`, `MODE_TRANSFORM`) + remaining Dragonzord states | Individually illustrated, tight-packed lossless WebP sequences replacing the unapproved Batch 1 Classic MMPR Green prototypes and pilot Dragonzord sheets. | Gate 1 + Gate 2 Artistic Approval for every sequence of both pilot subjects; VFX anchor alignment verified after no-VFX approval. |
| **Batch 4 — Packaging & Delivery Modernization (Play Asset Delivery)** | Asset packaging pipeline + `AtlasByteSource` abstraction | Split bundled `drawable-nodpi/` animation sheets into Play Asset Delivery packs (keeping base AAB `< 150 MB`, safely under Google Play's `200 MB` limit) and introduce lazy `.anim.json` manifests. | Clean release AAB build under 200 MB base limit; verified on-demand pack loading and offline fallback behavior. |
| **Batch 5 — Controlled Roster Migration Waves & Legacy Retirement** | Wave 5A: Metallic MMPR Green + MMPR Core Team; Wave 5B+: prioritized fan-favorite Rangers, Battlizers, Zords, and Bosses in small 2–4 character batches | Replace legacy sheets wave-by-wave only after individual Gate 1 + Gate 2 approval. Once a character is migrated, remove its `HdRangerChoreoHelper` / `HdExistingRangerParitySheets` overrides. Retire `RangerAnimationSystem` (`28×30`) and `OptionBChoreographyRenderer` **only after** all roster slots have approved illustrated replacements. | Zero regressions for non-migrated characters throughout; complete retirement of legacy procedural animation paths at final wave. |

---

## 8. Deliverable 8: Risks, Dependencies & Unresolved Questions

### 8.1 Technical & Production Risks
1. **Google Play 200 MB Base AAB Limit Already Breached (`[MEASURED]` — High Severity):** `res/drawable-nodpi/` is `360.94 MB` today (`293.90 MB` animations). Without Play Asset Delivery (PAD) or asset-pack offloading, release AAB uploads to Google Play Console will fail even before expanding the roster.
2. **6v6 Cache Thrashing & Main-Thread Stalls in Current Production Code (`[MEASURED]` — High Severity):** `CombatStageCanvas` currently shoves up to `60` sheets (`162–252 MB`) into a `64 MB` LRU and `DrawScope` synchronously decodes misses on the UI thread. Must be fixed in Batch 2 before scaling illustrated sequences across battles.
3. **Unverified GPU / Hardware-Bitmap Memory Multiplier (`[UNRESOLVED]` — Medium-High Severity):** Without a live Android device/emulator, we cannot verify whether Compose `ImageBitmap` from `ARGB_8888` doubles active texture footprint (CPU + GPU) on target Android versions or whether `Bitmap.Config.HARDWARE` works cleanly with `FilterQuality.None` and `ColorFilter`.
4. **Artistic Production Throughput & Style Consistency (`[PROCESS RISK]` — High Severity):** Individually illustrated frame-by-frame animation takes dramatically more craft per sequence than procedural scripts. Attempting a large roster wave before perfecting the Batch 1 PoC workflow (and locking exact illustration tooling/reference sheets) risks inconsistency or burnout.
5. **Existing Test Suite Rigidity (`[MEASURED]` — Medium Severity):** `HdSpriteAnimationFrameworkTest`, `Phase3BAnimationArchitectureTest`, `Phase3CBatch1ClassicMmprGreenTest`, and `AllRangersAnimationParityTest` hardcode exact MD5 hashes, `256×256` cell sizes, `MAX_CACHE_BYTES = 64 MB`, and exact frame counts (`300f` / `280f` / `212f`). Batch 2 must deliberately refactor these tests to validate Gate 1 invariants cleanly rather than fighting legacy constants.
6. **Artistic vs. Technical Conflation in Code (`[MEASURED]` — Medium Severity):** `RangerAnimationIdentityRegistry` currently hardcodes `passesStrictApproval = true` for `mmpr_green` and `suit_mmpr_green_metallic`, even though Batch 1 assets are unapproved prototypes. Must be corrected in Batch 2.

### 8.2 Dependencies & Decisions Requiring User Approval Before Batch 1 / Batch 2
1. **Production Workflow for Individually Illustrated Frames (Decision Needed Before Batch 1):** Confirm the preferred illustration creation workflow for Batch 1 PoC frames (e.g., AI-assisted key-pose generation + manual/pixel-level artistic correction & clean-up per frame vs. external pixel-artist hand-drawn PNG imports supplied to the workspace).
2. **Sequence Grouping Granularity (Decision Needed Before Batch 2):** Approve the recommended **hybrid per-sequence / lightweight-pair atlas packing** (e.g., `STANDARD_IDLE + BATTLE_IDLE` paired `~2.2 MB`, `HIT + BLOCK` paired `~1.8 MB`, individual attacks/specials `~1.8–3.0 MB`) vs. strictly 1 file per state.
3. **Target Minimum Android Device Tier & Play Asset Delivery Timing (Decision Needed Before Batch 2/4):** Confirm whether Tier 1 Low-RAM (2–3 GB RAM, `60 MB` combined bitmap ceiling) is an active release target, and confirm timing for introducing Play Asset Delivery packs (Batch 4) vs. keeping local `drawable-nodpi` during early PoC/development builds.
4. **Execution Order Between Batch 1 (Visual PoC) and Batch 2 (Loader Upgrade):** Confirm whether to execute **Batch 1 (Classic MMPR Green 4-sequence + Dragonzord illustrated PoC)** first to validate the visual bar before touching runtime loader code, OR build **Batch 2 (Memory-Aware Loader + Trimmed Atlas Support)** first so the PoC runs directly on the new trimmed/async pipeline. *(Recommended: Batch 1 Visual PoC first on existing grid compatibility or standalone visual preview so artistic quality is proven early, immediately followed by Batch 2 runtime loader modernization before scaling to full 14-state Classic Green + Dragonzord in Batch 3.)*

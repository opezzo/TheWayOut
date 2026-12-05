# Mighty Morphin Green Ranger & Dragonzord — Animation & Pixel VFX Rework Approval Document

## 1. Executive Summary & Approval Scope

This approval document covers the full-body HD sprite-sheet animation upgrade and synchronized **Pixel VFX Engine** integration for:

1. **Mighty Morphin Green Ranger — Base Classic Form (`mmpr_green`)**: 12 full-body articulated sequences (**228 frames** @ 16–24 FPS) featuring classic mystical Dragon Power, sharp emerald slashes, musical **Dragon Dagger Melody** playback with dagger-tip sparkles, and downward-drifting green sleep particles before Sleep applies — **strictly zero tech beams**.
2. **Mighty Morphin Green Ranger — Metallic Mode (`suit_mmpr_green_metallic`)**: Reuses the former alternate Metallic Green costume sprite across 11 metallic sequences + shared 12-frame `MODE_TRANSFORM` (**228 frames**). Preserves the exact same Ranger identity with **zero gameplay changes** (neutral `1.0x` ATK/DEF/SPD multipliers in `RangerModeChangeCatalog` #11) while elevating the green aura (`SF_ENERGY`), sparkle shimmer (`SF_SPARKLE`), and emerald energy saturation (`#00FF7F`).
3. **Dragonzord — Sole Zord Pilot Upgrade (`zord_dragonzord` ONLY)**: Expanded 10-sequence full-body articulated rework (**212 frames** @ 13–20 FPS) including mechanical idle, combat stance, taunt & dragon roar with arms raised, weighted walking, heavy tail sweeps, spinning drill tail attacks, physical **Finger Missile Barrage** firing directly from outstretched fingers with projectile trails and distinct impact explosions, and concentrated **Emerald Orb** energy attacks firing short, powerful bursts — **strictly no long laser beams**.

> **Scope Guardrails Verified**:
> - **No Gameplay Changes**: All base stats, EP costs, damage multipliers, status durations, and move catalogs for `mmpr_green` and `zord_dragonzord` remain completely unchanged.
> - **Dragonzord Only**: No other Zords or Megazords were migrated or modified; all Dragonzord-specific Pixel VFX logic is strictly gated on `zord_dragonzord`.
> - **Approved Static Masters Untouched**: Original approved static master sprites (`img_ranger_mmpr_green_option_b.png`, `img_zord_zord_dragonzord_option_b.png`, etc.) remain bit-for-bit identical.

---

## 2. Visual Approval Breakdown

### 2.1 MMPR Green Ranger — Base Classic vs. Metallic Emerald Armor Mode

![MMPR Green Base vs Metallic Mode Overview](images/mmpr_green_dragonzord/01_mmpr_green_base_vs_metallic_overview.png)

* **Identity Preservation**: Both forms preserve Tommy's classic Option B silhouette (Dragon Helmet, gold Dragon Shield, white diamond gloves/boots, Dragon Dagger).
* **In-Battle Mode Change (`MODE_TRANSFORM`)**: Smooth 12-frame (`4×3`, 1024×768) ignition column surging from classic suit into high-gloss Metallic Emerald Armor.
* **Visual-Only Elevation**: Metallic Mode escalates visual presence via `mode_mmpr_green_metallic` (`#00FF7F` primary emerald, `#FFD700` radiant gold, behind-unit `SF_ENERGY` aura + foreground `SF_SPARKLE` sheen) without altering combat stats (`1.0x` multipliers).

---

### 2.2 MMPR Green — Sharp Dragon Slashes, Dragon Dagger Melody & Pre-Sleep Green Drift VFX

![MMPR Green Combat Slashes and Dragon Dagger Melody](images/mmpr_green_dragonzord/02_mmpr_green_combat_and_dagger_melody.png)

* **Classic Dragon Power (No Tech Beams)**: Basic strikes (`Dragon Kick Flurry`), weapon attacks (`Dragon Dagger Crescent Slash`), and combo sequences render sharp emerald crescent slashes (`SWORD_SLASH`, `DAGGER_FLURRY`, `AL_SLASH_SCRATCH`) paired with mystical emerald/gold energy particles.
* **Dragon Dagger Melody (`UNIQUE_ABILITY`, 24f @ 20 FPS)**: Tommy lifts the Dragon Dagger to his helmet mouthpiece and plays the signature melody while emerald and gold musical sparkles (`SF_SPARKLE` + `AL_STAR_GLINT`) emit directly from the dagger (`CASTER_WEAPON_TIP` anchor `(0.66, 0.44)`).
* **Target Sleep Drift Effect**: Before the `SLEEP` status settles on targets, mystical emerald particles (`SF_FALLING_LEAVES` + `SF_FIREFLIES` emerald-graded + downward-drifting emerald motes in `PixelStatusEffects`) drift gently downward over the target, replacing generic blue-only sleep indicators.
* **Emerald Dragon Resonance (`ULTIMATE_ABILITY`, 32f @ 20 FPS)**: Multi-layer mystical Dragon Power vortex (`AL_MAGIC_SIGIL`, `AL_TWIRL_VORTEX`, `SWORD_SLASH`, `GD_STAR_EXPLOSION`, `SF_SPARKLE`) with **zero tech beams**.

---

### 2.3 Dragonzord Pilot — Idle, Dragon Roar (Arms Raised), Walk, Heavy Tail Sweep & Drill Tail

![Dragonzord Idle, Roar, Walk, Tail Sweep, and Drill Tail](images/mmpr_green_dragonzord/03_dragonzord_locomotion_roar_and_melee.png)

* **Heavy Mechanical Weight**: Paced at 13–20 FPS (`HdMotionWeightProfile.HEAVY_MECHANICAL`) with ground-pinned stance (`<= 2px` vertical variance across idles) so Dragonzord feels genuinely colossal next to agile Rangers.
* **Taunt & Dragon Roar (`VICTORY`, 24f @ 16 FPS)**: Arms raised skyward with pulsing emerald chest-core resonance (`ZORD_ENERGY_PULSE`).
* **Weighted Walk Cycle (`MOVEMENT_WALK`, 20f @ 14 FPS)**: Full alternating kaiju footfalls with mechanical ground-impact cues.
* **Heavy Tail Sweep (`TAIL_ATTACK`, 24f @ 18 FPS)** & **Drill Tail Thrust (`DRILL_ATTACK`, 24f @ 20 FPS)**: Sweeping emerald tail arc (`HEAVY_CLEAVE` + `EARTH_SEISMIC`) and high-RPM spinning drill thrust (`AL_TWIRL_VORTEX` + `GD_BIG_HIT`).

---

### 2.4 Dragonzord Pilot — Physical Finger Missiles, Concentrated Emerald Orbs & Reactions

![Dragonzord Finger Missiles, Concentrated Emerald Orbs, and Reactions](images/mmpr_green_dragonzord/04_dragonzord_finger_missiles_and_emerald_orbs.png)

* **Physical Finger Missile Barrage (`BASIC_ATTACK`, 20f @ 18 FPS)**:
  * **Fingertip Launch Origin**: Fires directly from Dragonzord's outstretched fingers (`anchorX = 0.84, anchorY = 0.46`, `AL_MUZZLE_BURST`).
  * **Physical Warheads & Trails**: Renders 5 distinct dark-outlined steel/emerald physical missiles with multi-stage exhaust smoke puffs and hot flame/emerald booster contrails.
  * **Distinct Impact Explosions**: Each missile detonates independently at target coordinates with orange-gold fireballs, expanding emerald shock rings, and `GD_EXPLOSION` + `ZORD_EXPLOSION` overlays.
* **Concentrated Emerald Orb Energy Burst (`SPECIAL_ATTACK`, 32f @ 18 FPS — NO Long Laser Beams)**:
  * Charges a dense glowing emerald orb between Dragonzord's hands/chest (`GD_CHARGE` + golden `AL_CIRCLE_RING`), then launches **short, powerful emerald energy bursts** with comet tails and explosive emerald-gold detonations. Long continuous laser beams (`ZORD_CANNON` / `ENERGY_BEAM`) are strictly excluded for Dragonzord.
* **Hit Recoil & Defeat Shutdown**: Armored stagger recoil (`16f`) and terminal reactor power-down (`20f`, `holdLastFrame = true`).

---

## 3. Complete Sprite-Sheet Asset Matrix (33 Sheets — Zero Clipping, Zero Empty Cells)

All 33 transparent RGBA8888 PNG sprite sheets live in `app/src/main/res/drawable-nodpi/` using uniform `256×256` cells with `>= 4px` inner safety margins and verified MD5 integrity hashes in `HdMmprGreenAndDragonzordFullBodyManifest.kt`.

### 3.1 MMPR Green Ranger — Base Classic (`mmpr_green`, 12 Sequences, 228 Frames)

| State | Resource Name | Dimensions | Grid | Frames | FPS | Verified MD5 |
| :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| `STANDARD_IDLE` | `hd_anim_mmpr_green_idle` | `1024×1024` | `4×4` | 16 | 16 | `4ce1f9572231ca3c17a6861639072ad4` |
| `BATTLE_IDLE` | `hd_anim_mmpr_green_battle_idle` | `1280×1024` | `5×4` | 20 | 20 | `0515af36804cbc2dccd4d5f78d5d262d` |
| `BASIC_GRID_ATTACK` | `hd_anim_mmpr_green_basic_attack` | `1280×1024` | `5×4` | 20 | 22 | `1babd9e3f98e699002fffea2e41c42d4` |
| `WEAPON_ATTACK` | `hd_anim_mmpr_green_weapon_attack` | `1536×1024` | `6×4` | 24 | 24 | `2e8703b544dc518c3f1591a86132806d` |
| `UNIQUE_ABILITY` | `hd_anim_mmpr_green_unique_ability` | `1536×1024` | `6×4` | 24 | 20 | `d2dd853401752ebc780160a9647424d8` |
| `ULTIMATE_ABILITY` | `hd_anim_mmpr_green_ultimate` | `2048×1024` | `8×4` | 32 | 20 | `3810a3da8ac800399953124f620a83e9` |
| `HIT_REACTION` | `hd_anim_mmpr_green_hit` | `1024×768` | `4×3` | 12 | 20 | `213d716d38e5a94127a07875ce077834` |
| `BLOCK_REACTION` | `hd_anim_mmpr_green_block_reaction` | `1024×768` | `4×3` | 12 | 20 | `972d66d82a3f1c33ca0f6de8444d0816` |
| `COMBO_SEQUENCE` | `hd_anim_mmpr_green_combo_sequence` | `1280×1024` | `5×4` | 20 | 22 | `ab42145394c5cb39620497c66f3c1357` |
| `VICTORY` | `hd_anim_mmpr_green_victory` | `1536×1024` | `6×4` | 24 | 18 | `04b5439c3a8560705e0d48545a908351` |
| `DEFEAT` | `hd_anim_mmpr_green_defeat` | `1024×768` | `4×3` | 12 | 16 | `35534f22f2af73b46f767c3c935c02fc` |
| `MODE_TRANSFORM` | `hd_anim_mmpr_green_mode_transform` | `1024×768` | `4×3` | 12 | 22 | `16692d57ea27dbdf7f270218ae54fee1` |

### 3.2 MMPR Green Ranger — Metallic Mode (`suit_mmpr_green_metallic`, 11 Unique + Shared Transform, 228 Frames)

| State | Resource Name | Dimensions | Grid | Frames | FPS | Verified MD5 |
| :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| `STANDARD_IDLE` | `hd_anim_mmpr_green_metallic_idle` | `1024×1024` | `4×4` | 16 | 16 | `7b519281c7ded04ae79ef6563566db2e` |
| `BATTLE_IDLE` | `hd_anim_mmpr_green_metallic_battle_idle` | `1280×1024` | `5×4` | 20 | 20 | `4f4c4cf3af3a3e740cfcda7e3023bb3c` |
| `BASIC_GRID_ATTACK` | `hd_anim_mmpr_green_metallic_basic_attack` | `1280×1024` | `5×4` | 20 | 22 | `adb375d2c075bbbe87af95ed202e2052` |
| `WEAPON_ATTACK` | `hd_anim_mmpr_green_metallic_weapon_attack` | `1536×1024` | `6×4` | 24 | 24 | `487f84ad5e88ad9ef3293e383e39dcbd` |
| `UNIQUE_ABILITY` | `hd_anim_mmpr_green_metallic_unique_ability` | `1536×1024` | `6×4` | 24 | 20 | `1ef7cb0efb120903c27b880f01c78b9a` |
| `ULTIMATE_ABILITY` | `hd_anim_mmpr_green_metallic_ultimate` | `2048×1024` | `8×4` | 32 | 20 | `b4bf2df39564b9e23c6cd10774985d2a` |
| `HIT_REACTION` | `hd_anim_mmpr_green_metallic_hit` | `1024×768` | `4×3` | 12 | 20 | `6c31a5878f66bd525adb359db27776f4` |
| `BLOCK_REACTION` | `hd_anim_mmpr_green_metallic_block_reaction` | `1024×768` | `4×3` | 12 | 20 | `b94c5ed7704762a1f21cb693e571eb7f` |
| `COMBO_SEQUENCE` | `hd_anim_mmpr_green_metallic_combo_sequence` | `1280×1024` | `5×4` | 20 | 22 | `53ba2e9f527bd17858e0889ee66c71a1` |
| `VICTORY` | `hd_anim_mmpr_green_metallic_victory` | `1536×1024` | `6×4` | 24 | 18 | `ef69d6911e8d7d1f4bc5cf268c6181fe` |
| `DEFEAT` | `hd_anim_mmpr_green_metallic_defeat` | `1024×768` | `4×3` | 12 | 16 | `9555f24109e5c1c425e958d049e68898` |
| `MODE_TRANSFORM` | `hd_anim_mmpr_green_mode_transform` *(shared)* | `1024×768` | `4×3` | 12 | 22 | `16692d57ea27dbdf7f270218ae54fee1` |

### 3.3 Dragonzord — Sole Zord Pilot (`zord_dragonzord`, 10 Sequences, 212 Frames)

| State | Resource Name | Dimensions | Grid | Frames | FPS | Verified MD5 |
| :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| `IDLE_MECHANICAL` | `hd_anim_zord_dragonzord_idle` | `1024×1024` | `4×4` | 16 | 13 | `9b8f5f70ac64a32f11bdbd6e0ff5d242` |
| `BATTLE_STANCE` | `hd_anim_zord_dragonzord_battle_stance` | `1024×1024` | `4×4` | 16 | 15 | `8eef87b301a261a4e0eb49f5ae5d7d18` |
| `MOVEMENT_WALK` | `hd_anim_zord_dragonzord_walk` | `1280×1024` | `5×4` | 20 | 14 | `fe098a6d48a9cc9477346beb8beddbfd` |
| `BASIC_ATTACK` *(Finger Missiles)* | `hd_anim_zord_dragonzord_basic_attack` | `1280×1024` | `5×4` | 20 | 18 | `d8e7b0c593657789d0834537bb21c1f8` |
| `TAIL_ATTACK` *(Heavy Tail Sweep)* | `hd_anim_zord_dragonzord_tail_attack` | `1536×1024` | `6×4` | 24 | 18 | `1edc4799e3e26ed66c30dbc2a5e7b2d8` |
| `DRILL_ATTACK` *(Drill Tail Thrust)* | `hd_anim_zord_dragonzord_drill_attack` | `1536×1024` | `6×4` | 24 | 20 | `f2846a090fe38e614425f89f7f8c98e6` |
| `SPECIAL_ATTACK` *(Emerald Orbs)* | `hd_anim_zord_dragonzord_special_attack` | `2048×1024` | `8×4` | 32 | 18 | `402561d8762e75d3dd36a73343117226` |
| `HIT_REACTION` | `hd_anim_zord_dragonzord_hit` | `1024×1024` | `4×4` | 16 | 18 | `b5e13a4fe302dfb446b13e237b474dea` |
| `VICTORY` *(Taunt & Roar)* | `hd_anim_zord_dragonzord_victory` | `1536×1024` | `6×4` | 24 | 16 | `a6c2cd66d581a8b911794db5b981b9b3` |
| `DEFEAT_SHUTDOWN` | `hd_anim_zord_dragonzord_defeat` | `1280×1024` | `5×4` | 20 | 14 | `472a8bfdd61154db050862d234326fb7` |

---

## 4. Pixel VFX Engine Architecture Summary

| Component | File | Implementation Highlights |
| :--- | :--- | :--- |
| **Metallic Mode Palette & Identity** | `PixelVfxIdentityArchitecture.kt`, `HdPixelVfxCanvasRenderer.kt` | Adds `mode_mmpr_green_metallic` (`#00FF7F` high-saturation emerald, `#FFD700` gold, `1.16x` scale boost) while preserving `mmpr_green` identity and neutral `1.0x` gameplay stats. |
| **MMPR Green Synchronized VFX** | `PixelVfxAssetCompositionEngine.kt` (`resolveMmprGreenSynchronizedRecipe`) | Sharp emerald slashes (`SWORD_SLASH`, `DAGGER_FLURRY`, `AL_SLASH_SCRATCH`), mystical particles (`SF_SPARKLE`, `AL_TWIRL_VORTEX`), Dragon Dagger mouthpiece sparkles (`CASTER_WEAPON_TIP`), downward-drifting green sleep particles (`SF_FALLING_LEAVES` + `SF_FIREFLIES`), intensified Metallic Mode aura (`SF_ENERGY`), zero tech beams. |
| **Pre-Sleep Downward Green Drift** | `PixelStatusEffects.kt` | Renders 7 gently swaying emerald/gold pixel motes drifting downward over the target alongside emerald `Z` glyphs. |
| **Dragonzord Sole Pilot VFX** | `PixelZordCombatEffects.kt`, `PixelVfxAssetCompositionEngine.kt` (`resolveDragonzordSynchronizedRecipe`) | Strictly gated on `zord_dragonzord`. Launches 5 physical steel/emerald missiles directly from outstretched fingers with multi-stage smoke/flame trails and distinct impact explosions; replaces cannon beams with concentrated emerald orbs & short powerful bursts (zero long laser beams). All other Zords remain untouched. |

---

## 5. Verification Checklist

- [x] **All 33 RGBA sprite sheets audited**: Zero empty cells, zero clipped frames (`>= 4px` inner margin), ground-pinned idles (`<= 2px` variance), exact MD5 hashes synced.
- [x] **MMPR Green Base & Metallic Mode**: Sharp green slashes, mystical particles, zero tech beams, Metallic Mode sprite + intensified emerald aura, zero gameplay changes (`1.0x` multipliers).
- [x] **Dragon Dagger Melody**: Musical playing animation, dagger-tip sparkles, and green particles drifting downward over target before Sleep applies.
- [x] **Dragonzord Sole Pilot**: Idle, combat stance, taunt/roar arms raised, walk, tail sweep, drill tail, physical finger missiles + trails + distinct explosions, concentrated emerald orbs & short bursts (no long laser beams), all other Zords untouched.
- [x] **Automated Unit Tests & Android Build**: Verified via `HdSpriteAnimationFrameworkTest` and full APK compilation.

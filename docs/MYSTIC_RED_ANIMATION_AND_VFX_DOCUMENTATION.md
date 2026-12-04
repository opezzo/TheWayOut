# Mystic Red & Red Dragon Fire Battlizer — Full-Body Animation & VFX Synchronization Guide

**Ranger Saga — Option B (Classic 90s Arcade Chibi HD Pixel Art) Production Breakdown**
**Entities Covered:** `mystic_red` (Nick Russell — Red Mystic Ranger) & `mystic_red_battlizer` (Red Dragon Fire Battlizer)
**Total Production Assets:** **23 Transparent RGBA Sprite Sheets · 596 Individually Articulated Frames (`256×256` native cells, `groundAlignY = 238/256`)**

---

## Executive Summary & Before-vs-After Proof

The previous Mystic Red sheets rotated or sheared a static standing sprite while floating disconnected slash arcs in front of his hand. This rework replaces every sheet with **true 90s arcade fighting-game full-body articulation built directly from 100% approved Option B master sprite parts** (`img_ranger_mystic_red_option_b.png`, `img_suit_mystic_red_battlizer_option_b.png`, and `img_weapon_mystic_red_option_b.png`). Every helmet, torso, M-belt/dragon-buckle, gold wing pauldron, sculpted fist, striped thigh, gold-cuffed boot, Battlizer greave, swooping crimson/silver cape wing, 6-feather dragon wing, full-scale Base Magi Staff, and Battlizer Fire Heart Dragon Blade is rendered at crisp native `256×256` resolution with exact approved proportions, outlines (`#05070C`), shading, and **1:1 weapon grip & placement** (fist wrapped cleanly around the hilt, winged crossguard & emerald gem in clear silhouette above the knuckles, pommel below the fist).

Simultaneously, all existing approved Mystic Red VFX identities (`PixelVfxAssetCompositionEngine.kt` recipes `recipe_mystic_red_*_sync`) were **preserved** and upgraded with **live per-frame animation anchor tracking** (`HdPixelVfxCanvasRenderer.resolveDynamicAnimationWeaponTip`), replacing hardcoded static offsets so weapon trails, rune charges, spell launches, shield blocks, and 3-hit combo impacts follow Mystic Red's real moving weapon and hands frame by frame.

### Before vs. After — Weapon Attack (28f Overhead Cleave)
![Before vs After Weapon Attack](./images/compare_weapon_attack_before_after.png)

### Before vs. After — 3-Hit Combo (36f Forehand → High Kick → Aerial Plunge)
![Before vs After 3-Hit Combo](./images/compare_combo_before_after.png)

### Before vs. After — Red Dragon Fire Battlizer Mode Change (48f Progressive Lock-On)
![Before vs After Mode Transform](./images/compare_mode_transform_before_after.png)

### Before vs. After — Hit Reaction & Physical Knockback Displacement (16f)
![Before vs After Hit Reaction](./images/compare_hit_reaction_before_after.png)

---

## Annotated Keyframe Breakdown (All 11 Animation Categories)

### 1. Standard Idle & Battle-Ready Idle (20f @ 16 FPS / 20f @ 18 FPS)
![Standard Idle Breakdown](./images/breakdown_01_idles.png)
- **Full-Body Movement:** Continuous chest breathing lift/settle (`torsoSquash`), subtle left-to-right weight transfer across planted boots with knee flex, helmet micro-nod, organic S-curved cape sway, and Battlizer dragon wing breathing flare.
- **Weapon Poise:** Exact Option B Magi Staff held clearly in open silhouette to viewer-left while left guard fist stays raised forward-right.
- **Looping:** Seamless sinusoidal phase wrap (`F00` → `F19`) with zero snap.

### 2. Basic Grid Power Attack — Phoenix Ember Strike / Dragon Claw Inferno (24f @ 22 FPS)
![Basic Grid Attack Breakdown](./images/breakdown_02_basic_attack.png)
- **Physical Choreography:**
  - `F00–F06` Anticipation coil: torso leans back (`-0.18 rad`), hips twist away, front boot slides back, left spell hand opens while energy sparks gather.
  - `F07–F13` Explosive forward lunge: front boot drives forward (`+21 px`), rear heel lifts, shoulders whip through (`+0.85 rad` yaw), right arm drives the ignited Magi Staff forward into peak thrust (`F09–F11` curved crescent smear).
  - `F14–F23` Follow-through absorption and clean step-back recovery to `BATTLE_IDLE`.
- **VFX Sync:** `HIT_SPARKS` charge tracks the coiling weapon tip (`p=0.08..0.34`), followed by `FIRE_BURST` / `GA_BLAZING_COMBO` detonation synced to peak extension (`p=0.28..0.84`).

### 3. Weapon Attack — Magi Staff Overhead Cleave / Twin Fire Heart Staffs (28f @ 24 FPS)
![Weapon Attack Breakdown](./images/breakdown_03_weapon_slash.png)
- **Physical Choreography:**
  - `F00–F09` Deep two-stage windup: body sinks into a coiled rear stance, right arm lifts the Magi Staff high overhead (`weaponAngle = -2.18 rad`) as blade glow ignites.
  - `F10–F16` Full-body diagonal cleave: front foot plants in a wide lunge, torso drives forward (`+0.40 rad` lean, `+0.92 rad` yaw), sword arm swings through a continuous overhead-to-forward arc (`-2.18 → +0.30 rad`) with a tight CPS-2 crescent blade smear (`F12–F15`).
  - `F17–F27` Decelerated forward follow-through holding blade cleanly inside frame, then balanced recovery step back to combat guard.
- **VFX Sync:** `MORPH_GRID` gold rune ignites directly on the raised blade tip (`CASTER_WEAPON_TIP`, `p=0.04..0.36`), transitioning into `GA_GREATSWORD_SWEEP` (`p=0.28..0.78`) and `FIRE_BURST` / `GA_BLAZING_COMBO` + `GA_ANIME_IMPACT` (`p=0.38..0.90`).

### 4. Unique Special — Galwit Mysto Firestorm / Dragon Wing Flame Surge (32f @ 22 FPS)
![Unique Special Breakdown](./images/breakdown_04_special_move.png)
- **Physical Choreography:**
  - `F00–F11` Arcane rune summoning: knees bend low, staff draws inward while open left palm channels golden fire sparks in front of the chest.
  - `F12–F22` Spell release lunge: torso drives forward with both hands thrusting spellfire toward the enemy; cape billows sharply rearward and Battlizer wings snap open.
  - `F23–F31` Recoil stabilization and stance reset.
- **VFX Sync:** Dual-pass `MORPH_GRID` ground casting circle (`CASTER_FEET`) + live hand/tip rune seal (`CASTER_WEAPON_TIP`) feed directly into `ENERGY_BOLT`/`ENERGY_BEAM` or `FIRE_BURST`/`GA_BLAZING_COMBO` detonation.

### 5. Ultimate Ability — Phoenix Inferno Seal (Base, 40f @ 24 FPS)
![Base Ultimate Breakdown](./images/breakdown_05_ultimate.png)
- **Physical Choreography:**
  - `F00–F09` Crossed-arm ground crouch gathering maximum arcane aura.
  - `F10–F22` High airborne ascent (knees tucked cleanly so helmet stays inside cell ceiling), two-handed zenith sword raise with visor glint.
  - `F23–F31` Diving meteoric cleave slamming down into a wide forward lunge (`F25–F29` peak blade smear).
  - `F32–F39` Heroic rise back to battle stance.
- **VFX Sync:** Full 6-layer preserved Ultimate stack (`MORPH_GRID` ground seal + live weapon-tip seal + `GA_FIRE_SHIELD` phoenix flare + `GA_GREATSWORD_SWEEP` + `GA_BLAZING_COMBO` + `GA_ANIME_IMPACT` + Sprite Fusion `power-up` & flash cue).

### 6. Mode Change Transformation — Red Dragon Fire Battlizer Ignition (48f @ 22 FPS)
![Mode Transform Breakdown](./images/breakdown_06_mode_transform.png)
- **Physical Choreography:**
  - `F00–F17` Base Mystic Red raises the Magi Staff skyward, pulls both fists to chest in a coiled summon crouch as golden sparks intensify.
  - `F18–F31` Mid-air transformation leap with progressive Battlizer lock-on: golden leg greaves and silver hip tassets materialize first (`batArmor`), followed by the approved Option B Dragon Helmet (`batHelm`) and unfolding 6-feather crimson/steel Dragon Wings (`batWings`) at peak detonation (`F23–F26`).
  - `F32–F47` Heroic landing, triumphant full wing spread with visor glint, and settle into Battlizer combat readiness.
- **VFX Sync:** `MORPH_GRID` summoning seal (`p=0.00..0.46`) → `GA_FIRE_SHIELD` dragon-fire envelope (`p=0.22..0.96`) → `GA_ANIME_IMPACT` lock-on flash (`p=0.42..0.68`) → `GA_BLAZING_COMBO` reveal (`p=0.54..1.00`).

### 7. Transformed Form (Red Dragon Fire Battlizer) — Weapon Attack & Supernova Ultimate
![Battlizer Weapon Attack Breakdown](./images/breakdown_07a_battlizer_weapon.png)
![Battlizer Ultimate Breakdown](./images/breakdown_07b_battlizer_ultimate.png)
- **Elevated Identity:** Uses 100% approved Option B Battlizer master parts (horned Dragon Helmet with cheek wings, white gauntlets, gold wing pauldrons, dragon-head belt buckle, gold/steel greaves & tassets, articulated 6-feather crimson/steel wings, and the exact approved **Fire Heart Dragon Blade** extracted directly from `img_suit_mystic_red_battlizer_option_b.png`) while executing the full 28f cleave and 40f winged supernova plunge with **zero top-of-cell horn clipping**.
- **Elevated VFX:** Every Battlizer combat recipe retains the persistent `GA_FIRE_SHIELD` dragon-fire aura behind the Ranger plus `GA_BLAZING_COMBO`, `GA_ANIME_IMPACT`, and Sprite Fusion `holy-light` / `power-up` elevation.

### 8. Hit Reaction & Physical Knockback Displacement (16f @ 20 FPS)
![Hit Reaction Breakdown](./images/breakdown_08_hit_reaction.png)
- **Physical Choreography:** Instant impact snap (`F00–F04`) snapping helmet backward, arching chest, lifting lead boot off the ground, and flinging cape forward; skid displacement (`F05–F07`); rear-foot weight catch (`F08–F10`); deliberate forward recovery step (`F11–F15`).

### 9. Block & Arcane Shield Guard Reaction (16f @ 20 FPS)
![Block Reaction Breakdown](./images/breakdown_09_block_reaction.png)
- **Physical Choreography:** Rapid drop into low braced stance, Magi Staff angled diagonally across the chest behind the raised guard forearm, heel dig compression at `F05–F09` absorbing impact, then crisp release back to combat stance.
- **VFX Sync:** `GA_FORCE_FIELD_DOME` (Base) / `GA_FIRE_SHIELD` (Battlizer) + Sprite Fusion shield dome now anchor directly to Mystic Red's live braced guard (`CASTER_WEAPON_TIP`) rather than static center coordinates.

### 10. 3-Hit Combo Sequence — Forehand → High Kick → Aerial Plunge (36f @ 24 FPS)
![3-Hit Combo Breakdown](./images/breakdown_10_combo.png)
- **Physical Choreography:**
  - **Hit 1 (`F00–F10`):** Deep forward lunge forehand slash (`F07–F09` peak impact).
  - **Hit 2 (`F11–F20`):** Weight transfers onto rear leg as Mystic Red whips a full **high roundhouse kick** (`F15–F18`) while pivoting torso and reverse-slashing.
  - **Hit 3 (`F21–F35`):** Airborne vault with two-handed overhead sword zenith (`F24`) diving straight into a meteoric plunge slam (`F27–F30`) before recovering cleanly.
- **VFX Sync:** Three individually staggered foreground impacts (`FIRE_BURST` `p=0.14..0.38` → `GA_GREATSWORD_SWEEP` `p=0.36..0.64` → `GA_BLAZING_COMBO` + `GA_ANIME_IMPACT` `p=0.60..0.98`) synced directly to each physical strike!

### 11. Victory Roll-Call (24f @ 18 FPS) & Defeat Collapse (18f @ 16 FPS)
![Base Victory Breakdown](./images/breakdown_11a_victory_base.png)
![Battlizer Victory Breakdown](./images/breakdown_11b_victory_battlizer.png)
- **Victory Roll-Call (`24f`, looping heroic finish):** Step-in → 360° Magi Staff flourish spin → Battlizer dragon wing flare → skyward salute with visor glint (`F11–F15`) → poised breathing hold.
- **Defeat (`18f`, non-looping `holdLastFrame = true`):** Stagger recoil → knee drop → forward collapse to grounded defeat pose with lowered weapon and settled cape.

---

## Technical Specification Matrix (All 23 Sheets · 596 Frames)

All sheets use transparent RGBA PNG format, crisp native `256×256` px cells, `pivot = (0.50, 0.930)`, `groundAlignY = 238/256`, `#05070C` pixel outlines, and verified MD5 hashes enforced by Robolectric tests.

| Entity | State ID (`HdRangerAnimState`) | Drawable Resource Filename | Atlas Px | Grid | Frames | FPS | Loop | Next State | Verified MD5 Hash |
|---|---|---|---|---|---:|---:|---|---|---|
| `mystic_red` | `ranger_standard_idle` | `hd_anim_mystic_red_standard_idle.png` | `1280×1024` | 5×4 | 20 | 16 | Yes | — | `f4e4c9b087a23f1c1dd25215fe31a2ae` |
| `mystic_red` | `ranger_battle_idle` | `hd_anim_mystic_red_battle_idle.png` | `1280×1024` | 5×4 | 20 | 18 | Yes | — | `f6481ff9d5d07f0144fd689f15febb66` |
| `mystic_red` | `ranger_basic_grid_attack` | `hd_anim_mystic_red_basic_grid_attack.png` | `1536×1024` | 6×4 | 24 | 22 | No | `ranger_battle_idle` | `913792b5d6b34c8bbeb7e4db09190a8a` |
| `mystic_red` | `ranger_weapon_attack` | `hd_anim_mystic_red_weapon_attack.png` | `1792×1024` | 7×4 | 28 | 24 | No | `ranger_battle_idle` | `fb2674ab69607fb1d9aafac27d06b850` |
| `mystic_red` | `ranger_unique_ability` | `hd_anim_mystic_red_unique_ability.png` | `2048×1024` | 8×4 | 32 | 22 | No | `ranger_battle_idle` | `99349f4c6e2f54d2e195f9d8f1b13391` |
| `mystic_red` | `ranger_ultimate_ability` | `hd_anim_mystic_red_ultimate_ability.png` | `2048×1280` | 8×5 | 40 | 24 | No | `ranger_battle_idle` | `a1d9d1d695d6a5da99704bc64eaa5fa5` |
| `mystic_red` | `ranger_hit_reaction` | `hd_anim_mystic_red_hit_reaction.png` | `1024×1024` | 4×4 | 16 | 20 | No | `ranger_battle_idle` | `097d8334315e5b3e26a9971c2dcb6606` |
| `mystic_red` | `ranger_block_reaction` | `hd_anim_mystic_red_block_reaction.png` | `1024×1024` | 4×4 | 16 | 20 | No | `ranger_battle_idle` | `a32b6ae14af15e0520b06c6a52edd184` |
| `mystic_red` | `ranger_combo_sequence` | `hd_anim_mystic_red_combo_sequence.png` | `1536×1536` | 6×6 | 36 | 24 | No | `ranger_battle_idle` | `74379c71b78b147af2650518409e74e5` |
| `mystic_red` | `ranger_victory` | `hd_anim_mystic_red_victory.png` | `1536×1024` | 6×4 | 24 | 18 | Yes | — | `0583f2d95cf37760bdb5408d008d2123` |
| `mystic_red` | `ranger_defeat` | `hd_anim_mystic_red_defeat.png` | `1536×768` | 6×3 | 18 | 16 | No (Hold) | `null` | `8a3e5bbf54cb600e994cb755b75beabd` |
| `mystic_red_battlizer` | `ranger_standard_idle` | `hd_anim_mystic_red_battlizer_standard_idle.png` | `1280×1024` | 5×4 | 20 | 16 | Yes | — | `7783da9afe7348698a4468666a8cdebc` |
| `mystic_red_battlizer` | `ranger_battle_idle` | `hd_anim_mystic_red_battlizer_battle_idle.png` | `1280×1024` | 5×4 | 20 | 18 | Yes | — | `e36e1a7785a0a6fcdd14688102291dd5` |
| `mystic_red_battlizer` | `ranger_basic_grid_attack` | `hd_anim_mystic_red_battlizer_basic_grid_attack.png` | `1536×1024` | 6×4 | 24 | 22 | No | `ranger_battle_idle` | `d11b7120ebef0b095075b6d654ed7f66` |
| `mystic_red_battlizer` | `ranger_weapon_attack` | `hd_anim_mystic_red_battlizer_weapon_attack.png` | `1792×1024` | 7×4 | 28 | 24 | No | `ranger_battle_idle` | `020885ede992d10c7d1d9960685706b3` |
| `mystic_red_battlizer` | `ranger_unique_ability` | `hd_anim_mystic_red_battlizer_unique_ability.png` | `2048×1024` | 8×4 | 32 | 22 | No | `ranger_battle_idle` | `9f942c0fab69f8f1fa2d547044fe73e5` |
| `mystic_red_battlizer` | `ranger_ultimate_ability` | `hd_anim_mystic_red_battlizer_ultimate_ability.png` | `2048×1280` | 8×5 | 40 | 24 | No | `ranger_battle_idle` | `b815204d4588b0206931f210f007d068` |
| `mystic_red_battlizer` | `ranger_hit_reaction` | `hd_anim_mystic_red_battlizer_hit_reaction.png` | `1024×1024` | 4×4 | 16 | 20 | No | `ranger_battle_idle` | `f2d814fae4d09de7098a411efaa7912a` |
| `mystic_red_battlizer` | `ranger_block_reaction` | `hd_anim_mystic_red_battlizer_block_reaction.png` | `1024×1024` | 4×4 | 16 | 20 | No | `ranger_battle_idle` | `ea9c6774dad25a9ef582a3a7924a2d7d` |
| `mystic_red_battlizer` | `ranger_combo_sequence` | `hd_anim_mystic_red_battlizer_combo_sequence.png` | `1536×1536` | 6×6 | 36 | 24 | No | `ranger_battle_idle` | `485e94f8125f3e0445caa65ee1fff6ca` |
| `mystic_red_battlizer` | `ranger_victory` | `hd_anim_mystic_red_battlizer_victory.png` | `1536×1024` | 6×4 | 24 | 18 | Yes | — | `8ac1d7a9f2dcb7640b7e56af1f9c17ae` |
| `mystic_red_battlizer` | `ranger_defeat` | `hd_anim_mystic_red_battlizer_defeat.png` | `1536×768` | 6×3 | 18 | 16 | No (Hold) | `null` | `ee0a3f6923553a5a2585e48bacb73983` |
| Shared | `ranger_mode_transform` | `hd_anim_mystic_red_mode_transform.png` | `2048×1536` | 8×6 | 48 | 22 | No | `ranger_battle_idle` | `907c58ecbc1fe06c379c679dea8b7c53` |

---

## VFX Preservation & Synchronization Architecture

| Source File | Role in Unified Sprite + VFX Pipeline |
|---|---|
| `app/src/main/java/com/example/ui/hd2d/anim/HdMysticRedFullBodyManifest.kt` | Authoritative 596-frame metadata manifest with exact per-frame `(vfxAnchorX, vfxAnchorY)`, frame durations, impact flags, and verified MD5 hashes. |
| `app/src/main/java/com/example/ui/hd2d/anim/HdMysticSpaceSpdSpritePackages.kt` | Binds `mysticRedPackage`, `mysticRedBattlizerPackage`, and `mysticRedBattlizerTransformSequence` directly to `HdMysticRedFullBodyManifest`. |
| `app/src/main/java/com/example/ui/hd2d/anim/HdSpriteAnimationRegistry.kt` | Routes all Mystic Red Base & Battlizer moves (`Magi Staff`, `Phoenix Fire Slash`, `Galwit Mysto Firestorm`, `Phoenix Inferno`, `Dragon Fire`, `Supernova`, `Mystic Seal Block`, `Combo`, `Mode Change`) cleanly to their expanded sequences. |
| `app/src/main/java/com/example/combat/vfx/HdPixelVfxCanvasRenderer.kt` | New `resolveDynamicAnimationWeaponTip(...)` samples the live animated frame's `(vfxAnchorX, vfxAnchorY)` in both background & foreground passes, eliminating static hardcoded weapon offsets. |
| `app/src/main/java/com/example/combat/vfx/pixel/PixelVfxAssetCompositionEngine.kt` | Preserves all approved `recipe_mystic_red_${formTag}_${moveTag}_sync` recipes & assets (`MORPH_GRID`, `GA_FIRE_SHIELD`, `GA_GREATSWORD_SWEEP`, `GA_BLAZING_COMBO`, `GA_ANIME_IMPACT`, `FIRE_BURST`, `GA_FORCE_FIELD_DOME`, `VICTORY_BURST`) with timing synchronized to expanded 24f–48f contact frames. |

---

## Visual Quality & Verification Checklist

- [x] **Option B Art Bible Preserved:** Exact approved Option B Base Helmet, Battlizer Dragon Helmet, and Magi Staff Sword; crisp `#05070C` outlines; 4-tone cel shading; transparent RGBA (`alpha=0` corners).
- [x] **True Full-Body Articulation:** Head tilt, torso lean/yaw, independent elbows/shoulders/fists, 2-bone IK legs/knees/boots, footwork lunges, high kick, airborne jumps, knockback slide, S-curved cape, and articulated Battlizer dragon wings.
- [x] **Zero Frame Clipping:** Verified across peak airborne frames (Ultimate `F14/F21`, Combo `F24`, Mode Transform `F24`) and weapon follow-throughs (`F15/F20`).
- [x] **VFX Preservation + Dynamic Anchor Sync:** Every approved Mystic Red VFX recipe retained and verified rendering visible pixels in `PixelVfxBuffer`, with live per-frame weapon-tip/hand/shield tracking proven via unit test.
- [x] **Automated Integrity Verification:** All 23 PNG sheets verified for exact grid dimensions, transparent corners, exact MD5 checksums, and non-stationary anchor trajectories in `RangerSagaComprehensiveOverhaulRobolectricTest`.

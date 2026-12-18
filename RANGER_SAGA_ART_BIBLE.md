# RANGER SAGA — MASTER ART BIBLE & VISUAL ARCHITECTURE STANDARDS (v2.7 Consolidated)

This document is the **single authoritative visual, animation, VFX, equipment-presentation, and UI layout standard** for **Ranger Saga**. It is governed at the highest level by **Two Supreme Foundational Laws** that apply unconditionally to every character sprite, mode change, battlizer, weapon, helmet icon, Zord, VFX sheet, animation sheet, and UI asset created for the game. Version `v2.7` preserves all approved Option B visual, VFX, equipment, and UI standards verbatim while establishing **Individually Illustrated Animation Production** and **Separate Technical vs. Artistic Approval Gates** as the authoritative character animation standard.

---

## 0. SUPREME FOUNDATIONAL LAWS OF THE RANGER SAGA ART BIBLE

### LAW I — THE "NO INTERPRETATION" LAW (ZERO ARTISTIC DEVIATION & ZERO HALLUCINATION)
1. **Approved Art Style Only**: We ONLY ever render in the locked, approved **Option B — Classic 1990s CPS-2 / Neo Geo Super-Deformed Arcade Chibi Pixel-Art** style with the approved Ranger Saga standards. Realistic 6-to-8-head comic/poster proportions, soft digital paint, vector art, or dark poster-grid "character sheet" cards with baked-in text labels are strictly prohibited.
2. **100% Canonical Reference Fidelity**: Never reinterpret, improvise, modernize, or substitute any part of a Ranger's suit, mode change/battlizer form, or signature weapon/gun:
   - **Suit & Form Fidelity**: Every helmet contour, brow crest, visor shape, mouthplate grille, chest emblem, color block, cuff rib, shoulder wing/turbine pod, chest searchlight cannon, forearm cowl shield, and shin greave must match the canonical reference photographs provided by the user with zero invented geometry.
   - **Weapon & Gun Fidelity**: Never invent generic fantasy swords, lightning blades, or non-canonical weapons when a Ranger's canonical weapon/gun is specified. If the reference is the **Drive Defender Gun (Blaster Mode)**, both the Ranger's right hand and the isolated weapon sprite must depict the exact Drive Defender Gun (white barrel housing with horizontal crimson stripe, black upper carry-handle rail, corrugated metallic silver top hose, circular gold rotary side dial with red center core, and angled black/red pistol grip with lower silver trigger-guard strut).
3. **Mandatory Dual-Anchoring During Generation**: Whenever generating any new character, battlizer, weapon, or helmet asset, the generation call MUST pass **both**:
   - An existing locked Option B production sprite from `app/src/main/res/drawable-nodpi/` (e.g., `img_ranger_spd_blue_option_b.png`, `img_ranger_turbo_blue_centurion_option_b.png`, `img_weapon_spd_blue_option_b.png`, `img_helmet_spd_blue_option_b.png`) to lock the exact 2.2-head chibi proportion, pixel outline weight, and pose; AND
   - The user's canonical reference photograph(s) to lock the exact suit, armor form, and gun/weapon details.

### LAW II — THE "RANGER SAGA SPECIFICATION SUPREMACY" LAW (100% GAME-READY COMPLIANCE)
1. **Built Exclusively for Ranger Saga**: Every asset created is engineered specifically for direct integration into the game **Ranger Saga** and MUST always follow the user's set specifications, technical standards, and gameplay expectations without exception.
2. **Mandatory Game-Ready Asset Package Deliverables**:
   - **Isolated Option B Character Sprite (`1024×1024` 1:1 Transparent RGBA PNG)**: Super-deformed 2.2-head arcade chibi Ranger in combat-ready stance (oversized helmet occupying ~45% of total height, left fist raised, right hand gripping signature weapon/gun, wide planted chibi boots), centered on a `100%` transparent (`alpha = 0`) canvas in final integrated form *(approval drafts may be presented on clean isolated white/transparent backgrounds prior to extraction, but shipped `res/drawable-nodpi/` assets must have full 2-stage negative-space transparency)* with **zero text, zero labels, zero grid lines, and zero framing boxes**.
   - **Isolated Option B Mode Change / Battlizer Sprite (`1024×1024` 1:1 Transparent RGBA PNG)**: Built directly on the same 2.2-head chibi Ranger base with the exact canonical Battlizer/Mode Change armor assembly and canonical weapon/gun, cleanly isolated with zero text or borders.
   - **Isolated Option B Signature Weapon Sprite (`512×512` / `1024×1024` 1:1 Transparent RGBA PNG)**: Horizontal side-profile arcade pixel-art sprite of the exact signature gun/weapon cleanly isolated with zero hands, zero text, and zero borders.
   - **Isolated Option B Helmet Bust Icon (`256×256` / `540×540` 1:1 Transparent RGBA PNG)**: 3/4 right-facing rounded chibi helmet bust icon cleanly isolated with zero shoulders, zero torso, and zero text.
3. **Visual Proof First in All Approval Documents**: Every approval document MUST embed the rendered PNG sprite photos at the very top of the document using verified artifact paths so the user can visually inspect compliance with Law I and Law II immediately.

---

## 1. Option B — Classic 1990s CPS-2 / Neo Geo Arcade Chibi Character, Weapon & Helmet Standard

All playable Rangers, In-Battle Mode Changes, Battlizers, Villains, Bosses, and Giant Entities follow the locked **Option B — Classic 1990s Arcade Chibi** standard:

1. **Proportions & Silhouette**:
   - **Humanoid Rangers & Villains**: `2.2–2.5 head` super-deformed heroic arcade chibi proportions (oversized expressive helmet ~45% of character height, compact stocky torso, broad gauntlets, chunky planted boots, left fist raised, right hand gripping signature weapon/gun) matching `img_ranger_spd_blue_option_b.png` and `img_ranger_turbo_blue_option_b.png`.
   - **Battlizers & Heavy Armor Forms**: Same `2.2–2.5 head` super-deformed chibi base with expanded `1.18×–1.35×` shoulder/wingspan envelope housing canonical mechanical pauldrons, VTOL rotor pods, chest searchlight cannons, forearm shields, and heavy leg greaves matching `img_ranger_turbo_blue_centurion_option_b.png` and `img_suit_mystic_red_battlizer_option_b.png`.
   - **Zords, Megazords & Giant Bosses**: Colossal mecha/kaiju scale rules (`144px–156px` base reference span) anchored to glowing floor pedestals.
   - **Battlefield Scale Uniformity (`ApprovedRangerArtworkRegistry` & `HdSpriteAnimationRegistry.resolveRangerDrawScale`)**: Non-Auric Tier B Rangers render to canonical idle footprint fractions (`CANONICAL_RANGER_WIDTH_FRACTION = 0.690`, `CANONICAL_RANGER_HEIGHT_FRACTION = 0.758`), with `zeo_auric` governed by `AuricConquerorRules.RANGER_SCALE_MULTIPLIER`.
2. **Master Canvas, Sprite-Sheet & Resolution Rules**:
   - **Full Character / Battlizer Master PNG**: `1024×1024` native transparent RGBA pixel-art PNG stored in `res/drawable-nodpi/` and decoded with `inScaled = false` and `FilterQuality.None` (nearest-neighbor).
   - **Packed HD Animation Sprite-Sheet Atlas (`HdAtlasSheetMeta`)**: Transparent RGBA pixel-art atlas (`res/drawable-nodpi/` or future asset-pack storage) decoded with `inScaled = false` and rendered with `FilterQuality.None`. Current legacy/baseline sheets use a strict row-major uniform `256×256` cell grid (`col = frameIndex % columns`, `row = frameIndex / columns`), tracked by verified hash, `frameCount`, `nominalFps`, and `decodedBytesRgba8888`. Future modernized illustrated sequences may additionally use **trimmed, tight-packed frame-rect atlases** (storing exact source rects + per-frame pivot offsets to eliminate empty transparent padding without altering a single pixel of visual detail) once supported by the upgraded animation loader (see `/PHASE_3C_ANIMATION_PIPELINE_ARCHITECTURE.md`).
   - **Extracted Signature Weapon Master PNG**: `512×512` (or `1024×1024`) transparent RGBA PNG stored in `res/drawable-nodpi/`.
   - **Extracted Helmet Bust Icon PNG**: `256×256` (or `540×540`) transparent RGBA PNG cropped to the canonical helmet bounds (`OpaqueHelmetBounds`).
3. **Outlines, Shading, Slate-Blue Shadows & Transparency**:
   - **Outer & Structural Outlines**: Crisp `2px` dark black-ink pixel outline (`#05070C`) with `1px` interior panel/seam lines; anti-aliased edge feathering or washed-out gray/colored outlines are prohibited.
   - **4-Tone Cel-Shaded Color Ramps with Slate-Blue Shadows**: Every material (spandex, metallic silver/gold armor, visor glass, energy blades) uses a strict 4-step ramp:
     1. *Specular Highlight* (crisp `1px–2px` arcade edge catch-light)
     2. *Primary Base Tone*
     3. *Mid-Shadow Tone*
     4. *Deep Core Shadow*
     White, silver, neutral, and shaded surfaces use **cool slate-blue shadows** (e.g., slate-blue/navy mid and core tones such as `#94A3B8` / `#475569` / `#1E293B` rather than muddy warm grays or flat pure-black fills), preserving CPS-2 / Neo Geo comic depth while remaining distinct from `#05070C` ink outlines.
   - **2-Stage Enclosed Negative-Space Transparency**: Both exterior background pixels AND enclosed interior negative-space gaps (between arms and torso, between legs, and inside weapon guards/hoses) must be `100%` transparent (`alpha = 0`).
   - **Ground-Pinned Boot Baseline & Anchors (`HdPivotPoint`)**: All humanoid character sprites anchor to the canonical foot/boot baseline (`normalizedX = 0.50`, `normalizedY = 236 / 256` [`0.922f`], `groundAlignY = 236 / 256`); heavy Zord anchors such as `zord_dragonzord` use `normalizedX = 0.50`, `normalizedY = 238 / 256` [`0.930f`] (`referenceScale = 1.18f`) so units never float or jitter across frames.

---

## 2. Global 12-State Character Animation Standard & Runtime State Contract (`CharacterAnimationStateMachine` & `HdSpriteAnimationCore`)

Characters must never rely on a static single pose or isolated attack frame. All combat-capable entities operate on the unified **12-State Character Animation Lifecycle** (`CharacterCombatAnimState`):

| State ID | State Name | Scene Context | Key Visual & Timing Requirements |
| :--- | :--- | :--- | :--- |
| `01` | `NEUTRAL_IDLE` | Menus, Roster, Codex, Terra Venture, Tower Preview Pods | Natural breathing, subtle weight shifts, relaxed weapon posture; never uses combat lunges or combat VFX overlays. |
| `02` | `COMBAT_READY_IDLE` | Active Battle Stage | Lowered fighting stance, guard raised, rhythmic breathing & secondary armor/turbine motion; units never freeze while awaiting their turn. |
| `03` | `ATTACK_WIND_UP` (`ATTACK_ANTICIPATION`) | Battle Action (`0.00–0.20` runtime / `~0.00–0.22` sheet) | Coiled anticipation, rear weight shift, weapon draw or muzzle charge before strike release. |
| `04` | `ACTIVE_STRIKE` (`ATTACK_EXECUTION_IMPACT` / `SPECIAL_ULTIMATE_EXECUTION`) | Battle Action (`0.20–0.54` runtime) | Full forward extension, slash arc / thrust / recoil frame synchronized with the exact VFX spawn frame (`isImpactFrame`). |
| `05` | `FOLLOW_THROUGH` | Battle Action (`0.54–0.78`) | Post-impact extension, momentum settle, and secondary cape/turbine/armor follow-through. |
| `06` | `RECOVERY` (`RECOVERY_TRANSITION`) | Battle Action (`0.78–1.00`) | Crisp return from strike extension back into `COMBAT_READY_IDLE`. |
| `07` | `HIT_REACTION` (`DAMAGE_REACTION`) | Struck by Enemy | Knockback recoil tilt, torso compression, and brief white/amber arcade impact flash. |
| `08` | `BLOCK_OR_PARRY` (`BLOCK_PARRY_REACTION`) | Guard / Damage Mitigation | Braced defensive posture, weapon/shield raised across chest, golden guard tint. |
| `09` | `DODGE_OR_EVADE` (`DODGE_EVASION_REACTION`) | Evasion / Sidestep | Rapid lateral backstep with cyan arcade afterimage ghost trail. |
| `10` | `STATUS_REACTION` | Afflicted by Status | Postural modification (slumped for `SLEEP`, jitter for `STUN`/`LOCKDOWN`, hunched for `BURN`/`POISON`) paired with persistent status VFX. |
| `11` | `VICTORY_POSE` (`VICTORY_STATE`) | Wave / Battle Clear | Heroic weapon flourish or signature salute at battle completion. |
| `12` | `DEFEAT_OR_KO` (`DEFEAT_STATE`) | HP Reaches `0` | Collapse / kneel / systems-shutdown posture with desaturated fade (`holdLastFrame = true`). |

### Runtime Animation IDs, Triggers, Frame Ordering & Timing Contract
All production sprite sheets and playback controllers must preserve the existing runtime integration contracts in `HdSpriteAnimationCore` and `HdSpriteAnimationRegistry`:
- **Entity Taxonomies & State Key IDs (`HdAnimStateKey`)**:
  - **Rangers (`HdRangerAnimState`)**: `ranger_standard_idle`, `ranger_battle_idle`, `ranger_basic_grid_attack`, `ranger_weapon_attack`, `ranger_unique_ability`, `ranger_ultimate_ability`, `ranger_hit_reaction`, `ranger_block_reaction`, `ranger_combo_sequence`, `ranger_victory`, `ranger_defeat`, `ranger_mode_transform`, `ranger_entrance`, `ranger_roll_call`. *(Mandatory 9-state core floor: `STANDARD_IDLE`, `BATTLE_IDLE`, `BASIC_GRID_ATTACK`, `WEAPON_ATTACK`, `UNIQUE_ABILITY`, `ULTIMATE_ABILITY`, `HIT_REACTION`, `VICTORY`, `DEFEAT`.)*
  - **Zords (`HdZordAnimState`, 10 states)**: `zord_idle_mechanical`, `zord_battle_stance`, `zord_movement_walk`, `zord_basic_attack`, `zord_tail_attack`, `zord_drill_attack`, `zord_special_attack`, `zord_hit_reaction`, `zord_victory`, `zord_defeat_shutdown`.
  - **Megazords (`HdMegazordAnimState`, 7 states)**: `megazord_idle_reactor`, `megazord_battle_guard`, `megazord_heavy_strike`, `megazord_weapon_finisher`, `megazord_hit_reaction`, `megazord_victory`, `megazord_shutdown`.
  - **Enemies & Bosses (`HdEnemyAnimState`)**: 12 standard keys (`enemy_idle`, `enemy_alert_ready`, `enemy_basic_attack`, `enemy_telegraph_charge`, `enemy_special_ability`, `enemy_guard_shield`, `enemy_mechanic_interact`, `enemy_interrupt_stagger`, `enemy_vulnerable_exposed`, `enemy_hit_reaction`, `enemy_defeat`, `enemy_spawn_drop`) plus 7 Boss/Giant keys (`boss_intro_taunt`, `boss_phase_transition`, `boss_env_synchronize`, `boss_ultimate_finisher`, `boss_giant_sweep`, `boss_giant_beam`, `boss_giant_collapse`) and `boss_angry_ear_sparks`.
- **Triggers, State Transitions & Playback (`HdAnimSequenceMeta` & `HdSpriteAnimController`)**:
  - State selection triggers resolve through `HdSpriteAnimationRegistry.resolveRangerState`, `resolveZordState`, `resolveEnemyState`, and `CharacterAnimationStateMachine.resolveState` without requiring changes to combat gameplay logic.
  - Attack sheets play monotonically across their full `0..1` normalized range during the active combat VFX attack window (`vfxProgress / 0.78f`), hit reactions map `(vfxProgress - 0.22f) / 0.54f`, and idles pace monotonically by authored `totalDurationMs = sum(frame.durationMs)`.
  - Every sequence specifies `nominalFps`, per-frame `durationMs`, `looping` (`true` for idles/walk/roar victory loops), `holdLastFrame` (`true` for `DEFEAT` / `DEFEAT_SHUTDOWN` / `ROLL_CALL`), optional `nextStateKey` (typically returning one-shot actions to `ranger_battle_idle` / `zord_battle_stance`), `HdMotionWeightProfile` (`AGILE_MARTIAL`, `HEAVY_MECHANICAL`, `COLOSSAL_TITAN`), and `HdAnimTransitionRule`.

### Battle Speed Control Standard (`1× / 2× / 3×`)
- Positioned immediately to the **left** of the `AUTO` Battle button (`battle_speed_button`).
- Cycles `1× → 2× → 3× → 1×`, scaling animation delta clocks, VFX durations, and turn presentation delays proportionally without altering combat calculations, hit counts, or status rules.
- Persists across waves, phases, and Zord transitions within a combat session.

---

## 3. 5-Pass Cel-Shaded Arcade Pixel-Art Combat VFX & Persistent Status Standard

All combat visual effects are managed exclusively through `CombatVfxRegistry`, `CombatVfxManager`, `PixelVfxEngine` (`PixelVfxCompositor` 9-layer pipeline), and `HdPixelVfxCanvasRenderer`. Soft vector blurs, low-opacity procedural circles, and generic geometric placeholders are strictly prohibited.

1. **5-Pass Cel-Shaded Sprite Sheet Architecture (`1024×256`, 4 Frames of `256×256` & Approved `vfx_sheet_*.png` Packs)**:
   - **Pass 1**: `1px` Outer Dark Ink Pixel Outline (`#05070C`) framing every slash arc, projectile, beam, and explosion cluster.
   - **Pass 2**: Deep Saturated Outer Energy Body / Shadow Rim.
   - **Pass 3**: Primary Mid-Tone Elemental / Energy Body.
   - **Pass 4**: High-Contrast Specular Highlight Ridge (`2px` stepped pixel clusters).
   - **Pass 5**: White-Hot Energy Core (`#FFFFFF`) at the focal line of slashes, muzzle flashes, beams, and detonation centers.
   - **Approved VFX Sheet Packs (`CombatVfxRegistry`)**: Both `1024×256` 4-frame sheets and existing verified transparent RGBA8888 `vfx_sheet_*.png` sheets (`vfx_sheet_hit_spark`, `vfx_sheet_sword_slash`, `vfx_sheet_dagger_flurry`, `vfx_sheet_heavy_cleave`, `vfx_sheet_spear_thrust`, `vfx_sheet_energy_bolt`, `vfx_sheet_energy_sphere`, `vfx_sheet_energy_beam`, `vfx_sheet_elem_*`, `vfx_sheet_heal_*`, `vfx_sheet_shield_*`, `vfx_sheet_zord_*`, `vfx_sheet_megazord_finisher`, `vfx_sheet_defeat_dissolve`, `vfx_sheet_victory_burst`) are preserved verbatim with exact frame grids and visual centers.
2. **Weapon-Class & Element Differentiation**:
   - **Slashes (`vfx_sheet_slash_*` / `vfx_sheet_sword_slash` / `vfx_sheet_heavy_cleave`)**: Multi-frame crescent blade ribbons with tapered tips, cross-sparks, and follow-through trails.
   - **Blasters & Lasers (`vfx_sheet_blaster_*`, `vfx_sheet_laser_*`, `vfx_sheet_energy_bolt`, `vfx_sheet_energy_beam`)**: Distinct muzzle burst, high-velocity pixel bolt/beam core with trailing ionized motes, and directional impact shatter.
   - **Missiles & Explosions (`vfx_sheet_missile_*`, `vfx_sheet_explosion_*`, `vfx_sheet_zord_explosion`)**: Physical warhead silhouette with thruster exhaust plume, smoke pockets, and stepped pixel fireball detonation.
   - **Zord & Megazord Finishers (`vfx_sheet_zord_*`, `vfx_sheet_finisher_*`, `vfx_sheet_megazord_finisher`)**: Heavy mechanical scale, wider beam apertures, cockpit lightning arcs, and seismic ground shockwaves.
3. **Character-Attached Persistent Status VFX**:
   - Active status effects render directly on the afflicted character sprite (`drawPersistentCharacterAttachedStatusEffect`) until the status expires:
     - **Head-Anchored**: `SLEEP` (rising pixel `Z-z-z` & dream bubbles), `STUN` (orbiting pixel stars & lightning), `SILENCE` / `ENERGY_DISRUPTION` (crossed signal-jam rune).
     - **Torso-Anchored**: `BURN` (flickering 4-tone pixel flames & embers), `POISON` (rising toxic bubbles & droplets), `ARMOR_BREAK` (shattered plate chevron & fracture lines), `SHIELD` (hexagonal pixel energy dome), `CORRUPTION` (void tendrils).
     - **Foot/Full-Body-Anchored**: `COMBAT_LOCKDOWN` & `GRID_SUPPRESSION` (clamping energy shackles & gravity rings).

---

## 4. In-Battle Mode Change & Battlizer Transformation Standard

1. **Active Combat Transformations Only**:
   - Non-transformation cosmetic suits are retired. Every alternate suit form in Ranger Saga represents an authentic **In-Battle Mode Change** or **Battlizer Transformation** triggered at `100%` Mode Change Charge (`ModeChangeCatalog`) or via weapon-linked Megazord synergy.
2. **Color-Themed Season Pass Rank 200 Battlizer Selection Vault**:
   - Each of the 6 Color-Themed Season Passes (`COLOR_RED`, `COLOR_BLUE`, `COLOR_GREEN`, `COLOR_YELLOW`, `COLOR_BLACK`, `COLOR_GOLD`) runs across 200 ranks (`125 XP/rank`) and culminates at **Rank 200** in a **3-Choice Battlizer Selection Vault** (`ColorSeasonPassCatalog`).
   - Unlocking a Battlizer from its corresponding Color Season Pass permanently unlocks that Ranger's in-battle Battlizer Mode Change and Option B Battlizer sprite package.

---

## 5. Source-Specific Prefix Weapon Organization Standard (`PrefixWeaponPolicyRegistry`)

Every prefix weapon in Ranger Saga is bound to its authoritative acquisition source (`PrefixWeaponSource`) and displayed **exclusively** in that system's dedicated weapon-viewing UI with **zero purchasing functionality** (`allowsPurchaseInSourceView = false`):

1. **Grid Dungeons (`PrefixWeaponSource.GRID_DUNGEON`)**:
   - Displays **only** `Machine` Modified weapons and `Lunar Forge` Grid Dungeon Challenge Mode weapons inside the preserved Grid Dungeon Weapon Armory (`DungeonInventoryPanel`).
   - Excludes all Special Ops and Mastered weapons.
2. **Special Ops (`PrefixWeaponSource.SPECIAL_OPS`)**:
   - Displays **only** `Black-Ops` mission-assigned prefix weapons and Solo Arena exclusive `Black Saba` inside the integrated Special Ops Black-Ops Weapon Collection view (`specops_tab_weapons`).
3. **Terra Venture (`PrefixWeaponSource.TERRA_VENTURE_MASTERED`)**:
   - Displays **only** Morphin Master `Mastered` prefix weapons (earned at Sanctuary Levels 25, 55, and 85 across the 6 Council Masters) inside the Terra Venture Mastered Weapons Armory blade (`tv_tab_mastered_weapons`).

---

## 6. Earth Prime Xbox 360 Slim Blades & Battle Tower Diorama Window Standard

All Battle Towers use the unified **Xbox 360 Slim Blades** horizontal dashboard (`EarthPrimeBladesContainer` with `alwaysShowSelectorPills = true`):

1. **Flanking Metallic Side Blades & Top Utility Bar**:
   - Curved metallic side blades on the left and right edges allow instant horizontal blade switching while keeping the central viewport spacious on mobile screens.
2. **Bespoke 16:9 CPS-2 / Neo Geo Ambient Backdrop (`TowerBladeAmbientBackdrop`)**:
   - Each tower has a slow-drifting 16:9 pixel-art environment vista behind a deep readability gradient vignette and rising energy motes.
3. **Interactive Centerpiece Diorama Window (`TowerBladeAnimatedWindow`)**:
   - **Left Stage**: Live animated Option B Featured Ranger sprite on a glowing tactical floor pad (with Battlizer / Mode Change preview support).
   - **Right Stage**: Active Zord Ready Pod + Quick-Access Floor Milestones button.
   - **Bottom Overlay**: Segmented 100-Floor Progress Bar with illuminated checkpoint markers.
4. **Below-Window Action Stack**:
   - **Floor Reward Projection Strip**: Horizontal canonical resource chips (`+Power Coins`, `+Morphin Crystals`, `+Pass XP`, `+Zord Materials`, `+Color Crystals`, `+Featured Ranger Shards`).
   - **Tower Battle Pass / Feature Card**: Single clean bottom button opening the `TowerBattlePassModal` (200-rank track + floor milestones) and the primary `LAUNCH FLOOR` CTA button.

---

## 7. Canonical Reference Sheet — Blue Operation Overdrive Ranger (`overdrive_blue`) & Hovertek Rotor Battlizer (`suit_overdrive_blue_battlizer`)

### A. Visual Reference & Rendered Option B Asset Files (Locked in Workspace)
- **Base Suit Reference (3-View Turnaround)**: `/public/assets/aistudio/proo-rgrs-blue_4c200395.png`
- **Signature Gun Reference (Drive Defender Blaster & Sword Modes)**: `/public/assets/aistudio/proo-ar-drivedefender_0b411153.jpg`
- **Hovertek Cycle Vehicle Reference (`03` VTOL Gyro-Cycle)**: `/public/assets/aistudio/s-l1200_c7ea9587.webp`
- **Battlized Mode Change Reference (Hovertek Cycle Sonic Rotor Battlizer Armor)**: `/public/assets/aistudio/s-l1200__1__5ab8e940.webp`
- **Option B Chibi Base Ranger Sprite (`1024×1024`)**: `/src/assets/images/overdrive_blue_option_b_chibi_ranger_1796262686442.jpg`
- **Option B Chibi Hovertek Battlizer Sprite (`1024×1024`)**: `/src/assets/images/overdrive_blue_option_b_chibi_battlizer_1796262750042.jpg`
- **Option B Isolated Drive Defender Gun Sprite (`1024×1024`)**: `/src/assets/images/overdrive_blue_option_b_drive_defender_gun_1796262693555.jpg`
- **Option B Isolated Helmet Bust Icon (`540×540`)**: `/.aistudio/artifacts/brain/be8654a2-fbe3-430a-b955-30da1c3ad979/overdrive_blue_rendered_ranger_closeup.png`
- **Tower 7 Blade Layout Mockup (with Option B Chibi Sprites)**: `/.aistudio/artifacts/brain/be8654a2-fbe3-430a-b955-30da1c3ad979/overdrive_blue_tower_blade_layout_mockup.png`

### B. Color Palette & Anatomical Landmarks (Strictly Enforced Under Law I & Law II)
- **Primary Cobalt Overdrive Blue**: `#1546A0` (Highlight `#3B82F6`, Mid-Shadow `#0F2E6B`, Deep Shadow `#08193B`)
- **Stark Center Torso & Inner-Leg White**: `#F8FAFC` (Mid-Shadow `#CBD5E1`, Deep Shadow `#64748B`)
- **Ribbed Brushed Titanium Silver (Epaulettes, Cuffs, Belt, Mouthplate, Rotor Blades)**: `#E2E8F0` (Highlight `#FFFFFF`, Mid-Shadow `#94A3B8`, Deep Shadow `#475569`)
- **Compass Needle & Drive Defender Crimson Accent**: `#EF4444`
- **Drive Defender Rotary Dial Gold**: `#F59E0B`
- **Sonic Rotor / Hydro-Vortex Cyan VFX Glow**: `#38BDF8`
- **Base Suit Landmarks (`overdrive_blue`)**:
  - 2.2-head super-deformed Option B chibi proportions matching `img_ranger_spd_blue_option_b.png`.
  - Aerodynamic cobalt helmet with black wrap-around visor, silver winged brow crest with central crest emblem and amber-orange corner headlamps, and 3-slit silver mouthplate grille.
  - Bold vertical white center torso stripe extending down the inner legs, housing the metallic silver oval Operation Overdrive Compass Crest with diagonal red/black needle.
  - 3-ribbed metallic silver shoulder epaulettes, 3-ribbed silver wrist and boot cuffs, silver belt buckle, raised left fist, and right hand gripping the **Drive Defender Gun (Blaster Mode)**.
- **Hovertek Cycle Battlizer Mode Change Landmarks (`suit_overdrive_blue_battlizer`)**:
  - Built on the exact same 2.2-head Option B chibi Blue Operation Overdrive Ranger base.
  - Wide horizontal cobalt-blue wing pauldrons extending left and right from the shoulders, housing **twin circular metallic silver multi-blade VTOL turbine fans** with front silver intake clamp blocks (`s-l1200__1__5ab8e940.webp`).
  - Reinforced cobalt sternum chest harness with **dual forward-pointing silver cylindrical searchlight cannons**, leaving the vertical white center torso stripe and silver belt buckle visible below.
  - Heavy vertical cobalt-blue mechanical **thruster shin-guard greaves** clamped over both lower legs and chibi boots.
  - Left-forearm **white-and-cobalt Hovertek Cycle nose-cowl fairing shield** with blue/black front chevron and an integrated lower circular blue-rimmed silver turbine rotor wheel.
  - Right hand grips the canonical **Drive Defender Gun (Blaster Mode)** (`proo-ar-drivedefender_0b411153.jpg`)—zero invented fantasy swords.

### C. System Integration Specifications
1. **Blue Season Pass Track (`SeasonPassTrackId.COLOR_BLUE`) Tie-In**:
   - Populates **Slot 1 (`BattlizerChoiceSlot.Implemented`)** of the **Blue Battlizer Selection Vault** (Rank 200 Final Reward of `COLOR_BLUE`):
     - `battlizerId`: `"suit_overdrive_blue_battlizer"`
     - `rangerId`: `"overdrive_blue"`
     - `title`: `"Hovertek Sonic Rotor Battlizer"`
     - `subtitle`: `"Blue Operation Overdrive Battlizer • Unlocks Dax Lo's in-battle Hovertek VTOL Turbine Mode Change."`
2. **Dedicated Battle Tower (`BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE`)**:
   - **Title**: `"Tower 7: Hartford Overdrive Gyro-Spire"`
   - **Vertical Blade Tab Label**: `"OVERDRIVE"`
   - **Floors & Checkpoints**: `100 Floors • Saved Checkpoints Every 10 Floors`
   - **Featured Ranger**: `"overdrive_blue"` (Dax Lo — Blue Operation Overdrive Ranger)
   - **Blade Palette**: Cobalt Overdrive Blue (`#2563EB`) primary accent, Sonic Rotor Cyan (`#38BDF8`) secondary accent, Deep Gyro-Hangar Navy (`#0B1D3A` → `#081326` → `#050B16`) body gradient.

---

## 8. Ranger Animation & Character Identity Standards (Mandatory Quality Standard)

### 1. Core Principle: Every Ranger Must Feel Like Themselves
- Ranger animations must faithfully represent the individual character, their fighting style, personality, weapons, abilities, and established combat identity.
- Animations must never be treated as interchangeable movements that can simply be assigned to different Rangers.
- A Ranger's animation set must be recognizable through movement and choreography alone, even with VFX turned completely off.

### 2. Character-Specific Choreography
- Every Ranger requires choreography designed around their established moveset and fighting style:
  - Established fighting style, normal combat stance, signature attacks/techniques, characteristic movement & body language, primary and secondary weapons, per-move weapon requirements, physical handling/transitions between weapons, and distinctive ultimates.
- Basic attacks, weapon attacks, unique abilities, Grid Power attacks, and ultimate abilities must each reflect the actual Ranger's fighting identity—never generic choreography copied from another Ranger just because two weapons share a category.

### 3. Weapon Accuracy, Grip & Attack Requirements
- Every attack and animation must show the exact weapon(s) required for that move—matching weapon identity, weapon count, correct hand assignment, natural grip/finger placement, wrist/forearm/elbow/shoulder alignment, and continuous weapon-to-hand attachment.
- Zero floating, sliding, duplicated, disconnected, or clipping weapons.
- Transitions between unarmed/melee/blaster/mode/ultimate must feel physically believable; sheathed weapons, holsters, scabbards, and stored equipment must match current equipped/drawn state (e.g., an empty scabbard must never display a duplicated weapon hilt while that weapon is drawn in hand).

### 4. Idle, Movement & Character Personality
- Every Ranger's `STANDARD_IDLE`, `BATTLE_IDLE`, `HIT_REACTION`, `DEFEAT`, and `VICTORY` must express their personality through stance, weight distribution, guard position, breathing cadence, cape/equipment response, and demeanor—distinct per Ranger.

### 5. Full-Body Articulation & Physical Continuity
- Animations must exhibit full-body articulation (head, shoulders, arms, elbows, wrists, torso, hips, knees, legs, feet weight transfer, weapon follow-through, cape/armor).
- Static cutouts shifted between frames, frozen limbs, disconnected weapons, floating feet, or rotate/scale-only motion are strictly prohibited.

### 6. Six-Stage Attack Choreography Structure
- Attack sequences must progress clearly through six stages:
  1. **Preparation**
  2. **Anticipation**
  3. **Execution**
  4. **Impact / Discharge**
  5. **Follow-Through**
  6. **Recovery**
- Each distinct attack must feature distinct physical movement rather than changing only VFX, color, or direction.

### 7. Animation and VFX Separation
- `PixelVfxEngine` VFX enhances performance and must never substitute for swings, punches, kicks, aiming, firing recoil, weapon transitions, or body choreography.
- Every attack, stance, hit, victory, and defeat must read clearly with VFX disabled; impact/muzzle VFX must align cleanly with physical contact or barrel discharge frames.

### 8. Reference Accuracy Before Production
- Always inspect show references before creating or revising Ranger animations, distinguishing canonical inventory vs equipped weapons vs temporary/per-move weapons.
- Rangers must remain **fully suited and helmeted** at all times; civilian or morphing animations are strictly excluded.

### 9. Individual Ranger Animation Approval
- *"A technically passing animation is not automatically an approved animation."*
- Every Ranger is evaluated individually for: recognizable identity without VFX, per-move weapon accuracy, natural hand attachment & weapon transitions, full-body grounded articulation, distinct 6-stage attack choreography, personality-driven idle/victory/defeat, zero clipping/duplication, and visual clarity across `1×`, `2×`, and `3×` combat speeds.

### 10. Final Standard
- Animations must never simply fulfill frame counts or act as vehicles for VFX; every completed Ranger moves, handles weapons, fights, recovers, and celebrates authentically as that exact character.

---

## 9. ILLUSTRATED SPRITE ANIMATION PRODUCTION & QUALITY ASSURANCE STANDARD (v2.7 AUTHORITATIVE)

This section establishes the **permanent illustrated sprite animation production, character identity, movement quality, weapon-continuity, two-gate approval, and AI compliance contract** governing all future character and Zord animation authoring and revision work in Ranger Saga. The objective is for Rangers, Zords, and villains to move with the weight, crispness, and expressive pose readability of **professionally animated 1990s arcade fighting-game characters** (CPS-2 / Neo Geo Pocket Fighter craftsmanship) while remaining 100% faithful to each character's approved Option B master artwork.

### A. Character Identity Preservation (Authoritative Master Lock)
- Approved character master sprites in `ApprovedRangerArtworkRegistry` (e.g., `img_ranger_mmpr_green_option_b.png` and all locked Option B `res/drawable-nodpi/` PNGs) together with verified show-accurate photographs are the **non-negotiable visual source of truth**.
- Production sessions must **never** redesign, reinterpret, resize, distort, or substitute helmets, visors, mouthplates, chest emblems, Dragon Shields, armor plates, belts, holsters, boots, signature weapons, or `2.2–2.5` head Option B chibi proportions while producing animation poses.
- Every frame (`0 .. frameCount - 1`) must remain immediately recognizable as the exact approved character with crisp pixel boundaries, `2px #05070C` dark outlines, `1px` interior panel lines, 4-tone cel shading with cool slate-blue shadows, and `100%` transparent (`alpha = 0`) exterior and enclosed negative spaces—with zero blur, zero soft airbrushed gradients, and zero 3D-rendered look.
- **Strictly Suited & Helmeted Rule**: Rangers remain **100% fully suited and helmeted on every frame** across all combat, idle, victory, defeat, entrance, roll call, and in-battle Mode Change sequences. Civilian identities and human-to-Ranger morphing animations are strictly prohibited.
- Presented battlefield scale must honor Tier B idle uniformity (`0.690` width × `0.758` height fraction unless governed by an explicit multiplier such as `AuricConquerorRules.RANGER_SCALE_MULTIPLIER`).

### B. Illustrated Animation Production Standard (Primary Method)
Ranger Saga transitions permanently to **individually illustrated character animation poses and sequences**:
1. **Individually Illustrated Poses Are Primary**: Every finished character animation pose must be deliberately illustrated—or artistically hand-corrected frame by frame—so every silhouette, fold, limb angle, perspective turn, and weapon grip reads like authentic 1990s 2D arcade pixel art.
2. **Deliberate Key Poses & Consistent Transitions**: Every action is anchored by deliberate, expressive **key poses** covering the complete physical arc (harmonized with Section 8.6's 6-stage structure and `CharacterAnimationStateMachine` combat phases):
   - **Anticipation** — Coiled preparation, clear weight shift onto planted/rear foot, shoulder/hip torque, weapon draw or energy gather (`ATTACK_ANTICIPATION`).
   - **Execution** — Explosive strike drive, lunge, aerial snap, aiming lock, or directional commitment (`ATTACK_EXECUTION_IMPACT` / `SPECIAL_ULTIMATE_EXECUTION`).
   - **Impact** — Peak extension, blade/strike contact, or muzzle/energy discharge pose aligned precisely to `isImpactFrame` and `vfxAnchorX` / `vfxAnchorY`.
   - **Follow-Through** — Post-impact arc continuation, recoil absorption, weapon carry-through, and secondary armor/cape/tail momentum (`FOLLOW_THROUGH`).
   - **Recovery** — Balanced weight settle returning smoothly and believably into the canonical fighting stance (`RECOVERY_TRANSITION` -> `COMBAT_READY_IDLE`).
   Transitional / in-between frames connecting these key poses must preserve anatomy, silhouette volume, palette, lighting direction, and equipment continuity.
3. **Frame-by-Frame Element Redrawing Permitted**: Redrawing individual body parts, perspective foreshortening, hands/grips, torso twists, weapons, shields, belts, holsters, or capes frame by frame is **explicitly permitted and encouraged** whenever needed to achieve convincing 2D arcade perspective and natural joint articulation—provided the character's approved identity, proportions, palette, and pixel-art line weight remain locked to the master sprite.
4. **Strict Limit on Wireframes, Skeletal Rigs & Procedural Tools**: Wireframes, skeletal rigs, stick-figure arcs, block-outs, and pose guides may remain available **strictly as optional planning and animation-assistance tools** (e.g., to check reach, timing rhythm, or ground contact during early roughing). They must **NEVER** dictate the construction, warping, pixel-shearing, or cutout deformation of finished Ranger or Zord artwork. Static cutout sliding, frozen limbs, affine-warped body parts, and unedited procedural rig renders are strictly prohibited as finished production art.
5. **Character-Specific Choreography Mandatory**: Every character's poses, combat stance, strike mechanics, kicks, weapon arcs, recovery cadence, and victory/defeat language must be designed specifically for that individual hero or Zord (Section 8)—never cloned from a generic template.

### C. Quality-Driven Frame Counts (Superseding Arbitrary Frame Quotas)
- **Movement Quality Determines Frame Count — Not Arbitrary Quotas**: In classic 1990s arcade fighting games (CPS-2 / Neo Geo), visual impact comes from **strong, readable key poses, crisp silhouettes, and deliberate variable frame timing (`durationMs`)**—not from padding sequences with redundant, muddy, or procedurally interpolated micro-frames to satisfy a numeric quota.
- **No Artificial Padding & No Quality-Compromising Cuts**:
  - Never inflate a sequence with repetitive or warped frames merely to reach a legacy frame count.
  - Conversely, never starve a complex action (multi-hit combo, heavy weapon swing, or Mode Change) of the distinct key poses and transitional frames it genuinely needs to read smoothly at `1×`, `2×`, and `3×` combat speeds.
- **Non-Binding Reference Guidelines (Historical December 4 Ranges Reframed)**: The table below provides **planning reference guidance** rather than rigid quotas. Final frame counts per sequence are determined by choreographic readability, animation weight, memory budget compliance, and Gate 2 Artistic Approval:

| Animation Category | Mapped Runtime States | Typical Illustrated Arcade Range (Quality-Driven) | Historical Dec 4 Reference (Superseded as Rigid Quota) |
| :--- | :--- | :--- | :--- |
| **Idles & Stances** | `STANDARD_IDLE`, `BATTLE_IDLE`, `IDLE_MECHANICAL`, `BATTLE_STANCE` | **6–12 expressive frames** (clean seamless breathing/guard loop) | *16+ legacy floor* |
| **Hit & Block Reactions** | `HIT_REACTION`, `BLOCK_REACTION` | **5–10 frames** (snappy recoil/guard peak + settle) | *12–16 legacy* |
| **Standard & Weapon Attacks** | `BASIC_GRID_ATTACK`, `WEAPON_ATTACK`, Zord `BASIC_ATTACK` | **8–16 frames** (crisp anticipation, smear/contact key, follow-through, recovery) | *16–24 legacy* |
| **Unique Specials & Heavy Strikes** | `UNIQUE_ABILITY`, Zord `TAIL_ATTACK` / `DRILL_ATTACK` / `SPECIAL_ATTACK` | **10–18 frames** (distinct posture/mechanism + discharge + settle) | *20–32 legacy* |
| **Combos, Ultimates & Transformations** | `COMBO_SEQUENCE`, `ULTIMATE_ABILITY`, `MODE_TRANSFORM` | **14–24 frames** (multi-beat keys with rhythmic holds; expand only when distinct key poses demand it) | *24–40+ legacy* |
| **Victory, Entrance, Roll Call & Defeat** | `VICTORY`, `ENTRANCE`, `ROLL_CALL`, `DEFEAT` / `DEFEAT_SHUTDOWN` | **8–16 frames** (clean flourish / collapse + hold-last-frame) | *16–24 legacy* |

- **Legacy Assets Preserved Until Migrated**: Existing sequences in `HdSpriteAnimationRegistry`, `HdUniversalRangerSheetBuilder`, and `HdMmprGreenAndDragonzordFullBodyManifest` remain untouched in runtime as compatibility baselines until replaced through approved staged migration batches.

### D. Animation Quality Requirements & Weapon Continuity
Every finished illustrated animation must satisfy all physical and visual craftsmanship standards:
1. **Correct Anatomy & Natural Joint Articulation**: Shoulders, elbows, wrists, hips, knees, ankles, neck, and spine articulate coherently with believable balance and weight transfer—zero fused anatomy, melted/distorted limbs, missing hands/feet, or extra appendages.
2. **Distinct Anticipation, Execution, Impact & Recovery**: Every attack visibly telegraphs, commits with believable weight and momentum, holds/hits crisply on its impact pose, carries through, and recovers cleanly to stance without teleporting or snapping awkwardly.
3. **Consistent Silhouette, Proportions & Armor Integrity**: Head-to-body ratio, helmet shape, chest emblem, Dragon Shield / shoulder armor, cuffs, belt, and suit color blocks stay consistent across every frame—zero disappearing armor plates, shrinking helmets, or visual popping between adjacent frames.
4. **Expressive Poses & Deliberate Timing**: Each frame must carry intentional visual information; per-frame `durationMs` timing must accentuate anticipation coils, hit-stop/impact clarity, and recovery settle across `1×`, `2×`, and `3×` combat speeds.
5. **Weapon Continuity & Physical Grip**:
   - Natural gauntlet/finger grip on exact canonical hilts/barrels with coherent wrist-forearm-elbow-shoulder alignment; zero floating, hovering, detached, or palm-skewed weapons.
   - Pixel-consistent weapon length, silhouette, barrel profile, dials, hoses, and guards across every frame (no rubbery stretching or shrinking).
   - Believable swing/thrust/recoil trajectories clear of the helmet visor, with blade edge or muzzle aligned to `vfxAnchorX` / `vfxAnchorY` at `isImpactFrame`.
   - Dual-wield attacks retain both canonical weapons accurately in their respective hands; holsters/scabbards are cleanly empty whenever a weapon is drawn and never display a duplicated weapon hilt.
6. **Weapon-Class Choreography Rules**:
   - **Swords, Daggers & Sabers**: Distinct guard coil, clear overhead/diagonal/horizontal cleave path, weighted forward lunge on Impact, controlled tip follow-through, and clean retraction.
   - **Martial Arts / Unarmed Kicks & Strikes**: Grounded pivot foot, chambered knee/hip torque, clear limb extension silhouette, counterbalance arms, and weapon kept visibly holstered/sheathed.
   - **Dual Weapons**: Alternating or synchronized scissor/X-cleave & twin-barrel recoil showing clear lead/off-hand depth separation.
   - **Staffs & Polearms**: Two-handed shaft spacing locked along a shared axis, believable sliding grip hand transfers, and balanced counter-hip stance.
   - **Blasters & Cannons**: Squared shoulder/elbow lock (`SINGLE_HAND_BLASTER_MODE` or `TWO_HAND_CANNON_BRACE`), level sightline, crisp upward muzzle kickback recoil at Discharge, and steady barrel re-leveling on Recovery.

### E. Two-Gate Quality Assurance & Approval Standard (Technical vs. Artistic Separation)
Approval of any character or Zord animation requires passing **two strictly separate gates**. **Technical validation alone NEVER constitutes production approval.**

#### Gate 1 — Technical Validation (Automated / Deterministic Checks)
Verifies runtime safety and technical integrity only:
1. Valid file format, dimensions, `100%` transparent (`alpha = 0`) exterior and enclosed negative spaces, and nearest-neighbor pixel compliance.
2. Verified manifest metadata (resource IDs, state keys, hashes, frame counts, frame rects/grid geometry, `durationMs > 0`, loop/hold-last-frame flags, `nextStateKey`).
3. Ground-pinned boot/foot anchor alignment (`normalizedY = 236 / 256` for Rangers, `238 / 256` for Dragonzord; `normalizedX = 0.50`) with zero cell clipping.
4. Runtime memory compliance within the active atlas cache budget and clean lifecycle loading/eviction without main-thread decode stalls.
5. Clean routing across `HdSpriteAnimationRegistry`, `HdSpriteAnimController`, `Hd2dBattleSpriteRenderer`, and automated unit/Robolectric tests.

#### Gate 2 — Artistic Approval (Mandatory Human / Visual Inspection)
Required before **any** animation is promoted from prototype to production-approved status:
1. **Frame-by-Frame Visual Audit**: Every individual frame (`0 .. frameCount - 1`) inspected directly for character identity lock, crisp `#05070C` outlines, 4-tone cel shading with slate-blue shadows, anatomy/joint correctness, armor/emblem persistence, weapon grip/holster continuity, and zero visual popping or fused limbs.
2. **No-VFX Movement Readability**: Actual sequence playback inspected with **all combat VFX disabled**, confirming distinct anticipation, execution, impact, follow-through, and recovery with genuine 1990s arcade fighting-game weight and personality.
3. **Actual In-Game Playback Inspection**: Verified live inside Ranger Saga's battle/presentation stage across `1×`, `2×`, and `3×` combat speeds (and with combat VFX enabled to verify anchor/impact alignment, scale uniformity, and ground contact).
4. **Explicit Sign-Off**: Only after Gate 1 AND Gate 2 both pass is an animation designated production-approved.

**Prototype Status Notice (Batch 1 Classic MMPR Green Baseline):**
- The existing Phase 3C Batch 1 Classic MMPR Green animations currently on disk (including the 32-frame Combo Sequence, 32-frame Forward/Reverse Mode Transforms, 20-frame Defeat, and prior procedurally constructed pilot sheets) are explicitly classified as **unapproved prototypes** retained only as temporary compiling runtime baselines.
- They pass technical checks (Gate 1) only; they have **NOT** passed Gate 2 Artistic Approval and **MUST NOT** be used as the artistic quality benchmark or visual construction template for future illustrated animations.

### F. Animation and VFX Separation
- **Physical Choreography First**: Character/Zord illustrated animation sequences must be completed and visually validated with **VFX disabled** before final choreography-dependent VFX placement, anchor tuning (`vfxAnchorX` / `vfxAnchorY`), or impact frame binding (`isImpactFrame`).
- **Preserve Existing VFX Architecture**: Preserve the existing `PixelVfxEngine` (`PixelVfxCompositor` 9-layer render pipeline: `BACKGROUND_FLOOR`, `BEHIND_UNIT`, `CHARACTER_ATTACHED`, `ATTACK_PATTERN`, `PROJECTILE_BEAM`, `IMPACT_FLASH`, `FOREGROUND_PARTICLES`, `CINEMATIC_OVERLAY`, `LIGHTING_ATMOSPHERE`), `CombatVfxRegistry`, `CombatVfxManager`, `HdPixelVfxCanvasRenderer`, approved `vfx_sheet_*.png` and `1024×256` effect sheets, and all completed VFX work.
- Never use VFX smears or flashes to hide weak body mechanics, warped anatomy, or missing key poses, and **never discard, replace, or prematurely reposition existing approved VFX** while auditing or building character animations.

### G. Initial Validation & Proof-of-Concept Scope
- The authorized initial validation subjects for the modernized Illustrated Animation Pipeline are:
  1. **Classic MMPR Green Ranger** (`mmpr_green` — strictly preserving the approved master `img_ranger_mmpr_green_option_b.png` unchanged)
  2. **Dragonzord** (`zord_dragonzord`)
- Metallic MMPR Green (`suit_mmpr_green_metallic`) and broader roster migrations remain explicitly deferred until the Classic MMPR Green and Dragonzord illustrated proof-of-concept sequences pass both Gate 1 (Technical Validation) and Gate 2 (Artistic Approval) and the memory-aware runtime loader is verified.
- During architecture/audit batches (such as Batch 0), **no new character sprites, replacement animation frames, or VFX assets may be generated or modified**.

### H. Permanent AI Production Contract
Every future AI session creating, editing, reviewing, or integrating Ranger Saga visual assets or animations **MUST** abide by the following non-negotiable rules:
1. **Read & Follow Authoritative Art Bible First**: Read `/RANGER_SAGA_ART_BIBLE.md` before proposing, generating, or modifying any visual or animation asset.
2. **Treat Approved References & Masters as Mandatory Constraints**: Lock to `ApprovedRangerArtworkRegistry`, show-accurate reference photos, and approved Option B master sprites via dual-anchoring (Law I); never modify or overwrite approved master sprites (such as `img_ranger_mmpr_green_option_b.png`).
3. **Illustrate Poses Deliberately — Do Not Ship Wireframe/Cutout Deformations**: Produce individually illustrated / artistically corrected frames with genuine 1990s arcade fighting-game anatomy, weight, and readability. Use wireframes, rigs, or pose guides only as optional planning aids, never as finished sprite construction or deformation drivers.
4. **Prioritize Movement Quality Over Arbitrary Frame Quotas**: Choose frame counts and per-frame `durationMs` timing to maximize silhouette clarity, punch, weight, and memory efficiency rather than padding frames to hit obsolete quotas.
5. **Enforce Separate Technical & Artistic Approval Gates**: Never claim an animation is approved merely because automated tests pass; present frame-by-frame visual evidence and playback verification for explicit Gate 2 Artistic Approval, and clearly distinguish prototypes from approved production assets.
6. **Preserve Existing Integration Contracts**: Keep `HdRangerAnimState` / `HdZordAnimState` / `HdEnemyAnimState` IDs, `HdPivotPoint` anchors, trigger mappings, `CombatVfxRegistry` specs, and gameplay combat code intact unless explicitly authorized as part of an approved migration batch.
7. **Never Substitute Generic Designs**: Never swap show-accurate helmets, morphers, armor, or signature weapons/guns for generic fantasy blades or reused animations.
8. **Report Conflicts & Stop Rather Than Invent**: If code, legacy sheets, memory constraints, or instructions conflict with this Art Bible or an approved reference—or if a canonical reference or move detail is missing—stop and report the conflict rather than hallucinating details.

---

## 10. DOCUMENTATION CONSOLIDATION & SUPERSESSION GOVERNANCE

To maintain **one single authoritative visual and animation source of truth** across Ranger Saga:
- **Authoritative Standard**: `/RANGER_SAGA_ART_BIBLE.md` (`v2.7 Consolidated`) supersedes all ad-hoc, partial, or conflicting visual/animation guidance.
- **Companion Engineering Architecture**: `/PHASE_3C_ANIMATION_PIPELINE_ARCHITECTURE.md` serves as the technical companion documenting the existing animation architecture audit, measured memory/storage baseline, memory feasibility analysis, recommended memory-aware asset-loading/rendering pipeline, and staged migration plan implementing `v2.7`.
- **Reconciled Code & Registry Alignment**:
  - `ArtBibleStandardRegistry.kt` and `RangerAnimationIdentityStandards.kt` codify Sections `0–6` and `8` in Kotlin and will be updated in a subsequent code batch to mirror `v2.7`'s `ART_BIBLE_VERSION` and separate Technical vs. Artistic approval fields (untouched in Batch 0 per scope constraints).
  - Attack phase numbers (`0.20 / 0.54 / 0.78` in `CharacterAnimationStateMachine`, `0.78` attack / `0.22–0.76` hit remapping in `HdSpriteAnimationRegistry`) and `HdPivotPoint` anchors (`236/256`, `238/256`) are documented accurately in Sections `1` and `2`.
  - Section `8.6`'s 6-stage breakdown (`Preparation -> Anticipation -> Execution -> Impact/Discharge -> Follow-Through -> Recovery`) and Section `9.B`'s 5 controlled key poses (`Anticipation`, `Execution`, `Impact`, `Follow-Through`, `Recovery`) operate together with Preparation serving as the transition entry into Anticipation.
- **Superseded Legacy & Transitional Patterns (Preserved in Runtime Only Until Migrated)**:
  - **Legacy Procedural `28×30` Sheets (`RangerAnimationSystem.kt` / `RangerAnimationCatalog`)**: Retained in code solely for existing UI/fallback compatibility; **superseded** for all art/animation production by the Option B `1024×1024` master + Illustrated Animation Production standard (Sections `1` and `9`).
  - **Wireframe/Rig-Constructed & Procedurally Warped Sprite Generators (Including Batch 1 Classic MMPR Green Prototypes)**: **Superseded** as a production method by Individually Illustrated Animation Production (Section `9.B`). Existing generated sheets on disk remain unmodified in runtime only until replaced by Gate 2–approved illustrated assets.
  - **Rigid December 4 Frame-Count Quotas (`v2.6` Section `9.C`)**: **Superseded as mandatory quotas** by Section `9.C`'s quality-driven frame-count standard so sequences are authored for 1990s arcade readability, weight, and memory feasibility rather than arbitrary frame padding.
- **Historical Approval Records Preserved (Non-Competing)**:
  - `/.aistudio/artifacts/brain/f9d63772-d580-4a8c-9663-3718ad7f41cb/mode_change_redesign_approval.md` is retained as a historical visual approval draft for Target 1–4 Mode Changes (`MMPR Red Dragon Shield`, `Mystic Force Red/Blue/Green Legend Mode`, and `Mystic Lion Staff`). Its show-accurate costume/weapon details remain valid under Law I; this Art Bible (`v2.7 Consolidated`) governs all animation production rules, illustrated pose standards, and two-gate QA contracts.
- **Unrelated Workspace Docs**: `/BUILD_WORKFLOW_GUARDRAILS.md` governs Gradle build/test serialization and verification only and does not compete with visual or animation standards.



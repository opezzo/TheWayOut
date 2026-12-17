# RANGER SAGA — MASTER ART BIBLE & VISUAL ARCHITECTURE STANDARDS (v2.6 Consolidated)

This document is the **single authoritative visual, animation, VFX, equipment-presentation, and UI layout standard** for **Ranger Saga**. It is governed at the highest level by **Two Supreme Foundational Laws** that apply unconditionally to every character sprite, mode change, battlizer, weapon, helmet icon, Zord, VFX sheet, animation sheet, and UI asset created for the game.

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
   - **Packed HD Animation Sprite-Sheet Atlas (`HdAtlasSheetMeta`)**: Transparent RGBA8888 PNG (`res/drawable-nodpi/`) arranged in a strict row-major grid (left-to-right, top-to-bottom: `col = frameIndex % columns`, `row = frameIndex / columns`) of uniform `256×256` cells (`atlasWidthPx = columns × 256`, `atlasHeightPx = rows × 256`), tracked by verified `md5Hash`, `frameCount`, `nominalFps`, and `decodedBytesRgba8888`.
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

## 9. SPRITE ANIMATION PRODUCTION & QUALITY ASSURANCE STANDARD

This section establishes the **permanent sprite animation production, keyframing, frame-count, weapon-continuity, QA, and AI compliance contract** governing all future animation authoring and revision work in Ranger Saga.

### A. Character Identity Lock
- Approved Ranger/Zord sprites in `ApprovedRangerArtworkRegistry` (`res/drawable-nodpi/`) and verified show-accurate photographs are the **non-negotiable visual authority**.
- AI sessions must **never** independently redesign, reinterpret, resize, distort, or alter character anatomy, armor plates, helmet silhouette/visor/mouthplate, proportions (`2.2–2.5` head Option B chibi), palette, slate-blue shadows, `#05070C` ink outlines, or canonical silhouettes while producing animation frames.
- Every frame of a sequence must remain immediately recognizable as the exact locked hero or mecha from frame `0` through the final frame and match Tier B idle presentation bounds (`0.690` width × `0.758` height fraction unless governed by an explicit multiplier such as `AuricConquerorRules.RANGER_SCALE_MULTIPLIER`).

### B. Keyframe-Driven Animation
Every animated action must be constructed from **five controlled key poses** (harmonized directly with Section 8.6's Preparation entry and 6-stage breakdown, and `CharacterAnimationStateMachine` normalized phases `0.20 / 0.54 / 0.78`):
1. **Anticipation** — Coiled preparation, weight shift onto rear/planted boot, shoulder torque, weapon draw or barrel/emitter charge (`ATTACK_ANTICIPATION`).
2. **Execution** — Explosive strike trajectory, forward lunge, aiming lock, or traversal drive (`ATTACK_EXECUTION_IMPACT` / `SPECIAL_ULTIMATE_EXECUTION`).
3. **Impact** — Peak extension, blade/strike contact or muzzle/energy discharge pose aligned directly to `isImpactFrame` and `vfxAnchorX` / `vfxAnchorY`.
4. **Follow-Through** — Post-impact arc continuation, weapon carry-through, recoil absorption, and trailing cape/scarf/turbine/tail momentum (`FOLLOW_THROUGH`).
5. **Recovery** — Balanced recoil settle returning seamlessly into the canonical fighting stance (`RECOVERY_TRANSITION` -> `COMBAT_READY_IDLE`).

Production rules:
- Author **deliberate in-between frames** connecting the 5 key poses while strictly preserving character identity, anatomy, equipment, 4-tone cel lighting with slate-blue shadows, and crisp pixel-art edge construction.
- **Never redraw the character independently from scratch in every frame** (which causes identity drift, boiling lines, limb morphing, and costume hallucination), and **never** fake animation via static cutout sliding, frozen limbs, or raw scale/rotation tweening.

### C. Mandatory Frame Counts (December 4 Production Standard)
All new and upgraded animation production MUST meet the approved **December 4 mandatory frame-count ranges**:

| Animation Category | Mapped Runtime States | Mandatory Frame Count |
| :--- | :--- | :--- |
| **Attacks** | `BASIC_GRID_ATTACK`, `WEAPON_ATTACK`, `BASIC_ATTACK` / melee & ranged attacks | **16–24 frames** |
| **Specials** | `UNIQUE_ABILITY`, Zord `TAIL_ATTACK` / `DRILL_ATTACK` / `SPECIAL_ATTACK`, high-tier specials | **20–32 frames** |
| **Ultimates & Battlizers** | `ULTIMATE_ABILITY`, Battlizer signature/finisher animations | **24–40+ frames** |
| **Hit & Block** | `HIT_REACTION`, `BLOCK_REACTION` | **12–16 frames** |
| **Combos** | `COMBO_SEQUENCE` | **24–40+ frames** |
| **Victory** | `VICTORY` | **16–24 frames** |
| **Transformations** | `MODE_TRANSFORM` (In-Battle Mode Change & Battlizer transformations) | **24–40+ frames** |

**Baseline Enforcement & Audit Reconciliation Rules:**
- **16 frames is the mandatory minimum baseline** for general/standard and idle animations (and the floor for all categories outside the explicit `12–16` Hit & Block allowance).
- Mandatory frame counts **must NEVER be silently reduced**, compressed, or bypassed during generation, packing, or manifest wiring.
- **Existing Baseline Reconciliation:** Legacy fallback counts in `HdUniversalRangerSheetBuilder` (`10–20` frames) and early pilot manifest slots in `HdMmprGreenAndDragonzordFullBodyManifest` (where `mmpr_green` currently ships `COMBO_SEQUENCE = 20`, `MODE_TRANSFORM = 12`, and `DEFEAT = 12`) remain preserved in runtime solely as pre-existing integration baselines—they **must NOT** be treated as permission to ship sub-standard frame counts on new or upgraded work, and must be audited/upgraded under Rule G before expanding production.

### D. Weapon Continuity
Weapon choreography across every frame must strictly maintain physical integrity:
1. **Correct Hand Placement & Grip**: Natural gauntlet/finger placement around the exact grip/hilts; zero floating, hovering, detached, or palm-skewed weapons.
2. **Wrist & Arm Alignment**: Forearm, wrist, elbow, and shoulder rotate and translate as a coherent anatomical chain supporting the weapon's weight.
3. **Weapon Length, Orientation & Proportions**: Canonical blade length, barrel profile, handle thickness, rotary dials, hoses, and guards remain pixel-consistent across every frame (no rubbery stretching or accidental shrinking).
4. **Consistent Weapon Trajectory**: Strikes, thrusts, and aim snaps follow believable arcs/lines from Anticipation through Impact and Follow-Through without teleporting across body sides behind/through the helmet visor.
5. **Correct Contact & Impact Positioning**: Weapon edge/tip or firearm muzzle aligns precisely with `vfxAnchorX` / `vfxAnchorY` at `isImpactFrame`.
6. **Dual-Wield Continuity**: Rangers using two weapons (e.g., `DUAL_WIELD_WEAPONS` such as Chrono Sabers, Turbo Hand Blasters, Turbo Star Chargers, Twin Katana/Kunai) must retain **both weapons accurately in their respective hands** throughout every stage of applicable dual-wield attacks, while stored scabbards/holsters remain cleanly empty whenever a weapon is drawn.

**Weapon-Class Choreography Rules:**
- **Swords & Sabers**: Distinct guard coil, clear overhead/diagonal/horizontal cleave path, weighted forward lunge on Impact, controlled tip follow-through, and clean blade retraction to guard.
- **Dual Weapons**: Alternating or synchronized scissor/X-cleave & twin-barrel recoil choreography showing distinct lead/off-hand depth and clear silhouette separation.
- **Staffs & Polearms**: Two-handed shaft spacing locked rigidly along a shared axis line, sliding grip hand transfers during sweeps/thrusts, and balanced counter-hip stance.
- **Blasters & Cannons**: Squared shoulder/elbow lock (`SINGLE_HAND_BLASTER_MODE` or `TWO_HAND_CANNON_BRACE`), level sightline toward the target on Execution, crisp upward muzzle kickback recoil at Discharge, and steady barrel re-leveling on Recovery.

### E. Frame-by-Frame Quality Assurance
Before any sprite sheet is considered production-ready or approved, **every individual frame (`0 .. frameCount - 1`)** must pass all 9 checks:
1. **Character Identity & Proportion Consistency**: Exact helmet, torso, limbs, and `2.2–2.5` head Option B chibi silhouette maintained on every frame.
2. **Helmet, Armor, Color & Outline Integrity**: Correct suit insignia, armor plates, 4-tone cel shading, cool slate-blue shadows, and crisp `2px #05070C` dark outlines + `1px` interior seams without muddiness or noise.
3. **Correct Weapon Representation & Grip**: Exact canonical weapon/mode rendered per move with solid grip and zero floating, clipping, or duplicate holstered copies.
4. **Limb & Anatomy Integrity**: Zero missing hands/feet, zero extra/duplicated limbs, and zero distorted/melted joints during rapid arcs.
5. **Frame Alignment & Anchors**: Boot soles pinned cleanly to canonical baseline (`normalizedY = 236 / 256` for Rangers, `238 / 256` for Dragonzord; `normalizedX = 0.50`) with zero involuntary vertical bobbing or horizontal cell clipping.
6. **Choreographic Pacing**: Convincing, readable Progression across Anticipation, Execution, Impact, Follow-Through, and Recovery even with all VFX turned off.
7. **Transparency & Sprite Dimensions**: `100%` transparent (`alpha = 0`) exterior background and enclosed interior negative spaces; exact `256×256` cell sizing (`1024×1024` master sprites, uniform row-major packed sheet grid, nearest-neighbor crisp pixels).
8. **Timing & Transitions**: Verified `nominalFps`, per-frame `durationMs`, clean loop seam (idle/walk/roar loops), `holdLastFrame` where required (`DEFEAT`), and smooth transition (`nextStateKey`) back to `BATTLE_IDLE` / `BATTLE_STANCE`.
9. **Gameplay Playback & Battlefield Alignment**: Verified inside actual combat rendering (`HdSpriteAnimController`, `Hd2dBattleSpriteRenderer`) across `1×`, `2×`, and `3×` combat speeds, confirming unit scale uniformity, ground alignment, and strike reach.

### F. Animation and VFX Separation
- **Physical Choreography First**: Character/Zord animation sheets and full-body choreography must be **completed and validated cleanly (with VFX disabled)** before final choreography-dependent VFX placement, anchor tuning (`vfxAnchorX` / `vfxAnchorY`), or impact frame binding (`isImpactFrame`).
- **Preserve Existing VFX Architecture**: Preserve the existing `PixelVfxEngine` (`PixelVfxCompositor` 9-layer render pipeline: `BACKGROUND_FLOOR`, `BEHIND_UNIT`, `CHARACTER_ATTACHED`, `ATTACK_PATTERN`, `PROJECTILE_BEAM`, `IMPACT_FLASH`, `FOREGROUND_PARTICLES`, `CINEMATIC_OVERLAY`, `LIGHTING_ATMOSPHERE`), `CombatVfxRegistry`, `CombatVfxManager`, `HdPixelVfxCanvasRenderer`, approved `vfx_sheet_*.png` and `1024×256` effect sheets, and all completed VFX work.
- Never use VFX smears/flashes to mask missing animation frames or weak body mechanics, and **never discard, replace, or prematurely reposition existing approved VFX** while auditing or building animations.

### G. Initial Animation Test Scope
- The authorized initial framework pilot and validation subjects remain strictly:
  1. **MMPR Green Ranger** (`mmpr_green` + `suit_mmpr_green_metallic`, manifest in `HdMmprGreenAndDragonzordFullBodyManifest`)
  2. **Dragonzord** (`zord_dragonzord`, manifest in `HdMmprGreenAndDragonzordFullBodyManifest`)
- Existing baselines for these two subjects must be thoroughly audited against Sections `9.A–9.F` before expanding multi-frame sheet production across broader rosters or altering downstream sheets.
- During documentation/audit tasks, **no new sprites, animation frames, or VFX assets may be generated or modified**.

### H. Permanent AI Production Contract
Every future AI session creating, editing, reviewing, or integrating Ranger Saga visual assets or animations **MUST** abide by the following non-negotiable rules:
1. **Read & Follow Authoritative Art Bible First**: Read `/RANGER_SAGA_ART_BIBLE.md` before proposing, generating, or modifying any visual or animation asset.
2. **Treat Approved References as Mandatory Constraints**: Lock to `ApprovedRangerArtworkRegistry`, show-accurate reference photos, and approved Option B sprites via dual-anchoring (Law I).
3. **Preserve Existing Integration Contracts**: Keep `HdRangerAnimState` / `HdZordAnimState` / `HdEnemyAnimState` IDs, `HdPivotPoint` anchors, atlas layouts, trigger mappings, `CombatVfxRegistry` specs, and gameplay combat code intact unless explicitly authorized.
4. **Never Silently Reduce Frame Counts or Quality**: Strictly enforce December 4 minimums (`16` baseline / `16–24` Attacks / `20–32` Specials / `24–40+` Ultimates, Combos, Transformations, Battlizers / `12–16` Hit & Block) and full 5-key-pose + 9-check QA standards.
5. **Never Substitute Generic Designs**: Never swap show-accurate helmets, morphers, armor, or signature weapons/guns for generic fantasy blades or reused animations.
6. **Report Conflicts Before Editing**: If code, legacy sheets, or new instructions conflict with this Art Bible or an approved reference, stop and report the exact conflict before modifying files.
7. **Stop Rather Than Invent**: If a canonical reference photo, move specification, or design requirement is missing or ambiguous, stop and ask rather than hallucinating costume or weapon details.
8. **Validate Complete Output**: Verify every output frame-by-frame (transparency, dimensions, outlines, slate-blue shadows, anchors, weapon continuity, frame count, timing, gameplay alignment) against this contract before reporting completion.

---

## 10. DOCUMENTATION CONSOLIDATION & SUPERSESSION GOVERNANCE

To maintain **one single authoritative visual and animation source of truth** across Ranger Saga:
- **Authoritative Standard**: `/RANGER_SAGA_ART_BIBLE.md` supersedes all ad-hoc, partial, or conflicting visual/animation guidance.
- **Reconciled Code & Registry Alignment**:
  - `ArtBibleStandardRegistry.kt` and `RangerAnimationIdentityStandards.kt` codify Sections `0–6` and `8` in Kotlin and remain aligned with this document.
  - Attack phase numbers (`0.20 / 0.54 / 0.78` in `CharacterAnimationStateMachine`, `0.78` attack / `0.22–0.76` hit remapping in `HdSpriteAnimationRegistry`) and `HdPivotPoint` anchors (`236/256`, `238/256`) are documented accurately in Section `1` and Section `2`.
  - Section `8.6`'s 6-stage breakdown (`Preparation -> Anticipation -> Execution -> Impact/Discharge -> Follow-Through -> Recovery`) and Section `9.B`'s 5 controlled key poses (`Anticipation`, `Execution`, `Impact`, `Follow-Through`, `Recovery`) operate together with Preparation serving as the transition entry into Anticipation.
- **Superseded Legacy Patterns (Preserved in Runtime Only Until Upgraded)**:
  - **Legacy Procedural `28×30` Sheets (`RangerAnimationSystem.kt` / `RangerAnimationCatalog`)**: Retained in code solely for existing UI/fallback compatibility; **superseded** for all art/animation production by the Option B `1024×1024` / `256×256`-cell transparent RGBA standard (Sections `1` and `9`).
  - **Compressed Fallback Frame Layouts (`HdUniversalRangerSheetBuilder`) & Sub-Minimum Legacy Pilot Slots**: Existing shorter frame counts in fallback builders (`10–20` frames) or legacy manifests (e.g., `mmpr_green` `COMBO_SEQUENCE = 20`, `MODE_TRANSFORM = 12`, `DEFEAT = 12`) are **superseded as production targets** by the December 4 frame-count standard in Section `9.C`. Existing runtime assets remain untouched until explicitly scheduled for audit/upgrade.
- **Historical Approval Records Preserved (Non-Competing)**:
  - `/.aistudio/artifacts/brain/f9d63772-d580-4a8c-9663-3718ad7f41cb/mode_change_redesign_approval.md` is retained as a historical visual approval draft for Target 1–4 Mode Changes (`MMPR Red Dragon Shield`, `Mystic Force Red/Blue/Green Legend Mode`, and `Mystic Lion Staff`). Its show-accurate costume/weapon details remain valid under Law I; this Art Bible (`v2.6 Consolidated`) governs all animation production rules, frame counts, and QA contracts.
- **Unrelated Workspace Docs**: `/BUILD_WORKFLOW_GUARDRAILS.md` governs Gradle build/test serialization and verification only and does not compete with visual or animation standards.



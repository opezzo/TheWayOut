package com.example.ui.hd2d

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MasterId
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Mandatory orientation contract for Terra Venture Mentors.
 * Unlike Rangers (3/4 RIGHT) and Villains (3/4 LEFT), ALL Mentors are strictly FRONT-FACING,
 * slightly larger than standard character sprites, and carry ZERO combat animations.
 */
enum class MentorOrientation {
    FRONT_FACING,
}

/**
 * Expressive animation states required across every Mentor's non-combat sprite sheet.
 * [DEFAULT_IDLE] reflects each Mentor's individual personality and posture.
 */
enum class MentorExpressionState(
    val stateKey: String,
    val label: String,
    val shortChip: String,
) {
    DEFAULT_IDLE("default_idle", "Default", "IDLE"),
    HAPPY("happy", "Happiness", "HAPPY"),
    SAD("sad", "Sadness", "SAD"),
    SERIOUS("serious", "Seriousness", "SERIOUS"),
    ENCOURAGING("encouraging", "Encouraging", "PROUD"),
    CONCERNED("concerned", "Concerned", "ALERT"),
}

data class MentorExpressionBeat(
    val expression: MentorExpressionState,
    val frameCount: Int,
    val frameDurationMs: Int,
    val looping: Boolean,
    val visualChoreography: String,
)

data class MentorSpriteSpec(
    val masterId: MasterId,
    val orientation: MentorOrientation = MentorOrientation.FRONT_FACING,
    val scaleMultiplier: Float = 1.18f, // Slightly larger than standard 1.0x Ranger sprites
    val canvasCellPx: Int = 288, // Oversized vs standard 256px Ranger HD cell
    val isNonCombat: Boolean = true,
    val hasCombatAnimations: Boolean = false,
    @param:DrawableRes val masterSpriteRes: Int,
    @param:DrawableRes val expressionSheetRes: Int,
    val masterResourceName: String,
    val expressionSheetResourceName: String,
    val masterMd5: String,
    val expressionSheetMd5: String,
    val expressionSheetColumns: Int = 6,
    val expressionSheetRows: Int = 6,
    val personalityIdleTitle: String,
    val personalityIdleDescription: String,
    val visualReferenceSummary: String,
    val paletteHexes: List<String>,
    val referenceGalleryFiles: List<String>,
    val expressions: List<MentorExpressionBeat>,
)

object MentorSpriteCatalog {
    const val STANDARD_MENTOR_SCALE = 1.18f
    const val STANDARD_MENTOR_CELL_PX = 288

    val specsByMaster: Map<MasterId, MentorSpriteSpec> = linkedMapOf(
        MasterId.MASTER_KAKU to MentorSpriteSpec(
            masterId = MasterId.MASTER_KAKU,
            masterSpriteRes = R.drawable.img_mentor_master_kaku_option_b,
            expressionSheetRes = R.drawable.hd_anim_mentor_master_kaku_expressions,
            masterResourceName = "img_mentor_master_kaku_option_b",
            expressionSheetResourceName = "hd_anim_mentor_master_kaku_expressions",
            masterMd5 = "8f044e80d3b19fa70f84ed621b9009f5",
            expressionSheetMd5 = "d4704c3b6b6abc9c5975840c5591d03d",
            personalityIdleTitle = "Serene Qi Breathing",
            personalityIdleDescription = "Calm composed martial grandmaster breathing, steady gaze, deep burgundy tangzhuang tunic settle, and subtle golden-crimson Qi motes.",
            visualReferenceSummary = "Canon Dairanger Master Kaku: composed East Asian martial master with wavy jet-black hair, black mustache and full black chin goatee, burgundy-crimson martial headband, and burgundy-crimson Chinese tunic with black knotted frog clasps.",
            paletteHexes = listOf("#7A262B", "#4E1519", "#A33B40", "#141418", "#E6B38F", "#05070C"),
            referenceGalleryFiles = listOf(
                "Screenshot_20261128_103231_Google.jpg",
                "gallery/mentors/master_kaku/option_b.png",
            ),
            expressions = listOf(
                MentorExpressionBeat(MentorExpressionState.DEFAULT_IDLE, 6, 160, true, "Gentle rhythmic breathing, composed half-smile, deep burgundy tunic with black frog clasps, drifting golden-crimson Qi motes."),
                MentorExpressionBeat(MentorExpressionState.HAPPY, 6, 130, true, "Warm crinkled-eye smile beneath black mustache, raised cheeks, bright golden Qi glow behind shoulders."),
                MentorExpressionBeat(MentorExpressionState.SAD, 6, 180, true, "Compassionate lowered gaze, soft downward brow tilt, slower breathing and muted burgundy-gold aura."),
                MentorExpressionBeat(MentorExpressionState.SERIOUS, 6, 135, true, "Focused furrowed brow, piercing resolute martial gaze, steady surging Qi ring."),
                MentorExpressionBeat(MentorExpressionState.ENCOURAGING, 6, 135, true, "Dignified approving nod, warm confident smile, radiant golden pulse."),
                MentorExpressionBeat(MentorExpressionState.CONCERNED, 6, 145, true, "Raised inner eyebrows, attentive lean forward, rippling protective Qi shimmer."),
            ),
        ),
        MasterId.ZORDON to MentorSpriteSpec(
            masterId = MasterId.ZORDON,
            masterSpriteRes = R.drawable.img_mentor_master_zordon_option_b,
            expressionSheetRes = R.drawable.hd_anim_mentor_master_zordon_expressions,
            masterResourceName = "img_mentor_master_zordon_option_b",
            expressionSheetResourceName = "hd_anim_mentor_master_zordon_expressions",
            masterMd5 = "5d60d184e4affb68e70e886c5f0b1ca9",
            expressionSheetMd5 = "da0ce604365fa2baf3843ec23d13cef7",
            personalityIdleTitle = "Eltar Energy Suspension",
            personalityIdleDescription = "Serene holographic bald sage visage floating centrally inside a luminous cyan-aqua plasma tube with dark finned metallic Command Center collar.",
            visualReferenceSummary = "Canon MMPR/Zeo/Turbo Zordon: floating bald humanoid Eltarian head rendered in ethereal pale blue-white holographic monochrome inside a glowing cyan-aqua plasma cylinder with dark metallic charcoal-slate finned pedestal collar.",
            paletteHexes = listOf("#68EEFF", "#1D8BB8", "#C7E8F5", "#6EAAC4", "#27323A", "#7DF5D4", "#05070C"),
            referenceGalleryFiles = listOf(
                "Zordon-Through-the-Ages-on-Power-Rangers-750x375.jpg",
                "gallery/mentors/master_zordon/option_b.png",
            ),
            expressions = listOf(
                MentorExpressionBeat(MentorExpressionState.DEFAULT_IDLE, 6, 155, true, "Slow weightless hover bob, steady solemn holographic gaze beneath arched brows, subtle vertical plasma shimmer."),
                MentorExpressionBeat(MentorExpressionState.HAPPY, 6, 135, true, "Warm fatherly smile, softened eyes, bright luminous cyan-seafoam wave pulse across the column."),
                MentorExpressionBeat(MentorExpressionState.SAD, 6, 180, true, "Dimmed deep-aqua column lighting, somber lowered eyes, slow fading plasma ripples."),
                MentorExpressionBeat(MentorExpressionState.SERIOUS, 6, 125, true, "High-contrast cyan surge, sharp focused furrowed brow, urgent Command Center pulse."),
                MentorExpressionBeat(MentorExpressionState.ENCOURAGING, 6, 140, true, "Gentle approving nod, warm radiant halo behind cranium, steady luminous grid shimmer."),
                MentorExpressionBeat(MentorExpressionState.CONCERNED, 6, 130, true, "Flickering plasma interference, raised arched brows, urgent pulsing tube luminance."),
            ),
        ),
        MasterId.GOSEI to MentorSpriteSpec(
            masterId = MasterId.GOSEI,
            masterSpriteRes = R.drawable.img_mentor_master_gosei_option_b,
            expressionSheetRes = R.drawable.hd_anim_mentor_master_gosei_expressions,
            masterResourceName = "img_mentor_master_gosei_option_b",
            expressionSheetResourceName = "hd_anim_mentor_master_gosei_expressions",
            masterMd5 = "a445888e423a08e4e7f56b6d280dd8b1",
            expressionSheetMd5 = "ea50cbeaee65dff3deb3083c448df1f2",
            personalityIdleTitle = "Ancient Guardian Hum",
            personalityIdleDescription = "Stoic gold-framed ivory metallic guardian monolith humming with electric mint-cyan optics and a glowing red-orange vocal bar.",
            visualReferenceSummary = "Canon Megaforce Gosei: symmetrical angular gold-and-bronze framed ivory-white metallic monolith head with gold winged forehead crest and red-orange gem, chevron gold brow/cheek armor, glowing mint-cyan eyes, pewter nose ridge, red-orange vocal mouth slit, and gold chin keystone.",
            paletteHexes = listOf("#D4A22A", "#F7D764", "#543912", "#EEF0EC", "#26FFD2", "#FF4522", "#05070C"),
            referenceGalleryFiles = listOf(
                "Gosei.webp",
                "gallery/mentors/master_gosei/option_b.png",
            ),
            expressions = listOf(
                MentorExpressionBeat(MentorExpressionState.DEFAULT_IDLE, 6, 175, true, "Measured floating monolith levitation, steady glowing mint-cyan eyes, subtle pulse on forehead red gem and vocal slit."),
                MentorExpressionBeat(MentorExpressionState.HAPPY, 6, 140, true, "Brightened mint-cyan optics, warm golden crest flare, uplifting radiant vocal pulse."),
                MentorExpressionBeat(MentorExpressionState.SAD, 6, 185, true, "Dimmed bronze-gold frame sheen, softened lowered mint optics, muted vocal slit glow."),
                MentorExpressionBeat(MentorExpressionState.SERIOUS, 6, 130, true, "Intensified gold brow angle, blazing mint-cyan eyes, surging red-orange vocal resonance."),
                MentorExpressionBeat(MentorExpressionState.ENCOURAGING, 6, 145, true, "Steady resonant tilt, glowing winged forehead emblem pulse, warm golden shimmer."),
                MentorExpressionBeat(MentorExpressionState.CONCERNED, 6, 135, true, "Rapid alternating optic flicker, urgent red-orange forehead gem pulse, crackling barrier glow."),
            ),
        ),
        MasterId.PRINCESS_SHAYLA to MentorSpriteSpec(
            masterId = MasterId.PRINCESS_SHAYLA,
            masterSpriteRes = R.drawable.img_mentor_master_shayla_option_b,
            expressionSheetRes = R.drawable.hd_anim_mentor_master_shayla_expressions,
            masterResourceName = "img_mentor_master_shayla_option_b",
            expressionSheetResourceName = "hd_anim_mentor_master_shayla_expressions",
            masterMd5 = "023bd62b5443323fc665ffce7353c873",
            expressionSheetMd5 = "9ac6a0369c53e7202577ed24eb84f25e",
            personalityIdleTitle = "Animarium Breeze Grace",
            personalityIdleDescription = "Warm graceful Animarium royal poise with hands clasped at her heart, wavy chestnut hair, white & periwinkle floral wreath, and flowing ivory gown.",
            visualReferenceSummary = "Canon Wild Force Princess Shayla: long voluminous wavy chestnut-brown hair crowned with a white & periwinkle-blue floral wreath, deep sapphire teardrop pendant, pure ivory-white off-shoulder ethereal gown with draped angel sleeves and matching floral waist garland.",
            paletteHexes = listOf("#F6F7FA", "#D5DBE6", "#8B9BFF", "#C4B8FF", "#2348C8", "#4B2E1E", "#EBC09D", "#05070C"),
            referenceGalleryFiles = listOf(
                "Screenshot_20261128_102951_Google.jpg",
                "gallery/mentors/master_shayla/option_b.png",
            ),
            expressions = listOf(
                MentorExpressionBeat(MentorExpressionState.DEFAULT_IDLE, 6, 155, true, "Warm radiant smile with hands gently clasped at heart, soft breeze swaying wavy chestnut hair and sheer angel sleeves."),
                MentorExpressionBeat(MentorExpressionState.HAPPY, 6, 125, true, "Joyful bright smile, sparkling eyes, glowing floral wreath and uplifting Animarium light motes."),
                MentorExpressionBeat(MentorExpressionState.SAD, 6, 175, true, "Tender compassionate empathy, gently downturned brows, clasped hands and soft blue mist."),
                MentorExpressionBeat(MentorExpressionState.SERIOUS, 6, 135, true, "Determined royal resolve, lifted chin, glowing sapphire pendant and steady Wild Spirit aura."),
                MentorExpressionBeat(MentorExpressionState.ENCOURAGING, 6, 135, true, "Warm supportive smile, gentle nod, luminous golden-white Animarium glow."),
                MentorExpressionBeat(MentorExpressionState.CONCERNED, 6, 140, true, "Anxious raised brows, slight gasp expression, swirling protective spring ripples."),
            ),
        ),
        MasterId.CAPTAIN_MITCHELL to MentorSpriteSpec(
            masterId = MasterId.CAPTAIN_MITCHELL,
            masterSpriteRes = R.drawable.img_mentor_master_mitchell_option_b,
            expressionSheetRes = R.drawable.hd_anim_mentor_master_mitchell_expressions,
            masterResourceName = "img_mentor_master_mitchell_option_b",
            expressionSheetResourceName = "hd_anim_mentor_master_mitchell_expressions",
            masterMd5 = "dfcdbf651bf0298f48426aa309f8b35b",
            expressionSheetMd5 = "7ed72cbf44e834e0056915f236c871f2",
            personalityIdleTitle = "Aquabase Command Stance",
            personalityIdleDescription = "Crisp disciplined Lightspeed Rescue naval officer posture in peaked captain's cap and double-breasted dark coat with brass buttons and star-flanked nameplate.",
            visualReferenceSummary = "Canon Lightspeed Rescue Captain William Mitchell: black naval captain's peaked cap with double gold band and gold anchor-wreath crest, neatly trimmed brown mustache, midnight-navy double-breasted officer coat over black crewneck with twin rows of brass buttons and star-flanked gold MITCHELL nameplate.",
            paletteHexes = listOf("#0F1724", "#070B12", "#E8BE42", "#FCE486", "#5A3B28", "#EFC19D", "#05070C"),
            referenceGalleryFiles = listOf(
                "public/assets/aistudio/Screenshot_20261128_102602_Google_dd4dba32.jpg",
                "gallery/mentors/master_mitchell/option_b.png",
            ),
            expressions = listOf(
                MentorExpressionBeat(MentorExpressionState.DEFAULT_IDLE, 6, 165, true, "Firm upright officer posture, warm confident half-smile beneath brown mustache, subtle cap-brim and brass button sheen."),
                MentorExpressionBeat(MentorExpressionState.HAPPY, 6, 135, true, "Warm proud commander smile, crinkled eyes, bright gold anchor-crest and star-nameplate glint."),
                MentorExpressionBeat(MentorExpressionState.SAD, 6, 180, true, "Heavy solemn gaze reflecting rescue burden, lowered brow and slow exhale under peaked cap shadow."),
                MentorExpressionBeat(MentorExpressionState.SERIOUS, 6, 125, true, "Sharp stern command glare, firm jaw set, pulsing Aquabase crimson alert rim light."),
                MentorExpressionBeat(MentorExpressionState.ENCOURAGING, 6, 135, true, "Confident approving nod, reassuring veteran smile, crisp officer readiness beat."),
                MentorExpressionBeat(MentorExpressionState.CONCERNED, 6, 130, true, "Tightened brows, tense posture, flashing Aquabase amber warning telemetry."),
            ),
        ),
        MasterId.DIMITRIA to MentorSpriteSpec(
            masterId = MasterId.DIMITRIA,
            masterSpriteRes = R.drawable.img_mentor_master_dimitria_option_b,
            expressionSheetRes = R.drawable.hd_anim_mentor_master_dimitria_expressions,
            masterResourceName = "img_mentor_master_dimitria_option_b",
            expressionSheetResourceName = "hd_anim_mentor_master_dimitria_expressions",
            masterMd5 = "4566d644af3d3a85f71d1d45c74b7837",
            expressionSheetMd5 = "aef6859175ee47c1a2fe6104d69fb416",
            personalityIdleTitle = "Inquiris Contemplative Drift",
            personalityIdleDescription = "Serene enigmatic gaze above her translucent pearlescent-white face veil inside a luminous sky-blue Power Chamber energy tube.",
            visualReferenceSummary = "Canon Turbo Dimitria: voluminous wavy dark-brown hair styled half-up with pearlescent hair ornament, iconic sheer pearlescent-white face veil draped from nose bridge over flowing white robes with silver-pearl chest brooch inside a bright sky-blue energy tube.",
            paletteHexes = listOf("#F4EEF2", "#DECED6", "#48C2E6", "#2690B8", "#3B2620", "#DCE8F4", "#D89F86", "#05070C"),
            referenceGalleryFiles = listOf(
                "Screenshot_20261128_103341_Google.jpg",
                "gallery/mentors/master_dimitria/option_b.png",
            ),
            expressions = listOf(
                MentorExpressionBeat(MentorExpressionState.DEFAULT_IDLE, 6, 160, true, "Graceful poised gaze above sheer white face veil, subtle contemplative head tilt, rippling sky-blue energy tube."),
                MentorExpressionBeat(MentorExpressionState.HAPPY, 6, 135, true, "Warm crinkling smiling eyes above veil, uplifted brows, luminous sky-blue and pearl starlight motes."),
                MentorExpressionBeat(MentorExpressionState.SAD, 6, 180, true, "Quiet reflective sorrow, soft lowered eyelids above veil, hushed deep-blue chamber glow."),
                MentorExpressionBeat(MentorExpressionState.SERIOUS, 6, 130, true, "Piercing all-seeing gaze, focused arched brows, intensified sky-blue energy column."),
                MentorExpressionBeat(MentorExpressionState.ENCOURAGING, 6, 140, true, "Gentle approving head tilt, warm bright eyes, silver-pearl brooch shimmer."),
                MentorExpressionBeat(MentorExpressionState.CONCERNED, 6, 135, true, "Inquiring raised brows, alert eyes above veil, rippling chamber distortion waves."),
            ),
        ),
    )

    fun specFor(masterId: MasterId): MentorSpriteSpec =
        specsByMaster[masterId] ?: specsByMaster.getValue(MasterId.ZORDON)

    val allSpecs: List<MentorSpriteSpec>
        get() = MasterId.entries.map { specFor(it) }
}

/**
 * Option B Front-Facing Expressive Mentor Preview Renderer.
 * Renders every Mentor strictly FRONT-FACING, slightly larger than standard Ranger portraits,
 * with thick #05070C outlines, 4-tone cel shading, personality-driven idle cadence, and live
 * facial/aura transitions across Happiness, Sadness, Seriousness, Encouragement, and Concern.
 */
@Composable
fun MentorExpressiveSpritePreview(
    master: MasterId,
    expression: MentorExpressionState = MentorExpressionState.DEFAULT_IDLE,
    size: Dp = 74.dp,
    modifier: Modifier = Modifier,
) {
    val spec = remember(master) { MentorSpriteCatalog.specFor(master) }
    val expressionSheet = remember(spec.expressionSheetRes) {
        ApprovedRangerBitmapStore.loadDrawable(spec.expressionSheetRes)
    }
    val masterBitmap = remember(spec.masterSpriteRes) {
        ApprovedRangerBitmapStore.loadDrawable(spec.masterSpriteRes)
    }
    val beat = remember(spec, expression) {
        spec.expressions.firstOrNull { it.expression == expression } ?: spec.expressions.first()
    }
    val cycleDurationMs = remember(beat) {
        (beat.frameCount * beat.frameDurationMs).coerceAtLeast(600)
    }

    val transition = rememberInfiniteTransition(label = "mentor_expr_${master.id}_${expression.stateKey}")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = cycleDurationMs,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "mentor_bob_phase",
    )

    val ink = Color(0xFF05070C)
    val bob = sin(phase * 2f * PI).toFloat()
    val pulse = 0.5f + 0.5f * sin(phase * 2f * PI).toFloat()

    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = "${master.masterName} front-facing ${expression.label} sprite preview"
            },
    ) {
        val w = this.size.width
        val h = this.size.height

        // Production Option B Front-Facing 288x288-Cell Expressive HD Sprite-Sheet Renderer
        if (expressionSheet != null) {
            val cols = spec.expressionSheetColumns.coerceAtLeast(1)
            val rows = spec.expressionSheetRows.coerceAtLeast(1)
            val cellW = (expressionSheet.width / cols).coerceAtLeast(1)
            val cellH = (expressionSheet.height / rows).coerceAtLeast(1)
            val row = expression.ordinal.coerceIn(0, rows - 1)
            val col = ((phase * cols).toInt()).coerceIn(0, cols - 1)
            val dstW = w.roundToInt().coerceAtLeast(1)
            val dstH = h.roundToInt().coerceAtLeast(1)
            drawImage(
                image = expressionSheet,
                srcOffset = IntOffset(col * cellW, row * cellH),
                srcSize = IntSize(cellW, cellH),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(dstW, dstH),
                filterQuality = FilterQuality.None,
            )
            return@Canvas
        }
        if (masterBitmap != null) {
            val dstW = w.roundToInt().coerceAtLeast(1)
            val dstH = h.roundToInt().coerceAtLeast(1)
            drawImage(
                image = masterBitmap,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(masterBitmap.width, masterBitmap.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(dstW, dstH),
                filterQuality = FilterQuality.None,
            )
            return@Canvas
        }

        val cx = w * 0.5f
        val bobY = when (expression) {
            MentorExpressionState.HAPPY -> -kotlin.math.abs(bob) * h * 0.045f
            MentorExpressionState.SAD -> h * 0.025f + bob * h * 0.012f
            MentorExpressionState.SERIOUS -> bob * h * 0.01f
            else -> bob * h * 0.026f
        }
        val auraAlpha = when (expression) {
            MentorExpressionState.HAPPY, MentorExpressionState.ENCOURAGING -> 0.42f + 0.25f * pulse
            MentorExpressionState.SERIOUS -> 0.50f + 0.25f * pulse
            MentorExpressionState.SAD -> 0.16f + 0.08f * pulse
            MentorExpressionState.CONCERNED -> 0.28f + 0.30f * pulse
            MentorExpressionState.DEFAULT_IDLE -> 0.28f + 0.18f * pulse
        }
        val auraColor = when (expression) {
            MentorExpressionState.HAPPY -> Color(0xFFFFD859)
            MentorExpressionState.SAD -> Color(0xFF5A80B8)
            MentorExpressionState.SERIOUS -> master.accentColor
            MentorExpressionState.CONCERNED -> Color(0xFFFF8A4C)
            else -> master.accentColor
        }

        // Outer ambient mentor aura ring
        drawCircle(
            color = auraColor.copy(alpha = auraAlpha),
            radius = w * 0.44f,
            center = Offset(cx, h * 0.50f + bobY * 0.4f),
        )

        val headCy = h * 0.42f + bobY
        val headRx = w * 0.23f
        val headRy = h * 0.24f

        when (master) {
            MasterId.ZORDON -> {
                // Canon MMPR/Zeo/Turbo Zordon: Glowing cyan-aqua plasma cylinder + dark metallic finned pedestal collar
                drawRoundRect(
                    color = Color(0xFF1D8BB8),
                    topLeft = Offset(cx - w * 0.29f, h * 0.06f),
                    size = Size(w * 0.58f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                )
                drawRoundRect(
                    color = Color(0xFF68EEFF).copy(alpha = 0.42f + 0.18f * pulse),
                    topLeft = Offset(cx - w * 0.24f, h * 0.10f),
                    size = Size(w * 0.48f, h * 0.78f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                )
                // Floating holographic pale blue-white bald Eltarian head
                drawOval(
                    color = Color(0xFFC7E8F5),
                    topLeft = Offset(cx - headRx, headCy - headRy),
                    size = Size(headRx * 2f, headRy * 2f),
                )
                drawOval(
                    color = Color(0xFF6EAAC4),
                    topLeft = Offset(cx - headRx, headCy - headRy),
                    size = Size(headRx * 2f, headRy * 2f),
                    style = Stroke(width = w * 0.026f),
                )
                // Dark metallic Command Center top cap & finned bottom pedestal collar
                drawRect(Color(0xFF27323A), Offset(cx - w * 0.30f, h * 0.05f), Size(w * 0.60f, h * 0.075f))
                drawRect(Color(0xFF27323A), Offset(cx - w * 0.30f, h * 0.84f), Size(w * 0.60f, h * 0.11f))
                for (fin in -2..2) {
                    drawRect(
                        color = Color(0xFF475864),
                        topLeft = Offset(cx + fin * w * 0.10f - w * 0.022f, h * 0.84f),
                        size = Size(w * 0.044f, h * 0.10f),
                    )
                }
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(cx - w * 0.29f, h * 0.06f),
                    size = Size(w * 0.58f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = Stroke(width = w * 0.036f),
                )
            }

            MasterId.GOSEI -> {
                // Canon Megaforce Gosei: Gold-framed ivory-white octagonal metallic monolith
                val maskRect = Offset(cx - w * 0.28f, h * 0.12f + bobY)
                val maskSize = Size(w * 0.56f, h * 0.76f)
                // Burnished gold stepped outer frame
                drawRoundRect(
                    color = Color(0xFFD4A22A),
                    topLeft = maskRect,
                    size = maskSize,
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                )
                // Ivory-white metallic faceplate inside gold frame
                drawRoundRect(
                    color = Color(0xFFEEF0EC),
                    topLeft = Offset(maskRect.x + w * 0.06f, maskRect.y + h * 0.06f),
                    size = Size(maskSize.width - w * 0.12f, maskSize.height - h * 0.14f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                )
                // Gold forehead winged guardian crest + glowing red-orange central gem
                drawOval(
                    color = Color(0xFFD4A22A),
                    topLeft = Offset(cx - w * 0.11f, maskRect.y + h * 0.09f),
                    size = Size(w * 0.22f, h * 0.11f),
                )
                drawCircle(
                    color = Color(0xFFFF4522),
                    radius = w * 0.032f,
                    center = Offset(cx, maskRect.y + h * 0.135f),
                )
                // Angular metallic gold brow & cheek armor plates framing mint-cyan eyes
                drawRect(
                    color = Color(0xFFE5B536),
                    topLeft = Offset(maskRect.x + w * 0.05f, headCy - h * 0.10f),
                    size = Size(maskSize.width - w * 0.10f, h * 0.14f),
                )
                // Pewter-grey sculpted nose ridge
                drawRoundRect(
                    color = Color(0xFF9EA4A0),
                    topLeft = Offset(cx - w * 0.045f, headCy + h * 0.03f),
                    size = Size(w * 0.09f, h * 0.17f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
                )
                // Beveled gold chin keystone
                drawRoundRect(
                    color = Color(0xFFD4A22A),
                    topLeft = Offset(cx - w * 0.08f, maskRect.y + maskSize.height - h * 0.11f),
                    size = Size(w * 0.16f, h * 0.12f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                )
                drawRoundRect(
                    color = ink,
                    topLeft = maskRect,
                    size = maskSize,
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = Stroke(width = w * 0.036f),
                )
            }

            else -> {
                // Humanoid Front-Facing Mentors: Kaku, Shayla, Mitchell, Dimitria
                val robeColor = when (master) {
                    MasterId.MASTER_KAKU -> Color(0xFF7A262B) // Canon burgundy-crimson tangzhuang tunic
                    MasterId.PRINCESS_SHAYLA -> Color(0xFFF6F7FA) // Canon pure ivory-white ethereal gown
                    MasterId.CAPTAIN_MITCHELL -> Color(0xFF0F1724) // Canon midnight-navy double-breasted coat
                    MasterId.DIMITRIA -> Color(0xFFF4EEF2) // Canon sheer pearlescent-white draped robes
                    else -> master.accentColor
                }
                val trimColor = when (master) {
                    MasterId.MASTER_KAKU -> Color(0xFF141418) // Black knotted frog clasps
                    MasterId.PRINCESS_SHAYLA -> Color(0xFF8B9BFF) // White & periwinkle floral trim
                    MasterId.CAPTAIN_MITCHELL -> Color(0xFFE8BE42) // Officer brass buttons & gold nameplate
                    MasterId.DIMITRIA -> Color(0xFFDCE8F4) // Silver-pearl chest brooch
                    else -> master.secondaryAccent
                }
                val skinColor = when (master) {
                    MasterId.DIMITRIA -> Color(0xFFD89F86)
                    MasterId.MASTER_KAKU -> Color(0xFFE6B38F)
                    MasterId.PRINCESS_SHAYLA -> Color(0xFFEBC09D)
                    else -> Color(0xFFEFC19D)
                }

                // Back hair for Princess Shayla / Luminous sky-blue Power Chamber tube + dark wavy hair for Dimitria
                if (master == MasterId.PRINCESS_SHAYLA) {
                    drawRoundRect(
                        color = Color(0xFF4B2E1E), // Canon wavy chestnut-brown hair
                        topLeft = Offset(cx - w * 0.31f, headCy - headRy * 0.78f),
                        size = Size(w * 0.62f, h * 0.56f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                    )
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(cx - w * 0.31f, headCy - headRy * 0.78f),
                        size = Size(w * 0.62f, h * 0.56f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                        style = Stroke(width = w * 0.032f),
                    )
                } else if (master == MasterId.DIMITRIA) {
                    // Canon bright sky-blue Power Chamber energy tube background
                    drawRoundRect(
                        color = Color(0xFF48C2E6).copy(alpha = 0.55f + 0.18f * pulse),
                        topLeft = Offset(cx - w * 0.36f, h * 0.06f),
                        size = Size(w * 0.72f, h * 0.88f),
                        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    )
                    // Voluminous wavy dark-brown back hair
                    drawRoundRect(
                        color = Color(0xFF3B2620),
                        topLeft = Offset(cx - w * 0.30f, headCy - headRy * 0.90f),
                        size = Size(w * 0.60f, h * 0.52f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                    )
                }

                // Symmetrical Front-Facing Shoulders & Robes/Uniform
                val torsoTop = headCy + headRy * 0.72f
                drawRoundRect(
                    color = robeColor,
                    topLeft = Offset(cx - w * 0.32f, torsoTop),
                    size = Size(w * 0.64f, h * 0.34f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                )
                when (master) {
                    MasterId.MASTER_KAKU -> {
                        // Vertical center seam + black knotted frog clasps
                        drawLine(
                            color = Color(0xFF4E1519),
                            start = Offset(cx, torsoTop + h * 0.02f),
                            end = Offset(cx, torsoTop + h * 0.32f),
                            strokeWidth = w * 0.022f,
                        )
                        for (idx in 0..2) {
                            val cyClasp = torsoTop + h * (0.07f + idx * 0.09f)
                            drawLine(
                                color = trimColor,
                                start = Offset(cx - w * 0.055f, cyClasp),
                                end = Offset(cx + w * 0.055f, cyClasp),
                                strokeWidth = w * 0.036f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                    MasterId.PRINCESS_SHAYLA -> {
                        // Canon deep sapphire teardrop pendant + floral waist garland accents
                        drawCircle(
                            color = Color(0xFF2348C8),
                            radius = w * 0.042f,
                            center = Offset(cx, torsoTop + h * 0.09f),
                        )
                        drawCircle(
                            color = Color(0xFFE8BE42),
                            radius = w * 0.042f,
                            center = Offset(cx, torsoTop + h * 0.09f),
                            style = Stroke(width = w * 0.015f),
                        )
                        for (dot in -2..2) {
                            drawCircle(
                                color = if (dot % 2 == 0) Color(0xFF8B9BFF) else Color(0xFFFFFFFF),
                                radius = w * 0.024f,
                                center = Offset(cx + dot * w * 0.075f, torsoTop + h * 0.25f),
                            )
                        }
                    }
                    MasterId.CAPTAIN_MITCHELL -> {
                        // Black crewneck undershirt V + brass double-breasted buttons + gold MITCHELL nameplate
                        drawRect(
                            color = Color(0xFF070B12),
                            topLeft = Offset(cx - w * 0.07f, torsoTop),
                            size = Size(w * 0.14f, h * 0.12f),
                        )
                        // Gold star-flanked nameplate on officer's left breast (viewer-right)
                        drawRect(
                            color = trimColor,
                            topLeft = Offset(cx + w * 0.06f, torsoTop + h * 0.11f),
                            size = Size(w * 0.15f, h * 0.042f),
                        )
                        // Twin double-breasted brass buttons
                        drawCircle(trimColor, w * 0.026f, Offset(cx - w * 0.09f, torsoTop + h * 0.21f))
                        drawCircle(trimColor, w * 0.026f, Offset(cx + w * 0.05f, torsoTop + h * 0.22f))
                        drawCircle(trimColor, w * 0.026f, Offset(cx - w * 0.09f, torsoTop + h * 0.29f))
                        drawCircle(trimColor, w * 0.026f, Offset(cx + w * 0.05f, torsoTop + h * 0.30f))
                    }
                    MasterId.DIMITRIA -> {
                        // Draped sheer pearlescent shawl folds + silver-pearl center chest brooch
                        drawLine(
                            color = Color(0xFFDECED6),
                            start = Offset(cx - w * 0.24f, torsoTop + h * 0.04f),
                            end = Offset(cx + w * 0.18f, torsoTop + h * 0.22f),
                            strokeWidth = w * 0.042f,
                            cap = StrokeCap.Round,
                        )
                        drawOval(
                            color = Color(0xFFDCE8F4),
                            topLeft = Offset(cx - w * 0.065f, torsoTop + h * 0.16f),
                            size = Size(w * 0.13f, h * 0.085f),
                        )
                    }
                    else -> Unit
                }
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(cx - w * 0.32f, torsoTop),
                    size = Size(w * 0.64f, h * 0.34f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = Stroke(width = w * 0.034f),
                )

                // Front-Facing Chibi Head
                drawOval(
                    color = skinColor,
                    topLeft = Offset(cx - headRx, headCy - headRy),
                    size = Size(headRx * 2f, headRy * 2f),
                )
                // Hair / Headwear / Facial Hair per Mentor
                when (master) {
                    MasterId.MASTER_KAKU -> {
                        // Wavy jet-black hair above burgundy martial headband
                        drawArc(
                            color = Color(0xFF141418),
                            startAngle = 185f,
                            sweepAngle = 170f,
                            useCenter = true,
                            topLeft = Offset(cx - headRx * 1.03f, headCy - headRy * 1.12f),
                            size = Size(headRx * 2.06f, headRy * 1.18f),
                        )
                        // Burgundy-crimson cloth headband across forehead
                        drawRoundRect(
                            color = Color(0xFF7A262B),
                            topLeft = Offset(cx - headRx * 0.96f, headCy - headRy * 0.72f),
                            size = Size(headRx * 1.92f, headRy * 0.34f),
                            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                        )
                        // Distinctive jet-black mustache & full chin goatee
                        drawRoundRect(
                            color = Color(0xFF141418),
                            topLeft = Offset(cx - w * 0.095f, headCy + headRy * 0.22f),
                            size = Size(w * 0.19f, h * 0.045f),
                            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
                        )
                        drawOval(
                            color = Color(0xFF141418),
                            topLeft = Offset(cx - w * 0.085f, headCy + headRy * 0.64f),
                            size = Size(w * 0.17f, h * 0.10f),
                        )
                    }
                    MasterId.PRINCESS_SHAYLA -> {
                        // Wavy chestnut-brown hair + full white & periwinkle-blue floral wreath crown
                        drawArc(
                            color = Color(0xFF4B2E1E),
                            startAngle = 185f,
                            sweepAngle = 170f,
                            useCenter = true,
                            topLeft = Offset(cx - headRx * 1.03f, headCy - headRy * 1.06f),
                            size = Size(headRx * 2.06f, headRy * 1.12f),
                        )
                        for (b in -2..2) {
                            val bx = cx + b * headRx * 0.38f
                            val by = headCy - headRy * (0.58f - kotlin.math.abs(b) * 0.04f)
                            drawCircle(
                                color = if (b % 2 == 0) Color(0xFFFFFFFF) else Color(0xFF8B9BFF),
                                radius = w * 0.045f,
                                center = Offset(bx, by),
                            )
                        }
                    }
                    MasterId.CAPTAIN_MITCHELL -> {
                        // Canon Lightspeed Rescue black naval captain's peaked cap + gold braid + anchor emblem
                        drawOval(
                            color = Color(0xFF0F1724),
                            topLeft = Offset(cx - headRx * 1.24f, headCy - headRy * 1.38f),
                            size = Size(headRx * 2.48f, headRy * 0.92f),
                        )
                        // Glossy black brim
                        drawRoundRect(
                            color = Color(0xFF070B12),
                            topLeft = Offset(cx - headRx * 0.98f, headCy - headRy * 0.64f),
                            size = Size(headRx * 1.96f, headRy * 0.26f),
                            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                        )
                        // Double gold braid band + gold anchor-wreath crest
                        drawLine(
                            color = Color(0xFFE8BE42),
                            start = Offset(cx - headRx * 0.92f, headCy - headRy * 0.66f),
                            end = Offset(cx + headRx * 0.92f, headCy - headRy * 0.66f),
                            strokeWidth = w * 0.045f,
                            cap = StrokeCap.Round,
                        )
                        drawOval(
                            color = Color(0xFFE8BE42),
                            topLeft = Offset(cx - w * 0.07f, headCy - headRy * 1.22f),
                            size = Size(w * 0.14f, h * 0.10f),
                        )
                        drawOval(
                            color = ink,
                            topLeft = Offset(cx - headRx * 1.24f, headCy - headRy * 1.38f),
                            size = Size(headRx * 2.48f, headRy * 0.92f),
                            style = Stroke(width = w * 0.03f),
                        )
                        // Neatly trimmed brown mustache
                        drawRoundRect(
                            color = Color(0xFF5A3B28),
                            topLeft = Offset(cx - w * 0.085f, headCy + headRy * 0.24f),
                            size = Size(w * 0.17f, h * 0.042f),
                            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
                        )
                    }
                    MasterId.DIMITRIA -> {
                        // Half-up dark-brown hair + pearlescent crown hair ornament
                        drawArc(
                            color = Color(0xFF3B2620),
                            startAngle = 185f,
                            sweepAngle = 170f,
                            useCenter = true,
                            topLeft = Offset(cx - headRx * 1.02f, headCy - headRy * 1.10f),
                            size = Size(headRx * 2.04f, headRy * 1.02f),
                        )
                        drawRoundRect(
                            color = Color(0xFFF4EEF2),
                            topLeft = Offset(cx - w * 0.065f, headCy - headRy * 1.18f),
                            size = Size(w * 0.13f, h * 0.09f),
                            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                        )
                    }
                    else -> Unit
                }
                drawOval(
                    color = ink,
                    topLeft = Offset(cx - headRx, headCy - headRy),
                    size = Size(headRx * 2f, headRy * 2f),
                    style = Stroke(width = w * 0.032f),
                )
            }
        }

        // Front-Facing Expressive Eyes, Brows & Mouth driven by MentorExpressionState
        val eyeY = headCy - headRy * 0.04f
        val eyeOffsetX = headRx * 0.42f
        val eyeColor = when (master) {
            MasterId.ZORDON -> Color(0xFF1A4E6E) // Sculpted holographic eyes inside blue-white face
            MasterId.GOSEI -> Color(0xFF26FFD2) // Canon electric mint-cyan eyes
            else -> ink
        }

        when (expression) {
            MentorExpressionState.HAPPY -> {
                // Warm joyful arc eyes
                drawArc(
                    color = eyeColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - eyeOffsetX - w * 0.045f, eyeY - h * 0.025f),
                    size = Size(w * 0.09f, h * 0.06f),
                    style = Stroke(width = w * 0.032f, cap = StrokeCap.Round),
                )
                drawArc(
                    color = eyeColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx + eyeOffsetX - w * 0.045f, eyeY - h * 0.025f),
                    size = Size(w * 0.09f, h * 0.06f),
                    style = Stroke(width = w * 0.032f, cap = StrokeCap.Round),
                )
            }
            else -> {
                if (master == MasterId.GOSEI) {
                    // Canon polygonal glowing mint-cyan optic bars
                    drawRoundRect(
                        color = eyeColor,
                        topLeft = Offset(cx - eyeOffsetX - w * 0.065f, eyeY - h * 0.028f),
                        size = Size(w * 0.13f, h * 0.056f),
                        cornerRadius = CornerRadius(w * 0.015f, w * 0.015f),
                    )
                    drawRoundRect(
                        color = eyeColor,
                        topLeft = Offset(cx + eyeOffsetX - w * 0.065f, eyeY - h * 0.028f),
                        size = Size(w * 0.13f, h * 0.056f),
                        cornerRadius = CornerRadius(w * 0.015f, w * 0.015f),
                    )
                } else {
                    val eyeRadius = if (expression == MentorExpressionState.SERIOUS) w * 0.030f else w * 0.036f
                    drawCircle(eyeColor, radius = eyeRadius, center = Offset(cx - eyeOffsetX, eyeY))
                    drawCircle(eyeColor, radius = eyeRadius, center = Offset(cx + eyeOffsetX, eyeY))
                }
            }
        }

        // Expressive eyebrows
        val browY = eyeY - h * 0.068f
        val browColor = when (master) {
            MasterId.CAPTAIN_MITCHELL -> Color(0xFF5A3B28)
            MasterId.ZORDON -> Color(0xFF286588)
            else -> ink
        }
        when (expression) {
            MentorExpressionState.SERIOUS -> {
                drawLine(browColor, Offset(cx - eyeOffsetX - w * 0.05f, browY - h * 0.015f), Offset(cx - eyeOffsetX + w * 0.045f, browY + h * 0.022f), w * 0.030f, StrokeCap.Round)
                drawLine(browColor, Offset(cx + eyeOffsetX + w * 0.05f, browY - h * 0.015f), Offset(cx + eyeOffsetX - w * 0.045f, browY + h * 0.022f), w * 0.030f, StrokeCap.Round)
            }
            MentorExpressionState.SAD, MentorExpressionState.CONCERNED -> {
                drawLine(browColor, Offset(cx - eyeOffsetX - w * 0.05f, browY + h * 0.02f), Offset(cx - eyeOffsetX + w * 0.045f, browY - h * 0.018f), w * 0.028f, StrokeCap.Round)
                drawLine(browColor, Offset(cx + eyeOffsetX + w * 0.05f, browY + h * 0.02f), Offset(cx + eyeOffsetX - w * 0.045f, browY - h * 0.018f), w * 0.028f, StrokeCap.Round)
            }
            else -> {
                drawLine(browColor, Offset(cx - eyeOffsetX - w * 0.045f, browY), Offset(cx - eyeOffsetX + w * 0.045f, browY), w * 0.024f, StrokeCap.Round)
                drawLine(browColor, Offset(cx + eyeOffsetX - w * 0.045f, browY), Offset(cx + eyeOffsetX + w * 0.045f, browY), w * 0.024f, StrokeCap.Round)
            }
        }

        // Expressive mouth / vocal wave (Dimitria wears her iconic translucent pearlescent-white face veil!)
        if (master == MasterId.DIMITRIA) {
            val veilTop = headCy + headRy * 0.14f
            drawRoundRect(
                color = Color(0xFFF6F0F4).copy(alpha = 0.90f),
                topLeft = Offset(cx - headRx * 0.96f, veilTop),
                size = Size(headRx * 1.92f, headRy * 1.10f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            )
            drawLine(
                color = Color(0xFFDECED6),
                start = Offset(cx - headRx * 0.90f, veilTop + h * 0.01f),
                end = Offset(cx + headRx * 0.90f, veilTop + h * 0.01f),
                strokeWidth = w * 0.022f,
                cap = StrokeCap.Round,
            )
        } else {
            val mouthY = if (master == MasterId.GOSEI) headCy + headRy * 0.92f else headCy + headRy * 0.45f
            val mouthPath = Path()
            when (expression) {
                MentorExpressionState.HAPPY, MentorExpressionState.ENCOURAGING -> {
                    mouthPath.moveTo(cx - w * 0.075f, mouthY - h * 0.01f)
                    mouthPath.quadraticTo(cx, mouthY + h * 0.065f, cx + w * 0.075f, mouthY - h * 0.01f)
                }
                MentorExpressionState.SAD -> {
                    mouthPath.moveTo(cx - w * 0.065f, mouthY + h * 0.035f)
                    mouthPath.quadraticTo(cx, mouthY - h * 0.025f, cx + w * 0.065f, mouthY + h * 0.035f)
                }
                MentorExpressionState.SERIOUS -> {
                    mouthPath.moveTo(cx - w * 0.065f, mouthY + h * 0.01f)
                    mouthPath.lineTo(cx + w * 0.065f, mouthY + h * 0.01f)
                }
                MentorExpressionState.CONCERNED -> {
                    mouthPath.moveTo(cx - w * 0.055f, mouthY + h * 0.02f)
                    mouthPath.quadraticTo(cx, mouthY - h * 0.01f, cx + w * 0.055f, mouthY + h * 0.02f)
                }
                MentorExpressionState.DEFAULT_IDLE -> {
                    mouthPath.moveTo(cx - w * 0.065f, mouthY)
                    mouthPath.quadraticTo(cx, mouthY + h * (if (master == MasterId.GOSEI) 0.005f else 0.032f), cx + w * 0.065f, mouthY)
                }
            }
            val mouthColor = when (master) {
                MasterId.ZORDON -> Color(0xFF1A4E6E)
                MasterId.GOSEI -> Color(0xFFFF4522) // Canon glowing red-orange vocal mouth slit
                else -> ink
            }
            drawPath(
                path = mouthPath,
                color = mouthColor,
                style = Stroke(width = if (master == MasterId.GOSEI) w * 0.038f else w * 0.028f, cap = StrokeCap.Round),
            )
        }
    }
}

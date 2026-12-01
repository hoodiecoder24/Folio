// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.ui.components.sprig

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import com.pennywiseai.tracker.ui.animations.rememberAnimationsEnabled
import com.pennywiseai.tracker.ui.theme.colorscheme.FolioColors
import com.pennywiseai.tracker.ui.theme.isDark
import kotlin.math.PI
import kotlin.math.sin

/** Sprig's moods (docs/design/folio-design.md §6). */
enum class SprigMood { Calm, Happy, Relaxed, Nervous, Sad, VerySad, Celebrating, Sleepy, Thinking }

/** Things Sprig can wear. */
enum class SprigAccessory { Crown, Nightcap }

/** How the mouth is drawn. */
internal enum class Mouth { Smile, BigSmile, Flat, Wobbly, Frown, Open, Sleepy }

/**
 * One frame of Sprig, every part's position in the 0..100 box. Each part moves on its own, so a
 * mood is just a set of these numbers (and an animation over them).
 */
internal data class SprigPose(
    /** Up is negative; the whole character. */
    val lift: Float = 0f,
    /** Squash below 1, stretch above. */
    val squash: Float = 1f,
    /** Each leaf's angle in degrees: positive spreads outward and down (droop). */
    val leafLeft: Float = 0f,
    val leafRight: Float = 0f,
    /** 0 open .. 1 shut. */
    val blink: Float = 0f,
    /** Pupil offset, -1..1 on each axis. */
    val lookX: Float = 0f,
    val lookY: Float = 0f,
    val mouth: Mouth = Mouth.Smile,
    /** Arm angles in degrees: 0 hanging, 150 raised. */
    val armLeft: Float = 15f,
    val armRight: Float = 15f,
    /** Right arm shows a thumbs up. */
    val thumbsUp: Boolean = false,
    /** 0 none, 1 one tear on the left, 2 a stream under both eyes. */
    val tears: Int = 0,
    /** Tear progress down the cheek, 0..1. */
    val tearFall: Float = 0f,
    val sweat: Boolean = false,
    /** A coin to the right that Sprig glances at. */
    val coin: Boolean = false,
    val cheeks: Float = 0.85f,
    val accessory: SprigAccessory? = null,
)

/** Sprig's colours for a theme. */
internal data class SprigColors(
    val body: Color,
    val belly: Color,
    val leaf: Color,
    val ink: Color,
    val cheek: Color,
    val water: Color,
)

@Composable
internal fun sprigColors(): SprigColors {
    val dark = MaterialTheme.colorScheme.isDark
    return SprigColors(
        body = if (dark) FolioColors.GreenDark else FolioColors.GreenLight,
        belly = Color.White.copy(alpha = 0.10f),
        leaf = if (dark) FolioColors.LeafDark else FolioColors.LeafLight,
        ink = Color(0xFF0E0F11),
        cheek = Color(0xFFFFB3C7),
        water = Color(0xFF7DD3FC),
    )
}

/** The old mascot's moods, as Sprig shows them. */
fun com.pennywiseai.tracker.ui.components.mascot.MascotMood.toSprigMood(): SprigMood = when (this) {
    com.pennywiseai.tracker.ui.components.mascot.MascotMood.Calm -> SprigMood.Calm
    com.pennywiseai.tracker.ui.components.mascot.MascotMood.Happy -> SprigMood.Happy
    com.pennywiseai.tracker.ui.components.mascot.MascotMood.Thinking -> SprigMood.Thinking
    com.pennywiseai.tracker.ui.components.mascot.MascotMood.Worried -> SprigMood.Nervous
    com.pennywiseai.tracker.ui.components.mascot.MascotMood.Asleep -> SprigMood.Sleepy
}

/** The still pose of a mood: what Sprig looks like with animations off. */
internal fun SprigMood.restPose(accessory: SprigAccessory? = null): SprigPose = when (this) {
    SprigMood.Calm -> SprigPose(mouth = Mouth.Smile)
    SprigMood.Happy -> SprigPose(mouth = Mouth.BigSmile, armLeft = 40f, armRight = 40f, leafLeft = -6f, leafRight = -6f)
    SprigMood.Relaxed -> SprigPose(mouth = Mouth.Smile, lookX = 0.8f, lookY = 0.2f, coin = true)
    SprigMood.Nervous -> SprigPose(mouth = Mouth.Wobbly, sweat = true, leafLeft = -14f, leafRight = -14f, lookX = -0.3f, armLeft = 5f, armRight = 5f)
    SprigMood.Sad -> SprigPose(mouth = Mouth.Frown, tears = 1, tearFall = 0.5f, leafLeft = 28f, leafRight = 28f, lookY = 0.5f, cheeks = 0.45f)
    SprigMood.VerySad -> SprigPose(mouth = Mouth.Open, tears = 2, tearFall = 0.6f, leafLeft = 40f, leafRight = 40f, lookY = 0.4f, cheeks = 0.45f)
    SprigMood.Celebrating -> SprigPose(mouth = Mouth.Open, armLeft = 150f, armRight = 150f, blink = 0f, leafLeft = -10f, leafRight = -10f)
    SprigMood.Sleepy -> SprigPose(mouth = Mouth.Sleepy, blink = 0.85f, leafLeft = 18f, leafRight = 18f, armLeft = 8f, armRight = 8f)
    SprigMood.Thinking -> SprigPose(mouth = Mouth.Flat, lookX = 0.6f, lookY = -0.7f, armRight = 120f)
}.copy(accessory = accessory)

/**
 * Sprig, Folio's mascot: a round seedling with two leaves, big eyes, a small mouth and tiny
 * arms. Decorative (silent to accessibility): the screen around it says what it means. With
 * animations off it holds [restPose]; otherwise each mood moves gently and never loops a
 * sound or a haptic.
 */
@Composable
fun Sprig(
    mood: SprigMood,
    size: Dp,
    modifier: Modifier = Modifier,
    accessory: SprigAccessory? = null,
    /** Plays one stretch (arms up, a long body) when it first shows; for mornings. */
    stretch: Boolean = false,
) {
    val rest = mood.restPose(accessory)
    val colors = sprigColors()
    val animate = rememberAnimationsEnabled()
    val stretching = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(stretch, animate) {
        if (stretch && animate) {
            stretching.animateTo(1f, tween(STRETCH_MS / 2))
            stretching.animateTo(0f, tween(STRETCH_MS / 2))
        }
    }
    val base = if (animate) animatedPose(mood, rest) else rest
    val s = stretching.value
    val pose = if (s == 0f) base else base.copy(
        armLeft = base.armLeft + (160f - base.armLeft) * s,
        armRight = base.armRight + (160f - base.armRight) * s,
        squash = base.squash + 0.08f * s,
        blink = maxOf(base.blink, 0.8f * s),
        mouth = if (s > 0.3f) Mouth.Open else base.mouth,
    )
    Canvas(modifier.size(size).clearAndSetSemantics {}) {
        scale(this.size.minDimension / BOX, pivot = Offset.Zero) { drawSprig(pose, colors) }
    }
}

/** A mood's gentle loop around its rest pose: bounce, sway, blink, tears rolling, a wipe. */
@Composable
private fun animatedPose(mood: SprigMood, rest: SprigPose): SprigPose {
    val clock = rememberInfiniteTransition(label = "sprig")
    val t by clock.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(LOOP_MS, easing = LinearEasing), RepeatMode.Restart),
        label = "sprig_t",
    )
    val wave = sin(t * 2 * PI).toFloat()
    // A blink near the end of every loop, a slow one when calm.
    val blink = blinkAt(t, if (mood == SprigMood.Calm) 0.12f else 0.07f)
    return when (mood) {
        SprigMood.Calm -> rest.copy(blink = blink, lift = wave * 0.6f)
        SprigMood.Happy -> rest.copy(
            lift = -kotlin.math.abs(wave) * 4f,
            squash = 1f + kotlin.math.abs(wave) * 0.04f,
            leafLeft = rest.leafLeft + wave * 8f,
            leafRight = rest.leafRight - wave * 8f,
            blink = blink,
        )
        SprigMood.Relaxed -> rest.copy(lift = wave * 0.8f, lookX = 0.5f + wave * 0.3f, blink = blink)
        SprigMood.Nervous -> rest.copy(lookX = wave * 0.5f, lift = sin(t * 12 * PI).toFloat() * 0.5f, blink = blink)
        SprigMood.Sad -> rest.copy(tearFall = t, lift = wave * 0.4f)
        SprigMood.VerySad -> {
            // Cries for most of the loop, then wipes its eyes and gives a thumbs up.
            val wiping = t > 0.72f
            if (!wiping) {
                rest.copy(tearFall = (t / 0.72f), lift = sin(t * 10 * PI).toFloat() * 0.8f)
            } else {
                rest.copy(
                    tears = 0, mouth = Mouth.Smile, leafLeft = 6f, leafRight = 6f, lookY = 0f,
                    armLeft = 120f, armRight = 70f, thumbsUp = true, blink = 0.6f,
                )
            }
        }
        SprigMood.Celebrating -> rest.copy(
            lift = -kotlin.math.abs(wave) * 7f,
            armLeft = 130f + wave * 20f,
            armRight = 130f - wave * 20f,
            leafLeft = rest.leafLeft + wave * 12f,
            leafRight = rest.leafRight - wave * 12f,
        )
        SprigMood.Sleepy -> rest.copy(lift = wave * 1.2f, squash = 1f - wave * 0.02f)
        SprigMood.Thinking -> rest.copy(lookX = 0.6f + wave * 0.2f, blink = blink)
    }
}

private fun blinkAt(t: Float, width: Float): Float {
    val d = kotlin.math.abs(t - 0.9f)
    return if (d < width / 2) 1f - d / (width / 2) else 0f
}

private const val BOX = 100f
private const val LOOP_MS = 2600
private const val STRETCH_MS = 900

/** Draws Sprig into a 100×100 box. Also used by the home-screen widget's still image. */
internal fun DrawScope.drawSprig(pose: SprigPose, c: SprigColors) {
    translate(top = pose.lift) {
        scale(scaleX = 2f - pose.squash, scaleY = pose.squash, pivot = Offset(50f, 92f)) {
            drawLeaves(pose, c)
            drawArms(pose, c)
            drawBody(pose, c)
            drawFace(pose, c)
        }
    }
    drawAccessory(pose)
    if (pose.coin) drawCoin(Offset(88f, 74f + pose.lift * 0.3f))
}

private val BODY_CENTER = Offset(50f, 62f)
private const val BODY_W = 64f
private const val BODY_H = 58f

private fun bodyPath(): Path = Path().apply {
    addOval(androidx.compose.ui.geometry.Rect(BODY_CENTER.x - BODY_W / 2, BODY_CENTER.y - BODY_H / 2, BODY_CENTER.x + BODY_W / 2, BODY_CENTER.y + BODY_H / 2))
}

private fun DrawScope.drawBody(pose: SprigPose, c: SprigColors) {
    drawPath(bodyPath(), c.body)
    // A soft highlight on the belly for roundness.
    drawOval(c.belly, topLeft = Offset(38f, 78f), size = Size(24f, 10f))
}

private fun leafPath(): Path = Path().apply {
    // Points up and to the right from the stem tip at (0,0); mirrored for the left leaf.
    moveTo(0f, 0f)
    cubicTo(4f, -10f, 14f, -16f, 26f, -14f)
    cubicTo(24f, -3f, 13f, 3f, 0f, 0f)
    close()
}

private fun DrawScope.drawLeaves(pose: SprigPose, c: SprigColors) {
    val tip = Offset(50f, 30f)
    drawLine(c.leaf, Offset(50f, 36f), tip, strokeWidth = 4f, cap = StrokeCap.Round)
    val leaf = leafPath()
    // Right leaf a little larger, so it reads as a sprout.
    rotate(pose.leafRight, pivot = tip) {
        translate(tip.x, tip.y) { scale(1.05f, pivot = Offset.Zero) { drawPath(leaf, c.leaf) } }
    }
    rotate(-pose.leafLeft, pivot = tip) {
        translate(tip.x, tip.y) { scale(-0.85f, 0.85f, pivot = Offset.Zero) { drawPath(leaf, c.leaf) } }
    }
}

private fun DrawScope.drawArms(pose: SprigPose, c: SprigColors) {
    // Little rounded stubs from the body's sides; angle 0 hangs down, 150 is raised.
    fun arm(shoulder: Offset, angle: Float, mirror: Float) {
        rotate(mirror * angle, pivot = shoulder) {
            drawRoundRect(
                c.leaf,
                topLeft = Offset(shoulder.x - 4f, shoulder.y),
                size = Size(8f, 17f),
                cornerRadius = CornerRadius(4f, 4f),
            )
        }
    }
    arm(Offset(21f, 68f), pose.armLeft, 1f)
    arm(Offset(79f, 68f), pose.armRight, -1f)
    if (pose.thumbsUp) {
        val hand = Offset(79f, 68f).let { s ->
            val a = Math.toRadians((90.0 + pose.armRight)).toFloat()
            Offset(s.x - 15f * kotlin.math.cos(a) * -1f, s.y - 15f * sin(a) * -1f)
        }
        drawCircle(c.leaf, radius = 4.5f, center = hand)
        drawRoundRect(c.leaf, topLeft = Offset(hand.x - 1.5f, hand.y - 9f), size = Size(3.5f, 7f), cornerRadius = CornerRadius(2f, 2f))
    }
}

private fun DrawScope.drawFace(pose: SprigPose, c: SprigColors) {
    val eyeY = 58f
    for (x in listOf(39f, 61f)) {
        val eye = Offset(x, eyeY)
        // Big dark eyes with two highlights.
        drawOval(c.ink, topLeft = Offset(eye.x - 6f, eye.y - 7.5f), size = Size(12f, 15f))
        val px = eye.x + pose.lookX * 1.8f
        val py = eye.y + pose.lookY * 2.2f
        drawCircle(Color.White, radius = 2.6f, center = Offset(px + 1.8f, py - 2.8f))
        drawCircle(Color.White.copy(alpha = 0.7f), radius = 1.2f, center = Offset(px - 2.2f, py + 2.4f))
        // Eyelid: body colour coming down from the top of the eye.
        if (pose.blink > 0.02f) {
            val lid = Path().apply { addOval(androidx.compose.ui.geometry.Rect(eye.x - 6.5f, eye.y - 8f, eye.x + 6.5f, eye.y + 8f)) }
            clipPath(lid) {
                drawRect(c.body, topLeft = Offset(eye.x - 7f, eye.y - 8f), size = Size(14f, 16f * pose.blink))
            }
            if (pose.blink > 0.7f) {
                drawLine(c.ink, Offset(eye.x - 5f, eye.y - 8f + 16f * pose.blink), Offset(eye.x + 5f, eye.y - 8f + 16f * pose.blink), 1.6f, StrokeCap.Round)
            }
        }
    }
    // Cheeks.
    drawOval(c.cheek.copy(alpha = pose.cheeks), topLeft = Offset(28f, 67f), size = Size(9f, 5f))
    drawOval(c.cheek.copy(alpha = pose.cheeks), topLeft = Offset(63f, 67f), size = Size(9f, 5f))
    drawMouth(pose.mouth, c.ink)
    drawTears(pose, c)
    if (pose.sweat) drawDrop(Offset(80f, 44f), 3.2f, c.water)
}

private fun DrawScope.drawMouth(mouth: Mouth, ink: Color) {
    val stroke = Stroke(width = 2.2f, cap = StrokeCap.Round)
    val p = Path()
    when (mouth) {
        Mouth.Smile -> { p.moveTo(45f, 72f); p.quadraticTo(50f, 76f, 55f, 72f) }
        Mouth.BigSmile -> {
            p.moveTo(43f, 71f); p.quadraticTo(50f, 80f, 57f, 71f); p.close()
            drawPath(p, ink); return
        }
        Mouth.Flat -> { p.moveTo(46f, 73f); p.lineTo(54f, 73f) }
        Mouth.Wobbly -> { p.moveTo(44f, 74f); p.quadraticTo(46.5f, 71f, 49f, 74f); p.quadraticTo(51.5f, 77f, 54f, 74f); p.quadraticTo(55f, 73f, 56f, 73.5f) }
        Mouth.Frown -> { p.moveTo(45f, 75f); p.quadraticTo(50f, 70.5f, 55f, 75f) }
        Mouth.Open -> { drawOval(ink, topLeft = Offset(46f, 70f), size = Size(8f, 7f)); return }
        Mouth.Sleepy -> { drawOval(ink, topLeft = Offset(48f, 71f), size = Size(4f, 4f)); return }
    }
    drawPath(p, ink, style = stroke)
}

private fun DrawScope.drawTears(pose: SprigPose, c: SprigColors) {
    if (pose.tears == 0) return
    val fall = pose.tearFall.coerceIn(0f, 1f)
    // One cartoon tear rolls down from the left eye.
    drawDrop(Offset(34f, 66f + fall * 14f), 2.6f, c.water)
    if (pose.tears >= 2) {
        // Two little streams: a ribbon under each eye plus a falling drop.
        for (x in listOf(37f, 63f)) {
            drawLine(c.water.copy(alpha = 0.85f), Offset(x, 64f), Offset(x, 64f + 10f + fall * 8f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        }
        drawDrop(Offset(66f, 72f + ((fall + 0.5f) % 1f) * 14f), 2.4f, c.water)
    }
}

private fun DrawScope.drawDrop(at: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(at.x, at.y - r * 2.2f)
        quadraticTo(at.x + r * 1.2f, at.y - r * 0.4f, at.x + r, at.y + r * 0.2f)
        quadraticTo(at.x, at.y + r * 1.6f, at.x - r, at.y + r * 0.2f)
        quadraticTo(at.x - r * 1.2f, at.y - r * 0.4f, at.x, at.y - r * 2.2f)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawCoin(at: Offset) {
    drawCircle(FolioColors.Gold, radius = 6f, center = at)
    drawCircle(Color(0xFFD97706), radius = 6f, center = at, style = Stroke(1.2f))
    drawCircle(Color(0xFFD97706), radius = 3.2f, center = at, style = Stroke(1f))
}

private fun DrawScope.drawAccessory(pose: SprigPose) {
    when (pose.accessory) {
        null -> Unit
        SprigAccessory.Crown -> translate(top = pose.lift) {
            val p = Path().apply {
                moveTo(40f, 36f); lineTo(42f, 26f); lineTo(46f, 31f); lineTo(50f, 23f)
                lineTo(54f, 31f); lineTo(58f, 26f); lineTo(60f, 36f); close()
            }
            drawPath(p, FolioColors.Gold)
            drawCircle(Color(0xFFD97706), radius = 1.3f, center = Offset(50f, 31f))
        }
        SprigAccessory.Nightcap -> translate(top = pose.lift) {
            // A floppy cap over the top of the head, the tip falling to the right.
            val cap = Path().apply {
                moveTo(23f, 46f)
                cubicTo(24f, 24f, 46f, 14f, 66f, 20f)
                cubicTo(80f, 24f, 90f, 34f, 92f, 46f)
                quadraticTo(86f, 40f, 78f, 40f)
                lineTo(77f, 46f)
                close()
            }
            drawPath(cap, Color(0xFF7C9CBF))
            drawRoundRect(Color(0xFFE4E4E7), topLeft = Offset(21f, 42f), size = Size(58f, 7f), cornerRadius = CornerRadius(3.5f, 3.5f))
            drawCircle(Color(0xFFE4E4E7), radius = 4.5f, center = Offset(92f, 47f))
        }
    }
}

package com.boxingtrainer.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.boxingtrainer.app.data.Category
import com.boxingtrainer.app.data.Technique
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------------------
// Animation model
// ---------------------------------------------------------------------------

/**
 * A body pose. The world is measured in "units" (the boxer is about 9 units tall):
 * x runs toward the bag, y runs up from the floor.
 * Hand positions (lx, rx) are relative to the hip; ly / ry are heights above the floor.
 */
data class Pose(
    val hipX: Float = 0f,
    val duck: Float = 0f,
    val lean: Float = 0.08f,
    val twist: Float = 0f,
    val headDx: Float = 0f,
    val headDy: Float = 0f,
    val lx: Float = 1.9f,
    val ly: Float = 7.3f,
    val le: Float = 0f,       // 0 = elbow down, 1 = elbow raised (hooks)
    val rx: Float = 1.3f,
    val ry: Float = 7.0f,
    val re: Float = 0f,
    val lf: Float = 0f,       // lead foot offset
    val lfy: Float = 0f,      // lead foot lift
    val rf: Float = 0f,       // rear foot offset
    val rfy: Float = 0f       // rear foot lift
)

private fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t

private fun blend(a: Pose, b: Pose, t: Float) = Pose(
    hipX = mix(a.hipX, b.hipX, t), duck = mix(a.duck, b.duck, t),
    lean = mix(a.lean, b.lean, t), twist = mix(a.twist, b.twist, t),
    headDx = mix(a.headDx, b.headDx, t), headDy = mix(a.headDy, b.headDy, t),
    lx = mix(a.lx, b.lx, t), ly = mix(a.ly, b.ly, t), le = mix(a.le, b.le, t),
    rx = mix(a.rx, b.rx, t), ry = mix(a.ry, b.ry, t), re = mix(a.re, b.re, t),
    lf = mix(a.lf, b.lf, t), lfy = mix(a.lfy, b.lfy, t),
    rf = mix(a.rf, b.rf, t), rfy = mix(a.rfy, b.rfy, t)
)

data class Hit(val time: Float, val strength: Float)

data class Demo(
    val duration: Float,
    val frames: List<Pair<Float, Pose>>,
    val hits: List<Hit>,
    val labels: List<Pair<Float, String>>,
    val note: String = ""
) {
    fun poseAt(t: Float): Pose {
        if (t <= frames.first().first) return frames.first().second
        for (i in 0 until frames.size - 1) {
            val (t0, p0) = frames[i]
            val (t1, p1) = frames[i + 1]
            if (t <= t1) {
                val u = ((t - t0) / (t1 - t0)).coerceIn(0f, 1f)
                val smooth = u * u * (3f - 2f * u)
                return blend(p0, p1, smooth)
            }
        }
        return frames.last().second
    }

    /** Bag swing in degrees; positive = swings away from the boxer. */
    fun bagAngle(t: Float): Float {
        var a = 0f
        for (h in hits) {
            var dt = t - h.time
            if (dt < 0f) dt += duration
            a += h.strength * exp(-3.2f * dt) * sin(2f * PI.toFloat() * 1.4f * dt)
        }
        return a
    }

    fun labelAt(t: Float): String =
        labels.lastOrNull { it.first <= t + 0.1f }?.second ?: ""
}

private data class Move(val pre: Pose, val peak: Pose, val strength: Float)

// ---------------------------------------------------------------------------
// Demo library
// ---------------------------------------------------------------------------

private const val HIT_X = 4.4f

object Demos {
    private val G = Pose()

    private val moves: Map<String, Move> = mapOf(
        "jab" to Move(
            pre = G.copy(hipX = -0.1f, lean = 0.02f, twist = -0.1f, lx = 1.5f, ly = 7.2f),
            peak = Pose(
                hipX = 0.5f, lean = 0.22f, twist = 0.6f, headDx = 0.1f,
                lx = HIT_X - 0.5f, ly = 7.35f, rx = 1.2f, ry = 7.0f, lf = 0.4f, rf = 0.3f
            ),
            strength = 6f
        ),
        "cross" to Move(
            pre = G.copy(hipX = -0.2f, lean = 0f, twist = -0.5f, lx = 1.8f, ly = 7.5f, rx = 0.8f, ry = 6.9f),
            peak = Pose(
                hipX = 0.7f, lean = 0.3f, twist = 1f, headDx = 0.15f,
                lx = 1.9f, ly = 7.5f, rx = HIT_X - 0.7f, ry = 7.3f, lf = 0.2f, rf = 0.5f
            ),
            strength = 11f
        ),
        "lead-hook" to Move(
            pre = G.copy(lean = 0.03f, twist = -0.5f, lx = 0.8f, ly = 7.4f, le = 1f),
            peak = Pose(
                hipX = 0.5f, lean = 0.2f, twist = 1f,
                lx = HIT_X - 0.5f, ly = 7.6f, le = 1f, rx = 1.1f, ry = 7.2f, lf = 0.3f, rf = 0.3f
            ),
            strength = 9f
        ),
        "rear-hook" to Move(
            pre = G.copy(lean = 0.03f, twist = 0.3f, rx = 0.5f, ry = 7.4f, re = 1f),
            peak = Pose(
                hipX = 0.6f, lean = 0.25f, twist = 1f,
                lx = 1.7f, ly = 7.5f, rx = HIT_X - 0.6f, ry = 7.6f, re = 1f, lf = 0.2f, rf = 0.5f
            ),
            strength = 10f
        ),
        "lead-upper" to Move(
            pre = G.copy(duck = 0.7f, lean = 0.12f, lx = 1.8f, ly = 5.2f),
            peak = Pose(
                hipX = 0.4f, lean = 0.15f, twist = 0.5f,
                lx = HIT_X - 0.4f, ly = 8.1f, lf = 0.3f, rf = 0.3f
            ),
            strength = 7f
        ),
        "rear-upper" to Move(
            pre = G.copy(duck = 0.8f, lean = 0.15f, rx = 1.4f, ry = 5.0f),
            peak = Pose(
                hipX = 0.5f, lean = 0.2f, twist = 1f,
                lx = 1.7f, ly = 7.5f, rx = HIT_X - 0.5f, ry = 8.1f, lf = 0.2f, rf = 0.4f
            ),
            strength = 9f
        ),
        "overhand" to Move(
            pre = G.copy(lean = -0.02f, twist = -0.6f, rx = 0.2f, ry = 8.8f, re = 1f),
            peak = Pose(
                hipX = 0.7f, lean = 0.32f, twist = 1f, headDy = -0.2f,
                lx = 1.7f, ly = 7.5f, rx = HIT_X - 0.7f, ry = 7.9f, re = 1f, lf = 0.3f, rf = 0.5f
            ),
            strength = 12f
        ),
        "body-shot" to Move(
            pre = G.copy(duck = 1.1f, lean = 0.2f, twist = -0.4f, lx = 1.0f, ly = 5.2f, le = 1f),
            peak = Pose(
                hipX = 0.4f, duck = 1.2f, lean = 0.3f, twist = 1f,
                lx = HIT_X - 0.4f, ly = 5.2f, le = 1f, rx = 1.0f, ry = 6.2f, lf = 0.3f
            ),
            strength = 8f
        ),
        "slip" to Move(
            pre = G,
            peak = Pose(
                hipX = -0.3f, duck = 0.3f, lean = -0.18f, twist = 0.6f,
                headDx = -0.5f, headDy = -0.3f, lx = 1.7f, ly = 7.0f, rx = 1.2f, ry = 6.9f
            ),
            strength = -5f
        ),
        "bob-weave" to Move(
            pre = G,
            peak = Pose(
                hipX = -0.1f, duck = 1.5f, lean = 0.35f, headDy = -0.4f,
                lx = 1.9f, ly = 6.0f, rx = 1.4f, ry = 5.9f
            ),
            strength = -5f
        ),
        "parry" to Move(
            pre = G.copy(lx = 1.8f, ly = 7.2f),
            peak = G.copy(hipX = 0.1f, lean = 0.1f, lx = 2.7f, ly = 7.7f),
            strength = 0f
        ),
        "shoulder-roll" to Move(
            pre = G,
            peak = Pose(
                lean = -0.08f, twist = 0.9f, headDx = -0.35f, headDy = -0.35f,
                lx = 1.2f, ly = 6.0f, rx = 1.2f, ry = 7.3f
            ),
            strength = 0f
        )
    )

    private val defenseNote = "The swinging bag stands in for an incoming punch. Move your head off the line."

    fun forTechnique(t: Technique): Demo = when {
        t.category == Category.COMBO -> comboDemo(t)
        moves.containsKey(t.id) -> singleDemo(moves.getValue(t.id), t.name, t.category == Category.DEFENSE)
        else -> customDemo(t.id)
    }

    private fun singleDemo(m: Move, label: String, defense: Boolean): Demo = Demo(
        duration = 1.5f,
        frames = listOf(
            0f to G, 0.35f to m.pre, 0.55f to m.peak, 0.7f to m.peak, 1.1f to G, 1.5f to G
        ),
        hits = if (m.strength != 0f) listOf(Hit(0.55f, m.strength)) else emptyList(),
        labels = listOf(0.55f to label.substringAfter("· ")),
        note = if (defense) defenseNote else ""
    )

    private fun moveForStep(step: String): Move? {
        val s = step.lowercase()
        return when {
            "slip" in s -> moves["slip"]
            "bob" in s -> moves["bob-weave"]
            "body" in s -> moves["body-shot"]
            "lead hook" in s -> moves["lead-hook"]
            "rear hook" in s -> moves["rear-hook"]
            "rear uppercut" in s -> moves["rear-upper"]
            "lead uppercut" in s -> moves["lead-upper"]
            "jab" in s -> moves["jab"]
            "cross" in s -> moves["cross"]
            "hook" in s -> moves["lead-hook"]
            "uppercut" in s -> moves["rear-upper"]
            else -> null
        }
    }

    private fun comboDemo(t: Technique): Demo {
        val frames = mutableListOf<Pair<Float, Pose>>(0f to G)
        val hits = mutableListOf<Hit>()
        val labels = mutableListOf<Pair<Float, String>>()
        var tt = 0.3f
        for (step in t.steps) {
            val m = moveForStep(step) ?: continue
            val peakT = tt + 0.2f
            frames += tt to m.pre
            frames += peakT to m.peak
            frames += (peakT + 0.12f) to m.peak
            if (m.strength != 0f) hits += Hit(peakT, m.strength)
            labels += peakT to step.substringAfter(". ")
            tt = peakT + 0.3f
        }
        frames += (tt + 0.1f) to G
        frames += (tt + 0.6f) to G
        return Demo(
            duration = tt + 0.6f,
            frames = frames,
            hits = hits,
            labels = labels,
            note = if (t.steps.any { moveForStep(it)?.strength?.let { s -> s < 0f } == true }) defenseNote else ""
        )
    }

    private fun customDemo(id: String): Demo = when (id) {
        "guard" -> {
            val tight = G.copy(lx = 1.5f, ly = 7.6f, rx = 1.1f, ry = 7.5f, headDy = -0.25f, duck = 0.15f)
            Demo(
                2.0f,
                listOf(0f to G, 0.5f to tight, 1.0f to G, 1.5f to tight, 2.0f to G),
                emptyList(),
                emptyList(),
                "Gloves at the cheekbones, elbows in, chin tucked."
            )
        }

        "step-slide" -> Demo(
            2.0f,
            listOf(
                0f to G,
                0.3f to G.copy(hipX = 0.15f, lf = 0.7f, lfy = 0.25f),
                0.6f to G.copy(hipX = 0.35f, lf = 0.35f, rf = 0.3f, rfy = 0.2f),
                0.9f to G.copy(hipX = 0.7f),
                1.2f to G.copy(hipX = 0.7f, rf = -0.5f, rfy = 0.25f),
                1.5f to G.copy(hipX = 0.35f, rf = -0.2f, lf = -0.3f, lfy = 0.25f),
                1.8f to G,
                2.0f to G
            ),
            emptyList(),
            emptyList(),
            "Move the foot closest to the direction you travel first, then slide the other."
        )

        "pivot" -> Demo(
            2.0f,
            listOf(
                0f to G,
                0.5f to G.copy(hipX = 0.1f, twist = 1f, lean = 0.12f, rf = 0.4f, rfy = 0.3f, lx = 1.8f),
                1.0f to G.copy(hipX = 0.1f, twist = 1f, lean = 0.12f, rf = 0.4f, lx = 1.8f),
                1.5f to G,
                2.0f to G
            ),
            emptyList(),
            emptyList(),
            "Plant the lead foot and swing the rear leg around it."
        )

        "circle" -> Demo(
            2.0f,
            listOf(
                0f to G,
                0.3f to G.copy(hipX = 0.2f, lf = 0.5f, lfy = 0.2f),
                0.6f to G.copy(hipX = 0.3f, lf = 0.2f, rf = 0.4f, rfy = 0.2f),
                1.0f to G.copy(hipX = -0.1f, lf = -0.3f, lfy = 0.2f),
                1.4f to G.copy(hipX = -0.2f, rf = -0.3f, rfy = 0.2f),
                1.8f to G,
                2.0f to G
            ),
            emptyList(),
            emptyList(),
            "Small steps, never crossing your feet."
        )

        else -> Demo(
            1.6f,
            listOf(
                0f to G,
                0.4f to G.copy(duck = 0.2f, lfy = 0.2f),
                0.8f to G,
                1.2f to G.copy(duck = 0.2f, rfy = 0.2f),
                1.6f to G
            ),
            emptyList(),
            emptyList(),
            "Stay light on the balls of your feet with soft knees."
        )
    }
}

// ---------------------------------------------------------------------------
// Drawing
// ---------------------------------------------------------------------------

private const val BAG_X = 5.9f

private class Proj(val ox: Float, val gy: Float, val s: Float) {
    fun p(x: Float, y: Float) = Offset(ox + x * s, gy - y * s)
}

private fun ik(
    sx: Float, sy: Float, tx: Float, ty: Float,
    a: Float, b: Float, bend: Float
): FloatArray {
    var dx = tx - sx
    val dy = ty - sy
    var d = sqrt(dx * dx + dy * dy)
    if (d < 0.001f) {
        dx = 0.001f
        d = 0.001f
    }
    val dd = d.coerceIn(abs(a - b) + 0.05f, a + b - 0.02f)
    val ux = dx / d
    val uy = dy / d
    val l = (a * a - b * b + dd * dd) / (2f * dd)
    val h = sqrt(max(0f, a * a - l * l))
    return floatArrayOf(
        sx + ux * l - uy * h * bend,
        sy + uy * l + ux * h * bend,
        sx + ux * dd,
        sy + uy * dd
    )
}

/** Arm with elbow blended between "down" (e = 0) and "raised" (e = 1). */
private fun arm(sx: Float, sy: Float, tx: Float, ty: Float, e: Float): FloatArray {
    val down = ik(sx, sy, tx, ty, 2.0f, 1.9f, -1f)
    val up = ik(sx, sy, tx, ty, 2.0f, 1.9f, 1f)
    return floatArrayOf(
        mix(down[0], up[0], e), mix(down[1], up[1], e), down[2], down[3]
    )
}

private val Skin = Color(0xFFE0AC84)
private val Shirt = Color(0xFFF0F0F0)
private val Shorts = Color(0xFFB71C1C)
private val LegFront = Color(0xFFC8C8D0)
private val LegBack = Color(0xFF8A8A94)
private val GloveLead = Color(0xFFE53935)
private val GloveRear = Color(0xFFB71C1C)

private fun DrawScope.drawScene(pr: Proj, pose: Pose, bagDeg: Float) {
    val s = pr.s
    val limb = 0.42f * s

    // floor and ceiling
    drawLine(Color(0xFF3A3A44), pr.p(-2.5f, 0f), pr.p(8.5f, 0f), strokeWidth = 3f)
    drawLine(Color(0xFF3A3A44), pr.p(BAG_X - 1.5f, 12.2f), pr.p(BAG_X + 1.5f, 12.2f), strokeWidth = 6f, cap = StrokeCap.Round)

    // heavy bag (rotates about its ceiling pivot; positive = away from boxer)
    val pivot = pr.p(BAG_X, 12.2f)
    rotate(degrees = -bagDeg, pivot = pivot) {
        val chainTop = pr.p(BAG_X, 12.2f)
        drawLine(Color(0xFF7A7A85), chainTop, pr.p(BAG_X - 0.8f, 8.8f), strokeWidth = 3f)
        drawLine(Color(0xFF7A7A85), chainTop, pr.p(BAG_X + 0.8f, 8.8f), strokeWidth = 3f)
        drawRoundRect(
            color = Color(0xFF8B2E2E),
            topLeft = pr.p(BAG_X - 1.2f, 8.8f),
            size = Size(2.4f * s, 5.4f * s),
            cornerRadius = CornerRadius(0.7f * s, 0.7f * s)
        )
        drawLine(Color(0x55FFFFFF), pr.p(BAG_X - 1.2f, 7.9f), pr.p(BAG_X + 1.2f, 7.9f), strokeWidth = 3f)
        drawLine(Color(0x55FFFFFF), pr.p(BAG_X - 1.2f, 4.6f), pr.p(BAG_X + 1.2f, 4.6f), strokeWidth = 3f)
    }

    // ----- boxer -----
    val h = 4.2f - pose.duck
    val hx = pose.hipX
    val sx = hx + 3f * sin(pose.lean)
    val sy = h + 3f * cos(pose.lean)
    val leadSx = sx + 0.25f * pose.twist
    val rearSx = sx - 0.25f * pose.twist

    // legs
    val rearLeg = ik(hx - 0.15f, h, hx - 1.0f + pose.rf, pose.rfy, 2.3f, 2.2f, 1f)
    val leadLeg = ik(hx + 0.15f, h, hx + 1.3f + pose.lf, pose.lfy, 2.3f, 2.2f, 1f)
    fun leg(l: FloatArray, hipXOff: Float, c: Color) {
        val hip = pr.p(hx + hipXOff, h)
        val knee = pr.p(l[0], l[1])
        val foot = pr.p(l[2], l[3])
        drawLine(c, hip, knee, strokeWidth = limb * 1.15f, cap = StrokeCap.Round)
        drawLine(c, knee, foot, strokeWidth = limb, cap = StrokeCap.Round)
        drawCircle(c, radius = limb * 0.7f, center = Offset(foot.x + 0.25f * s, foot.y - 0.1f * s))
    }
    leg(rearLeg, -0.15f, LegBack)

    // arms
    val rearArm = arm(rearSx, sy - 0.05f, hx + pose.rx, pose.ry, pose.re)
    val leadArm = arm(leadSx, sy, hx + pose.lx, pose.ly, pose.le)
    fun drawArm(a: FloatArray, shoulderX: Float, shoulderY: Float, glove: Color) {
        val sh = pr.p(shoulderX, shoulderY)
        val el = pr.p(a[0], a[1])
        val hand = pr.p(a[2], a[3])
        drawLine(Skin, sh, el, strokeWidth = limb, cap = StrokeCap.Round)
        drawLine(Skin, el, hand, strokeWidth = limb, cap = StrokeCap.Round)
        drawCircle(glove, radius = 0.55f * s, center = hand)
        drawCircle(Color(0x33000000), radius = 0.55f * s, center = hand, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
    }
    drawArm(rearArm, rearSx, sy - 0.05f, GloveRear)

    // torso and waist
    drawLine(Shirt, pr.p(hx, h + 0.2f), pr.p(sx, sy), strokeWidth = 1.0f * s, cap = StrokeCap.Round)
    drawCircle(Shorts, radius = 0.62f * s, center = pr.p(hx, h))

    leg(leadLeg, 0.15f, LegFront)

    // head
    val head = pr.p(sx + 0.25f + pose.headDx, sy + 1.15f + pose.headDy)
    drawLine(Skin, pr.p(sx, sy), head, strokeWidth = 0.4f * s, cap = StrokeCap.Round)
    drawCircle(Skin, radius = 0.62f * s, center = head)
    drawLine(
        Color(0xFFE53935),
        Offset(head.x - 0.6f * s, head.y - 0.18f * s),
        Offset(head.x + 0.6f * s, head.y - 0.18f * s),
        strokeWidth = 0.2f * s
    )

    // lead arm on top
    drawArm(leadArm, leadSx, sy, GloveLead)
}

// ---------------------------------------------------------------------------
// Composable
// ---------------------------------------------------------------------------

@Composable
fun BagDemo(demo: Demo, modifier: Modifier = Modifier) {
    var playing by remember(demo) { mutableStateOf(true) }
    var slow by remember(demo) { mutableStateOf(false) }
    var time by remember(demo) { mutableFloatStateOf(0f) }

    LaunchedEffect(playing, slow, demo) {
        if (playing) {
            var last = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                val dt = (now - last) / 1_000_000_000f
                last = now
                val speed = if (slow) 0.4f else 1f
                time = (time + dt * speed) % demo.duration
            }
        }
    }

    val pose = demo.poseAt(time)
    val bagDeg = demo.bagAngle(time)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF15151A))
        ) {
            val scale = min(size.height / 13.2f, size.width / 11f)
            val ox = (size.width - 11f * scale) / 2f + 2.5f * scale
            val gy = size.height - 0.6f * scale
            drawScene(Proj(ox, gy, scale), pose, bagDeg)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(onClick = { playing = !playing }) {
                Text(if (playing) "Pause" else "Play")
            }
            FilterChip(
                selected = slow,
                onClick = { slow = !slow },
                label = { Text("Slow motion") }
            )
            Text(
                demo.labelAt(time),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (demo.note.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                demo.note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

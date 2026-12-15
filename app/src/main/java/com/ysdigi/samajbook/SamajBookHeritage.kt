package com.ysdigi.samajbook

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ysdigi.samajbook.ui.theme.Amber500
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold400
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Kumkum400
import com.ysdigi.samajbook.ui.theme.Kumkum500
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Kumkum800
import com.ysdigi.samajbook.ui.theme.Kumkum900
import com.ysdigi.samajbook.ui.theme.Kumkum950
import com.ysdigi.samajbook.ui.theme.ShadowBrown
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Shapes
// ---------------------------------------------------------------------------

/** `--radius-card` 1.25rem. */
val CardShape: Shape = RoundedCornerShape(20.dp)

/** `rounded-3xl`, used by hero cards / dark panels. */
val HeroShape: Shape = RoundedCornerShape(24.dp)

// ---------------------------------------------------------------------------
// Shadows
// ---------------------------------------------------------------------------

/** Website `shadow-soft`: 0 10px 30px -12px rgb(90 40 25 / .22). */
fun Modifier.softShadow(shape: Shape = CardShape, elevation: Dp = 8.dp): Modifier = shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    ambientColor = ShadowBrown.copy(alpha = .10f),
    spotColor = ShadowBrown.copy(alpha = .22f),
)

/** Website `shadow-glow` (kumkum) or a coloured glow such as btn-gold `shadow-gold-500/30`. */
fun Modifier.glowShadow(
    color: Color = Kumkum500,
    shape: Shape = CircleShape,
    elevation: Dp = 10.dp,
    spotAlpha: Float = .40f,
    ambientAlpha: Float = .25f,
): Modifier = shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    ambientColor = color.copy(alpha = ambientAlpha),
    spotColor = color.copy(alpha = spotAlpha),
)

/** Website `shadow-sm` (ghost buttons, inputs). */
fun Modifier.smallShadow(shape: Shape = CircleShape): Modifier = shadow(
    elevation = 1.dp,
    shape = shape,
    clip = false,
    spotColor = Ink900.copy(alpha = .05f),
)

// ---------------------------------------------------------------------------
// Hero gradients
// ---------------------------------------------------------------------------

private fun DrawScope.cssLinearGradient(angleDeg: Float, vararg stops: Pair<Float, Color>) {
    val rad = Math.toRadians(angleDeg.toDouble())
    val dx = sin(rad).toFloat()
    val dy = -cos(rad).toFloat()
    val length = abs(size.width * dx) + abs(size.height * dy)
    val start = Offset(center.x - dx * length / 2f, center.y - dy * length / 2f)
    val end = Offset(center.x + dx * length / 2f, center.y + dy * length / 2f)
    drawRect(Brush.linearGradient(colorStops = stops, start = start, end = end))
}

private fun DrawScope.radialGlow(cx: Float, cy: Float, radiusFactor: Float, color: Color) {
    val radius = max(size.width, size.height) * radiusFactor
    if (radius <= 0f) return
    drawRect(
        Brush.radialGradient(
            0f to color,
            .6f to Color.Transparent,
            center = Offset(size.width * cx, size.height * cy),
            radius = radius,
        ),
    )
}

/** `.hr-pattern` tile petals (88x88 viewBox), parsed once. */
private val HeritagePetalsPath: Path = PathParser().parsePathString(
    "M44 25c6 8 6 12 0 19-6-7-6-11 0-19zM44 44c6 8 6 12 0 19-6-7-6-11 0-19z" +
        "M25 44c8-6 12-6 19 0-7 6-11 6-19 0zM44 44c8-6 12-6 19 0-7 6-11 6-19 0z",
).toPath()

private fun DrawScope.heritagePattern(color: Color = Gold300.copy(alpha = .16f)) {
    val cell = 88.dp.toPx()
    val unit = cell / 88f
    val stroke = Stroke(width = 1.dp.toPx())
    // Stroke width is specified in scaled (viewBox) units for the petals.
    val petalStroke = Stroke(width = 1.dp.toPx() / unit)
    val r1 = 9.dp.toPx()
    val r2 = 19.dp.toPx()
    var y = 0f
    while (y < size.height + cell) {
        var x = 0f
        while (x < size.width + cell) {
            val c = Offset(x + cell / 2f, y + cell / 2f)
            drawCircle(color, radius = r1, center = c, style = stroke)
            drawCircle(color, radius = r2, center = c, style = stroke)
            translate(left = x, top = y) {
                scale(unit, unit, pivot = Offset.Zero) {
                    drawPath(HeritagePetalsPath, color, style = petalStroke)
                }
            }
            x += cell
        }
        y += cell
    }
}

/** Website `.gradient-hero` (160deg kumkum ramp + amber and kumkum glows). Clips to [shape]. */
fun Modifier.gradientHero(shape: Shape = RectangleShape): Modifier = clip(shape).drawBehind {
    cssLinearGradient(160f, 0f to Kumkum950, .55f to Kumkum800, 1f to Kumkum700)
    radialGlow(-.10f, .10f, .75f, Kumkum400.copy(alpha = .55f))
    radialGlow(.80f, -.10f, 1f, Amber500.copy(alpha = .35f))
}

/** Website `.hr-hero` (footer and dark heroes) with optional `.hr-pattern` overlay. Clips to [shape]. */
fun Modifier.heritageHero(shape: Shape = RectangleShape, pattern: Boolean = false): Modifier = clip(shape).drawBehind {
    cssLinearGradient(165f, 0f to Kumkum950, .35f to Kumkum900, .75f to Kumkum800, 1f to Kumkum700)
    radialGlow(-.05f, 1.05f, .8f, Kumkum500.copy(alpha = .45f))
    radialGlow(.88f, -.05f, .9f, Gold400.copy(alpha = .40f))
    if (pattern) heritagePattern()
}

/** Website `.hr-paper` dot texture: 1dp kumkum dots on a 20dp grid. */
fun Modifier.paperTexture(): Modifier = drawBehind {
    val step = 20.dp.toPx()
    val r = .5.dp.toPx().coerceAtLeast(1f)
    val color = Kumkum800.copy(alpha = .055f)
    var y = step / 2f
    while (y < size.height) {
        var x = step / 2f
        while (x < size.width) {
            drawCircle(color, radius = r, center = Offset(x, y))
            x += step
        }
        y += step
    }
}

/** Dark heritage hero panel (`.hr-hero` + `rounded-3xl` + optional `.hr-pattern`). */
@Composable
fun DarkHeritagePanel(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 22.dp,
    pattern: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .softShadow(HeroShape)
            .heritageHero(HeroShape, pattern = pattern)
            .padding(contentPadding),
        content = content,
    )
}

/** Simple alpha helper for decorative watermarks (e.g. broom-gadga at 25%). */
fun Modifier.watermark(alpha: Float = .25f): Modifier = alpha(alpha)

/** Scale helper used for press feedback in custom clickables. */
fun Modifier.pressScale(pressed: Boolean, pressedScale: Float = .95f): Modifier = scale(if (pressed) pressedScale else 1f)

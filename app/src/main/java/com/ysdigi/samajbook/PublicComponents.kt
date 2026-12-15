package com.ysdigi.samajbook

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.Cream
import com.ysdigi.samajbook.ui.theme.DisplayFontFamily
import com.ysdigi.samajbook.ui.theme.Gold100
import com.ysdigi.samajbook.ui.theme.Gold200
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold400
import com.ysdigi.samajbook.ui.theme.Gold500
import com.ysdigi.samajbook.ui.theme.Ink800
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Ink950
import com.ysdigi.samajbook.ui.theme.Kumkum500
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Neel800
import com.ysdigi.samajbook.ui.theme.Neel950
import com.ysdigi.samajbook.ui.theme.Sandal
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Public-page website tokens not (yet) in ui/theme/Color.kt
// ---------------------------------------------------------------------------

internal val PubNeel200 = Color(0xFFB3C8DE)
internal val PubNeel500 = Color(0xFF2F5D8C)
internal val PubNeel700 = Color(0xFF183A5C)
internal val PubHeroDark = Color(0xFF1D080D)
internal val PubGalleryDark = Color(0xFF0A0507)
internal val PubRose800 = Color(0xFF9F1239)
private val PubSandalTop = Color(0xFFF8ECD8)
internal val PubShineStart = Color(0xFFFFE680)
internal val PubGalleryRing = Color(0x29FFD678)

internal val PubCardRadius16 = RoundedCornerShape(16.dp)

// Strings on these pages are translated by the shared localizedText(...) and
// Text(...) wrapper in SamajBookLocalization.kt (keyed by the Hindi string).

// ---------------------------------------------------------------------------
// Backgrounds (.hr-neel, .hr-pattern, .hr-paper, .hr-sandal)
// ---------------------------------------------------------------------------

private fun DrawScope.pubLinear(angleDeg: Float, vararg stops: Pair<Float, Color>) {
    val rad = Math.toRadians(angleDeg.toDouble())
    val dx = sin(rad).toFloat()
    val dy = -cos(rad).toFloat()
    val length = abs(size.width * dx) + abs(size.height * dy)
    val start = Offset(center.x - dx * length / 2f, center.y - dy * length / 2f)
    val end = Offset(center.x + dx * length / 2f, center.y + dy * length / 2f)
    drawRect(Brush.linearGradient(colorStops = stops, start = start, end = end))
}

internal fun DrawScope.pubGlow(cx: Float, cy: Float, radiusFactor: Float, color: Color) {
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

/** `.hr-pattern`: 88dp tile, two rings plus four petals pointing N/E/S/W. */
internal fun DrawScope.pubPattern(color: Color = Gold300.copy(alpha = .16f)) {
    val cell = 88.dp.toPx()
    val stroke = Stroke(width = 1.dp.toPx())
    val r1 = 9.dp.toPx()
    val r2 = 19.dp.toPx()
    val petalLen = 14.dp.toPx()
    val petalW = 5.dp.toPx()
    var y = 0f
    while (y < size.height + cell) {
        var x = 0f
        while (x < size.width + cell) {
            val c = Offset(x + cell / 2f, y + cell / 2f)
            drawCircle(color, radius = r1, center = c, style = stroke)
            drawCircle(color, radius = r2, center = c, style = stroke)
            val petal = Path().apply {
                moveTo(c.x, c.y - r2)
                quadraticTo(c.x + petalW, c.y - r2 - petalLen / 2f, c.x, c.y - r2 - petalLen)
                quadraticTo(c.x - petalW, c.y - r2 - petalLen / 2f, c.x, c.y - r2)
                close()
            }
            for (k in 0 until 4) {
                rotate(k * 90f, c) { drawPath(petal, color, style = stroke) }
            }
            x += cell
        }
        y += cell
    }
}

internal fun Modifier.pubNeel(): Modifier = drawBehind {
    pubLinear(165f, 0f to Neel950, .6f to Neel800, 1f to PubNeel700)
    pubGlow(.9f, 0f, .8f, Gold400.copy(alpha = .16f))
    pubPattern()
}

internal fun Modifier.pubPaper(): Modifier = background(Cream).paperTexture()

internal fun Modifier.pubSandal(): Modifier = background(Brush.verticalGradient(listOf(PubSandalTop, Sandal)))

// ---------------------------------------------------------------------------
// Buttons (large 52dp hero/CTA/auth pills with trailing arrow)
// ---------------------------------------------------------------------------

internal enum class PubButtonStyle { Gold, Primary, Outline }

@Composable
internal fun PubBigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: PubButtonStyle = PubButtonStyle.Gold,
    enabled: Boolean = true,
    trailingIcon: ImageVector? = Icons.AutoMirrored.Filled.ArrowForward,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) .95f else 1f, label = "pubButtonScale")
    val brush: Brush
    val fg: Color
    val ring: Color
    val shadowMod: Modifier
    when (style) {
        PubButtonStyle.Gold -> {
            brush = Brush.horizontalGradient(listOf(Gold500, Gold300))
            fg = Ink950
            ring = Color.White.copy(alpha = .30f)
            shadowMod = Modifier.glowShadow(Gold500, spotAlpha = .30f, ambientAlpha = .18f)
        }
        PubButtonStyle.Primary -> {
            brush = Brush.horizontalGradient(listOf(Kumkum600, Kumkum500))
            fg = Color.White
            ring = Color.White.copy(alpha = .15f)
            shadowMod = Modifier.glowShadow()
        }
        PubButtonStyle.Outline -> {
            brush = Brush.horizontalGradient(listOf(Color.White.copy(alpha = .05f), Color.White.copy(alpha = .05f)))
            fg = Color.White
            ring = Color.White.copy(alpha = .40f)
            shadowMod = Modifier
        }
    }
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else .5f
            }
            .then(if (enabled) shadowMod else Modifier)
            .clip(CircleShape)
            .background(brush)
            .border(1.dp, ring, CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = fg),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .heightIn(min = 52.dp)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, color = fg, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        if (trailingIcon != null) {
            Spacer(Modifier.width(8.dp))
            Icon(trailingIcon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
internal fun PubSectionHeading(text: String, modifier: Modifier = Modifier, color: Color = Ink900, center: Boolean = true) {
    Text(
        text,
        modifier = modifier,
        color = color,
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 42.sp,
        textAlign = if (center) TextAlign.Center else TextAlign.Start,
    )
}

/** Highlights each of [words] (first occurrence) inside [full]. */
internal fun pubHighlighted(full: String, words: List<String>, style: SpanStyle): AnnotatedString = buildAnnotatedString {
    append(full)
    words.forEach { word ->
        val i = full.indexOf(word)
        if (word.isNotEmpty() && i >= 0) addStyle(style, i, i + word.length)
    }
}

/** Underlined text link with a 48dp touch target and vertically centred label. */
@Composable
internal fun PubTextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Kumkum700,
    fontWeight: FontWeight = FontWeight.SemiBold,
    fontSize: TextUnit = 16.sp,
) {
    Box(
        modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = color, fontSize = fontSize, fontWeight = fontWeight, textDecoration = TextDecoration.Underline)
    }
}

@Composable
internal fun PubAccordion(
    question: String,
    answer: String,
    open: Boolean,
    onToggle: () -> Unit,
    collapsedFill: Color,
    questionSize: TextUnit = 16.sp,
    questionWeight: FontWeight = FontWeight.SemiBold,
    showDivider: Boolean = true,
) {
    val rotation by animateFloatAsState(if (open) 45f else 0f, label = "faqRotation")
    val stateText = localizedText(if (open) "खुला" else "बंद")
    Column(
        Modifier
            .fillMaxWidth()
            .then(if (open) Modifier.softShadow(PubCardRadius16) else Modifier)
            .clip(PubCardRadius16)
            .background(if (open) Color.White else collapsedFill)
            .border(1.dp, Gold200, PubCardRadius16)
            .animateContentSize(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onToggle)
                .semantics { stateDescription = stateText }
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(question, modifier = Modifier.weight(1f), color = Ink900, fontSize = questionSize, lineHeight = 24.sp, fontWeight = questionWeight)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(32.dp).clip(CircleShape).background(Gold100), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Kumkum700, modifier = Modifier.size(20.dp).rotate(rotation))
            }
        }
        if (open) {
            if (showDivider) {
                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(Gold100))
            }
            Text(answer, modifier = Modifier.padding(16.dp), color = Ink800, fontSize = 16.sp, lineHeight = 26.sp)
        }
    }
}

@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class,
)

package com.ysdigi.samajbook

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.*

// ---------------------------------------------------------------------------
// Shared member-screen primitives (used by several Member*.kt files)
// ---------------------------------------------------------------------------

internal val mbDiagonalEnd = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
internal fun mbDiagonal(first: Color, second: Color, third: Color? = null): Brush =
    Brush.linearGradient(listOfNotNull(first, second, third), start = Offset.Zero, end = mbDiagonalEnd)

@Composable
internal fun MbStepRow(label: String, labelColor: Color, circle: Color, border: BorderStroke?, icon: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(circle)
                .then(if (border != null) Modifier.border(border, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) { icon() }
        Spacer(Modifier.width(12.dp))
        Text(label, color = labelColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun MbRingAvatar(initial: String, size: Dp) {
    Box(
        Modifier
            .size(size + 4.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(Gold400, Kumkum500, Kumkum700),
                    start = Offset(0f, Float.POSITIVE_INFINITY),
                    end = Offset(Float.POSITIVE_INFINITY, 0f),
                ),
            )
            .padding(2.dp),
    ) {
        ProfileAvatar(initial, Kumkum600, Modifier.fillMaxSize())
    }
}

/** `.bd-paisley`: dot grid + bottom vignette, drawn behind content. */
internal fun Modifier.mbPaisley(vignette: Boolean = true): Modifier = drawBehind {
    val s1 = 20.dp.toPx()
    val r1 = 1.5.dp.toPx()
    var y = s1 / 2
    while (y < size.height) {
        var x = s1 / 2
        while (x < size.width) {
            drawCircle(Color.White.copy(alpha = .20f), r1, Offset(x, y))
            x += s1
        }
        y += s1
    }
    val s2 = 40.dp.toPx()
    val r2 = 4.dp.toPx()
    y = s2 / 2
    while (y < size.height) {
        var x = s2 / 2
        while (x < size.width) {
            drawCircle(Gold300.copy(alpha = .28f), r2, Offset(x, y))
            x += s2
        }
        y += s2
    }
    if (vignette) {
        drawRect(
            Brush.radialGradient(
                listOf(Ink900.copy(alpha = .35f), Color.Transparent),
                center = Offset(size.width / 2, size.height),
                radius = size.maxDimension * .7f,
            ),
        )
    }
}

/** Light-surface paisley (`.bd-paisley` on white cards): faint kumkum dots. */
internal fun Modifier.mbPaisleyLight(): Modifier = drawBehind {
    val s = 22.dp.toPx()
    val r = 1.6.dp.toPx()
    var y = s / 2
    while (y < size.height) {
        var x = s / 2
        while (x < size.width) {
            drawCircle(Kumkum500.copy(alpha = .06f), r, Offset(x, y))
            x += s
        }
        y += s
    }
}

@Composable
internal fun MbRing(
    percent: Int,
    size: Dp,
    color: Color,
    track: Color = SbRingTrack,
    strokeFraction: Float = 3f / 36f,
    label: String? = null,
    textSize: TextUnit = 14.sp,
    innerDisc: Color? = null,
) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = this.size.minDimension * strokeFraction
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(stroke / 2, stroke / 2)
            if (innerDisc != null) drawCircle(innerDisc, radius = this.size.minDimension / 2 - stroke)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
            drawArc(color, -90f, 360f * percent.coerceIn(0, 100) / 100f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$percent%", fontSize = textSize, lineHeight = textSize, fontWeight = FontWeight.Bold, color = Ink800)
            if (label != null) Text(label, fontSize = 10.sp, lineHeight = 11.sp, color = Ink700, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
internal fun MbEmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    illustrationSize: Dp = 96.dp,
    illustration: DrawScope.(Float) -> Unit,
    extra: @Composable ColumnScope.() -> Unit = {},
) {
    HeritageCard(modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().mbPaisleyLight().padding(horizontal = 20.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Canvas(Modifier.size(illustrationSize)) { illustration(this.size.minDimension / 120f) }
            Spacer(Modifier.height(12.dp))
            Text(title, fontSize = 20.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold, color = Ink800, textAlign = TextAlign.Center, fontFamily = DisplayFontFamily)
            Spacer(Modifier.height(6.dp))
            Text(body, Modifier.widthIn(max = 360.dp), fontSize = 16.sp, lineHeight = 24.sp, color = Ink700, textAlign = TextAlign.Center)
            extra()
        }
    }
}

/** Floating heart "save" pill (website card shortlist button). */
@Composable
internal fun MbHeartPill(saved: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, compact: Boolean = false) {
    Row(
        modifier
            .softShadow(CircleShape, elevation = 4.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = .95f))
            .border(1.dp, Ink200, CircleShape)
            .clickable(onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = if (compact) 12.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            if (saved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            localizedText(if (saved) "सहेजा गया" else "सहेजें"),
            tint = if (saved) RoseBrand else Ink700,
            modifier = Modifier.size(20.dp),
        )
        if (!compact) {
            Text(localizedText(if (saved) "सहेजा गया" else "सहेजें"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink900, maxLines = 1)
        }
    }
}

@Composable
internal fun MbHeadRow(title: String, subtitle: String?, actions: @Composable () -> Unit = {}) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f).widthIn(min = 200.dp)) {
            Text(title, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 31.sp, color = Ink900)
            if (subtitle != null) Text(subtitle, fontSize = 14.sp, lineHeight = 20.sp, color = Ink700)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { actions() }
    }
}

@Composable
internal fun MbEmeraldButton(text: String, icon: ImageVector?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .heightIn(min = 52.dp)
            .clip(CircleShape)
            .background(SbEmerald600)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        Text(text, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

internal fun mbFirstNameOf(name: String): String = name.trim().substringBefore(' ')

internal fun mbCompletenessOf(profile: BiodataProfile): Int {
    val fields = listOf(
        profile.name, if (profile.age > 0) "x" else "", profile.city, profile.district, profile.education,
        profile.profession, profile.height, profile.gotra, profile.about, profile.primaryPhotoPath,
    )
    return fields.count(String::isNotBlank) * 10
}

internal fun mbOpenUriSafely(handler: androidx.compose.ui.platform.UriHandler, uri: String) {
    runCatching { handler.openUri(uri) }
}

internal fun mbWhatsappUri(phone: String): String {
    val digits = phone.filter(Char::isDigit)
    val full = if (digits.length == 10) "91$digits" else digits
    return "https://wa.me/$full"
}

internal fun mbBiodataStatusLabel(status: String): String? = when (status) {
    "pending" -> "जाँच बाकी"
    "draft" -> "ड्राफ़्ट"
    "rejected" -> "नामंज़ूर"
    "paused" -> "रुका हुआ"
    "married" -> "रिश्ता हो गया"
    else -> null
}

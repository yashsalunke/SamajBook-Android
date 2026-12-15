package com.ysdigi.samajbook

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.DisplayFontFamily
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Ink700
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Kumkum800
import com.ysdigi.samajbook.ui.theme.Sandal

// ---------------------------------------------------------------------------
// Cards and titles
// ---------------------------------------------------------------------------

/** Website `.card`: white, 20dp radius, 1dp sandal ring, soft shadow. [contentPadding] 16dp = `.card-pad`. */
@Composable
fun HeritageCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    contentPadding: Dp = 0.dp,
    border: BorderStroke? = BorderStroke(1.dp, Sandal),
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.softShadow(CardShape),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = border,
    ) {
        if (contentPadding > 0.dp) {
            Column(Modifier.padding(contentPadding), content = content)
        } else {
            content()
        }
    }
}

/** `.card.card-pad` shortcut (16dp inner padding). */
@Composable
fun HeritageCardPadded(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    content: @Composable ColumnScope.() -> Unit,
) = HeritageCard(modifier = modifier, containerColor = containerColor, contentPadding = 16.dp, content = content)

/** Website `.mb-tile`: big tappable quick-action tile. */
@Composable
fun SamajTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = Kumkum700,
    badgeCount: Int = 0,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .96f else 1f, label = "tileScale")
    Column(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .softShadow(CardShape)
            .clip(CardShape)
            .background(Color.White)
            .border(2.dp, Sandal, CardShape)
            .clickable(interactionSource = interaction, indication = ripple(color = Kumkum600), role = Role.Button, onClick = onClick)
            .heightIn(min = 104.dp)
            .padding(horizontal = 8.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        if (icon != null) {
            Box {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(iconTint.copy(alpha = .10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(26.dp))
                }
                if (badgeCount > 0) {
                    CountBadge(badgeCount, Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-4).dp))
                }
            }
        }
        Text(
            label,
            color = Ink900,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

/** Website `.section-title`: Serif bold 24sp. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, color: Color = Ink900) {
    Text(
        text,
        modifier = modifier,
        color = color,
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 33.sp,
    )
}

/** Website `.hr-eyebrow`: ── LABEL ── in kumkum-600 (gold-300 when [light]). */
@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, light: Boolean = false) {
    val color = if (light) Gold300 else Kumkum600
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.width(17.6.dp).height(1.dp).background(color.copy(alpha = .6f)))
        Text(text, color = color, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.04.sp)
        Box(Modifier.width(17.6.dp).height(1.dp).background(color.copy(alpha = .6f)))
    }
}

/** Page heading (section-title styling) with optional ink-700 subtitle. */
@Composable
fun PageTitle(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier) {
        SectionTitle(title)
        subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Ink700) }
    }
}

// ---------------------------------------------------------------------------
// Avatar, misc
// ---------------------------------------------------------------------------

/** Website `feed/partials/avatar`: gradient circle (tone -> darker), gold-300 initial, 2dp white ring. */
@Composable
fun ProfileAvatar(initial: String, tone: Color = Kumkum600, modifier: Modifier = Modifier) {
    val end = if (tone == Kumkum600) Kumkum800 else lerp(tone, Color.Black, .35f)
    BoxWithConstraints(
        modifier = modifier
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(tone, end), start = Offset.Zero, end = Offset.Infinite))
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        val fontSize = with(LocalDensity.current) { (maxWidth * .35f).toSp() }
        MaterialText(
            initial,
            color = Gold300,
            fontSize = fontSize,
            lineHeight = fontSize,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
fun IconLabel(icon: ImageVector, text: String, modifier: Modifier = Modifier, tint: Color = Ink700) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = tint, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

package com.ysdigi.samajbook

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.Cream
import com.ysdigi.samajbook.ui.theme.Emerald200
import com.ysdigi.samajbook.ui.theme.Emerald50
import com.ysdigi.samajbook.ui.theme.Gold100
import com.ysdigi.samajbook.ui.theme.Gold200
import com.ysdigi.samajbook.ui.theme.Gold600
import com.ysdigi.samajbook.ui.theme.Ink200
import com.ysdigi.samajbook.ui.theme.Ink50
import com.ysdigi.samajbook.ui.theme.Ink700
import com.ysdigi.samajbook.ui.theme.Rose200
import com.ysdigi.samajbook.ui.theme.Rose50
import com.ysdigi.samajbook.ui.theme.Rose700
import com.ysdigi.samajbook.ui.theme.RoseBrand
import com.ysdigi.samajbook.ui.theme.Tulsi600

// ---------------------------------------------------------------------------
// Badges
// ---------------------------------------------------------------------------

/** Website badge tones: `.badge-ok`, `.badge-warn`, `.badge-bad`, `.badge-ink`. */
enum class BadgeTone(val background: Color, val foreground: Color, val ring: Color) {
    Ok(Emerald50, Tulsi600, Emerald200),
    Warn(Gold100, Gold600, Gold200),
    Bad(Rose50, Rose700, Rose200),
    Ink(Ink50, Ink700, Ink200),
}

private fun defaultRing(background: Color): Color = when (background) {
    Gold100 -> Gold200
    else -> lerp(background, Color.Black, .08f).copy(alpha = background.alpha)
}

/** Website `.badge`: rounded pill with 1dp ring, 13sp semibold. */
@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = Gold100,
    foreground: Color = Ink700,
    ring: Color = defaultRing(background),
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .border(1.dp, ring, CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = foreground, modifier = Modifier.size(14.dp))
        Text(
            text,
            color = foreground,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Tone-based badge (ok / warn / bad / ink). */
@Composable
fun StatusPill(
    text: String,
    tone: BadgeTone,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) = StatusPill(text, modifier, tone.background, tone.foreground, tone.ring, icon)

/** Website `.mb-badge`: rose count bubble with cream ring ("99+" cap). Renders nothing when count <= 0. */
@Composable
fun CountBadge(count: Int, modifier: Modifier = Modifier, pulse: Boolean = false) {
    if (count <= 0) return
    Box(modifier, contentAlignment = Alignment.Center) {
        if (pulse) {
            val transition = rememberInfiniteTransition(label = "badgePulse")
            val progress by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Restart),
                label = "badgePulseProgress",
            )
            Box(
                Modifier
                    .matchParentSize()
                    .drawBehind {
                        val spread = 7.dp.toPx() * progress
                        drawRoundRect(
                            color = RoseBrand.copy(alpha = .55f * (1f - progress)),
                            topLeft = Offset(-spread, -spread),
                            size = Size(size.width + spread * 2, size.height + spread * 2),
                            cornerRadius = CornerRadius(size.height / 2f + spread),
                        )
                    },
            )
        }
        Box(
            Modifier
                .sizeIn(minWidth = 20.dp, minHeight = 20.dp)
                .border(2.dp, Cream, CircleShape)
                .padding(1.dp)
                .clip(CircleShape)
                .background(RoseBrand)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            MaterialText(
                if (count > 99) "99+" else count.toString(),
                color = Color.White,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

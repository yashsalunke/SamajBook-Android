package com.ysdigi.samajbook

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold500
import com.ysdigi.samajbook.ui.theme.Ink700
import com.ysdigi.samajbook.ui.theme.Ink950
import com.ysdigi.samajbook.ui.theme.Kumkum500
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Rose600
import com.ysdigi.samajbook.ui.theme.Sandal

// ---------------------------------------------------------------------------
// Buttons
// ---------------------------------------------------------------------------

@Composable
private fun SamajButtonBase(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    brush: Brush,
    contentColor: Color,
    border: BorderStroke?,
    shadowModifier: Modifier,
    icon: ImageVector?,
    small: Boolean,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) .95f else 1f, label = "buttonScale")
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else .5f
            }
            .then(if (enabled) shadowModifier else Modifier)
            .clip(CircleShape)
            .background(brush)
            .then(if (border != null) Modifier.border(border, CircleShape) else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = contentColor),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .heightIn(min = 44.dp)
            .padding(horizontal = if (small) 16.dp else 20.dp, vertical = if (small) 8.dp else 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(if (small) 18.dp else 20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            color = contentColor,
            fontSize = if (small) 15.sp else 16.sp,
            lineHeight = if (small) 19.5.sp else 20.8.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = .16.sp,
            textAlign = TextAlign.Center,
        )
    }
}

/** Website `.btn-primary`: kumkum gradient, white text, glow shadow. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    small: Boolean = false,
) = SamajButtonBase(
    text = text,
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    brush = Brush.horizontalGradient(listOf(Kumkum600, Kumkum500)),
    contentColor = Color.White,
    border = BorderStroke(1.dp, Color.White.copy(alpha = .15f)),
    shadowModifier = Modifier.glowShadow(Kumkum500),
    icon = icon,
    small = small,
)

/** Website `.btn-gold`: gold gradient, ink-950 text, gold shadow. */
@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    small: Boolean = false,
) = SamajButtonBase(
    text = text,
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    brush = Brush.horizontalGradient(listOf(Gold500, Gold300)),
    contentColor = Ink950,
    border = BorderStroke(1.dp, Color.White.copy(alpha = .30f)),
    shadowModifier = Modifier.glowShadow(Gold500, elevation = 8.dp, spotAlpha = .30f, ambientAlpha = .15f),
    icon = icon,
    small = small,
)

/** Website `.btn-ghost`: white, ink-700 text, 1dp sandal ring. */
@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    small: Boolean = false,
) = SamajButtonBase(
    text = text,
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    brush = SolidColorBrush(Color.White),
    contentColor = Ink700,
    border = BorderStroke(1.dp, Sandal),
    shadowModifier = Modifier.smallShadow(),
    icon = icon,
    small = small,
)

/** Website `.btn-danger`: rose-600, white text. */
@Composable
fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    small: Boolean = false,
) = SamajButtonBase(
    text = text,
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    brush = SolidColorBrush(Rose600),
    contentColor = Color.White,
    border = null,
    shadowModifier = Modifier.glowShadow(Rose600, elevation = 4.dp, spotAlpha = .25f, ambientAlpha = .12f),
    icon = icon,
    small = small,
)

@Suppress("FunctionName")
private fun SolidColorBrush(color: Color): Brush = Brush.linearGradient(listOf(color, color))

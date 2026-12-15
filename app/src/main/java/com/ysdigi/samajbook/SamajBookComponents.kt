package com.ysdigi.samajbook

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.Cream
import com.ysdigi.samajbook.ui.theme.Gold100
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold500
import com.ysdigi.samajbook.ui.theme.Gold600
import com.ysdigi.samajbook.ui.theme.Ink100
import com.ysdigi.samajbook.ui.theme.Ink200
import com.ysdigi.samajbook.ui.theme.Ink600
import com.ysdigi.samajbook.ui.theme.Ink700
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Kumkum50
import com.ysdigi.samajbook.ui.theme.Kumkum500
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Kumkum800
import com.ysdigi.samajbook.ui.theme.Kumkum950
import com.ysdigi.samajbook.ui.theme.Sandal

@Composable
fun SamajBookMark(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(listOf(Kumkum500, Kumkum800)),
                radius = size.minDimension / 2f,
            )
            val petalSize = Size(size.width * .16f, size.height * .31f)
            repeat(12) { index ->
                rotate(index * 30f, center) {
                    drawOval(
                        color = if (index % 2 == 0) Gold300 else Gold500,
                        topLeft = Offset(center.x - petalSize.width / 2, size.height * .10f),
                        size = petalSize,
                    )
                }
            }
            drawCircle(Cream, radius = size.minDimension * .195f)
        }
        Text("♥", color = Kumkum600, fontSize = 15.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun SamajBookLogo(
    modifier: Modifier = Modifier,
    light: Boolean = false,
    tagline: Boolean = false,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        SamajBookMark(Modifier.size(44.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "समाज",
                    color = if (light) Cream else Kumkum700,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    "Book",
                    color = if (light) Gold300 else Gold600,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                )
            }
            if (tagline) {
                Text(
                    "धोबी समाज · अपना परिवार",
                    color = if (light) Gold100 else Ink600,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
fun HeritageCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        content = content,
    )
}

@Composable
fun PageTitle(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = Ink900)
        subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Ink700) }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Kumkum600, contentColor = Color.White),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp),
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun GoldButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Ink900),
    ) {
        Text(text, fontWeight = FontWeight.Black)
    }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = CircleShape,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Kumkum700),
        border = androidx.compose.foundation.BorderStroke(1.dp, Ink200),
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SamajBookTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { if (placeholder.isNotBlank()) Text(placeholder) },
        singleLine = singleLine,
        minLines = minLines,
        visualTransformation = visualTransformation,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Kumkum500,
            focusedLabelColor = Kumkum700,
            cursorColor = Kumkum600,
            unfocusedBorderColor = Ink200,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
        ),
    )
}

@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = Gold100,
    foreground: Color = Ink700,
) {
    Surface(modifier, shape = CircleShape, color = background) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            color = foreground,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun ProfileAvatar(initial: String, tone: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(tone, tone.copy(alpha = .72f))))
            .border(3.dp, Gold300, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(initial, color = Color.White, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun IconLabel(icon: ImageVector, text: String, modifier: Modifier = Modifier, tint: Color = Ink700) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = tint, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontWeight = FontWeight.Bold) },
    )
}

@Composable
fun CheckRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, color = Ink900)
    }
}

@Composable
fun DarkHeritagePanel(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 22.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(listOf(Kumkum950, Kumkum800, Kumkum700)),
                RoundedCornerShape(28.dp),
            )
            .padding(contentPadding),
        content = content,
    )
}

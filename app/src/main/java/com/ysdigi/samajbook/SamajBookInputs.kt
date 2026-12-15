package com.ysdigi.samajbook

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.Ink200
import com.ysdigi.samajbook.ui.theme.Ink300
import com.ysdigi.samajbook.ui.theme.Ink700
import com.ysdigi.samajbook.ui.theme.Ink800
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Ink950
import com.ysdigi.samajbook.ui.theme.Kumkum100
import com.ysdigi.samajbook.ui.theme.Kumkum500
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Rose200
import com.ysdigi.samajbook.ui.theme.Rose600
import com.ysdigi.samajbook.ui.theme.Sandal

// ---------------------------------------------------------------------------
// Inputs
// ---------------------------------------------------------------------------

/** Website `.field-label` + `.input` + `.field-error`. Label sits above the field; [error] shows below. */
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
    error: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val fieldShape = RoundedCornerShape(12.dp)
    val isError = error != null
    Column(modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                label,
                modifier = Modifier.padding(bottom = 4.dp),
                color = Ink800,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .drawBehind {
                    if (focused) {
                        val inset = 4.dp.toPx()
                        drawRoundRect(
                            color = if (isError) Rose200 else Kumkum100,
                            topLeft = Offset(-inset, -inset),
                            size = Size(size.width + inset * 2, size.height + inset * 2),
                            cornerRadius = CornerRadius(16.dp.toPx()),
                        )
                    }
                }
                .smallShadow(fieldShape),
            placeholder = if (placeholder.isNotBlank()) {
                { Text(placeholder, color = Ink300, fontSize = 16.sp) }
            } else {
                null
            },
            singleLine = singleLine,
            minLines = minLines,
            visualTransformation = visualTransformation,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            isError = isError,
            interactionSource = interaction,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink950, fontSize = 16.sp),
            shape = fieldShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Kumkum500,
                unfocusedBorderColor = Ink200,
                errorBorderColor = Rose600,
                cursorColor = Kumkum600,
                errorCursorColor = Rose600,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                errorContainerColor = Color.White,
                disabledContainerColor = Color.White,
                focusedTextColor = Ink950,
                unfocusedTextColor = Ink950,
                focusedLeadingIconColor = Ink700,
                unfocusedLeadingIconColor = Ink700,
                focusedTrailingIconColor = Ink700,
                unfocusedTrailingIconColor = Ink700,
            ),
        )
        if (error != null) {
            Text(
                error,
                modifier = Modifier.padding(top = 4.dp),
                color = Rose600,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

/** Website `.em-pill` filter chip. */
@Composable
fun ChoiceChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) Kumkum600 else Color.White, label = "chipBg")
    val borderColor by animateColorAsState(if (selected) Kumkum600 else Sandal, label = "chipBorder")
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .background(bg)
            .border(2.dp, borderColor, CircleShape)
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() })
            .padding(horizontal = 16.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (selected) Color.White else Ink800,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
fun CheckRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = Kumkum600, uncheckedColor = Ink300),
        )
        Text(label, color = Ink900)
    }
}

/** Language switch pills (member header). Native labels are shown untranslated. */
@Composable
fun LanguagePills(
    selected: AppLanguage,
    onSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppLanguage.entries.forEach { language ->
            val active = language == selected
            // 48dp touch target around the 32dp visual pill (website min-h-8).
            Box(
                Modifier
                    .heightIn(min = 48.dp)
                    .selectable(selected = active, role = Role.RadioButton) { onSelected(language) },
                contentAlignment = Alignment.Center,
            ) {
            Box(
                Modifier
                    .heightIn(min = 32.dp)
                    .clip(CircleShape)
                    .background(if (active) Kumkum700 else Sandal.copy(alpha = .7f))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                MaterialText(
                    language.nativeLabel,
                    color = if (active) Color.White else Ink800,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
            }
        }
    }
}

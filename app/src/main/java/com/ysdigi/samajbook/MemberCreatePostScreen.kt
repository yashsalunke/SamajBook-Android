@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class,
)

package com.ysdigi.samajbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.*

// ---------------------------------------------------------------------------
// CREATE POST (website feed/create)
// ---------------------------------------------------------------------------

private const val POST_LIMIT = 1500

@Composable
fun CreatePostScreen(
    onPublished: (String, String) -> Unit,
    memberName: String = "",
    memberCity: String = "",
    onCancel: (() -> Unit)? = null,
) {
    var body by rememberSaveable { mutableStateOf("") }
    var audience by rememberSaveable { mutableStateOf("सभी सदस्य") }
    Column(
        Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        if (onCancel != null) {
            Box(
                Modifier.heightIn(min = 48.dp).clip(CircleShape).clickable(onClick = onCancel).padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text("← " + localizedText("वापस"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink700)
            }
            Spacer(Modifier.height(4.dp))
        }
        SectionTitle("नई पोस्ट")
        Spacer(Modifier.height(14.dp))
        HeritageCard(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MbRingAvatar(memberName.trim().take(1), 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        if (memberName.isNotBlank()) {
                            Text(memberName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink900)
                        }
                        Text(memberCity.ifBlank { localizedText("समाज के सदस्य") }, fontSize = 12.sp, color = Ink700)
                    }
                }
                Column {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Ink50.copy(alpha = .6f))
                            .padding(14.dp),
                    ) {
                        if (body.isEmpty()) Text(localizedText("यहाँ लिखें..."), color = Ink300, fontSize = 16.sp)
                        BasicTextField(
                            value = body,
                            onValueChange = { body = it.take(POST_LIMIT) },
                            textStyle = TextStyle(fontSize = 16.sp, lineHeight = 26.sp, color = Ink900),
                            cursorBrush = SolidColor(Kumkum600),
                            minLines = 5,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Text(
                        "${body.length}/$POST_LIMIT",
                        Modifier.fillMaxWidth().padding(top = 4.dp),
                        textAlign = TextAlign.End,
                        fontSize = 14.sp,
                        color = Ink600,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(localizedText("फ़ोटो (ज़रूरी नहीं, 5 MB तक)"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink800)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 128.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Ink50.copy(alpha = .5f))
                            .mbDashedBorder(Ink200, 16.dp)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                    ) {
                        Box(Modifier.size(48.dp).clip(CircleShape).background(Gold100), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Image, null, tint = Gold600, modifier = Modifier.size(24.dp))
                        }
                        Text(localizedText("फ़ोटो जोड़ने के लिए यहाँ दबाएँ"), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Ink700, textAlign = TextAlign.Center)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(localizedText("इसे कौन देख सकता है?"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink800)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("सभी सदस्य", "सिर्फ़ मेरा शहर").forEach { option ->
                            val selected = audience == option
                            val shape = RoundedCornerShape(12.dp)
                            Box(
                                Modifier
                                    .weight(1f)
                                    .then(if (selected) Modifier.border(4.dp, Ink100, RoundedCornerShape(15.dp)).padding(3.dp) else Modifier.padding(3.dp))
                                    .clip(shape)
                                    .background(if (selected) Ink50 else Color.White)
                                    .border(1.dp, if (selected) Kumkum600 else Ink200, shape)
                                    .clickable { audience = option }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(localizedText(option), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (selected) Ink800 else Ink700, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                if (onCancel != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GhostButton(localizedText("रद्द करें"), onCancel, Modifier.weight(1f).heightIn(min = 48.dp))
                        PrimaryButton(
                            localizedText("पोस्ट करें"),
                            { onPublished(body.trim(), audience) },
                            Modifier.weight(1f).heightIn(min = 48.dp),
                            body.trim().length >= 5,
                        )
                    }
                } else {
                    PrimaryButton(
                        localizedText("पोस्ट करें"),
                        { onPublished(body.trim(), audience) },
                        Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        body.trim().length >= 5,
                    )
                }
            }
        }
    }
}

private fun Modifier.mbDashedBorder(color: Color, radius: Dp, width: Dp = 2.dp): Modifier = drawBehind {
    val w = width.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(w / 2, w / 2),
        size = Size(size.width - w, size.height - w),
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))),
    )
}

@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.ysdigi.samajbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.*

// ---------------------------------------------------------------------------
// EVENTS (website events/index + events/show)
// ---------------------------------------------------------------------------

@Composable
fun EventsScreen(
    events: List<SamajEvent>,
    onToggleRegistration: (Int) -> Unit,
    onHome: (() -> Unit)? = null,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val shown = if (tab == 1) events.filter { it.registered } else events
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "head") {
            MbHeadRow("कार्यक्रम", localizedText("समाज के सम्मेलन, बैठकें और भी बहुत कुछ।"))
        }
        item(key = "tabs") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MbPill(localizedText("आने वाले"), tab == 0, { tab = 0 })
                MbPill(localizedText("मेरे नाम लिखे"), tab == 1, { tab = 1 })
            }
        }
        if (shown.isEmpty()) {
            item(key = "empty") {
                MbEmptyState(
                    localizedText("यहाँ अभी कोई कार्यक्रम नहीं है"),
                    localizedText("थोड़ी देर बाद फिर देखें।"),
                    illustration = { s -> drawEmptyCalendar(s) },
                ) {
                    if (onHome != null) {
                        Spacer(Modifier.height(18.dp))
                        PrimaryButton(localizedText("होम पर जाएँ"), onHome, Modifier.heightIn(min = 48.dp))
                    }
                }
            }
        }
        items(shown, key = { it.id }) { event ->
            EventCard(event) { onToggleRegistration(event.id) }
        }
    }
}

@Composable
private fun EventCard(
    event: SamajEvent,
    actionLabel: String? = null,
    onAction: () -> Unit,
) {
    HeritageCard(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(144.dp)
                .background(mbDiagonal(Kumkum900, Kumkum700, Gold500))
                .mbPaisley(vignette = false),
        ) {
            Column(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .softShadow(RoundedCornerShape(12.dp), 3.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = .95f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(event.day, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, color = Ink800, fontFamily = DisplayFontFamily)
                Text(event.month.uppercase(), fontSize = 14.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, color = Gold600)
            }
            if (event.registered) {
                StatusPill(localizedText("नाम लिखा है"), BadgeTone.Ok, Modifier.align(Alignment.TopEnd).padding(12.dp), icon = Icons.Default.Check)
            }
        }
        Column(Modifier.padding(16.dp)) {
            Text(event.title, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, color = Ink900, fontFamily = DisplayFontFamily)
            if (event.time.isNotBlank()) Text(event.time, Modifier.padding(top = 4.dp), fontSize = 16.sp, color = Ink700)
            if (event.place.isNotBlank()) Text(event.place, fontSize = 16.sp, color = Ink700)
            if (event.description.isNotBlank()) {
                Text(event.description, Modifier.padding(top = 6.dp), fontSize = 14.sp, lineHeight = 20.sp, color = Ink700, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(12.dp))
            when {
                actionLabel != null -> PrimaryButton(actionLabel, onAction, Modifier.fillMaxWidth())
                event.registered -> FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(localizedText("आपका नाम लिखा है"), BadgeTone.Ok, icon = Icons.Default.Check)
                    GhostButton(localizedText("नाम हटाएँ"), onAction, small = true)
                }
                event.registrationOpen -> PrimaryButton(localizedText("नाम लिखवाएँ"), onAction, Modifier.fillMaxWidth().heightIn(min = 48.dp))
                else -> StatusPill(localizedText("नाम लिखवाना बंद है"), BadgeTone.Warn)
            }
        }
    }
}

/** `.em-pill`-style toggle pill used for tabs and filters. */
@Composable
private fun MbPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = Kumkum600,
) {
    Box(
        modifier
            .then(if (selected) Modifier.glowShadow(Kumkum500, CircleShape, elevation = 6.dp) else Modifier)
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .background(if (selected) selectedColor else Color.White)
            .border(1.dp, if (selected) selectedColor else Ink200, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (selected) Color.White else Ink800, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

private fun DrawScope.drawEmptyCalendar(s: Float) {
    drawCircle(SbPaper, 52 * s, Offset(60 * s, 60 * s))
    drawRoundRect(Color.White, Offset(30 * s, 34 * s), Size(60 * s, 52 * s), CornerRadius(10 * s))
    drawRoundRect(Kumkum500, Offset(30 * s, 34 * s), Size(60 * s, 52 * s), CornerRadius(10 * s), style = Stroke(3 * s))
    drawLine(Kumkum500, Offset(30 * s, 48 * s), Offset(90 * s, 48 * s), 3 * s)
    drawLine(Gold500, Offset(44 * s, 28 * s), Offset(44 * s, 40 * s), 4 * s, StrokeCap.Round)
    drawLine(Gold500, Offset(76 * s, 28 * s), Offset(76 * s, 40 * s), 4 * s, StrokeCap.Round)
    drawCircle(SbAmber400, 5 * s, Offset(60 * s, 67 * s))
}

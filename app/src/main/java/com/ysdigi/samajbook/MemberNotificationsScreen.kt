package com.ysdigi.samajbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.*

// ---------------------------------------------------------------------------
// NOTIFICATIONS (website notifications/index)
// ---------------------------------------------------------------------------

private data class NoticeStyle(val icon: ImageVector, val gradient: List<Color>, val tint: Color, val ring: Color?)

private fun noticeStyle(notice: AppNotice): NoticeStyle = when (notice.icon) {
    "❤" -> NoticeStyle(Icons.Outlined.FavoriteBorder, listOf(Gold200, Gold100), Gold600, Gold200)
    "📅" -> NoticeStyle(Icons.Outlined.CalendarMonth, listOf(Gold200, Gold100), Gold600, Gold200)
    "✓" -> NoticeStyle(Icons.Outlined.PersonOutline, listOf(SbEmerald100, Emerald50), SbEmerald600, Emerald200)
    "👍", "♥" -> NoticeStyle(Icons.Outlined.FavoriteBorder, listOf(SbRose100, Rose50), RoseBrand, Rose200)
    "💬" -> NoticeStyle(Icons.Outlined.ChatBubbleOutline, listOf(Ink100, Ink50), Ink600, Ink200)
    "📰", "⚠" -> NoticeStyle(Icons.Outlined.WarningAmber, listOf(Gold200, Gold100), Gold600, Gold200)
    else -> NoticeStyle(Icons.Outlined.Info, listOf(SbSky100, SbSky50), SbSky600, null)
}

@Composable
fun NotificationsScreen(
    allNotices: List<AppNotice>,
    onNoticeRead: (AppNotice) -> Unit,
    onMarkAllRead: () -> Unit,
    onHome: (() -> Unit)? = null,
) {
    val notices = allNotices
    val unread = allNotices.count(AppNotice::unread)
    val todayPrefix = remember {
        runCatching {
            java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM", java.util.Locale.forLanguageTag("hi")))
        }.getOrDefault("")
    }
    val (todayNotices, earlierNotices) = notices.partition { notice ->
        val t = notice.time
        (todayPrefix.isNotBlank() && t.startsWith(todayPrefix)) ||
            listOf("अभी", "आज", "मिनट", "घंटे").any { t.contains(it) }
    }
    val unreadLabel = localizedText("नई")
    val groups = listOf("आज" to todayNotices, "पहले की" to earlierNotices).filter { it.second.isNotEmpty() }
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "head") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        SectionTitle("सूचनाएँ")
                        if (unread > 0) {
                            Text("$unread " + localizedText("नई"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = RoseBrand)
                        }
                    }
                    if (unread > 0) {
                        GhostButton(localizedText("सब पढ़ा हुआ करें"), onMarkAllRead, small = true)
                    }
                }
            }
        }
        if (notices.isEmpty()) {
            item(key = "empty") {
                MbEmptyState(
                    localizedText("अभी कोई सूचना नहीं है"),
                    localizedText("लाइक, कमेंट और रिश्ते की खबरें यहाँ दिखेंगी।"),
                    illustration = { s -> drawEmptyBell(s) },
                ) {
                    if (onHome != null) {
                        Spacer(Modifier.height(18.dp))
                        PrimaryButton(localizedText("होम पर जाएँ"), onHome, Modifier.heightIn(min = 48.dp))
                    }
                }
            }
        }
        groups.forEach { (groupLabel, groupNotices) ->
        item(key = "group-$groupLabel") {
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(localizedText(groupLabel), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink700)
                Box(Modifier.weight(1f).height(1.dp).background(Ink100))
            }
        }
        items(groupNotices, key = { it.id }) { notice ->
            val style = noticeStyle(notice)
            Row(
                Modifier
                    .fillMaxWidth()
                    .softShadow(CardShape, 4.dp)
                    .clip(CardShape)
                    .background(if (notice.unread) Brush.horizontalGradient(listOf(Gold50, Color.White)) else SolidColor(Color.White))
                    .border(1.dp, if (notice.unread) Gold200 else Sandal, CardShape)
                    .clickable(enabled = notice.unread) { onNoticeRead(notice) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(style.gradient, start = Offset.Zero, end = mbDiagonalEnd))
                        .then(if (style.ring != null) Modifier.border(1.dp, style.ring, CircleShape) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(style.icon, null, tint = style.tint, modifier = Modifier.size(20.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        notice.title,
                        fontSize = 16.sp,
                        fontWeight = if (notice.unread) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (notice.unread) Ink900 else Ink600,
                    )
                    if (notice.detail.isNotBlank()) {
                        Text(notice.detail, Modifier.padding(top = 2.dp), fontSize = 14.sp, color = Ink700, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(notice.time, Modifier.padding(top = 4.dp), fontSize = 14.sp, color = Ink600)
                }
                if (notice.unread) {
                    Box(
                        Modifier
                            .padding(top = 8.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(RoseBrand)
                            .semantics { contentDescription = unreadLabel },
                    )
                }
            }
        }
        }
    }
}

private fun DrawScope.drawEmptyBell(s: Float) {
    drawCircle(SbPaper, 52 * s, Offset(60 * s, 60 * s))
    val bell = Path().apply {
        moveTo(44 * s, 72 * s)
        cubicTo(44 * s, 50 * s, 48 * s, 36 * s, 60 * s, 36 * s)
        cubicTo(72 * s, 36 * s, 76 * s, 50 * s, 76 * s, 72 * s)
        lineTo(82 * s, 78 * s); lineTo(38 * s, 78 * s); close()
    }
    drawPath(bell, Color.White)
    drawPath(bell, Kumkum500, style = Stroke(3 * s))
    drawArc(SbAmber400, 0f, 180f, false, Offset(54 * s, 76 * s), Size(12 * s, 12 * s), style = Stroke(3 * s, cap = StrokeCap.Round))
    drawCircle(SbPink600, 5 * s, Offset(82 * s, 36 * s))
}

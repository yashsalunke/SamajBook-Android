@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class,
)

package com.ysdigi.samajbook

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.*

// ---------------------------------------------------------------------------
// HOME (website feed/index.blade.php)
// ---------------------------------------------------------------------------

@Composable
fun HomeScreen(
    memberName: String,
    posts: List<CommunityPost>,
    news: List<CommunityNews>,
    events: List<SamajEvent>,
    likedIds: Set<Int>,
    pendingApproval: Boolean,
    onToggleLike: (Int) -> Unit,
    onEvents: () -> Unit,
    onCreatePost: () -> Unit,
    refreshing: Boolean = false,
    loadError: String? = null,
    onRefresh: () -> Unit = {},
    hasBiodata: Boolean = true,
    onCreateBiodata: () -> Unit = {},
    onAccountStatus: (() -> Unit)? = null,
) {
    val state = rememberLazyListState()
    var openNewsId by rememberSaveable { mutableStateOf<Int?>(null) }
    val pad = Modifier.padding(horizontal = 16.dp)
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize().background(Cream),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = state,
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Pending status card, or quick actions
            if (pendingApproval) {
                item(key = "pending") { MbPendingCard(pad, onAccountStatus) }
            } else {
                if (!hasBiodata) {
                    item(key = "biodata-cta") { MbBiodataCta(onCreateBiodata, pad) }
                }
                events.firstOrNull()?.let { event ->
                    item(key = "for-you") { MbForYouCard(event, onEvents, pad) }
                }
            }
            // 2. Stories / news strip
            if (news.isNotEmpty() || !pendingApproval) {
                item(key = "stories") {
                    LazyRow(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (!pendingApproval) {
                            item(key = "story-add") {
                                MbStory(
                                    label = localizedText("आपकी पोस्ट"),
                                    tag = null,
                                    ring = Brush.linearGradient(listOf(SbAmber200, SbAmber400), start = Offset.Zero, end = mbDiagonalEnd),
                                    inner = SolidColor(Gold50),
                                    onClick = onCreatePost,
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = localizedText("पोस्ट करें"), tint = Gold600, modifier = Modifier.size(30.dp))
                                }
                            }
                        }
                        items(news, key = { "story-${it.id}" }) { item ->
                            MbStory(
                                label = item.title,
                                tag = localizedText(newsTypeLabel(item.type)),
                                ring = Brush.sweepGradient(listOf(Gold300, Gold500, Kumkum500, Kumkum600, Gold300)),
                                inner = mbDiagonal(Kumkum700, Kumkum900),
                                onClick = { openNewsId = item.id },
                            ) {
                                Text(item.title.take(1), color = Gold300, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFontFamily)
                            }
                        }
                    }
                }
            }
            if (!pendingApproval) {
                // 3. Composer
                item(key = "composer") { MbComposer(memberName, onCreatePost, pad) }
                // 4. Feed tab (only "for everyone" exists on Android)
                item(key = "feed-tabs") {
                    Row(pad) {
                        Box(
                            Modifier
                                .glowShadow(Kumkum500, CircleShape, elevation = 6.dp)
                                .clip(CircleShape)
                                .background(Kumkum700)
                                .heightIn(min = 44.dp)
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(localizedText("सबके लिए"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (loadError != null) {
                item(key = "error") {
                    HeritageCard(
                        pad.fillMaxWidth(),
                        containerColor = Gold50,
                        contentPadding = 16.dp,
                        border = BorderStroke(1.dp, Gold200),
                    ) {
                        Text("⚠️ पोस्ट लोड नहीं हो सकीं", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink900)
                        Spacer(Modifier.height(4.dp))
                        Text(loadError, color = Ink700, fontSize = 15.sp)
                        Spacer(Modifier.height(12.dp))
                        GhostButton("फिर से कोशिश करें", onRefresh, small = true)
                    }
                }
            }
            if (posts.isEmpty() && loadError == null && !refreshing) {
                item(key = "empty") {
                    MbEmptyState(
                        title = localizedText("अभी कोई पोस्ट नहीं है"),
                        body = localizedText(if (pendingApproval) "अभी कोई पोस्ट नहीं है।" else "समाज के साथ अपना पहला पल साझा करें।"),
                        modifier = pad,
                        illustrationSize = 112.dp,
                        illustration = { s -> drawEmptyPhoto(s) },
                    ) {
                        if (!pendingApproval) {
                            Spacer(Modifier.height(20.dp))
                            GoldButton("पोस्ट करें", onCreatePost, Modifier.heightIn(min = 48.dp))
                        }
                    }
                }
            }
            items(posts, key = { it.id }) { post ->
                PostCard(post, post.id in likedIds, { onToggleLike(post.id) }, readOnly = pendingApproval, modifier = pad)
            }
        }
    }
    val openNews = news.firstOrNull { it.id == openNewsId }
    if (openNews != null) {
        ModalBottomSheet(
            onDismissRequest = { openNewsId = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            NewsCard(openNews)
        }
    }
}

private fun newsTypeLabel(type: String): String = when (type) {
    "event" -> "कार्यक्रम"
    "poster" -> "पोस्टर"
    else -> "समाचार"
}

@Composable
private fun MbPendingCard(modifier: Modifier, onAccountStatus: (() -> Unit)?) {
    HeritageCard(modifier.fillMaxWidth()) {
      Column(Modifier.fillMaxWidth().mbPaisleyLight().padding(16.dp)) {
        Text(
            localizedText("आपका अकाउंट मंज़ूरी का इंतज़ार कर रहा है"),
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Ink900,
            fontFamily = DisplayFontFamily,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            localizedText("एडमिन जाँच रहे हैं कि आप समाज से हैं। तब तक आप सिर्फ़ पोस्ट देख सकते हैं।"),
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Ink700,
        )
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MbStepRow(localizedText("अकाउंट बन गया"), Ink800, SbEmerald600, null) {
                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            MbStepRow(localizedText("एडमिन जाँच रहे हैं"), Ink800, Gold100, BorderStroke(2.dp, Gold300)) {
                Icon(Icons.Default.HourglassTop, null, tint = Gold600, modifier = Modifier.size(18.dp))
            }
            MbStepRow(localizedText("पूरा इस्तेमाल"), Ink700, Ink50, BorderStroke(1.dp, Ink100)) {
                Text("3", color = Ink600, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
        if (onAccountStatus != null) {
            Spacer(Modifier.height(16.dp))
            GhostButton("स्थिति देखें", onAccountStatus, Modifier.fillMaxWidth())
        }
      }
    }
}

@Composable
private fun MbBiodataCta(onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier
            .fillMaxWidth()
            .softShadow(shape, elevation = 12.dp)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(Gold400, Gold300)))
            .border(2.dp, Gold500.copy(alpha = .4f), shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = .8f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Add, null, tint = Kumkum700, modifier = Modifier.size(32.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(localizedText("अपना बायोडाटा बनाएँ"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink950, fontFamily = DisplayFontFamily)
            Text(
                localizedText("अपने या परिवार के किसी सदस्य के लिए रिश्ता खोजना शुरू करें।"),
                fontSize = 15.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.Medium,
                color = Ink950,
            )
        }
        Box(Modifier.clip(CircleShape).background(Kumkum700).padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(localizedText("शुरू करें"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MbForYouCard(event: SamajEvent, onEvents: () -> Unit, modifier: Modifier) {
    HeritageCard(modifier.fillMaxWidth()) {
        Text(
            localizedText("आपके लिए अभी"),
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Ink900,
            fontFamily = DisplayFontFamily,
        )
        HorizontalDivider(color = Ink100)
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onEvents)
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(event.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink900, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("${event.day} ${event.month} · ${event.time}", fontSize = 14.sp, color = Ink700, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(Modifier.clip(CircleShape).background(Kumkum700).padding(horizontal = 14.dp, vertical = 6.dp)) {
                Text(localizedText("देखें"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MbStory(
    label: String,
    tag: String?,
    ring: Brush,
    inner: Brush,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        Modifier.width(80.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(ring)
                .padding(3.dp)
                .clip(CircleShape)
                .background(Color.White)
                .padding(2.dp)
                .clip(CircleShape)
                .background(inner),
            contentAlignment = Alignment.Center,
        ) { content() }
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink800, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (tag != null) {
            Text(tag, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Gold600, maxLines = 1)
        }
    }
}

@Composable
private fun MbComposer(memberName: String, onCreatePost: () -> Unit, modifier: Modifier) {
    HeritageCard(modifier.fillMaxWidth(), contentPadding = 16.dp) {
        Row(
            Modifier.fillMaxWidth().clip(CircleShape).clickable(onClick = onCreatePost),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProfileAvatar(memberName.take(1), Kumkum600, Modifier.size(40.dp))
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(Ink50)
                    .border(1.dp, Ink200, CircleShape)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    localizedText("समाज के साथ कुछ साझा करें") + ", ${memberName.substringBefore(' ')}...",
                    fontSize = 16.sp,
                    color = Ink700,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = Ink100)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MbComposerAction(Icons.Outlined.Image, localizedText("फ़ोटो डालें"), SbEmerald800, onCreatePost, Modifier.weight(1f))
            MbComposerAction(Icons.Outlined.Edit, localizedText("कुछ लिखें"), Gold600, onCreatePost, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MbComposerAction(icon: ImageVector, label: String, color: Color, onClick: () -> Unit, modifier: Modifier) {
    Row(
        modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        Text(label, color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** News detail (website news/show), shown in a bottom sheet from the stories strip. */
@Composable
private fun NewsCard(item: CommunityNews) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .glowShadow(Kumkum500, CardShape, elevation = 8.dp, spotAlpha = .25f, ambientAlpha = .12f)
                .clip(CardShape)
                .background(Color.White)
                .border(1.dp, Sandal, CardShape),
        ) {
            Box(Modifier.fillMaxWidth().height(4.dp).background(Gold400))
            Box(
                Modifier.fillMaxWidth().height(200.dp).gradientHero().padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(item.title, color = Color.White, fontSize = 26.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontFamily = DisplayFontFamily)
            }
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(localizedText(newsTypeLabel(item.type)), BadgeTone.Ink)
                    if (item.time.isNotBlank()) Text(item.time, fontSize = 14.sp, color = Ink700)
                    if (item.area.isNotBlank()) StatusPill(item.area, BadgeTone.Warn)
                }
                Text(item.title, fontSize = 26.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, color = Ink900, fontFamily = DisplayFontFamily)
                if (item.body.isNotBlank()) {
                    Text(item.body, fontSize = 18.sp, lineHeight = 32.sp, color = Ink900.copy(alpha = .85f))
                }
            }
        }
    }
}

@Composable
private fun PostCard(
    post: CommunityPost,
    liked: Boolean,
    onLike: () -> Unit,
    readOnly: Boolean = false,
    modifier: Modifier = Modifier,
) {
    HeritageCard(modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(start = 16.dp, end = 12.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MbRingAvatar(post.author.take(1), 40.dp)
            Column(Modifier.weight(1f)) {
                Text(post.author, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink900, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val meta = if (post.location.isBlank()) post.time else post.location + " · " + post.time
                Text(meta, fontSize = 14.sp, color = Ink700, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Text(
            post.body,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
            fontSize = 16.sp,
            lineHeight = 26.sp,
            color = Ink800,
        )
        val likeCount = post.likes + if (liked) 1 else 0
        if (readOnly) {
            Row(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MbCountLabel(Icons.Default.FavoriteBorder, likeCount.toString())
                MbCountLabel(Icons.Outlined.ChatBubbleOutline, post.comments.toString())
            }
        } else {
            Row(
                Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MbActionPill(
                    icon = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    text = "$likeCount " + localizedText("पसंद"),
                    color = if (liked) RoseBrand else Ink700,
                    onClick = onLike,
                )
                MbActionPill(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    text = "${post.comments} " + localizedText("कमेंट"),
                    color = Ink700,
                    onClick = null,
                )
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun MbCountLabel(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icon, null, tint = Ink700, modifier = Modifier.size(20.dp))
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink700)
    }
}

@Composable
private fun MbActionPill(icon: ImageVector, text: String, color: Color, onClick: (() -> Unit)?) {
    Row(
        Modifier
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        Text(text, color = color, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun DrawScope.drawEmptyPhoto(s: Float) {
    drawCircle(SbPaper, 52 * s, Offset(60 * s, 60 * s))
    drawRoundRect(Color.White, Offset(28 * s, 34 * s), Size(64 * s, 52 * s), CornerRadius(10 * s))
    drawRoundRect(SbPaperLine, Offset(28 * s, 34 * s), Size(64 * s, 52 * s), CornerRadius(10 * s), style = Stroke(2 * s))
    drawCircle(SbAmber400, 6 * s, Offset(42 * s, 48 * s))
    val mountain = Path().apply {
        moveTo(36 * s, 78 * s); lineTo(50 * s, 64 * s); lineTo(60 * s, 74 * s); lineTo(68 * s, 66 * s); lineTo(84 * s, 80 * s)
    }
    drawPath(mountain, Kumkum500, style = Stroke(3 * s, cap = StrokeCap.Round))
    drawOval(SbPink600, Offset(88 * s, 22 * s), Size(8 * s, 12 * s))
}

package com.ysdigi.samajbook

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.Cream
import com.ysdigi.samajbook.ui.theme.Gold100
import com.ysdigi.samajbook.ui.theme.Gold200
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold50
import com.ysdigi.samajbook.ui.theme.Gold600
import com.ysdigi.samajbook.ui.theme.Ink100
import com.ysdigi.samajbook.ui.theme.Ink200
import com.ysdigi.samajbook.ui.theme.Ink600
import com.ysdigi.samajbook.ui.theme.Ink700
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Kumkum50
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Kumkum800
import com.ysdigi.samajbook.ui.theme.Neel100
import com.ysdigi.samajbook.ui.theme.Neel600
import com.ysdigi.samajbook.ui.theme.Neel800
import com.ysdigi.samajbook.ui.theme.RoseBrand
import com.ysdigi.samajbook.ui.theme.Tulsi

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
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
) {
    val state = rememberLazyListState()
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize().background(Cream),
    ) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = state,
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            DarkHeritagePanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 11.dp,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        "नमस्ते, $memberName 👋",
                        color = Gold200,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Text(
                        "अपने समाज से जुड़े रहें",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        "रिश्ते, समाचार और कार्यक्रम—सब एक जगह।",
                        color = Gold100,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
        if (pendingApproval) {
            item {
                HeritageCard(Modifier.fillMaxWidth(), containerColor = Gold50) {
                    Column(Modifier.padding(16.dp)) {
                        Text("⏳ एडमिन की मंज़ूरी बाकी है", style = MaterialTheme.typography.titleMedium, color = Ink900)
                        Spacer(Modifier.height(4.dp))
                        Text("अभी आप समाज की पोस्ट देख सकते हैं। मंज़ूरी के बाद रिश्ते, बायोडाटा और कार्यक्रम खुलेंगे।", color = Ink700)
                    }
                }
            }
        }
        events.firstOrNull()?.let { event ->
            item {
                PageTitle("आगामी कार्यक्रम")
                Spacer(Modifier.height(10.dp))
                EventCard(event, actionLabel = "सभी कार्यक्रम", onAction = onEvents)
            }
        }
        if (news.isNotEmpty()) {
            item { PageTitle("समाज की खबरें") }
            items(news, key = { "news-${it.id}" }) { item ->
                NewsCard(item)
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PageTitle("समाज की नई पोस्ट", modifier = Modifier.weight(1f))
                if (!pendingApproval) {
                    TextButton(onClick = onCreatePost) { Text("+ पोस्ट करें") }
                }
            }
        }
        if (loadError != null) {
            item {
                HeritageCard(Modifier.fillMaxWidth(), containerColor = Gold50) {
                    Column(Modifier.padding(16.dp)) {
                        Text("⚠️ पोस्ट लोड नहीं हो सकीं", style = MaterialTheme.typography.titleMedium, color = Ink900)
                        Spacer(Modifier.height(4.dp))
                        Text(loadError, color = Ink700)
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = onRefresh) { Text("फिर से कोशिश करें") }
                    }
                }
            }
        }
        if (posts.isEmpty() && loadError == null && !refreshing) {
            item {
                HeritageCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("अभी कोई पोस्ट नहीं है", style = MaterialTheme.typography.titleMedium, color = Ink900)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (pendingApproval) "नई पोस्ट आने पर यहाँ दिखेंगी। नीचे खींचकर रिफ्रेश करें।"
                            else "पहली पोस्ट आप करें, या नीचे खींचकर रिफ्रेश करें।",
                            color = Ink700,
                        )
                        if (!pendingApproval) {
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = onCreatePost) { Text("+ पोस्ट करें") }
                        }
                    }
                }
            }
        }
        items(posts, key = { it.id }) { post ->
            PostCard(post, post.id in likedIds, { onToggleLike(post.id) })
        }
    }
    }
}

@Composable
private fun NewsCard(item: CommunityNews) {
    HeritageCard(Modifier.fillMaxWidth(), containerColor = Gold50) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                if (item.type == "event") "कार्यक्रम" else "समाज समाचार",
                color = Kumkum700,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(item.title, color = Ink900, style = MaterialTheme.typography.titleMedium)
            if (item.body.isNotBlank()) {
                Text(item.body, color = Ink700, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            val meta = listOf(item.area, item.time).filter(String::isNotBlank).joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(meta, color = Ink600, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun PostCard(post: CommunityPost, liked: Boolean, onLike: () -> Unit) {
    HeritageCard(Modifier.fillMaxWidth()) {
        Column {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                ProfileAvatar(post.author.take(1), Color(post.accent), Modifier.size(46.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(post.author, fontWeight = FontWeight.Bold, color = Ink900)
                    Text(post.location + " · " + post.time, color = Ink600, style = MaterialTheme.typography.labelMedium)
                }
                Icon(Icons.Default.MoreHoriz, "और")
            }
            Box(
                Modifier.fillMaxWidth().height(175.dp).background(
                    Brush.linearGradient(listOf(Color(post.accent), Color(post.accent).copy(alpha = .58f))),
                ),
                contentAlignment = Alignment.Center,
            ) {
                SamajBookMark(Modifier.size(96.dp))
            }
            Text(post.body, modifier = Modifier.padding(15.dp, 13.dp, 15.dp, 8.dp), color = Ink900)
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onLike) {
                    Icon(if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "पसंद", tint = if (liked) RoseBrand else Ink700)
                }
                Text((post.likes + if (liked) 1 else 0).toString(), color = Ink700)
                IconButton(onClick = {}) { Icon(Icons.AutoMirrored.Filled.Comment, "टिप्पणी", tint = Ink700) }
                Text(post.comments.toString(), color = Ink700)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {}) { Icon(Icons.Default.Share, "साझा करें", tint = Ink700) }
            }
        }
    }
}

@Composable
fun SearchScreen(
    profiles: List<BiodataProfile>,
    shortlistedIds: Set<Int>,
    onToggleShortlist: (Int) -> Unit,
    onProfile: (Int) -> Unit,
) {
    var gender by rememberSaveable { mutableStateOf("लड़की") }
    var query by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("सभी शहर") }
    var verifiedOnly by rememberSaveable { mutableStateOf(false) }
    val cities = listOf("सभी शहर") + profiles.map(BiodataProfile::city).filter(String::isNotBlank).distinct().sorted()
    val filtered = profiles.filter {
        it.gender == gender &&
            (!verifiedOnly || it.verified) &&
            (query.isBlank() || it.name.contains(query, ignoreCase = true) || it.city.contains(query, ignoreCase = true)) &&
            (city == "सभी शहर" || it.city == city)
    }

    Column(Modifier.fillMaxSize().background(Cream).padding(horizontal = 14.dp)) {
        PageTitle("रिश्ते खोजें", "अपने समाज के जाँचे हुए बायोडाटा देखिए।", Modifier.padding(top = 14.dp))
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(query, { query = it }, "नाम या शहर खोजें", leadingIcon = { Icon(Icons.Default.Search, null) })
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 12.dp)) {
            item { ChoiceChip("दुल्हन चाहिए", gender == "लड़की") { gender = "लड़की" } }
            item { ChoiceChip("दूल्हा चाहिए", gender == "लड़का") { gender = "लड़का" } }
            item { ChoiceChip("✓ जाँचे हुए", verifiedOnly) { verifiedOnly = !verifiedOnly } }
            items(cities) { value -> ChoiceChip(value, city == value) { city = value } }
        }
        Spacer(Modifier.height(10.dp))
        Text(filtered.size.toString() + " जाँचे हुए बायोडाटा", color = Ink700, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(270.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(filtered, key = { it.id }) { profile ->
                BiodataCard(profile, profile.id in shortlistedIds, { onToggleShortlist(profile.id) }, { onProfile(profile.id) })
            }
        }
    }
}

@Composable
fun BiodataCard(
    profile: BiodataProfile,
    shortlisted: Boolean,
    onShortlist: () -> Unit,
    onClick: () -> Unit,
) {
    HeritageCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Box(
            Modifier.fillMaxWidth().height(150.dp).background(
                Brush.verticalGradient(listOf(Color(profile.tone).copy(alpha = .78f), Color(profile.tone))),
            ),
            contentAlignment = Alignment.Center,
        ) {
            ProfileAvatar(profile.initial, Color(profile.tone), Modifier.size(92.dp))
            IconButton(onClick = onShortlist, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).background(Color.White.copy(alpha = .9f), CircleShape)) {
                Icon(if (shortlisted) Icons.Default.Star else Icons.Default.StarBorder, "सहेजें", tint = Gold600)
            }
            StatusPill("✓ जाँचा हुआ", Modifier.align(Alignment.BottomStart).padding(10.dp), background = Color.White.copy(alpha = .9f), foreground = Tulsi)
        }
        Column(Modifier.padding(15.dp)) {
            Text(profile.name, style = MaterialTheme.typography.titleLarge, color = Ink900)
            Text(profile.age.toString() + " साल · " + profile.height + " · " + profile.city, color = Ink700)
            Spacer(Modifier.height(5.dp))
            Text(profile.education + " · " + profile.profession, color = Ink600, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun BiodataDetailScreen(
    profiles: List<BiodataProfile>,
    profileId: Int,
    shortlisted: Boolean,
    interestSent: Boolean,
    liveMode: Boolean,
    onBack: () -> Unit,
    onToggleShortlist: () -> Unit,
    onSendInterest: () -> Unit,
) {
    val profile = profiles.firstOrNull { it.id == profileId } ?: profiles.firstOrNull() ?: return
    var demoInterestSent by rememberSaveable(profileId) { mutableStateOf(false) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }
    val isInterestSent = interestSent || demoInterestSent

    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            Box(
                Modifier.fillMaxWidth().height(285.dp).background(
                    Brush.verticalGradient(listOf(Color(profile.tone).copy(alpha = .72f), Color(profile.tone))),
                ),
                contentAlignment = Alignment.Center,
            ) {
                ProfileAvatar(profile.initial, Color(profile.tone), Modifier.size(150.dp))
                IconButton(onClick = onBack, Modifier.align(Alignment.TopStart).padding(12.dp).background(Color.White.copy(alpha = .9f), CircleShape)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "वापस", tint = Ink900)
                }
                IconButton(onClick = onToggleShortlist, Modifier.align(Alignment.TopEnd).padding(12.dp).background(Color.White.copy(alpha = .9f), CircleShape)) {
                    Icon(if (shortlisted) Icons.Default.Star else Icons.Default.StarBorder, "सहेजें", tint = Gold600)
                }
                Surface(Modifier.align(Alignment.BottomCenter).padding(14.dp), color = Color.Black.copy(alpha = .35f), shape = CircleShape) {
                    Text("फ़ोटो स्वीकार की गई पसंद के बाद साफ़ दिखेगी", Modifier.padding(12.dp, 7.dp), color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        item {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(profile.name, style = MaterialTheme.typography.headlineLarge, color = Ink900)
                        IconLabel(Icons.Default.LocationOn, profile.city + ", " + profile.district)
                    }
                    StatusPill("मंज़ूर", background = Color(0xFFEAF7F0), foreground = Tulsi)
                }
                Spacer(Modifier.height(15.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailStat(profile.age.toString(), "साल", Modifier.weight(1f))
                    DetailStat(profile.height, "ऊँचाई", Modifier.weight(1f))
                    DetailStat(profile.gotra, "गोत्र", Modifier.weight(1f))
                }
                Spacer(Modifier.height(14.dp))
                InfoSection("शिक्षा और काम", listOf("शिक्षा" to profile.education, "काम" to profile.profession, "वर्तमान शहर" to profile.city))
                Spacer(Modifier.height(12.dp))
                InfoSection("परिवार और परिचय", listOf("समाज" to "धोबी (रजक)", "जिला" to profile.district, "गोत्र" to profile.gotra))
                Spacer(Modifier.height(14.dp))
                PrimaryButton(if (isInterestSent) "पसंद भेज दी गई ✓" else "रिश्ते की पसंद भेजें", { showConfirm = true }, Modifier.fillMaxWidth(), !isInterestSent)
                Spacer(Modifier.height(9.dp))
                GhostButton(if (shortlisted) "पसंद की सूची से हटाएँ" else "पसंद की सूची में रखें", onToggleShortlist, Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Text("सुरक्षा: रिश्ता तय करने से पहले परिवार स्वयं जानकारी और दस्तावेज़ जाँचें।", color = Ink600, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("रिश्ते की पसंद भेजें?") },
            text = { Text(profile.name + " के परिवार को आपकी रुचि की सूचना मिलेगी। संपर्क जानकारी अभी निजी रहेगी।") },
            confirmButton = {
                TextButton(onClick = {
                    if (!liveMode) demoInterestSent = true
                    onSendInterest()
                    showConfirm = false
                }) { Text("हाँ, भेजें") }
            },
            dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("अभी नहीं") } },
        )
    }
}

@Composable
private fun DetailStat(value: String, label: String, modifier: Modifier) {
    Column(modifier.background(Gold50, RoundedCornerShape(16.dp)).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Black, color = Kumkum700)
        Text(label, color = Ink600, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun InfoSection(title: String, rows: List<Pair<String, String>>) {
    HeritageCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = Ink900)
            Spacer(Modifier.height(8.dp))
            rows.forEachIndexed { index, row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                    Text(row.first, Modifier.weight(1f), color = Ink600)
                    Text(row.second, Modifier.weight(1.2f), color = Ink900, fontWeight = FontWeight.Bold)
                }
                if (index < rows.lastIndex) HorizontalDivider(color = Ink100)
            }
        }
    }
}

@Composable
fun InterestsScreen(
    profiles: List<BiodataProfile>,
    interests: List<LiveInterest>?,
    onProfile: (Int) -> Unit,
    onRespond: (Int, Boolean) -> Unit,
    onWithdraw: (Int) -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val liveGroups = interests?.let { rows ->
        listOf(
            rows.filter { it.direction == "received" && it.status != "accepted" },
            rows.filter { it.direction == "sent" && it.status != "accepted" },
            rows.filter { it.status == "accepted" },
        )
    }
    val labels = if (liveGroups == null) {
        listOf("आई हुई 2", "भेजी हुई 1", "मंज़ूर 1")
    } else {
        listOf("आई हुई ${liveGroups[0].size}", "भेजी हुई ${liveGroups[1].size}", "मंज़ूर ${liveGroups[2].size}")
    }
    val shown = if (liveGroups == null) {
        (if (tab == 1) profiles.takeLast(1) else profiles.take(2)).map { it to null }
    } else {
        liveGroups[tab].mapNotNull { interest ->
            val profileId = if (interest.direction == "sent") interest.toBiodataId else interest.fromBiodataId
            profiles.firstOrNull { it.id == profileId }?.let { it to interest }
        }
    }

    Column(Modifier.fillMaxSize().background(Cream)) {
        PageTitle("रिश्ते की पसंद", "आई हुई, भेजी हुई और मंज़ूर पसंद, सब एक जगह।", Modifier.padding(16.dp))
        PrimaryTabRow(selectedTabIndex = tab, containerColor = Gold100, contentColor = Kumkum700) {
            labels.forEachIndexed { index, label ->
                Tab(tab == index, { tab = index }, text = { Text(label, fontWeight = FontWeight.Bold) })
            }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (shown.isEmpty()) {
                item {
                    HeritageCard(Modifier.fillMaxWidth()) {
                        Text("इस सूची में अभी कोई रिश्ता पसंद नहीं है।", Modifier.padding(18.dp), color = Ink700)
                    }
                }
            }
            items(shown, key = { (profile, interest) -> interest?.id ?: profile.id }) { (profile, interest) ->
                HeritageCard(Modifier.fillMaxWidth().clickable { onProfile(profile.id) }) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatar(profile.initial, Color(profile.tone), Modifier.size(62.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(profile.name, style = MaterialTheme.typography.titleMedium, color = Ink900)
                            Text(profile.age.toString() + " साल · " + profile.city, color = Ink700)
                            val status = interest?.status ?: if (tab == 2) "accepted" else "sent"
                            StatusPill(
                                when (status) {
                                    "accepted" -> "मंज़ूर"
                                    "rejected" -> "मना किया"
                                    "withdrawn" -> "वापस लिया"
                                    else -> if (tab == 1) "जवाब बाकी" else "आपके जवाब का इंतज़ार"
                                },
                                background = if (status == "accepted") Color(0xFFEAF7F0) else Gold100,
                                foreground = if (status == "accepted") Tulsi else Kumkum700,
                            )
                        }
                    }
                    if (interest != null && interest.status == "sent" && interest.direction == "received") {
                        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrimaryButton("स्वीकार करें", { onRespond(interest.id, true) }, Modifier.weight(1f))
                            GhostButton("मना करें", { onRespond(interest.id, false) }, Modifier.weight(1f))
                        }
                    } else if (interest != null && interest.status == "sent" && interest.direction == "sent") {
                        GhostButton("पसंद वापस लें", { onWithdraw(interest.id) }, Modifier.fillMaxWidth().padding(12.dp))
                    } else if (interest == null && tab == 0) {
                        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrimaryButton("स्वीकार करें", {}, Modifier.weight(1f))
                            GhostButton("मना करें", {}, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShortlistScreen(profiles: List<BiodataProfile>, shortlistedIds: Set<Int>, onToggle: (Int) -> Unit, onProfile: (Int) -> Unit) {
    val shortlistedProfiles = profiles.filter { it.id in shortlistedIds }
    Column(Modifier.fillMaxSize().background(Cream).padding(horizontal = 14.dp)) {
        PageTitle("मेरे सहेजे हुए रिश्ते", "जो बायोडाटा आपको पसंद आए, वे यहाँ एक जगह मिलेंगे।", Modifier.padding(top = 14.dp, bottom = 12.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(270.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(shortlistedProfiles, key = { it.id }) { profile ->
                BiodataCard(profile, profile.id in shortlistedIds, { onToggle(profile.id) }, { onProfile(profile.id) })
            }
        }
    }
}

@Composable
fun CreatePostScreen(onPublished: (String, String) -> Unit) {
    var body by rememberSaveable { mutableStateOf("") }
    var audience by rememberSaveable { mutableStateOf("सभी सदस्य") }
    Column(
        Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        PageTitle("नई पोस्ट", "समाज के साथ उपयोगी खबर या विचार साझा करें।")
        Spacer(Modifier.height(14.dp))
        HeritageCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProfileAvatar("य", Kumkum700, Modifier.size(48.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("यश", fontWeight = FontWeight.Bold)
                        Text(audience, color = Ink600)
                    }
                }
                Spacer(Modifier.height(14.dp))
                SamajBookTextField(body, { body = it }, "क्या साझा करना चाहते हैं?", singleLine = false, minLines = 7)
                Spacer(Modifier.height(12.dp))
                Text("कौन देख सकता है?", fontWeight = FontWeight.Bold, color = Ink900)
                listOf("सभी सदस्य", "केवल फ़ॉलोअर").forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(audience == item, { audience = item })
                        Text(item)
                    }
                }
                OutlinedButton(onClick = {}, Modifier.fillMaxWidth()) { Text("📷 फ़ोटो जोड़ें") }
                Spacer(Modifier.height(12.dp))
                PrimaryButton("पोस्ट करें", { onPublished(body.trim(), audience) }, Modifier.fillMaxWidth(), body.trim().length >= 5)
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    allNotices: List<AppNotice>,
    onNoticeRead: (AppNotice) -> Unit,
    onMarkAllRead: () -> Unit,
) {
    var unreadOnly by rememberSaveable { mutableStateOf(false) }
    val notices = if (unreadOnly) allNotices.filter { it.unread } else allNotices
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PageTitle("सूचनाएँ", "नई पसंद, मंज़ूरी और कार्यक्रम", Modifier.weight(1f))
                ChoiceChip("केवल नई", unreadOnly) { unreadOnly = !unreadOnly }
                TextButton(
                    onClick = onMarkAllRead,
                    enabled = allNotices.any(AppNotice::unread),
                ) { Text("सब पढ़ा") }
            }
        }
        items(notices, key = { it.id }) { notice ->
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(enabled = notice.unread) { onNoticeRead(notice) },
                color = if (notice.unread) Kumkum50 else Color.White,
                shape = RoundedCornerShape(18.dp),
                tonalElevation = 2.dp,
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.size(46.dp).background(if (notice.unread) Gold100 else Ink100, CircleShape), contentAlignment = Alignment.Center) {
                        Text(notice.icon, fontSize = 20.sp)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(notice.title, fontWeight = FontWeight.Bold, color = Ink900)
                        Text(notice.detail, color = Ink700)
                        Text(notice.time, color = Ink600, style = MaterialTheme.typography.labelMedium)
                    }
                    if (notice.unread) {
                        Badge(
                            containerColor = Kumkum700,
                            contentColor = Color.White,
                        ) {
                            Text("नई")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    user: DemoUser,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onInterests: () -> Unit,
    onShortlist: () -> Unit,
    onBiodata: () -> Unit,
    onEvents: () -> Unit,
    onPage: (String) -> Unit,
    onLogout: () -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            HeritageCard(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().height(115.dp).background(Brush.linearGradient(listOf(Kumkum800, Kumkum600))))
                Column(Modifier.padding(horizontal = 18.dp).padding(bottom = 18.dp)) {
                    ProfileAvatar(user.name.take(1), Neel600, Modifier.size(92.dp))
                    Text(user.name, style = MaterialTheme.typography.headlineMedium, color = Ink900)
                    IconLabel(
                        Icons.Default.LocationOn,
                        user.city.ifBlank { user.district.ifBlank { "महाराष्ट्र" } },
                    )
                    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        StatusPill(user.roleLabel, background = Color(0xFFEAF7F0), foreground = Tulsi)
                        StatusPill(user.phone)
                    }
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton("प्रोफ़ाइल बदलें", {}, Modifier.fillMaxWidth())
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileStat("3", "पोस्ट", Modifier.weight(1f))
                ProfileStat("1", "बायोडाटा", Modifier.weight(1f))
                ProfileStat("2", "भेजी पसंद", Modifier.weight(1f))
                ProfileStat("1", "मंज़ूर रिश्ता", Modifier.weight(1f))
            }
        }
        item { ProfileMenu("मेरा काम", listOf(
            Triple("📄", "मेरा बायोडाटा", onBiodata),
            Triple("❤", "मेरे रिश्ते", onInterests),
            Triple("★", "पसंद की सूची", onShortlist),
            Triple("📅", "कार्यक्रम", onEvents),
        )) }
        item { ProfileMenu("मदद और जानकारी", listOf(
            Triple("🛡", "गोपनीयता नीति", { onPage("privacy") }),
            Triple("📋", "नियम और शर्तें", { onPage("terms") }),
            Triple("?", "मदद चाहिए?", { onPage("faq") }),
        )) }
        item {
            HeritageCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("भाषा", fontWeight = FontWeight.Bold, color = Ink700)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { option ->
                            ChoiceChip(
                                label = option.nativeLabel,
                                selected = language == option,
                                onClick = { onLanguageChange(option) },
                            )
                        }
                    }
                }
            }
        }
        item {
            GhostButton("लॉगआउट", onLogout, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String, modifier: Modifier) {
    Column(modifier.background(Color.White, RoundedCornerShape(16.dp)).padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = Kumkum700)
        Text(label, color = Ink600, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ProfileMenu(title: String, items: List<Triple<String, String, () -> Unit>>) {
    HeritageCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp)) {
            Text(title, modifier = Modifier.padding(8.dp), color = Ink700, fontWeight = FontWeight.Bold)
            items.forEachIndexed { index, item ->
                Row(
                    Modifier.fillMaxWidth().clickable(onClick = item.third).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(42.dp).background(Ink100, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text(item.first) }
                    Spacer(Modifier.width(10.dp))
                    Text(item.second, Modifier.weight(1f), color = Ink900, fontWeight = FontWeight.Bold)
                    Text("›", color = Ink600, fontSize = 24.sp)
                }
                if (index < items.lastIndex) HorizontalDivider(color = Ink100)
            }
        }
    }
}

@Composable
fun EventsScreen(
    events: List<SamajEvent>,
    onToggleRegistration: (Int) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { PageTitle("समाज के कार्यक्रम", "बैठक, परिचय सम्मेलन और सामुदायिक आयोजन") }
        items(events, key = { it.id }) { event ->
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
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.width(66.dp).background(Kumkum700, RoundedCornerShape(16.dp)).padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(event.day, color = Color.White, style = MaterialTheme.typography.headlineMedium)
                Text(event.month, color = Gold200, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(event.title, style = MaterialTheme.typography.titleMedium, color = Ink900)
                IconLabel(Icons.Default.LocationOn, event.place)
                IconLabel(Icons.Default.CalendarMonth, event.time)
                Text(event.description, color = Ink700, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                Spacer(Modifier.height(8.dp))
                when {
                    actionLabel != null -> PrimaryButton(
                        actionLabel,
                        onAction,
                        Modifier.fillMaxWidth(),
                    )
                    event.registered -> GhostButton(
                        "पंजीकरण रद्द करें",
                        onAction,
                        Modifier.fillMaxWidth(),
                    )
                    event.registrationOpen -> PrimaryButton(
                        "पंजीकरण करें",
                        onAction,
                        Modifier.fillMaxWidth(),
                    )
                    else -> StatusPill("पंजीकरण बंद", background = Ink100, foreground = Ink600)
                }
            }
        }
    }
}

@Composable
fun MyBiodataScreen(profiles: List<BiodataProfile>, onProfile: (Int) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PageTitle("मेरा बायोडाटा", "अपना या परिवार के सदस्य का बायोडाटा", Modifier.weight(1f))
                GoldButton("+ नया", {})
            }
        }
        if (profiles.isEmpty()) {
            item {
                HeritageCard(Modifier.fillMaxWidth()) {
                    Text("अभी कोई बायोडाटा नहीं है।", Modifier.padding(18.dp), color = Ink700)
                }
            }
        }
        items(profiles, key = BiodataProfile::id) { profile ->
            HeritageCard(Modifier.fillMaxWidth().clickable { onProfile(profile.id) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProfileAvatar(profile.initial, Color(profile.tone), Modifier.size(68.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(profile.name, style = MaterialTheme.typography.titleLarge)
                        Text("${profile.age} साल · ${profile.gender} · ${profile.city}", color = Ink700)
                        Text(profile.education, color = Kumkum700, fontWeight = FontWeight.Bold)
                    }
                    StatusPill(
                        if (profile.status == "approved") "मंज़ूर" else profile.status,
                        background = Color(0xFFEAF7F0),
                        foreground = Tulsi,
                    )
                }
            }
        }
        item {
            HeritageCard(Modifier.fillMaxWidth(), containerColor = Gold50) {
                Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("पूरा बायोडाटा = बेहतर रिश्ते", style = MaterialTheme.typography.titleMedium)
                    Text("शिक्षा, परिवार और हाल की फ़ोटो जोड़कर प्रोफ़ाइल पूरी करें।", color = Ink700, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("बायोडाटा पूरा करें", {})
                }
            }
        }
    }
}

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.*

// ---------------------------------------------------------------------------
// INTERESTS (website search/interests)
// ---------------------------------------------------------------------------

@Composable
fun InterestsScreen(
    profiles: List<BiodataProfile>,
    interests: List<LiveInterest>?,
    onProfile: (Int) -> Unit,
    onRespond: (Int, Boolean) -> Unit,
    onWithdraw: (Int) -> Unit,
    onSearch: (() -> Unit)? = null,
) {
    // Internal indices: 0 = received, 1 = sent, 2 = accepted (unchanged); display order is [2, 0, 1].
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var confirmReject by remember { mutableStateOf<Int?>(null) }
    var confirmWithdraw by remember { mutableStateOf<Int?>(null) }
    val uriHandler = LocalUriHandler.current
    val liveGroups = interests?.let { rows ->
        listOf(
            rows.filter { it.direction == "received" && it.status != "accepted" },
            rows.filter { it.direction == "sent" && it.status != "accepted" },
            rows.filter { it.status == "accepted" },
        )
    }
    val counts = liveGroups?.map { it.size } ?: listOf(2, 1, 1)
    val receivedWaiting = liveGroups?.get(0)?.count { it.status == "sent" } ?: 2
    val shown = if (liveGroups == null) {
        (if (tab == 1) profiles.takeLast(1) else profiles.take(2)).map { it to null }
    } else {
        liveGroups[tab].mapNotNull { interest ->
            val profileId = if (interest.direction == "sent") interest.toBiodataId else interest.fromBiodataId
            profiles.firstOrNull { it.id == profileId }?.let { it to interest }
        }
    }
    val tabMeta = mapOf(
        2 to Pair("मंज़ूर हुए", Icons.Default.Check),
        0 to Pair("आए हुए", Icons.Default.Mail),
        1 to Pair("भेजे हुए", Icons.AutoMirrored.Filled.ArrowForward),
    )

    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "head") {
            MbHeadRow("रिश्ते की पसंद", localizedText("आई हुई, भेजी हुई और मंज़ूर हुई पसंद, सब एक जगह।"))
        }
        if (receivedWaiting > 0 && tab != 0) {
            item(key = "waiting") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Gold100)
                        .border(2.dp, Gold300, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("🔔 $receivedWaiting " + localizedText("नए रिश्ते आपके जवाब का इंतज़ार कर रहे हैं"), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink900)
                    PrimaryButton(localizedText("जवाब देने के लिए खोलें"), { tab = 0 }, Modifier.fillMaxWidth())
                }
            }
        }
        item(key = "tabs") {
            val outer = RoundedCornerShape(24.dp)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(outer)
                    .background(Ink50)
                    .border(1.dp, Ink100, outer)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(2, 0, 1).forEach { index ->
                    val (label, icon) = tabMeta.getValue(index)
                    val selected = tab == index
                    val cell = RoundedCornerShape(20.dp)
                    Column(
                        Modifier
                            .weight(1f)
                            .then(if (selected) Modifier.smallShadow(cell) else Modifier)
                            .heightIn(min = 56.dp)
                            .clip(cell)
                            .background(if (selected) Color.White else Color.Transparent)
                            .then(if (selected) Modifier.border(2.dp, Kumkum600, cell) else Modifier)
                            .clickable { tab = index }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        val color = if (selected) Kumkum700 else Ink700
                        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
                        Text(localizedText(label), color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        MbEmCount(counts[index])
                    }
                }
            }
        }
        item(key = "help-$tab") {
            Text(
                localizedText(
                    when (tab) {
                        2 -> "यहाँ वे रिश्ते हैं जहाँ दोनों तरफ़ से हाँ हो गई है। संपर्क नंबर यहीं दिखेगा।"
                        0 -> "यहाँ वे लोग हैं जिन्होंने आपको पसंद भेजी है। आप मंज़ूर करें या मना करें।"
                        else -> "यहाँ वे लोग हैं जिन्हें आपने पसंद भेजी है। उनके जवाब का इंतज़ार है।"
                    },
                ),
                fontSize = 16.sp,
                lineHeight = 23.sp,
                color = Ink700,
            )
        }
        if (shown.isEmpty()) {
            item(key = "empty-$tab") {
                val (title, body) = when (tab) {
                    2 -> "अभी कोई रिश्ता मंज़ूर नहीं हुआ" to "जब कोई रिश्ता मंज़ूर होगा, उसका नंबर और WhatsApp यहीं दिखेगा।"
                    0 -> "अभी आपको कोई पसंद नहीं आई" to "अपना बायोडाटा पूरा रखें और फ़ोटो जोड़ें, इससे पसंद जल्दी आती हैं।"
                    else -> "आपने अभी किसी को पसंद नहीं भेजी" to "रिश्ते देखिए और जो अच्छा लगे उसे \"पसंद भेजें\" दबाइए।"
                }
                MbEmptyState(localizedText(title), localizedText(body), illustration = { s -> drawEnvelope(s) }) {
                    if (onSearch != null) {
                        Spacer(Modifier.height(18.dp))
                        PrimaryButton("रिश्ते खोजें", onSearch, Modifier.heightIn(min = 48.dp))
                    }
                }
            }
        }
        items(shown, key = { (profile, interest) -> interest?.id ?: profile.id }) { (profile, interest) ->
            val status = interest?.status ?: if (tab == 2) "accepted" else "sent"
            val mine = interest?.direction?.let { it == "sent" } ?: (tab == 1)
            MbInterestCard(
                profile = profile,
                status = status,
                mine = mine,
                createdAt = interest?.createdAt.orEmpty(),
                onProfile = { onProfile(profile.id) },
                onAccept = { interest?.let { onRespond(it.id, true) } },
                onReject = { interest?.let { confirmReject = it.id } },
                onWithdraw = { interest?.let { confirmWithdraw = it.id } },
                onWhatsApp = { mbOpenUriSafely(uriHandler, mbWhatsappUri(profile.contactPhone)) },
                onCall = { mbOpenUriSafely(uriHandler, "tel:" + profile.contactPhone.filter { it.isDigit() || it == '+' }) },
            )
        }
    }
    confirmReject?.let { id ->
        AlertDialog(
            onDismissRequest = { confirmReject = null },
            containerColor = Color.White,
            shape = CardShape,
            text = { Text(localizedText("क्या आप सच में मना करना चाहते हैं? मना करने के बाद यह रिश्ता बंद हो जाएगा।"), color = Ink800) },
            confirmButton = { DangerButton("मना करें", { onRespond(id, false); confirmReject = null }, small = true) },
            dismissButton = { GhostButton("अभी नहीं", { confirmReject = null }, small = true) },
        )
    }
    confirmWithdraw?.let { id ->
        AlertDialog(
            onDismissRequest = { confirmWithdraw = null },
            containerColor = Color.White,
            shape = CardShape,
            text = { Text(localizedText("अपनी भेजी हुई पसंद वापस लें?"), color = Ink800) },
            confirmButton = { PrimaryButton(localizedText("वापस लें"), { onWithdraw(id); confirmWithdraw = null }, small = true) },
            dismissButton = { GhostButton("अभी नहीं", { confirmWithdraw = null }, small = true) },
        )
    }
}

@Composable
private fun MbInterestCard(
    profile: BiodataProfile,
    status: String,
    mine: Boolean,
    createdAt: String,
    onProfile: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onWithdraw: () -> Unit,
    onWhatsApp: () -> Unit,
    onCall: () -> Unit,
) {
    val accepted = status == "accepted"
    HeritageCard(Modifier.fillMaxWidth()) {
        Box(
            Modifier.fillMaxWidth().height(8.dp).background(
                Brush.horizontalGradient(
                    when (status) {
                        "sent" -> listOf(Gold300, Gold500)
                        "accepted" -> listOf(SbEmerald400, SbEmerald600)
                        "rejected" -> listOf(Rose300, SbRose500)
                        else -> listOf(Ink200, Ink300)
                    },
                ),
            ),
        )
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                val portraitShape = RoundedCornerShape(16.dp)
                Box(
                    Modifier
                        .softShadow(portraitShape, 6.dp)
                        .size(if (accepted) 112.dp else 96.dp, if (accepted) 128.dp else 112.dp)
                        .clip(portraitShape)
                        .background(mbDiagonal(Neel600, Kumkum500))
                        .border(2.dp, Color.White, portraitShape)
                        .clickable(onClick = onProfile),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(profile.initial.ifBlank { profile.name.take(1) }, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFontFamily)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "${mbFirstNameOf(profile.name)}, ${profile.age} " + localizedText("वर्ष"),
                        Modifier.clickable(onClick = onProfile),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink900,
                        fontFamily = DisplayFontFamily,
                    )
                    when (status) {
                        "accepted" -> StatusPill(localizedText("मंज़ूर"), BadgeTone.Ok)
                        "rejected" -> StatusPill(localizedText("मना किया"), BadgeTone.Bad)
                        "withdrawn" -> StatusPill(localizedText("वापस लिया"), BadgeTone.Ink)
                        "expired" -> StatusPill(localizedText("समय पूरा"), BadgeTone.Ink)
                        else -> StatusPill(localizedText("जवाब बाकी"), BadgeTone.Warn)
                    }
                    val work = listOf(profile.education, profile.profession).filter(String::isNotBlank).joinToString(" · ")
                    if (work.isNotBlank()) Text(work, fontSize = 15.sp, color = Ink800, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(listOf(profile.city, profile.district).filter(String::isNotBlank).joinToString(", "), fontSize = 14.sp, color = Ink700)
                }
            }
            Text(
                localizedText(
                    when (status) {
                        "accepted" -> "रिश्ता मंज़ूर हुआ ✅"
                        "rejected" -> if (mine) "इस बार संयोग नहीं बैठा" else "आपने मना किया"
                        "withdrawn" -> "पसंद वापस ले ली गई"
                        "expired" -> "समय पूरा हो गया"
                        else -> if (mine) "सामने वाले के जवाब का इंतज़ार" else "आपके जवाब का इंतज़ार"
                    },
                ),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Ink800,
            )
            if (createdAt.isNotBlank()) Text(createdAt, fontSize = 14.sp, color = Ink700)
            when {
                status == "sent" && !mine -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton("✓ " + localizedText("मंज़ूर करें"), onAccept, Modifier.weight(1f).heightIn(min = 56.dp))
                    GhostButton("✕ " + localizedText("मना करें"), onReject, Modifier.weight(1f).heightIn(min = 56.dp))
                }
                status == "sent" && mine -> GhostButton("↩ " + localizedText("वापस लें"), onWithdraw, Modifier.heightIn(min = 48.dp))
                accepted -> {
                    val shape = RoundedCornerShape(16.dp)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(mbDiagonal(Emerald50, Color.White, Gold50))
                            .border(1.dp, Emerald200, shape)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("🎉 " + localizedText("बधाई हो! संपर्क करें"), fontWeight = FontWeight.Bold, color = SbEmerald800, fontSize = 16.sp)
                        if (profile.contactPhone.isNotBlank()) {
                            Text(localizedText("मोबाइल नंबर"), fontSize = 14.sp, color = Ink700)
                            Text(
                                profile.contactPhone,
                                Modifier.heightIn(min = 48.dp).clickable(onClick = onCall),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Ink900,
                                textDecoration = TextDecoration.Underline,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MbEmeraldButton("WhatsApp", null, Modifier.weight(1f), onWhatsApp)
                                MbEmeraldButton("📞 " + localizedText("फ़ोन करें"), null, Modifier.weight(1f), onCall)
                            }
                        } else {
                            Text(localizedText("नंबर अभी उपलब्ध नहीं है।"), fontSize = 15.sp, color = Ink700)
                        }
                    }
                }
                status == "rejected" && mine -> Text(
                    localizedText("धन्यवाद, इस बार संयोग नहीं बैठा। आपको जल्द सही रिश्ता मिले।"),
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Ink50).padding(12.dp),
                    fontSize = 15.sp,
                    color = Ink700,
                )
                status == "withdrawn" || status == "expired" -> GhostButton(localizedText("बायोडाटा देखें"), onProfile)
            }
        }
    }
}

@Composable
private fun MbEmCount(count: Int) {
    Box(
        Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (count > 0) Kumkum600 else Ink200),
        contentAlignment = Alignment.Center,
    ) {
        Text(count.toString(), fontSize = 12.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, color = if (count > 0) Color.White else Ink800)
    }
}

private fun DrawScope.drawEnvelope(s: Float) {
    drawRoundRect(SbRingTrack, Offset(24 * s, 36 * s), Size(72 * s, 50 * s), CornerRadius(8 * s))
    drawRoundRect(Kumkum500, Offset(24 * s, 36 * s), Size(72 * s, 50 * s), CornerRadius(8 * s), style = Stroke(3 * s))
    val flap = Path().apply { moveTo(26 * s, 40 * s); lineTo(60 * s, 66 * s); lineTo(94 * s, 40 * s) }
    drawPath(flap, Kumkum500, style = Stroke(3 * s, cap = StrokeCap.Round))
    drawCircle(Gold400, 7 * s, Offset(94 * s, 34 * s))
}

// ---------------------------------------------------------------------------
// SHORTLIST (website search/shortlist)
// ---------------------------------------------------------------------------

@Composable
fun ShortlistScreen(
    profiles: List<BiodataProfile>,
    shortlistedIds: Set<Int>,
    onToggle: (Int) -> Unit,
    onProfile: (Int) -> Unit,
    onSearch: (() -> Unit)? = null,
    onInterests: (() -> Unit)? = null,
) {
    val shortlistedProfiles = profiles.filter { it.id in shortlistedIds }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(170.dp),
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "head", span = { GridItemSpan(maxLineSpan) }) {
            MbHeadRow("मेरे सहेजे हुए रिश्ते", "जो बायोडाटा आपको पसंद आए, वे यहाँ एक जगह मिलेंगे।") {
                if (onInterests != null) GhostButton("रिश्ते की पसंद", onInterests, small = true)
                if (onSearch != null) PrimaryButton("रिश्ते खोजें", onSearch, small = true)
            }
        }
        if (shortlistedProfiles.isEmpty()) {
            item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                MbEmptyState(
                    localizedText("अभी कोई बायोडाटा सहेजा नहीं है"),
                    localizedText("कोई बायोडाटा पसंद आए तो उसके ऊपर \"सहेजें\" दबाइए। वह यहाँ आ जाएगा।"),
                    illustration = { s -> drawDashedHeart(s) },
                ) {
                    if (onSearch != null) {
                        Spacer(Modifier.height(18.dp))
                        PrimaryButton(localizedText("रिश्ते देखें"), onSearch, Modifier.heightIn(min = 48.dp))
                    }
                }
            }
        } else {
            item(key = "count", span = { GridItemSpan(maxLineSpan) }) {
                Text("${shortlistedProfiles.size} " + localizedText("रिश्ते सहेजे हुए हैं"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink900)
            }
        }
        items(shortlistedProfiles, key = { it.id }) { profile ->
            BiodataCard(profile, profile.id in shortlistedIds, { onToggle(profile.id) }, { onProfile(profile.id) })
        }
    }
}

private fun DrawScope.drawDashedHeart(s: Float) {
    val heart = Path().apply {
        moveTo(60 * s, 94 * s)
        cubicTo(18 * s, 66 * s, 20 * s, 28 * s, 46 * s, 30 * s)
        cubicTo(54 * s, 31 * s, 58 * s, 36 * s, 60 * s, 42 * s)
        cubicTo(62 * s, 36 * s, 66 * s, 31 * s, 74 * s, 30 * s)
        cubicTo(100 * s, 28 * s, 102 * s, 66 * s, 60 * s, 94 * s)
        close()
    }
    drawPath(heart, SbPink50)
    drawPath(heart, SbPink600, style = Stroke(3 * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7 * s, 5 * s))))
    drawLine(SbPink600, Offset(60 * s, 50 * s), Offset(60 * s, 72 * s), 4 * s, StrokeCap.Round)
    drawLine(SbPink600, Offset(49 * s, 61 * s), Offset(71 * s, 61 * s), 4 * s, StrokeCap.Round)
}

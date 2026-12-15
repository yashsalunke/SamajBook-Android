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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.*

// ---------------------------------------------------------------------------
// BIODATA DETAIL (website biodata/show)
// ---------------------------------------------------------------------------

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
    val uriHandler = LocalUriHandler.current
    val configuration = LocalConfiguration.current
    val galleryHeight = minOf(configuration.screenWidthDp * 1.25f, configuration.screenHeightDp * .75f).dp
    val pct = mbCompletenessOf(profile)

    Box(Modifier.fillMaxSize().background(Cream)) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Gallery header
            item(key = "gallery") {
                Box(Modifier.fillMaxWidth().height(galleryHeight).background(Ink900)) {
                    Box(Modifier.fillMaxSize().background(mbDiagonal(Kumkum800, Kumkum500)).mbPaisley(vignette = false))
                    Text(
                        profile.initial.ifBlank { profile.name.take(1) },
                        Modifier.align(Alignment.Center),
                        color = Color.White.copy(alpha = .9f),
                        fontSize = 96.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DisplayFontFamily,
                    )
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(galleryHeight / 3)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Ink950.copy(alpha = .7f)))),
                    )
                    Column(Modifier.align(Alignment.TopStart).padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(onClick = onBack, Modifier.background(Color.White.copy(alpha = .9f), CircleShape)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, localizedText("वापस"), tint = Ink900)
                        }
                        when (profile.photoMode) {
                            "blur" -> StatusPill("🔒 " + localizedText("रिश्ता मंज़ूर होने तक फ़ोटो धुंधली है"), BadgeTone.Warn)
                            "placeholder" -> StatusPill("🔒 " + localizedText("रिश्ता मंज़ूर होने के बाद फ़ोटो दिखेगी"), BadgeTone.Warn)
                        }
                        if (profile.verified) {
                            StatusPill(localizedText("जाँचा हुआ"), background = Color.White, foreground = Tulsi600, ring = Emerald200, icon = Icons.Default.Check)
                        }
                    }
                    MbHeartPill(shortlisted, onToggleShortlist, Modifier.align(Alignment.TopEnd).padding(12.dp))
                }
            }
            // 2. Identity card
            item(key = "identity") {
                HeritageCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().mbPaisleyLight().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Text(profile.name, fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, color = Ink900, fontFamily = DisplayFontFamily)
                                Text(
                                    listOf(
                                        "${profile.age} " + localizedText("वर्ष"),
                                        profile.height,
                                        listOf(profile.city, profile.district).filter(String::isNotBlank).joinToString(", "),
                                    ).filter(String::isNotBlank).joinToString(" · "),
                                    fontSize = 14.sp,
                                    color = Ink700,
                                )
                                mbBiodataStatusLabel(profile.status)?.let {
                                    Spacer(Modifier.height(6.dp))
                                    StatusPill(localizedText(it), BadgeTone.Warn)
                                }
                            }
                            if (profile.verified) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        Modifier
                                            .softShadow(CircleShape, 6.dp)
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(Emerald50)
                                            .padding(4.dp)
                                            .clip(CircleShape)
                                            .background(mbDiagonal(Tulsi, Tulsi600)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                    Text(localizedText("जाँचा हुआ"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Tulsi)
                                }
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (profile.education.isNotBlank()) MbInkBadge("🎓 " + profile.education)
                            if (profile.profession.isNotBlank()) MbInkBadge("💼 " + profile.profession)
                            if (profile.gotra.isNotBlank()) MbInkBadge(localizedText("गोत्र:") + " " + profile.gotra)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row {
                                Text(localizedText("बायोडाटा कितना भरा है"), Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink700)
                                Text("$pct%", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink700)
                            }
                            MbProgressBar(pct)
                        }
                    }
                }
            }
            // 4. Contact block
            item(key = "contact") {
                val shape = RoundedCornerShape(20.dp)
                if (profile.contactPhone.isNotBlank()) {
                    Column(
                        Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .clip(shape)
                            .background(mbDiagonal(Emerald50, Color.White, Gold50))
                            .border(1.dp, Emerald200, shape)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("🎉 " + localizedText("संपर्क"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SbEmerald700)
                        Text(
                            "📞 " + profile.contactPhone,
                            Modifier
                                .heightIn(min = 48.dp)
                                .clickable { mbOpenUriSafely(uriHandler, "tel:" + profile.contactPhone.filter { it.isDigit() || it == '+' }) }
                                .padding(vertical = 10.dp),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink900,
                            textDecoration = TextDecoration.Underline,
                        )
                        MbEmeraldButton("WhatsApp", Icons.Default.Phone) { mbOpenUriSafely(uriHandler, mbWhatsappUri(profile.contactPhone)) }
                    }
                } else {
                    Column(
                        Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .clip(shape)
                            .mbLockStripes()
                            .border(1.dp, Ink100, shape)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.softShadow(RoundedCornerShape(16.dp), 6.dp).size(56.dp).clip(RoundedCornerShape(16.dp)).background(Color.White),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Lock, null, tint = Ink700, modifier = Modifier.size(28.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(localizedText("संपर्क नंबर रिश्ता मंज़ूर होने के बाद दिखेगा।"), Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink900)
                        }
                        listOf(
                            "\"पसंद भेजें\" दबाइए।",
                            "सामने वाला \"मंज़ूर करें\" दबाएगा।",
                            "नंबर और WhatsApp खुल जाएँगे।",
                        ).forEachIndexed { index, step ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(30.dp).clip(CircleShape).background(Kumkum600), contentAlignment = Alignment.Center) {
                                    Text("${index + 1}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(localizedText(step), fontSize = 16.sp, color = Ink800)
                            }
                        }
                    }
                }
            }
            // 5. Info sections
            item(key = "personal") {
                InfoSection(
                    localizedText("व्यक्तिगत"), Icons.Default.Person, listOf(SbNeel500, SbNeel400),
                    listOf(localizedText("कद") to profile.height, localizedText("गोत्र") to profile.gotra),
                )
            }
            item(key = "work") {
                InfoSection(
                    localizedText("पढ़ाई और काम"), Icons.Default.Work, listOf(Gold500, Gold300),
                    listOf(localizedText("पढ़ाई") to profile.education, localizedText("काम / पद") to profile.profession, localizedText("अभी का शहर") to profile.city),
                )
            }
            item(key = "samaj") {
                InfoSection(
                    localizedText("समाज और पता"), Icons.Default.LocationOn, listOf(SbNeel700, SbNeel500),
                    listOf(
                        localizedText("गोत्र") to profile.gotra,
                        localizedText("ज़िला") to profile.district,
                        localizedText("अभी का शहर") to profile.city,
                        localizedText("समाज") to "धोबी (रजक)",
                    ),
                )
            }
            if (profile.about.isNotBlank()) {
                item(key = "about") {
                    HeritageCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), contentPadding = 16.dp) {
                        MbSectionIconHeader(localizedText("अपने बारे में"), Icons.Default.Description, listOf(Kumkum700, RoseBrand))
                        Spacer(Modifier.height(10.dp))
                        Text(profile.about, fontSize = 16.sp, lineHeight = 26.sp, color = Ink800)
                    }
                }
            }
            // 6. Inline action card
            item(key = "actions") {
                HeritageCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), contentPadding = 16.dp) {
                    if (isInterestSent) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Gold50)
                                .border(1.dp, Gold200, RoundedCornerShape(12.dp))
                                .padding(14.dp),
                        ) {
                            Text(localizedText("आपने पसंद भेज दी है। जवाब का इंतज़ार है।"), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink900)
                        }
                    } else {
                        PrimaryButton("❤ " + localizedText("पसंद भेजें"), { showConfirm = true }, Modifier.fillMaxWidth().heightIn(min = 56.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            localizedText("सामने वाले को आपकी पसंद भेजी जाएगी। संपर्क नंबर तभी दिखेगा जब दोनों तरफ़ से हाँ हो।"),
                            Modifier.fillMaxWidth(),
                            fontSize = 14.sp,
                            color = Ink700,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    MbEmAct(
                        if (shortlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        localizedText(if (shortlisted) "सहेजा गया" else "सहेजें"),
                        onToggleShortlist,
                        Modifier.fillMaxWidth(),
                        iconTint = if (shortlisted) RoseBrand else Ink800,
                    )
                }
            }
            // 7. Privacy note
            item(key = "privacy") {
                Text(
                    "🛡 " + localizedText("आपकी गोपनीयता सुरक्षित है: यह बायोडाटा किसी को न दिखाएँ और स्क्रीनशॉट न लें।"),
                    Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Ink50.copy(alpha = .7f))
                        .border(1.dp, Ink100, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    fontSize = 14.sp,
                    color = Ink700,
                )
            }
        }
        // 9. Sticky bottom bar
        val barShape = RoundedCornerShape(16.dp)
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                .fillMaxWidth()
                .glowShadow(Kumkum500, barShape, elevation = 10.dp, spotAlpha = .3f, ambientAlpha = .15f)
                .clip(barShape)
                .background(Cream.copy(alpha = .95f))
                .border(1.dp, Sandal, barShape)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MbHeartPill(shortlisted, onToggleShortlist, compact = true)
            GoldButton(
                if (isInterestSent) "पसंद भेज दी गई ✓" else "❤ " + localizedText("पसंद भेजें"),
                { showConfirm = true },
                Modifier.weight(1f).heightIn(min = 48.dp),
                enabled = !isInterestSent,
            )
        }
    }
    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            containerColor = Color.White,
            shape = CardShape,
            title = { Text("रिश्ते की पसंद भेजें?", fontWeight = FontWeight.Bold, color = Ink900) },
            text = { Text(profile.name + " के परिवार को आपकी रुचि की सूचना मिलेगी। संपर्क जानकारी अभी निजी रहेगी।", color = Ink700) },
            confirmButton = {
                PrimaryButton("हाँ, भेजें", {
                    if (!liveMode) demoInterestSent = true
                    onSendInterest()
                    showConfirm = false
                }, small = true)
            },
            dismissButton = { GhostButton("अभी नहीं", { showConfirm = false }, small = true) },
        )
    }
}

@Composable
private fun MbInkBadge(text: String) {
    Text(
        text,
        Modifier.clip(CircleShape).background(Ink50).border(1.dp, Ink200, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = Ink700,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun InfoSection(title: String, icon: ImageVector, gradient: List<Color>, rows: List<Pair<String, String>>) {
    val visible = rows.filter { it.second.isNotBlank() }
    if (visible.isEmpty()) return
    HeritageCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), contentPadding = 16.dp) {
        MbSectionIconHeader(title, icon, gradient)
        Spacer(Modifier.height(6.dp))
        visible.forEachIndexed { index, row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                Text(row.first, Modifier.weight(1f), fontSize = 14.sp, color = Ink700)
                Text(row.second, Modifier.weight(1.2f), fontSize = 14.sp, color = Ink900, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
            }
            if (index < visible.lastIndex) HorizontalDivider(color = Ink50)
        }
    }
}

@Composable
private fun MbSectionIconHeader(title: String, icon: ImageVector, gradient: List<Color>) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(gradient, start = Offset.Zero, end = mbDiagonalEnd)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink900)
    }
}

/** `.em-act` labelled action tile. */
@Composable
private fun MbEmAct(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, iconTint: Color = Ink800) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(Color.White)
            .border(2.dp, Sandal, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = iconTint, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink800)
    }
}

@Composable
private fun MbProgressBar(percent: Int, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Ink100)) {
        Box(
            Modifier
                .fillMaxWidth(percent.coerceIn(0, 100) / 100f)
                .height(8.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(Kumkum500, Gold400))),
        )
    }
}

/** `.bd-lock`: 135deg stripes. */
private fun Modifier.mbLockStripes(): Modifier = drawBehind {
    val step = 20.dp.toPx() * .7071f
    drawRect(
        Brush.linearGradient(
            0f to SbPaper, .5f to SbPaper, .5f to Sandal, 1f to Sandal,
            start = Offset.Zero,
            end = Offset(step, step),
            tileMode = TileMode.Repeated,
        ),
    )
}

// ---------------------------------------------------------------------------
// MY BIODATA (website biodata/mine)
// ---------------------------------------------------------------------------

@Composable
fun MyBiodataScreen(profiles: List<BiodataProfile>, onProfile: (Int) -> Unit, onCreate: (() -> Unit)? = null) {
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "head") {
            MbHeadRow(localizedText("मेरे बायोडाटा"), localizedText("अपना या परिवार के किसी सदस्य का बायोडाटा यहाँ संभालिए।")) {
                if (onCreate != null) GoldButton(localizedText("+ नया बायोडाटा बनाएँ"), onCreate, small = true)
            }
        }
        if (profiles.isEmpty()) {
            item(key = "empty") {
                MbEmptyState(
                    localizedText("अभी कोई बायोडाटा नहीं है"),
                    localizedText("अपना या परिवार के किसी सदस्य का बायोडाटा बनाइए।"),
                    illustration = { s -> drawRings(s) },
                ) {
                    if (onCreate != null) {
                        Spacer(Modifier.height(18.dp))
                        GoldButton(localizedText("बायोडाटा बनाएँ"), onCreate, Modifier.heightIn(min = 48.dp))
                    }
                }
            }
        }
        items(profiles, key = BiodataProfile::id) { profile ->
            MbMyBiodataCard(profile) { onProfile(profile.id) }
        }
    }
}

@Composable
private fun MbMyBiodataCard(profile: BiodataProfile, onOpen: () -> Unit) {
    val pct = mbCompletenessOf(profile)
    HeritageCard(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        // Status timeline
        val position = when (profile.status) {
            "draft" -> 0
            "pending", "rejected" -> 1
            else -> 2
        }
        Row(
            Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Ink50, Gold50)))
                .mbPaisleyLight()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            val steps = listOf(
                Triple("ड्राफ़्ट", Icons.Default.Edit, 0),
                Triple("जाँच में", Icons.Default.Schedule, 1),
                Triple("मंज़ूर", Icons.Default.Check, 2),
            )
            steps.forEachIndexed { i, (label, icon, idx) ->
                val rejected = profile.status == "rejected" && idx == 1
                val done = idx < position || (idx == 2 && position == 2)
                val current = idx == position && position < 2
                val (bg, tint, ring) = when {
                    rejected -> Triple(SbRose500, Color.White, Rose200)
                    done -> Triple(SbEmerald500, Color.White, Emerald200)
                    current -> Triple(Kumkum600, Color.White, Kumkum100)
                    else -> Triple(Color.White, Ink500, Ink100)
                }
                Column(Modifier.width(72.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(32.dp).clip(CircleShape).background(bg).border(2.dp, ring, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(if (rejected) Icons.Default.Close else icon, null, tint = tint, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(localizedText(if (rejected) "नामंज़ूर" else label), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink800, textAlign = TextAlign.Center, maxLines = 1)
                }
                if (i < steps.lastIndex) {
                    Box(
                        Modifier
                            .weight(1f)
                            .padding(top = 15.dp)
                            .height(2.dp)
                            .background(if (idx < position) SbEmerald400 else Ink100),
                    )
                }
            }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                val shape = RoundedCornerShape(16.dp)
                Box(
                    Modifier.size(96.dp, 112.dp).clip(shape).background(mbDiagonal(Gold500, Kumkum600)).border(1.dp, Ink100, shape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(profile.initial.ifBlank { profile.name.take(1) }, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(profile.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink900, fontFamily = DisplayFontFamily)
                        val (label, tone) = when (profile.status) {
                            "approved" -> "मंज़ूर" to BadgeTone.Ok
                            "pending" -> "जाँच में" to BadgeTone.Warn
                            "draft" -> "ड्राफ़्ट" to BadgeTone.Ink
                            "rejected" -> "नामंज़ूर" to BadgeTone.Bad
                            "paused" -> "रुका हुआ" to BadgeTone.Ink
                            "married" -> "रिश्ता हो गया" to BadgeTone.Ok
                            else -> profile.status to BadgeTone.Ink
                        }
                        StatusPill(localizedText(label), tone)
                        if (profile.verified) StatusPill(localizedText("जाँचा हुआ"), BadgeTone.Ok, icon = Icons.Default.Check)
                    }
                    Text("${profile.age} साल · ${profile.gender} · ${profile.city}", fontSize = 14.sp, color = Ink600)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MbRing(
                            pct,
                            48.dp,
                            when {
                                pct >= 80 -> SbEmerald500
                                pct >= 50 -> Gold500
                                else -> Kumkum400
                            },
                            textSize = 12.sp,
                        )
                        Column(Modifier.weight(1f)) {
                            Text(localizedText("बायोडाटा कितना भरा है"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink700)
                            if (pct < 100) {
                                Text(localizedText("फ़ोटो, अपने बारे में और परिवार की जानकारी जोड़कर बढ़ाइए"), fontSize = 12.sp, lineHeight = 16.sp, color = Ink600)
                            }
                        }
                    }
                }
            }
            if (profile.status == "pending") {
                Text(
                    "⏳ " + localizedText("एडमिन की मंज़ूरी का इंतज़ार है।"),
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Gold50)
                        .border(1.dp, Gold200, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    fontSize = 14.sp,
                    color = Gold600,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GhostButton(localizedText("देखें"), onOpen, small = true)
            }
        }
    }
}

private fun DrawScope.drawRings(s: Float) {
    drawCircle(Gold500, 20 * s, Offset(48 * s, 68 * s), style = Stroke(5 * s))
    drawCircle(Kumkum500, 20 * s, Offset(72 * s, 68 * s), style = Stroke(5 * s))
    drawLine(RoseBrand, Offset(60 * s, 22 * s), Offset(60 * s, 38 * s), 4 * s, StrokeCap.Round)
    drawLine(RoseBrand, Offset(52 * s, 30 * s), Offset(68 * s, 30 * s), 4 * s, StrokeCap.Round)
}

@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.ysdigi.samajbook

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.*

// ---------------------------------------------------------------------------
// SEARCH (website search/index)
// ---------------------------------------------------------------------------

private val ageRanges: List<Pair<Int, Int?>> = listOf(18 to 22, 22 to 26, 26 to 30, 30 to 35, 35 to null)
private val ageLabels = listOf("18 से 22", "22 से 26", "26 से 30", "30 से 35", "35 से ऊपर")

@Composable
fun SearchScreen(
    profiles: List<BiodataProfile>,
    shortlistedIds: Set<Int>,
    onToggleShortlist: (Int) -> Unit,
    onProfile: (Int) -> Unit,
    onShortlistPage: (() -> Unit)? = null,
    onInterestsPage: (() -> Unit)? = null,
) {
    var gender by rememberSaveable { mutableStateOf("लड़की") }
    var query by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("सभी शहर") }
    var verifiedOnly by rememberSaveable { mutableStateOf(false) }
    var photoOnly by rememberSaveable { mutableStateOf(false) }
    var ageIndex by rememberSaveable { mutableIntStateOf(-1) }
    var district by rememberSaveable { mutableStateOf("सभी ज़िले") }
    var education by rememberSaveable { mutableStateOf("") }
    var profession by rememberSaveable { mutableStateOf("") }
    var showMoreFilters by rememberSaveable { mutableStateOf(false) }
    var sortIndex by rememberSaveable { mutableIntStateOf(0) }
    var sortOpen by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val cities = listOf("सभी शहर") + profiles.map(BiodataProfile::city).filter(String::isNotBlank).distinct().sorted()
    val districts = listOf("सभी ज़िले") + profiles.map(BiodataProfile::district).filter(String::isNotBlank).distinct().sorted()
    val educations = profiles.map(BiodataProfile::education).filter(String::isNotBlank).distinct().sorted()
    val professions = profiles.map(BiodataProfile::profession).filter(String::isNotBlank).distinct().sorted()
    val sortLabels = listOf("नए पहले", "उम्र: कम से ज़्यादा", "उम्र: ज़्यादा से कम")
    val unsorted = profiles.filter {
        val range = ageRanges.getOrNull(ageIndex)
        it.gender == gender &&
            (!verifiedOnly || it.verified) &&
            (!photoOnly || it.primaryPhotoPath.isNotBlank()) &&
            (query.isBlank() || it.name.contains(query, ignoreCase = true) || it.city.contains(query, ignoreCase = true)) &&
            (city == "सभी शहर" || it.city == city) &&
            (district == "सभी ज़िले" || it.district == district) &&
            (education.isBlank() || it.education == education) &&
            (profession.isBlank() || it.profession == profession) &&
            (range == null || (it.age >= range.first && (range.second == null || it.age <= range.second!!)))
    }
    val filtered = when (sortIndex) {
        1 -> unsorted.sortedBy(BiodataProfile::age)
        2 -> unsorted.sortedByDescending(BiodataProfile::age)
        else -> unsorted
    }
    fun clearAll() {
        query = ""; city = "सभी शहर"; verifiedOnly = false; photoOnly = false
        ageIndex = -1; district = "सभी ज़िले"; education = ""; profession = ""
    }

    val applied = buildList<Pair<String, () -> Unit>> {
        if (query.isNotBlank()) add("\"$query\"" to { query = "" })
        if (verifiedOnly) add("जाँचे हुए" to { verifiedOnly = false })
        if (photoOnly) add("फ़ोटो वाले" to { photoOnly = false })
        if (ageIndex >= 0) add(ageLabels[ageIndex] to { ageIndex = -1 })
        if (district != "सभी ज़िले") add(district to { district = "सभी ज़िले" })
        if (city != "सभी शहर") add(city to { city = "सभी शहर" })
        if (education.isNotBlank()) add(education to { education = "" })
        if (profession.isNotBlank()) add(profession to { profession = "" })
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Cream)) {
        val columns = (maxWidth / 170.dp).toInt().coerceIn(1, 4)
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "head") {
                Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
                    MbHeadRow("रिश्ते खोजें", "अपने समाज के जाँचे हुए बायोडाटा देखिए।") {
                        if (onShortlistPage != null) {
                            GhostButton(localizedText("सहेजे हुए"), onShortlistPage, icon = Icons.Default.Favorite, small = true)
                        }
                        if (onInterestsPage != null) {
                            GhostButton("रिश्ते की पसंद", onInterestsPage, small = true)
                        }
                    }
                }
            }
            stickyHeader(key = "switch") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Cream.copy(alpha = .95f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MbEmSwitch(localizedText("दुल्हन चाहिए (लड़की)"), gender == "लड़की", { gender = "लड़की" }, Modifier.weight(1f))
                    MbEmSwitch(localizedText("दूल्हा चाहिए (लड़का)"), gender == "लड़का", { gender = "लड़का" }, Modifier.weight(1f))
                }
            }
            item(key = "search") {
                Row(
                    Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .smallShadow(CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, Ink200, CircleShape)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Search, null, tint = Ink500, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) Text(localizedText("नाम या गाँव लिखें"), color = Ink300, fontSize = 16.sp, maxLines = 1)
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = TextStyle(fontSize = 16.sp, color = Ink900),
                                cursorBrush = SolidColor(Kumkum600),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    PrimaryButton(localizedText("खोजें"), { focusManager.clearFocus() })
                }
            }
            item(key = "pills") {
                FlowRow(
                    Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MbEmPill(localizedText("जाँचे हुए"), verifiedOnly, { verifiedOnly = !verifiedOnly })
                    MbEmPill(localizedText("फ़ोटो वाले"), photoOnly, { photoOnly = !photoOnly })
                }
            }
            item(key = "quick") {
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MbQuickFilter(
                            "🎂", localizedText("उम्र"), ageLabels.getOrNull(ageIndex)?.let { localizedText(it) },
                            localizedText("कितनी उम्र चाहिए?"),
                            listOf(localizedText("कोई भी उम्र")) + ageLabels.map { localizedText(it) },
                            { ageIndex = it - 1 },
                            Modifier.weight(1f),
                        )
                        MbQuickFilter(
                            "📍", localizedText("ज़िला"), district.takeIf { it != "सभी ज़िले" },
                            localizedText("कौन से ज़िले का रिश्ता?"),
                            districts.map { if (it == "सभी ज़िले") localizedText(it) else it },
                            { district = districts[it] },
                            Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MbQuickFilter(
                            "🎓", localizedText("पढ़ाई"), education.ifBlank { null },
                            localizedText("कितनी पढ़ाई?"),
                            listOf(localizedText("कोई भी")) + educations,
                            { education = if (it == 0) "" else educations[it - 1] },
                            Modifier.weight(1f),
                        )
                        MbQuickFilter(
                            "💼", localizedText("नौकरी"), profession.ifBlank { null },
                            localizedText("कौन सा काम?"),
                            listOf(localizedText("कोई भी")) + professions,
                            { profession = if (it == 0) "" else professions[it - 1] },
                            Modifier.weight(1f),
                        )
                    }
                    GhostButton(
                        localizedText("और फ़िल्टर") + if (showMoreFilters) " ▴" else " ▾",
                        { showMoreFilters = !showMoreFilters },
                        Modifier.fillMaxWidth(),
                        small = true,
                    )
                    if (showMoreFilters) {
                        MbQuickFilter(
                            "🏙", localizedText("शहर"), city.takeIf { it != "सभी शहर" },
                            localizedText("अभी किस शहर में रहते हैं"),
                            cities.map { if (it == "सभी शहर") localizedText(it) else it },
                            { city = cities[it] },
                            Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            item(key = "count") {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("${filtered.size} " + localizedText("रिश्ते मिले"), Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink900)
                        Box {
                            Row(
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(CircleShape)
                                    .clickable { sortOpen = true }
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(localizedText("क्रम:") + " " + localizedText(sortLabels[sortIndex]) + " ▾", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink800, maxLines = 1)
                            }
                            DropdownMenu(
                                expanded = sortOpen,
                                onDismissRequest = { sortOpen = false },
                                shape = CardShape,
                                containerColor = Color.White,
                                border = BorderStroke(1.dp, Ink100),
                            ) {
                                sortLabels.forEachIndexed { index, label ->
                                    DropdownMenuItem(
                                        text = { Text(localizedText(label), fontSize = 16.sp, color = Ink800) },
                                        onClick = {
                                            sortIndex = index
                                            sortOpen = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                    Text(localizedText("मेल (%) देखने के लिए अपना मंज़ूर बायोडाटा बनाइए"), fontSize = 14.sp, color = Ink700)
                }
            }
            if (applied.isNotEmpty()) {
                item(key = "applied") {
                    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(localizedText("आपने ये फ़िल्टर लगाए हैं (हटाने के लिए ✕ दबाइए):"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink700)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            applied.forEach { (label, clear) -> MbEmChip(localizedText(label), clear) }
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, Kumkum300, CircleShape)
                                .clickable { clearAll() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("✕ " + localizedText("सब फ़िल्टर हटाएँ"), color = Kumkum700, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            if (filtered.isEmpty()) {
                item(key = "empty") {
                    MbEmptyState(
                        title = localizedText("कोई रिश्ता नहीं मिला"),
                        body = localizedText("फ़िल्टर कम करके देखें। नए बायोडाटा रोज़ जुड़ते हैं।"),
                        modifier = Modifier.padding(horizontal = 16.dp),
                        illustration = { s -> drawMagnifier(s) },
                    ) {
                        Spacer(Modifier.height(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                "उम्र की सीमा बड़ी रखिए",
                                "सिर्फ़ ज़िला चुनिए, गाँव या इलाक़ा नहीं",
                                "\"सिर्फ़ जाँचे हुए\" या \"फ़ोटो वाले\" बंद कीजिए",
                            ).forEach { tip -> Text("✨ " + localizedText(tip), fontSize = 15.sp, color = Ink800) }
                        }
                        Spacer(Modifier.height(18.dp))
                        PrimaryButton(localizedText("सब फ़िल्टर हटाएँ"), { clearAll() }, Modifier.heightIn(min = 48.dp))
                    }
                }
            }
            items(filtered.chunked(columns), key = { row -> "row-" + row.first().id }) { row ->
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { profile ->
                        Box(Modifier.weight(1f)) {
                            BiodataCard(profile, profile.id in shortlistedIds, { onToggleShortlist(profile.id) }, { onProfile(profile.id) })
                        }
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun MbEmSwitch(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier
            .then(if (selected) Modifier.glowShadow(Kumkum500, shape, elevation = 6.dp, spotAlpha = .3f) else Modifier)
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(if (selected) Kumkum600 else Color.White)
            .border(2.dp, if (selected) Kumkum600 else Sandal, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (selected) Color.White else Ink800, fontSize = 17.sp, lineHeight = 21.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun MbQuickFilter(
    emoji: String,
    label: String,
    value: String?,
    title: String,
    options: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
) {
    var open by remember { mutableStateOf(false) }
    val active = value != null || open
    val shape = RoundedCornerShape(16.dp)
    Box(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(shape)
                .background(if (active) Kumkum50 else Color.White)
                .border(2.dp, if (active) Kumkum600 else Sandal, shape)
                .clickable { open = true }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "$emoji $label" + (value?.let { ": $it" } ?: "") + " ▾",
                color = if (active) Kumkum800 else Ink800,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = CardShape,
            containerColor = Color.White,
            border = BorderStroke(1.dp, Ink100),
        ) {
            Text(title, Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink900)
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 16.sp, color = Ink800) },
                    onClick = {
                        onSelect(index)
                        open = false
                    },
                )
            }
        }
    }
}

@Composable
private fun MbEmChip(label: String, onClear: () -> Unit) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(Gold100)
            .border(1.dp, Gold300, CircleShape)
            .padding(start = 16.dp, end = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink900, maxLines = 1)
        Box(
            Modifier.minimumInteractiveComponentSize().size(32.dp).clip(CircleShape).background(Color.White).clickable(onClick = onClear),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Close, localizedText("हटाएँ"), tint = Kumkum700, modifier = Modifier.size(16.dp))
        }
    }
}

/** `.em-pill`: one-tap filter pill (2dp sandal border, kumkum fill when on, no glow). */
@Composable
private fun MbEmPill(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(if (selected) Kumkum600 else Color.White)
            .border(2.dp, if (selected) Kumkum600 else Sandal, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (selected) Color.White else Ink800, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

private fun DrawScope.drawMagnifier(s: Float) {
    drawLine(Gold500, Offset(72 * s, 72 * s), Offset(96 * s, 96 * s), 8 * s, StrokeCap.Round)
    drawCircle(SbRingTrack, 26 * s, Offset(52 * s, 52 * s))
    drawCircle(Kumkum400, 26 * s, Offset(52 * s, 52 * s), style = Stroke(4 * s))
    drawCircle(Kumkum700, 2.5f * s, Offset(44 * s, 48 * s))
    drawCircle(Kumkum700, 2.5f * s, Offset(60 * s, 48 * s))
    drawArc(Kumkum700, 200f, 140f, false, Offset(44 * s, 58 * s), Size(16 * s, 16 * s), style = Stroke(2.5f * s, cap = StrokeCap.Round))
}

// ---------------------------------------------------------------------------
// BIODATA CARD (website biodata/partials/card)
// ---------------------------------------------------------------------------

@Composable
fun BiodataCard(
    profile: BiodataProfile,
    shortlisted: Boolean,
    onShortlist: () -> Unit,
    onClick: () -> Unit,
    match: Int? = null,
    interestStatus: String? = null,
) {
    HeritageCard(Modifier.fillMaxWidth()) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 5f)
                .background(Ink50)
                .clickable(onClick = onClick),
        ) {
            val compact = maxWidth < 240.dp
            Box(Modifier.fillMaxSize().background(cardGradient(profile.id)).mbPaisley(vignette = false))
            Text(
                initialsOf(profile.name).ifBlank { profile.initial },
                Modifier.align(Alignment.Center).padding(bottom = 30.dp),
                color = Color.White.copy(alpha = .9f),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(6.dp)
                    .border(1.dp, Gold300.copy(alpha = .75f), RoundedCornerShape(12.dp)),
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(.5f)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Ink950.copy(alpha = .30f), Ink950.copy(alpha = .85f)))),
            )
            if (profile.verified && !compact) {
                StatusPill(
                    localizedText("जाँचा हुआ"),
                    Modifier.align(Alignment.TopStart).padding(12.dp).softShadow(CircleShape, 3.dp),
                    background = Color.White.copy(alpha = .95f),
                    foreground = Tulsi600,
                    ring = Emerald200,
                    icon = Icons.Default.Check,
                )
            }
            MbHeartPill(shortlisted, onShortlist, Modifier.align(Alignment.TopEnd).padding(10.dp), compact = compact)
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = 12.dp, end = if (match != null) 72.dp else 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (profile.photoMode == "blur") {
                    Text(
                        "🔒 " + localizedText("फ़ोटो बंद है"),
                        Modifier.clip(CircleShape).background(Color.Black.copy(alpha = .55f)).padding(horizontal = 10.dp, vertical = 3.dp),
                        color = Color.White,
                        fontSize = 13.sp,
                    )
                }
                if (profile.verified && compact) {
                    StatusPill(localizedText("जाँचा हुआ"), background = Color.White.copy(alpha = .95f), foreground = Tulsi600, ring = Emerald200, icon = Icons.Default.Check)
                }
                Text(
                    "${mbFirstNameOf(profile.name)}, ${profile.age} " + localizedText("वर्ष"),
                    color = Color.White,
                    fontSize = if (compact) 18.sp else 20.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DisplayFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    listOf(profile.city, profile.district).filter(String::isNotBlank).joinToString(", "),
                    color = Color.White.copy(alpha = .9f),
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (match != null) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .softShadow(CircleShape, 10.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = .95f))
                        .padding(3.dp),
                ) {
                    MbRing(match, 56.dp, matchColor(match), label = localizedText("मेल"), textSize = 13.sp)
                }
            }
        }
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                MbFact("📏", "कद:", profile.height)
                MbFact("🎓", "पढ़ाई:", profile.education)
                MbFact("💼", "काम:", profile.profession)
                MbFact("📍", "शहर:", profile.city)
            }
            when (interestStatus) {
                "accepted" -> {
                    StatusPill(localizedText("रिश्ता मंज़ूर हुआ ✅"), BadgeTone.Ok)
                    PrimaryButton(localizedText("नंबर देखें"), onClick, Modifier.fillMaxWidth())
                }
                "sent" -> StatusPill(localizedText("आपने पसंद भेजी है"), BadgeTone.Warn)
                "received" -> {
                    StatusPill(localizedText("इन्होंने आपको पसंद भेजी है"), BadgeTone.Warn)
                    PrimaryButton(localizedText("जवाब दें"), onClick, Modifier.fillMaxWidth())
                }
                "rejected" -> StatusPill(localizedText("इस बार संयोग नहीं बैठा"), BadgeTone.Bad)
                else -> PrimaryButton(localizedText("बायोडाटा देखें"), onClick, Modifier.fillMaxWidth().heightIn(min = 48.dp))
            }
        }
    }
}

private fun matchColor(percent: Int): Color = when {
    percent >= 70 -> Tulsi
    percent >= 45 -> Gold500
    else -> Kumkum500
}

@Composable
private fun MbFact(emoji: String, label: String, value: String) {
    if (value.isBlank()) return
    Row(verticalAlignment = Alignment.Top) {
        Text(emoji, Modifier.width(22.dp), fontSize = 14.sp)
        Text(localizedText(label) + " ", color = Ink700, fontSize = 15.sp, maxLines = 1)
        Text(value, color = Ink800, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private fun initialsOf(name: String): String =
    name.trim().split(Regex("\\s+")).filter(String::isNotBlank).take(2).joinToString("") { it.take(1) }

private fun cardGradient(id: Int): Brush = when (Math.floorMod(id, 4)) {
    0 -> mbDiagonal(Kumkum700, Kumkum500)
    1 -> mbDiagonal(Gold500, Kumkum600)
    2 -> mbDiagonal(SbNeel700, SbNeel500)
    else -> mbDiagonal(Tulsi, Gold500)
}

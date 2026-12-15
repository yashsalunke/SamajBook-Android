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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.*

// ---------------------------------------------------------------------------
// PROFILE (website profile/show)
// ---------------------------------------------------------------------------

/** Moves content up by [amount] and also removes that space from the layout (overlapping a cover). */
private fun Modifier.pullUp(amount: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val shift = amount.roundToPx()
    layout(placeable.width, (placeable.height - shift).coerceAtLeast(0)) {
        placeable.place(0, -shift)
    }
}

private data class MbMenuItem(val icon: ImageVector, val label: String, val hint: String, val onClick: () -> Unit)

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
    myProfiles: List<BiodataProfile>? = null,
    onNotifications: (() -> Unit)? = null,
    onEditProfile: (() -> Unit)? = null,
    onChangePassword: (() -> Unit)? = null,
    onNotificationSettings: (() -> Unit)? = null,
    onAccountStatus: (() -> Unit)? = null,
    onDeleteAccount: (suspend (String) -> Unit)? = null,
    onAccountDeleted: () -> Unit = {},
) {
    val pending = user.status == "pending"
    val completeness: Int? = myProfiles?.takeIf { it.isNotEmpty() }?.maxOf { mbCompletenessOf(it) }
    val location = listOf(user.city, user.district).filter(String::isNotBlank).joinToString(", ")
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "identity") {
            HeritageCard(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().height(128.dp).gradientHero())
                Column(
                    Modifier
                        .pullUp(48.dp)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 20.dp),
                ) {
                    Box(
                        Modifier.softShadow(CircleShape, 6.dp).size(100.dp).clip(CircleShape).background(Color.White).padding(2.dp),
                    ) {
                        ProfileAvatar(user.name.take(1), Kumkum600, Modifier.fillMaxSize())
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(user.name, fontSize = 24.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, color = Ink900, fontFamily = DisplayFontFamily)
                    if (location.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, tint = Gold500, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(location, fontSize = 14.sp, color = Ink600)
                        }
                    }
                    FlowRow(
                        Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (user.phone.isNotBlank()) StatusPill(user.phone, BadgeTone.Ink)
                        if (pending) StatusPill(localizedText("मंज़ूरी बाकी"), BadgeTone.Warn)
                        else StatusPill(localizedText("मंज़ूर सदस्य"), BadgeTone.Ok, icon = Icons.Default.Check)
                        if (user.isStaff) StatusPill(user.roleLabel, BadgeTone.Ink)
                    }
                    if (!pending && completeness != null) {
                        Spacer(Modifier.height(14.dp))
                        val shape = RoundedCornerShape(16.dp)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(Gold50.copy(alpha = .7f))
                                .border(1.dp, Gold200.copy(alpha = .7f), shape)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MbRing(completeness, 72.dp, Gold500, track = Sandal, strokeFraction = 8f / 72f, textSize = 13.6.sp, innerDisc = Color.White)
                            Column(Modifier.weight(1f)) {
                                Text(localizedText("बायोडाटा कितना पूरा है"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink900)
                                if (completeness < 100) {
                                    Text(localizedText("पूरा बायोडाटा = ज़्यादा अच्छे रिश्ते।"), fontSize = 14.sp, color = Ink700)
                                    Box(
                                        Modifier.heightIn(min = 48.dp).clickable(onClick = onBiodata),
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        Text(
                                            localizedText("पूरा करें"),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Kumkum700,
                                            textDecoration = TextDecoration.Underline,
                                        )
                                    }
                                } else {
                                    Text(localizedText("आपकी प्रोफ़ाइल तैयार है।"), fontSize = 14.sp, color = Ink700)
                                }
                            }
                        }
                    }
                    if (onEditProfile != null) {
                        Spacer(Modifier.height(14.dp))
                        PrimaryButton("प्रोफ़ाइल बदलें", onEditProfile, Modifier.fillMaxWidth())
                    }
                }
            }
        }
        if (pending) {
            item(key = "account-status") {
                HeritageCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().mbPaisleyLight().padding(16.dp)) {
                        Text(localizedText("अकाउंट की स्थिति"), fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, color = Ink900, fontFamily = DisplayFontFamily)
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
                            GhostButton("स्थिति देखें", onAccountStatus)
                        }
                    }
                }
            }
        }
        if (!pending && myProfiles != null) {
            item(key = "my-biodata") {
                HeritageCard(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(localizedText("मेरे बायोडाटा"), Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink900, fontFamily = DisplayFontFamily)
                        if (myProfiles.isNotEmpty()) GoldButton(localizedText("+ नया बायोडाटा"), onBiodata, small = true)
                    }
                    Spacer(Modifier.height(10.dp))
                    if (myProfiles.isEmpty()) {
                        val shape = RoundedCornerShape(16.dp)
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(Gold50)
                                .border(1.dp, Gold200, shape)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(Modifier.size(56.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, null, tint = Gold600, modifier = Modifier.size(30.dp))
                            }
                            Text(localizedText("अभी कोई बायोडाटा नहीं है"), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink900, textAlign = TextAlign.Center)
                            Text(localizedText("अपना या परिवार के किसी सदस्य का बायोडाटा बनाइए।"), fontSize = 14.sp, color = Ink700, textAlign = TextAlign.Center)
                            GoldButton(localizedText("बायोडाटा बनाएँ"), onBiodata, Modifier.heightIn(min = 48.dp))
                        }
                    } else {
                        myProfiles.forEachIndexed { index, profile ->
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onBiodata).padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ProfileAvatar(profile.initial.ifBlank { profile.name.take(1) }, Kumkum600, Modifier.size(40.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(profile.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink900, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${mbCompletenessOf(profile)}% " + localizedText("बायोडाटा कितना भरा है"), fontSize = 13.sp, color = Ink700, maxLines = 1)
                                }
                                mbBiodataStatusLabel(profile.status)?.let { StatusPill(localizedText(it), BadgeTone.Warn) }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Ink300, modifier = Modifier.size(20.dp))
                            }
                            if (index < myProfiles.lastIndex) HorizontalDivider(color = Ink50)
                        }
                    }
                }
            }
        }
        if (!pending) item(key = "stats") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileStat("3", "पोस्ट", Ink50, Ink800, Modifier.weight(1f))
                ProfileStat("1", "बायोडाटा", Gold50, Gold600, Modifier.weight(1f))
                ProfileStat("2", "भेजी पसंद", Rose50, RoseBrand, Modifier.weight(1f))
                ProfileStat("1", localizedText("मंज़ूर रिश्ते"), Emerald50, SbEmerald600, Modifier.weight(1f))
            }
        }
        if (!pending) item(key = "menu-work") {
            ProfileMenu(
                "मेरा काम",
                listOfNotNull(
                    MbMenuItem(Icons.Default.Person, "मेरा बायोडाटा", "अपना और परिवार का बायोडाटा", onBiodata),
                    MbMenuItem(Icons.Default.Favorite, "मेरे रिश्ते", "भेजी हुई, आई हुई और मंज़ूर पसंद", onInterests),
                    MbMenuItem(Icons.Default.Star, "पसंद की सूची", "सेव किए हुए बायोडाटा", onShortlist),
                    MbMenuItem(Icons.Default.CalendarMonth, "कार्यक्रम", "नाम लिखवाएँ और जुड़ें", onEvents),
                    onNotifications?.let { MbMenuItem(Icons.Default.Mail, "सूचनाएँ", "नई खबरें और जवाब", it) },
                ),
            )
        }
        val accountItems = listOfNotNull(
            onEditProfile?.let { MbMenuItem(Icons.Default.Edit, "प्रोफ़ाइल बदलें", "नाम, ईमेल, जगह", it) },
            onChangePassword?.let { MbMenuItem(Icons.Default.Lock, "पासवर्ड बदलें", "प्रोफ़ाइल बदलें पेज में नीचे", it) },
            onNotificationSettings?.let { MbMenuItem(Icons.Default.Settings, "सूचना सेटिंग", "कौन सी सूचना चाहिए", it) },
        )
        if (!pending && accountItems.isNotEmpty()) item(key = "menu-account") {
            ProfileMenu("अकाउंट", accountItems)
        }
        if (!pending) item(key = "menu-help") {
            ProfileMenu(
                "मदद और गोपनीयता",
                listOf(
                    MbMenuItem(Icons.Default.Shield, "गोपनीयता नीति", "आपकी जानकारी कैसे सुरक्षित है") { onPage("privacy") },
                    MbMenuItem(Icons.Default.Description, "नियम और शर्तें", "समाज के नियम") { onPage("terms") },
                    MbMenuItem(Icons.AutoMirrored.Outlined.HelpOutline, "मदद चाहिए?", "अक्सर पूछे जाने वाले सवाल") { onPage("faq") },
                ),
            )
        }
        item(key = "language") {
            HeritageCard(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Text("भाषा", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink700)
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { option ->
                        if (language == option) {
                            PrimaryButton(option.nativeLabel, { onLanguageChange(option) }, small = true)
                        } else {
                            GhostButton(option.nativeLabel, { onLanguageChange(option) }, small = true)
                        }
                    }
                }
            }
        }
        item(key = "danger") {
            AccountDangerZone(onLogout, onDeleteAccount, onAccountDeleted)
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String, bgTop: Color, valueColor: Color, modifier: Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .softShadow(shape, 4.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(bgTop, Color.White)))
            .border(1.dp, Sandal, shape)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, color = valueColor, fontFamily = DisplayFontFamily)
        Text(label, color = Ink700, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ProfileMenu(title: String, items: List<MbMenuItem>) {
    HeritageCard(Modifier.fillMaxWidth()) {
        Text(localizedText(title), modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 4.dp), fontSize = 16.sp, color = Ink700, fontWeight = FontWeight.Bold)
        items.forEachIndexed { index, item ->
            Row(
                Modifier.fillMaxWidth().clickable(onClick = item.onClick).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val shape = RoundedCornerShape(12.dp)
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(shape)
                        .background(Brush.linearGradient(listOf(Ink50, Ink100), start = Offset.Zero, end = mbDiagonalEnd))
                        .border(1.dp, Ink100, shape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(item.icon, null, tint = Ink600, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(localizedText(item.label), color = Ink900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(localizedText(item.hint), color = Ink700, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Ink300, modifier = Modifier.size(20.dp))
            }
            if (index < items.lastIndex) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Ink50)
        }
        Spacer(Modifier.height(6.dp))
    }
}

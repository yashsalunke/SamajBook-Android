package com.ysdigi.samajbook

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.BrandFont
import com.ysdigi.samajbook.ui.theme.Cream
import com.ysdigi.samajbook.ui.theme.DisplayFontFamily
import com.ysdigi.samajbook.ui.theme.Emerald50
import com.ysdigi.samajbook.ui.theme.Gold100
import com.ysdigi.samajbook.ui.theme.Gold200
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold400
import com.ysdigi.samajbook.ui.theme.Gold50
import com.ysdigi.samajbook.ui.theme.Gold500
import com.ysdigi.samajbook.ui.theme.Gold600
import com.ysdigi.samajbook.ui.theme.Ink700
import com.ysdigi.samajbook.ui.theme.Ink800
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Ink950
import com.ysdigi.samajbook.ui.theme.Kumkum100
import com.ysdigi.samajbook.ui.theme.Kumkum400
import com.ysdigi.samajbook.ui.theme.Kumkum50
import com.ysdigi.samajbook.ui.theme.Kumkum500
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Kumkum800
import com.ysdigi.samajbook.ui.theme.Kumkum950
import com.ysdigi.samajbook.ui.theme.Neel100
import com.ysdigi.samajbook.ui.theme.Sandal
import com.ysdigi.samajbook.ui.theme.Tulsi
import com.ysdigi.samajbook.ui.theme.Tulsi600
import kotlinx.coroutines.delay

// Remaining LandingScreen sections (2.8 - 2.15).

// 2.8 Privacy (neel) ---------------------------------------------------------

@Composable
internal fun LandingPrivacy() {
    var unlocked by rememberSaveable { mutableStateOf(false) }
    val features = listOf(
        Triple(Icons.Default.Lock, "संपर्क तभी खुले जब आप चाहें", "फ़ोन नंबर तभी दिखेगा जब आप इंटरेस्ट स्वीकार करें।"),
        Triple(Icons.Default.Visibility, "फ़ोटो ब्लर और वॉटरमार्क", "दुरुपयोग से बचाव के लिए सुरक्षित फ़ोटो।"),
        Triple(Icons.Default.VerifiedUser, "एडमिन द्वारा जाँच", "हर सदस्य और बायोडाटा की एडमिन जाँच।"),
        Triple(Icons.Default.Description, "बायोडाटा PDF", "सुंदर बायोडाटा PDF डाउनलोड और शेयर करें।"),
        Triple(Icons.Default.Notifications, "स्मार्ट सूचनाएँ", "नए रिश्ते, इंटरेस्ट और अपडेट की सूचना।"),
        Triple(Icons.Default.Groups, "समाज का फ़ीड", "समाज की खबरें, फ़ोटो और बधाइयाँ एक जगह।"),
    )
    Column(
        Modifier.fillMaxWidth().pubNeel().padding(horizontal = 20.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Eyebrow(localizedText("समाज बुक क्यों?"), light = true)
        Spacer(Modifier.height(10.dp))
        PubSectionHeading("आपकी प्राइवेसी, हमारी प्राथमिकता", color = Color.White)
        Spacer(Modifier.height(8.dp))
        val subtitle = localizedText("आपकी फ़ोटो और नंबर कौन देखे, यह आप तय करते हैं।")
        val hint = localizedText("(कार्ड पर टैप करें)")
        MaterialText(
            buildAnnotatedString {
                withStyle(SpanStyle(color = Neel100)) { append(subtitle) }
                append(" ")
                withStyle(SpanStyle(color = PubNeel200)) { append(hint) }
            },
            modifier = Modifier.widthIn(max = 560.dp),
            fontSize = 16.sp,
            lineHeight = 26.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        PrivacyDemoCard(unlocked) { unlocked = !unlocked }
        Spacer(Modifier.height(28.dp))
        Column(Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            features.forEach { (icon, title, detail) -> FeatureCard(icon, title, detail) }
        }
    }
}

@Composable
private fun PrivacyDemoCard(unlocked: Boolean, onToggle: () -> Unit) {
    val outer = RoundedCornerShape(28.dp)
    val blurRadius by animateDpAsState(if (unlocked) 0.dp else 7.dp, label = "demoBlur")
    val watermarkAlpha by animateFloatAsState(if (unlocked) 0f else 1f, label = "demoWatermark")
    val lockColor by animateColorAsState(if (unlocked) Tulsi else Kumkum700, label = "demoLock")
    Column(
        Modifier
            .widthIn(max = 384.dp)
            .fillMaxWidth()
            .shadow(24.dp, outer, clip = false, spotColor = Color.Black.copy(alpha = .55f))
            .clip(outer)
            .background(Cream)
            .border(2.dp, Gold300.copy(alpha = .6f), outer)
            .clickable(role = Role.Button, onClick = onToggle)
            .padding(12.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(208.dp)
                .clip(PubCardRadius16)
                .background(Brush.linearGradient(listOf(Gold300, Kumkum400, Kumkum800))),
        ) {
            Canvas(Modifier.matchParentSize().blur(blurRadius)) {
                val h = size.height
                val c = Offset(size.width / 2f, h * .40f)
                drawCircle(Color.White.copy(alpha = .8f), radius = h * .16f, center = c)
                drawOval(
                    Color.White.copy(alpha = .8f),
                    topLeft = Offset(size.width / 2f - h * .36f, h * .64f),
                    size = Size(h * .72f, h * .62f),
                )
            }
            MaterialText(
                "SAMAJBOOK · SAMAJBOOK",
                modifier = Modifier
                    .align(Alignment.Center)
                    .requiredWidth(440.dp)
                    .graphicsLayer {
                        rotationZ = -12f
                        alpha = watermarkAlpha
                    },
                color = Color.White.copy(alpha = .30f),
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
            )
            Row(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = .9f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (unlocked) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = Kumkum800, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("फ़ोटो ब्लर + वॉटरमार्क", color = Kumkum800, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().clip(PubCardRadius16).background(Sandal).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                MaterialText(localizedText("संपर्क").uppercase(), color = Ink700, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                MaterialText(
                    if (unlocked) "98765 43210" else "98•••• ••••0",
                    color = Ink900,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
            }
            Box(Modifier.size(40.dp).clip(CircleShape).background(lockColor), contentAlignment = Alignment.Center) {
                Icon(if (unlocked) Icons.Default.Check else Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
            DemoStepPill("1", "इंटरेस्ट", Kumkum50, Kumkum700)
            DemoStepPill("2", "स्वीकार", Gold100, Gold600)
            DemoStepPill("3", "खुल गया", Emerald50, Tulsi600)
        }
    }
}

@Composable
private fun DemoStepPill(number: String, label: String, background: Color, foreground: Color) {
    MaterialText(
        "$number ${localizedText(label)}",
        modifier = Modifier.clip(CircleShape).background(background).padding(horizontal = 10.dp, vertical = 4.dp),
        color = foreground,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
    )
}

@Composable
private fun FeatureCard(icon: ImageVector, title: String, detail: String) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = .07f))
            .border(1.dp, Gold300.copy(alpha = .25f), shape)
            .padding(16.dp),
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Gold400), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Ink950, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(detail, color = Neel100, fontSize = 16.sp, lineHeight = 24.sp)
        }
    }
}

// 2.9 News & posters ---------------------------------------------------------

private data class PubNews(val title: String, val body: String, val from: Color, val to: Color)

@Composable
internal fun LandingNews() {
    val news = listOf(
        PubNews("परिचय सम्मेलन", "समाज के युवाओं के लिए वार्षिक परिचय सम्मेलन की तैयारी शुरू।", Kumkum800, Kumkum500),
        PubNews("सामूहिक विवाह", "सामूहिक विवाह समारोह के लिए पंजीकरण जल्द खुलेंगे।", Gold500, Kumkum500),
        PubNews("समाज बैठक", "सभी सदस्यों से निवेदन है कि आगामी बैठक में अवश्य पधारें।", PubNeel700, PubNeel500),
    )
    val rowState = rememberLazyListState()
    // Website: auto-advance every 5s from the current card, wrap only at the end,
    // and stop for good once the user touches the carousel.
    var autoPaused by remember { mutableStateOf(false) }
    LaunchedEffect(rowState) {
        rowState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) autoPaused = true
        }
    }
    LaunchedEffect(rowState, autoPaused) {
        while (!autoPaused) {
            delay(5000)
            if (autoPaused) break
            if (!rowState.isScrollInProgress) {
                val next = if (!rowState.canScrollForward) 0 else (rowState.firstVisibleItemIndex + 1).coerceAtMost(news.size - 1)
                rowState.animateScrollToItem(next)
            }
        }
    }
    Column(Modifier.fillMaxWidth().background(Cream).padding(top = 56.dp, bottom = 44.dp)) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Eyebrow(localizedText("समाज की ताज़ा खबरें"))
            Spacer(Modifier.height(6.dp))
            PubSectionHeading("समाचार और पोस्टर", center = false)
        }
        Spacer(Modifier.height(8.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cardWidth = (maxWidth * .82f).coerceAtMost(420.dp)
            LazyRow(
                state = rowState,
                flingBehavior = rememberSnapFlingBehavior(rowState),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(news) { item -> NewsCard(item, Modifier.width(cardWidth)) }
            }
        }
    }
}

@Composable
private fun NewsCard(item: PubNews, modifier: Modifier) {
    HeritageCard(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(176.dp)
                .background(Brush.linearGradient(listOf(item.from, item.to)))
                .drawBehind { pubPattern() },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                item.title,
                modifier = Modifier.padding(16.dp),
                color = Color.White,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 38.sp,
                textAlign = TextAlign.Center,
            )
        }
        Column(Modifier.padding(16.dp)) {
            StatusPill("समाज", tone = BadgeTone.Ink)
            Spacer(Modifier.height(10.dp))
            Text(item.body, color = Ink800.copy(alpha = .9f), fontSize = 16.sp, lineHeight = 26.sp, maxLines = 3)
        }
    }
}

// 2.11 Success stories -------------------------------------------------------

@Composable
internal fun LandingStories(onRegister: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Cream).padding(horizontal = 20.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Eyebrow(localizedText("सफलता की कहानियाँ"))
        Spacer(Modifier.height(6.dp))
        PubSectionHeading("सफल कहानियाँ")
        Spacer(Modifier.height(24.dp))
        Column(Modifier.widthIn(max = 720.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 224.dp)
                    .height(240.dp)
                    .glowShadow(shape = CardShape, elevation = 14.dp)
                    .clip(CardShape)
                    .background(Kumkum800),
            ) {
                BrandIllustration(BrandArt.RitualNath, Modifier.fillMaxSize(), contentDescription = localizedText("विवाह की रस्म में नथ पहनाता दूल्हा"), contentScale = ContentScale.Crop)
                Box(
                    Modifier.matchParentSize().background(
                        Brush.verticalGradient(0f to Color.Transparent, .5f to Color.Transparent, 1f to Kumkum950.copy(alpha = .6f)),
                    ),
                )
            }
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .softShadow(CardShape)
                    .clip(CardShape)
                    .background(Brush.verticalGradient(listOf(Color.White, Gold50)))
                    .border(1.dp, Sandal, CardShape)
                    .padding(28.dp),
            ) {
                MaterialText(
                    "”",
                    modifier = Modifier.align(Alignment.TopEnd).offset(y = (-40).dp),
                    color = Gold300.copy(alpha = .6f),
                    fontFamily = DisplayFontFamily,
                    fontSize = 96.sp,
                    lineHeight = 110.sp,
                )
                Column {
                    Text("आपकी कहानी यहाँ हो सकती है", color = Ink900, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 30.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("अपना जीवनसाथी खोजें और अपनी खुशी की खबर पूरे समाज के साथ बाँटें।", color = Ink700, fontSize = 16.sp, lineHeight = 26.sp)
                    Spacer(Modifier.height(18.dp))
                    PrimaryButton(localizedText("अभी शुरू करें"), onRegister)
                }
            }
        }
    }
}

// 2.12 FAQ -------------------------------------------------------------------

@Composable
internal fun LandingFaq(openFaq: Int, onToggle: (Int) -> Unit, onOpenPage: (String) -> Unit) {
    val faqs = listOf(
        "क्या यह सच में फ्री है?" to "हाँ, समाज के सदस्यों के लिए पूरी तरह निःशुल्क है।",
        "मेरा फ़ोन नंबर कौन देख सकता है?" to "केवल वही जिसका इंटरेस्ट आप स्वीकार करें।",
        "रजिस्ट्रेशन के बाद क्या होता है?" to "एडमिन आपकी जानकारी जाँचकर अप्रूव करते हैं, फिर पूरा एक्सेस मिलता है।",
        "कम से कम उम्र क्या है?" to "लड़की 18 और लड़के की 21 वर्ष।",
        "क्या आधार नंबर चाहिए?" to "नहीं, हम आधार नंबर नहीं माँगते और न ही सेव करते हैं।",
    )
    Column(
        Modifier.fillMaxWidth().pubSandal().padding(horizontal = 20.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Eyebrow(localizedText("अक्सर पूछे जाने वाले सवाल"))
        Spacer(Modifier.height(6.dp))
        PubSectionHeading("अक्सर पूछे जाने वाले प्रश्न")
        Spacer(Modifier.height(20.dp))
        Column(Modifier.widthIn(max = 720.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            faqs.forEachIndexed { index, faq ->
                val open = openFaq == index
                PubAccordion(
                    question = faq.first,
                    answer = faq.second,
                    open = open,
                    onToggle = { onToggle(if (open) -1 else index) },
                    collapsedFill = Color.White.copy(alpha = .7f),
                    showDivider = true,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        PubTextLink("सभी प्रश्न देखें", { onOpenPage("faq") })
    }
}

// 2.13 Final CTA -------------------------------------------------------------

@Composable
internal fun LandingCta(onRegister: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = 420.dp).background(Kumkum950), contentAlignment = Alignment.Center) {
        BrandIllustration(BrandArt.HaldiCouple, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0f to Kumkum950.copy(alpha = .6f),
                    .5f to Kumkum950.copy(alpha = .72f),
                    1f to Kumkum950.copy(alpha = .94f),
                ),
            ),
        )
        val shadow = TextStyle(shadow = Shadow(Color.Black.copy(alpha = .45f), Offset(0f, 2f), 10f))
        Column(
            Modifier.widthIn(max = 640.dp).padding(horizontal = 24.dp, vertical = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandIllustration(BrandArt.BroomGadgaLight, Modifier.height(40.dp).aspectRatio(1.5f))
            Spacer(Modifier.height(14.dp))
            Text("आज ही अपना सफ़र शुरू करें", color = Color.White, fontFamily = BrandFont, fontSize = 32.sp, lineHeight = 46.sp, textAlign = TextAlign.Center, style = shadow)
            Spacer(Modifier.height(12.dp))
            Text(
                "अपने समाज के परिवार से जुड़ें। एक मिनट में रजिस्टर करें और सही रिश्ते को आप तक आने दें।",
                color = Kumkum100.copy(alpha = .95f),
                fontSize = 18.sp,
                lineHeight = 29.sp,
                textAlign = TextAlign.Center,
                style = shadow,
            )
            Spacer(Modifier.height(26.dp))
            PubBigButton("रजिस्टर करें", onRegister, Modifier.widthIn(min = 240.dp), PubButtonStyle.Gold, trailingIcon = null)
        }
    }
}

// 2.14 Footer ----------------------------------------------------------------

@Composable
internal fun LandingFooter(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onOpenPage: (String) -> Unit,
    onLanguageChange: ((AppLanguage) -> Unit)? = null,
) {
    val year = remember { java.time.Year.now().value }
    Column(Modifier.fillMaxWidth().heritageHero(pattern = true)) {
        ToranGarland(height = 52.dp)
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 40.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Column {
                SamajBookLogo(light = true, tagline = true, markSize = 40.dp)
                Spacer(Modifier.height(14.dp))
                Text(
                    "अपने समाज में, अपनों के बीच। धोबी (रजक) समाज के परिवारों के लिए सुरक्षित मैट्रिमोनी और समाज मंच।",
                    color = Kumkum100.copy(alpha = .9f),
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandIllustration(BrandArt.BroomGadgaLight, Modifier.height(24.dp).aspectRatio(1.5f))
                    Spacer(Modifier.width(8.dp))
                    Text("संत गाडगे महाराज की प्रेरणा से", color = Gold200, fontFamily = DisplayFontFamily, fontSize = 14.sp)
                }
            }
            FooterColumn("लिंक") {
                FooterLink("हमारे बारे में") { onOpenPage("about") }
                FooterLink("FAQ") { onOpenPage("faq") }
                FooterLink("नियम और शर्तें") { onOpenPage("terms") }
                FooterLink("गोपनीयता नीति") { onOpenPage("privacy") }
            }
            FooterColumn("जुड़ें") {
                FooterLink("रजिस्टर", onRegister)
                FooterLink("लॉगिन", onLogin)
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = .20f))
                        .border(1.dp, Gold300.copy(alpha = .3f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Gold300, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("आधार सुरक्षित नहीं रखा जाता", color = Kumkum100, fontSize = 12.sp)
                }
            }
            FooterColumn("भाषा") {
                val current = LocalAppLanguage.current
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { language ->
                        val active = language == current
                        // 48dp touch target around the website pill (bg-white/15 + white text when selected).
                        Box(
                            Modifier
                                .heightIn(min = 48.dp)
                                .then(
                                    if (onLanguageChange != null) {
                                        Modifier.clip(CircleShape).clickable(role = Role.Button) { onLanguageChange(language) }
                                    } else {
                                        Modifier
                                    },
                                )
                                .semantics { selected = active },
                            contentAlignment = Alignment.Center,
                        ) {
                            MaterialText(
                                language.nativeLabel,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) Color.White.copy(alpha = .15f) else Color.Transparent)
                                    .border(1.dp, Gold300.copy(alpha = .3f), CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                color = if (active) Color.White else Kumkum100,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
        }
        Box(
            Modifier
                .padding(top = 32.dp)
                .fillMaxWidth()
                .drawBehind { drawLine(Gold300.copy(alpha = .2f), Offset.Zero, Offset(size.width, 0f), 1.dp.toPx()) }
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 88.dp),
            contentAlignment = Alignment.Center,
        ) {
            MaterialText(
                "© $year SamajBook. " + localizedText("समाज की सेवा में, प्रेम के साथ।"),
                color = Kumkum100.copy(alpha = .8f),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun FooterColumn(heading: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(heading, color = Gold300, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp)
        Spacer(Modifier.height(6.dp))
        content()
    }
}

@Composable
private fun FooterLink(text: String, onClick: () -> Unit) {
    Box(
        Modifier.clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text, color = Kumkum100, fontSize = 15.sp)
    }
}

// 2.15 Sticky mobile CTA -----------------------------------------------------

@Composable
internal fun StickyJoinBar(onRegister: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(16.dp, RectangleShape, clip = false, spotColor = Kumkum800.copy(alpha = .35f), ambientColor = Kumkum800.copy(alpha = .2f))
            .background(Cream)
            .drawBehind { drawLine(Gold400, Offset.Zero, Offset(size.width, 0f), 2.dp.toPx()) }
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("समाज में जुड़ें", color = Ink900, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("समाज के सदस्यों के लिए मुफ़्त", color = Ink700, fontSize = 12.sp)
        }
        PrimaryButton(localizedText("रजिस्टर"), onRegister, small = true)
    }
}

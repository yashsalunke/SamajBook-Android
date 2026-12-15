package com.ysdigi.samajbook

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.BrandFont
import com.ysdigi.samajbook.ui.theme.Cream
import com.ysdigi.samajbook.ui.theme.DisplayFontFamily
import com.ysdigi.samajbook.ui.theme.Gold200
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold400
import com.ysdigi.samajbook.ui.theme.Gold500
import com.ysdigi.samajbook.ui.theme.Ink600
import com.ysdigi.samajbook.ui.theme.Ink700
import com.ysdigi.samajbook.ui.theme.Ink800
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Kumkum100
import com.ysdigi.samajbook.ui.theme.Kumkum400
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Kumkum800
import com.ysdigi.samajbook.ui.theme.Kumkum900
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ===========================================================================
// LandingScreen
// ===========================================================================

@Composable
fun LandingScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onOpenPage: (String) -> Unit,
    onLanguageChange: ((AppLanguage) -> Unit)? = null,
) {
    var openFaq by rememberSaveable { mutableIntStateOf(-1) }
    val listState = rememberLazyListState()
    val stickyThreshold = with(LocalDensity.current) { 380.dp.toPx() }
    val showSticky by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > stickyThreshold }
    }

    Box(Modifier.fillMaxSize().background(Cream)) {
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            item(key = "hero") { LandingHero(onLogin, onRegister) }
            item(key = "heroB") { LandingHeroB(onRegister) }
            item(key = "trust") { LandingTrust() }
            item(key = "statement") { LandingStatement() }
            item(key = "ganesh") { LandingGanesh() }
            item(key = "how") { LandingHowItWorks() }
            item(key = "gallery") { LandingGallery() }
            item(key = "virasat") { LandingVirasat() }
            item(key = "privacy") { LandingPrivacy() }
            item(key = "news") { LandingNews() }
            item(key = "stories") { LandingStories(onRegister) }
            item(key = "faq") {
                LandingFaq(openFaq = openFaq, onToggle = { openFaq = it }, onOpenPage = onOpenPage)
            }
            item(key = "cta") { LandingCta(onRegister) }
            item(key = "footer") { LandingFooter(onLogin, onRegister, onOpenPage, onLanguageChange) }
        }
        AnimatedVisibility(
            visible = showSticky,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            StickyJoinBar(onRegister)
        }
    }
}

// 2.0 + 2.1 Hero (state A) with transparent nav overlay ----------------------

@Composable
private fun LazyItemScope.LandingHero(onLogin: () -> Unit, onRegister: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 640.dp)
            .fillParentMaxHeight(.94f)
            .background(PubHeroDark),
    ) {
        Box(Modifier.fillMaxWidth().fillMaxHeight(.72f)) {
            BrandIllustration(
                BrandArt.HeroCoupleSmall,
                Modifier.fillMaxSize(),
                contentDescription = localizedText("विवाह की रस्म में खिलखिलाते दूल्हा-दुल्हन और मुस्कुराता परिवार"),
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, -.44f),
            )
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(
                        0f to PubHeroDark.copy(alpha = .6f),
                        .24f to Color.Transparent,
                        .46f to Color.Transparent,
                        1f to PubHeroDark,
                    ),
                ),
            )
        }
        // Nav overlay: the app-wide LanguageSelector sits at the top-end, so the
        // logo keeps clear of it; login / register live in the hero buttons below.
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 120.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SamajBookLogo(light = true, markSize = 40.dp)
        }
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(start = 16.dp, end = 16.dp, bottom = 36.dp),
        ) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = .30f))
                    .border(1.dp, Gold300.copy(alpha = .35f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrandIllustration(BrandArt.Marigold, Modifier.size(16.dp), tint = Gold300)
                Spacer(Modifier.width(6.dp))
                Text("धोबी (रजक) समाज का अपना, सुरक्षित मंच", color = Gold200, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(18.dp))
            val a = localizedText("अपने समाज में,")
            val b = localizedText("अपनों के बीच")
            val c = localizedText("जीवनसाथी की तलाश")
            MaterialText(
                buildAnnotatedString {
                    append("$a ")
                    withStyle(SpanStyle(brush = Brush.linearGradient(listOf(PubShineStart, Color.White, Gold300)))) { append(b) }
                    append(" $c")
                },
                color = Color.White,
                fontFamily = BrandFont,
                fontSize = 33.sp,
                lineHeight = 48.sp,
                style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = .45f), Offset(0f, 3f), 12f)),
            )
            Spacer(Modifier.height(24.dp))
            PubBigButton("रजिस्टर करें", onRegister, Modifier.fillMaxWidth(), PubButtonStyle.Gold)
            Spacer(Modifier.height(12.dp))
            PubBigButton("लॉगिन", onLogin, Modifier.fillMaxWidth(), PubButtonStyle.Outline, trailingIcon = null)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("जाँचे हुए प्रोफ़ाइल", "प्राइवेसी पहले", "समाज के लिए निःशुल्क").forEach { label ->
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = .30f))
                            .border(1.dp, Gold300.copy(alpha = .25f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Gold300, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }
    }
}

// 2.1 Hero state B -----------------------------------------------------------

@Composable
private fun LandingHeroB(onRegister: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(PubHeroDark).padding(horizontal = 20.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Eyebrow(localizedText("दो परिवार, एक रिश्ता"), light = true)
        Spacer(Modifier.height(14.dp))
        Text(
            "जहाँ रिश्ते भरोसे से जुड़ते हैं",
            color = Color.White,
            fontFamily = BrandFont,
            fontSize = 30.sp,
            lineHeight = 44.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "जाँचे-परखे बायोडाटा, आपके नियंत्रण में प्राइवेसी, और परिवार जैसा अपना समाज।",
            modifier = Modifier.widthIn(max = 560.dp),
            color = Kumkum100.copy(alpha = .95f),
            fontSize = 18.sp,
            lineHeight = 29.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        PubBigButton("रजिस्टर करें", onRegister, Modifier.widthIn(min = 220.dp), PubButtonStyle.Gold, trailingIcon = null)
    }
}

// 2.2 Trust numbers ----------------------------------------------------------

@Composable
private fun LandingTrust() {
    Column(
        Modifier.fillMaxWidth().background(Cream).padding(horizontal = 12.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Eyebrow(localizedText("समाज का भरोसा"))
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth().widthIn(max = 720.dp).height(IntrinsicSize.Min)) {
            TrustStat("500+", "सदस्य", "MEMBERS")
            Box(Modifier.width(1.dp).fillMaxHeight().background(Gold300.copy(alpha = .7f)))
            TrustStat("240+", "बायोडाटा", "BIODATA")
            Box(Modifier.width(1.dp).fillMaxHeight().background(Gold300.copy(alpha = .7f)))
            TrustStat("35+", "रिश्ते जुड़े", "MATCHES")
        }
    }
}

@Composable
private fun RowScope.TrustStat(value: String, label: String, subLabel: String) {
    Column(Modifier.weight(1f).padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        MaterialText(value, color = Kumkum700, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp)
        Text(label, color = Ink900, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        MaterialText(subLabel, color = Ink600, fontSize = 12.sp, letterSpacing = 1.sp, textAlign = TextAlign.Center)
    }
}

// 2.3 Statement --------------------------------------------------------------

private const val STATEMENT_TEXT =
    "रिश्ता सिर्फ़ दो लोगों का नहीं, दो परिवारों का होता है। इसीलिए हमने बनाया एक ऐसा मंच, जहाँ हर परिवार अपनों के बीच, पूरे भरोसे के साथ, सही जीवनसाथी तक पहुँचे।"

@Composable
private fun LandingStatement() {
    val full = localizedText(STATEMENT_TEXT)
    val words = when (LocalAppLanguage.current) {
        AppLanguage.Hindi -> listOf("परिवारों", "अपनों", "भरोसे")
        AppLanguage.English -> listOf("families", "our own", "trust")
        AppLanguage.Marathi -> listOf("कुटुंबांचे", "आपल्या माणसांत", "विश्वासाने")
    }
    Box(Modifier.fillMaxWidth().pubPaper().padding(horizontal = 20.dp, vertical = 64.dp), contentAlignment = Alignment.Center) {
        MaterialText(
            pubHighlighted(full, words, SpanStyle(color = Kumkum700)),
            modifier = Modifier.widthIn(max = 720.dp),
            color = Ink900,
            fontFamily = DisplayFontFamily,
            fontSize = 26.sp,
            lineHeight = 42.sp,
            textAlign = TextAlign.Center,
        )
    }
}

// 2.4 Ganesh / shubharambh ---------------------------------------------------

@Composable
private fun LandingGanesh() {
    Column(
        Modifier.fillMaxWidth().background(Cream).padding(horizontal = 20.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(260.dp).drawBehind {
                drawCircle(
                    Brush.radialGradient(listOf(Gold400.copy(alpha = .42f), Color.Transparent), center = center, radius = size.minDimension / 2f),
                    radius = size.minDimension / 2f,
                )
            },
            contentAlignment = Alignment.Center,
        ) {
            // Website .ap-turn-stage: 4-frame turntable (decorative, alt=""), gently scaling .92 -> 1.02.
            val frames = remember { listOf(BrandArt.GaneshTurn1, BrandArt.GaneshTurn2, BrandArt.GaneshTurn3, BrandArt.GaneshTurn4) }
            var frame by remember { mutableIntStateOf(0) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(1200)
                    frame = (frame + 1) % frames.size
                }
            }
            val turnScale by animateFloatAsState(.92f + .10f * frame / (frames.size - 1), tween(900), label = "ganeshTurnScale")
            Crossfade(
                targetState = frame,
                modifier = Modifier.size(220.dp).graphicsLayer {
                    scaleX = turnScale
                    scaleY = turnScale
                },
                animationSpec = tween(600),
                label = "ganeshTurn",
            ) { index ->
                BrandIllustration(frames[index], Modifier.fillMaxSize())
            }
        }
        Spacer(Modifier.height(20.dp))
        Eyebrow(localizedText("शुभारंभ"))
        Spacer(Modifier.height(10.dp))
        Text("॥ श्री गणेशाय नमः ॥", color = Kumkum800, fontFamily = BrandFont, fontSize = 30.sp, lineHeight = 44.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Column(Modifier.widthIn(max = 560.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("हर शुभ काम की शुरुआत गणपति बप्पा के आशीर्वाद से होती है।", color = Ink800, fontSize = 18.sp, lineHeight = 32.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("आपके रिश्ते की शुरुआत भी हो, अपनों के बीच, सही परंपरा के साथ।", color = Ink700, fontSize = 18.sp, lineHeight = 32.sp, textAlign = TextAlign.Center)
        }
    }
}

// 2.5 How it works -----------------------------------------------------------

private data class PubStep(val title: String, val detail: String, val art: BrandArt)

@Composable
private fun LandingHowItWorks() {
    val steps = listOf(
        PubStep("रजिस्टर करें", "फ़ोन नंबर से रजिस्टर करें। एडमिन केवल असली सदस्यों को अप्रूव करते हैं।", BrandArt.Baraat),
        PubStep("बायोडाटा बनाएँ", "अपना बायोडाटा भरें, फ़ोटो जोड़ें और PDF डाउनलोड करें।", BrandArt.HaldiKunku),
        PubStep("खोजें और इंटरेस्ट भेजें", "फ़िल्टर से खोजें, शॉर्टलिस्ट करें और इंटरेस्ट भेजें।", BrandArt.HaldiCouple),
        PubStep("स्वीकार होने पर संपर्क", "इंटरेस्ट स्वीकार होने के बाद ही संपर्क विवरण खुलता है।", BrandArt.RitualNath),
    )
    val pager = rememberPagerState { steps.size }
    val scope = rememberCoroutineScope()
    val strokePx = with(LocalDensity.current) { 1.5.dp.toPx() }
    val imageShape = RoundedCornerShape(24.dp)

    Column(Modifier.fillMaxWidth().background(Cream).padding(vertical = 48.dp)) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Eyebrow(localizedText("यह कैसे काम करता है"))
            Spacer(Modifier.height(6.dp))
            SectionTitle("कैसे काम करता है")
        }
        Spacer(Modifier.height(20.dp))
        HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = 20.dp),
            pageSpacing = 16.dp,
        ) { page ->
            val step = steps[page]
            Column(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .glowShadow(Kumkum800, imageShape, elevation = 16.dp, spotAlpha = .55f, ambientAlpha = .2f)
                        .clip(imageShape)
                        .background(Ink900),
                ) {
                    BrandIllustration(step.art, Modifier.fillMaxSize(), contentDescription = step.title, contentScale = ContentScale.Crop)
                }
                Spacer(Modifier.height(14.dp))
                // Website .ap-step header: outlined number and title side by side (flex items-center gap-4).
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MaterialText(
                        (page + 1).toString().padStart(2, '0'),
                        modifier = Modifier.clearAndSetSemantics {},
                        style = TextStyle(
                            color = Gold500,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 56.sp,
                            lineHeight = 60.sp,
                            drawStyle = Stroke(width = strokePx),
                        ),
                    )
                    Text(step.title, modifier = Modifier.weight(1f), color = Kumkum800, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 34.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(step.detail, color = Ink700, fontSize = 18.sp, lineHeight = 29.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(steps.size) { i ->
                val segmentLabel = localizedText(steps[i].title)
                val isCurrent = i == pager.currentPage
                // 48dp touch target around the 4dp rail bar.
                Box(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Tab) { scope.launch { pager.animateScrollToPage(i) } }
                        .semantics {
                            contentDescription = segmentLabel
                            selected = isCurrent
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Kumkum800.copy(alpha = .14f)),
                    ) {
                        if (i <= pager.currentPage) {
                            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Gold400, Kumkum600))))
                        }
                    }
                }
            }
        }
    }
}

// 2.6 Gallery ----------------------------------------------------------------

private data class PubGalleryItem(val art: BrandArt, val title: String, val subtitle: String, val alt: String)

@Composable
private fun LandingGallery() {
    val items = listOf(
        PubGalleryItem(BrandArt.Pheta, "साफ़ा", "दूल्हे की शान", "सिर पर सजा साफ़ा, मोती की लड़ियाँ और सुनहरा ब्रोच"),
        PubGalleryItem(BrandArt.Mangalsutra, "मंगलसूत्र और नथ", "सुहाग की निशानी", "काले मोती, सोने की नक़्क़ाशी, और मोतियों की पारंपरिक नथ"),
        PubGalleryItem(BrandArt.Kumkum, "हल्दी-कुमकुम", "शुभ आशीर्वाद", "पीतल की नक़्क़ाशीदार कुमकुम-हल्दी डिब्बी"),
        PubGalleryItem(BrandArt.ShubhMangal, "शुभ मंगल सावधान", "नए जीवन की शुरुआत", "स्वस्तिक और पैस्ली की कढ़ाई वाला मंगल वस्त्र"),
    )
    val rowState = rememberLazyListState()
    val progress by remember {
        derivedStateOf {
            val info = rowState.layoutInfo
            val total = info.totalItemsCount
            if (total == 0) 0f else ((info.visibleItemsInfo.lastOrNull()?.index ?: 0) + 1f) / total
        }
    }
    val animatedProgress by animateFloatAsState(progress, label = "galleryProgress")

    Column(
        Modifier
            .fillMaxWidth()
            .background(PubGalleryDark)
            .drawBehind { pubGlow(1f, 0f, .8f, Gold400.copy(alpha = .14f)) }
            .padding(vertical = 56.dp),
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Eyebrow(localizedText("रस्में और परंपराएँ"), light = true)
            Spacer(Modifier.height(10.dp))
            PubSectionHeading("हर रस्म, हर परंपरा, अपनों के बीच", color = Color.White, center = false)
            Spacer(Modifier.height(8.dp))
            Text("सगाई से फेरों तक, हमारी संस्कृति की हर निशानी का सम्मान।", color = Color.White.copy(alpha = .70f), fontSize = 16.sp, lineHeight = 26.sp)
        }
        Spacer(Modifier.height(24.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cardWidth = (maxWidth * .84f).coerceAtMost(520.dp)
            LazyRow(
                state = rowState,
                flingBehavior = rememberSnapFlingBehavior(rowState),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(items) { item -> GalleryCard(item, Modifier.width(cardWidth)) }
            }
        }
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = .14f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(Brush.horizontalGradient(listOf(Gold400, Kumkum400))),
            )
        }
    }
}

@Composable
private fun GalleryCard(item: PubGalleryItem, modifier: Modifier) {
    val shape = RoundedCornerShape(28.dp)
    Box(modifier.aspectRatio(16f / 11f).clip(shape).background(Kumkum900).border(1.dp, PubGalleryRing, shape)) {
        BrandIllustration(item.art, Modifier.fillMaxSize(), contentDescription = localizedText(item.alt), contentScale = ContentScale.Crop)
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    .42f to Color.Transparent,
                    1f to PubGalleryDark.copy(alpha = .92f),
                ),
            ),
        )
        Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
            Text(item.subtitle, color = Gold300, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(item.title, color = Color.White, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp)
        }
    }
}

// 2.7 Sant Gadge Maharaj virasat ---------------------------------------------

@Composable
private fun LandingVirasat() {
    Column(
        Modifier.fillMaxWidth().pubPaper().padding(horizontal = 20.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Eyebrow(localizedText("समाज की विरासत"))
        Spacer(Modifier.height(10.dp))
        PubSectionHeading("हमारे प्रेरणास्रोत, संत गाडगे महाराज")
        Spacer(Modifier.height(12.dp))
        RangoliDivider()
        Spacer(Modifier.height(24.dp))
        SantPortraitFrame(Modifier.width(240.dp))
        Text("संत गाडगे महाराज", color = Kumkum800, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(20.dp))
        Column(Modifier.widthIn(max = 720.dp)) {
            Text(
                "संत गाडगे महाराज (1876–1956) हमारे धोबी समाज में जन्मे वे महान संत और समाज-सुधारक हैं, जिनका जन्म महाराष्ट्र के अमरावती क्षेत्र के शेंडगाँव में हुआ। हाथ में झाड़ू और साथ में मिट्टी का गडगा लेकर वे गाँव-गाँव घूमे और स्वच्छता, सेवा और शिक्षा का संदेश दिया।",
                color = Ink800,
                fontSize = 18.sp,
                lineHeight = 34.sp,
            )
            Spacer(Modifier.height(14.dp))
            MaterialText(
                pubHighlighted(
                    localizedText("उनकी सीख थी कि सच्ची पूजा इंसान की सेवा में है। हर वर्ष 23 फ़रवरी को उनकी जयंती पर समाज उन्हें श्रद्धा से याद करता है।"),
                    listOf(localizedText("23 फ़रवरी")),
                    SpanStyle(color = Kumkum700, fontWeight = FontWeight.Bold),
                ),
                color = Ink800,
                fontSize = 18.sp,
                lineHeight = 34.sp,
            )
            Spacer(Modifier.height(22.dp))
            // Blockquote card
            Box(
                Modifier
                    .fillMaxWidth()
                    .softShadow(PubCardRadius16)
                    .clip(PubCardRadius16)
                    .background(Color.White)
                    .drawBehind { drawRect(Kumkum600, size = Size(4.dp.toPx(), size.height)) }
                    .padding(start = 24.dp, end = 20.dp, top = 20.dp, bottom = 20.dp),
            ) {
                BrandIllustration(
                    BrandArt.BroomGadga,
                    Modifier.align(Alignment.TopEnd).height(40.dp).aspectRatio(1.5f),
                    alpha = .25f,
                )
                Column {
                    Text("संत गाडगे महाराज का संदेश", modifier = Modifier.padding(end = 64.dp), color = Kumkum600, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    MaterialText(
                        "“" + localizedText("भूखे को अन्न, प्यासे को पानी, वस्त्रहीन को वस्त्र, बेघर को आश्रय।") + "”",
                        color = Ink900,
                        fontFamily = DisplayFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 36.sp,
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ValueTile(Icons.Default.CleaningServices, "सफ़ाई", "स्वच्छ तन, मन और गाँव")
                ValueTile(Icons.Default.Favorite, "सेवा", "ज़रूरतमंद की मदद")
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ValueTile(Icons.AutoMirrored.Filled.MenuBook, "शिक्षा", "हर बच्चा पढ़े")
                ValueTile(Icons.Default.Balance, "समानता", "सब बराबर, सब अपने")
            }
        }
    }
}

@Composable
private fun RowScope.ValueTile(icon: ImageVector, title: String, detail: String) {
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .softShadow(PubCardRadius16)
            .clip(PubCardRadius16)
            .background(Color.White)
            .border(1.dp, Gold200.copy(alpha = .7f), PubCardRadius16)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Gold300, Gold500))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Kumkum800, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(title, color = Ink900, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, textAlign = TextAlign.Center)
        Text(detail, color = Ink600, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
    }
}

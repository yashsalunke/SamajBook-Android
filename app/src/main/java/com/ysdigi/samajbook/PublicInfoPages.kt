package com.ysdigi.samajbook

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.BrandFont
import com.ysdigi.samajbook.ui.theme.Cream
import com.ysdigi.samajbook.ui.theme.DisplayFontFamily
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold400
import com.ysdigi.samajbook.ui.theme.Gold500
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Kumkum100
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum800
import com.ysdigi.samajbook.ui.theme.Sandal

// ===========================================================================
// InformationPage (pages/_shell.blade.php)
// ===========================================================================

private data class InfoSection(
    val title: String,
    val paragraph: String? = null,
    val bullets: List<String> = emptyList(),
    val boldBullets: Set<Int> = emptySet(),
)

private data class InfoContent(
    val heading: String,
    val subtitle: String,
    val sections: List<InfoSection> = emptyList(),
    val faqs: List<Pair<String, String>> = emptyList(),
)

private fun infoContent(kind: String): InfoContent = when (kind) {
    "privacy" -> InfoContent(
        heading = "गोपनीयता नीति",
        subtitle = "आपकी जानकारी आपकी अमानत है। Digital Personal Data Protection Act, 2023 (DPDP Act 2023) के अनुसार।",
        sections = listOf(
            InfoSection(
                "1. हम कौन सी जानकारी लेते हैं",
                bullets = listOf(
                    "नाम, फ़ोन नंबर, शहर, गोत्र, बायोडाटा विवरण और आपकी अपलोड की गई फ़ोटो।",
                    "ऐप उपयोग से जुड़ी बुनियादी जानकारी (जैसे लॉगिन समय, नोटिफिकेशन सेटिंग)।",
                    "हम आधार नंबर नहीं माँगते और न ही सेव करते हैं।",
                ),
                boldBullets = setOf(2),
            ),
            InfoSection(
                "2. सहमति",
                paragraph = "पंजीकरण करके आप स्पष्ट रूप से सहमति देते हैं कि आपकी जानकारी केवल रिश्ता खोजने और समाज के मंच के उद्देश्य से उपयोग हो। आप किसी भी समय सहमति वापस ले सकते हैं।",
            ),
            InfoSection(
                "3. आपकी प्राइवेसी कैसे सुरक्षित है",
                bullets = listOf(
                    "आपका संपर्क नंबर तब तक छिपा रहता है जब तक आप किसी का इंटरेस्ट स्वीकार नहीं करते।",
                    "फ़ोटो ब्लर और वॉटरमार्क का विकल्प उपलब्ध है।",
                    "प्रोफ़ाइल केवल अप्रूव्ड सदस्यों को दिखती है।",
                    "हम आपका डेटा बेचते या विज्ञापनदाताओं को नहीं देते।",
                ),
            ),
            InfoSection(
                "4. आयु",
                paragraph = "लड़की के लिए न्यूनतम 18 वर्ष और लड़के के लिए 21 वर्ष। इससे कम आयु के प्रोफ़ाइल स्वीकार नहीं किए जाते।",
            ),
            InfoSection(
                "5. आपके अधिकार और डेटा हटाना",
                bullets = listOf(
                    "अपनी जानकारी देखने, सुधारने और अपडेट करने का अधिकार।",
                    "अपना खाता और सारा डेटा हटाने का अनुरोध ऐप में खाता सेटिंग से या एडमिन को संपर्क करके करें। अनुरोध के बाद उचित समय में डेटा स्थायी रूप से हटा दिया जाता है (कानूनी रूप से आवश्यक रिकॉर्ड को छोड़कर)।",
                ),
            ),
            InfoSection(
                "6. सुरक्षा और शिकायत",
                paragraph = "हम पासवर्ड एन्क्रिप्टेड रखते हैं और उचित सुरक्षा उपाय अपनाते हैं। किसी भी शिकायत के लिए एडमिन से ऐप के माध्यम से संपर्क करें। हम शिकायतों का शीघ्र समाधान करेंगे।",
            ),
            InfoSection(
                "7. नीति में बदलाव",
                paragraph = "नीति बदलने पर इसी पेज पर अपडेट किया जाएगा। देखें भी: नियम और शर्तें।",
            ),
        ),
    )
    "terms" -> InfoContent(
        heading = "नियम और शर्तें",
        subtitle = "Samaj Book का उपयोग करने से पहले कृपया पढ़ें।",
        sections = listOf(
            InfoSection(
                "1. पात्रता",
                bullets = listOf(
                    "पंजीकरण के लिए लड़की की न्यूनतम आयु 18 वर्ष और लड़के की 21 वर्ष होना अनिवार्य है।",
                    "यह मंच केवल हमारे समाज के सदस्यों के लिए है। एडमिन अप्रूवल के बाद ही पूरा एक्सेस मिलता है।",
                ),
            ),
            InfoSection(
                "2. सही जानकारी",
                paragraph = "आप जो भी जानकारी, फ़ोटो और बायोडाटा देते हैं वह सही और आपका अपना होना चाहिए। फ़र्ज़ी प्रोफ़ाइल, दूसरों की फ़ोटो या भ्रामक जानकारी पर खाता बंद किया जा सकता है।",
            ),
            InfoSection(
                "3. व्यवहार",
                bullets = listOf(
                    "किसी सदस्य को परेशान करना, अभद्र भाषा, धोखाधड़ी या पैसे की माँग सख़्त वर्जित है।",
                    "किसी का संपर्क विवरण उसकी अनुमति के बिना साझा या दुरुपयोग न करें।",
                ),
            ),
            InfoSection(
                "4. रिश्ते की ज़िम्मेदारी",
                paragraph = "Samaj Book केवल परिचय का माध्यम है। रिश्ता तय करने से पहले परिवार स्वयं जाँच-पड़ताल करें। हम किसी रिश्ते या सदस्य की जानकारी की गारंटी नहीं देते।",
            ),
            InfoSection(
                "5. खाता बंद करना",
                paragraph = "नियमों के उल्लंघन पर एडमिन बिना पूर्व सूचना के खाता रोक या हटा सकते हैं। आप कभी भी अपना खाता और डेटा हटाने का अनुरोध कर सकते हैं (देखें गोपनीयता नीति)।",
            ),
            InfoSection(
                "6. बदलाव",
                paragraph = "ये शर्तें समय-समय पर बदल सकती हैं। बदलाव के बाद उपयोग जारी रखना स्वीकृति माना जाएगा।",
            ),
        ),
    )
    "faq" -> InfoContent(
        heading = "अक्सर पूछे जाने वाले प्रश्न",
        subtitle = "आपके सवाल, हमारे जवाब।",
        faqs = listOf(
            "क्या यह फ्री है?" to "हाँ, समाज के सदस्यों के लिए निःशुल्क।",
            "रजिस्टर कैसे करें?" to "फ़ोन नंबर और बुनियादी जानकारी से रजिस्टर करें। एडमिन अप्रूवल के बाद पूरा एक्सेस मिलेगा।",
            "मेरा नंबर कौन देख सकता है?" to "जब तक आप पसंद स्वीकार नहीं करते, आपका संपर्क विवरण छिपा रहता है।",
            "क्या मेरी फ़ोटो सुरक्षित है?" to "हाँ। फ़ोटो ब्लर और वॉटरमार्क का विकल्प है, और प्रोफ़ाइल केवल अप्रूव्ड सदस्यों को दिखती है।",
            "न्यूनतम आयु क्या है?" to "लड़की 18 वर्ष, लड़का 21 वर्ष।",
            "क्या आधार की ज़रूरत है?" to "नहीं। हम आधार नंबर नहीं माँगते और न सेव करते हैं।",
            "मेरा डेटा कैसे हटाऊँ?" to "खाता सेटिंग से हटाने का अनुरोध करें या एडमिन से संपर्क करें। नियमों के अनुसार आपकी जानकारी हटा दी जाएगी।",
            "क्या बायोडाटा PDF में मिलेगा?" to "हाँ, आप अपना बायोडाटा PDF डाउनलोड और शेयर कर सकते हैं।",
        ),
    )
    else -> InfoContent(
        heading = "हमारे बारे में",
        subtitle = "समाज का अपना, भरोसेमंद डिजिटल परिवार।",
        sections = listOf(
            InfoSection(
                "हमारा उद्देश्य",
                paragraph = "Samaj Book समाज के परिवारों के लिए बनाया गया है, ताकि योग्य जीवनसाथी की तलाश अपनों के बीच, सुरक्षित और सम्मानजनक तरीके से हो सके। इसे समाज की सेवा के लिए बनाया गया है, इसलिए यह समाज के सदस्यों के लिए निःशुल्क है।",
            ),
            InfoSection(
                "हम क्या करते हैं",
                bullets = listOf(
                    "एडमिन द्वारा जाँचे गए सदस्य और बायोडाटा।",
                    "संपर्क विवरण केवल इंटरेस्ट स्वीकार होने के बाद।",
                    "समाज की खबरें, कार्यक्रम और सफल कहानियाँ एक जगह।",
                ),
            ),
            InfoSection(
                "जुड़ें",
                paragraph = "आज ही रजिस्टर करें और अपने समाज के परिवार का हिस्सा बनें।",
            ),
        ),
    )
}

@Composable
fun InformationPage(kind: String, onBack: () -> Unit) {
    val content = remember(kind) { infoContent(kind) }
    var openIndex by rememberSaveable(kind) { mutableIntStateOf(-1) }

    LazyColumn(Modifier.fillMaxSize().background(Cream)) {
        item { InfoHero(content.heading, content.subtitle, onBack) }
        item {
            Box(
                Modifier.fillMaxWidth().offset(y = (-40).dp).padding(horizontal = 16.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(Modifier.widthIn(max = 1024.dp).fillMaxWidth()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .softShadow(CardShape)
                            .clip(CardShape)
                            .background(Color.White)
                            .border(1.dp, Sandal, CardShape)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(if (content.faqs.isNotEmpty()) 10.dp else 32.dp),
                    ) {
                        if (content.faqs.isNotEmpty()) {
                            content.faqs.forEachIndexed { index, faq ->
                                val open = openIndex == index
                                PubAccordion(
                                    question = faq.first,
                                    answer = faq.second,
                                    open = open,
                                    onToggle = { openIndex = if (open) -1 else index },
                                    collapsedFill = Cream.copy(alpha = .7f),
                                    questionSize = 18.sp,
                                    questionWeight = FontWeight.Bold,
                                    showDivider = false,
                                )
                            }
                        } else {
                            content.sections.forEach { InfoSectionBlock(it) }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    PubTextLink("← होम पेज", onBack, Modifier.align(Alignment.CenterHorizontally))
                    Spacer(Modifier.navigationBarsPadding().height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoHero(heading: String, subtitle: String, onBack: () -> Unit) {
    val spin = rememberInfiniteTransition(label = "infoMarigold")
    val rotation by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing)),
        label = "infoMarigoldRotation",
    )
    Box(Modifier.fillMaxWidth().heritageHero(pattern = true)) {
        BrandIllustration(
            BrandArt.Marigold,
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 64.dp, y = (-64).dp)
                .size(256.dp)
                .graphicsLayer { rotationZ = rotation },
            alpha = .15f,
            tint = Gold400,
        )
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            ToranGarland(height = 40.dp)
            Spacer(Modifier.height(20.dp))
            Text("॥ श्री गणेशाय नमः ॥", color = Gold300, fontFamily = BrandFont, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                heading,
                modifier = Modifier.padding(horizontal = 24.dp),
                color = Color.White,
                fontFamily = BrandFont,
                fontSize = 30.sp,
                lineHeight = 44.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                subtitle,
                modifier = Modifier.widthIn(max = 640.dp).padding(horizontal = 24.dp),
                color = Kumkum100.copy(alpha = .9f),
                fontSize = 16.sp,
                lineHeight = 25.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            RangoliDivider(light = true)
            Spacer(Modifier.height(80.dp))
        }
        IconButton(
            onClick = onBack,
            modifier = Modifier.statusBarsPadding().padding(6.dp).clip(CircleShape).background(Color.Black.copy(alpha = .25f)),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, localizedText("वापस"), tint = Color.White)
        }
    }
}

@Composable
private fun InfoSectionBlock(section: InfoSection) {
    val body = Ink900.copy(alpha = .85f)
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(4.dp).fillMaxHeight().clip(CircleShape).background(Kumkum600))
            Spacer(Modifier.width(12.dp))
            Text(section.title, color = Kumkum800, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 32.sp)
        }
        Spacer(Modifier.height(10.dp))
        section.paragraph?.let { Text(it, color = body, fontSize = 16.sp, lineHeight = 29.sp) }
        section.bullets.forEachIndexed { index, bullet ->
            Row(Modifier.padding(top = 8.dp)) {
                Box(Modifier.padding(top = 11.dp).size(7.dp).clip(CircleShape).background(Gold500))
                Spacer(Modifier.width(10.dp))
                Text(
                    bullet,
                    color = body,
                    fontSize = 16.sp,
                    lineHeight = 29.sp,
                    fontWeight = if (index in section.boldBullets) FontWeight.Bold else null,
                )
            }
        }
    }
}

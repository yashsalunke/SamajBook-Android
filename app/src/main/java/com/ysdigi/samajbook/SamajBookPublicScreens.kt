package com.ysdigi.samajbook

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.Cream
import com.ysdigi.samajbook.ui.theme.Gold100
import com.ysdigi.samajbook.ui.theme.Gold200
import com.ysdigi.samajbook.ui.theme.Ink100
import com.ysdigi.samajbook.ui.theme.Ink700
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Kumkum50
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Kumkum800
import com.ysdigi.samajbook.ui.theme.Kumkum950
import com.ysdigi.samajbook.ui.theme.Neel100
import com.ysdigi.samajbook.ui.theme.Neel800

@Composable
fun LandingScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onOpenPage: (String) -> Unit,
) {
    val steps = listOf(
        "रजिस्टर करें" to "अपनी सही जानकारी देकर अकाउंट बनाएँ।",
        "एडमिन जाँच" to "समाज की टीम सदस्य और बायोडाटा जाँचती है।",
        "रिश्ते खोजें" to "फ़िल्टर लगाकर योग्य प्रोफ़ाइल देखें।",
        "परिवार जुड़ें" to "पसंद स्वीकार होने पर सुरक्षित संपर्क करें।",
    )
    val faqs = listOf(
        "क्या SamajBook निःशुल्क है?" to "हाँ, समाज के सदस्यों के लिए पंजीकरण और मुख्य सुविधाएँ निःशुल्क हैं।",
        "मेरी फ़ोटो कौन देख सकता है?" to "आपकी अनुमति के बिना निजी फ़ोटो और संपर्क जानकारी नहीं दिखाई जाती।",
        "प्रोफ़ाइल कैसे जाँची जाती है?" to "समाज के अधिकृत एडमिन पंजीकरण और बायोडाटा की जानकारी की समीक्षा करते हैं।",
        "रिश्ता तय होने पर क्या करें?" to "परिवार स्वयं पूरी जाँच-पड़ताल करे और प्रोफ़ाइल की स्थिति अपडेट करे।",
    )
    var openFaq by rememberSaveable { mutableIntStateOf(-1) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Kumkum950, Kumkum800, Kumkum700)))
                    .padding(top = 28.dp, bottom = 38.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1060.dp).align(Alignment.Center).padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("॥ श्री गणेशाय नमः ॥", color = Gold200, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    SamajBookLogo(light = true, tagline = true)
                    Spacer(Modifier.height(24.dp))
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val wide = maxWidth >= 760.dp
                        if (wide) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(36.dp)) {
                                HeroCopy(onRegister, onLogin, true, Modifier.weight(1f))
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(300.dp)) {
                                    SamajBookMark(Modifier.size(190.dp))
                                    Text("साफ़ नीयत, भरोसेमंद रिश्ते", color = Gold100, style = MaterialTheme.typography.titleLarge)
                                }
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                HeroCopy(onRegister, onLogin, false)
                                Spacer(Modifier.height(28.dp))
                                SamajBookMark(Modifier.size(135.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("जाँचे हुए प्रोफ़ाइल", "प्राइवेसी पहले", "निःशुल्क").forEach {
                            StatusPill("✓ $it", background = Color.Black.copy(alpha = .18f), foreground = Gold100)
                        }
                    }
                }
            }
        }

        item {
            Centered {
                HeritageCard(Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(top = 18.dp)) {
                    Text("समाज का भरोसा", modifier = Modifier.fillMaxWidth().padding(top = 18.dp), textAlign = TextAlign.Center, color = Kumkum700, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Stat("500+", "सदस्य")
                        Stat("240+", "बायोडाटा")
                        Stat("35+", "सफल रिश्ते")
                    }
                }
            }
        }

        item {
            Centered {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("चार आसान कदम", color = Kumkum700, fontWeight = FontWeight.Bold)
                    Text("कैसे काम करता है", style = MaterialTheme.typography.headlineLarge, color = Ink900)
                    Spacer(Modifier.height(16.dp))
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        if (maxWidth >= 700.dp) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                steps.forEachIndexed { index, item -> StepCard(index + 1, item.first, item.second, Modifier.weight(1f)) }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                steps.forEachIndexed { index, item -> StepCard(index + 1, item.first, item.second, Modifier.fillMaxWidth()) }
                            }
                        }
                    }
                }
            }
        }

        item {
            Box(Modifier.fillMaxWidth().background(Neel800)) {
                Centered {
                    Column(Modifier.padding(22.dp, 34.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("आपकी प्राइवेसी, हमारी प्राथमिकता", style = MaterialTheme.typography.headlineLarge, color = Color.White, textAlign = TextAlign.Center)
                        Text("आपकी फ़ोटो और नंबर कौन देखे, यह आप तय करते हैं।", color = Neel100, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PrivacyCard("🔒", "फ़ोटो सुरक्षित", "स्वीकृति तक निजी", Modifier.weight(1f))
                            PrivacyCard("✓", "जाँचे सदस्य", "एडमिन सत्यापन", Modifier.weight(1f))
                            PrivacyCard("🛡", "आपका नियंत्रण", "ब्लॉक और रिपोर्ट", Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            Centered {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 32.dp)) {
                    PageTitle("सफल कहानियाँ", "अपनों के बीच शुरू हुए नए सफ़र")
                    Spacer(Modifier.height(14.dp))
                    HeritageCard(Modifier.fillMaxWidth(), containerColor = Kumkum50) {
                        Text("“परिवारों को एक सुरक्षित और अपना मंच मिला। बातचीत सहज रही और दोनों परिवारों ने पूरी जानकारी के साथ निर्णय लिया।”", modifier = Modifier.padding(20.dp), style = MaterialTheme.typography.bodyLarge, color = Ink900)
                    }
                }
            }
        }

        item {
            Centered {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                    PageTitle("अक्सर पूछे जाने वाले सवाल")
                    Spacer(Modifier.height(12.dp))
                    faqs.forEachIndexed { index, faq ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { openFaq = if (openFaq == index) -1 else index },
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            tonalElevation = if (openFaq == index) 5.dp else 1.dp,
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(faq.first, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Ink900)
                                    Icon(Icons.Default.ExpandMore, null, tint = Kumkum700)
                                }
                                if (openFaq == index) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(faq.second, color = Ink700)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Centered {
                DarkHeritagePanel(Modifier.fillMaxWidth().padding(20.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        SamajBookMark(Modifier.size(72.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("आज ही अपना सफ़र शुरू करें", style = MaterialTheme.typography.headlineLarge, color = Color.White, textAlign = TextAlign.Center)
                        Text("अपने समाज के परिवार से जुड़ें।", color = Gold100)
                        Spacer(Modifier.height(18.dp))
                        GoldButton("रजिस्टर करें", onRegister, Modifier.widthIn(min = 220.dp))
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("हमारे बारे में", color = Gold200, modifier = Modifier.clickable { onOpenPage("about") })
                            Text("प्राइवेसी", color = Gold200, modifier = Modifier.clickable { onOpenPage("privacy") })
                            Text("नियम", color = Gold200, modifier = Modifier.clickable { onOpenPage("terms") })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCopy(onRegister: () -> Unit, onLogin: () -> Unit, wide: Boolean, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = if (wide) Alignment.Start else Alignment.CenterHorizontally) {
        StatusPill("धोबी (रजक) समाज का अपना, सुरक्षित मंच", background = Color.Black.copy(alpha = .18f), foreground = Gold200)
        Spacer(Modifier.height(16.dp))
        Text(
            "अपने समाज में, अपनों के बीच जीवनसाथी की तलाश",
            color = Color.White,
            style = MaterialTheme.typography.displayLarge,
            textAlign = if (wide) TextAlign.Start else TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "जाँचे-परखे बायोडाटा, आपके नियंत्रण में प्राइवेसी, और परिवार जैसा अपना समाज।",
            color = Gold100,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = if (wide) TextAlign.Start else TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldButton("रजिस्टर करें", onRegister, Modifier.weight(1f))
            GhostButton("लॉगिन", onLogin, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Centered(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxWidth().widthIn(max = 1060.dp), content = content)
}

@Composable
private fun Stat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = Kumkum700)
        Text(label, color = Ink700, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StepCard(number: Int, title: String, detail: String, modifier: Modifier) {
    HeritageCard(modifier) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(36.dp).background(Kumkum600, CircleShape), contentAlignment = Alignment.Center) {
                Text(number.toString(), color = Color.White, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = Ink900)
                Text(detail, color = Ink700, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun PrivacyCard(icon: String, title: String, detail: String, modifier: Modifier) {
    Column(modifier.background(Color.White.copy(alpha = .08f), RoundedCornerShape(18.dp)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 24.sp)
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(detail, color = Neel100, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
    }
}

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onRegister: () -> Unit,
    onLogin: (phone: String, password: String) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
) {
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }


    AuthFrame(onBack) {
        PageTitle("लॉगिन करें", "अपने SamajBook सदस्य अकाउंट से सुरक्षित लॉगिन करें")
        Spacer(Modifier.height(22.dp))
        SamajBookTextField(
            value = phone,
            onValueChange = { if (it.length <= 14) phone = it.filter(Char::isDigit) },
            label = "मोबाइल नंबर",
            placeholder = "98XXXXXXXX",
            leadingIcon = { Icon(Icons.Default.Phone, null) },
        )
        Spacer(Modifier.height(14.dp))
        SamajBookTextField(
            value = password,
            onValueChange = { password = it },
            label = "पासवर्ड",
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            leadingIcon = { Icon(Icons.Default.Lock, null) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, "पासवर्ड दिखाएँ")
                }
            },
        )
        errorMessage?.let {
            Surface(
                color = Kumkum50,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            ) {
                Text(it, Modifier.padding(12.dp), color = Kumkum800)
            }
        }
        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            if (isLoading) "कनेक्ट हो रहा है…" else "लॉगिन",
            { onLogin(phone, password) },
            Modifier.fillMaxWidth(),
            enabled = !isLoading && phone.length >= 10 && password.length >= 4,
        )
        Spacer(Modifier.height(14.dp))
        Surface(color = Gold100, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onRegister)) {
            Text("नए हैं?  रजिस्टर करें", modifier = Modifier.padding(14.dp), textAlign = TextAlign.Center, color = Kumkum700, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onRegister: (RegistrationInput) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var state by rememberSaveable { mutableStateOf("Maharashtra") }
    var district by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var gotra by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var accepted by rememberSaveable { mutableStateOf(false) }
    val checks = listOf(
        name.isNotBlank(),
        phone.length == 10,
        state.isNotBlank(),
        district.isNotBlank(),
        city.isNotBlank(),
        password.length >= 8,
        confirm == password && confirm.isNotBlank(),
        accepted,
    )
    val completed = checks.count { it }
    val ready = checks.all { it }

    AuthFrame(onBack) {
        PageTitle("नया अकाउंट बनाएँ", "समाज की जानकारी भरें। एडमिन मंज़ूरी के बाद रिश्ते और कार्यक्रम खुलेंगे।")
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("प्रगति", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text((completed * 100 / checks.size).toString() + "%")
        }
        LinearProgressIndicator(
            progress = { completed / checks.size.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = Kumkum600,
            trackColor = Ink100,
        )
        Spacer(Modifier.height(22.dp))
        RegisterLegend("1", "आपके बारे में")
        SamajBookTextField(name, { name = it }, "पूरा नाम")
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(phone, { if (it.length <= 10) phone = it.filter(Char::isDigit) }, "मोबाइल नंबर", placeholder = "10 अंकों का नंबर")
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(email, { email = it }, "ईमेल (ज़रूरी नहीं)")
        Spacer(Modifier.height(22.dp))
        RegisterLegend("2", "समाज और जगह")
        SamajBookTextField(state, { state = it }, "राज्य")
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(district, { district = it }, "ज़िला")
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(city, { city = it }, "शहर / गाँव")
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(gotra, { gotra = it }, "गोत्र (ज़रूरी नहीं)")
        Spacer(Modifier.height(22.dp))
        RegisterLegend("3", "पासवर्ड")
        SamajBookTextField(password, { password = it }, "पासवर्ड", placeholder = "कम से कम 8 अक्षर", visualTransformation = PasswordVisualTransformation())
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(confirm, { confirm = it }, "पासवर्ड दोबारा", visualTransformation = PasswordVisualTransformation())
        Spacer(Modifier.height(22.dp))
        RegisterLegend("4", "सहमति")
        CheckRow(accepted, { accepted = it }, "मैं नियम और प्राइवेसी नीति से सहमत हूँ")
        errorMessage?.let {
            Surface(
                color = Kumkum50,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
                Text(it, Modifier.padding(12.dp), color = Kumkum800)
            }
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            if (isLoading) "अकाउंट बन रहा है…" else "अकाउंट बनाएँ",
            {
                onRegister(
                    RegistrationInput(
                        name = name,
                        phone = phone,
                        email = email,
                        password = password,
                        passwordConfirmation = confirm,
                        state = state,
                        district = district,
                        city = city,
                        gotra = gotra,
                    ),
                )
            },
            Modifier.fillMaxWidth(),
            ready && !isLoading,
        )
        Spacer(Modifier.height(12.dp))
        Text("पहले से अकाउंट है? लॉगिन करें", modifier = Modifier.fillMaxWidth().clickable(onClick = onLogin), textAlign = TextAlign.Center, color = Kumkum700, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RegisterLegend(number: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
        Box(Modifier.size(32.dp).background(Kumkum700, CircleShape), contentAlignment = Alignment.Center) {
            Text(number, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(9.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = Ink900)
    }
}

@Composable
private fun AuthFrame(onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Kumkum950, Kumkum800, Cream))),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).verticalScroll(rememberScrollState()).padding(18.dp, 24.dp, 18.dp, 40.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "वापस", tint = Color.White) }
                SamajBookLogo(light = true)
            }
            Spacer(Modifier.height(24.dp))
            HeritageCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), content = content)
            }
        }
    }
}

@Composable
fun InformationPage(kind: String, onBack: () -> Unit) {
    val (title, subtitle, sections) = when (kind) {
        "privacy" -> Triple(
            "गोपनीयता नीति",
            "आपकी जानकारी कैसे सुरक्षित है",
            listOf(
                "हम कौन सी जानकारी लेते हैं" to "नाम, फ़ोन नंबर, शहर, गोत्र, बायोडाटा विवरण और आपकी अपलोड की गई फ़ोटो।",
                "आपकी प्राइवेसी" to "संपर्क नंबर और निजी फ़ोटो आपकी अनुमति और स्वीकार किए गए इंटरेस्ट तक सुरक्षित रहते हैं।",
                "आपके अधिकार" to "आप अपनी जानकारी देख, सुधार और हटा सकते हैं। अकाउंट हटाने पर संबंधित डेटा हटाने की प्रक्रिया शुरू होती है।",
                "सुरक्षा और शिकायत" to "पासवर्ड सुरक्षित रूप से संग्रहीत होते हैं। शिकायत के लिए अधिकृत एडमिन से संपर्क करें।",
            ),
        )
        "terms" -> Triple(
            "नियम और शर्तें",
            "समाज के सुरक्षित और सम्मानजनक उपयोग के नियम",
            listOf(
                "पात्रता" to "पंजीकरण के लिए लड़की की न्यूनतम आयु 18 वर्ष और लड़के की 21 वर्ष है।",
                "सही जानकारी" to "फ़ोटो और बायोडाटा की जानकारी सही, वर्तमान और आपकी अपनी होनी चाहिए।",
                "व्यवहार" to "परेशान करना, अभद्र भाषा, धोखाधड़ी या पैसे की माँग सख़्त वर्जित है।",
                "रिश्ते की ज़िम्मेदारी" to "SamajBook परिचय का माध्यम है; अंतिम निर्णय से पहले परिवार स्वयं पूरी जाँच करे।",
            ),
        )
        "faq" -> Triple(
            "मदद चाहिए?",
            "अक्सर पूछे जाने वाले सवाल",
            listOf(
                "अकाउंट कब खुलेगा?" to "पंजीकरण के बाद एडमिन जाँच पूरी होने पर सदस्य सुविधाएँ खुलती हैं।",
                "बायोडाटा कैसे बनाएँ?" to "प्रोफ़ाइल में ‘मेरा बायोडाटा’ खोलें और सभी चरण पूरे करें।",
                "संपर्क कब दिखता है?" to "रिश्ते की पसंद स्वीकार होने के बाद परिवारों को संपर्क विकल्प मिलते हैं।",
            ),
        )
        else -> Triple(
            "हमारे बारे में",
            "धोबी (रजक) समाज का अपना डिजिटल परिवार",
            listOf(
                "हमारा उद्देश्य" to "योग्य जीवनसाथी की तलाश को अपनों के बीच सुरक्षित, सरल और सम्मानजनक बनाना।",
                "हम क्या करते हैं" to "जाँचे हुए सदस्य, सुरक्षित बायोडाटा, समाज समाचार, कार्यक्रम और परिवारों के बीच संवाद।",
                "हमारा वादा" to "प्राइवेसी पहले, साफ़ जानकारी और समाज के हित में जिम्मेदार संचालन।",
            ),
        )
    }

    LazyColumn(Modifier.fillMaxSize().background(Cream), contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Kumkum950, Kumkum700))).padding(18.dp, 24.dp)) {
                Column(Modifier.fillMaxWidth().widthIn(max = 860.dp).align(Alignment.Center)) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "वापस", tint = Color.White) }
                    SamajBookLogo(light = true)
                    Spacer(Modifier.height(18.dp))
                    Text(title, style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text(subtitle, color = Gold100)
                }
            }
        }
        items(sections) { section ->
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                HeritageCard(Modifier.fillMaxWidth().widthIn(max = 860.dp).padding(horizontal = 18.dp, vertical = 7.dp)) {
                    Column(Modifier.padding(18.dp)) {
                        Text(section.first, style = MaterialTheme.typography.titleLarge, color = Ink900)
                        Spacer(Modifier.height(6.dp))
                        Text(section.second, color = Ink700)
                    }
                }
            }
        }
    }
}

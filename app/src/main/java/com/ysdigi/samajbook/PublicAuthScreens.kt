package com.ysdigi.samajbook

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.DisplayFontFamily
import com.ysdigi.samajbook.ui.theme.Gold200
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold400
import com.ysdigi.samajbook.ui.theme.Gold50
import com.ysdigi.samajbook.ui.theme.Gold500
import com.ysdigi.samajbook.ui.theme.Ink100
import com.ysdigi.samajbook.ui.theme.Ink200
import com.ysdigi.samajbook.ui.theme.Ink300
import com.ysdigi.samajbook.ui.theme.Ink50
import com.ysdigi.samajbook.ui.theme.Ink500
import com.ysdigi.samajbook.ui.theme.Ink700
import com.ysdigi.samajbook.ui.theme.Ink800
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Ink950
import com.ysdigi.samajbook.ui.theme.Kumkum100
import com.ysdigi.samajbook.ui.theme.Kumkum500
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Kumkum900
import com.ysdigi.samajbook.ui.theme.Rose200
import com.ysdigi.samajbook.ui.theme.Rose50
import com.ysdigi.samajbook.ui.theme.Tulsi

// ===========================================================================
// Login / Register (auth/layout.blade.php)
// ===========================================================================

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onRegister: () -> Unit,
    onLogin: (phone: String, password: String) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onOpenPage: ((String) -> Unit)? = null,
) {
    var phone by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    AuthFrame(onBack, onHelp = onOpenPage?.let { open -> { open("faq") } }) {
        AuthHeader(
            icon = Icons.AutoMirrored.Filled.Login,
            iconBrush = Brush.linearGradient(listOf(Kumkum700, Kumkum500)),
            ring = Gold300,
            iconTint = Color.White,
            title = "लॉगिन करें",
            subtitle = "अपने फ़ोन नंबर और पासवर्ड से अंदर आएँ",
        )
        Spacer(Modifier.height(20.dp))
        errorMessage?.let {
            AuthError(it)
            Spacer(Modifier.height(16.dp))
        }
        SamajBookTextField(
            value = phone,
            onValueChange = { if (it.length <= 14) phone = it.filter(Char::isDigit) },
            label = "मोबाइल नंबर",
            placeholder = "98XXXXXXXX",
            leadingIcon = { Icon(Icons.Default.Phone, null, tint = Ink500) },
        )
        FieldHelp("10 अंकों का मोबाइल नंबर")
        Spacer(Modifier.height(14.dp))
        SamajBookTextField(
            value = password,
            onValueChange = { password = it },
            label = "पासवर्ड",
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            leadingIcon = { Icon(Icons.Default.Lock, null, tint = Ink500) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        localizedText(if (showPassword) "पासवर्ड छिपाएँ" else "पासवर्ड दिखाएँ"),
                        tint = Ink500,
                    )
                }
            },
        )
        Spacer(Modifier.height(22.dp))
        PubBigButton(
            if (isLoading) "कनेक्ट हो रहा है…" else "लॉगिन",
            { onLogin(phone, password) },
            Modifier.fillMaxWidth(),
            PubButtonStyle.Primary,
            enabled = !isLoading && phone.length >= 10 && password.length >= 4,
            trailingIcon = if (isLoading) null else Icons.AutoMirrored.Filled.ArrowForward,
        )
        Spacer(Modifier.height(16.dp))
        AuthFooterBox(Gold50, Gold200, "नए हैं?", "रजिस्टर करें", 14.sp, onRegister)
    }
}

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onRegister: (RegistrationInput) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onOpenPage: ((String) -> Unit)? = null,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    // Stored values are the website's English keys (BiodataOptions::states / Districts); empty = "चुनें".
    var state by rememberSaveable { mutableStateOf("") }
    var district by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var gotra by rememberSaveable { mutableStateOf("") }
    var ref1Name by rememberSaveable { mutableStateOf("") }
    var ref1Phone by rememberSaveable { mutableStateOf("") }
    var ref2Name by rememberSaveable { mutableStateOf("") }
    var ref2Phone by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var accepted by rememberSaveable { mutableStateOf(false) }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }
    val checks = listOf(
        name.isNotBlank(),
        phone.length == 10,
        state.isNotBlank(),
        district.isNotBlank(),
        city.isNotBlank(),
        ref1Name.isNotBlank(),
        ref1Phone.isValidReferencePhone() && ref1Phone != phone,
        ref2Name.isNotBlank(),
        ref2Phone.isValidReferencePhone() && ref2Phone != phone && ref2Phone != ref1Phone,
        password.length >= 8,
        confirm == password && confirm.isNotBlank(),
        accepted,
    )
    val completed = checks.count { it }
    val ready = checks.all { it }
    // Display-only password strength (site: length, mixed case, digit, symbol).
    val strength = remember(password) {
        var score = 0
        if (password.length >= 8) score++
        if (password.any(Char::isUpperCase) && password.any(Char::isLowerCase)) score++
        if (password.any(Char::isDigit)) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        score
    }
    val progress by animateFloatAsState(completed / checks.size.toFloat(), label = "registerProgress")

    AuthFrame(onBack, onHelp = onOpenPage?.let { open -> { open("faq") } }) {
        AuthHeader(
            icon = Icons.Default.PersonAdd,
            iconBrush = Brush.linearGradient(listOf(Gold500, Gold300)),
            ring = Kumkum600,
            iconTint = Kumkum900,
            title = "नया अकाउंट बनाएँ",
            subtitle = "एडमिन अप्रूवल के बाद आप पूरा ऐप इस्तेमाल कर पाएँगे",
            shadowColor = Gold500,
            shadowSpotAlpha = .30f,
        )
        Spacer(Modifier.height(16.dp))
        Column(
            Modifier.fillMaxWidth().clip(PubCardRadius16).background(Gold50).border(1.dp, Gold200, PubCardRadius16).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                "अकाउंट बनाइए, फिर एडमिन उसकी जाँच करेंगे।",
                "मंज़ूरी के बाद अपना बायोडाटा बनाइए।",
                "बायोडाटा की भी जाँच होती है, उसके बाद वह सबको दिखता है।",
            ).forEachIndexed { index, line ->
                Row {
                    MaterialText("${index + 1}.", modifier = Modifier.width(20.dp), color = Kumkum700, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(line, color = Ink900, fontSize = 14.sp, lineHeight = 21.sp)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("प्रगति", color = Ink900, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            MaterialText((completed * 100 / checks.size).toString() + "%", color = Ink800, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Ink100)) {
            Box(
                Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(Gold400, Kumkum600))),
            )
        }

        RegisterLegend("1", "आपके बारे में")
        SamajBookTextField(name, { name = it }, "पूरा नाम")
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(
            phone,
            { if (it.length <= 10) phone = it.filter(Char::isDigit) },
            "मोबाइल नंबर",
            placeholder = "98XXXXXXXX",
            leadingIcon = { Icon(Icons.Default.Phone, null, tint = Ink500) },
        )
        FieldHelp("10 अंकों का मोबाइल नंबर")
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(email, { email = it }, "ईमेल (ज़रूरी नहीं)")

        RegisterLegend("2", "पासवर्ड")
        SamajBookTextField(
            password,
            { password = it },
            "पासवर्ड",
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { PasswordEye(showPassword) { showPassword = !showPassword } },
        )
        FieldHelp("कम से कम 8 अक्षर")
        if (password.isNotEmpty()) {
            PasswordStrength(strength)
        }
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(
            confirm,
            { confirm = it },
            "पासवर्ड दोबारा",
            visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { PasswordEye(showConfirm) { showConfirm = !showConfirm } },
        )
        if (confirm.isNotEmpty()) {
            val matches = confirm == password
            MaterialText(
                (if (matches) "✓ " else "✗ ") + localizedText(if (matches) "मिल गया" else "मेल नहीं खाते"),
                modifier = Modifier.padding(top = 6.dp),
                color = if (matches) Tulsi else Kumkum600,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        RegisterLegend("3", "समाज व स्थान की जानकारी")
        SamajBookTextField(gotra, { gotra = it }, localizedText("गोत्र / उपजाति"))
        FieldHelp("अपनी जाति/उपजाति")
        Spacer(Modifier.height(12.dp))
        val isEnglish = LocalAppLanguage.current == AppLanguage.English
        PubSelectField(
            label = "राज्य",
            value = state,
            options = PubStates,
            optionLabel = { if (isEnglish) it else PubStateHindi[it] ?: it },
            onSelect = { picked ->
                if (picked != state) {
                    state = picked
                    district = ""
                }
            },
        )
        Spacer(Modifier.height(12.dp))
        PubSelectField(
            label = "ज़िला",
            value = district,
            options = PubDistrictsByState[state].orEmpty(),
            optionLabel = { it },
            onSelect = { district = it },
            enabled = state.isNotBlank(),
        )
        Spacer(Modifier.height(12.dp))
        SamajBookTextField(city, { city = it }, localizedText("शहर / गाँव"))

        RegisterLegend("4", "समाज के दो परिचित")
        Text("एडमिन पहचान के लिए इनसे बात कर सकते हैं। यह जानकारी सिर्फ़ एडमिन देखते हैं।", color = Ink700, fontSize = 14.sp, lineHeight = 21.sp)
        listOf(
            Triple(1, ref1Name to ref1Phone, Pair<(String) -> Unit, (String) -> Unit>({ ref1Name = it }, { ref1Phone = it })),
            Triple(2, ref2Name to ref2Phone, Pair<(String) -> Unit, (String) -> Unit>({ ref2Name = it }, { ref2Phone = it })),
        ).forEach { (number, values, setters) ->
            Spacer(Modifier.height(12.dp))
            SamajBookTextField(values.first, setters.first, localizedText("परिचित :n का नाम").replace(":n", number.toString()))
            Spacer(Modifier.height(12.dp))
            SamajBookTextField(
                values.second,
                { if (it.length <= 10) setters.second(it.filter(Char::isDigit)) },
                localizedText("परिचित :n का मोबाइल").replace(":n", number.toString()),
                placeholder = "98XXXXXXXX",
                leadingIcon = { Icon(Icons.Default.Phone, null, tint = Ink500) },
            )
        }
        if ((ref1Phone.length == 10 && ref1Phone == phone) || (ref2Phone.length == 10 && (ref2Phone == phone || ref2Phone == ref1Phone))) {
            MaterialText(
                "✗ " + localizedText("परिचितों के नंबर आपके और एक-दूसरे के नंबर से अलग होने चाहिए"),
                modifier = Modifier.padding(top = 6.dp),
                color = Kumkum600,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        RegisterLegend("5", "सहमति")
        Box(
            Modifier
                .fillMaxWidth()
                .clip(PubCardRadius16)
                .background(Ink50.copy(alpha = .7f))
                .border(1.dp, Ink100, PubCardRadius16)
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            ConsentRow(accepted, { accepted = it }, onOpenPage)
        }
        errorMessage?.let {
            Spacer(Modifier.height(14.dp))
            AuthError(it)
        }
        Spacer(Modifier.height(20.dp))
        PubBigButton(
            if (isLoading) "अकाउंट बन रहा है…" else "रजिस्टर करें",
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
                        ref1Name = ref1Name.trim(),
                        ref1Phone = ref1Phone,
                        ref2Name = ref2Name.trim(),
                        ref2Phone = ref2Phone,
                    ),
                )
            },
            Modifier.fillMaxWidth(),
            PubButtonStyle.Gold,
            enabled = ready && !isLoading,
            trailingIcon = if (isLoading) null else Icons.AutoMirrored.Filled.ArrowForward,
        )
        Spacer(Modifier.height(16.dp))
        AuthFooterBox(Ink50, Ink100, "पहले से अकाउंट है?", "लॉगिन", 16.sp, onLogin)
    }
}

/** Mirrors the website's RegisterRequest rule for reference numbers: `^[6-9][0-9]{9}$`. */
private fun String.isValidReferencePhone(): Boolean = length == 10 && first() in '6'..'9' && all(Char::isDigit)

@Composable
private fun PasswordEye(visible: Boolean, onToggle: () -> Unit) {
    IconButton(onClick = onToggle) {
        Icon(
            if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
            localizedText(if (visible) "पासवर्ड छिपाएँ" else "पासवर्ड दिखाएँ"),
            tint = Ink500,
        )
    }
}

@Composable
private fun PasswordStrength(score: Int) {
    val colors = listOf(Color(0xFFC8273A), Color(0xFFEE9E0A), Color(0xFFF9B81C), Color(0xFF2F7D57))
    val labels = listOf("कमज़ोर", "ठीक-ठाक", "अच्छा", "मज़बूत")
    val level = (score - 1).coerceIn(0, 3)
    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(4) { i ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(if (i < score) colors[level] else Ink100),
                )
            }
        }
        // Website shows no label for a zero score.
        if (score > 0) {
            Text(labels[level], modifier = Modifier.padding(top = 4.dp), color = colors[level], fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Website consent label: "मैं [नियम व शर्तें] और [गोपनीयता नीति] से सहमत हूँ…" with inline page links. */
@Composable
private fun ConsentRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit, onOpenPage: ((String) -> Unit)?) {
    val prefix = localizedText("मैं")
    val terms = localizedText("नियम व शर्तें")
    val and = localizedText("और")
    val privacy = localizedText("गोपनीयता नीति")
    val suffix = localizedText("से सहमत हूँ और अपनी जानकारी के उपयोग की अनुमति देता/देती हूँ।")
    val linkStyle = SpanStyle(fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline)
    val label = buildAnnotatedString {
        append(prefix)
        append(" ")
        if (onOpenPage != null) {
            withLink(LinkAnnotation.Clickable("terms", TextLinkStyles(linkStyle)) { onOpenPage("terms") }) { append(terms) }
        } else {
            withStyle(linkStyle) { append(terms) }
        }
        append(" ")
        append(and)
        append(" ")
        if (onOpenPage != null) {
            withLink(LinkAnnotation.Clickable("privacy", TextLinkStyles(linkStyle)) { onOpenPage("privacy") }) { append(privacy) }
        } else {
            withStyle(linkStyle) { append(privacy) }
        }
        append(" ")
        append(suffix)
    }
    Row(verticalAlignment = Alignment.Top) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = Kumkum600, uncheckedColor = Ink300),
        )
        MaterialText(
            label,
            modifier = Modifier.weight(1f).padding(top = 12.dp, end = 4.dp),
            color = Ink900,
            fontSize = 16.sp,
            lineHeight = 24.sp,
        )
    }
}

/** Website `<select class="input">` with a "चुनें" placeholder. */
@Composable
internal fun PubSelectField(
    label: String,
    value: String,
    options: List<String>,
    optionLabel: (String) -> String,
    onSelect: (String) -> Unit,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Column(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.padding(bottom = 4.dp), color = Ink800, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
        Box {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .graphicsLayer { alpha = if (enabled) 1f else .6f }
                    .clip(shape)
                    .background(Color.White)
                    .border(1.dp, if (expanded) Kumkum500 else Ink200, shape)
                    .clickable(enabled = enabled, role = Role.DropdownList) { expanded = true }
                    .padding(start = 16.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MaterialText(
                    if (value.isBlank()) localizedText("चुनें") else optionLabel(value),
                    modifier = Modifier.weight(1f),
                    color = if (value.isBlank()) Ink500 else Ink950,
                    fontSize = 16.sp,
                    maxLines = 1,
                )
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Ink700)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 360.dp).background(Color.White),
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            MaterialText(
                                optionLabel(option),
                                color = Ink900,
                                fontWeight = if (option == value) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(option)
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun FieldHelp(text: String) {
    Text(text, modifier = Modifier.padding(top = 4.dp, start = 4.dp), color = Ink700, fontSize = 14.sp, lineHeight = 20.sp)
}

@Composable
private fun AuthHeader(
    icon: ImageVector,
    iconBrush: Brush,
    ring: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    shadowColor: Color = Kumkum500,
    shadowSpotAlpha: Float = .40f,
) {
    val shape = PubCardRadius16
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(48.dp)
                .glowShadow(shadowColor, shape = shape, elevation = 8.dp, spotAlpha = shadowSpotAlpha)
                .clip(shape)
                .background(iconBrush)
                .border(2.dp, ring, shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink900, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp)
            Text(subtitle, color = Ink800, fontSize = 16.sp, lineHeight = 23.sp)
        }
    }
}

@Composable
internal fun AuthError(message: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Rose50)
            .border(1.dp, Rose200, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = PubRose800, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(message, color = PubRose800, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AuthFooterBox(background: Color, ring: Color, prompt: String, link: String, fontSize: TextUnit, onClick: () -> Unit) {
    val promptText = localizedText(prompt)
    val linkText = localizedText(link)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(PubCardRadius16)
            .background(background)
            .border(1.dp, ring, PubCardRadius16)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        MaterialText(
            buildAnnotatedString {
                append(promptText)
                append(" ")
                withStyle(SpanStyle(color = Kumkum700, fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline)) {
                    append(linkText)
                }
            },
            color = Ink800,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun RegisterLegend(number: String, title: String) {
    Column(Modifier.fillMaxWidth().padding(top = 24.dp)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Ink100))
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(Kumkum700).border(2.dp, Gold300, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                MaterialText(number, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Text(title, color = Ink900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun AuthFrame(
    onBack: () -> Unit,
    onHelp: (() -> Unit)? = null,
    tagline: String = "अपना समाज, अपनी पहचान",
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .pubPaper()
            .verticalScroll(rememberScrollState()),
    ) {
        // Heritage panel (.hr-hero + .hr-pattern) with the toran flush at the top.
        Box(Modifier.fillMaxWidth().heritageHero(pattern = true)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                ToranGarland(height = 44.dp)
                Spacer(Modifier.height(14.dp))
                SamajBookLogo(light = true, tagline = true, markSize = 48.dp)
                Spacer(Modifier.height(12.dp))
                Text(
                    tagline,
                    modifier = Modifier.padding(horizontal = 24.dp),
                    color = Kumkum100.copy(alpha = .9f),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                )
                // 56dp bottom padding + 32dp the card overlaps into the panel.
                Spacer(Modifier.height(88.dp))
            }
            IconButton(
                onClick = onBack,
                modifier = Modifier.statusBarsPadding().padding(6.dp).clip(CircleShape).background(Color.Black.copy(alpha = .25f)),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, localizedText("वापस"), tint = Color.White)
            }
        }
        Box(
            Modifier.fillMaxWidth().offset(y = (-32).dp).padding(horizontal = 16.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(Modifier.widthIn(max = 448.dp).fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .glowShadow(shape = CardShape, elevation = 14.dp, spotAlpha = .30f, ambientAlpha = .15f)
                        .clip(CardShape)
                        .background(Color.White)
                        .drawBehind { drawRect(Gold400, size = Size(size.width, 4.dp.toPx())) }
                        .padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 20.dp),
                    content = content,
                )
                Spacer(Modifier.height(12.dp))
                // Website: "← होम पेज · मदद चाहिए?" (min-h-11 underlined links, ink-800).
                Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                    PubTextLink("← होम पेज", onBack, color = Ink800, fontWeight = FontWeight.Normal)
                    if (onHelp != null) {
                        MaterialText("·", color = Ink800, fontSize = 16.sp)
                        PubTextLink("मदद चाहिए?", onHelp, color = Ink800, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.navigationBarsPadding().height(8.dp))
    }
}

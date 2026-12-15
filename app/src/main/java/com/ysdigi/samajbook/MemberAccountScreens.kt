package com.ysdigi.samajbook

import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.*
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// ACCOUNT STATUS (website account/status.blade.php, rendered in the auth layout)
// ---------------------------------------------------------------------------

@Composable
fun AccountStatusScreen(user: DemoUser, onBack: () -> Unit, onLogout: () -> Unit) {
    AuthFrame(onBack = onBack, tagline = "आपके अकाउंट की स्थिति") {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            when (user.status) {
                "rejected" -> {
                    StatusIllustration(Kumkum50, Kumkum100.copy(alpha = .6f)) {
                        Canvas(Modifier.size(80.dp)) { drawRejectedDoc() }
                    }
                    StatusPill(localizedText("अस्वीकृत"), BadgeTone.Bad)
                    StatusTitle("आपकी रिक्वेस्ट अस्वीकार हुई")
                    Spacer(Modifier.height(12.dp))
                    Text(localizedText("कारण") + ":", color = Ink800, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    // The mobile API's MemberResource has no reject_reason, so the website fallback is shown.
                    val shape = RoundedCornerShape(12.dp)
                    Text(
                        "कोई कारण नहीं बताया गया।",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(Rose50)
                            .border(1.dp, Rose200, shape)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        color = Rose900,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    StatusBody("सही जानकारी के साथ एडमिन से संपर्क करें।", Ink800)
                }
                "blocked" -> {
                    StatusIllustration(Ink50, Ink100.copy(alpha = .6f)) {
                        Canvas(Modifier.size(80.dp)) { drawLock() }
                    }
                    StatusPill(localizedText("ब्लॉक"), BadgeTone.Ink)
                    StatusTitle("आपका अकाउंट ब्लॉक है")
                    Spacer(Modifier.height(12.dp))
                    StatusBody("अधिक जानकारी के लिए एडमिन से संपर्क करें।", Ink800)
                }
                else -> {
                    val spin = rememberInfiniteTransition(label = "statusMarigold")
                    val rotation by spin.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(tween(90_000, easing = LinearEasing)),
                        label = "statusMarigoldRotation",
                    )
                    StatusIllustration(Gold100, Gold100.copy(alpha = .6f)) {
                        BrandIllustration(BrandArt.Diya, Modifier.width(80.dp).height(64.dp))
                        BrandIllustration(
                            BrandArt.Marigold,
                            Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .size(28.dp)
                                .graphicsLayer { rotationZ = rotation },
                            tint = Gold500,
                        )
                    }
                    StatusPill(localizedText("अप्रूवल बाकी"), BadgeTone.Warn)
                    StatusTitle("नमस्ते, ${user.name}")
                    Spacer(Modifier.height(12.dp))
                    StatusBody("एडमिन की मंज़ूरी के बाद आप पूरा ऐप इस्तेमाल कर पाएँगे", Ink900)
                    Spacer(Modifier.height(4.dp))
                    StatusBody("अप्रूव होते ही आपको सूचना मिलेगी।", Ink800)
                    Spacer(Modifier.height(24.dp))
                    PendingSteps()
                }
            }
            Spacer(Modifier.height(28.dp))
            GhostButton("लॉगआउट", onLogout, Modifier.fillMaxWidth().heightIn(min = 48.dp))
        }
    }
}

/** 112dp tinted disc with an 8dp translucent ring (`ring-8`) behind the illustration. */
@Composable
private fun StatusIllustration(
    fill: Color,
    ring: Color,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    Box(
        Modifier
            .padding(top = 8.dp, bottom = 20.dp)
            .size(112.dp)
            .drawBehind {
                val r = size.minDimension / 2f
                drawCircle(ring, radius = r + 4.dp.toPx(), style = Stroke(8.dp.toPx()))
                drawCircle(fill, radius = r)
            },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
private fun StatusTitle(text: String) {
    Text(
        text,
        modifier = Modifier.padding(top = 12.dp),
        color = Ink900,
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 31.sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun StatusBody(text: String, color: Color) {
    Text(text, color = color, fontSize = 16.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
}

/** Website 3-step list: done (tulsi check), in progress (pulsing gold "2"), upcoming (dimmed "3"). */
@Composable
private fun PendingSteps() {
    val pulse = rememberInfiniteTransition(label = "statusPing")
    val ping by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_000, easing = LinearEasing), RepeatMode.Restart),
        label = "statusPingProgress",
    )
    Column(
        Modifier.widthIn(max = 320.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StepLine("रजिस्टर हो गया", Ink900, FontWeight.SemiBold) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(Tulsi), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        StepLine("एडमिन जाँच जारी", Ink900, FontWeight.SemiBold) {
            Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(32.dp)
                        .graphicsLayer {
                            val scale = 1f + ping
                            scaleX = scale
                            scaleY = scale
                            alpha = 1f - ping
                        }
                        .clip(CircleShape)
                        .background(Gold400.copy(alpha = .5f)),
                )
                Box(Modifier.size(32.dp).clip(CircleShape).background(Gold400), contentAlignment = Alignment.Center) {
                    Text("2", color = Ink950, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        StepLine("पूरा एक्सेस", Ink800, FontWeight.Normal, Modifier.graphicsLayer { alpha = .6f }) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(Sandal), contentAlignment = Alignment.Center) {
                Text("3", color = Ink700, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StepLine(
    label: String,
    color: Color,
    weight: FontWeight,
    modifier: Modifier = Modifier,
    marker: @Composable () -> Unit,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        marker()
        Spacer(Modifier.width(12.dp))
        Text(label, color = color, fontSize = 14.sp, fontWeight = weight)
    }
}

/** Website rejected SVG (96×96 viewBox): cream document with rose lines and a red X badge. */
private fun DrawScope.drawRejectedDoc() {
    val u = size.width / 96f
    val red = Color(0xFFB8262B)
    drawRoundRect(Color(0xFFFFF9EF), Offset(22 * u, 14 * u), Size(52 * u, 68 * u), CornerRadius(8 * u))
    drawRoundRect(red, Offset(22 * u, 14 * u), Size(52 * u, 68 * u), CornerRadius(8 * u), style = Stroke(3 * u))
    val line = Color(0xFFFFBDB8)
    listOf(34f to 62f, 34f to 62f, 34f to 50f).forEachIndexed { i, (x1, x2) ->
        val y = (34 + i * 12) * u
        drawLine(line, Offset(x1 * u, y), Offset(x2 * u, y), 4 * u, StrokeCap.Round)
    }
    drawCircle(red, 16 * u, Offset(68 * u, 68 * u))
    drawLine(Color.White, Offset(62 * u, 62 * u), Offset(74 * u, 74 * u), 3.5f * u, StrokeCap.Round)
    drawLine(Color.White, Offset(74 * u, 62 * u), Offset(62 * u, 74 * u), 3.5f * u, StrokeCap.Round)
}

/** Website blocked SVG: maroon padlock with a gold keyhole. */
private fun DrawScope.drawLock() {
    val u = size.width / 96f
    val maroon = Color(0xFF96202A)
    val gold = Color(0xFFFBBF24)
    // Shackle: M30 42 V32 a18 18 0 0 1 36 0 v10
    drawLine(maroon, Offset(30 * u, 42 * u), Offset(30 * u, 32 * u), 5 * u, StrokeCap.Round)
    drawLine(maroon, Offset(66 * u, 32 * u), Offset(66 * u, 42 * u), 5 * u, StrokeCap.Round)
    drawArc(
        maroon,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(30 * u, 14 * u),
        size = Size(36 * u, 36 * u),
        style = Stroke(5 * u, cap = StrokeCap.Round),
    )
    drawRoundRect(maroon, Offset(20 * u, 42 * u), Size(56 * u, 40 * u), CornerRadius(9 * u))
    drawCircle(gold, 6 * u, Offset(48 * u, 60 * u))
    drawLine(gold, Offset(48 * u, 64 * u), Offset(48 * u, 72 * u), 4 * u, StrokeCap.Round)
}

// ---------------------------------------------------------------------------
// EDIT PROFILE (website profile/edit.blade.php; avatar upload not offered)
// ---------------------------------------------------------------------------

@Composable
fun EditProfileScreen(
    user: DemoUser,
    focusPassword: Boolean,
    onSave: suspend (ProfileUpdateInput) -> DemoUser,
    onSaved: (DemoUser) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf(user.name) }
    var email by rememberSaveable { mutableStateOf(user.email) }
    var gotra by rememberSaveable { mutableStateOf(user.gotra) }
    var state by rememberSaveable { mutableStateOf(user.state.takeIf { it in PubStates }.orEmpty()) }
    var district by rememberSaveable {
        mutableStateOf(user.district.takeIf { PubDistrictsByState[user.state].orEmpty().contains(it) }.orEmpty())
    }
    var city by rememberSaveable { mutableStateOf(user.city) }
    var area by rememberSaveable { mutableStateOf(user.area) }
    // Passwords stay out of the saved-instance bundle.
    var currentPassword by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showPasswords by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val passwordSection = remember { BringIntoViewRequester() }
    val savedText = localizedText("प्रोफ़ाइल अपडेट हो गई।")

    LaunchedEffect(focusPassword) {
        if (focusPassword) passwordSection.bringIntoView()
    }

    val ready = name.isNotBlank() && state.isNotBlank() && district.isNotBlank() && city.isNotBlank() && !saving
    fun save() {
        saving = true
        errorMessage = null
        fieldErrors = emptyMap()
        scope.launch {
            runCatching {
                onSave(
                    ProfileUpdateInput(
                        name = name,
                        email = email,
                        gotra = gotra,
                        state = state,
                        district = district,
                        city = city,
                        area = area,
                        currentPassword = currentPassword,
                        password = password,
                        passwordConfirmation = confirm,
                    ),
                )
            }.onSuccess { updated ->
                Toast.makeText(context, savedText, Toast.LENGTH_SHORT).show()
                onSaved(updated)
            }.onFailure { failure ->
                val errors = (failure as? SamajBookApiException)?.fieldErrors.orEmpty()
                fieldErrors = errors
                // Field messages show under their inputs; the banner covers anything else.
                errorMessage = if (errors.keys.all { it in EDITABLE_FIELDS }) {
                    if (errors.isEmpty()) failure.message ?: CONNECT_ERROR else null
                } else {
                    errors.entries.first { it.key !in EDITABLE_FIELDS }.value
                }
            }
            saving = false
        }
    }

    val passwordTransform = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation()
    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column {
            Text(
                "← " + localizedText("वापस"),
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .clickable(role = Role.Button, onClick = onBack)
                    .padding(vertical = 8.dp),
                color = Ink700,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline,
            )
            Text("प्रोफ़ाइल एडिट", color = Ink900, fontSize = 24.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFontFamily)
        }
        errorMessage?.let { AuthError(it) }
        HeritageCard(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
            SectionHeading("आपकी जानकारी")
            Spacer(Modifier.height(12.dp))
            SamajBookTextField(name, { name = it }, requiredLabel("पूरा नाम"), error = fieldErrors["name"])
            Spacer(Modifier.height(12.dp))
            SamajBookTextField(email, { email = it.trim() }, "ईमेल (ज़रूरी नहीं)", error = fieldErrors["email"])
            Spacer(Modifier.height(12.dp))
            SamajBookTextField(gotra, { gotra = it }, "गोत्र / उपजाति", error = fieldErrors["gotra"])
            FieldHelp("अपनी जाति/उपजाति")
            Spacer(Modifier.height(12.dp))
            val isEnglish = LocalAppLanguage.current == AppLanguage.English
            PubSelectField(
                label = requiredLabel("राज्य"),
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
            fieldErrors["state"]?.let { FieldError(it) }
            Spacer(Modifier.height(12.dp))
            PubSelectField(
                label = requiredLabel("ज़िला"),
                value = district,
                options = PubDistrictsByState[state].orEmpty(),
                optionLabel = { it },
                onSelect = { district = it },
                enabled = state.isNotBlank(),
            )
            fieldErrors["district"]?.let { FieldError(it) }
            Spacer(Modifier.height(12.dp))
            SamajBookTextField(city, { city = it }, requiredLabel("शहर / गाँव"), error = fieldErrors["city"])
            Spacer(Modifier.height(12.dp))
            SamajBookTextField(area, { area = it }, "क्षेत्र / मोहल्ला", error = fieldErrors["area"])
            Spacer(Modifier.height(12.dp))
            Text(
                localizedText("फ़ोन नंबर (:phone) आपकी लॉगिन पहचान है, इसलिए यहाँ से नहीं बदल सकते। बदलना हो तो एडमिन से बात करें।")
                    .replace(":phone", user.phone),
                color = Ink700,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            )
        }
        HeritageCard(Modifier.fillMaxWidth().bringIntoViewRequester(passwordSection), contentPadding = 16.dp) {
            SectionHeading("पासवर्ड बदलें")
            Text("ज़रूरी नहीं। बदलना हो तभी भरें।", color = Ink700, fontSize = 16.sp, lineHeight = 24.sp)
            Spacer(Modifier.height(12.dp))
            val eye: @Composable () -> Unit = {
                IconButton(onClick = { showPasswords = !showPasswords }) {
                    Icon(
                        if (showPasswords) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        localizedText(if (showPasswords) "पासवर्ड छिपाएँ" else "पासवर्ड दिखाएँ"),
                        tint = Ink500,
                    )
                }
            }
            SamajBookTextField(
                currentPassword,
                { currentPassword = it },
                "मौजूदा पासवर्ड",
                visualTransformation = passwordTransform,
                trailingIcon = eye,
                error = fieldErrors["current_password"],
            )
            Spacer(Modifier.height(12.dp))
            SamajBookTextField(
                password,
                { password = it },
                "नया पासवर्ड",
                visualTransformation = passwordTransform,
                error = fieldErrors["password"],
            )
            FieldHelp("कम से कम 8 अक्षर")
            Spacer(Modifier.height(12.dp))
            SamajBookTextField(
                confirm,
                { confirm = it },
                "नया पासवर्ड दोबारा",
                visualTransformation = passwordTransform,
            )
            if (confirm.isNotEmpty() && confirm != password) {
                FieldError("✗ " + localizedText("मेल नहीं खाते"))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostButton("रद्द करें", onBack, Modifier.heightIn(min = 48.dp))
            PrimaryButton(
                if (saving) "सेव हो रहा है…" else "सेव करें",
                ::save,
                Modifier.weight(1f).heightIn(min = 48.dp),
                enabled = ready,
            )
        }
    }
}

private val EDITABLE_FIELDS = setOf(
    "name", "email", "gotra", "state", "district", "city", "area", "current_password", "password",
)

@Composable
private fun requiredLabel(label: String): String = localizedText(label) + " *"

@Composable
private fun SectionHeading(text: String) {
    Text(text, color = Ink900, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFontFamily)
}

@Composable
private fun FieldError(message: String) {
    Text(
        message,
        modifier = Modifier.padding(top = 4.dp),
        color = Rose600,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
    )
}

// ---------------------------------------------------------------------------
// NOTIFICATION SETTINGS (website notifications/settings.blade.php; web-push card omitted)
// ---------------------------------------------------------------------------

/** NotificationPrefs::GROUPS in website order, with the settings page's Hindi labels. */
private val NOTIFICATION_GROUP_LABELS = linkedMapOf(
    "like" to "मेरी पोस्ट पर लाइक",
    "comment" to "मेरी पोस्ट पर कमेंट",
    "interest" to "रिश्ते की पसंद और जवाब",
    "new_biodata_area" to "मेरे इलाके के नए बायोडाटा",
    "news" to "समाचार, पोस्टर और कार्यक्रम",
    "system" to "अकाउंट और दूसरी सूचनाएँ",
)

@Composable
fun NotificationSettingsScreen(
    onLoad: suspend () -> Map<String, Boolean>,
    onSave: suspend (Map<String, Boolean>) -> Map<String, Boolean>,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var prefs by remember { mutableStateOf<Map<String, Boolean>?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var attempt by remember { mutableStateOf(0) }
    val savedText = localizedText("सूचना की सेटिंग सहेज ली गई।")

    LaunchedEffect(attempt) {
        loadError = null
        runCatching { onLoad() }
            .onSuccess { prefs = it }
            .onFailure { loadError = it.message ?: CONNECT_ERROR }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, localizedText("वापस"), tint = Ink700)
            }
            Spacer(Modifier.width(4.dp))
            Text("सूचना सेटिंग", color = Ink900, fontSize = 24.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFontFamily)
        }
        val current = prefs
        when {
            loadError != null -> HeritageCard(
                Modifier.fillMaxWidth(),
                containerColor = Gold50,
                contentPadding = 16.dp,
                border = BorderStroke(1.dp, Gold200),
            ) {
                Text(loadError.orEmpty(), color = Ink700, fontSize = 15.sp)
                Spacer(Modifier.height(12.dp))
                GhostButton("फिर से कोशिश करें", { attempt++ }, small = true)
            }
            current == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Kumkum600)
            }
            else -> HeritageCard(Modifier.fillMaxWidth()) {
                val keys = NOTIFICATION_GROUP_LABELS.keys.filter(current::containsKey) +
                    current.keys.filterNot(NOTIFICATION_GROUP_LABELS::containsKey)
                keys.forEachIndexed { index, key ->
                    val enabled = current[key] == true
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable(role = Role.Switch) { prefs = current + (key to !enabled) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            NOTIFICATION_GROUP_LABELS[key] ?: key,
                            modifier = Modifier.weight(1f),
                            color = Ink800,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Switch(
                            checked = enabled,
                            onCheckedChange = null,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Kumkum600,
                                checkedBorderColor = Kumkum600,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Ink100,
                                uncheckedBorderColor = Ink100,
                            ),
                        )
                    }
                    if (index < keys.lastIndex) HorizontalDivider(color = Ink50)
                }
                Box(Modifier.padding(16.dp)) {
                    PrimaryButton(
                        if (saving) "सेव हो रहा है…" else "सेव करें",
                        {
                            saving = true
                            scope.launch {
                                runCatching { onSave(current) }
                                    .onSuccess {
                                        prefs = it
                                        Toast.makeText(context, savedText, Toast.LENGTH_SHORT).show()
                                    }
                                    .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
                                saving = false
                            }
                        },
                        Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        enabled = !saving,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// PROFILE DANGER ZONE (website profile/show.blade.php: logout + delete account)
// ---------------------------------------------------------------------------

@Composable
internal fun AccountDangerZone(
    onLogout: () -> Unit,
    onDeleteAccount: (suspend (String) -> Unit)?,
    onAccountDeleted: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var expanded by rememberSaveable { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var confirming by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val deletedText = localizedText("आपका अकाउंट और डेटा हटा दिया गया है।")

    HeritageCard(Modifier.fillMaxWidth(), contentPadding = 16.dp, border = BorderStroke(1.dp, SbRose100)) {
        GhostButton("लॉगआउट", onLogout, Modifier.fillMaxWidth())
        if (onDeleteAccount != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                "मेरा अकाउंट हटाएँ",
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .padding(vertical = 12.dp),
                color = Rose600,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (expanded) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Rose50)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "आपकी प्रोफ़ाइल, बायोडाटा, फ़ोटो, पोस्ट और पसंद हमेशा के लिए हटा दी जाएँगी। यह वापस नहीं हो सकता।",
                        color = PubRose800,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                    )
                    SamajBookTextField(
                        password,
                        { password = it; error = null },
                        "",
                        placeholder = "पक्का करने के लिए पासवर्ड डालें",
                        visualTransformation = PasswordVisualTransformation(),
                        error = error,
                    )
                    DangerButton(
                        if (deleting) "हटाया जा रहा है…" else "हाँ, हटाएँ",
                        { confirming = true },
                        enabled = password.isNotEmpty() && !deleting,
                    )
                }
            }
        }
    }

    if (confirming && onDeleteAccount != null) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            text = { Text("अकाउंट और सारी जानकारी हमेशा के लिए हट जाएगी। क्या आप पक्का हटाना चाहते हैं?", color = Ink900, fontSize = 16.sp) },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    deleting = true
                    error = null
                    scope.launch {
                        runCatching { onDeleteAccount(password) }
                            .onSuccess {
                                Toast.makeText(context, deletedText, Toast.LENGTH_LONG).show()
                                onAccountDeleted()
                            }
                            .onFailure { failure ->
                                error = (failure as? SamajBookApiException)?.fieldErrors?.get("password")
                                    ?: failure.message ?: CONNECT_ERROR
                            }
                        deleting = false
                    }
                }) {
                    Text("हाँ, हटाएँ", color = Rose600, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) { Text("रद्द करें", color = Ink700) }
            },
            containerColor = Color.White,
        )
    }
}

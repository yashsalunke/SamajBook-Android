package com.ysdigi.samajbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.Emerald300
import com.ysdigi.samajbook.ui.theme.Emerald50
import com.ysdigi.samajbook.ui.theme.Emerald900
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold50
import com.ysdigi.samajbook.ui.theme.Gold600
import com.ysdigi.samajbook.ui.theme.Ink800
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Rose300
import com.ysdigi.samajbook.ui.theme.Rose50
import com.ysdigi.samajbook.ui.theme.Rose900
import com.ysdigi.samajbook.ui.theme.Sandal

// ---------------------------------------------------------------------------
// Alerts and help
// ---------------------------------------------------------------------------

enum class AlertKind { Success, Pending, Error }

/** Website flash / alert row. */
@Composable
fun AlertBanner(kind: AlertKind, text: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    val (bg, fg, ring) = when (kind) {
        AlertKind.Success -> Triple(Emerald50, Emerald900, Emerald300)
        AlertKind.Pending -> Triple(Gold50, Ink900, Gold300)
        AlertKind.Error -> Triple(Rose50, Rose900, Rose300)
    }
    val (icon, iconTint) = when (kind) {
        AlertKind.Success -> Icons.Filled.Check to Emerald900
        AlertKind.Pending -> Icons.Outlined.Schedule to Gold600
        AlertKind.Error -> Icons.Outlined.WarningAmber to Rose900
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                // Website: role="alert" for errors, role="status" otherwise.
                liveRegion = if (kind == AlertKind.Error) LiveRegionMode.Assertive else LiveRegionMode.Polite
            }
            .clip(shape)
            .background(bg)
            .border(1.dp, ring, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        Text(text, color = fg, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Website member-page help footer (layouts/app.blade.php): "मदद चाहिए?" ghost button plus, when the
 * `contact_phone` setting exists, "फ़ोन या व्हाट्सऐप पर एडमिन से बात करें: <phone>" with a tel: link.
 * [onCall] receives the dialable `tel:` URI; when null the system URI handler is used.
 */
@Composable
fun HelpFooter(
    onFaq: () -> Unit,
    modifier: Modifier = Modifier,
    contactPhone: String? = null,
    onCall: ((String) -> Unit)? = null,
) {
    val shape = RoundedCornerShape(16.dp)
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = modifier
            .padding(top = 40.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = .7f))
            .border(1.dp, Sandal, shape)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GhostButton(
            "मदद चाहिए?",
            onFaq,
            Modifier.fillMaxWidth(),
            icon = Icons.AutoMirrored.Outlined.HelpOutline,
        )
        val phone = contactPhone?.trim().orEmpty()
        if (phone.isNotEmpty()) {
            val telUri = "tel:" + phone.filter { it.isDigit() || it == '+' }
            val prefix = localizedText("फ़ोन या व्हाट्सऐप पर एडमिन से बात करें")
            Spacer(Modifier.height(12.dp))
            MaterialText(
                buildAnnotatedString {
                    append(prefix)
                    append(": ")
                    withStyle(
                        SpanStyle(
                            color = Kumkum700,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                        ),
                    ) { append(phone) }
                },
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clickable(role = Role.Button, onClickLabel = phone) {
                        if (onCall != null) {
                            onCall(telUri)
                        } else {
                            runCatching { uriHandler.openUri(telUri) }
                        }
                    }
                    .padding(vertical = 8.dp),
                color = Ink800,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

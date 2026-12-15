package com.ysdigi.samajbook

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.Cream
import com.ysdigi.samajbook.ui.theme.Gold200
import com.ysdigi.samajbook.ui.theme.Gold50
import com.ysdigi.samajbook.ui.theme.Gold500
import com.ysdigi.samajbook.ui.theme.Gold600
import com.ysdigi.samajbook.ui.theme.HeaderPaper
import com.ysdigi.samajbook.ui.theme.Ink800
import com.ysdigi.samajbook.ui.theme.Ink900
import com.ysdigi.samajbook.ui.theme.Kumkum200
import com.ysdigi.samajbook.ui.theme.Kumkum50
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Kumkum800
import com.ysdigi.samajbook.ui.theme.Sandal

private data class TopDestination(
    val route: AppRoute,
    val label: String,
    val icon: ImageVector,
    val activeIcon: ImageVector = icon,
)

// Website mobile navbar: 5 equal labelled tabs, no raised centre item.
private val topDestinations = listOf(
    TopDestination(HomeRoute, "होम", Icons.Outlined.Home, Icons.Filled.Home),
    TopDestination(SearchRoute, "रिश्ते", Icons.Outlined.Search, Icons.Filled.Search),
    TopDestination(InterestsRoute, "अनुरोध", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
    TopDestination(EventsRoute, "समाज", Icons.Outlined.Groups, Icons.Filled.Groups),
    TopDestination(ProfileRoute, "प्रोफ़ाइल", Icons.Outlined.Person, Icons.Filled.Person),
)

@Composable
internal fun MemberShell(
    current: AppRoute,
    unreadNotifications: Int,
    pendingRequests: Int,
    pendingApproval: Boolean,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onNavigate: (AppRoute) -> Unit,
    content: @Composable () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Cream,
        topBar = {
            Column(Modifier.fillMaxWidth()) {
                MemberHeader(
                    current = current,
                    unread = unreadNotifications,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    onNavigate = onNavigate,
                )
                if (pendingApproval) {
                    PendingApprovalBanner(onStatus = { onNavigate(AccountStatusRoute) })
                }
            }
        },
        bottomBar = {
            MemberBottomNav(
                current = current,
                pendingRequests = pendingRequests,
                pendingApproval = pendingApproval,
                onNavigate = onNavigate,
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).background(Cream)) {
            content()
        }
    }
}

/**
 * Website pending-member status strip (layouts/app.blade.php): gold-50 band with a gold-200 bottom
 * border, hourglass and the approval copy plus a "स्थिति देखें" link.
 */
@Composable
private fun PendingApprovalBanner(onStatus: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Gold50)
            .drawBehind {
                val y = size.height - .5.dp.toPx()
                drawLine(Gold200, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            Icons.Outlined.HourglassTop,
            contentDescription = null,
            tint = Gold600,
            modifier = Modifier.padding(top = 1.dp).size(22.dp),
        )
        Column(Modifier.weight(1f)) {
            MaterialText(
                localizedText("एडमिन की मंज़ूरी बाकी है। मंज़ूरी के बाद आप रिश्ते, बायोडाटा और कार्यक्रम देख पाएँगे।"),
                color = Ink900,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
            )
            MaterialText(
                localizedText("स्थिति देखें"),
                modifier = Modifier
                    .heightIn(min = 32.dp)
                    .clickable(role = Role.Button, onClick = onStatus)
                    .padding(vertical = 4.dp),
                color = Ink900,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = TextDecoration.Underline,
                maxLines = 1,
            )
        }
    }
}

/** Website `.mb-header`: logo, notification bell, language pills and garland strip. */
@Composable
private fun MemberHeader(
    current: AppRoute,
    unread: Int,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onNavigate: (AppRoute) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(4.dp, RectangleShape, clip = false, spotColor = Kumkum800.copy(alpha = .45f))
            .background(HeaderPaper)
            .statusBarsPadding(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SamajBookLogo(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clickable(role = Role.Button) { onNavigate(HomeRoute) },
                markSize = 36.dp,
            )
            val bellActive = current == NotificationsRoute
            Box {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (bellActive) Kumkum50 else Color.Transparent)
                        .border(1.dp, if (bellActive) Kumkum200 else Color.Transparent, CircleShape)
                        .clickable(role = Role.Button) { onNavigate(NotificationsRoute) },
                    contentAlignment = Alignment.Center,
                ) {
                    val unreadSuffix = if (unread > 0) {
                        " (" + localizedText(":n नई").replace(":n", unread.toString()) + ")"
                    } else {
                        ""
                    }
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = localizedText("सूचनाएँ") + unreadSuffix,
                        tint = Ink800,
                        modifier = Modifier.size(24.dp),
                    )
                }
                if (unread > 0) {
                    CountBadge(
                        unread,
                        Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp),
                        pulse = true,
                    )
                }
            }
        }
        LanguagePills(
            selected = language,
            onSelected = onLanguageChange,
            modifier = Modifier
                .align(Alignment.End)
                .padding(start = 16.dp, end = 16.dp, bottom = 6.dp),
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(Sandal))
        GarlandDots()
    }
}

/** Website `.mb-navbar`: 5 equal labelled tabs with active pill + gold/kumkum top indicator. */
@Composable
private fun MemberBottomNav(
    current: AppRoute,
    pendingRequests: Int,
    pendingApproval: Boolean,
    onNavigate: (AppRoute) -> Unit,
) {
    // Website bottom-nav.blade.php: pending members only get होम + प्रोफ़ाइल (2-column grid).
    val destinations = if (pendingApproval) {
        topDestinations.filter { it.route == HomeRoute || it.route == ProfileRoute }
    } else {
        topDestinations
    }
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(6.dp, RectangleShape, clip = false, spotColor = Kumkum800.copy(alpha = .5f))
            .background(HeaderPaper)
            .drawBehind {
                drawLine(Sandal, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 1.dp.toPx())
            }
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 4.dp)
            .selectableGroup(),
        verticalAlignment = Alignment.Bottom,
    ) {
        destinations.forEach { destination ->
            MemberNavItem(
                destination = destination,
                selected = current.belongsTo(destination.route),
                badge = if (destination.route == InterestsRoute) pendingRequests else 0,
                onClick = { onNavigate(destination.route) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MemberNavItem(
    destination: TopDestination,
    selected: Boolean,
    badge: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .95f else 1f, label = "navScale")
    val pillColor by animateColorAsState(if (selected) Kumkum700 else Color.Transparent, label = "navPill")
    val label = localizedText(destination.label)
    Box(modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .selectable(
                    selected = selected,
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Tab,
                    onClick = onClick,
                )
                .padding(start = 2.dp, end = 2.dp, bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.Bottom),
        ) {
            Box {
                Box(
                    Modifier
                        .width(56.dp)
                        .height(32.dp)
                        .clip(CircleShape)
                        .background(pillColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (selected) destination.activeIcon else destination.icon,
                        contentDescription = null,
                        tint = if (selected) Color.White else Ink800,
                        modifier = Modifier.size(24.dp),
                    )
                }
                if (badge > 0) {
                    CountBadge(
                        badge,
                        Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-6).dp),
                        pulse = true,
                    )
                }
            }
            MaterialText(
                label,
                modifier = if (selected) {
                    Modifier.drawBehind {
                        val y = size.height + 1.dp.toPx()
                        drawLine(Kumkum800, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx())
                    }
                } else {
                    Modifier
                },
                color = if (selected) Kumkum800 else Ink800,
                fontSize = 13.sp,
                lineHeight = 15.6.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                textDecoration = TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (selected) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-6).dp)
                    .fillMaxWidth(.4f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                    .background(Brush.horizontalGradient(listOf(Gold500, Kumkum600))),
            )
        }
    }
}

private fun AppRoute.belongsTo(top: AppRoute): Boolean = when (top) {
    HomeRoute -> this == HomeRoute
    SearchRoute -> this == SearchRoute || this is BiodataDetailRoute || this == ShortlistRoute
    InterestsRoute -> this == InterestsRoute
    EventsRoute -> this == EventsRoute || this == CreatePostRoute
    ProfileRoute -> this == ProfileRoute || this == MyBiodataRoute ||
        this is EditProfileRoute || this == NotificationSettingsRoute
    else -> this == top
}

package com.ysdigi.samajbook

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.ysdigi.samajbook.ui.theme.SamajBookTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

sealed interface AppRoute : NavKey

@Serializable data object LandingRoute : AppRoute
@Serializable data object LoginRoute : AppRoute
@Serializable data object RegisterRoute : AppRoute
@Serializable data object HomeRoute : AppRoute
@Serializable data object SearchRoute : AppRoute
@Serializable data object CreatePostRoute : AppRoute
@Serializable data object NotificationsRoute : AppRoute
@Serializable data object ProfileRoute : AppRoute
@Serializable data object InterestsRoute : AppRoute
@Serializable data object ShortlistRoute : AppRoute
@Serializable data object EventsRoute : AppRoute
@Serializable data object MyBiodataRoute : AppRoute
@Serializable data class BiodataDetailRoute(val id: Int) : AppRoute
@Serializable data class InfoRoute(val kind: String) : AppRoute
@Serializable data object AccountStatusRoute : AppRoute
@Serializable data class EditProfileRoute(val focusPassword: Boolean = false) : AppRoute
@Serializable data object NotificationSettingsRoute : AppRoute

@Composable
fun SamajBookApp(deepLinkPath: String?) {
    val context = LocalContext.current
    val localStore = remember(context) { DemoLocalStore(context.applicationContext) }
    val apiRepository = remember(context) { SamajBookApiRepository(context.applicationContext) }
    val coroutineScope = rememberCoroutineScope()
    var localState by remember { mutableStateOf(localStore.load()) }
    var liveSession by remember { mutableStateOf<LiveSessionSnapshot?>(null) }
    var loginLoading by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }
    var registerLoading by remember { mutableStateOf(false) }
    var registerError by remember { mutableStateOf<String?>(null) }
    var liveLanguage by remember { mutableStateOf<AppLanguage?>(null) }
    var feedRefreshing by remember { mutableStateOf(false) }
    var feedError by remember { mutableStateOf<String?>(null) }
    val requestedInitialRoute = deepLinkPath.toRoute()
    val initialRoute: AppRoute = if (requestedInitialRoute.isMemberRoute()) LandingRoute else requestedInitialRoute
    val backStack: NavBackStack<NavKey> = rememberNavBackStack(initialRoute)
    val likedIds = liveSession?.likedIds ?: localState.likedIds
    val shortlistedIds = liveSession?.shortlistedIds ?: localState.shortlistedIds
    val activeUser = liveSession?.user ?: localState.currentUser
    val activeProfiles = liveSession?.profiles ?: localState.profiles
    val activeMyProfiles = liveSession?.myProfiles ?: localState.profiles.filter { it.ownerId == localState.currentUser.id }
    val activePosts = liveSession?.posts ?: localState.posts
    val activeNews = liveSession?.news ?: localState.websiteData.news
        .filter(DemoNewsItem::published)
        .map { item ->
            CommunityNews(
                id = item.id,
                type = item.type,
                title = item.title,
                body = item.body,
                area = item.area,
                time = item.eventAt.orEmpty(),
            )
        }
    val activeEvents = liveSession?.events ?: localState.events
    val activeNotices = liveSession?.notices ?: localState.notices
    val current = (backStack.lastOrNull() as? AppRoute) ?: LandingRoute

    fun navigate(route: AppRoute) {
        val session = liveSession
        val destination = when {
            route.isMemberRoute() && session == null -> LoginRoute
            // Website StatusController sends approved members and staff home.
            route == AccountStatusRoute && session != null &&
                (session.user.status == "active" || session.user.isStaff) -> HomeRoute
            // notification-preferences is behind EnsureMobileMember (active only); pending members get a 403.
            route == NotificationSettingsRoute && session != null &&
                session.user.status != "active" && !session.user.isStaff -> AccountStatusRoute
            else -> route
        }
        if (backStack.lastOrNull() != destination) backStack.add(destination)
    }

    fun currentLanguage(): AppLanguage = liveLanguage ?: AppLanguage.fromCode(activeUser.language)

    fun goBackOrHome() {
        if (backStack.size > 1) backStack.removeLastOrNull() else navigate(HomeRoute)
    }

    fun login(phone: String, password: String) {
        loginLoading = true
        loginError = null
        coroutineScope.launch {
            runCatching { apiRepository.login(phone, password) }
                .onSuccess { snapshot ->
                    liveSession = snapshot
                    liveLanguage = null
                    feedError = snapshot.feedError
                    backStack.clear()
                    backStack.add(HomeRoute)
                }
                .onFailure { loginError = it.message ?: CONNECT_ERROR }
            loginLoading = false
        }
    }

    fun register(input: RegistrationInput) {
        registerLoading = true
        registerError = null
        coroutineScope.launch {
            runCatching { apiRepository.register(input) }
                .onSuccess { snapshot ->
                    liveSession = snapshot
                    liveLanguage = null
                    feedError = snapshot.feedError
                    backStack.clear()
                    backStack.add(HomeRoute)
                }
                .onFailure { registerError = it.message ?: "अकाउंट नहीं बन सका। फिर से कोशिश करें।" }
            registerLoading = false
        }
    }

    fun logout() {
        val wasLive = liveSession != null
        liveSession = null
        liveLanguage = null
        backStack.clear()
        backStack.add(LandingRoute)
        if (wasLive) coroutineScope.launch { runCatching { apiRepository.logout() } }
    }

    /** After DELETE me the server token is already gone; just drop the session like logout. */
    fun accountDeleted() {
        liveSession = null
        liveLanguage = null
        apiRepository.clearSession()
        backStack.clear()
        backStack.add(LandingRoute)
    }

    fun profileSaved(user: DemoUser) {
        liveSession = liveSession?.copy(user = user)
        goBackOrHome()
    }

    fun toggleLike(id: Int) {
        if (liveSession == null) {
            localState = localStore.toggleLike(id)
            return
        }
        coroutineScope.launch {
            runCatching { apiRepository.toggleLike(id) }
                .onSuccess { (liked, count) ->
                    liveSession = liveSession?.copy(
                        posts = liveSession?.posts.orEmpty().map {
                            if (it.id == id) it.copy(likes = count) else it
                        },
                        likedIds = liveSession?.likedIds.orEmpty().toMutableSet().apply {
                            if (liked) add(id) else remove(id)
                        },
                    )
                }
                .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
        }
    }

    fun toggleShortlist(id: Int) {
        if (liveSession == null) {
            localState = localStore.toggleShortlist(id)
            return
        }
        coroutineScope.launch {
            runCatching { apiRepository.toggleShortlist(id) }
                .onSuccess { shortlisted ->
                    liveSession = liveSession?.copy(
                        shortlistedIds = liveSession?.shortlistedIds.orEmpty().toMutableSet().apply {
                            if (shortlisted) add(id) else remove(id)
                        },
                    )
                }
                .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
        }
    }

    fun toggleEventRegistration(id: Int) {
        if (liveSession == null) {
            localState = localStore.toggleEventRegistration(id)
            return
        }
        val event = liveSession?.events?.firstOrNull { it.id == id } ?: return
        coroutineScope.launch {
            runCatching { apiRepository.toggleEventRegistration(id, event.registered) }
                .onSuccess { registered ->
                    liveSession = liveSession?.copy(
                        events = liveSession?.events.orEmpty().map {
                            if (it.id == id) it.copy(registered = registered) else it
                        },
                    )
                }
                .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
        }
    }

    fun markNoticeRead(notice: AppNotice) {
        if (!notice.unread) return
        if (liveSession == null) {
            localState = localStore.markAllNotificationsRead()
            return
        }
        if (notice.serverId.isBlank()) return
        coroutineScope.launch {
            runCatching { apiRepository.readNotification(notice.serverId) }
                .onSuccess {
                    liveSession = liveSession?.copy(
                        notices = liveSession?.notices.orEmpty().map {
                            if (it.id == notice.id) it.copy(unread = false) else it
                        },
                    )
                }
                .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
        }
    }

    fun markAllNoticesRead() {
        if (liveSession == null) {
            localState = localStore.markAllNotificationsRead()
            return
        }
        coroutineScope.launch {
            runCatching { apiRepository.readAllNotifications() }
                .onSuccess {
                    liveSession = liveSession?.copy(
                        notices = liveSession?.notices.orEmpty().map { it.copy(unread = false) },
                    )
                }
                .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
        }
    }

    fun refreshFeed() {
        if (liveSession == null || feedRefreshing) return
        feedRefreshing = true
        coroutineScope.launch {
            runCatching { apiRepository.refresh() }
                .onSuccess { snapshot ->
                    liveSession = snapshot
                    feedError = snapshot.feedError
                }
                .onFailure { feedError = it.message ?: CONNECT_ERROR }
            feedRefreshing = false
        }
    }

    fun publishPost(body: String, audience: String) {
        if (liveSession == null) {
            localState = localStore.addPost(body)
            navigate(HomeRoute)
            return
        }
        coroutineScope.launch {
            runCatching {
                apiRepository.createPost(body, audience)
                apiRepository.refresh()
            }.onSuccess { snapshot ->
                liveSession = snapshot
                feedError = snapshot.feedError
                navigate(HomeRoute)
            }.onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
        }
    }

    fun selectLanguage(language: AppLanguage) {
        if (liveSession != null) {
            liveLanguage = language
            // Save on the server too, so notifications and emails follow the app language.
            coroutineScope.launch { runCatching { apiRepository.saveLanguage(language.code) } }
        } else {
            localState = localStore.updateCurrentUser(
                name = localState.currentUser.name,
                city = localState.currentUser.city.ifBlank { localState.currentUser.district },
                language = language.code,
            )
        }
    }

    fun openProfile(id: Int) {
        navigate(BiodataDetailRoute(id))
        if (liveSession != null) {
            coroutineScope.launch {
                runCatching { apiRepository.biodata(id) }
                    .onSuccess { detail ->
                        liveSession = liveSession?.copy(
                            profiles = (liveSession?.profiles.orEmpty() + detail).distinctBy(BiodataProfile::id),
                        )
                    }
                    .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
            }
        }
    }

    fun sendInterest(toBiodataId: Int) {
        val fromBiodataId = liveSession?.myProfiles?.firstOrNull()?.id
        if (liveSession == null) return
        if (fromBiodataId == null) {
            Toast.makeText(
                context,
                translateText("पसंद भेजने के लिए पहले अपना बायोडाटा बनाइए और उसके मंज़ूर होने का इंतज़ार कीजिए।", currentLanguage()),
                Toast.LENGTH_LONG,
            ).show()
            return
        }
        coroutineScope.launch {
            runCatching { apiRepository.sendInterest(fromBiodataId, toBiodataId) }
                .onSuccess { interest ->
                    liveSession = liveSession?.copy(interests = listOf(interest) + liveSession?.interests.orEmpty())
                    Toast.makeText(context, translateText("पसंद भेज दी गई ✓", currentLanguage()), Toast.LENGTH_SHORT).show()
                }
                .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
        }
    }

    fun respondToInterest(id: Int, accept: Boolean) {
        coroutineScope.launch {
            runCatching { apiRepository.respondToInterest(id, accept) }
                .onSuccess { updated ->
                    liveSession = liveSession?.copy(
                        interests = liveSession?.interests.orEmpty().map { if (it.id == id) updated else it },
                    )
                }
                .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
        }
    }

    fun withdrawInterest(id: Int) {
        coroutineScope.launch {
            runCatching { apiRepository.withdrawInterest(id) }
                .onSuccess { updated ->
                    liveSession = liveSession?.copy(
                        interests = liveSession?.interests.orEmpty().map { if (it.id == id) updated else it },
                    )
                }
                .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
        }
    }

    LaunchedEffect(Unit) {
        runCatching { apiRepository.restore() }
            .onSuccess { snapshot ->
                if (snapshot != null) {
                    liveSession = snapshot
                    feedError = snapshot.feedError
                    backStack.clear()
                    backStack.add(HomeRoute)
                }
            }
    }

    LaunchedEffect(deepLinkPath) {
        val route = deepLinkPath.toRoute()
        if (deepLinkPath != null && backStack.lastOrNull() != route) navigate(route)
    }

    val selectedLanguage = liveLanguage ?: AppLanguage.fromCode(activeUser.language)
    // Every API call sends this as Accept-Language, so server messages match the UI.
    SideEffect { apiRepository.setLanguage(selectedLanguage.code) }
    val content: @Composable () -> Unit = {
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<LandingRoute> {
                    LandingScreen(
                        onLogin = { navigate(LoginRoute) },
                        onRegister = { navigate(RegisterRoute) },
                        onOpenPage = { navigate(InfoRoute(it)) },
                        onLanguageChange = ::selectLanguage,
                    )
                }
                entry<LoginRoute> {
                    LoginScreen(
                        onBack = { backStack.removeLastOrNull() },
                        onRegister = { navigate(RegisterRoute) },
                        onLogin = ::login,
                        isLoading = loginLoading,
                        errorMessage = loginError,
                        onOpenPage = { navigate(InfoRoute(it)) },
                    )
                }
                entry<RegisterRoute> {
                    RegisterScreen(
                        onBack = { backStack.removeLastOrNull() },
                        onLogin = { navigate(LoginRoute) },
                        onRegister = ::register,
                        isLoading = registerLoading,
                        errorMessage = registerError,
                        onOpenPage = { navigate(InfoRoute(it)) },
                    )
                }
                entry<HomeRoute> {
                    HomeScreen(
                        memberName = activeUser.name,
                        posts = activePosts,
                        news = activeNews,
                        events = activeEvents,
                        likedIds = likedIds,
                        pendingApproval = liveSession?.user?.status == "pending",
                        onToggleLike = ::toggleLike,
                        onEvents = { navigate(EventsRoute) },
                        onCreatePost = { navigate(CreatePostRoute) },
                        refreshing = feedRefreshing,
                        loadError = if (liveSession != null) feedError else null,
                        onRefresh = ::refreshFeed,
                        hasBiodata = activeMyProfiles.isNotEmpty(),
                        onCreateBiodata = { navigate(MyBiodataRoute) },
                        onAccountStatus = { navigate(AccountStatusRoute) },
                    )
                }
                entry<SearchRoute> {
                    SearchScreen(
                        profiles = activeProfiles,
                        shortlistedIds = shortlistedIds,
                        onToggleShortlist = ::toggleShortlist,
                        onProfile = ::openProfile,
                        onShortlistPage = { navigate(ShortlistRoute) },
                        onInterestsPage = { navigate(InterestsRoute) },
                    )
                }
                entry<CreatePostRoute> {
                    CreatePostScreen(
                        onPublished = ::publishPost,
                        memberName = activeUser.name,
                        memberCity = activeUser.city.ifBlank { activeUser.district },
                        onCancel = { backStack.removeLastOrNull() },
                    )
                }
                entry<NotificationsRoute> {
                    NotificationsScreen(
                        allNotices = activeNotices,
                        onNoticeRead = ::markNoticeRead,
                        onMarkAllRead = ::markAllNoticesRead,
                        onHome = { navigate(HomeRoute) },
                    )
                }
                entry<ProfileRoute> {
                    ProfileScreen(
                        user = activeUser,
                        language = selectedLanguage,
                        onLanguageChange = ::selectLanguage,
                        onInterests = { navigate(InterestsRoute) },
                        onShortlist = { navigate(ShortlistRoute) },
                        onBiodata = { navigate(MyBiodataRoute) },
                        onEvents = { navigate(EventsRoute) },
                        onPage = { navigate(InfoRoute(it)) },
                        onLogout = ::logout,
                        myProfiles = activeMyProfiles,
                        onNotifications = { navigate(NotificationsRoute) },
                        onEditProfile = liveSession?.let { { navigate(EditProfileRoute()) } },
                        onChangePassword = liveSession?.let { { navigate(EditProfileRoute(focusPassword = true)) } },
                        onNotificationSettings = liveSession?.let { { navigate(NotificationSettingsRoute) } },
                        onAccountStatus = { navigate(AccountStatusRoute) },
                        onDeleteAccount = if (liveSession != null) apiRepository::deleteAccount else null,
                        onAccountDeleted = ::accountDeleted,
                    )
                }
                entry<AccountStatusRoute> {
                    AccountStatusScreen(user = activeUser, onBack = ::goBackOrHome, onLogout = ::logout)
                }
                entry<EditProfileRoute> { key ->
                    EditProfileScreen(
                        user = activeUser,
                        focusPassword = key.focusPassword,
                        onSave = apiRepository::updateProfile,
                        onSaved = ::profileSaved,
                        onBack = ::goBackOrHome,
                    )
                }
                entry<NotificationSettingsRoute> {
                    NotificationSettingsScreen(
                        onLoad = apiRepository::notificationPreferences,
                        onSave = apiRepository::saveNotificationPreferences,
                        onBack = ::goBackOrHome,
                    )
                }
                entry<InterestsRoute> {
                    InterestsScreen(
                        profiles = activeProfiles,
                        interests = liveSession?.interests,
                        onProfile = ::openProfile,
                        onRespond = ::respondToInterest,
                        onWithdraw = ::withdrawInterest,
                        onSearch = { navigate(SearchRoute) },
                    )
                }
                entry<ShortlistRoute> {
                    ShortlistScreen(
                        profiles = activeProfiles,
                        shortlistedIds = shortlistedIds,
                        onToggle = ::toggleShortlist,
                        onProfile = ::openProfile,
                        onSearch = { navigate(SearchRoute) },
                        onInterests = { navigate(InterestsRoute) },
                    )
                }
                entry<EventsRoute> {
                    EventsScreen(
                        events = activeEvents,
                        onToggleRegistration = ::toggleEventRegistration,
                    )
                }
                entry<MyBiodataRoute> {
                    MyBiodataScreen(profiles = activeMyProfiles, onProfile = ::openProfile)
                }
                entry<BiodataDetailRoute> { key ->
                    BiodataDetailScreen(
                        profiles = activeProfiles,
                        profileId = key.id,
                        shortlisted = key.id in shortlistedIds,
                        interestSent = liveSession?.interests?.any {
                            it.toBiodataId == key.id && it.direction == "sent" && it.status != "withdrawn"
                        } == true,
                        liveMode = liveSession != null,
                        onBack = { backStack.removeLastOrNull() },
                        onToggleShortlist = { toggleShortlist(key.id) },
                        onSendInterest = { sendInterest(key.id) },
                    )
                }
                entry<InfoRoute> { key ->
                    InformationPage(key.kind, onBack = { backStack.removeLastOrNull() })
                }
            },
        )
    }

    CompositionLocalProvider(LocalAppLanguage provides selectedLanguage) {
        // The status page uses the website's auth layout, so it stays outside the member shell.
        if (current.isMemberRoute() && current != AccountStatusRoute) {
            MemberShell(
                current = current,
                unreadNotifications = activeNotices.count(AppNotice::unread),
                pendingRequests = liveSession?.interests?.count { it.direction == "received" && it.status == "sent" } ?: 0,
                pendingApproval = liveSession?.user?.status == "pending",
                language = selectedLanguage,
                onLanguageChange = ::selectLanguage,
                onNavigate = ::navigate,
                content = content,
            )
        } else {
            Box(Modifier.fillMaxSize()) {
                content()
                LanguageSelector(
                    selected = selectedLanguage,
                    onSelected = ::selectLanguage,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                )
            }
        }
    }
}

/** Hindi fallback for network failures without a server message; translated where it is rendered. */
internal const val CONNECT_ERROR = "समाजBook से जुड़ नहीं सके। इंटरनेट जाँचकर फिर कोशिश करें।"

private fun AppRoute.isMemberRoute(): Boolean = this !is LandingRoute &&
    this !is LoginRoute &&
    this !is RegisterRoute &&
    this !is InfoRoute

private fun String?.toRoute(): AppRoute = when {
    this == null -> LandingRoute
    this == "/" -> LandingRoute
    startsWith("/login") -> LoginRoute
    startsWith("/register") -> RegisterRoute
    startsWith("/home") -> HomeRoute
    startsWith("/biodata/") -> substringAfterLast('/').toIntOrNull()?.let(::BiodataDetailRoute) ?: SearchRoute
    startsWith("/biodata") -> SearchRoute
    startsWith("/interests") -> InterestsRoute
    startsWith("/shortlist") -> ShortlistRoute
    startsWith("/events") -> EventsRoute
    startsWith("/account/status") -> AccountStatusRoute
    startsWith("/profile/edit") -> EditProfileRoute()
    startsWith("/profile") -> ProfileRoute
    startsWith("/notifications/settings") -> NotificationSettingsRoute
    startsWith("/notifications") -> NotificationsRoute
    startsWith("/privacy") -> InfoRoute("privacy")
    startsWith("/terms") -> InfoRoute("terms")
    startsWith("/faq") -> InfoRoute("faq")
    startsWith("/about") -> InfoRoute("about")
    else -> LandingRoute
}


@Preview(name = "SamajBook landing", showSystemUi = true, showBackground = true)
@Composable
private fun SamajBookPreview() {
    SamajBookTheme { SamajBookApp(deepLinkPath = "/") }
}

@Preview(name = "SamajBook member home", showSystemUi = true, showBackground = true)
@Composable
private fun SamajBookMemberPreview() {
    SamajBookTheme { SamajBookApp(deepLinkPath = "/home") }
}

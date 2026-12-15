package com.ysdigi.samajbook

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class DemoLocalState(
    val posts: List<CommunityPost>,
    val profiles: List<BiodataProfile>,
    val events: List<SamajEvent>,
    val notices: List<AppNotice>,
    val users: List<DemoUser>,
    val websiteData: WebsiteDemoData,
    val stats: DemoStats,
    val currentUser: DemoUser,
    val likedIds: Set<Int>,
    val shortlistedIds: Set<Int>,
    val followedUserIds: Set<Int>,
    val registeredEventIds: Set<Int>,
    val notificationsEnabled: Boolean,
    val eventRemindersEnabled: Boolean,
)

class DemoLocalStore(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val dataset = DemoDatasetLoader(context).load()
    private val originalWebsiteData = WebsiteDemoDataLoader(context).load()

    init {
        seedIfNeeded()
    }

    fun load(): DemoLocalState {
        val users = effectiveUsers()
        val currentUser = users.firstOrNull {
            it.phone == preferences.getString(KEY_CURRENT_PHONE, DEFAULT_PHONE)
        } ?: users.first()
        val websiteData = originalWebsiteData.copy(
            comments = originalWebsiteData.comments + decodeLocalComments(),
            news = originalWebsiteData.news.map { item ->
                item.copy(
                    published = preferences.getBoolean(
                        newsPublishedKey(item.id),
                        item.published,
                    ),
                )
            },
            reports = originalWebsiteData.reports.map { item ->
                item.copy(
                    status = preferences.getString(reportStatusKey(item.id), item.status)
                        ?: item.status,
                )
            },
            payments = originalWebsiteData.payments.map { item ->
                item.copy(
                    status = preferences.getString(paymentStatusKey(item.id), item.status)
                        ?: item.status,
                )
            },
        )
        return DemoLocalState(
            posts = decodePosts(preferences.getString(KEY_POSTS, null)).ifEmpty { dataset.posts },
            profiles = (dataset.profiles + decodeCreatedBiodatas()).map { profile ->
                profile.copy(
                    status = preferences.getString(
                        biodataStatusKey(profile.id),
                        profile.status,
                    ) ?: profile.status,
                    verified = preferences.getBoolean(
                        biodataVerifiedKey(profile.id),
                        profile.verified,
                    ),
                )
            },
            events = dataset.events,
            notices = if (preferences.getBoolean(KEY_NOTICES_READ, false)) {
                dataset.notices.map { it.copy(unread = false) }
            } else {
                dataset.notices
            },
            users = users,
            websiteData = websiteData,
            stats = dataset.stats,
            currentUser = currentUser,
            likedIds = preferences.getString(likedKey(currentUser.id), null)
                ?.toIdSet()
                ?: dataset.initialLikesByUser[currentUser.id].orEmpty(),
            shortlistedIds = preferences.getString(shortlistKey(currentUser.id), null)
                ?.toIdSet()
                ?: dataset.initialShortlistsByUser[currentUser.id].orEmpty(),
            followedUserIds = preferences.getString(followedKey(currentUser.id), null)
                ?.toIdSet()
                ?: originalWebsiteData.followsByUser[currentUser.id].orEmpty(),
            registeredEventIds = preferences.getString(registeredKey(currentUser.id), null)
                ?.toIdSet()
                ?: originalWebsiteData.registrationsByUser[currentUser.id].orEmpty(),
            notificationsEnabled = preferences.getBoolean(KEY_NOTIFICATIONS_ENABLED, true),
            eventRemindersEnabled = preferences.getBoolean(KEY_EVENT_REMINDERS, true),
        )
    }

    fun toggleLike(id: Int): DemoLocalState {
        val state = load()
        preferences.edit()
            .putString(likedKey(state.currentUser.id), state.likedIds.toggle(id).toCsv())
            .apply()
        return load()
    }

    fun toggleShortlist(id: Int): DemoLocalState {
        val state = load()
        preferences.edit()
            .putString(shortlistKey(state.currentUser.id), state.shortlistedIds.toggle(id).toCsv())
            .apply()
        return load()
    }

    fun toggleFollow(userId: Int): DemoLocalState {
        val state = load()
        preferences.edit()
            .putString(
                followedKey(state.currentUser.id),
                state.followedUserIds.toggle(userId).toCsv(),
            )
            .apply()
        return load()
    }

    fun toggleEventRegistration(eventId: Int): DemoLocalState {
        val state = load()
        preferences.edit()
            .putString(
                registeredKey(state.currentUser.id),
                state.registeredEventIds.toggle(eventId).toCsv(),
            )
            .apply()
        return load()
    }

    fun addPost(body: String): DemoLocalState {
        val current = load()
        val post = CommunityPost(
            id = (current.posts.maxOfOrNull(CommunityPost::id) ?: 0) + 1,
            author = current.currentUser.name,
            location = current.currentUser.city.ifBlank {
                current.currentUser.district.ifBlank { "महाराष्ट्र" }
            },
            time = "अभी",
            body = body.trim(),
            likes = 0,
            comments = 0,
            accent = 0xFF701A24,
        )
        preferences.edit()
            .putString(KEY_POSTS, encodePosts(listOf(post) + current.posts))
            .apply()
        return load()
    }

    fun deletePost(postId: Int): DemoLocalState {
        preferences.edit()
            .putString(KEY_POSTS, encodePosts(load().posts.filterNot { it.id == postId }))
            .apply()
        return load()
    }

    fun addComment(postId: Int, body: String): DemoLocalState {
        val state = load()
        val local = decodeLocalComments().toMutableList()
        local += DemoCommentRecord(
            id = (state.websiteData.comments.maxOfOrNull(DemoCommentRecord::id) ?: 0) + 1,
            userId = state.currentUser.id,
            postId = postId,
            body = body.trim(),
        )
        preferences.edit().putString(KEY_LOCAL_COMMENTS, encodeComments(local)).apply()
        return load()
    }

    fun markAllNotificationsRead(): DemoLocalState {
        preferences.edit().putBoolean(KEY_NOTICES_READ, true).apply()
        return load()
    }

    fun setNotificationSettings(
        notificationsEnabled: Boolean,
        eventRemindersEnabled: Boolean,
    ): DemoLocalState {
        preferences.edit()
            .putBoolean(KEY_NOTIFICATIONS_ENABLED, notificationsEnabled)
            .putBoolean(KEY_EVENT_REMINDERS, eventRemindersEnabled)
            .apply()
        return load()
    }

    fun updateCurrentUser(name: String, city: String, language: String): DemoLocalState {
        val userId = load().currentUser.id
        preferences.edit()
            .putString(userNameKey(userId), name.trim())
            .putString(userCityKey(userId), city.trim())
            .putString(userLanguageKey(userId), language)
            .apply()
        return load()
    }

    fun createBiodata(name: String, gender: String, city: String): DemoLocalState {
        val state = load()
        val created = decodeCreatedBiodatas().toMutableList()
        created += BiodataProfile(
            id = (state.profiles.maxOfOrNull(BiodataProfile::id) ?: 0) + 1,
            name = name.trim(),
            age = 25,
            city = city.trim(),
            district = city.trim(),
            education = "जानकारी जोड़ें",
            profession = "जानकारी जोड़ें",
            height = "जानकारी जोड़ें",
            gotra = "जानकारी जोड़ें",
            gender = gender,
            initial = name.trim().take(1).ifBlank { "स" },
            tone = 0xFF701A24,
            ownerId = state.currentUser.id,
            status = "draft",
            verified = false,
            about = "Offline demo में बनाया गया draft",
        )
        preferences.edit().putString(KEY_CREATED_BIODATAS, encodeBiodatas(created)).apply()
        return load()
    }

    fun setUserStatus(userId: Int, status: String): DemoLocalState {
        preferences.edit().putString(userStatusKey(userId), status).apply()
        return load()
    }

    fun setBiodataStatus(biodataId: Int, status: String): DemoLocalState {
        preferences.edit().putString(biodataStatusKey(biodataId), status).apply()
        return load()
    }

    fun toggleBiodataVerified(biodataId: Int): DemoLocalState {
        val profile = load().profiles.first { it.id == biodataId }
        preferences.edit()
            .putBoolean(biodataVerifiedKey(biodataId), !profile.verified)
            .apply()
        return load()
    }

    fun setNewsPublished(newsId: Int, published: Boolean): DemoLocalState {
        preferences.edit().putBoolean(newsPublishedKey(newsId), published).apply()
        return load()
    }

    fun setReportStatus(reportId: Int, status: String): DemoLocalState {
        preferences.edit().putString(reportStatusKey(reportId), status).apply()
        return load()
    }

    fun setPaymentStatus(paymentId: Int, status: String): DemoLocalState {
        preferences.edit().putString(paymentStatusKey(paymentId), status).apply()
        return load()
    }

    fun resetDemo(): DemoLocalState {
        preferences.edit().clear().commit()
        seedIfNeeded()
        return load()
    }

    private fun effectiveUsers(): List<DemoUser> = dataset.users.map { user ->
        user.copy(
            name = preferences.getString(userNameKey(user.id), user.name) ?: user.name,
            city = preferences.getString(userCityKey(user.id), user.city) ?: user.city,
            language = preferences.getString(userLanguageKey(user.id), user.language)
                ?: user.language,
            status = preferences.getString(userStatusKey(user.id), user.status) ?: user.status,
        )
    }

    private fun seedIfNeeded() {
        if (preferences.getBoolean(KEY_SEEDED_V3, false)) return
        preferences.edit()
            .putBoolean(KEY_SEEDED_V3, true)
            .putString(KEY_POSTS, encodePosts(dataset.posts))
            .putString(KEY_CURRENT_PHONE, DEFAULT_PHONE)
            .apply()
        dataset.users.forEach(::seedUserState)
    }

    private fun seedUserState(user: DemoUser) {
        if (!preferences.contains(likedKey(user.id))) {
            preferences.edit()
                .putString(likedKey(user.id), dataset.initialLikesByUser[user.id].orEmpty().toCsv())
                .apply()
        }
        if (!preferences.contains(shortlistKey(user.id))) {
            preferences.edit()
                .putString(
                    shortlistKey(user.id),
                    dataset.initialShortlistsByUser[user.id].orEmpty().toCsv(),
                )
                .apply()
        }
        if (!preferences.contains(followedKey(user.id))) {
            preferences.edit()
                .putString(
                    followedKey(user.id),
                    originalWebsiteData.followsByUser[user.id].orEmpty().toCsv(),
                )
                .apply()
        }
        if (!preferences.contains(registeredKey(user.id))) {
            preferences.edit()
                .putString(
                    registeredKey(user.id),
                    originalWebsiteData.registrationsByUser[user.id].orEmpty().toCsv(),
                )
                .apply()
        }
    }

    private fun encodePosts(posts: List<CommunityPost>): String = JSONArray().apply {
        posts.forEach { post ->
            put(
                JSONObject().apply {
                    put("id", post.id)
                    put("author", post.author)
                    put("location", post.location)
                    put("time", post.time)
                    put("body", post.body)
                    put("likes", post.likes)
                    put("comments", post.comments)
                    put("accent", post.accent)
                },
            )
        }
    }.toString()

    private fun decodePosts(value: String?): List<CommunityPost> = runCatching {
        val array = JSONArray(value ?: return emptyList())
        buildList {
            for (index in 0 until array.length()) {
                val post = array.getJSONObject(index)
                add(
                    CommunityPost(
                        id = post.getInt("id"),
                        author = post.getString("author"),
                        location = post.getString("location"),
                        time = post.getString("time"),
                        body = post.getString("body"),
                        likes = post.getInt("likes"),
                        comments = post.getInt("comments"),
                        accent = post.getLong("accent"),
                    ),
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun encodeBiodatas(profiles: List<BiodataProfile>): String = JSONArray().apply {
        profiles.forEach { profile ->
            put(
                JSONObject().apply {
                    put("id", profile.id)
                    put("name", profile.name)
                    put("age", profile.age)
                    put("city", profile.city)
                    put("district", profile.district)
                    put("education", profile.education)
                    put("profession", profile.profession)
                    put("height", profile.height)
                    put("gotra", profile.gotra)
                    put("gender", profile.gender)
                    put("initial", profile.initial)
                    put("tone", profile.tone)
                    put("owner_id", profile.ownerId)
                    put("status", profile.status)
                    put("verified", profile.verified)
                    put("about", profile.about)
                },
            )
        }
    }.toString()

    private fun decodeCreatedBiodatas(): List<BiodataProfile> = runCatching {
        val array = JSONArray(preferences.getString(KEY_CREATED_BIODATAS, "[]"))
        (0 until array.length()).map { index ->
            val profile = array.getJSONObject(index)
            BiodataProfile(
                id = profile.getInt("id"),
                name = profile.getString("name"),
                age = profile.getInt("age"),
                city = profile.getString("city"),
                district = profile.getString("district"),
                education = profile.getString("education"),
                profession = profile.getString("profession"),
                height = profile.getString("height"),
                gotra = profile.getString("gotra"),
                gender = profile.getString("gender"),
                initial = profile.getString("initial"),
                tone = profile.getLong("tone"),
                ownerId = profile.getInt("owner_id"),
                status = profile.getString("status"),
                verified = profile.getBoolean("verified"),
                about = profile.getString("about"),
            )
        }
    }.getOrDefault(emptyList())

    private fun encodeComments(comments: List<DemoCommentRecord>): String = JSONArray().apply {
        comments.forEach { comment ->
            put(
                JSONObject().apply {
                    put("id", comment.id)
                    put("user_id", comment.userId)
                    put("post_id", comment.postId)
                    put("body", comment.body)
                },
            )
        }
    }.toString()

    private fun decodeLocalComments(): List<DemoCommentRecord> = runCatching {
        val array = JSONArray(preferences.getString(KEY_LOCAL_COMMENTS, "[]"))
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            DemoCommentRecord(
                id = item.getInt("id"),
                userId = item.getInt("user_id"),
                postId = item.getInt("post_id"),
                body = item.getString("body"),
            )
        }
    }.getOrDefault(emptyList())

    private fun String.toIdSet(): Set<Int> =
        split(',').mapNotNull(String::toIntOrNull).toSet()

    private fun Set<Int>.toggle(id: Int): Set<Int> =
        if (id in this) this - id else this + id

    private fun Set<Int>.toCsv(): String = sorted().joinToString(",")

    private fun likedKey(userId: Int): String = "liked_ids_$userId"
    private fun shortlistKey(userId: Int): String = "shortlisted_ids_$userId"
    private fun followedKey(userId: Int): String = "followed_ids_$userId"
    private fun registeredKey(userId: Int): String = "registered_event_ids_$userId"
    private fun userNameKey(userId: Int): String = "user_name_$userId"
    private fun userCityKey(userId: Int): String = "user_city_$userId"
    private fun userLanguageKey(userId: Int): String = "user_language_$userId"
    private fun userStatusKey(userId: Int): String = "user_status_$userId"
    private fun biodataStatusKey(id: Int): String = "biodata_status_$id"
    private fun biodataVerifiedKey(id: Int): String = "biodata_verified_$id"
    private fun newsPublishedKey(id: Int): String = "news_published_$id"
    private fun reportStatusKey(id: Int): String = "report_status_$id"
    private fun paymentStatusKey(id: Int): String = "payment_status_$id"

    private companion object {
        const val PREFERENCES_NAME = "samajbook_demo"
        const val KEY_SEEDED_V3 = "seeded_full_website_v3"
        const val KEY_POSTS = "posts_v3"
        const val KEY_LOCAL_COMMENTS = "local_comments"
        const val KEY_CREATED_BIODATAS = "created_biodatas"
        const val KEY_CURRENT_PHONE = "current_phone"
        const val KEY_NOTICES_READ = "notices_read"
        const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        const val KEY_EVENT_REMINDERS = "event_reminders"
        const val DEFAULT_PHONE = "9000000001"
    }
}

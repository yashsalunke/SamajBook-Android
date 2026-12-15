package com.ysdigi.samajbook

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

data class DemoUser(
    val id: Int,
    val name: String,
    val phone: String,
    val role: String,
    val status: String,
    val district: String,
    val city: String,
    val language: String,
    val adminArea: String?,
    val email: String = "",
    val gotra: String = "",
    val state: String = "",
    val area: String = "",
) {
    val isStaff: Boolean get() = role in setOf("admin", "subadmin", "superadmin")
    val roleLabel: String
        get() = when (role) {
            "superadmin" -> "Super Admin"
            "subadmin" -> "Sub-admin"
            "admin" -> "Admin"
            else -> if (status == "pending") "Pending member" else "Member"
        }
}

data class DemoStats(
    val users: Int,
    val biodatas: Int,
    val posts: Int,
    val events: Int,
    val news: Int,
    val interests: Int,
    val payments: Int,
    val reports: Int,
    val auditLogs: Int,
)

data class DemoDataset(
    val users: List<DemoUser>,
    val profiles: List<BiodataProfile>,
    val posts: List<CommunityPost>,
    val events: List<SamajEvent>,
    val notices: List<AppNotice>,
    val initialLikesByUser: Map<Int, Set<Int>>,
    val initialShortlistsByUser: Map<Int, Set<Int>>,
    val stats: DemoStats,
)

class DemoDatasetLoader(private val context: Context) {
    fun load(): DemoDataset {
        val root = JSONObject(
            context.assets.open("demo_data.json").bufferedReader().use { it.readText() },
        )
        val users = root.getJSONArray("users").objects().map { item ->
            DemoUser(
                id = item.getInt("id"),
                name = item.getString("name"),
                phone = item.getString("phone"),
                role = item.optString("role", "user"),
                status = item.optString("status", "active"),
                district = item.nullableString("district").orEmpty(),
                city = item.nullableString("city").orEmpty(),
                language = item.optString("language", "hi"),
                adminArea = item.nullableString("admin_area"),
            )
        }
        val usersById = users.associateBy(DemoUser::id)
        val profiles = root.getJSONArray("biodatas").objects().map { item ->
            val name = item.optString("name", "सदस्य")
            BiodataProfile(
                id = item.getInt("id"),
                name = name,
                age = item.nullableString("dob").toAge(),
                city = item.nullableString("current_city")
                    ?: item.nullableString("district")
                    ?: "महाराष्ट्र",
                district = item.nullableString("district") ?: "महाराष्ट्र",
                education = item.nullableString("education") ?: "जानकारी उपलब्ध नहीं",
                profession = item.nullableString("occupation") ?: "जानकारी उपलब्ध नहीं",
                height = item.optInt("height_cm", 0).toHeight(),
                gotra = item.nullableString("gotra") ?: "जानकारी उपलब्ध नहीं",
                gender = if (item.optString("gender") == "male") "लड़का" else "लड़की",
                initial = name.take(1),
                tone = PROFILE_TONES[item.getInt("id").mod(PROFILE_TONES.size)],
                ownerId = item.getInt("user_id"),
                status = item.optString("status", "approved"),
                verified = item.optInt("verified") == 1,
                about = item.nullableString("about").orEmpty(),
            )
        }
        val posts = root.getJSONArray("posts").objects().map { item ->
            val author = usersById[item.getInt("user_id")]
            CommunityPost(
                id = item.getInt("id"),
                author = author?.name ?: "समाजBook सदस्य",
                location = author?.city?.ifBlank { author.district }?.ifBlank { "महाराष्ट्र" }
                    ?: "महाराष्ट्र",
                time = "डेमो पोस्ट",
                body = item.getString("body"),
                likes = item.optInt("likes_count"),
                comments = item.optInt("comments_count"),
                accent = PROFILE_TONES[item.getInt("id").mod(PROFILE_TONES.size)],
            )
        }
        val events = root.getJSONArray("events").objects().map { item ->
            val startsAt = item.nullableString("starts_at").orEmpty()
            SamajEvent(
                id = item.getInt("id"),
                day = startsAt.take(10).takeLast(2).ifBlank { "--" },
                month = startsAt.toMonthLabel(),
                title = item.getString("title"),
                place = item.nullableString("place") ?: "ऑनलाइन",
                time = startsAt.drop(11).take(5).ifBlank { "समय देखें" },
                description = item.nullableString("description").orEmpty(),
            )
        }
        val notices = root.getJSONArray("notifications").objects().mapIndexed { index, item ->
            val data = runCatching { JSONObject(item.optString("data")) }.getOrDefault(JSONObject())
            val type = data.optString("type", item.optString("type"))
            AppNotice(
                id = index + 1,
                icon = when (type) {
                    "event" -> "📅"
                    "interest" -> "❤"
                    else -> "✓"
                },
                title = data.optString("title", "डेमो सूचना"),
                detail = data.optString("body", data.optString("message", "समाजBook डेमो सूचना")),
                time = "डेमो",
                unread = item.isNull("read_at"),
            )
        }
        val likesByUser = root.getJSONArray("likes").objects()
            .groupBy { it.getInt("user_id") }
            .mapValues { (_, rows) -> rows.map { it.getInt("post_id") }.toSet() }
        val shortlistsByUser = root.getJSONArray("shortlists").objects()
            .groupBy { it.getInt("user_id") }
            .mapValues { (_, rows) -> rows.map { it.getInt("biodata_id") }.toSet() }
        val stats = DemoStats(
            users = users.size,
            biodatas = profiles.size,
            posts = posts.size,
            events = events.size,
            news = root.getJSONArray("newsItems").length(),
            interests = root.getJSONArray("interests").length(),
            payments = root.getJSONArray("payments").length(),
            reports = root.getJSONArray("reports").length(),
            auditLogs = root.getJSONArray("auditLogs").length(),
        )
        return DemoDataset(
            users = users,
            profiles = profiles,
            posts = posts,
            events = events,
            notices = notices,
            initialLikesByUser = likesByUser,
            initialShortlistsByUser = shortlistsByUser,
            stats = stats,
        )
    }

    private fun JSONArray.objects(): List<JSONObject> =
        (0 until length()).map(::getJSONObject)

    private fun JSONObject.nullableString(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf(String::isNotBlank)

    private fun String?.toAge(): Int {
        if (this == null) return 0
        return runCatching {
            Period.between(LocalDate.parse(this), LocalDate.now()).years
        }.getOrDefault(0)
    }

    private fun Int.toHeight(): String {
        if (this <= 0) return "—"
        val totalInches = (this / 2.54).roundToInt()
        return "${totalInches / 12}′ ${totalInches % 12}″"
    }

    private fun String.toMonthLabel(): String = runCatching {
        val date = LocalDate.parse(take(10), DateTimeFormatter.ISO_LOCAL_DATE)
        date.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH).uppercase()
    }.getOrDefault("---")

    private companion object {
        val PROFILE_TONES = listOf(
            0xFFB8262B,
            0xFF204A74,
            0xFFC47C07,
            0xFF2F7D57,
            0xFF701A24,
            0xFF5D3F8C,
        )
    }
}

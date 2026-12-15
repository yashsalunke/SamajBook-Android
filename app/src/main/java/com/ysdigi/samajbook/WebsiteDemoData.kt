package com.ysdigi.samajbook

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class DemoCommentRecord(
    val id: Int,
    val userId: Int,
    val postId: Int,
    val body: String,
)

data class DemoInterestRecord(
    val id: Int,
    val fromUserId: Int,
    val toUserId: Int,
    val status: String,
    val message: String,
)

data class DemoNewsItem(
    val id: Int,
    val type: String,
    val title: String,
    val body: String,
    val area: String,
    val eventAt: String?,
    val eventPlace: String?,
    val published: Boolean,
)

data class DemoSuccessStory(
    val id: Int,
    val coupleNames: String,
    val story: String,
    val published: Boolean,
)

data class DemoReportRecord(
    val id: Int,
    val reporterId: Int,
    val targetType: String,
    val targetId: Int,
    val reason: String,
    val status: String,
)

data class DemoPaymentRecord(
    val id: Int,
    val userId: Int,
    val amountPaise: Int,
    val currency: String,
    val purpose: String,
    val status: String,
    val note: String,
)

data class DemoAuditRecord(
    val id: Int,
    val adminId: Int,
    val action: String,
    val targetType: String,
    val targetId: Int?,
    val note: String,
    val createdAt: String,
)

data class DemoLookingForRecord(
    val id: Int,
    val userId: Int,
    val forWhom: String,
    val lookingFor: String,
    val ageMin: Int,
    val ageMax: Int,
    val educationLevel: String,
    val district: String,
    val note: String,
)

data class WebsiteDemoData(
    val comments: List<DemoCommentRecord>,
    val followsByUser: Map<Int, Set<Int>>,
    val interests: List<DemoInterestRecord>,
    val news: List<DemoNewsItem>,
    val stories: List<DemoSuccessStory>,
    val reports: List<DemoReportRecord>,
    val payments: List<DemoPaymentRecord>,
    val auditLogs: List<DemoAuditRecord>,
    val lookingForProfiles: List<DemoLookingForRecord>,
    val registrationsByUser: Map<Int, Set<Int>>,
)

class WebsiteDemoDataLoader(private val context: Context) {
    fun load(): WebsiteDemoData {
        val root = JSONObject(
            context.assets.open("demo_data.json").bufferedReader().use { it.readText() },
        )
        return WebsiteDemoData(
            comments = root.array("comments").objects().map { item ->
                DemoCommentRecord(
                    id = item.getInt("id"),
                    userId = item.getInt("user_id"),
                    postId = item.getInt("post_id"),
                    body = item.getString("body"),
                )
            },
            followsByUser = root.array("follows").objects()
                .groupBy { it.getInt("follower_id") }
                .mapValues { (_, rows) -> rows.map { it.getInt("following_id") }.toSet() },
            interests = root.array("interests").objects().map { item ->
                DemoInterestRecord(
                    id = item.getInt("id"),
                    fromUserId = item.getInt("from_user_id"),
                    toUserId = item.getInt("to_user_id"),
                    status = item.optString("status", "sent"),
                    message = item.optString("message"),
                )
            },
            news = root.array("newsItems").objects().map { item ->
                DemoNewsItem(
                    id = item.getInt("id"),
                    type = item.optString("type", "news"),
                    title = item.getString("title"),
                    body = item.optString("body"),
                    area = item.optString("area"),
                    eventAt = item.stringOrNull("event_at"),
                    eventPlace = item.stringOrNull("event_place"),
                    published = item.optInt("is_published") == 1,
                )
            },
            stories = root.array("successStories").objects().map { item ->
                DemoSuccessStory(
                    id = item.getInt("id"),
                    coupleNames = item.getString("couple_names"),
                    story = item.getString("story"),
                    published = item.optInt("is_published") == 1,
                )
            },
            reports = root.array("reports").objects().map { item ->
                DemoReportRecord(
                    id = item.getInt("id"),
                    reporterId = item.getInt("reporter_id"),
                    targetType = item.getString("target_type"),
                    targetId = item.getInt("target_id"),
                    reason = item.optString("reason"),
                    status = item.optString("status", "pending"),
                )
            },
            payments = root.array("payments").objects().map { item ->
                DemoPaymentRecord(
                    id = item.getInt("id"),
                    userId = item.getInt("user_id"),
                    amountPaise = item.getInt("amount_paise"),
                    currency = item.optString("currency", "INR"),
                    purpose = item.optString("purpose"),
                    status = item.optString("status"),
                    note = item.optString("note"),
                )
            },
            auditLogs = root.array("auditLogs").objects().map { item ->
                DemoAuditRecord(
                    id = item.getInt("id"),
                    adminId = item.getInt("admin_id"),
                    action = item.getString("action"),
                    targetType = item.optString("target_type"),
                    targetId = item.intOrNull("target_id"),
                    note = item.optString("note"),
                    createdAt = item.optString("created_at"),
                )
            },
            lookingForProfiles = root.array("lookingForProfiles").objects().map { item ->
                DemoLookingForRecord(
                    id = item.getInt("id"),
                    userId = item.getInt("user_id"),
                    forWhom = item.optString("for_whom"),
                    lookingFor = item.optString("looking_for"),
                    ageMin = item.optInt("age_min"),
                    ageMax = item.optInt("age_max"),
                    educationLevel = item.optString("education_level"),
                    district = item.optString("district"),
                    note = item.optString("note"),
                )
            },
            registrationsByUser = root.array("eventRegistrations").objects()
                .groupBy { it.getInt("user_id") }
                .mapValues { (_, rows) -> rows.map { it.getInt("event_id") }.toSet() },
        )
    }

    private fun JSONObject.array(key: String): JSONArray = optJSONArray(key) ?: JSONArray()

    private fun JSONArray.objects(): List<JSONObject> =
        (0 until length()).map(::getJSONObject)

    private fun JSONObject.stringOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf(String::isNotBlank)

    private fun JSONObject.intOrNull(key: String): Int? =
        if (isNull(key)) null else optInt(key)
}

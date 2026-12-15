package com.ysdigi.samajbook

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class LiveInterest(
    val id: Int,
    val fromBiodataId: Int,
    val toBiodataId: Int,
    val direction: String,
    val status: String,
    val message: String,
    val createdAt: String,
)

data class LiveSessionSnapshot(
    val user: DemoUser,
    val profiles: List<BiodataProfile>,
    val myProfiles: List<BiodataProfile>,
    val interests: List<LiveInterest>,
    val posts: List<CommunityPost>,
    val news: List<CommunityNews>,
    val events: List<SamajEvent>,
    val notices: List<AppNotice>,
    val likedIds: Set<Int>,
    val shortlistedIds: Set<Int>,
    val feedError: String? = null,
)

data class RegistrationInput(
    val name: String,
    val phone: String,
    val email: String,
    val password: String,
    val passwordConfirmation: String,
    val state: String,
    val district: String,
    val city: String,
    val gotra: String,
    val ref1Name: String,
    val ref1Phone: String,
    val ref2Name: String,
    val ref2Phone: String,
)

/** Website UpdateProfileRequest fields (AccountService::FIELDS) plus the optional password change. */
data class ProfileUpdateInput(
    val name: String,
    val email: String,
    val gotra: String,
    val state: String,
    val district: String,
    val city: String,
    val area: String,
    val currentPassword: String = "",
    val password: String = "",
    val passwordConfirmation: String = "",
)

class SamajBookApiException(
    val statusCode: Int,
    override val message: String,
    /** Laravel 422 `errors` map: field name to its first message. */
    val fieldErrors: Map<String, String> = emptyMap(),
) : IOException(message)

class SamajBookApiRepository(context: Context) {
    private val tokenStore = SecureTokenStore(context)
    private val client = SamajBookApiClient()
    private var sessionToken: String? = null

    /** Sets the language sent as Accept-Language and used for local error messages. */
    fun setLanguage(code: String) {
        client.languageCode = AppLanguage.fromCode(code).code
    }

    /** PUT me/language so the server sends notifications and emails in this language. */
    suspend fun saveLanguage(code: String) {
        setLanguage(code)
        client.saveLanguage(requireToken(), client.languageCode)
    }

    suspend fun login(phone: String, password: String): LiveSessionSnapshot {
        val login = client.login(phone, password, Build.MODEL.ifBlank { "Android" })
        saveSession(login.token)
        return loadSnapshot(login.user)
    }

    suspend fun register(input: RegistrationInput): LiveSessionSnapshot {
        val login = client.register(input, Build.MODEL.ifBlank { "Android" })
        saveSession(login.token)
        return loadSnapshot(login.user)
    }

    suspend fun restore(): LiveSessionSnapshot? {
        val token = tokenStore.load() ?: return null
        sessionToken = token
        return try {
            loadSnapshot(client.me(token))
        } catch (exception: SamajBookApiException) {
            if (exception.statusCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
                clearSession()
                null
            } else {
                throw exception
            }
        }
    }

    suspend fun refresh(): LiveSessionSnapshot = loadSnapshot(client.me(requireToken()))

    suspend fun logout() {
        val token = sessionToken ?: tokenStore.load()
        try {
            token?.let { client.logout(it) }
        } finally {
            clearSession()
        }
    }

    suspend fun search(
        forWhom: String? = null,
        query: String? = null,
        district: String? = null,
        verified: Boolean? = null,
    ): List<BiodataProfile> = client.biodatas(
        token = requireToken(),
        forWhom = forWhom,
        query = query,
        district = district,
        verified = verified,
    )

    suspend fun biodata(id: Int): BiodataProfile = client.biodata(requireToken(), id)

    suspend fun sendInterest(fromBiodataId: Int, toBiodataId: Int, message: String = ""): LiveInterest =
        client.sendInterest(requireToken(), fromBiodataId, toBiodataId, message)

    suspend fun respondToInterest(id: Int, accept: Boolean): LiveInterest =
        client.respondToInterest(requireToken(), id, if (accept) "accept" else "reject")

    suspend fun withdrawInterest(id: Int): LiveInterest =
        client.withdrawInterest(requireToken(), id)

    suspend fun toggleLike(postId: Int): Pair<Boolean, Int> =
        client.toggleLike(requireToken(), postId)

    suspend fun toggleShortlist(biodataId: Int): Boolean =
        client.toggleShortlist(requireToken(), biodataId)

    suspend fun createPost(body: String, visibility: String) {
        client.createPost(requireToken(), body, visibility)
    }

    suspend fun toggleEventRegistration(eventId: Int, registered: Boolean): Boolean =
        client.setEventRegistration(requireToken(), eventId, register = !registered)

    suspend fun readNotification(serverId: String) {
        client.readNotification(requireToken(), serverId)
    }

    suspend fun readAllNotifications() {
        client.readAllNotifications(requireToken())
    }

    suspend fun photo(path: String): ByteArray = client.photo(requireToken(), path)

    suspend fun updateProfile(input: ProfileUpdateInput): DemoUser =
        client.updateProfile(requireToken(), input)

    suspend fun notificationPreferences(): Map<String, Boolean> =
        client.notificationPreferences(requireToken())

    suspend fun saveNotificationPreferences(preferences: Map<String, Boolean>): Map<String, Boolean> =
        client.saveNotificationPreferences(requireToken(), preferences)

    /** DELETE me; on success the token is gone server-side, so the local session is cleared too. */
    suspend fun deleteAccount(password: String) {
        client.deleteAccount(requireToken(), password)
        clearSession()
    }

    fun clearSession() {
        sessionToken = null
        tokenStore.clear()
    }

    private fun saveSession(token: String) {
        sessionToken = token
        tokenStore.save(token)
    }

    private suspend fun loadSnapshot(user: DemoUser): LiveSessionSnapshot {
        val token = requireToken()
        val bootstrap = try {
            client.bootstrap(token)
        } catch (exception: SamajBookApiException) {
            if (exception.statusCode == HttpURLConnection.HTTP_UNAUTHORIZED) throw exception
            return emptySnapshot(user, exception.message)
        } catch (exception: IOException) {
            return emptySnapshot(user, client.localized("लाइव फ़ीड लोड नहीं हो सकी।"))
        }
        if (user.status != "active" && !user.isStaff) {
            return LiveSessionSnapshot(
                user = user,
                profiles = bootstrap.profiles,
                myProfiles = emptyList(),
                interests = emptyList(),
                posts = bootstrap.posts,
                news = bootstrap.news,
                events = bootstrap.events,
                notices = bootstrap.notices,
                likedIds = bootstrap.likedIds,
                shortlistedIds = bootstrap.shortlistedIds,
            )
        }
        val searchedProfiles = client.biodatas(token, forWhom = "bride") +
            client.biodatas(token, forWhom = "groom")
        val mine = client.myBiodatas(token)
        val interests = client.interests(token)
        val profiles = (bootstrap.profiles + searchedProfiles + mine).distinctBy(BiodataProfile::id)
        val knownIds = profiles.map(BiodataProfile::id).toSet()
        val relatedIds = interests.flatMap { listOf(it.fromBiodataId, it.toBiodataId) }
            .distinct()
            .filterNot(knownIds::contains)
        val related = relatedIds.mapNotNull { id ->
            runCatching { client.biodata(token, id) }.getOrNull()
        }
        return LiveSessionSnapshot(
            user = user,
            profiles = (profiles + related).distinctBy(BiodataProfile::id),
            myProfiles = mine,
            interests = interests,
            posts = bootstrap.posts,
            news = bootstrap.news,
            events = bootstrap.events,
            notices = bootstrap.notices,
            likedIds = bootstrap.likedIds,
            shortlistedIds = bootstrap.shortlistedIds,
        )
    }

    private fun emptySnapshot(user: DemoUser, error: String): LiveSessionSnapshot =
        LiveSessionSnapshot(
            user = user,
            profiles = emptyList(),
            myProfiles = emptyList(),
            interests = emptyList(),
            posts = emptyList(),
            news = emptyList(),
            events = emptyList(),
            notices = emptyList(),
            likedIds = emptySet(),
            shortlistedIds = emptySet(),
            feedError = error,
        )

    private fun requireToken(): String =
        sessionToken ?: tokenStore.load()?.also { sessionToken = it }
        ?: throw SamajBookApiException(
            HttpURLConnection.HTTP_UNAUTHORIZED,
            client.localized("कृपया फिर से लॉगिन करें।"),
        )
}

private data class LoginResponse(val token: String, val user: DemoUser)

private data class BootstrapResponse(
    val profiles: List<BiodataProfile>,
    val posts: List<CommunityPost>,
    val news: List<CommunityNews>,
    val events: List<SamajEvent>,
    val notices: List<AppNotice>,
    val likedIds: Set<Int>,
    val shortlistedIds: Set<Int>,
)

private class SamajBookApiClient {
    @Volatile
    var languageCode: String = AppLanguage.Hindi.code

    fun localized(hindi: String): String = translateText(hindi, AppLanguage.fromCode(languageCode))

    suspend fun saveLanguage(token: String, code: String) {
        request("PUT", "me/language", token, JSONObject().put("language", code))
    }

    suspend fun login(phone: String, password: String, deviceName: String): LoginResponse =
        authRequest(
            "auth/login",
            JSONObject()
                .put("phone", phone)
                .put("password", password)
                .put("device_name", deviceName),
        )

    suspend fun register(input: RegistrationInput, deviceName: String): LoginResponse =
        authRequest(
            "auth/register",
            JSONObject()
                .put("name", input.name)
                .put("phone", input.phone)
                .put("email", input.email.ifBlank { JSONObject.NULL })
                .put("password", input.password)
                .put("password_confirmation", input.passwordConfirmation)
                .put("state", input.state)
                .put("district", input.district)
                .put("city", input.city)
                .put("gotra", input.gotra.ifBlank { JSONObject.NULL })
                .put("ref1_name", input.ref1Name)
                .put("ref1_phone", input.ref1Phone)
                .put("ref2_name", input.ref2Name)
                .put("ref2_phone", input.ref2Phone)
                .put("consent", true)
                .put("device_name", deviceName),
        )

    suspend fun me(token: String): DemoUser =
        request("GET", "me", token).userObject().toDemoUser()

    suspend fun logout(token: String) {
        request("POST", "auth/logout", token)
    }

    suspend fun bootstrap(token: String): BootstrapResponse {
        val payload = request("GET", "bootstrap", token).dataObject()
        if (!payload.has("posts")) {
            throw SamajBookApiException(
                HttpURLConnection.HTTP_UNAVAILABLE,
                localized("सर्वर पर लाइव फ़ीड अभी चालू नहीं हुई है।"),
            )
        }
        val profiles = payload.array("profiles").objects().map { it.toBiodata() }
        val posts = payload.array("posts").objects().map { it.toPost() }
        val news = payload.array("news").objects().map { it.toNews() }
        val events = payload.array("events").objects().map { it.toEvent() }
        val notices = payload.array("notifications").objects().map { it.toNotice() }
        return BootstrapResponse(
            profiles = profiles,
            posts = posts,
            news = news,
            events = events,
            notices = notices,
            likedIds = payload.array("posts").objects()
                .filter { it.optBoolean("liked_by_me") }
                .mapTo(mutableSetOf()) { it.getInt("id") },
            shortlistedIds = payload.array("profiles").objects()
                .filter { it.optBoolean("shortlisted") }
                .mapTo(mutableSetOf()) { it.getInt("id") },
        )
    }

    suspend fun biodatas(
        token: String,
        forWhom: String? = null,
        query: String? = null,
        district: String? = null,
        verified: Boolean? = null,
    ): List<BiodataProfile> {
        val params = buildList {
            forWhom?.takeIf(String::isNotBlank)?.let { add("for" to it) }
            query?.takeIf(String::isNotBlank)?.let { add("q" to it) }
            district?.takeIf(String::isNotBlank)?.let { add("district" to it) }
            verified?.let { add("verified" to if (it) "1" else "0") }
        }
        return request("GET", "biodatas" + params.toQueryString(), token)
            .dataArray()
            .objects()
            .map { it.toBiodata() }
    }

    suspend fun myBiodatas(token: String): List<BiodataProfile> =
        request("GET", "biodatas/mine", token).dataArray().objects().map { it.toBiodata() }

    suspend fun biodata(token: String, id: Int): BiodataProfile =
        request("GET", "biodatas/$id", token).dataObject().toBiodata()

    suspend fun interests(token: String): List<LiveInterest> =
        request("GET", "interests", token).dataArray().objects().map { it.toInterest() }

    suspend fun sendInterest(
        token: String,
        fromBiodataId: Int,
        toBiodataId: Int,
        message: String,
    ): LiveInterest = request(
        method = "POST",
        path = "interests",
        token = token,
        body = JSONObject()
            .put("from_biodata_id", fromBiodataId)
            .put("to_biodata_id", toBiodataId)
            .put("message", message),
    ).dataObject().toInterest()

    suspend fun respondToInterest(token: String, id: Int, action: String): LiveInterest =
        request(
            method = "POST",
            path = "interests/$id/respond",
            token = token,
            body = JSONObject().put("action", action),
        ).dataObject().toInterest()

    suspend fun withdrawInterest(token: String, id: Int): LiveInterest =
        request("POST", "interests/$id/withdraw", token, JSONObject()).dataObject().toInterest()

    suspend fun toggleLike(token: String, postId: Int): Pair<Boolean, Int> {
        val response = request("POST", "posts/$postId/like", token, JSONObject())
        return response.optBoolean("liked") to response.optInt("count")
    }

    suspend fun toggleShortlist(token: String, biodataId: Int): Boolean =
        request("POST", "shortlist/$biodataId", token, JSONObject()).optBoolean("shortlisted")

    suspend fun createPost(token: String, body: String, visibility: String) {
        request(
            "POST",
            "posts",
            token,
            JSONObject()
                .put("body", body)
                .put("visibility", if (visibility.contains("शहर")) "city" else "members"),
        )
    }

    suspend fun setEventRegistration(token: String, eventId: Int, register: Boolean): Boolean =
        request(
            method = if (register) "POST" else "DELETE",
            path = "events/$eventId/register",
            token = token,
            body = if (register) JSONObject() else null,
        ).optBoolean("registered")

    suspend fun readNotification(token: String, serverId: String) {
        request("POST", "notifications/$serverId/read", token, JSONObject())
    }

    suspend fun readAllNotifications(token: String) {
        request("POST", "notifications/read-all", token, JSONObject())
    }

    suspend fun updateProfile(token: String, input: ProfileUpdateInput): DemoUser {
        val body = JSONObject()
            .put("name", input.name.trim())
            .put("email", input.email.trim().ifBlank { JSONObject.NULL })
            .put("gotra", input.gotra.trim().ifBlank { JSONObject.NULL })
            .put("state", input.state)
            .put("district", input.district)
            .put("city", input.city.trim())
            .put("area", input.area.trim().ifBlank { JSONObject.NULL })
        if (input.password.isNotEmpty()) {
            body.put("current_password", input.currentPassword)
                .put("password", input.password)
                .put("password_confirmation", input.passwordConfirmation)
        }
        return request("POST", "me", token, body).userObject().toDemoUser()
    }

    suspend fun notificationPreferences(token: String): Map<String, Boolean> =
        request("GET", "notification-preferences", token).toPreferences()

    suspend fun saveNotificationPreferences(token: String, preferences: Map<String, Boolean>): Map<String, Boolean> {
        val values = JSONObject()
        preferences.forEach { (group, enabled) -> values.put(group, enabled) }
        return request("PUT", "notification-preferences", token, JSONObject().put("preferences", values))
            .toPreferences()
    }

    suspend fun deleteAccount(token: String, password: String) {
        request("DELETE", "me", token, JSONObject().put("password", password))
    }

    private fun JSONObject.toPreferences(): Map<String, Boolean> {
        val payload = optJSONObject("data") ?: JSONObject()
        return payload.keys().asSequence().associateWith { payload.optBoolean(it, true) }
    }

    suspend fun photo(token: String, path: String): ByteArray = withContext(Dispatchers.IO) {
        val url = if (path.startsWith("http")) URL(path) else URL(API_ORIGIN + path)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "image/*")
            setRequestProperty("Authorization", "Bearer $token")
        }
        try {
            if (connection.responseCode !in 200..299) throw apiException(connection)
            connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun authRequest(path: String, body: JSONObject): LoginResponse {
        val response = request("POST", path, body = body)
        val payload = response.dataObject()
        val token = payload.optString("token").ifBlank { response.optString("token") }
        if (token.isBlank()) throw IOException(localized("समाजBook से सही जवाब नहीं मिला।"))
        return LoginResponse(
            token = token,
            user = response.userObject().toDemoUser(),
        )
    }

    private suspend fun request(
        method: String,
        path: String,
        token: String? = null,
        body: JSONObject? = null,
    ): JSONObject = withContext(Dispatchers.IO) {
        val connection = (URL(API_BASE_URL + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept-Language", languageCode)
            token?.let { setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                doOutput = true
                outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body.toString()) }
            }
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw apiException(connection)
            if (code == HttpURLConnection.HTTP_NO_CONTENT) JSONObject()
            else connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                reader.readText().takeIf(String::isNotBlank)?.let(::JSONObject) ?: JSONObject()
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun apiException(connection: HttpURLConnection): SamajBookApiException {
        val response = connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        val fieldErrors = runCatching {
            val errors = JSONObject(response).optJSONObject("errors") ?: JSONObject()
            errors.keys().asSequence()
                .mapNotNull { key -> errors.optJSONArray(key)?.optString(0)?.takeIf(String::isNotBlank)?.let { key to it } }
                .toMap()
        }.getOrDefault(emptyMap())
        val message = runCatching {
            val json = JSONObject(response)
            json.optString("message").ifBlank {
                val errors = json.optJSONObject("errors")
                errors?.keys()?.asSequence()?.firstOrNull()?.let { key ->
                    errors.optJSONArray(key)?.optString(0)
                }.orEmpty()
            }
        }.getOrDefault("").ifBlank {
            when (connection.responseCode) {
                401 -> localized("आपका सेशन खत्म हो गया है। कृपया फिर से लॉगिन करें।")
                403 -> localized("यह अकाउंट मंज़ूरी के इंतज़ार में है या यह सुविधा इस्तेमाल नहीं कर सकता।")
                404 -> localized("यह जानकारी अब उपलब्ध नहीं है।")
                422 -> localized("कृपया भरी गई जानकारी जाँच लें।")
                429 -> localized("बहुत ज़्यादा कोशिशें हुईं। थोड़ी देर रुककर फिर कोशिश करें।")
                503 -> localized("यह सेवा अभी कुछ देर के लिए उपलब्ध नहीं है।")
                else -> localized("सर्वर से जवाब नहीं मिला (:n)।")
                    .replace(":n", connection.responseCode.toString())
            }
        }
        return SamajBookApiException(connection.responseCode, message, fieldErrors)
    }

    private fun JSONObject.dataObject(): JSONObject = optJSONObject("data") ?: this
    private fun JSONObject.dataArray(): JSONArray = optJSONArray("data") ?: JSONArray()
    private fun JSONObject.array(key: String): JSONArray = optJSONArray(key) ?: JSONArray()

    private fun JSONObject.userObject(): JSONObject {
        val payload = dataObject()
        return payload.optJSONObject("user")
            ?: optJSONObject("user")
            ?: payload.takeIf { it.has("id") }
            ?: throw IOException(localized("समाजBook से सही जवाब नहीं मिला।"))
    }

    private fun JSONObject.toDemoUser(): DemoUser = DemoUser(
        id = getInt("id"),
        name = optString("name", "SamajBook member"),
        phone = optString("phone"),
        role = optString("role", "user"),
        status = optString("status", "active"),
        district = stringValue("district"),
        city = stringValue("city"),
        language = optString("language", "hi"),
        adminArea = null,
        email = stringValue("email"),
        gotra = stringValue("gotra"),
        state = stringValue("state"),
        area = stringValue("area"),
    )

    private fun JSONObject.toBiodata(): BiodataProfile {
        val name = optString("name", "Member")
        val heightCm = optInt("height_cm")
        return BiodataProfile(
            id = getInt("id"),
            name = name,
            age = optInt("age"),
            city = stringValue("current_city").ifBlank {
                stringValue("city").ifBlank { stringValue("district") }
            },
            district = stringValue("district"),
            education = stringValue("education").ifBlank { "जानकारी उपलब्ध नहीं" },
            profession = stringValue("occupation").ifBlank { "जानकारी उपलब्ध नहीं" },
            height = heightCm.toHeightText(),
            gotra = stringValue("gotra").ifBlank { "जानकारी उपलब्ध नहीं" },
            gender = if (optString("gender") == "male") "लड़का" else "लड़की",
            initial = name.take(1),
            tone = PROFILE_TONES[getInt("id").mod(PROFILE_TONES.size)],
            status = optString("status", "approved"),
            verified = optBoolean("verified"),
            about = stringValue("about"),
            primaryPhotoPath = stringValue("primary_photo_path"),
            contactPhone = stringValue("contact_phone"),
            photoMode = stringValue("photo_mode"),
        )
    }

    private fun JSONObject.toPost(): CommunityPost {
        val postUser = optJSONObject("user")
        return CommunityPost(
            id = getInt("id"),
            author = optString("author").ifBlank {
                postUser?.optString("name").orEmpty()
            }.ifBlank { "SamajBook member" },
            location = stringValue("location").ifBlank {
                postUser?.let { user ->
                    user.stringValue("city").ifBlank { user.stringValue("district") }
                }.orEmpty()
            },
            time = stringValue("created_at").toReadableTime(),
            body = stringValue("body"),
            likes = optInt("likes_count"),
            comments = optInt("comments_count"),
            accent = PROFILE_TONES[getInt("id").mod(PROFILE_TONES.size)],
        )
    }

    private fun JSONObject.toNews(): CommunityNews = CommunityNews(
        id = getInt("id"),
        type = optString("type", "news"),
        title = optString("title", "समाज समाचार"),
        body = stringValue("body"),
        area = stringValue("area"),
        time = stringValue("event_at").ifBlank {
            stringValue("created_at")
        }.toReadableTime(),
    )

    private fun JSONObject.toEvent(): SamajEvent {
        val parsed = runCatching { OffsetDateTime.parse(stringValue("starts_at")) }.getOrNull()
        return SamajEvent(
            id = getInt("id"),
            day = parsed?.dayOfMonth?.toString()?.padStart(2, '0') ?: "--",
            month = parsed?.month?.getDisplayName(java.time.format.TextStyle.SHORT, Locale.forLanguageTag("hi")) ?: "---",
            title = optString("title", "कार्यक्रम"),
            place = stringValue("place"),
            time = parsed?.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)) ?: "",
            description = stringValue("description"),
            registrationOpen = optBoolean("registration_open"),
            registered = optBoolean("registered"),
        )
    }

    private fun JSONObject.toNotice(): AppNotice = AppNotice(
        id = optString("id").hashCode(),
        icon = when (optString("type")) {
            "interest_received", "interest_accepted" -> "❤"
            "event" -> "📅"
            else -> "🔔"
        },
        title = optString("title", "सूचना"),
        detail = stringValue("message"),
        time = stringValue("created_at").toReadableTime(),
        unread = optBoolean("unread"),
        serverId = optString("id"),
    )

    private fun JSONObject.toInterest(): LiveInterest = LiveInterest(
        id = getInt("id"),
        fromBiodataId = getInt("from_biodata_id"),
        toBiodataId = getInt("to_biodata_id"),
        direction = optString("direction"),
        status = optString("status"),
        message = stringValue("message"),
        createdAt = stringValue("created_at"),
    )

    private fun JSONObject.stringValue(key: String): String =
        if (isNull(key)) "" else optString(key)

    private fun JSONArray.objects(): List<JSONObject> =
        (0 until length()).map(::getJSONObject)

    private fun List<Pair<String, String>>.toQueryString(): String =
        if (isEmpty()) "" else joinToString(prefix = "?", separator = "&") { (key, value) ->
            URLEncoder.encode(key, Charsets.UTF_8.name()) + "=" +
                URLEncoder.encode(value, Charsets.UTF_8.name())
        }

    private fun Int.toHeightText(): String {
        if (this <= 0) return "जानकारी उपलब्ध नहीं"
        val inches = (this / 2.54).toInt()
        return "${inches / 12}' ${inches % 12}\""
    }

    private fun String.toReadableTime(): String {
        val value = this
        if (value.isBlank()) return ""
        val parsed = runCatching { OffsetDateTime.parse(value) }.getOrNull() ?: return value.take(10)
        return parsed.format(DateTimeFormatter.ofPattern("dd MMM, h:mm a", Locale.forLanguageTag("hi")))
    }

    private companion object {
        const val API_ORIGIN = "https://stable-tan-porpoise-87.hostingersite.com"
        const val API_BASE_URL = "$API_ORIGIN/api/v1/"
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 20_000
        val PROFILE_TONES = listOf(
            0xFF8D2C35,
            0xFF31516E,
            0xFF5B6B42,
            0xFF8B5E3C,
            0xFF6E416B,
        )
    }
}

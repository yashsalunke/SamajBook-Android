package com.ysdigi.samajbook

data class BiodataProfile(
    val id: Int,
    val name: String,
    val age: Int,
    val city: String,
    val district: String,
    val education: String,
    val profession: String,
    val height: String,
    val gotra: String,
    val gender: String,
    val initial: String,
    val tone: Long,
    val ownerId: Int = 0,
    val status: String = "approved",
    val verified: Boolean = true,
    val about: String = "",
    val primaryPhotoPath: String = "",
    val contactPhone: String = "",
    val photoMode: String = "",
)

data class CommunityPost(
    val id: Int,
    val author: String,
    val location: String,
    val time: String,
    val body: String,
    val likes: Int,
    val comments: Int,
    val accent: Long,
)

data class CommunityNews(
    val id: Int,
    val type: String,
    val title: String,
    val body: String,
    val area: String,
    val time: String,
)

data class SamajEvent(
    val id: Int,
    val day: String,
    val month: String,
    val title: String,
    val place: String,
    val time: String,
    val description: String,
    val registrationOpen: Boolean = true,
    val registered: Boolean = false,
)

data class AppNotice(
    val id: Int,
    val icon: String,
    val title: String,
    val detail: String,
    val time: String,
    val unread: Boolean,
    val serverId: String = "",
)


package com.yazan.safetouch.model

data class UserProfile(
    val userId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val displayName: String = "",
    val email: String = "",
    val providerName: String = ""
)
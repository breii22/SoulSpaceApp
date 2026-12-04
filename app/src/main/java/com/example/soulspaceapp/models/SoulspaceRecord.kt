package com.example.soulspaceapp.models


data class SoulspaceRecord(
    val id: String = "",
    val username: String = "",
    val password: String = "",
    val mood: String = "",
    val petName: String = "",
    val petMessage: String = "",
    val rant: String = "",
    val profile: UserProfile = UserProfile()
)

data class UserProfile(
    val firstName: String = "",
    val middleName: String = "",
    val lastName: String = "",
    val age: String = "",
    val gender: String = ""
)


data class MoodRecord(
    val mood: String = "",
    val timestamp: Long = System.currentTimeMillis()
)


data class PetRecord(
    val petName: String = "",
    val petMessage: String = ""
)


data class RantRecord(
    val rantText: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
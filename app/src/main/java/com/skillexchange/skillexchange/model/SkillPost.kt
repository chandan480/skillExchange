package com.skillexchange.skillexchange.model

data class SkillPost(
    val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val title: String = "",
    val description: String = "",
    val requiredSkill: String = "",
    val pointsOffered: Int = 1,
    val status: String = "OPEN", // OPEN, IN_PROGRESS, COMPLETED
    val timestamp: Long = System.currentTimeMillis()
)

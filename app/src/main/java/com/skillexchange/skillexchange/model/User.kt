package com.skillexchange.skillexchange.model

data class User(
    val uid: String = "",
    val name: String = "",
    val skills: List<String> = emptyList(),
    val points: Int = 0,
    val trustScore: Double = 0.0,
    val totalSwaps: Int = 0
)

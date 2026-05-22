package com.skillexchange.skillexchange.model

data class SwapOffer(
    val id: String = "",
    val postId: String = "",
    val offererId: String = "",
    val offererName: String = "",
    val message: String = "",
    val status: String = "PENDING" // PENDING, ACCEPTED, REJECTED
)

package com.example.ta_papb.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Review(
    val id: String? = null,
    val user_id: String? = null,
    val rating: Int = 0,
    val comment: String? = null,
    val photo_url: String? = null,
    val created_at: String? = null
)

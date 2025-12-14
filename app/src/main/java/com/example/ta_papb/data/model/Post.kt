package com.example.ta_papb.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Post(
    val id: String? = null,
    val user_id: String,
    val content: String,          // isi teks (review panjang / rekomendasi)
    val image_url: String? = null,
    val likes_count: Int = 0,
    val created_at: String? = null
)

package com.example.ta_papb.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Book(
    val id: String? = null,
    val title: String,
    val author: String,
    val price: Double,
    val stock: Int,
    val description: String,
    val cover_url: String? = null
)

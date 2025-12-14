package com.example.ta_papb.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Transaction(
    val id: String? = null,
    val user_id: String,
    val book_title: String,
    val amount: Double,
    val date: String,              // bisa ISO date string
    val note: String? = null,
    val receipt_url: String? = null
)

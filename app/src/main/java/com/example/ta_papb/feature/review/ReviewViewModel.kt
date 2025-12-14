package com.example.ta_papb.feature.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ta_papb.data.SupabaseManager
import com.example.ta_papb.data.model.Review
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ReviewViewModel : ViewModel() {

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews

    // Load semua review
    fun loadReviews() {
        viewModelScope.launch {
            try {
                val result = SupabaseManager.postgrest
                    .from("reviews")
                    .select()
                    .decodeList<Review>()        // pola resmi: select().decodeList<T>() [web:3][web:6]

                _reviews.value = result
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Tambah review baru (dipakai ReviewScreen saat submit form + upload foto)
    fun addReview(review: Review) {
        viewModelScope.launch {
            try {
                SupabaseManager.postgrest
                    .from("reviews")
                    .insert(review)              // insert(T) adalah suspend function di supabase-kt [web:25]

                loadReviews()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Hapus review berdasarkan ID
    fun deleteReview(reviewId: String) {
        viewModelScope.launch {
            try {
                SupabaseManager.postgrest
                    .from("reviews")
                    .delete {
                        filter {
                            eq("id", reviewId)    // contoh resmi filter delete di docs Kotlin [web:10][web:16]
                        }
                    }

                loadReviews()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

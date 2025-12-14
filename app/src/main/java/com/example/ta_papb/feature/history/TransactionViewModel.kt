package com.example.ta_papb.feature.history

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ta_papb.data.SupabaseManager
import com.example.ta_papb.data.model.Transaction
import com.example.ta_papb.data.uploadBitmapImage
import com.example.ta_papb.data.uploadImageFromUri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TransactionViewModel : ViewModel() {

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    fun loadTransactions() {
        viewModelScope.launch {
            try {
                val userId = SupabaseManager.auth.currentUserOrNull()?.id ?: return@launch
                val result = SupabaseManager.postgrest
                    .from("transactions")
                    .select {
                        filter { eq("user_id", userId) }
                    }
                    .decodeList<Transaction>()                     // read list transaksi [web:5][web:113]
                _transactions.value = result
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addTransaction(
        context: Context,
        bookTitle: String,
        amount: Double,
        date: String,
        note: String?,
        receiptUri: Uri?,
        receiptBitmap: Bitmap?
    ) {
        viewModelScope.launch {
            try {
                val userId = SupabaseManager.auth.currentUserOrNull()?.id ?: return@launch

                val receiptUrl = when {
                    receiptUri != null -> SupabaseManager.uploadImageFromUri(context, receiptUri)
                    receiptBitmap != null -> SupabaseManager.uploadBitmapImage(receiptBitmap)
                    else -> null
                }

                val tx = Transaction(
                    user_id = userId,
                    book_title = bookTitle,
                    amount = amount,
                    date = date,
                    note = note,
                    receipt_url = receiptUrl
                )

                SupabaseManager.postgrest
                    .from("transactions")
                    .insert(tx)                                       // create transaksi [web:113]

                loadTransactions()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateTransactionNote(
        id: String,
        newNote: String?
    ) {
        viewModelScope.launch {
            try {
                SupabaseManager.postgrest
                    .from("transactions")
                    .update(
                        mapOf("note" to newNote)
                    ) {
                        filter { eq("id", id) }
                    }                                                // update catatan [web:5][web:87]
                loadTransactions()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            try {
                SupabaseManager.postgrest
                    .from("transactions")
                    .delete {
                        filter { eq("id", id) }
                    }                                                // hapus riwayat tertentu [web:10][web:113]
                loadTransactions()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

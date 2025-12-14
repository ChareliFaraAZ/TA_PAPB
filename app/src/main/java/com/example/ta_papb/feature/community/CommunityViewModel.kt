package com.example.ta_papb.feature.community

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ta_papb.data.SupabaseManager
import com.example.ta_papb.data.model.Post
import com.example.ta_papb.data.uploadBitmapImage
import com.example.ta_papb.data.uploadImageFromUri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CommunityViewModel : ViewModel() {

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts

    fun loadPosts() {
        viewModelScope.launch {
            try {
                val result = SupabaseManager.postgrest
                    .from("posts")
                    .select {
                        order(column = "created_at", order = io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                    }                                          // urutkan created_at desc [web:137]
                    .decodeList<Post>()
                _posts.value = result
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addPost(
        context: Context,
        content: String,
        imageUri: Uri?,
        imageBitmap: Bitmap?
    ) {
        viewModelScope.launch {
            try {
                val userId = SupabaseManager.auth.currentUserOrNull()?.id ?: return@launch

                val imageUrl = when {
                    imageUri != null -> SupabaseManager.uploadImageFromUri(context, imageUri)
                    imageBitmap != null -> SupabaseManager.uploadBitmapImage(imageBitmap)
                    else -> null
                }

                val post = Post(
                    user_id = userId,
                    content = content,
                    image_url = imageUrl
                )

                SupabaseManager.postgrest
                    .from("posts")
                    .insert(post)                              // create post [web:113]

                loadPosts()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updatePost(
        post: Post,
        newContent: String
    ) {
        viewModelScope.launch {
            try {
                SupabaseManager.postgrest
                    .from("posts")
                    .update(
                        mapOf("content" to newContent)
                    ) {
                        filter { eq("id", post.id!!) }
                    }                                         // edit isi posting [web:5][web:87]
                loadPosts()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deletePost(id: String) {
        viewModelScope.launch {
            try {
                SupabaseManager.postgrest
                    .from("posts")
                    .delete {
                        filter { eq("id", id) }
                    }                                         // hapus posting [web:10][web:113]
                loadPosts()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun likePost(post: Post) {
        viewModelScope.launch {
            try {
                val newLikes = post.likes_count + 1
                SupabaseManager.postgrest
                    .from("posts")
                    .update(
                        mapOf("likes_count" to newLikes)
                    ) {
                        filter { eq("id", post.id!!) }
                    }                                         // increment like sederhana [web:5][web:135]
                loadPosts()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

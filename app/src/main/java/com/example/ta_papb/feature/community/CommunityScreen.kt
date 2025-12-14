package com.example.ta_papb.feature.community

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.ta_papb.data.model.Post

@Composable
fun CommunityScreen(
    viewModel: CommunityViewModel = viewModel()
) {
    val posts by viewModel.posts.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.loadPosts() }

    var editingPost by remember { mutableStateOf<Post?>(null) }
    var editText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        PostForm { content, uri, bitmap ->
            viewModel.addPost(context, content, uri, bitmap)
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(posts) { post ->
                PostItem(
                    post = post,
                    onLike = { viewModel.likePost(post) },
                    onEdit = {
                        editingPost = post
                        editText = post.content
                    },
                    onDelete = { post.id?.let { viewModel.deletePost(it) } }
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (editingPost != null) {
        AlertDialog(
            onDismissRequest = { editingPost = null },
            title = { Text("Edit Postingan") },
            text = {
                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    editingPost?.let { viewModel.updatePost(it, editText) }
                    editingPost = null
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { editingPost = null }) { Text("Batal") }
            }
        )
    }
}
@Composable
fun PostForm(
    onSubmit: (String, Uri?, Bitmap?) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> imageUri = uri; imageBitmap = null }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> imageBitmap = bitmap; imageUri = null }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Bagikan sesuatu...") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Row {
                Button(onClick = { galleryLauncher.launch("image/*") }) { Text("Galeri") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { cameraLauncher.launch(null) }) { Text("Kamera") }
            }

            Spacer(Modifier.height(8.dp))

            when {
                imageUri != null -> Image(
                    painter = rememberAsyncImagePainter(imageUri),
                    contentDescription = "Foto Postingan",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
                imageBitmap != null -> Image(
                    bitmap = imageBitmap!!.asImageBitmap(),
                    contentDescription = "Foto Postingan",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    if (content.isNotBlank()) {
                        onSubmit(content, imageUri, imageBitmap)
                        content = ""
                        imageUri = null
                        imageBitmap = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Posting")
            }
        }
    }
}
@Composable
fun PostItem(
    post: Post,
    onLike: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(post.content)

            post.image_url?.let {
                Spacer(Modifier.height(8.dp))
                Image(
                    painter = rememberAsyncImagePainter(it),
                    contentDescription = "Foto Postingan",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row {
                    IconButton(onClick = onLike) {
                        Icon(Icons.Default.Favorite, contentDescription = "Like")
                    }
                    Text(text = post.likes_count.toString())
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus")
                    }
                }
            }
        }
    }
}


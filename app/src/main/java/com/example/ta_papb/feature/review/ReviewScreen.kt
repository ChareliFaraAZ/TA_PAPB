package com.example.ta_papb.feature.review

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.ta_papb.data.SupabaseManager
import com.example.ta_papb.data.model.Review
import com.example.ta_papb.data.uploadBitmapImage
import com.example.ta_papb.data.uploadImageFromUri
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat


@Composable
fun ReviewScreen(
    viewModel: ReviewViewModel = viewModel()
) {
    val reviews by viewModel.reviews.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope() // Scope untuk suspend function

    // Load reviews saat pertama kali
    LaunchedEffect(Unit) {
        viewModel.loadReviews()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // FORM TAMBAH ULASAN
        ReviewForm { rating, comment, photoUri, cameraBitmap ->
            coroutineScope.launch {
                val userId = SupabaseManager.auth.currentUserOrNull()?.id ?: ""
                val photoUrl = when {
                    photoUri != null -> SupabaseManager.uploadImageFromUri(context, photoUri)
                    cameraBitmap != null -> SupabaseManager.uploadBitmapImage(cameraBitmap)
                    else -> null
                }

                viewModel.addReview(
                    Review(
                        user_id = userId,
                        rating = rating,
                        comment = comment,
                        photo_url = photoUrl
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // LIST ULASAN
        LazyColumn {
            items(reviews) { review ->
                ReviewItem(
                    review = review,
                    onDelete = { review.id?.let { viewModel.deleteReview(it) } },
                    onEdit = { /* bisa dikembangkan */ }
                )
            }
        }
    }
}

@Composable
fun ReviewForm(
    onSubmit: (Int, String, Uri?, Bitmap?) -> Unit
) {
    val context = LocalContext.current

    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var cameraBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val galleryLauncher: ActivityResultLauncher<String> =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            photoUri = uri
            cameraBitmap = null
        }

    val cameraLauncher: ActivityResultLauncher<Void?> =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            cameraBitmap = bitmap
            photoUri = null
        }

    // Launcher untuk minta izin kamera
    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                cameraLauncher.launch(null)
            } else {
                // opsional: tampilkan snackbar/toast kalau perlu
            }
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Tambah Ulasan", style = MaterialTheme.typography.titleMedium)

            Row {
                for (i in 1..5) {
                    IconButton(onClick = { rating = i }) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating $i",
                            tint = if (i <= rating) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Komentar") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row {
                Button(onClick = { galleryLauncher.launch("image/*") }) { Text("Galeri") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    val hasPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED

                    if (hasPermission) {
                        cameraLauncher.launch(null)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }) { Text("Kamera") }
            }

            photoUri?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    painter = rememberAsyncImagePainter(it),
                    contentDescription = "Preview Foto",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
            }

            cameraBitmap?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = "Preview Kamera",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (rating > 0 && comment.isNotBlank()) {
                        onSubmit(rating, comment, photoUri, cameraBitmap)
                        rating = 0
                        comment = ""
                        photoUri = null
                        cameraBitmap = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kirim Ulasan")
            }
        }
    }
}


@Composable
fun ReviewItem(
    review: Review,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Rating bintang
            Row {
                repeat(review.rating) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Komentar
            review.comment?.let {
                Text(it)
            }

            // Foto review dari Supabase Storage (URL)
            review.photo_url?.let { url ->
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    painter = rememberAsyncImagePainter(url),
                    contentDescription = "Foto Review",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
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

package com.example.ta_papb.feature.wishlist

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.ta_papb.data.model.WishlistItem


@Composable
fun WishlistScreen(
    viewModel: WishlistViewModel = viewModel()
) {
    val wishlist by viewModel.wishlist.collectAsState()
    val context = LocalContext.current

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        // Form tambah wishlist
        WishlistForm { bookTitle, note, photoUri, cameraBitmap ->
            viewModel.addWishlist(context, bookTitle, note, photoUri, cameraBitmap)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // LazyRow wishlist
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(wishlist) { item ->
                WishlistCard(
                    item = item,
                    onDelete = { item.id?.let { viewModel.deleteWishlist(it) } } // aman untuk nullable id
                )
            }
        }
    }
}

@Composable
fun WishlistForm(
    onSubmit: (String, String?, Uri?, Bitmap?) -> Unit
) {
    var bookTitle by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var cameraBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> photoUri = uri; cameraBitmap = null }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> cameraBitmap = bitmap; photoUri = null }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = bookTitle,
                onValueChange = { bookTitle = it },
                label = { Text("Judul Buku") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan Pribadi (opsional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row {
                Button(onClick = { galleryLauncher.launch("image/*") }) { Text("Galeri") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { cameraLauncher.launch(null) }) { Text("Kamera") }
            }

            Spacer(modifier = Modifier.height(8.dp))
            if (photoUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(photoUri),
                    contentDescription = "Preview Foto",
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
            } else if (cameraBitmap != null) {
                Image(
                    bitmap = cameraBitmap!!.asImageBitmap(),
                    contentDescription = "Preview Kamera",
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (bookTitle.isNotBlank()) {
                        onSubmit(bookTitle, note.ifBlank { null }, photoUri, cameraBitmap)
                        bookTitle = ""
                        note = ""
                        photoUri = null
                        cameraBitmap = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tambah Wishlist")
            }
        }
    }
}

@Composable
fun WishlistCard(
    item: WishlistItem,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.width(200.dp).height(280.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(item.book_title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            item.note?.let { Text(it) }
            Spacer(modifier = Modifier.height(8.dp))
            item.photo_url?.let { url ->
                Image(
                    painter = rememberAsyncImagePainter(url),
                    contentDescription = "Foto Wishlist",
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onDelete, modifier = Modifier.fillMaxWidth()) { Text("Hapus") }
        }
    }
}

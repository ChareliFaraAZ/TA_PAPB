package com.example.ta_papb.feature.catalog


import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items           // <- WAJIB untuk items(books)
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.ta_papb.data.model.Book


@Composable
fun BookCatalogScreen(
    viewModel: BookViewModel = viewModel()
) {
    val books by viewModel.books.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.loadBooks() }

    var editingBook by remember { mutableStateOf<Book?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        BookForm(
            editingBook = editingBook,
            onSubmit = { title, author, price, stock, desc, uri, bitmap ->
                if (editingBook == null) {
                    viewModel.addBook(context, title, author, price, stock, desc, uri, bitmap)
                } else {
                    viewModel.updateBook(
                        context,
                        existing = editingBook!!,
                        title = title,
                        author = author,
                        price = price,
                        stock = stock,
                        description = desc,
                        coverUri = uri,
                        coverBitmap = bitmap
                    )
                    editingBook = null
                }
            },
            onCancelEdit = { editingBook = null }
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(books) { book ->
                BookItem(
                    book = book,
                    onEdit = { editingBook = book },
                    onDelete = { book.id?.let { viewModel.deleteBook(it) } }
                )
            }
        }
    }
}
@Composable
fun BookForm(
    editingBook: Book?,
    onSubmit: (String, String, Double, Int, String, Uri?, Bitmap?) -> Unit,
    onCancelEdit: () -> Unit
) {
    val isEdit = editingBook != null

    var title by remember { mutableStateOf(editingBook?.title ?: "") }
    var author by remember { mutableStateOf(editingBook?.author ?: "") }
    var priceText by remember { mutableStateOf(editingBook?.price?.toString() ?: "") }
    var stockText by remember { mutableStateOf(editingBook?.stock?.toString() ?: "") }
    var desc by remember { mutableStateOf(editingBook?.description ?: "") }
    var coverUri by remember { mutableStateOf<Uri?>(null) }
    var coverBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> coverUri = uri; coverBitmap = null }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> coverBitmap = bitmap; coverUri = null }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(if (isEdit) "Edit Buku" else "Tambah Buku Baru")

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text("Penulis") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text("Harga") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = stockText,
                onValueChange = { stockText = it },
                label = { Text("Stok") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Deskripsi") },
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
                coverUri != null -> Image(
                    painter = rememberAsyncImagePainter(coverUri),
                    contentDescription = "Cover",
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
                coverBitmap != null -> Image(
                    bitmap = coverBitmap!!.asImageBitmap(),
                    contentDescription = "Cover",
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
                editingBook?.cover_url != null -> Image(
                    painter = rememberAsyncImagePainter(editingBook.cover_url),
                    contentDescription = "Cover",
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        val price = priceText.toDoubleOrNull() ?: 0.0
                        val stock = stockText.toIntOrNull() ?: 0
                        if (title.isNotBlank() && author.isNotBlank()) {
                            onSubmit(title, author, price, stock, desc, coverUri, coverBitmap)
                            if (!isEdit) {
                                title = ""; author = ""; priceText = ""; stockText = ""; desc = ""
                                coverUri = null; coverBitmap = null
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (isEdit) "Simpan Perubahan" else "Tambah Buku") }

                if (isEdit) {
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { onCancelEdit() },
                        modifier = Modifier.weight(1f)
                    ) { Text("Batal") }
                }
            }
        }
    }
}
@Composable
fun BookItem(
    book: Book,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(book.title, style = MaterialTheme.typography.titleMedium)
            Text("oleh ${book.author}")
            Text("Harga: Rp${book.price}")
            Text("Stok: ${book.stock}")
            Spacer(Modifier.height(4.dp))
            Text(book.description)

            book.cover_url?.let {
                Spacer(Modifier.height(8.dp))
                Image(
                    painter = rememberAsyncImagePainter(it),
                    contentDescription = "Cover",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Hapus") }
            }
        }
    }
}

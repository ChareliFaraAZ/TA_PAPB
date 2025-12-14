package com.example.ta_papb.feature.history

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.ta_papb.data.model.Transaction

@Composable
fun HistoryScreen(
    viewModel: TransactionViewModel = viewModel()
) {
    val transactions by viewModel.transactions.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.loadTransactions() }

    var editingNoteTx by remember { mutableStateOf<Transaction?>(null) }
    var noteText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Form tambah transaksi (sederhana, bisa kamu sesuaikan)
        TransactionForm { bookTitle, amount, date, note, uri, bitmap ->
            viewModel.addTransaction(context, bookTitle, amount, date, note, uri, bitmap)
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(transactions) { tx ->
                TransactionItem(
                    tx = tx,
                    onEditNote = {
                        editingNoteTx = tx
                        noteText = tx.note.orEmpty()
                    },
                    onDelete = { tx.id?.let { viewModel.deleteTransaction(it) } }
                )
            }
        }
    }

    if (editingNoteTx != null) {
        AlertDialog(
            onDismissRequest = { editingNoteTx = null },
            title = { Text("Edit Catatan") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    editingNoteTx?.id?.let { viewModel.updateTransactionNote(it, noteText.ifBlank { null }) }
                    editingNoteTx = null
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteTx = null }) { Text("Batal") }
            }
        )
    }
}
@Composable
fun TransactionForm(
    onSubmit: (String, Double, String, String?, Uri?, Bitmap?) -> Unit
) {
    var bookTitle by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }        // bisa pakai date picker nanti
    var note by remember { mutableStateOf("") }
    var receiptUri by remember { mutableStateOf<Uri?>(null) }
    var receiptBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> receiptUri = uri; receiptBitmap = null }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> receiptBitmap = bitmap; receiptUri = null }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Tambah Transaksi")

            OutlinedTextField(
                value = bookTitle,
                onValueChange = { bookTitle = it },
                label = { Text("Judul Buku") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Total Bayar") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Tanggal (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan (opsional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Row {
                Button(onClick = { galleryLauncher.launch("image/*") }) { Text("Galeri Struk") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { cameraLauncher.launch(null) }) { Text("Foto Struk") }
            }

            Spacer(Modifier.height(8.dp))

            when {
                receiptUri != null -> Image(
                    painter = rememberAsyncImagePainter(receiptUri),
                    contentDescription = "Struk",
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                )
                receiptBitmap != null -> Image(
                    bitmap = receiptBitmap!!.asImageBitmap(),
                    contentDescription = "Struk",
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (bookTitle.isNotBlank() && amount > 0) {
                        onSubmit(bookTitle, amount, date, note.ifBlank { null }, receiptUri, receiptBitmap)
                        bookTitle = ""; amountText = ""; date = ""; note = ""
                        receiptUri = null; receiptBitmap = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Transaksi")
            }
        }
    }
}
@Composable
fun TransactionItem(
    tx: Transaction,
    onEditNote: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(tx.book_title, style = MaterialTheme.typography.titleMedium)
            Text("Total: Rp${tx.amount}")
            Text("Tanggal: ${tx.date}")
            tx.note?.let {
                Spacer(Modifier.height(4.dp))
                Text("Catatan: $it")
            }
            tx.receipt_url?.let {
                Spacer(Modifier.height(8.dp))
                Image(
                    painter = rememberAsyncImagePainter(it),
                    contentDescription = "Struk",
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEditNote) { Icon(Icons.Default.Edit, contentDescription = "Edit Catatan") }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Hapus") }
            }
        }
    }
}

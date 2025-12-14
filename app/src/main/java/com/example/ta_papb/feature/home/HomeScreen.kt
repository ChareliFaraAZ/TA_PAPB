package com.example.ta_papb.feature.home

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.Bitmap
import com.example.ta_papb.data.uploadBitmapImage


import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.json.JsonPrimitive

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.ta_papb.data.SupabaseManager
import io.github.jan.supabase.gotrue.user.UserUpdateBuilder
import com.example.ta_papb.data.uploadImageFromUri   // pakai fungsi upload yang sudah ada

@OptIn(
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onReview: () -> Unit = {},
    onWishlist: () -> Unit = {},
    onKatalog: () -> Unit = {},
    onHistory: () -> Unit = {},
    onCommunity: () -> Unit = {}
) {
    var currentUser by remember { mutableStateOf(SupabaseManager.auth.currentUserOrNull()) }

    val email = currentUser?.email ?: "user@bookstore.app"
    val displayName = currentUser?.userMetadata?.get("full_name")?.toString()
        ?: email.substringBefore("@")
    val avatarUrl = currentUser?.userMetadata?.get("avatar_url")?.toString()



    var showEditProfile by remember { mutableStateOf(false) }

    val menus = listOf(
        HomeMenu("Review & Rating", Icons.Default.Star, onReview, Color(0xFFEEF2FF)),
        HomeMenu("Wishlist", Icons.Default.Favorite, onWishlist, Color(0xFFFFEBEE)),
        HomeMenu("Pengelolaan Data Buku", Icons.Default.MenuBook, onKatalog, Color(0xFFE3F2FD)),
        HomeMenu("History", Icons.Default.History, onHistory, Color(0xFFE8F5E9)),
        HomeMenu("Community", Icons.Default.People, onCommunity, Color(0xFFFFF3E0))
    )


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("BookStore", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            SupabaseManager.auth.signOut()
                            onLogout()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Logout"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {

            // Kartu profil (diambil dari data login) + tombol edit
            ProfileCard(
                name = displayName,
                email = email,
                avatarUrl = avatarUrl,
                onEditClick = { showEditProfile = true }
            )


            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Menu utama",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(menus) { menu ->
                    HomeMenuCard(menu)
                }
            }
        }
    }

    if (showEditProfile) {
        EditProfileDialog(
            initialName = displayName,
            onDismiss = { showEditProfile = false },
            onProfileUpdated = {
                currentUser = SupabaseManager.auth.currentUserOrNull()
            }
        )
    }
}



@Composable
fun HomeMenuCard(menu: HomeMenu) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.05f)
            .clickable { menu.onClick() },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = menu.backgroundColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = menu.icon,
                    contentDescription = menu.title,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = menu.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}


@Composable
fun ProfileCard(
    name: String,
    email: String,
    avatarUrl: String?,
    onEditClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                if (!avatarUrl.isNullOrBlank()) {
                    Image(
                        painter = rememberAsyncImagePainter(avatarUrl),
                        contentDescription = "Foto profil",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    Text(
                        text = name.firstOrNull()?.uppercase() ?: "U",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }


            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }

            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit profil",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

data class HomeMenu(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val backgroundColor: Color
)

@Composable
fun EditProfileDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onProfileUpdated: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initialName) }
    var avatarUri by remember { mutableStateOf<Uri?>(null) }
    var avatarBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val scope = rememberCoroutineScope()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        avatarUri = uri
        avatarBitmap = null
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = TakePicturePreview()
    ) { bitmap ->
        avatarBitmap = bitmap
        avatarUri = null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profil") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama lengkap") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row {
                    Button(onClick = { galleryLauncher.launch("image/*") }) {
                        Text("Galeri")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { cameraLauncher.launch(null) }) {
                        Text("Kamera")
                    }
                }
                when {
                    avatarUri != null -> {
                        Spacer(Modifier.height(8.dp))
                        Image(
                            painter = rememberAsyncImagePainter(avatarUri),
                            contentDescription = "Preview Avatar",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                    }

                    avatarBitmap != null -> {
                        Spacer(Modifier.height(8.dp))
                        Image(
                            bitmap = avatarBitmap!!.asImageBitmap(),
                            contentDescription = "Preview Avatar",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                scope.launch {
                    val avatarUrl = when {
                        avatarUri != null ->
                            SupabaseManager.uploadImageFromUri(context, avatarUri!!)

                        avatarBitmap != null ->
                            SupabaseManager.uploadBitmapImage(avatarBitmap!!) // kalau sudah punya fungsi ini
                        else -> null
                    }

                    SupabaseManager.auth.updateUser {
                        data {
                            put("full_name", JsonPrimitive(name))
                            avatarUrl?.let { url ->
                                put("avatar_url", JsonPrimitive(url))
                            }
                        }
                    }

                    onProfileUpdated()
                    onDismiss()

                }
            }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

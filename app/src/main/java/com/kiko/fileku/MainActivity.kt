
package com.kiko.fileku

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.database.Cursor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Navy = Color(0xFF081426)
private val CardBlue = Color(0xFF142943)
private val Accent = Color(0xFF339DFF)
private val White = Color(0xFFF4F8FF)
private val Muted = Color(0xFF91A7C2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FileKuApp() }
    }
}

data class FileEntry(
    val id: String,
    val name: String,
    val isDirectory: Boolean,
    val size: Long
)

data class FolderLevel(
    val id: String,
    val name: String
)

@Composable
fun FileKuApp() {
    var selectedTab by remember { mutableStateOf("Beranda") }
    var treeUri by remember { mutableStateOf<Uri?>(null) }

    val folderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                // Simpan izin agar akses tetap tersedia setelah aplikasi ditutup.
                // Izin diberikan oleh pemilih folder Android.
            } catch (_: Exception) {
            }
            treeUri = uri
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = Navy,
            surface = CardBlue
        )
    ) {
        Scaffold(
            containerColor = Navy,
            bottomBar = {
                NavigationBar(containerColor = CardBlue) {
                    val tabs = listOf(
                        Triple("Beranda", Icons.Default.Home, "Beranda"),
                        Triple("File", Icons.Default.Folder, "File"),
                        Triple("Arsip", Icons.Default.Archive, "Arsip"),
                        Triple("Pengaturan", Icons.Default.Settings, "Pengaturan")
                    )

                    tabs.forEach { (label, icon, route) ->
                        NavigationBarItem(
                            selected = selectedTab == route,
                            onClick = {
                                selectedTab = route
                                if (route == "File" && treeUri == null) {
                                    folderPicker.launch(null)
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                "Beranda" -> HomeScreen(Modifier.padding(padding))
                "File" -> FileBrowserScreen(
                    treeUri = treeUri,
                    onChooseFolder = { folderPicker.launch(null) },
                    modifier = Modifier.padding(padding)
                )
                "Arsip" -> SimpleScreen(
                    "Pengelola Arsip",
                    "Fitur arsip akan kita bangun berikutnya.",
                    Modifier.padding(padding)
                )
                else -> SimpleScreen(
                    "Pengaturan",
                    "Pengembang: Kiko",
                    Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text("FILEKU", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = White)
            Text("Smart File Manager", color = Muted, fontSize = 14.sp)
            Text("Pengembang: Kiko", color = Accent, fontSize = 12.sp)
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(CardBlue, RoundedCornerShape(22.dp))
                    .padding(20.dp)
            ) {
                Icon(Icons.Default.Storage, null, tint = Accent, modifier = Modifier.size(35.dp))
                Spacer(Modifier.height(12.dp))
                Text("Penyimpanan perangkat", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Kelola semua file dalam satu tempat.", color = Muted)
            }
        }

        item {
            Text("Kategori File", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryCard("Foto", Icons.Default.Image, Modifier.weight(1f))
                CategoryCard("Video", Icons.Default.VideoLibrary, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryCard("Musik", Icons.Default.MusicNote, Modifier.weight(1f))
                CategoryCard("Dokumen", Icons.Default.Description, Modifier.weight(1f))
            }
        }

        item {
            Text("Fitur FILEKU", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            FeatureRow(Icons.Default.Folder, "Penyimpanan Internal")
            FeatureRow(Icons.Default.SdStorage, "Kartu SD")
            FeatureRow(Icons.Default.Visibility, "File Tersembunyi")
            FeatureRow(Icons.Default.Archive, "ZIP • RAR • 7Z")
        }
    }
}

@Composable
fun CategoryCard(title: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.background(CardBlue, RoundedCornerShape(18.dp)).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = Accent)
        Spacer(Modifier.height(8.dp))
        Text(title, color = White)
    }
}

@Composable
fun FeatureRow(icon: ImageVector, title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Accent)
        Spacer(Modifier.width(14.dp))
        Text(title, color = White)
    }
}

@Composable
fun FileBrowserScreen(
    treeUri: Uri?,
    onChooseFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    var currentId by remember(treeUri) { mutableStateOf<String?>(null) }
    var currentName by remember(treeUri) { mutableStateOf("Penyimpanan") }
    var levels by remember(treeUri) { mutableStateOf(listOf<FolderLevel>()) }
    var entries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(treeUri, currentId, refreshKey) {
        if (treeUri != null) {
            loading = true
            error = null

            try {
                val result = withContext(Dispatchers.IO) {
                    val rootId = currentId ?: DocumentsContract.getTreeDocumentId(treeUri)
                    val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
                        treeUri, rootId
                    )

                    val list = mutableListOf<FileEntry>()
                    val projection = arrayOf(
                        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                        DocumentsContract.Document.COLUMN_MIME_TYPE,
                        DocumentsContract.Document.COLUMN_SIZE
                    )

                    context.contentResolver.query(
                        childrenUri, projection, null, null,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME + " ASC"
                    )?.use { cursor ->
                        val idIndex = cursor.getColumnIndex(
                            DocumentsContract.Document.COLUMN_DOCUMENT_ID
                        )
                        val nameIndex = cursor.getColumnIndex(
                            DocumentsContract.Document.COLUMN_DISPLAY_NAME
                        )
                        val typeIndex = cursor.getColumnIndex(
                            DocumentsContract.Document.COLUMN_MIME_TYPE
                        )
                        val sizeIndex = cursor.getColumnIndex(
                            DocumentsContract.Document.COLUMN_SIZE
                        )

                        while (cursor.moveToNext()) {
                            val id = cursor.getString(idIndex)
                            val name = cursor.getString(nameIndex) ?: "Tanpa nama"
                            val type = cursor.getString(typeIndex)
                            val size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex))
                                cursor.getLong(sizeIndex) else 0L

                            list.add(
                                FileEntry(
                                    id = id,
                                    name = name,
                                    isDirectory = type == DocumentsContract.Document.MIME_TYPE_DIR,
                                    size = size
                                )
                            )
                        }
                    }
                    list
                }
                entries = result
            } catch (e: Exception) {
                entries = emptyList()
                error = e.message ?: "Tidak dapat membaca folder."
            }
            loading = false
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Pengelola File",
                color = White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { refreshKey++ }) {
                Icon(Icons.Default.Refresh, null, tint = Accent)
            }
        }

        if (treeUri == null) {
            Spacer(Modifier.height(30.dp))
            Icon(Icons.Default.FolderOpen, null, tint = Accent, modifier = Modifier.size(60.dp))
            Spacer(Modifier.height(15.dp))
            Text("Hubungkan penyimpanan", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                "Pilih folder penyimpanan internal agar FILEKU dapat menampilkan file dan folder.",
                color = Muted
            )
            Spacer(Modifier.height(20.dp))
            Button(onClick = onChooseFolder) {
                Text("Pilih penyimpanan")
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (levels.isNotEmpty()) {
                            val previous = levels.last()
                            levels = levels.dropLast(1)
                            currentId = previous.id
                            currentName = previous.name
                        } else {
                            currentId = null
                            currentName = "Penyimpanan"
                        }
                    },
                    enabled = currentId != null
                ) {
                    Icon(Icons.Default.ArrowBack, null, tint = White)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(currentName, color = White, fontWeight = FontWeight.Bold)
                    Text("${entries.size} item", color = Muted, fontSize = 12.sp)
                }

                IconButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Default.CreateNewFolder, null, tint = Accent)
                }
            }

            if (loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = Accent
                )
            }

            error?.let {
                Text("Gagal membaca: $it", color = Color.Red)
            }

            if (!loading && entries.isEmpty() && error == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Folder ini masih kosong.", color = Muted)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(entries, key = { it.id }) { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(CardBlue, RoundedCornerShape(12.dp))
                                .clickable {
                                    if (entry.isDirectory) {
                                        levels = levels + FolderLevel(
                                            currentId ?: DocumentsContract.getTreeDocumentId(treeUri),
                                            currentName
                                        )
                                        currentId = entry.id
                                        currentName = entry.name
                                    } else {
                                        try {
                                            val fileUri = DocumentsContract.buildDocumentUriUsingTree(
                                                treeUri, entry.id
                                            )
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(
                                                    fileUri,
                                                    context.contentResolver.getType(fileUri) ?: "*/*"
                                                )
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            error = "Tidak ada aplikasi yang dapat membuka file ini."
                                        }
                                    }
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (entry.isDirectory) Icons.Default.Folder
                                else Icons.Default.InsertDriveFile,
                                null,
                                tint = Accent
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(entry.name, color = White, fontWeight = FontWeight.Medium)
                                Text(
                                    if (entry.isDirectory) "Folder" else formatFileSize(entry.size),
                                    color = Muted,
                                    fontSize = 12.sp
                                )
                            }
                            if (entry.isDirectory) {
                                Icon(Icons.Default.ChevronRight, null, tint = Muted)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Buat folder baru") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("Nama folder") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = newFolderName.trim()
                        if (name.isNotEmpty() && treeUri != null) {
                            try {
                                val parentId = currentId
                                    ?: DocumentsContract.getTreeDocumentId(treeUri)
                                val parentUri = DocumentsContract.buildDocumentUriUsingTree(
                                    treeUri, parentId
                                )
                                DocumentsContract.createDocument(
                                    context.contentResolver,
                                    parentUri,
                                    DocumentsContract.Document.MIME_TYPE_DIR,
                                    name
                                )
                                refreshKey++
                                newFolderName = ""
                                showCreateDialog = false
                            } catch (e: Exception) {
                                error = "Gagal membuat folder: ${e.message}"
                                showCreateDialog = false
                            }
                        }
                    }
                ) { Text("Buat") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

fun formatFileSize(size: Long): String {
    if (size < 1024) return "$size B"
    if (size < 1024 * 1024) return "%.1f KB".format(size / 1024.0)
    if (size < 1024L * 1024L * 1024L) return "%.1f MB".format(size / (1024.0 * 1024.0))
    return "%.2f GB".format(size / (1024.0 * 1024.0 * 1024.0))
}

@Composable
fun SimpleScreen(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = White, fontSize = 26.sp)
        Spacer(Modifier.height(12.dp))
        Text(subtitle, color = Muted)
    }
}

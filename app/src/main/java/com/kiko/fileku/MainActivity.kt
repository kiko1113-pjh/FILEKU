
package com.kiko.fileku

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
    val mime: String,
    val directory: Boolean,
    val size: Long
)

data class FolderLevel(val id: String, val name: String)

enum class FileCategory(val label: String) {
    ALL("Semua"),
    PHOTO("Foto"),
    VIDEO("Video"),
    MUSIC("Musik"),
    DOCUMENT("Dokumen")
}

@Composable
fun FileKuApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("fileku", Context.MODE_PRIVATE)
    }

    var treeUri by remember {
        mutableStateOf(prefs.getString("tree", null)?.let(Uri::parse))
    }
    var tab by remember { mutableStateOf("Beranda") }
    var category by remember { mutableStateOf(FileCategory.ALL) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flags)
                prefs.edit().putString("tree", uri.toString()).apply()
                treeUri = uri
                tab = "File"
            } catch (e: Exception) {
                android.widget.Toast.makeText(
                    context, "Gagal menyimpan izin: ${e.message}",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, surface = CardBlue)) {
        Scaffold(
            containerColor = Navy,
            bottomBar = {
                NavigationBar(containerColor = CardBlue) {
                    listOf(
                        Triple("Beranda", Icons.Default.Home, "Beranda"),
                        Triple("File", Icons.Default.Folder, "File"),
                        Triple("Arsip", Icons.Default.Archive, "Arsip"),
                        Triple("Pengaturan", Icons.Default.Settings, "Pengaturan")
                    ).forEach { (label, icon, route) ->
                        NavigationBarItem(
                            selected = tab == route,
                            onClick = {
                                tab = route
                                if (route == "File" && treeUri == null) picker.launch(null)
                            },
                            icon = { Icon(icon, null) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (tab) {
                "Beranda" -> HomeScreen(
                    Modifier.padding(padding),
                    onOpen = { tab = "File" },
                    onPick = { picker.launch(null) },
                    onCategory = {
                        category = it
                        tab = "File"
                    }
                )
                "File" -> FileBrowserScreen(
                    treeUri, category,
                    { picker.launch(null) },
                    { category = it },
                    Modifier.padding(padding)
                )
                "Arsip" -> InfoScreen(
                    "Pengelola Arsip",
                    "Fitur ZIP akan dikembangkan pada tahap berikutnya.",
                    Modifier.padding(padding)
                )
                else -> InfoScreen(
                    "Pengaturan",
                    "FILEKU 2.0\nPengembang: Kiko\nAplikasi pengelola file offline.",
                    Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier,
    onOpen: () -> Unit,
    onPick: () -> Unit,
    onCategory: (FileCategory) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("FILEKU", color = White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
            Text("Smart File Manager", color = Muted)
            Text("Pengembang: Kiko", color = Accent, fontSize = 12.sp)
        }
        item {
            Column(
                Modifier.fillMaxWidth()
                    .background(CardBlue, RoundedCornerShape(22.dp))
                    .clickable { onPick() }
                    .padding(20.dp)
            ) {
                Icon(Icons.Default.Storage, null, tint = Accent, modifier = Modifier.size(36.dp))
                Spacer(Modifier.height(12.dp))
                Text("Penyimpanan perangkat", color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Pilih folder untuk mulai mengelola file.", color = Muted)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onOpen) { Text("Buka file") }
            }
        }
        item {
            Text("Kategori File", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoryCard("Foto", Icons.Default.Image, Modifier.weight(1f)) {
                    onCategory(FileCategory.PHOTO)
                }
                CategoryCard("Video", Icons.Default.VideoLibrary, Modifier.weight(1f)) {
                    onCategory(FileCategory.VIDEO)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoryCard("Musik", Icons.Default.MusicNote, Modifier.weight(1f)) {
                    onCategory(FileCategory.MUSIC)
                }
                CategoryCard("Dokumen", Icons.Default.Description, Modifier.weight(1f)) {
                    onCategory(FileCategory.DOCUMENT)
                }
            }
        }
        item {
            OutlinedButton(onClick = { onCategory(FileCategory.ALL) }, Modifier.fillMaxWidth()) {
                Icon(Icons.Default.FolderOpen, null)
                Spacer(Modifier.width(8.dp))
                Text("Semua file")
            }
        }
    }
}

@Composable
fun CategoryCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier.background(CardBlue, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = Accent)
        Spacer(Modifier.height(8.dp))
        Text(title, color = White)
    }
}

@Composable
fun FileBrowserScreen(
    treeUri: Uri?,
    category: FileCategory,
    onPick: () -> Unit,
    onCategory: (FileCategory) -> Unit,
    modifier: Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentId by remember(treeUri) { mutableStateOf<String?>(null) }
    var currentName by remember(treeUri) { mutableStateOf("Penyimpanan") }
    var levels by remember(treeUri) { mutableStateOf(emptyList<FolderLevel>()) }
    var entries by remember { mutableStateOf(emptyList<FileEntry>()) }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var refreshKey by remember { mutableIntStateOf(0) }

    var createDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<FileEntry?>(null) }
    var deleteTarget by remember { mutableStateOf<FileEntry?>(null) }
    var menuTarget by remember { mutableStateOf<FileEntry?>(null) }
    var inputName by remember { mutableStateOf("") }

    LaunchedEffect(treeUri, currentId, refreshKey) {
        if (treeUri != null) {
            loading = true
            errorMessage = null
            try {
                val result = withContext(Dispatchers.IO) {
                    val root = currentId ?: DocumentsContract.getTreeDocumentId(treeUri)
                    val children = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, root)
                    val list = mutableListOf<FileEntry>()
                    val projection = arrayOf(
                        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                        DocumentsContract.Document.COLUMN_MIME_TYPE,
                        DocumentsContract.Document.COLUMN_SIZE
                    )

                    context.contentResolver.query(
                        children, projection, null, null,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME + " ASC"
                    )?.use { cursor ->
                        val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                        val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                        val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                        val sizeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)

                        while (cursor.moveToNext()) {
                            val mime = cursor.getString(mimeCol) ?: "*/*"
                            list.add(
                                FileEntry(
                                    cursor.getString(idCol),
                                    cursor.getString(nameCol) ?: "Tanpa nama",
                                    mime,
                                    mime == DocumentsContract.Document.MIME_TYPE_DIR,
                                    if (sizeCol >= 0 && !cursor.isNull(sizeCol)) cursor.getLong(sizeCol) else 0L
                                )
                            )
                        }
                    }
                    list
                }
                entries = result
            } catch (e: Exception) {
                entries = emptyList()
                errorMessage = e.message ?: "Tidak dapat membaca folder."
            }
            loading = false
        }
    }

    fun goBack() {
        if (levels.isNotEmpty()) {
            val previous = levels.last()
            levels = levels.dropLast(1)
            currentId = previous.id
            currentName = previous.name
        } else {
            currentId = null
            currentName = "Penyimpanan"
        }
    }

    BackHandler(enabled = currentId != null) { goBack() }

    val visible = entries.filter { entry ->
        val matchesName = entry.name.contains(search, ignoreCase = true)
        val matchesCategory = when (category) {
            FileCategory.ALL -> true
            FileCategory.PHOTO -> entry.mime.startsWith("image/")
            FileCategory.VIDEO -> entry.mime.startsWith("video/")
            FileCategory.MUSIC -> entry.mime.startsWith("audio/")
            FileCategory.DOCUMENT -> entry.mime.startsWith("text/") ||
                entry.mime == "application/pdf" ||
                entry.mime.contains("word") ||
                entry.mime.contains("excel") ||
                entry.mime.contains("powerpoint")
        }
        matchesName && (entry.directory || matchesCategory)
    }

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Pengelola File", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = { refreshKey++ }) {
                Icon(Icons.Default.Refresh, null, tint = Accent)
            }
        }

        if (treeUri == null) {
            Spacer(Modifier.height(30.dp))
            Icon(Icons.Default.FolderOpen, null, tint = Accent, modifier = Modifier.size(60.dp))
            Spacer(Modifier.height(12.dp))
            Text("Hubungkan penyimpanan", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Pilih folder yang ingin dikelola.", color = Muted)
            Spacer(Modifier.height(20.dp))
            Button(onClick = onPick) { Text("Pilih penyimpanan") }
        } else {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Cari file atau folder...") },
                leadingIcon = { Icon(Icons.Default.Search, null) }
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FileCategory.entries.forEach {
                    FilterChip(
                        selected = category == it,
                        onClick = { onCategory(it) },
                        label = { Text(it.label) }
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { goBack() }, enabled = currentId != null) {
                    Icon(Icons.Default.ArrowBack, null, tint = White)
                }
                Column(Modifier.weight(1f)) {
                    Text(currentName, color = White, fontWeight = FontWeight.Bold)
                    Text("${visible.size} item", color = Muted, fontSize = 12.sp)
                }
                IconButton(onClick = { inputName = ""; createDialog = true }) {
                    Icon(Icons.Default.CreateNewFolder, null, tint = Accent)
                }
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Accent)
            errorMessage?.let { Text("Gagal: $it", color = Color.Red) }

            if (!loading && visible.isEmpty() && errorMessage == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada file atau folder.", color = Muted)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(visible, key = { it.id }) { entry ->
                        Row(
                            Modifier.fillMaxWidth()
                                .background(CardBlue, RoundedCornerShape(12.dp))
                                .clickable {
                                    if (entry.directory) {
                                        levels = levels + FolderLevel(
                                            currentId ?: DocumentsContract.getTreeDocumentId(treeUri),
                                            currentName
                                        )
                                        currentId = entry.id
                                        currentName = entry.name
                                    } else {
                                        try {
                                            val uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, entry.id)
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(uri, entry.mime)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            errorMessage = "Tidak ada aplikasi yang dapat membuka file ini."
                                        }
                                    }
                                }
                                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (entry.directory) Icons.Default.Folder else Icons.Default.InsertDriveFile,
                                null, tint = Accent
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(entry.name, color = White, fontWeight = FontWeight.Medium)
                                Text(
                                    if (entry.directory) "Folder" else formatFileSize(entry.size),
                                    color = Muted, fontSize = 12.sp
                                )
                            }
                            Box {
                                IconButton(onClick = { menuTarget = entry }) {
                                    Icon(Icons.Default.MoreVert, null, tint = Muted)
                                }
                                DropdownMenu(
                                    expanded = menuTarget?.id == entry.id,
                                    onDismissRequest = { menuTarget = null }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Ubah nama") },
                                        leadingIcon = { Icon(Icons.Default.Edit, null) },
                                        onClick = {
                                            inputName = entry.name
                                            renameTarget = entry
                                            menuTarget = null
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Hapus") },
                                        leadingIcon = { Icon(Icons.Default.Delete, null) },
                                        onClick = {
                                            deleteTarget = entry
                                            menuTarget = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    

package com.kiko.fileku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

private val Navy = Color(0xFF081426)
private val CardBlue = Color(0xFF142943)
private val Accent = Color(0xFF339DFF)
private val White = Color(0xFFF4F8FF)
private val Muted = Color(0xFF91A7C2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FileKuApp()
        }
    }
}

@Composable
fun FileKuApp() {
    var selectedTab by remember { mutableStateOf("Beranda") }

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
                NavigationBar(
                    containerColor = CardBlue
                ) {
                    val tabs = listOf(
                        Triple("Beranda", Icons.Default.Home, "Beranda"),
                        Triple("File", Icons.Default.Folder, "File"),
                        Triple("Arsip", Icons.Default.Archive, "Arsip"),
                        Triple("Pengaturan", Icons.Default.Settings, "Pengaturan")
                    )

                    tabs.forEach { (label, icon, route) ->
                        NavigationBarItem(
                            selected = selectedTab == route,
                            onClick = { selectedTab = route },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                "Beranda" -> HomeScreen(
                    Modifier.padding(padding)
                )
                "File" -> SimpleScreen(
                    "Pengelola File",
                    "Pilih penyimpanan internal atau kartu SD.",
                    Modifier.padding(padding)
                )
                "Arsip" -> SimpleScreen(
                    "Archive Manager",
                    "ZIP • RAR • 7Z",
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
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                "FILEKU",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = White
            )
            Text(
                "Smart File Manager",
                color = Muted,
                fontSize = 14.sp
            )
            Text(
                "Pengembang: Kiko",
                color = Accent,
                fontSize = 12.sp
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBlue, RoundedCornerShape(22.dp))
                    .padding(20.dp)
            ) {
                Icon(
                    Icons.Default.Storage,
                    contentDescription = null,
                    tint = Accent,
                    modifier = Modifier.size(35.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Penyimpanan perangkat",
                    color = White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Kelola semua file dalam satu tempat.",
                    color = Muted
                )
            }
        }

        item {
            Text(
                "Kategori File",
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryCard("Foto", Icons.Default.Image, Modifier.weight(1f))
                CategoryCard("Video", Icons.Default.VideoLibrary, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryCard("Musik", Icons.Default.MusicNote, Modifier.weight(1f))
                CategoryCard("Dokumen", Icons.Default.Description, Modifier.weight(1f))
            }
        }

        item {
            Text(
                "Fitur FILEKU",
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            FeatureRow(Icons.Default.Folder, "Penyimpanan Internal")
            FeatureRow(Icons.Default.SdStorage, "Kartu SD")
            FeatureRow(Icons.Default.Visibility, "File Tersembunyi")
            FeatureRow(Icons.Default.Archive, "ZIP • RAR • 7Z")
        }
    }
}

@Composable
fun CategoryCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(CardBlue, RoundedCornerShape(18.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = Accent)
        Spacer(Modifier.height(8.dp))
        Text(title, color = White)
    }
}

@Composable
fun FeatureRow(icon: ImageVector, title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Accent)
        Spacer(Modifier.width(14.dp))
        Text(title, color = White)
    }
}

@Composable
fun SimpleScreen(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = White, fontSize = 26.sp)
        Spacer(Modifier.height(12.dp))
        Text(subtitle, color = Muted)
    }
}

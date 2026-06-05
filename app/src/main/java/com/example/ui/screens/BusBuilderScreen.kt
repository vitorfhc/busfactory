package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.ui.components.*
import com.example.viewmodel.BusViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusBuilderScreen(
    viewModel: BusViewModel,
    context: Context,
    onGoToGallery: () -> Unit
) {
    var currentColor by remember { mutableStateOf(Color(0xFFFFD700)) }
    var currentWindow by remember { mutableStateOf("Square") }
    var currentWheel by remember { mutableStateOf("Simple") }

    val graphicsLayer = rememberGraphicsLayer()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    DragDropProvider {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text("Build a Bus!", fontSize = 28.sp, fontWeight = FontWeight.Black) },
                    actions = {
                        IconButton(onClick = onGoToGallery) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", modifier = Modifier.size(32.dp))
                        }
                        IconButton(onClick = {
                            viewModel.saveBus(currentColor.toArgb().toLong(), currentWindow, currentWheel)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Bus saved!")
                            }
                        }) {
                            Icon(Icons.Default.Save, contentDescription = "Save Bus", modifier = Modifier.size(32.dp))
                        }
                        IconButton(onClick = {
                            coroutineScope.launch {
                                val bitmap = graphicsLayer.toImageBitmap()
                                shareBitmap(context, bitmap)
                            }
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share Bus", modifier = Modifier.size(32.dp))
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp)
                        .dropTarget { item ->
                            when (item) {
                                is DragItem.ColorItem -> currentColor = item.color
                                is DragItem.WindowItem -> currentWindow = item.type
                                is DragItem.WheelItem -> currentWheel = item.type
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    BusCanvas(
                        color = currentColor,
                        windowType = currentWindow,
                        wheelType = currentWheel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.8f)
                            .drawWithContent {
                                graphicsLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(graphicsLayer)
                            }
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.2f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        PartRow(title = "Colors") {
                            val colors = listOf(Color(0xFFFFD700), Color.Red, Color.Green, Color.Blue, Color(0xFFFF9800), Color(0xFFE91E63))
                            colors.forEach { color ->
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .background(color, CircleShape)
                                        .draggableItem(DragItem.ColorItem(color))
                                )
                            }
                        }
                        
                        PartRow(title = "Windows") {
                            val types = listOf("Square", "Round", "Wide")
                            types.forEach { type ->
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .draggableItem(DragItem.WindowItem(type)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    WindowShape(type, Modifier.size(64.dp))
                                }
                            }
                        }

                        PartRow(title = "Wheels") {
                            val types = listOf("Simple", "Sport", "Offroad")
                            types.forEach { type ->
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .draggableItem(DragItem.WheelItem(type)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    WheelShape(type, Modifier.size(64.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PartRow(title: String, content: @Composable RowScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

fun shareBitmap(context: Context, imageBitmap: ImageBitmap) {
    try {
        val bitmap = imageBitmap.asAndroidBitmap()
        val cachePath = File(context.cacheDir, "images")
        cachePath.mkdirs()
        val file = File(cachePath, "bus_${System.currentTimeMillis()}.png")
        val fileOutputStream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream)
        fileOutputStream.close()
        
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share your Bus!"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

package com.mechpro.engineer.ui.screens

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.net.Uri
import android.webkit.WebView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mechpro.engineer.data.BuiltInData
import com.mechpro.engineer.data.CircuitItem
import com.mechpro.engineer.data.LocalDatabase
import com.mechpro.engineer.ui.theme.*
import java.io.File

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CircuitsScreen(db: LocalDatabase) {
    val context = LocalContext.current
    var filterType by remember { mutableStateOf("الكل") }
    var customCircuits by remember { mutableStateOf(db.getCustomCircuits()) }
    var selectedCircuit by remember { mutableStateOf<CircuitItem?>(null) }

    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf("نيوماتيك") }
    var newSummary by remember { mutableStateOf("") }
    var pickedImagePath by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val dir = File(context.filesDir, "circuits").apply { mkdirs() }
            val dest = File(dir, "cir_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            pickedImagePath = dest.absolutePath
            showAddDialog = true
        }
    }

    val allCircuits = remember(customCircuits) { customCircuits + BuiltInData.circuits }
    val types = listOf("الكل", "نيوماتيك", "هيدروليك", "كهرباء وتحكم")
    val filtered = allCircuits.filter { filterType == "الكل" || it.systemType == filterType }

    Box(modifier = Modifier.fillMaxSize().background(SlateDark)) {
        if (selectedCircuit != null) {
            val c = selectedCircuit!!
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(c.titleAr, color = AmberSafety, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(c.titleEn, color = TextSecondary, fontSize = 12.sp)
                        }
                        IconButton(onClick = { selectedCircuit = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = TextPrimary)
                        }
                    }
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(290.dp)
                    ) {
                        if (c.isCustom && !c.customImagePath.isNullOrBlank()) {
                            val bmp = remember(c.customImagePath) { BitmapFactory.decodeFile(c.customImagePath) }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = c.titleAr,
                                    modifier = Modifier.fillMaxSize().padding(6.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        } else {
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        settings.javaScriptEnabled = true
                                        settings.allowFileAccess = true
                                        loadUrl("file:///android_asset/circuits.html?circuit=${c.diagramKey}")
                                    }
                                },
                                update = { wv ->
                                    wv.loadUrl("file:///android_asset/circuits.html?circuit=${c.diagramKey}")
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = SlateCard), shape = RoundedCornerShape(12.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("شرح الدائرة", color = CyanTech, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(c.summaryAr, color = TextPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                            HorizontalDivider(color = SlateSurface)
                            Text("المكونات الأساسية", color = AmberSafety, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            c.components.forEach { comp ->
                                Text("• $comp", color = TextPrimary, fontSize = 12.5.sp)
                            }
                            HorizontalDivider(color = SlateSurface)
                            Text("نصيحة فحص الأعطال:", color = EmeraldOk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(c.troubleshootingTip, color = TextPrimary, fontSize = 12.5.sp)
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyRow(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(types) { t ->
                        FilterChip(selected = filterType == t, onClick = { filterType = t }, label = { Text(t, fontSize = 12.sp) })
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered) { circuit ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateCard),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clickable { selectedCircuit = circuit }
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(circuit.systemType, color = EmeraldOk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    if (circuit.isCustom) Text("مخطط مصنعي", color = AmberSafety, fontSize = 11.sp)
                                }
                                Text(circuit.titleAr, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(circuit.summaryAr, color = TextSecondary, fontSize = 12.sp, maxLines = 2)
                            }
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = { imagePicker.launch("image/*") },
                containerColor = EmeraldOk,
                contentColor = SlateDark,
                modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "إضافة دائرة")
            }
        }
    }

    if (showAddDialog && pickedImagePath != null) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضافة دائرة ماكينة (أوفلاين)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("اسم الماكينة / الدائرة") })
                    OutlinedTextField(value = newType, onValueChange = { newType = it }, label = { Text("النظام (نيوماتيك/هيدروليك/كهرباء)") })
                    OutlinedTextField(value = newSummary, onValueChange = { newSummary = it }, label = { Text("ملاحظات ومكان الدائرة") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    db.addCustomCircuit(
                        newTitle.ifBlank { "دائرة مخصصة" },
                        newType.ifBlank { "نيوماتيك" },
                        newSummary.ifBlank { "محفوظة أوفلاين" },
                        pickedImagePath!!
                    )
                    customCircuits = db.getCustomCircuits()
                    newTitle = ""; newSummary = ""
                    showAddDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("إلغاء") } }
        )
    }
}

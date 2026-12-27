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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mechpro.engineer.data.BuiltInData
import com.mechpro.engineer.data.LocalDatabase
import com.mechpro.engineer.data.SparePartItem
import com.mechpro.engineer.ui.theme.*
import java.io.File

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SparePartsScreen(db: LocalDatabase) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var customParts by remember { mutableStateOf(db.getCustomParts()) }
    var selectedPart by remember { mutableStateOf<SparePartItem?>(null) }

    var showAddDialog by remember { mutableStateOf(false) }
    var pName by remember { mutableStateOf("") }
    var pCode by remember { mutableStateOf("") }
    var pCat by remember { mutableStateOf("قطع مصنعي") }
    var pNotes by remember { mutableStateOf("") }
    var pImgPath by remember { mutableStateOf<String?>(null) }

    val imgPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val dir = File(context.filesDir, "parts").apply { mkdirs() }
            val dest = File(dir, "part_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { i -> dest.outputStream().use { o -> i.copyTo(o) } }
            pImgPath = dest.absolutePath
        }
    }

    val allParts = remember(customParts) { customParts + BuiltInData.spareParts }
    val filtered = allParts.filter {
        search.isBlank() || it.nameAr.contains(search, true) || it.nameEn.contains(search, true) || it.standardCode.contains(search, true)
    }

    Box(modifier = Modifier.fillMaxSize().background(SlateDark)) {
        if (selectedPart != null) {
            val part = selectedPart!!
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(part.nameAr, color = AmberSafety, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text("${part.nameEn} • ${part.standardCode}", color = TextSecondary, fontSize = 12.sp)
                        }
                        IconButton(onClick = { selectedPart = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = TextPrimary)
                        }
                    }
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(320.dp)
                    ) {
                        if (part.isCustom) {
                            if (!part.customImagePath.isNullOrBlank()) {
                                val bmp = remember(part.customImagePath) { BitmapFactory.decodeFile(part.customImagePath) }
                                if (bmp != null) {
                                    Image(bitmap = bmp.asImageBitmap(), contentDescription = part.nameAr, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                                }
                            } else {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("لا توجد صورة مرفقة لهذه القطعة", color = TextSecondary)
                                }
                            }
                        } else {
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        settings.javaScriptEnabled = true
                                        settings.allowFileAccess = true
                                        loadUrl("file:///android_asset/viewer3d.html?part=${part.model3dKey}")
                                    }
                                },
                                update = { wv ->
                                    wv.loadUrl("file:///android_asset/viewer3d.html?part=${part.model3dKey}")
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = SlateCard), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("الوظيفة الهندسية", color = CyanTech, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(part.functionAr, color = TextPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                            HorizontalDivider(color = SlateSurface)
                            Text("أشهر أسباب التلف (Failure Modes)", color = RoseAlert, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            part.failureModes.forEach { Text("• $it", color = TextPrimary, fontSize = 12.5.sp) }
                            HorizontalDivider(color = SlateSurface)
                            Text("إرشادات الفك والتركيب", color = EmeraldOk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            part.installTips.forEach { Text("✓ $it", color = TextPrimary, fontSize = 12.5.sp) }
                        }
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("ابحث عن قطعة غيار أو كود (6205، سولينويد، سيل...)", fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    shape = RoundedCornerShape(12.dp)
                )
                LazyColumn(
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered) { part ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateCard),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clickable { selectedPart = part }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(part.nameAr, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(part.nameEn, color = CyanTech, fontSize = 12.sp)
                                    Text("كود: ${part.standardCode}", color = TextSecondary, fontSize = 11.5.sp)
                                }
                                Surface(
                                    color = if (part.isCustom) AmberSafety.copy(0.18f) else Color(0xFFA78BFA).copy(0.18f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.ViewInAr, contentDescription = null, tint = Color(0xFFA78BFA), modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (part.isCustom) "قطعتي" else "3D", color = Color(0xFFA78BFA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFFA78BFA),
                contentColor = SlateDark,
                modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "إضافة قطعة غيار")
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضافة قطعة غيار من مصنعك") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("اسم القطعة") })
                    OutlinedTextField(value = pCode, onValueChange = { pCode = it }, label = { Text("كود القطعة / SAP Code") })
                    OutlinedTextField(value = pNotes, onValueChange = { pNotes = it }, label = { Text("الماكينة والمقاسات والملاحظات") })
                    OutlinedButton(onClick = { imgPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (pImgPath == null) "إرفاق صورة للقطعة (اختياري)" else "تم اختيار الصورة ✓")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    db.addCustomPart(pName.ifBlank { "قطعة غيار" }, pCode.ifBlank { "-" }, pCat, pNotes.ifBlank { "-" }, pImgPath)
                    customParts = db.getCustomParts()
                    pName = ""; pCode = ""; pNotes = ""; pImgPath = null
                    showAddDialog = false
                }) { Text("حفظ أوفلاين") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("إلغاء") } }
        )
    }
}

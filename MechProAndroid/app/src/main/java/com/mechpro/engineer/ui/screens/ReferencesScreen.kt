package com.mechpro.engineer.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mechpro.engineer.data.BuiltInData
import com.mechpro.engineer.data.LocalDatabase
import com.mechpro.engineer.data.UserCatalogPdf
import com.mechpro.engineer.ui.theme.*
import java.io.File

@Composable
fun ReferencesScreen(
    db: LocalDatabase,
    onOpenPdf: (String, String) -> Unit
) {
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var catalogs by remember { mutableStateOf(db.getAllCatalogs()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingPdfPath by remember { mutableStateOf<String?>(null) }
    var pendingTitle by remember { mutableStateOf("") }
    var pendingMachine by remember { mutableStateOf("") }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val fileName = run {
                var name = "catalog_${System.currentTimeMillis()}.pdf"
                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (c.moveToFirst() && idx >= 0) name = c.getString(idx)
                }
                name
            }
            val destDir = File(context.filesDir, "catalogs").apply { mkdirs() }
            val destFile = File(destDir, "${System.currentTimeMillis()}_$fileName")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            }
            pendingPdfPath = destFile.absolutePath
            pendingTitle = fileName.removeSuffix(".pdf")
            pendingMachine = ""
            showAddDialog = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
    ) {
        TabRow(selectedTabIndex = tabIndex, containerColor = SlateSurface) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("الجداول القياسية (أوفلاين)") })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("كتالوجاتي PDF (${catalogs.size})") })
        }

        if (tabIndex == 0) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("ابحث في الجداول (مسامير، زيوت، IP، بلي...)", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CyanTech) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(12.dp)
            )
            val filtered = BuiltInData.referenceTables.filter {
                search.isBlank() || it.titleAr.contains(search, true) || it.titleEn.contains(search, true) ||
                    it.category.contains(search, true) || it.rows.any { r -> r.any { cell -> cell.contains(search, true) } }
            }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered) { table ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(table.titleAr, color = AmberSafety, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(table.titleEn, color = TextSecondary, fontSize = 11.sp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(SlateSurface, RoundedCornerShape(6.dp))
                                        .padding(vertical = 6.dp, horizontal = 8.dp)
                                ) {
                                    table.headers.forEach { h ->
                                        Text(
                                            h,
                                            color = CyanTech,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            modifier = Modifier.width(115.dp)
                                        )
                                    }
                                }
                                table.rows.forEach { row ->
                                    Row(modifier = Modifier.padding(vertical = 5.dp, horizontal = 8.dp)) {
                                        row.forEach { cell ->
                                            Text(
                                                cell,
                                                color = TextPrimary,
                                                fontSize = 11.5.sp,
                                                modifier = Modifier.width(115.dp)
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = SlateSurface.copy(alpha = 0.6f))
                                }
                            }
                            if (table.notes.isNotBlank()) {
                                Text("ملاحظة هندسية: ${table.notes}", color = EmeraldOk, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                if (catalogs.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = CyanTech, modifier = Modifier.size(56.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("مكتبة كتالوجاتك الخاصة فارغة", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "أضف كتالوجات ماكينات مصنعك (PDF) ليتم حفظها أوفلاين على موبايلك وتفتحها في أي وقت بدون نت.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { pdfPicker.launch(arrayOf("application/pdf")) }) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("استيراد كتالوج PDF")
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(catalogs) { cat ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SlateCard),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPdf(cat.filePath, cat.title) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = RoseAlert, modifier = Modifier.size(32.dp))
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(cat.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("الماكينة: ${cat.machineName.ifBlank { "عام" }}", color = TextSecondary, fontSize = 12.sp)
                                        }
                                    }
                                    IconButton(onClick = {
                                        File(cat.filePath).delete()
                                        db.deleteCatalog(cat.id)
                                        catalogs = db.getAllCatalogs()
                                    }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }

                FloatingActionButton(
                    onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                    containerColor = AmberSafety,
                    contentColor = SlateDark,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "إضافة PDF")
                }
            }
        }
    }

    if (showAddDialog && pendingPdfPath != null) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("حفظ الكتالوج أوفلاين") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pendingTitle, onValueChange = { pendingTitle = it }, label = { Text("اسم الكتالوج") })
                    OutlinedTextField(value = pendingMachine, onValueChange = { pendingMachine = it }, label = { Text("اسم الماكينة / الخط") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    db.addCatalog(
                        UserCatalogPdf(
                            title = pendingTitle.ifBlank { "كتالوج هندسي" },
                            machineName = pendingMachine.ifBlank { "عام" },
                            category = "PDF",
                            filePath = pendingPdfPath!!
                        )
                    )
                    catalogs = db.getAllCatalogs()
                    showAddDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("إلغاء") } }
        )
    }
}

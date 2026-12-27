package com.mechpro.engineer.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.mechpro.engineer.data.AiChatMessage
import com.mechpro.engineer.data.GeminiApiClient
import com.mechpro.engineer.data.LocalDatabase
import com.mechpro.engineer.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun AiAssistantScreen(db: LocalDatabase, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var messages by remember { mutableStateOf(db.getChatHistory()) }
    var inputText by remember { mutableStateOf("") }
    var attachedImagePath by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val isOnline = GeminiApiClient.isOnline(context)
    val hasApiKey = GeminiApiClient.getApiKey(context).isNotBlank()

    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok && pendingCameraFile != null && pendingCameraFile!!.exists()) {
            attachedImagePath = pendingCameraFile!!.absolutePath
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val dir = File(context.cacheDir, "camera").apply { mkdirs() }
            val photoFile = File(dir, "diag_${System.currentTimeMillis()}.jpg")
            pendingCameraFile = photoFile
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            cameraLauncher.launch(uri)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val dir = File(context.filesDir, "ai_images").apply { mkdirs() }
            val dest = File(dir, "img_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { i -> dest.outputStream().use { o -> i.copyTo(o) } }
            attachedImagePath = dest.absolutePath
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(SlateDark)) {
        if (!isOnline || !hasApiKey) {
            Surface(color = AmberSafety.copy(alpha = 0.16f), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (!hasApiKey) "أضف مفتاح Gemini API المجاني من الإعدادات لتفعيل التحليل الذكي"
                        else "أنت أوفلاين الآن — المحادثات السابقة محفوظة، واتصل بالنت لإرسال استفسار جديد",
                        color = AmberSafety,
                        fontSize = 11.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (!hasApiKey) {
                        TextButton(onClick = onOpenSettings) { Text("الإعدادات", color = CyanTech) }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = SlateCard), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("المساعد الهندسي الذكي (Gemini AI)", color = CyanTech, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(
                                "اكتب أي مشكلة ميكانيكية أو صوّر قطعة غيار تالفة، لوحة بيانات موتور، دائرة نيوماتيك، أو رسالة عطل على شاشة الماكينة، وسأقوم بتحليلها واقتراح الأسباب الجذرية وخطوات الفحص والحل.",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
            items(messages) { msg ->
                val align = if (msg.isUser) Alignment.End else Alignment.Start
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (msg.isUser) Color(0xFF0C4A6E) else SlateCard
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.widthIn(max = 320.dp)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (!msg.imagePath.isNullOrBlank()) {
                                val bmp = remember(msg.imagePath) { BitmapFactory.decodeFile(msg.imagePath) }
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "صورة مرفقة",
                                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            Text(msg.text, color = TextPrimary, fontSize = 13.5.sp, lineHeight = 21.sp)
                        }
                    }
                }
            }
            if (isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AmberSafety, strokeWidth = 2.dp)
                        Text("جاري التحليل الهندسي...", color = AmberSafety, fontSize = 12.5.sp)
                    }
                }
            }
        }

        if (attachedImagePath != null) {
            Row(
                modifier = Modifier.fillMaxWidth().background(SlateSurface).padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("تم إرفاق صورة للتحليل ✓", color = EmeraldOk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { attachedImagePath = null }) {
                    Icon(Icons.Filled.Close, contentDescription = "إزالة الصورة", tint = RoseAlert)
                }
            }
        }

        Surface(color = SlateSurface) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
                        val photoFile = File(dir, "diag_${System.currentTimeMillis()}.jpg")
                        pendingCameraFile = photoFile
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                        cameraLauncher.launch(uri)
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = "تصوير بالكاميرا", tint = AmberSafety)
                }
                IconButton(onClick = { galleryLauncher.launch("image/*") }) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "اختيار صورة", tint = CyanTech)
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("صف المشكلة أو أرفق صورة...", fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp)
                )
                IconButton(
                    enabled = !isLoading && (inputText.isNotBlank() || attachedImagePath != null),
                    onClick = {
                        val prompt = inputText.trim().ifBlank { "حلل هذه الصورة الهندسية واقترح التشخيص والحل." }
                        val img = attachedImagePath
                        inputText = ""
                        attachedImagePath = null

                        db.addChatMessage(AiChatMessage(isUser = true, text = prompt, imagePath = img))
                        messages = db.getChatHistory()
                        isLoading = true

                        scope.launch {
                            val result = GeminiApiClient.diagnoseProblem(context, prompt, img)
                            val reply = result.getOrElse { it.message ?: "حدث خطأ غير متوقع." }
                            db.addChatMessage(AiChatMessage(isUser = false, text = reply))
                            messages = db.getChatHistory()
                            isLoading = false
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال", tint = EmeraldOk)
                }
            }
        }
    }
}

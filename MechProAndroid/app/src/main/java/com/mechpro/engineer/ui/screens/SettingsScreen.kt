package com.mechpro.engineer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mechpro.engineer.data.GeminiApiClient
import com.mechpro.engineer.data.LocalDatabase
import com.mechpro.engineer.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(db: LocalDatabase, onBack: () -> Unit) {
    val context = LocalContext.current
    var apiKey by remember { mutableStateOf(GeminiApiClient.getApiKey(context)) }
    var model by remember { mutableStateOf(GeminiApiClient.getModel(context)) }
    var savedMsg by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إعدادات التطبيق والذكاء الاصطناعي") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateSurface)
            )
        },
        containerColor = SlateDark
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = SlateCard), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("إعداد مفتاح Gemini API (للمساعد الذكي وتحليل الصور)", color = AmberSafety, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "للحصول على مفتاح مجاني: افتح aistudio.google.com ثم اضغط Get API key وانسخ المفتاح هنا. كل باقي أقسام التطبيق تعمل أوفلاين بدون المفتاح.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text("Gemini API Key") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("اسم النموذج (افتراضي: gemini-2.5-flash)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            GeminiApiClient.saveApiKey(context, apiKey)
                            GeminiApiClient.saveModel(context, model)
                            savedMsg = "تم حفظ الإعدادات بنجاح ✓"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("حفظ الإعدادات") }
                    if (savedMsg.isNotBlank()) Text(savedMsg, color = EmeraldOk, fontSize = 12.5.sp)
                }
            }

            OutlinedButton(
                onClick = {
                    db.clearChatHistory()
                    savedMsg = "تم مسح سجل محادثات المساعد الذكي."
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("مسح سجل محادثات المساعد الذكي", color = RoseAlert) }
        }
    }
}

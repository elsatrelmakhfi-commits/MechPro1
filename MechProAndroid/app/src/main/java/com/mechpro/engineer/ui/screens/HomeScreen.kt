package com.mechpro.engineer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mechpro.engineer.data.BuiltInData
import com.mechpro.engineer.data.GeminiApiClient
import com.mechpro.engineer.data.LocalDatabase
import com.mechpro.engineer.ui.theme.*

data class HomeModule(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val badge: String
)

@Composable
fun HomeScreen(
    db: LocalDatabase,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val isOnline = remember { GeminiApiClient.isOnline(context) }
    var searchQuery by remember { mutableStateOf("") }
    val counts = remember { db.getPlantItemCounts() }

    val modules = remember {
        listOf(
            HomeModule("calculators", "الحاسبات الهندسية", "مواتير، جيربوكس، بلي، نيوماتيك، OEE", Icons.Filled.Calculate, AmberSafety, "8 حاسبات"),
            HomeModule("references", "المراجع والكتالوجات", "جداول قياسية + مكتبة PDF أوفلاين", Icons.Filled.MenuBook, CyanTech, "أوفلاين"),
            HomeModule("circuits", "دوائر الماكينات", "نيوماتيك، هيدروليك، كنترول + دوائرك", Icons.Filled.AccountTree, EmeraldOk, "تفاعلي"),
            HomeModule("parts", "قطع الغيار 3D", "عرض 3D مفكك + أسباب التلف والتركيب", Icons.Filled.ViewInAr, Color(0xFFA78BFA), "3D أوفلاين"),
            HomeModule("troubleshooting", "دليل الأعطال السريع", "تشخيص فوري بالأعراض + سجل خبرتك", Icons.Filled.Build, RoseAlert, "أوفلاين"),
            HomeModule("ai", "المساعد الهندسي الذكي", "تحليل الصور والأعطال عبر Gemini AI", Icons.Filled.AutoAwesome, Color(0xFF38BDF8), "أونلاين")
        )
    }

    val searchResults = remember(searchQuery) {
        if (searchQuery.trim().length < 2) emptyList()
        else {
            val q = searchQuery.trim().lowercase()
            buildList {
                BuiltInData.faultGuides.filter {
                    it.symptomAr.lowercase().contains(q) || it.equipment.lowercase().contains(q) || it.symptomEn.lowercase().contains(q)
                }.forEach { add(Triple("عطل: ${it.symptomAr}", it.equipment, "troubleshooting")) }

                BuiltInData.spareParts.filter {
                    it.nameAr.lowercase().contains(q) || it.nameEn.lowercase().contains(q) || it.standardCode.lowercase().contains(q)
                }.forEach { add(Triple("قطعة غيار 3D: ${it.nameAr}", it.standardCode, "parts")) }

                BuiltInData.circuits.filter {
                    it.titleAr.lowercase().contains(q) || it.systemType.lowercase().contains(q)
                }.forEach { add(Triple("دائرة: ${it.titleAr}", it.systemType, "circuits")) }

                BuiltInData.referenceTables.filter {
                    it.titleAr.lowercase().contains(q) || it.category.lowercase().contains(q)
                }.forEach { add(Triple("مرجع: ${it.titleAr}", it.category, "references")) }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MechPro — المهندس الميكانيكي",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "حقيبتك الهندسية الشاملة (أوفلاين + ذكاء اصطناعي)",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = if (isOnline) EmeraldOk.copy(alpha = 0.16f) else AmberSafety.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnline) EmeraldOk else AmberSafety)
                            )
                            Text(
                                text = if (isOnline) "أونلاين" else "أوفلاين",
                                color = if (isOnline) EmeraldOk else AmberSafety,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(onClick = { onNavigate("settings") }) {
                        Icon(Icons.Filled.Settings, contentDescription = "الإعدادات", tint = TextSecondary)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("ابحث عن عطل، قطعة غيار، جدول، دائرة...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = AmberSafety) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "مسح")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        if (searchResults.isNotEmpty()) {
            item {
                Text("نتائج البحث السريع (${searchResults.size})", color = AmberSafety, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            items(searchResults) { (title, sub, route) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(route) },
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(sub, color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        } else {
            item {
                // Plant Library summary banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatChip("كتالوجاتك PDF", counts.first.toString(), CyanTech)
                        StatChip("دوائرك المضافة", counts.second.toString(), EmeraldOk)
                        StatChip("قطع وأعطال مصنعك", counts.third.toString(), AmberSafety)
                    }
                }
            }

            items(modules.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { mod ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(148.dp)
                                .clickable { onNavigate(mod.route) },
                            colors = CardDefaults.cardColors(containerColor = SlateCard),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(mod.accent.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(mod.icon, contentDescription = null, tint = mod.accent, modifier = Modifier.size(24.dp))
                                    }
                                    Surface(
                                        color = mod.accent.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = mod.badge,
                                            color = mod.accent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(mod.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(Modifier.height(2.dp))
                                    Text(mod.subtitle, color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp, maxLines = 2)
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
private fun StatChip(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}

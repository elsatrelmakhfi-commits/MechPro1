package com.mechpro.engineer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mechpro.engineer.data.BuiltInData
import com.mechpro.engineer.data.LocalDatabase
import com.mechpro.engineer.ui.theme.*

@Composable
fun TroubleshootingScreen(db: LocalDatabase) {
    var search by remember { mutableStateOf("") }
    var customFaults by remember { mutableStateOf(db.getCustomFaults()) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    var showAdd by remember { mutableStateOf(false) }
    var eq by remember { mutableStateOf("") }
    var sym by remember { mutableStateOf("") }
    var cause by remember { mutableStateOf("") }
    var sol by remember { mutableStateOf("") }

    val allFaults = remember(customFaults) { customFaults + BuiltInData.faultGuides }
    val filtered = allFaults.filter {
        search.isBlank() || it.symptomAr.contains(search, true) || it.equipment.contains(search, true) ||
            it.symptomEn.contains(search, true) || it.causes.any { c -> c.contains(search, true) }
    }

    Box(modifier = Modifier.fillMaxSize().background(SlateDark)) {
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("اكتب العَرَض أو المعدة (سخونة، تسريب، تغليف، طلمبة...)", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(12.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered) { fault ->
                    val isExp = expandedId == fault.id
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().clickable { expandedId = if (isExp) null else fault.id }
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(fault.equipment, color = CyanTech, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        fault.severity,
                                        color = if (fault.severity == "حرج") RoseAlert else AmberSafety,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        if (isExp) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                }
                            }
                            Text(fault.symptomAr, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)

                            if (isExp) {
                                HorizontalDivider(color = SlateSurface)
                                Text("الأسباب المحتملة:", color = AmberSafety, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                fault.causes.forEach { Text("• $it", color = TextPrimary, fontSize = 12.5.sp) }

                                Text("خطوات الفحص:", color = CyanTech, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                fault.inspectionSteps.forEachIndexed { idx, s -> Text("${idx + 1}. $s", color = TextPrimary, fontSize = 12.5.sp) }

                                Text("الإجراء التصحيحي والحل:", color = EmeraldOk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                fault.correctiveActions.forEach { Text("✓ $it", color = TextPrimary, fontSize = 12.5.sp) }

                                Surface(color = RoseAlert.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                                    Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Warning, contentDescription = null, tint = RoseAlert, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(fault.safetyNote, color = TextPrimary, fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showAdd = true },
            containerColor = RoseAlert,
            contentColor = TextPrimary,
            modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "تسجيل عطل جديد")
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("سجّل عطل وحله في خبرتك (أوفلاين)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = eq, onValueChange = { eq = it }, label = { Text("اسم الماكينة / المعدة") })
                    OutlinedTextField(value = sym, onValueChange = { sym = it }, label = { Text("وصف العطل / العَرَض") })
                    OutlinedTextField(value = cause, onValueChange = { cause = it }, label = { Text("السبب الجذري") })
                    OutlinedTextField(value = sol, onValueChange = { sol = it }, label = { Text("الحل النهائي") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    db.addCustomFault(eq.ifBlank { "ماكينة بالمصنع" }, sym.ifBlank { "عطل مسجل" }, cause.ifBlank { "-" }, sol.ifBlank { "-" })
                    customFaults = db.getCustomFaults()
                    eq = ""; sym = ""; cause = ""; sol = ""
                    showAdd = false
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }
}

package com.mechpro.engineer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mechpro.engineer.ui.theme.*
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sqrt

@Composable
fun CalculatorsScreen() {
    val calcTabs = listOf(
        "الموتور 3 فاز",
        "الجيربوكس والعزم",
        "عمر البلي L10",
        "أسطوانة نيوماتيك",
        "السيور والطنابير",
        "قدرة الطلمبة",
        "مؤشرات OEE/MTBF",
        "تحويل الوحدات"
    )
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(calcTabs) { idx, title ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    label = { Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                when (selectedTab) {
                    0 -> MotorCalculator()
                    1 -> GearboxCalculator()
                    2 -> BearingLifeCalculator()
                    3 -> PneumaticCalculator()
                    4 -> BeltPulleyCalculator()
                    5 -> PumpCalculator()
                    6 -> MaintenanceKpiCalculator()
                    7 -> UnitConverterCalculator()
                }
            }
        }
    }
}

@Composable
private fun NumField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, fontSize = 12.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    )
}

@Composable
private fun ResultBox(title: String, items: List<Pair<String, String>>, formula: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = AmberSafety, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            HorizontalDivider(color = SlateSurface)
            items.forEach { (k, v) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(k, color = TextSecondary, fontSize = 13.sp)
                    Text(v, color = CyanTech, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            HorizontalDivider(color = SlateSurface)
            Text("المعادلة: $formula", color = TextSecondary, fontSize = 11.sp)
        }
    }
}

private fun String.toNum(default: Double = 0.0): Double = this.replace(",", ".").toDoubleOrNull() ?: default
private fun Double.fmt(d: Int = 2): String = "%.${d}f".format(this)

@Composable
private fun MotorCalculator() {
    var powerKw by remember { mutableStateOf("7.5") }
    var voltage by remember { mutableStateOf("380") }
    var pf by remember { mutableStateOf("0.85") }
    var eff by remember { mutableStateOf("0.90") }
    var rpm by remember { mutableStateOf("1450") }

    val p = powerKw.toNum()
    val v = voltage.toNum(380.0).coerceAtLeast(1.0)
    val cosphi = pf.toNum(0.85).coerceIn(0.1, 1.0)
    val eta = eff.toNum(0.9).coerceIn(0.1, 1.0)
    val n = rpm.toNum(1450.0).coerceAtLeast(1.0)

    val current = (p * 1000.0) / (sqrt(3.0) * v * cosphi * eta)
    val kva = (sqrt(3.0) * v * current) / 1000.0
    val torque = (9550.0 * p) / n
    val hp = p * 1.341

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("حاسبة الموتور 3 فاز (تيار، عزم، أوفرلود)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        NumField("القدرة المقننة P (kW)", powerKw) { powerKw = it }
        NumField("جهد الخط V (Volt)", voltage) { voltage = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { NumField("معامل القدرة cosφ", pf) { pf = it } }
            Box(Modifier.weight(1f)) { NumField("الكفاءة η (0.8-0.95)", eff) { eff = it } }
        }
        NumField("السرعة (RPM)", rpm) { rpm = it }

        ResultBox(
            "النتائج الهندسية",
            listOf(
                "تيار الحمل الكامل (FLA)" to "${current.fmt(2)} A",
                "القدرة بالحصان (HP)" to "${hp.fmt(2)} HP",
                "العزم على العمود (Torque)" to "${torque.fmt(2)} N·m",
                "القدرة الظاهرية (S)" to "${kva.fmt(2)} kVA",
                "ضبط أوفرلود Star-Delta (0.58×I)" to "${(current * 0.58).fmt(2)} A"
            ),
            "I = (P×1000)/(√3×V×cosφ×η)  |  T = 9550×P / RPM"
        )
    }
}

@Composable
private fun GearboxCalculator() {
    var pKw by remember { mutableStateOf("5.5") }
    var inRpm by remember { mutableStateOf("1450") }
    var ratio by remember { mutableStateOf("25") }
    var eff by remember { mutableStateOf("0.92") }

    val p = pKw.toNum()
    val nIn = inRpm.toNum(1450.0).coerceAtLeast(1.0)
    val i = ratio.toNum(1.0).coerceAtLeast(0.1)
    val eta = eff.toNum(0.92).coerceIn(0.1, 1.0)

    val nOut = nIn / i
    val tIn = (9550.0 * p) / nIn
    val tOut = tIn * i * eta

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("حاسبة الجيربوكس (السرعة والعزم الخارج)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        NumField("قدرة الموتور (kW)", pKw) { pKw = it }
        NumField("سرعة الدخول (Input RPM)", inRpm) { inRpm = it }
        NumField("نسبة التخفيض (Gear Ratio i)", ratio) { ratio = it }
        NumField("كفاءة الجيربوكس η (حلزوني 0.94 / دودي 0.75)", eff) { eff = it }

        ResultBox(
            "نتائج الجيربوكس",
            listOf(
                "السرعة الخارجة (Output RPM)" to "${nOut.fmt(2)} RPM",
                "عزم الدخول (Input Torque)" to "${tIn.fmt(2)} N·m",
                "عزم الخروج الفعلي (Output Torque)" to "${tOut.fmt(1)} N·m",
                "القدرة المفقودة كحرارة" to "${(p * (1 - eta)).fmt(2)} kW"
            ),
            "N_out = N_in / i  |  T_out = T_in × i × η"
        )
    }
}

@Composable
private fun BearingLifeCalculator() {
    var cKn by remember { mutableStateOf("14.8") }
    var pKn by remember { mutableStateOf("2.5") }
    var rpm by remember { mutableStateOf("1450") }
    var isRoller by remember { mutableStateOf(false) }

    val c = cKn.toNum(14.8)
    val p = pKn.toNum(2.5).coerceAtLeast(0.01)
    val n = rpm.toNum(1450.0).coerceAtLeast(1.0)
    val exp = if (isRoller) 10.0 / 3.0 else 3.0
    val l10 = (c / p).pow(exp)
    val l10h = (l10 * 1_000_000.0) / (60.0 * n)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("حاسبة العمر الافتراضي للرولمان بلي (ISO 281)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !isRoller, onClick = { isRoller = false }, label = { Text("بلي كرات Ball (p=3)") })
            FilterChip(selected = isRoller, onClick = { isRoller = true }, label = { Text("بلي رولر Roller (p=10/3)") })
        }
        NumField("الحمل الديناميكي القياسي C (kN)", cKn) { cKn = it }
        NumField("الحمل الفعلي المكافئ P (kN)", pKn) { pKn = it }
        NumField("سرعة الدوران (RPM)", rpm) { rpm = it }

        ResultBox(
            "العمر الافتراضي L10",
            listOf(
                "العمر بالمليون لفة (L10)" to "${l10.fmt(2)} M rev",
                "العمر بساعات التشغيل (L10h)" to "${l10h.fmt(0)} ساعة",
                "يعادل (تشغيل 24 ساعة/يوم)" to "${(l10h / 24.0 / 30.0).fmt(1)} شهر"
            ),
            "L10 = (C / P)^p  |  L10h = (L10 × 10⁶) / (60 × RPM)"
        )
    }
}

@Composable
private fun PneumaticCalculator() {
    var boreMm by remember { mutableStateOf("63") }
    var rodMm by remember { mutableStateOf("20") }
    var bar by remember { mutableStateOf("6") }
    var strokeMm by remember { mutableStateOf("150") }
    var cpm by remember { mutableStateOf("20") }

    val d = boreMm.toNum(63.0)
    val dr = rodMm.toNum(20.0)
    val pBar = bar.toNum(6.0)
    val stroke = strokeMm.toNum(150.0)
    val cycles = cpm.toNum(20.0)

    val areaPushMm2 = PI * d * d / 4.0
    val areaPullMm2 = (PI * (d * d - dr * dr) / 4.0).coerceAtLeast(0.0)
    // 1 bar = 0.1 N/mm^2, 0.9 friction factor
    val forcePushN = areaPushMm2 * (pBar * 0.1) * 0.9
    val forcePullN = areaPullMm2 * (pBar * 0.1) * 0.9
    val volPerCycleL = ((areaPushMm2 + areaPullMm2) * stroke) / 1_000_000.0
    val airNlMin = volPerCycleL * ((pBar + 1.013) / 1.013) * cycles

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("حاسبة أسطوانة النيوماتيك (القوة واستهلاك الهواء)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { NumField("قطر الأسطوانة D (mm)", boreMm) { boreMm = it } }
            Box(Modifier.weight(1f)) { NumField("قطر العمود d (mm)", rodMm) { rodMm = it } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { NumField("ضغط الهواء (bar)", bar) { bar = it } }
            Box(Modifier.weight(1f)) { NumField("المشوار Stroke (mm)", strokeMm) { strokeMm = it } }
        }
        NumField("عدد المشاوير في الدقيقة (Cycles/min)", cpm) { cpm = it }

        ResultBox(
            "نتائج النيوماتيك (مع خصم 10% احتكاك)",
            listOf(
                "قوة الدفع (Extension Force)" to "${forcePushN.fmt(0)} N (${(forcePushN / 9.81).fmt(1)} kgf)",
                "قوة السحب (Retraction Force)" to "${forcePullN.fmt(0)} N (${(forcePullN / 9.81).fmt(1)} kgf)",
                "استهلاك الهواء المضغوط" to "${airNlMin.fmt(1)} NL/min"
            ),
            "F = 0.9 × P × A  |  Q = V_cycle × ((P+1.013)/1.013) × CPM"
        )
    }
}

@Composable
private fun BeltPulleyCalculator() {
    var d1 by remember { mutableStateOf("120") }
    var d2 by remember { mutableStateOf("240") }
    var n1 by remember { mutableStateOf("1450") }
    var centerC by remember { mutableStateOf("500") }

    val dia1 = d1.toNum(120.0).coerceAtLeast(1.0)
    val dia2 = d2.toNum(240.0).coerceAtLeast(1.0)
    val rpm1 = n1.toNum(1450.0)
    val c = centerC.toNum(500.0).coerceAtLeast(1.0)

    val rpm2 = rpm1 * (dia1 / dia2)
    val beltLength = 2 * c + (PI / 2.0) * (dia1 + dia2) + ((dia2 - dia1).pow(2)) / (4 * c)
    val beltSpeed = (PI * dia1 * rpm1) / 60000.0

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("حاسبة السيور والطنابير (السرعة وطول السير)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { NumField("قطر الطنبورة القائدة D1 (mm)", d1) { d1 = it } }
            Box(Modifier.weight(1f)) { NumField("قطر الطنبورة المنقادة D2 (mm)", d2) { d2 = it } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { NumField("سرعة الموتور N1 (RPM)", n1) { n1 = it } }
            Box(Modifier.weight(1f)) { NumField("المسافة بين المراكز C (mm)", centerC) { centerC = it } }
        }

        ResultBox(
            "نتائج السيور والطنابير",
            listOf(
                "سرعة الطنبورة المنقادة N2" to "${rpm2.fmt(1)} RPM",
                "نسبة التخفيض" to "1 : ${(dia2 / dia1).fmt(2)}",
                "طول السير التقريبي (Pitch L)" to "${beltLength.fmt(0)} mm",
                "السرعة الخطية للسير" to "${beltSpeed.fmt(2)} m/s"
            ),
            "L ≈ 2C + (π/2)(D1+D2) + (D2−D1)²/(4C)"
        )
    }
}

@Composable
private fun PumpCalculator() {
    var flow by remember { mutableStateOf("25") }
    var head by remember { mutableStateOf("30") }
    var density by remember { mutableStateOf("1000") }
    var eff by remember { mutableStateOf("0.70") }

    val q = flow.toNum(25.0)
    val h = head.toNum(30.0)
    val rho = density.toNum(1000.0)
    val eta = eff.toNum(0.70).coerceIn(0.1, 1.0)

    val pHyd = (q * h * rho * 9.81) / 3_600_000.0
    val pShaft = pHyd / eta

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("حاسبة قدرة الطلمبة الطاردة المركزية", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        NumField("التصرف Q (m³/h)", flow) { flow = it }
        NumField("الرفع الكلي Head (m)", head) { head = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { NumField("كثافة السائل (kg/m³)", density) { density = it } }
            Box(Modifier.weight(1f)) { NumField("كفاءة الطلمبة η", eff) { eff = it } }
        }

        ResultBox(
            "قدرة الطلمبة المطلوبة",
            listOf(
                "القدرة الهيدروليكية (P_hyd)" to "${pHyd.fmt(2)} kW",
                "القدرة على العمود (Shaft Power)" to "${pShaft.fmt(2)} kW",
                "موتور مقترح (+15% أمان)" to "${(pShaft * 1.15).fmt(2)} kW"
            ),
            "P_shaft = (Q × H × ρ × g) / (3.6×10⁶ × η)"
        )
    }
}

@Composable
private fun MaintenanceKpiCalculator() {
    var plannedMin by remember { mutableStateOf("480") }
    var downtimeMin by remember { mutableStateOf("45") }
    var failures by remember { mutableStateOf("3") }
    var perfPct by remember { mutableStateOf("90") }
    var qualPct by remember { mutableStateOf("98") }

    val planned = plannedMin.toNum(480.0).coerceAtLeast(1.0)
    val down = downtimeMin.toNum(45.0).coerceIn(0.0, planned)
    val fails = failures.toNum(1.0).coerceAtLeast(1.0)
    val runTime = planned - down

    val mtbf = runTime / fails
    val mttr = down / fails
    val availability = (runTime / planned) * 100.0
    val oee = (availability / 100.0) * (perfPct.toNum(90.0) / 100.0) * (qualPct.toNum(98.0) / 100.0) * 100.0

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("حاسبة مؤشرات الصيانة (MTBF / MTTR / OEE)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { NumField("وقت التشغيل المخطط (دقيقة)", plannedMin) { plannedMin = it } }
            Box(Modifier.weight(1f)) { NumField("وقت الأعطال (دقيقة)", downtimeMin) { downtimeMin = it } }
        }
        NumField("عدد الأعطال في الوردية", failures) { failures = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { NumField("الأداء Performance %", perfPct) { perfPct = it } }
            Box(Modifier.weight(1f)) { NumField("الجودة Quality %", qualPct) { qualPct = it } }
        }

        ResultBox(
            "مؤشرات الأداء (KPIs)",
            listOf(
                "MTBF (متوسط الزمن بين الأعطال)" to "${mtbf.fmt(1)} دقيقة",
                "MTTR (متوسط زمن الإصلاح)" to "${mttr.fmt(1)} دقيقة",
                "الإتاحة (Availability)" to "${availability.fmt(1)} %",
                "الفعالية الكلية (OEE)" to "${oee.fmt(1)} %"
            ),
            "MTBF = Runtime/Failures | MTTR = Downtime/Failures | OEE = A×P×Q"
        )
    }
}

@Composable
private fun UnitConverterCalculator() {
    var valStr by remember { mutableStateOf("6") }
    var mode by remember { mutableIntStateOf(0) }
    val v = valStr.toNum(0.0)
    val modes = listOf("ضغط (bar)", "عزم (N·m)", "قدرة (kW)", "حرارة (°C)", "طول (mm)")

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("محول الوحدات الهندسية السريع", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(modes) { i, m ->
                FilterChip(selected = mode == i, onClick = { mode = i }, label = { Text(m, fontSize = 12.sp) })
            }
        }
        NumField("أدخل القيمة بـ ${modes[mode]}", valStr) { valStr = it }

        val rows = when (mode) {
            0 -> listOf("PSI" to "${(v * 14.5038).fmt(2)} psi", "MPa" to "${(v * 0.1).fmt(3)} MPa", "kgf/cm²" to "${(v * 1.0197).fmt(2)} kg/cm²", "kPa" to "${(v * 100.0).fmt(1)} kPa")
            1 -> listOf("kgf·m" to "${(v * 0.10197).fmt(3)} kgf·m", "lb·ft" to "${(v * 0.73756).fmt(2)} lb·ft", "lb·in" to "${(v * 8.8507).fmt(1)} lb·in")
            2 -> listOf("حصان (HP)" to "${(v * 1.34102).fmt(2)} HP", "Watt" to "${(v * 1000.0).fmt(0)} W", "BTU/h" to "${(v * 3412.14).fmt(0)} BTU/h")
            3 -> listOf("فهرنهايت (°F)" to "${(v * 9.0 / 5.0 + 32.0).fmt(1)} °F", "كلفن (K)" to "${(v + 273.15).fmt(2)} K")
            else -> listOf("بوصة (inch)" to "${(v / 25.4).fmt(4)} in", "سم (cm)" to "${(v / 10.0).fmt(2)} cm", "ميكرون (µm)" to "${(v * 1000.0).fmt(0)} µm")
        }
        ResultBox("التحويل الفوري", rows, "تحويل قياسي SI ↔ Imperial")
    }
}

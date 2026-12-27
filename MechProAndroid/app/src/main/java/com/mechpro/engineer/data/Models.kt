package com.mechpro.engineer.data

data class ReferenceTable(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val category: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val notes: String = ""
)

data class SparePartItem(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val category: String,
    val standardCode: String,
    val model3dKey: String,
    val functionAr: String,
    val failureModes: List<String>,
    val installTips: List<String>,
    val isCustom: Boolean = false,
    val customImagePath: String? = null
)

data class CircuitItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val systemType: String, // نيوماتيك / هيدروليك / كهرباء وتحكم
    val diagramKey: String,
    val summaryAr: String,
    val components: List<String>,
    val troubleshootingTip: String,
    val isCustom: Boolean = false,
    val customImagePath: String? = null
)

data class FaultGuide(
    val id: String,
    val equipment: String,
    val symptomAr: String,
    val symptomEn: String,
    val severity: String, // عالي / متوسط / حرج
    val causes: List<String>,
    val inspectionSteps: List<String>,
    val correctiveActions: List<String>,
    val safetyNote: String,
    val isCustom: Boolean = false
)

data class UserCatalogPdf(
    val id: Long = 0,
    val title: String,
    val machineName: String,
    val category: String,
    val filePath: String,
    val addedAt: Long = System.currentTimeMillis()
)

data class AiChatMessage(
    val id: Long = 0,
    val isUser: Boolean,
    val text: String,
    val imagePath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

package com.mechpro.engineer.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LocalDatabase(context: Context) : SQLiteOpenHelper(context, "mechpro_offline.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE user_catalogs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                machine_name TEXT NOT NULL,
                category TEXT NOT NULL,
                file_path TEXT NOT NULL,
                added_at INTEGER NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE custom_circuits (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title_ar TEXT NOT NULL,
                system_type TEXT NOT NULL,
                summary_ar TEXT NOT NULL,
                image_path TEXT NOT NULL,
                added_at INTEGER NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE custom_parts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name_ar TEXT NOT NULL,
                code TEXT NOT NULL,
                category TEXT NOT NULL,
                notes TEXT NOT NULL,
                image_path TEXT,
                added_at INTEGER NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE custom_faults (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                equipment TEXT NOT NULL,
                symptom TEXT NOT NULL,
                cause TEXT NOT NULL,
                solution TEXT NOT NULL,
                added_at INTEGER NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE ai_chat_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                is_user INTEGER NOT NULL,
                text TEXT NOT NULL,
                image_path TEXT,
                timestamp INTEGER NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future migrations
    }

    // --- PDF Catalogs ---
    fun addCatalog(catalog: UserCatalogPdf): Long {
        val cv = ContentValues().apply {
            put("title", catalog.title)
            put("machine_name", catalog.machineName)
            put("category", catalog.category)
            put("file_path", catalog.filePath)
            put("added_at", catalog.addedAt)
        }
        return writableDatabase.insert("user_catalogs", null, cv)
    }

    fun getAllCatalogs(): List<UserCatalogPdf> {
        val list = mutableListOf<UserCatalogPdf>()
        readableDatabase.rawQuery("SELECT * FROM user_catalogs ORDER BY added_at DESC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    UserCatalogPdf(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        title = c.getString(c.getColumnIndexOrThrow("title")),
                        machineName = c.getString(c.getColumnIndexOrThrow("machine_name")),
                        category = c.getString(c.getColumnIndexOrThrow("category")),
                        filePath = c.getString(c.getColumnIndexOrThrow("file_path")),
                        addedAt = c.getLong(c.getColumnIndexOrThrow("added_at"))
                    )
                )
            }
        }
        return list
    }

    fun deleteCatalog(id: Long) {
        writableDatabase.delete("user_catalogs", "id=?", arrayOf(id.toString()))
    }

    // --- Custom Circuits ---
    fun addCustomCircuit(title: String, systemType: String, summary: String, imagePath: String): Long {
        val cv = ContentValues().apply {
            put("title_ar", title)
            put("system_type", systemType)
            put("summary_ar", summary)
            put("image_path", imagePath)
            put("added_at", System.currentTimeMillis())
        }
        return writableDatabase.insert("custom_circuits", null, cv)
    }

    fun getCustomCircuits(): List<CircuitItem> {
        val list = mutableListOf<CircuitItem>()
        readableDatabase.rawQuery("SELECT * FROM custom_circuits ORDER BY added_at DESC", null).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(c.getColumnIndexOrThrow("id"))
                list.add(
                    CircuitItem(
                        id = "custom_cir_$id",
                        titleAr = c.getString(c.getColumnIndexOrThrow("title_ar")),
                        titleEn = "Custom Plant Schematic",
                        systemType = c.getString(c.getColumnIndexOrThrow("system_type")),
                        diagramKey = "",
                        summaryAr = c.getString(c.getColumnIndexOrThrow("summary_ar")),
                        components = listOf("مخطط مضاف من مكتبة مصنعك (محفوظ أوفلاين)"),
                        troubleshootingTip = "يمكنك تكبير الصورة لمراجعة التوصيلات والأرقام.",
                        isCustom = true,
                        customImagePath = c.getString(c.getColumnIndexOrThrow("image_path"))
                    )
                )
            }
        }
        return list
    }

    // --- Custom Spare Parts ---
    fun addCustomPart(name: String, code: String, category: String, notes: String, imagePath: String?): Long {
        val cv = ContentValues().apply {
            put("name_ar", name)
            put("code", code)
            put("category", category)
            put("notes", notes)
            put("image_path", imagePath)
            put("added_at", System.currentTimeMillis())
        }
        return writableDatabase.insert("custom_parts", null, cv)
    }

    fun getCustomParts(): List<SparePartItem> {
        val list = mutableListOf<SparePartItem>()
        readableDatabase.rawQuery("SELECT * FROM custom_parts ORDER BY added_at DESC", null).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(c.getColumnIndexOrThrow("id"))
                list.add(
                    SparePartItem(
                        id = "custom_part_$id",
                        nameAr = c.getString(c.getColumnIndexOrThrow("name_ar")),
                        nameEn = "Custom Plant Spare Part",
                        category = c.getString(c.getColumnIndexOrThrow("category")),
                        standardCode = c.getString(c.getColumnIndexOrThrow("code")),
                        model3dKey = "",
                        functionAr = c.getString(c.getColumnIndexOrThrow("notes")),
                        failureModes = listOf("مضافة من واقع خبرة المصنع"),
                        installTips = listOf("راجع كود القطعة في المخزن / SAP PM قبل الفك"),
                        isCustom = true,
                        customImagePath = c.getString(c.getColumnIndexOrThrow("image_path"))
                    )
                )
            }
        }
        return list
    }

    // --- Custom Faults ---
    fun addCustomFault(equipment: String, symptom: String, cause: String, solution: String): Long {
        val cv = ContentValues().apply {
            put("equipment", equipment)
            put("symptom", symptom)
            put("cause", cause)
            put("solution", solution)
            put("added_at", System.currentTimeMillis())
        }
        return writableDatabase.insert("custom_faults", null, cv)
    }

    fun getCustomFaults(): List<FaultGuide> {
        val list = mutableListOf<FaultGuide>()
        readableDatabase.rawQuery("SELECT * FROM custom_faults ORDER BY added_at DESC", null).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(c.getColumnIndexOrThrow("id"))
                list.add(
                    FaultGuide(
                        id = "custom_flt_$id",
                        equipment = c.getString(c.getColumnIndexOrThrow("equipment")),
                        symptomAr = c.getString(c.getColumnIndexOrThrow("symptom")),
                        symptomEn = "Plant Experience Log",
                        severity = "مسجل",
                        causes = listOf(c.getString(c.getColumnIndexOrThrow("cause"))),
                        inspectionSteps = listOf("تم تسجيل هذا العطل من واقع صيانة المصنع."),
                        correctiveActions = listOf(c.getString(c.getColumnIndexOrThrow("solution"))),
                        safetyNote = "تأكد دائماً من تطبيق إجراءات LOTO والسلامة الصناعية.",
                        isCustom = true
                    )
                )
            }
        }
        return list
    }

    // --- AI Chat History ---
    fun addChatMessage(msg: AiChatMessage): Long {
        val cv = ContentValues().apply {
            put("is_user", if (msg.isUser) 1 else 0)
            put("text", msg.text)
            put("image_path", msg.imagePath)
            put("timestamp", msg.timestamp)
        }
        return writableDatabase.insert("ai_chat_history", null, cv)
    }

    fun getChatHistory(): List<AiChatMessage> {
        val list = mutableListOf<AiChatMessage>()
        readableDatabase.rawQuery("SELECT * FROM ai_chat_history ORDER BY timestamp ASC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    AiChatMessage(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        isUser = c.getInt(c.getColumnIndexOrThrow("is_user")) == 1,
                        text = c.getString(c.getColumnIndexOrThrow("text")),
                        imagePath = c.getString(c.getColumnIndexOrThrow("image_path")),
                        timestamp = c.getLong(c.getColumnIndexOrThrow("timestamp"))
                    )
                )
            }
        }
        return list
    }

    fun clearChatHistory() {
        writableDatabase.delete("ai_chat_history", null, null)
    }

    fun getPlantItemCounts(): Triple<Int, Int, Int> {
        return Triple(getAllCatalogs().size, getCustomCircuits().size, getCustomParts().size + getCustomFaults().size)
    }
}

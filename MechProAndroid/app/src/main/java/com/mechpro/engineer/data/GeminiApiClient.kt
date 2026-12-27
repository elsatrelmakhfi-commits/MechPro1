package com.mechpro.engineer.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object GeminiApiClient {

    private const val PREFS_NAME = "mechpro_prefs"
    private const val KEY_API = "gemini_api_key"
    private const val KEY_MODEL = "gemini_model"
    private const val DEFAULT_MODEL = "gemini-2.5-flash"

    fun saveApiKey(context: Context, apiKey: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_API, apiKey.trim()).apply()
    }

    fun getApiKey(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_API, "") ?: ""
    }

    fun saveModel(context: Context, model: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_MODEL, model.trim().ifEmpty { DEFAULT_MODEL }).apply()
    }

    fun getModel(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL
    }

    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun encodeImageToBase64(imagePath: String): String? {
        return try {
            val raw = BitmapFactory.decodeFile(imagePath) ?: return null
            val maxDim = 1024
            val scale = minOf(maxDim.toFloat() / raw.width, maxDim.toFloat() / raw.height, 1f)
            val resized = if (scale < 1f) {
                Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
            } else {
                raw
            }
            val baos = ByteArrayOutputStream()
            resized.compress(Bitmap.CompressFormat.JPEG, 82, baos)
            Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun diagnoseProblem(
        context: Context,
        promptText: String,
        imagePath: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = getApiKey(context)
        if (apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("لم يتم إدخال مفتاح Gemini API بعد. افتح صفحة الإعدادات (⚙) وأدخل مفتاحك المجاني من Google AI Studio.")
            )
        }
        if (!isOnline(context)) {
            return@withContext Result.failure(
                IllegalStateException("لا يوجد اتصال بالإنترنت حالياً. يمكنك استخدام دليل الأعطال والحاسبات والمراجع أوفلاين.")
            )
        }

        val model = getModel(context)
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"

        try {
            val systemInstruction = """
                أنت مهندس صيانة ميكانيكية خبير (Senior Mechanical Maintenance Engineer) بخبرة 20 عاماً في المصانع الصناعية وخطوط الإنتاج والمصانع الغذائية.
                المستخدم مهندس صيانة ميكانيكية يصف لك عطلاً أو يرسل لك صورة لقطعة غيار تالفة أو دائرة أو لوحة بيانات أو إنذار.
                رد عليه باللغة العربية العملية الواضحة (مع الإبقاء على المصطلحات الهندسية بالإنجليزية) ومنظّماً في نقاط مختصرة وعملية:
                1. التشخيص المبدئي وما يظهر في الصورة (إن وُجدت).
                2. الأسباب الجذرية المحتملة مرتبة من الأكثر احتمالاً.
                3. خطوات الفحص السريعة على أرض الواقع (بالترتيب).
                4. الحل والإجراء التصحيحي وقطع الغيار/العدد المطلوبة.
                5. تنبيه سلامة صناعية (LOTO / GMP) إن لزم.
            """.trimIndent()

            val parts = JSONArray()
            parts.put(JSONObject().put("text", promptText.ifBlank { "حلل هذه الصورة الهندسية وحدد المشكلة أو القطعة واقترح خطوات الفحص والحل." }))

            if (!imagePath.isNullOrBlank()) {
                val base64 = encodeImageToBase64(imagePath)
                if (base64 != null) {
                    parts.put(
                        JSONObject().put(
                            "inline_data",
                            JSONObject()
                                .put("mime_type", "image/jpeg")
                                .put("data", base64)
                        )
                    )
                }
            }

            val body = JSONObject().apply {
                put("system_instruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction))))
                put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", parts)))
            }

            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 45000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val responseText = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }

            if (code !in 200..299) {
                return@withContext Result.failure(Exception("خطأ من Gemini API (كود $code): $responseText"))
            }

            val json = JSONObject(responseText)
            val candidates = json.optJSONArray("candidates")
            val text = candidates?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text", "")
                ?: ""

            if (text.isBlank()) {
                Result.failure(Exception("لم يتم استلام رد نصي من النموذج."))
            } else {
                Result.success(text.trim())
            }
        } catch (e: Exception) {
            Result.failure(Exception("تعذر الاتصال بالمساعد الذكي: ${e.localizedMessage ?: e.message}"))
        }
    }
}

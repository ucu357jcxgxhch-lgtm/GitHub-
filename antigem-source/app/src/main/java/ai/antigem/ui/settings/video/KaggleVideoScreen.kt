package ai.antigem.ui.settings.video

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private object KaggleVideoPrefs {
    private const val PREFS = "kaggle_video_settings"
    private const val KEY_ALIAS = "antigem_kaggle_video_key"
    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
        return generator.generateKey()
    }
    fun read(context: Context, name: String): String {
        val value = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(name, "") ?: ""
        if (name != "api_key" || value.isBlank()) return value
        return try {
            val bytes = Base64.decode(value, Base64.NO_WRAP)
            val iv = bytes.copyOfRange(0, 12)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8)
        } catch (_: Exception) { "" }
    }
    fun write(context: Context, name: String, value: String) {
        val stored = if (name == "api_key" && value.isNotBlank()) {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key())
            Base64.encodeToString(cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
        } else value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(name, stored).apply()
    }
}

private data class VideoJob(val id: String, val status: String, val progress: Int, val message: String?)

@Composable
internal fun KaggleVideoScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var server by remember { mutableStateOf(KaggleVideoPrefs.read(context, "server")) }
    var apiKey by remember { mutableStateOf(KaggleVideoPrefs.read(context, "api_key")) }
    var model by remember { mutableStateOf(KaggleVideoPrefs.read(context, "model").ifBlank { "THUDM/CogVideoX-2b" }) }
    var prompt by remember { mutableStateOf("") }
    var seconds by remember { mutableStateOf("5") }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Enter the Kaggle GPU worker HTTPS URL, API key and model name.") }
    var savedFile by remember { mutableStateOf<String?>(null) }
    val client = remember { OkHttpClient.Builder().callTimeout(java.time.Duration.ofMinutes(12)).build() }

    fun authRequest(url: String): Request.Builder = Request.Builder().url(url)
        .header("Authorization", "Bearer $apiKey")

    suspend fun generate() {
        busy = true
        progress = 0
        savedFile = null
        try {
            KaggleVideoPrefs.write(context, "server", server.trim())
            KaggleVideoPrefs.write(context, "api_key", apiKey)
            KaggleVideoPrefs.write(context, "model", model.trim())
            val base = server.trim().trimEnd('/')
            require(base.startsWith("https://") || base.startsWith("http://")) { "Server URL must start with http:// or https://" }
            require(apiKey.isNotBlank()) { "Enter the KaggleUI API key." }
            require(model.isNotBlank()) { "Enter the exact deployed video model name." }
            require(prompt.isNotBlank()) { "Enter a video prompt." }
            val body = JSONObject().put("model", model.trim()).put("prompt", prompt.trim())
                .put("seconds", seconds.toIntOrNull()?.coerceIn(1, 30) ?: 5).put("size", "1280x720")
            val create = withContext(Dispatchers.IO) {
                client.newCall(authRequest("$base/v1/videos")
                    .post(body.toString().toRequestBody("application/json".toMediaType())).build())
                    .execute().use { response ->
                        val text = response.body?.string().orEmpty()
                        check(response.isSuccessful) { "Create job failed (HTTP ${response.code}): $text" }
                        JSONObject(text)
                    }
            }
            val id = create.getString("id")
            status = "Job $id submitted."
            var done = false
            repeat(120) {
                if (!done) {
                    kotlinx.coroutines.delay(5000)
                    val job = withContext(Dispatchers.IO) {
                        client.newCall(authRequest("$base/v1/videos/$id").get().build()).execute().use { response ->
                            val text = response.body?.string().orEmpty()
                            check(response.isSuccessful) { "Status check failed (HTTP ${response.code}): $text" }
                            JSONObject(text)
                        }
                    }
                    progress = job.optInt("progress", 0).coerceIn(0, 100)
                    val state = job.optString("status", "running")
                    status = job.optString("message").ifBlank { "Video job: $state" }
                    when (state.lowercase()) {
                        "completed", "succeeded", "success" -> done = true
                        "failed", "error", "cancelled" -> error(job.optJSONObject("error")?.optString("message") ?: "Video generation failed.")
                    }
                }
            }
            check(done) { "Timed out while waiting for the video job. Check the KaggleUI job status and try again." }
            val fileName = "KaggleVideo_${System.currentTimeMillis()}.mp4"
            val saved = withContext(Dispatchers.IO) {
                val request = authRequest("$base/v1/videos/$id/content").get().build()
                client.newCall(request).execute().use { response ->
                    check(response.isSuccessful) { "MP4 download failed (HTTP ${response.code})." }
                    val bytes = response.body?.bytes() ?: error("Empty MP4 response.")
                    if (Build.VERSION.SDK_INT >= 29) {
                        val values = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
                            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        }
                        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                            ?: error("Could not create a Downloads entry.")
                        context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                            ?: error("Could not write the MP4 file.")
                        "Downloads/$fileName"
                    } else {
                        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: error("Downloads folder unavailable.")
                        File(dir, fileName).writeBytes(bytes)
                        File(dir, fileName).absolutePath
                    }
                }
            }
            progress = 100
            status = "Video generated and downloaded."
            savedFile = saved
        } catch (e: Exception) {
            status = e.message ?: "Video generation failed."
        } finally {
            busy = false
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Kaggle GPU Video", style = MaterialTheme.typography.titleLarge)
        Text("Connect the Kaggle GPU video worker. The model runs on Kaggle, not on this phone.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(server, { server = it }, Modifier.fillMaxWidth(),
            label = { Text("Server URL") }, placeholder = { Text("https://your-kaggle-tunnel") },
            singleLine = true, enabled = !busy)
        OutlinedTextField(apiKey, { apiKey = it }, Modifier.fillMaxWidth(),
            label = { Text("GPU Worker API Key") }, visualTransformation = PasswordVisualTransformation(),
            singleLine = true, enabled = !busy)
        OutlinedTextField(model, { model = it }, Modifier.fillMaxWidth(),
            label = { Text("Video Model (THUDM/CogVideoX-2b)") }, singleLine = true, enabled = !busy)
        OutlinedTextField(prompt, { prompt = it }, Modifier.fillMaxWidth(),
            label = { Text("Video prompt") }, minLines = 3, enabled = !busy)
        OutlinedTextField(seconds, { seconds = it.filter(Char::isDigit).take(2) }, Modifier.fillMaxWidth(),
            label = { Text("Duration in seconds (1–30)") }, singleLine = true, enabled = !busy)
        Button(onClick = { scope.launch { generate() } }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text(if (busy) "Generating…" else "Generate Video")
        }
        if (busy || progress > 0) LinearProgressIndicator({ progress / 100f }, Modifier.fillMaxWidth())
        Text(status, style = MaterialTheme.typography.bodyMedium)
        savedFile?.let { Text("MP4 saved: $it", color = MaterialTheme.colorScheme.primary) }
        Text("API: POST /v1/videos → GET /v1/videos/{id} → GET /v1/videos/{id}/content",
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

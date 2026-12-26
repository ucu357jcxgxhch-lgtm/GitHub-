package ai.antigem.ui.opencode

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val COMFY_PREFS = "comfyui_prefs"
private const val COMFY_URL_KEY = "server_url"

@Composable
fun ComfyUiSettingsScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(COMFY_PREFS, Context.MODE_PRIVATE) }
    var serverUrl by remember { mutableStateOf(prefs.getString(COMFY_URL_KEY, "http://127.0.0.1:8188").orEmpty()) }
    var status by remember { mutableStateOf("Not connected") }
    var details by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("ComfyUI video backend", style = MaterialTheme.typography.titleLarge)
        Text("Set the ComfyUI server reachable from this Android phone. 127.0.0.1 means this phone, not another device.")
        OutlinedTextField(
            value = serverUrl,
            onValueChange = { serverUrl = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("ComfyUI server URL") },
            placeholder = { Text("http://192.168.1.20:8188") }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val clean = serverUrl.trim().trimEnd('/')
                if (!(clean.startsWith("http://") || clean.startsWith("https://")) || clean.contains("@")) {
                    status = "Invalid URL"; details = "Enter a valid HTTP or HTTPS base URL without username/password."
                } else {
                    prefs.edit().putString(COMFY_URL_KEY, clean).apply()
                    serverUrl = clean
                    checking = true; status = "Connecting…"; details = ""
                    scope.launch {
                        val result = withContext(Dispatchers.IO) { inspectComfyServer(clean) }
                        status = result.first
                        details = result.second
                        checking = false
                    }
                }
            }, enabled = !checking) { Text("Save & test connection") }
            if (checking) CircularProgressIndicator()
        }
        Text(status, style = MaterialTheme.typography.titleMedium)
        if (details.isNotBlank()) Text(details, style = MaterialTheme.typography.bodySmall)
        Text("Phone-only note: a 4 GB Android phone is not a practical host for large video diffusion models. The URL must point to a compatible ComfyUI server reachable over your network or tunnel.", style = MaterialTheme.typography.bodySmall)
    }
}

private fun inspectComfyServer(base: String): Pair<String, String> {
    fun get(path: String): String {
        val connection = (URL(base + path).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 5000; readTimeout = 15000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            if (connection.responseCode !in 200..299) error("HTTP ${connection.responseCode} at $path")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally { connection.disconnect() }
    }
    return try {
        val stats = JSONObject(get("/system_stats"))
        val objectInfo = JSONObject(get("/object_info"))
        val device = stats.optJSONObject("devices")?.toString() ?: "Device information unavailable"
        val nodeNames = objectInfo.keys().asSequence().take(30).toList()
        val modelEndpoints = listOf("checkpoints", "loras", "unet", "diffusion_models", "vae", "text_encoders")
        val models = modelEndpoints.mapNotNull { endpoint ->
            runCatching {
                val json = JSONObject("{\"items\":" + get("/models/$endpoint") + "}")
                val items = json.optJSONArray("items") ?: return@runCatching null
                if (items.length() == 0) null else "$endpoint: ${items.length()}"
            }.getOrNull()
        }
        val modelText = if (models.isEmpty()) "Model lists: no supported model endpoint returned entries." else "Model lists: " + models.joinToString(", ")
        "Connected" to "ComfyUI responded successfully. Installed node classes found: ${objectInfo.length()}. Sample nodes: ${nodeNames.joinToString(", ")}. $modelText\n$device\nConnection test only: no video has been rendered yet."
    } catch (e: Exception) {
        "Connection failed" to (e.message ?: e.javaClass.simpleName)
    }
}

package ai.antigem.data.agent.openhands

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * User-configurable OpenHands connection. No localhost process is started by the app:
 * the user may point this at a LAN or remotely hosted OpenHands server.
 */
class OpenHandsConnection(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("openhands_connection", Context.MODE_PRIVATE)

    var serverUrl: String
        get() = prefs.getString(KEY_URL, "").orEmpty().trim().trimEnd('/')
        set(value) { prefs.edit().putString(KEY_URL, value.trim().trimEnd('/')).apply() }

    var apiKey: String
        get() = prefs.getString(KEY_KEY, "").orEmpty()
        set(value) { prefs.edit().putString(KEY_KEY, value.trim()).apply() }

    var selectedModel: String
        get() = prefs.getString(KEY_MODEL, "").orEmpty()
        set(value) { prefs.edit().putString(KEY_MODEL, value).apply() }

    fun isConfigured(): Boolean = serverUrl.startsWith("https://") || serverUrl.startsWith("http://")

    private fun request(path: String): Request {
        check(isConfigured()) { "Enter an OpenHands server URL in Settings." }
        val builder = Request.Builder().url(serverUrl + path).get()
        if (apiKey.isNotBlank()) builder.header("Authorization", "Bearer $apiKey")
        return builder.build()
    }

    /** Reads the server's advertised model list from GET /api/llm/models. */
    suspend fun loadModels(): Result<List<OpenHandsModel>> = withContext(Dispatchers.IO) {
        runCatching {
            val client = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
            client.newCall(request("/api/llm/models")).execute().use { response ->
                val body = response.body?.string().orEmpty()
                check(response.isSuccessful) { "OpenHands returned HTTP ${response.code}: ${body.take(240)}" }
                val root = JSONObject(body)
                val list = when {
                    root.opt("models") is JSONArray -> root.getJSONArray("models")
                    root.opt("data") is JSONArray -> root.getJSONArray("data")
                    root.opt("items") is JSONArray -> root.getJSONArray("items")
                    else -> JSONArray()
                }
                buildList {
                    for (i in 0 until list.length()) {
                        val item = list.opt(i)
                        val id = when (item) {
                            is JSONObject -> item.optString("id").ifBlank { item.optString("name") }
                            is String -> item
                            else -> ""
                        }
                        if (id.isNotBlank()) add(OpenHandsModel(id, (item as? JSONObject)?.optString("name").orEmpty().ifBlank { id }))
                    }
                }.distinctBy { it.id }
            }
        }
    }


    /** Reads the server's currently configured LLM model without changing its settings. */
    suspend fun loadSelectedModel(): Result<String?> = withContext(Dispatchers.IO) {
        runCatching {
            val client = OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS).build()
            client.newCall(request("/api/settings")).execute().use { response ->
                val body = response.body?.string().orEmpty()
                check(response.isSuccessful) { "OpenHands settings returned HTTP ${response.code}" }
                val llm = JSONObject(body).optJSONObject("agent_settings")?.optJSONObject("llm")
                llm?.optString("model")?.takeIf { it.isNotBlank() }
            }
        }
    }

    /** Saves the selected model on the OpenHands server for subsequent agent turns/conversations. */
    suspend fun updateModel(modelId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            check(isConfigured()) { "Enter an OpenHands server URL in Settings." }
            val body = JSONObject().put(
                "agent_settings_diff",
                JSONObject().put("llm", JSONObject().put("model", modelId))
            ).toString()
            val builder = Request.Builder().url(serverUrl + "/api/settings")
                .patch(body.toRequestBody("application/json".toMediaType()))
                .header("Accept", "application/json")
            if (apiKey.isNotBlank()) builder.header("Authorization", "Bearer $apiKey")
            OkHttpClient.Builder().connectTimeout(12, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).build()
                .newCall(builder.build()).execute().use { response ->
                    val text = response.body?.string().orEmpty()
                    check(response.isSuccessful) { "OpenHands settings returned HTTP ${response.code}: ${text.take(240)}" }
                }
            selectedModel = modelId
        }
    }

    /** A lightweight reachability check; it does not start a local server or create a conversation. */
    suspend fun checkConnection(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val client = OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .build()
            client.newCall(request("/api/llm/models")).execute().use { response ->
                check(response.isSuccessful) { "OpenHands returned HTTP ${response.code}" }
            }
        }
    }

    companion object {
        private const val KEY_URL = "server_url"
        private const val KEY_KEY = "api_key"
        private const val KEY_MODEL = "selected_model"
    }
}

data class OpenHandsModel(val id: String, val label: String)

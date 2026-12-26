package ai.antigem.data.web

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Native SearXNG JSON API client. No API key is required.
 * Default endpoint is a SearXNG instance running on the same Android device.
 */
object SearxngSearch {
    const val MODEL_ID = "searxng-search"
    private const val BASE_URL = "http://127.0.0.1:8080"

    data class ResultItem(val title: String, val url: String, val snippet: String, val pageText: String = "")

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun search(query: String, limit: Int = 6): Result<List<ResultItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(query.isNotBlank()) { "Search query is empty" }
                val encoded = URLEncoder.encode(query, "UTF-8")
                val request = Request.Builder()
                    .url("$BASE_URL/search?q=$encoded&format=json")
                    .header("Accept", "application/json")
                    .header("User-Agent", "AntiGem-Android/1.0")
                    .get()
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("SearXNG HTTP ${response.code}")
                    val body = response.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val rows = json.optJSONArray("results") ?: error(
                        "SearXNG JSON API is disabled. Enable search.formats=json in settings.yml"
                    )
                    buildList {
                        for (i in 0 until minOf(rows.length(), limit)) {
                            val item = rows.optJSONObject(i) ?: continue
                            val title = item.optString("title").trim()
                            val url = item.optString("url").trim()
                            val snippet = item.optString("content").trim()
                            if (title.isNotBlank() && url.startsWith("http")) {
                                add(ResultItem(title, url, snippet))
                            }
                        }
                    }
                }
            }
        }
    /**
     * Shared agent research: prefer the configured local SearXNG instance, then fall back
     * to the app's existing free DuckDuckGo search if SearXNG is offline or JSON is disabled.
     */
    suspend fun searchForAgents(query: String, limit: Int = 6): Result<List<ResultItem>> {
        val primary = search(query, limit)
        if (primary.isSuccess && !primary.getOrNull().isNullOrEmpty()) return primary

        val fallback = WebSearchManager.search(query, limit)
        return fallback.fold(
            onSuccess = { rows ->
                val mapped = rows.map { ResultItem(it.title, it.url, it.snippet) }
                if (mapped.isNotEmpty()) Result.success(mapped)
                else primary
            },
            onFailure = { error ->
                Result.failure(error)
            }
        )
    }

    /**
     * Research entry point shared by every chat agent/model.
     * Reads directly supplied HTTP(S) URLs, or searches and extracts readable text from top result pages.
     */
    suspend fun researchForAgents(query: String, limit: Int = 5): Result<List<ResultItem>> {
        val directUrls = Regex("""https?://[^\s<>"']+""")
            .findAll(query)
            .map { it.value.trimEnd('.', ',', ')', ']', '}', '!', '?') }
            .distinct()
            .take(3)
            .toList()

        val base = if (directUrls.isNotEmpty()) {
            Result.success(directUrls.map { ResultItem(it, it, "User supplied URL") })
        } else {
            searchForAgents(query, limit)
        }
        if (base.isFailure) return base

        return runCatching {
            coroutineScope {
                base.getOrThrow().take(3).map { item ->
                    async {
                        val page = WebSearchManager.readUrl(item.url, maxLength = 7000).getOrNull()
                        if (page != null) item.copy(
                            title = page.title.ifBlank { item.title },
                            pageText = page.text
                        ) else item
                    }
                }.awaitAll()
            }
        }
    }

}

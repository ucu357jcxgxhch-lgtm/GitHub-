package ai.antigem.data.agent.openhands

import android.app.Application
import ai.antigem.data.agent.AgentChatBackend
import ai.antigem.data.agent.ChatSessionStore
import ai.antigem.data.agent.queue.PendingMessage
import ai.antigem.data.agent.queue.QueueDelivery
import ai.antigem.data.agent.queue.QueueTurn
import ai.antigem.domain.model.AgentKind
import ai.antigem.domain.model.AiModel
import ai.antigem.domain.model.ChatMessage
import ai.antigem.domain.model.Conversation
import ai.antigem.domain.model.MessageRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

/** OpenHands chat transport. The app never starts a local server; URL and token come from Settings. */
class OpenHandsChatBackend(
    application: Application,
    private val scope: CoroutineScope,
    private val store: ChatSessionStore
) : AgentChatBackend {
    override val kind = AgentKind.OPENHANDS
    private val connection = OpenHandsConnection(application)
    private val client = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS).build()
    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    override val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()
    override val currentConversation: StateFlow<Conversation?> = store.currentConversation.asStateFlow()
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    override val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    private val _streaming = MutableStateFlow(false)
    override val isStreaming: StateFlow<Boolean> = _streaming.asStateFlow()
    private val _queueTurn = MutableStateFlow<QueueTurn?>(null)
    override val queueTurn: StateFlow<QueueTurn?> = _queueTurn.asStateFlow()
    private val _loading = MutableStateFlow(false)
    override val isLoadingConversation: StateFlow<Boolean> = _loading.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    override val conversationError: StateFlow<String?> = _error.asStateFlow()
    private val _availableModels = MutableStateFlow<List<AiModel>>(emptyList())
    val availableModels: StateFlow<List<AiModel>> = _availableModels.asStateFlow()
    private val _selectedModelId = MutableStateFlow(connection.selectedModel)
    val selectedModelId: StateFlow<String> = _selectedModelId.asStateFlow()
    private val _isRefreshingModels = MutableStateFlow(false)
    val isRefreshingModels: StateFlow<Boolean> = _isRefreshingModels.asStateFlow()
    private val _modelsError = MutableStateFlow<String?>(null)
    val modelsError: StateFlow<String?> = _modelsError.asStateFlow()

    val isConfigured: Boolean get() = connection.isConfigured()
    val serverUrl: String get() = connection.serverUrl
    val apiKey: String get() = connection.apiKey
    fun configure(serverUrl: String, apiKey: String) {
        connection.serverUrl = serverUrl
        connection.apiKey = apiKey
        refreshModels()
    }
    fun start() { refreshModels() }
    fun stop() { _availableModels.value = emptyList() }
    fun selectModel(modelId: String) {
        _selectedModelId.value = modelId
        store.currentConversation.value?.takeIf { it.agent == AgentKind.OPENHANDS }?.let {
            store.currentConversation.value = it.copy(modelId = modelId)
        }
        scope.launch {
            connection.updateModel(modelId).onFailure {
                _error.value = it.message ?: "Could not switch the OpenHands model"
            }.onSuccess {
                connection.selectedModel = modelId
            }
        }
    }
    fun refreshModels() {
        scope.launch {
            _isRefreshingModels.value = true
            _modelsError.value = null
            connection.loadModels().onSuccess { models ->
                _availableModels.value = models.map { AiModel(it.id, it.label) }
                if (_selectedModelId.value.isBlank()) {
                    connection.loadSelectedModel().getOrNull()?.takeIf { it.isNotBlank() }?.let {
                        connection.selectedModel = it
                        _selectedModelId.value = it
                    }
                }
            }.onFailure { _modelsError.value = it.message ?: "Could not load OpenHands models" }
            _isRefreshingModels.value = false
        }
    }

    private fun request(path: String, body: String? = null): Request {
        check(connection.isConfigured()) { "Open Settings and enter the OpenHands server URL." }
        val b = Request.Builder().url(connection.serverUrl + path)
            .header("Accept", "application/json")
        if (connection.apiKey.isNotBlank()) b.header("Authorization", "Bearer ${connection.apiKey}")
        if (body == null) b.get() else b.post(body.toRequestBody("application/json".toMediaType()))
        return b.build()
    }

    private suspend fun call(path: String, body: String? = null): JSONObject = withContext(Dispatchers.IO) {
        client.newCall(request(path, body)).execute().use { response ->
            val text = response.body?.string().orEmpty()
            check(response.isSuccessful) { "OpenHands HTTP ${response.code}: ${text.take(300)}" }
            if (text.isBlank()) JSONObject() else JSONObject(text)
        }
    }

    override fun startNewChat(draft: Conversation?) {
        val id = draft?.id ?: "openhands-" + UUID.randomUUID()
        _messages.value = emptyList()
        _error.value = null
        store.currentConversation.value = draft ?: Conversation(
            id = id, title = "New Chat", modelId = connection.selectedModel,
            sessionId = id, createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(), agent = AgentKind.OPENHANDS
        )
    }

    override fun selectConversation(id: String) {
        val conv = _conversations.value.firstOrNull { it.id == id }
        if (conv != null) store.currentConversation.value = conv
        _messages.value = emptyList()
        _error.value = null
    }

    override fun sendMessage(content: String, delivery: QueueDelivery?) {
        val text = content.trim()
        if (text.isBlank()) return
        val conv = store.currentConversation.value ?: return
        if (conv.agent != AgentKind.OPENHANDS) return
        _streaming.value = true
        _error.value = null
        val user = ChatMessage(
            id = UUID.randomUUID().toString(), conversationId = conv.id,
            role = MessageRole.USER, content = text, createdAt = System.currentTimeMillis(),
            modelId = connection.selectedModel
        )
        _messages.value = _messages.value + user
        scope.launch {
            try {
                var sessionId = conv.sessionId.takeIf { it.isNotBlank() && !it.startsWith("openhands-") }
                var previousEventCount = 0
                if (sessionId == null) {
                    val created = call("/api/conversations", JSONObject().put("initial_user_msg", text).toString())
                    sessionId = created.optString("conversation_id").ifBlank { created.optString("id") }
                    check(sessionId.isNotBlank()) { "OpenHands did not return a conversation ID." }
                } else {
                    previousEventCount = call("/api/conversations/$sessionId/events")
                        .optJSONArray("events")?.length() ?: 0
                    call("/api/conversations/$sessionId/events", JSONObject()
                        .put("action", "message").put("args", JSONObject().put("content", text))
                        .put("source", "user").toString())
                }
                val updated = conv.copy(sessionId = sessionId, modelId = connection.selectedModel,
                    title = if (conv.title == "New Chat") text.take(40) else conv.title,
                    updatedAt = System.currentTimeMillis())
                store.currentConversation.value = updated
                _conversations.value = (_conversations.value.filterNot { it.id == updated.id } + updated)
                // OpenHands runs asynchronously. Poll only events added by this turn, until its reply arrives.
                var answer = ""
                for (attempt in 0 until 40) {
                    delay(1_500)
                    val events = call("/api/conversations/$sessionId/events").optJSONArray("events")
                    if (events != null && events.length() > previousEventCount) {
                        answer = buildString {
                            for (i in previousEventCount until events.length()) {
                                val event = events.optJSONObject(i) ?: continue
                                if (event.optString("source") != "agent") continue
                                val msg = event.optString("message").ifBlank {
                                    event.optJSONObject("args")?.optString("content").orEmpty()
                                }
                                if (msg.isNotBlank()) append(msg).append("\n")
                            }
                        }.trim()
                    }
                    if (answer.isNotBlank()) break
                }
                if (answer.isNotBlank()) {
                    _messages.value = _messages.value + ChatMessage(
                        id = UUID.randomUUID().toString(), conversationId = conv.id,
                        role = MessageRole.ASSISTANT, content = answer,
                        createdAt = System.currentTimeMillis(), modelId = connection.selectedModel
                    )
                } else _error.value = "Message was sent. OpenHands is still processing; refresh the conversation to see its reply."
            } catch (e: Exception) {
                _error.value = e.message ?: "OpenHands request failed"
            } finally { _streaming.value = false }
        }
    }

    override fun stopStreaming() { _streaming.value = false }
    override fun deleteConversation(id: String) {
        _conversations.value = _conversations.value.filterNot { it.id == id }
        if (store.currentConversation.value?.id == id) startNewChat()
    }
    override fun forkConversation(id: String) { _error.value = "Forking is not supported by this OpenHands connection." }
    override fun retryConnections() { refreshModels() }
    override fun onAppForegrounded() { if (connection.isConfigured()) refreshModels() }
    override suspend fun interruptForQueue(turn: QueueTurn, message: PendingMessage): Boolean = false
}

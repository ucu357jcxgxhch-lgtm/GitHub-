package ai.antigem.data.skills

import ai.antigem.domain.model.AgentKind
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Installs one portable AgentSkills pack into every agent's native user-level skills directory.
 * All model choices inside one agent share that directory, so installation is per agent, not per model ID.
 */
object SharedAgentSkillsInstaller {
    private const val SOURCE =
        "https://github.com/ucu357jcxgxhch-lgtm/GitHub-/tree/antigem-import/antigem-source/AGENT_SKILLS/skills"
    private val mutex = Mutex()

    /** Repeated launches/reconnects are safe: source identity is checked before writing anything. */
    suspend fun installAll(): List<String> = mutex.withLock {
        AgentKind.entries.map { agent ->
            val inspected = AgentSkillsClient.inspect(agent, SOURCE).getOrElse {
                return@map "${agent.name}: scan failed - ${it.message ?: "unknown error"}"
            }
            if (inspected.skills.isEmpty()) {
                return@map "${agent.name}: no compatible SKILL.md folders found"
            }
            if (inspected.skills.all { it.exists && it.sameSource }) {
                "${agent.name}: ${inspected.skills.size} skills already current"
            } else {
                AgentSkillsClient.install(agent, SOURCE, emptyList(), replace = false).fold(
                    onSuccess = { result -> "${agent.name}: installed ${result.installed.size}, refreshed ${result.replaced.size}" },
                    onFailure = { error -> "${agent.name}: install failed - ${error.message ?: "unknown error"}" }
                )
            }
        }
    }
}
package com.wowsm.rules

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.wowsm.config.AppProperties
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class RulesService(
    private val props: AppProperties,
    private val objectMapper: ObjectMapper,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun get(): ServerRules {
        val path = filePath()
        return if (Files.exists(path)) {
            try {
                objectMapper.readValue<ServerRules>(Files.readString(path))
            } catch (e: Exception) {
                log.warn("Could not read rules file, using defaults: {}", e.message)
                defaultRules()
            }
        } else {
            defaultRules()
        }
    }

    fun save(rules: ServerRules): ServerRules {
        val updated = rules.copy(
            version = bumpVersion(rules.version),
            updatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
        )
        val path = filePath()
        Files.createDirectories(path.parent)
        val tmp = Files.createTempFile(path.parent, "server-rules", ".json")
        try {
            Files.writeString(tmp, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(updated))
            try {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            } catch (_: Exception) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            try { if (Files.exists(tmp)) Files.delete(tmp) } catch (_: Exception) {}
        }
        log.info("Server rules updated to version {}", updated.version)
        return updated
    }

    private fun filePath(): Path {
        val base = props.dataPath.ifBlank { "/app/data" }
        return Path.of(base).resolve("server-rules.json")
    }

    private fun bumpVersion(current: String): String {
        val parts = current.split(".")
        val major = parts.getOrNull(0)?.toIntOrNull() ?: 1
        val minor = (parts.getOrNull(1)?.toIntOrNull() ?: 0) + 1
        return "$major.$minor"
    }

    private fun defaultRules(): ServerRules = ServerRules(
        title = "Regras do Servidor",
        intro = "Bem-vindo ao nosso servidor AzerothCore. Ao continuar, você concorda com as regras abaixo.",
        version = "1.0",
        rules = listOf(
            RuleItem("Respeito", "Trate todos os jogadores com respeito. Assédio e discriminação não são permitidos."),
            RuleItem("Sem cheats", "Não use hacks, bots, exploits ou qualquer ferramenta de terceiros que altere o jogo."),
            RuleItem("Sem spam", "Evite flood no chat global, canais ou mensagens privadas."),
            RuleItem("Nomes apropriados", "Personagens e guildas devem ter nomes adequados."),
            RuleItem("Punições", "Violações podem resultar em mute, banimento temporário ou permanente."),
        ),
        requireAcceptance = true,
    )
}

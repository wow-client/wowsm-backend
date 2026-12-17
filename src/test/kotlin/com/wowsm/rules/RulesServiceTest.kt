package com.wowsm.rules

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.wowsm.config.AppProperties
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class RulesServiceTest {
    @TempDir
    lateinit var tempDir: Path

    private fun service() = RulesService(
        AppProperties(dataPath = tempDir.toString()),
        ObjectMapper().registerModule(KotlinModule.Builder().build()),
    )

    @Test
    fun `returns defaults when file does not exist`() {
        val rules = service().get()
        assertEquals("Regras do Servidor", rules.title)
        assertTrue(rules.rules.isNotEmpty())
        assertTrue(rules.requireAcceptance)
    }

    @Test
    fun `bump version handles malformed versions`() {
        val svc = service()
        assertEquals("1.1", svc.save(svc.get().copy(version = "")).version)
        assertEquals("1.1", svc.save(svc.get().copy(version = "abc")).version)
        assertEquals("2.1", svc.save(svc.get().copy(version = "2")).version)
        assertEquals("3.5", svc.save(svc.get().copy(version = "3.4")).version)
    }

    @Test
    fun `file path falls back to app data when blank`() {
        val rules = RulesService(AppProperties(), ObjectMapper().registerModule(KotlinModule.Builder().build())).get()
        assertNotNull(rules)
    }

    @Test
    fun `corrupted file falls back to defaults`() {
        java.nio.file.Files.writeString(tempDir.resolve("server-rules.json"), "{ not valid json")
        val rules = service().get()
        assertEquals("Regras do Servidor", rules.title)
    }

    @Test
    fun `save persists to json and bumps version`() {
        val svc = service()
        val original = svc.get()
        val saved = svc.save(original.copy(title = "Regras Atualizadas"))
        assertEquals("1.1", saved.version)
        assertTrue(Files.exists(tempDir.resolve("server-rules.json")))
        assertEquals("Regras Atualizadas", svc.get().title)
        assertEquals("1.1", svc.get().version)
    }
}

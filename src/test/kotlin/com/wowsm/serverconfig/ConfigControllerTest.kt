package com.wowsm.serverconfig

import com.wowsm.common.GlobalExceptionHandler
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import java.nio.file.Path

class ConfigControllerTest {
    private lateinit var mockMvc: MockMvc
    private val service = mockk<ServerConfigService>()

    private val doc = ConfigDocumentView(
        type = ConfigType.WORLD,
        path = "/tmp/worldserver.conf",
        categories = listOf(ConfigCategory("server", "Servidor")),
        entries = listOf(
            ConfigEntryView("RealmID", "Realm", "desc", ConfigValueType.INT, "server", "1", "1"),
        ),
    )

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(ConfigController(service))
            .setControllerAdvice(GlobalExceptionHandler())
            .build()
    }

    @Test
    fun `get config`() {
        every { service.getDocument(ConfigType.WORLD) } returns doc
        mockMvc.perform(get("/api/config/world"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.type").value("WORLD"))
    }

    @Test
    fun `patch config`() {
        every { service.applyPatch(ConfigType.WORLD, any()) } returns doc
        mockMvc.perform(
            put("/api/config/world")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"changes":[{"key":"RealmID","value":"2"}]}"""),
        ).andExpect(status().isOk)
        verify { service.applyPatch(ConfigType.WORLD, any()) }
    }

    @Test
    fun `get raw`() {
        every { service.getRaw(ConfigType.WORLD) } returns RawConfigView(ConfigType.WORLD, "/tmp/x.conf", "RealmID = 1")
        mockMvc.perform(get("/api/config/world/raw"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content").value("RealmID = 1"))
    }

    @Test
    fun `put raw`() {
        every { service.updateRaw(ConfigType.WORLD, any()) } returns RawConfigView(ConfigType.WORLD, "/tmp/x.conf", "RealmID = 2")
        mockMvc.perform(
            put("/api/config/world/raw")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"content":"RealmID = 2"}"""),
        ).andExpect(status().isOk)
    }

    @Test
    fun `list presets`() {
        every { service.presets(ConfigType.WORLD) } returns ConfigPresets.worldPresets
        mockMvc.perform(get("/api/config/world/presets"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value("blizzlike"))
    }

    @Test
    fun `apply preset`() {
        every { service.applyPreset(ConfigType.WORLD, "blizzlike") } returns doc
        mockMvc.perform(post("/api/config/world/presets/blizzlike/apply"))
            .andExpect(status().isOk)
    }

    @Test
    fun `invalid config type returns 400`() {
        mockMvc.perform(get("/api/config/invalid"))
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `service path is exposed in document`() {
        every { service.getDocument(ConfigType.AUTH) } returns doc.copy(type = ConfigType.AUTH, path = Path.of("/etc/auth.conf").toString())
        mockMvc.perform(get("/api/config/auth"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.path").value("/etc/auth.conf"))
    }
}

package com.wowsm.npcs

import com.wowsm.common.GlobalExceptionHandler
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class NpcControllerTest {
    private lateinit var mockMvc: MockMvc
    private val service = mockk<NpcService>()

    private val npc = NpcDto(
        entry = 1, name = "Ragnaros", minLevel = 63, maxLevel = 63, faction = 1081,
        rank = 3, healthModifier = 330.0, damageModifier = 13.0, experienceModifier = 1.0,
        npcFlag = 0, aiName = "SmartAI", scriptName = "boss_ragnaros",
    )

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(NpcController(service))
            .setControllerAdvice(GlobalExceptionHandler())
            .build()
    }

    @Test
    fun `list npcs`() {
        every { service.list("rag") } returns listOf(npc)
        mockMvc.perform(get("/api/npcs").param("search", "rag"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("Ragnaros"))
    }

    @Test
    fun `get npc`() {
        every { service.get(1) } returns npc
        mockMvc.perform(get("/api/npcs/1")).andExpect(status().isOk)
    }

    @Test
    fun `update npc`() {
        every { service.update(1, any()) } returns npc
        mockMvc.perform(
            put("/api/npcs/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"minLevel":63,"maxLevel":63}"""),
        ).andExpect(status().isOk)
    }

    @Test
    fun `update npc with invalid body returns 400`() {
        mockMvc.perform(
            put("/api/npcs/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"minLevel":0}"""),
        ).andExpect(status().isBadRequest)
    }
}

package com.wowsm.rules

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

class RulesControllerTest {
    private lateinit var mockMvc: MockMvc
    private val service = mockk<RulesService>()

    private val rules = ServerRules(
        title = "Regras",
        intro = "Intro",
        version = "1.0",
        rules = listOf(RuleItem("Respeito", "Seja legal")),
        requireAcceptance = true,
        updatedAt = "2026-01-01",
    )

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(RulesController(service))
            .setControllerAdvice(GlobalExceptionHandler())
            .build()
    }

    @Test
    fun `get rules`() {
        every { service.get() } returns rules
        mockMvc.perform(get("/api/rules"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("Regras"))
    }

    @Test
    fun `save rules`() {
        every { service.save(any()) } returns rules.copy(version = "1.1")
        mockMvc.perform(
            put("/api/rules")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"Regras","intro":"Intro","version":"1.0","rules":[{"title":"A","text":"B"}],"requireAcceptance":true,"updatedAt":""}"""),
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$.version").value("1.1"))
    }

    @Test
    fun `save rules with invalid body returns 400`() {
        mockMvc.perform(
            put("/api/rules")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"","intro":"","version":"1.0","rules":[],"requireAcceptance":true,"updatedAt":""}"""),
        ).andExpect(status().isBadRequest)
    }
}

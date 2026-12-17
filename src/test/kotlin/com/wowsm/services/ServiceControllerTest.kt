package com.wowsm.services

import com.wowsm.common.GlobalExceptionHandler
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class ServiceControllerTest {
    private lateinit var mockMvc: MockMvc
    private val dockerService = mockk<DockerService>()

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(ServiceController(dockerService))
            .setControllerAdvice(GlobalExceptionHandler())
            .build()
    }

    @Test
    fun `list services`() {
        every { dockerService.listServices() } returns listOf(ServiceStatus("ac-worldserver", "running", "Up"))
        mockMvc.perform(get("/api/services"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].state").value("running"))
    }
}

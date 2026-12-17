package com.wowsm.auth

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class AuthControllerTest {
    private val service = mockk<AuthService>()
    private val controller = AuthController(service)

    @Test
    fun `me returns principal username`() {
        assertEquals("admin", controller.me("admin").username)
    }

    @Test
    fun `me without principal returns unknown`() {
        assertEquals("unknown", controller.me(null).username)
    }

    @Test
    fun `login delegates to service`() {
        every { service.login(any()) } returns LoginResponse("token", "admin")
        val response = controller.login(LoginRequest("admin", "secret"))
        assertEquals("token", response.token)
    }
}

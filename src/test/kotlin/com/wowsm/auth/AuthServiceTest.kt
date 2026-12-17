package com.wowsm.auth

import com.wowsm.common.ApiException
import com.wowsm.config.AppProperties
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class AuthServiceTest {
    private val jwtService = mockk<JwtService>()
    private val props = AppProperties(
        security = AppProperties.Security(adminUsername = "admin", adminPassword = "secret"),
    )
    private val service = AuthService(props, jwtService)

    @Test
    fun `login success returns token`() {
        every { jwtService.generate("admin") } returns "jwt-token"
        val response = service.login(LoginRequest("admin", "secret"))
        assertEquals("jwt-token", response.token)
        assertEquals("admin", response.username)
    }

    @Test
    fun `login wrong password throws 401`() {
        val ex = assertThrows(ApiException::class.java) { service.login(LoginRequest("admin", "nope")) }
        assertEquals(401, ex.status.value())
    }

    @Test
    fun `login wrong username throws 401`() {
        val ex = assertThrows(ApiException::class.java) { service.login(LoginRequest("root", "secret")) }
        assertEquals(401, ex.status.value())
    }

    @Test
    fun `login with different length username throws 401`() {
        assertThrows(ApiException::class.java) { service.login(LoginRequest("administrator", "secret")) }
    }
}

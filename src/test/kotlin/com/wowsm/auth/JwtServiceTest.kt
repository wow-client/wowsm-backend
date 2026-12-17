package com.wowsm.auth

import com.wowsm.config.AppProperties
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class JwtServiceTest {
    private val props = AppProperties(
        security = AppProperties.Security(jwtSecret = "0123456789-0123456789-0123456789-x", jwtExpirationSeconds = 60),
    )
    private val service = JwtService(props)

    @Test
    fun `generate and parse roundtrip`() {
        val token = service.generate("admin")
        val claims = service.parse(token)
        assertNotNull(claims)
        assertEquals("admin", claims!!.subject)
        assertEquals("ADMIN", claims["role"])
    }

    @Test
    fun `invalid token returns null`() {
        assertNull(service.parse("not-a-jwt"))
    }

    @Test
    fun `token signed with another secret returns null`() {
        val other = JwtService(AppProperties(security = AppProperties.Security(jwtSecret = "another-secret-another-secret-123456")))
        val token = other.generate("admin")
        assertNull(service.parse(token))
    }

    @Test
    fun `short secret is rejected`() {
        val bad = JwtService(AppProperties(security = AppProperties.Security(jwtSecret = "short")))
        assertThrows(IllegalArgumentException::class.java) { bad.generate("admin") }
    }
}

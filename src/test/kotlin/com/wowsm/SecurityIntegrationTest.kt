package com.wowsm

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.nio.file.Files

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {
    @Autowired
    lateinit var mockMvc: MockMvc

    @Test
    fun `health liveness is public`() {
        mockMvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk)
    }

    @Test
    fun `login with valid credentials returns token`() {
        mockMvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"username":"admin","password":"secret"}"""),
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$.token").isNotEmpty)
            .andExpect(jsonPath("$.username").value("admin"))
    }

    @Test
    fun `login with invalid credentials returns 401`() {
        mockMvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"username":"admin","password":"wrong"}"""),
        ).andExpect(status().isUnauthorized)
    }

    @Test
    fun `protected endpoint without token is denied`() {
        mockMvc.perform(get("/api/config/world")).andExpect(status().isForbidden)
    }

    @Test
    fun `non bearer authorization header is ignored`() {
        mockMvc.perform(get("/api/config/world").header("Authorization", "Basic abc"))
            .andExpect(status().isForbidden)
    }

    @Test
    fun `protected endpoint with malformed token returns 401`() {
        mockMvc.perform(get("/api/config/world").header("Authorization", "Bearer garbage"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `protected endpoint with valid token works`() {
        val body = mockMvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"username":"admin","password":"secret"}"""),
        ).andReturn().response.contentAsString
        val token = Regex("\"token\":\"([^\"]+)\"").find(body)!!.groupValues[1]

        mockMvc.perform(get("/api/config/world").header("Authorization", "Bearer $token"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.type").value("WORLD"))
    }

    @Test
    fun `token without role claim defaults to admin`() {
        val key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(SECRET.toByteArray())
        val token = io.jsonwebtoken.Jwts.builder()
            .subject("admin")
            .issuedAt(java.util.Date())
            .expiration(java.util.Date(System.currentTimeMillis() + 60_000))
            .signWith(key)
            .compact()

        mockMvc.perform(get("/api/config/world").header("Authorization", "Bearer $token"))
            .andExpect(status().isOk)
    }

    @Test
    fun `me endpoint returns current user`() {
        val body = mockMvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"username":"admin","password":"secret"}"""),
        ).andReturn().response.contentAsString
        val token = Regex("\"token\":\"([^\"]+)\"").find(body)!!.groupValues[1]

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer $token"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.username").value("admin"))
    }

    @Test
    fun `rules are public`() {
        mockMvc.perform(get("/api/rules")).andExpect(status().isOk)
    }

    @Test
    fun `cors preflight is allowed`() {
        mockMvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options("/api/config/world")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET"),
        ).andExpect(status().isOk)
    }

    companion object {
        private const val SECRET = "integration-secret-integration-secret-1234"
        private val tmpDir = Files.createTempDirectory("wowsm-sec")
        private val worldConf = tmpDir.resolve("worldserver.conf").also {
            Files.writeString(it, "RealmID = 1\nWorldServerPort = 8085\n")
        }
        private val authConf = tmpDir.resolve("authserver.conf").also {
            Files.writeString(it, "RealmServerPort = 3724\n")
        }

        @JvmStatic
        @DynamicPropertySource
        fun props(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url") { "jdbc:h2:mem:security;MODE=MySQL;DB_CLOSE_DELAY=-1" }
            registry.add("spring.datasource.username") { "sa" }
            registry.add("spring.datasource.password") { "" }
            registry.add("wowsm.acore.worldserver-conf-path") { worldConf.toString() }
            registry.add("wowsm.acore.authserver-conf-path") { authConf.toString() }
            registry.add("wowsm.acore.world-db-url") { "jdbc:h2:mem:security-world;MODE=MySQL;DB_CLOSE_DELAY=-1" }
            registry.add("wowsm.acore.world-db-user") { "sa" }
            registry.add("wowsm.acore.world-db-password") { "" }
            registry.add("wowsm.security.jwt-secret") { SECRET }
            registry.add("wowsm.security.admin-username") { "admin" }
            registry.add("wowsm.security.admin-password") { "secret" }
            registry.add("wowsm.data-path") { tmpDir.resolve("data").toString() }
        }
    }
}

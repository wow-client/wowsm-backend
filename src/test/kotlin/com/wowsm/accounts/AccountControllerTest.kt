package com.wowsm.accounts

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

class AccountControllerTest {
    private lateinit var mockMvc: MockMvc
    private val service = mockk<AccountService>()

    private val account = AccountDto(
        id = 1, username = "PLAYER", email = "p@test.com", joindate = "now",
        lastIp = "127.0.0.1", locked = false, expansion = 2, gmLevel = 0,
    )

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(AccountController(service))
            .setControllerAdvice(GlobalExceptionHandler())
            .build()
    }

    @Test
    fun `list accounts with search`() {
        every { service.list("player") } returns listOf(account)
        mockMvc.perform(get("/api/accounts").param("search", "player"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].username").value("PLAYER"))
    }

    @Test
    fun `get account`() {
        every { service.get(1) } returns account
        mockMvc.perform(get("/api/accounts/1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(1))
    }

    @Test
    fun `create account`() {
        every { service.create(any()) } returns account
        mockMvc.perform(
            post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"username":"player","password":"pass123","gmLevel":1,"realmId":-1,"expansion":2}"""),
        ).andExpect(status().isOk)
        verify { service.create(any()) }
    }

    @Test
    fun `create account with invalid body returns 400`() {
        mockMvc.perform(
            post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"username":"","password":"x","gmLevel":0,"realmId":-1,"expansion":2}"""),
        ).andExpect(status().isBadRequest)
    }

    @Test
    fun `change password`() {
        every { service.changePassword(1, "newpass") } returns Unit
        every { service.get(1) } returns account
        mockMvc.perform(
            put("/api/accounts/1/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"password":"newpass"}"""),
        ).andExpect(status().isOk)
    }

    @Test
    fun `set gm level`() {
        every { service.setGmLevel(1, 2, -1) } returns Unit
        every { service.get(1) } returns account.copy(gmLevel = 2)
        mockMvc.perform(
            put("/api/accounts/1/gm-level")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"gmLevel":2,"realmId":-1}"""),
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$.gmLevel").value(2))
    }

    @Test
    fun `ban and unban`() {
        every { service.ban(1, any(), any(), any()) } returns Unit
        every { service.unban(1) } returns Unit
        every { service.get(1) } returns account
        mockMvc.perform(
            post("/api/accounts/1/ban")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"reason":"cheat","durationHours":1,"bannedBy":"admin"}"""),
        ).andExpect(status().isOk)
        mockMvc.perform(post("/api/accounts/1/unban")).andExpect(status().isOk)
    }
}

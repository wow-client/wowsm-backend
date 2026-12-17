package com.wowsm.auth

import jakarta.validation.constraints.NotBlank

data class LoginRequest(
    @field:NotBlank val username: String = "",
    @field:NotBlank val password: String = "",
)

data class LoginResponse(
    val token: String,
    val username: String,
)

data class MeResponse(
    val username: String,
    val role: String = "ADMIN",
)

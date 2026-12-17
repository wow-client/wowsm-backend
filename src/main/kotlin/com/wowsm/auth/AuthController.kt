package com.wowsm.auth

import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val service: AuthService,
) {
    @PostMapping("/login")
    fun login(@RequestBody @Valid request: LoginRequest): LoginResponse = service.login(request)

    @GetMapping("/me")
    fun me(@AuthenticationPrincipal username: String?): MeResponse =
        MeResponse(username = username ?: "unknown")
}

package com.wowsm.auth

import com.wowsm.common.ApiException
import com.wowsm.config.AppProperties
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val props: AppProperties,
    private val jwtService: JwtService,
) {
    fun login(request: LoginRequest): LoginResponse {
        val ok = constantTimeEquals(request.username, props.security.adminUsername) &&
            constantTimeEquals(request.password, props.security.adminPassword)
        if (!ok) throw ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password")
        return LoginResponse(jwtService.generate(request.username), request.username)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].code xor b[i].code)
        return diff == 0
    }
}

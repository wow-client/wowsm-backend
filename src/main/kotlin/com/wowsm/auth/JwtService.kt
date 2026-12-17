package com.wowsm.auth

import com.wowsm.config.AppProperties
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Date

@Service
class JwtService(
    private val props: AppProperties,
) {
    private val key by lazy {
        val secret = props.security.jwtSecret
        val bytes = secret.toByteArray(StandardCharsets.UTF_8)
        require(bytes.size >= 32) { "JWT_SECRET must be at least 32 bytes" }
        Keys.hmacShaKeyFor(bytes)
    }

    fun generate(username: String): String {
        val now = Instant.now()
        val exp = now.plusSeconds(props.security.jwtExpirationSeconds)
        return Jwts.builder()
            .subject(username)
            .issuedAt(Date.from(now))
            .expiration(Date.from(exp))
            .claim("role", "ADMIN")
            .signWith(key)
            .compact()
    }

    fun parse(token: String): Claims? = try {
        Jwts.parser().verifyWith(key).build().parseSignedClaims(token).payload
    } catch (_: Exception) {
        null
    }
}

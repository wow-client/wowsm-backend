package com.wowsm.accounts

import java.security.MessageDigest
import java.security.SecureRandom
import java.math.BigInteger

/**
 * SRP6 registration compatible with AzerothCore / TrinityCore (WoW 3.3.5a).
 * v = g ^ H(s | H(u | ":" | p)) mod N
 */
object Srp6 {
    private val N = BigInteger("894B645E89E1535BBDAD5B8B290650530801B18EBFBF5E8FAB3C82872A3E9BB7", 16)
    private val g = BigInteger.valueOf(7)
    private val random = SecureRandom()

    fun normalize(text: String): String = text.uppercase()

    fun generateSaltAndVerifier(username: String, password: String): Pair<ByteArray, ByteArray> {
        val salt = ByteArray(32).also { random.nextBytes(it) }
        return salt to calculateVerifier(username, password, salt)
    }

    fun calculateVerifier(username: String, password: String, salt: ByteArray): ByteArray {
        val u = normalize(username).toByteArray(Charsets.UTF_8)
        val p = normalize(password).toByteArray(Charsets.UTF_8)
        val inner = sha1(u + ":".toByteArray() + p)
        val outer = sha1(salt + inner)
        return toFixed32(g.modPow(BigInteger(1, outer), N).toByteArray())
    }

    fun toFixed32(bytes: ByteArray, size: Int = 32): ByteArray = when {
        bytes.size == size -> bytes
        bytes.size > size -> bytes.copyOfRange(bytes.size - size, bytes.size)
        else -> ByteArray(size - bytes.size) + bytes
    }

    private fun sha1(input: ByteArray): ByteArray = MessageDigest.getInstance("SHA-1").digest(input)
}

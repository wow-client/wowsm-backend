package com.wowsm.accounts

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class Srp6Test {
    @Test
    fun `verifier is 32 bytes and deterministic for same salt`() {
        val salt = ByteArray(32) { it.toByte() }
        val v1 = Srp6.calculateVerifier("PLAYER", "PASS", salt)
        val v2 = Srp6.calculateVerifier("player", "pass", salt)
        assertEquals(32, v1.size)
        assertArrayEquals(v1, v2)
    }

    @Test
    fun `generated salt and verifier are not empty`() {
        val (salt, verifier) = Srp6.generateSaltAndVerifier("user", "pass")
        assertEquals(32, salt.size)
        assertEquals(32, verifier.size)
    }

    @Test
    fun `toFixed32 pads short input`() {
        val result = Srp6.toFixed32(byteArrayOf(1, 2, 3))
        assertEquals(32, result.size)
        assertEquals(0, result[0].toInt())
        assertEquals(1, result[29].toInt())
        assertEquals(3, result[31].toInt())
    }

    @Test
    fun `toFixed32 keeps exact input`() {
        val input = ByteArray(32) { (it + 1).toByte() }
        assertArrayEquals(input, Srp6.toFixed32(input))
    }

    @Test
    fun `toFixed32 truncates leading bytes when longer`() {
        val input = ByteArray(34) { (it + 1).toByte() }
        val result = Srp6.toFixed32(input)
        assertEquals(32, result.size)
        assertArrayEquals(input.copyOfRange(2, 34), result)
    }
}

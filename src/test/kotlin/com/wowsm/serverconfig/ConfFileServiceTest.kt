package com.wowsm.serverconfig

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class ConfFileServiceTest {
    private val service = ConfFileService()

    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `parse values ignores comments and reads active keys`() {
        val content = """
            # comment
            Rate.XP.Kill = 1
            # Rate.Drop.Money = 2
            WorldServerPort = 8085
        """.trimIndent()
        val values = service.parseValues(content)
        assertEquals("1", values["Rate.XP.Kill"])
        assertEquals("8085", values["WorldServerPort"])
        assertFalse(values.containsKey("Rate.Drop.Money"))
    }

    @Test
    fun `apply changes preserves comments and unknown lines`() {
        val original = """
            # header
            Rate.XP.Kill = 1   # XP rate
            SomeOtherKey = keep-me
            # Rate.Drop.Money = 2
        """.trimIndent()
        val result = service.applyChanges(original, mapOf("Rate.XP.Kill" to "5"))
        assertTrue(result.contains("# header"))
        assertTrue(result.contains("Rate.XP.Kill = 5"))
        assertFalse(result.contains("Rate.XP.Kill = 1"))
        assertTrue(result.contains("SomeOtherKey = keep-me"))
        assertTrue(result.contains("# Rate.Drop.Money = 2"))
    }

    @Test
    fun `apply changes appends missing keys at end`() {
        val original = "# only comment\nRealmID = 1\n"
        val result = service.applyChanges(original, mapOf("Rate.XP.Kill" to "3"))
        assertTrue(result.contains("RealmID = 1"))
        assertTrue(result.contains("Rate.XP.Kill = 3"))
        assertTrue(result.contains("Added by WOWSM"))
    }

    @Test
    fun `write atomically creates backup and updates content`() {
        val path = tempDir.resolve("worldserver.conf")
        Files.writeString(path, "RealmID = 1\n")
        service.writeAtomically(path, "RealmID = 2\n", makeBackup = true)
        assertEquals("RealmID = 2\n", Files.readString(path))
        assertTrue(Files.exists(tempDir.resolve("worldserver.conf.bak")))
        assertEquals("RealmID = 1\n", Files.readString(tempDir.resolve("worldserver.conf.bak")))
    }

    @Test
    fun `apply changes with empty map returns original`() {
        val original = "Key = value\n"
        assertEquals(original, service.applyChanges(original, emptyMap()))
    }
}

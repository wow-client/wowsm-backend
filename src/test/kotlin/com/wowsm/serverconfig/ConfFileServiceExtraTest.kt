package com.wowsm.serverconfig

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class ConfFileServiceExtraTest {
    private val service = ConfFileService()

    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `parse values handles spacing, bad lines and duplicates`() {
        val content = """
            # comment
            KeyA=1
            KeyA = 2
            no equals here
            KeyB =   value with spaces
            KeyC =
        """.trimIndent()
        val values = service.parseValues(content)
        assertEquals("2", values["KeyA"])
        assertEquals("value with spaces", values["KeyB"])
        assertEquals("", values["KeyC"])
        assertEquals(3, values.size)
    }

    @Test
    fun `apply changes on file without trailing newline keeps no trailing newline`() {
        val original = "KeyA = 1"
        val result = service.applyChanges(original, mapOf("KeyA" to "2"))
        assertEquals("KeyA = 2", result)
    }

    @Test
    fun `apply changes with trailing newline preserves it`() {
        val original = "KeyA = 1\n"
        val result = service.applyChanges(original, mapOf("KeyA" to "2"))
        assertEquals("KeyA = 2\n", result)
    }

    @Test
    fun `apply changes appends key that only exists commented`() {
        val original = "# KeyA = 1\nKeyB = 1\n"
        val result = service.applyChanges(original, mapOf("KeyA" to "5"))
        assertTrue(result.contains("# KeyA = 1"))
        assertTrue(result.lines().any { it == "KeyA = 5" })
    }

    @Test
    fun `write without backup does not create bak`() {
        val path = tempDir.resolve("authserver.conf")
        Files.writeString(path, "A = 1\n")
        service.writeAtomically(path, "A = 2\n", makeBackup = false)
        assertEquals("A = 2\n", Files.readString(path))
        assertFalse(Files.exists(tempDir.resolve("authserver.conf.bak")))
    }

    @Test
    fun `read and ensureExists reject missing file`() {
        assertThrows(IllegalArgumentException::class.java) {
            service.read(tempDir.resolve("missing.conf"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            service.ensureExists(tempDir)
        }
    }
}

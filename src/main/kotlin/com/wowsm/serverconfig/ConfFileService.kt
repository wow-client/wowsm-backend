package com.wowsm.serverconfig

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Component
class ConfFileService {
    private val log = LoggerFactory.getLogger(javaClass)
    private val keyRegex = Regex("^\\s*([A-Za-z0-9_.]+)\\s*=\\s*(.*)\\s*$")

    fun read(path: Path): String {
        ensureExists(path)
        return Files.readString(path, StandardCharsets.UTF_8)
    }

    fun parseValues(content: String): Map<String, String> {
        val result = linkedMapOf<String, String>()
        content.lineSequence().forEach { line ->
            val trimmed = line.trimStart()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) return@forEach
            val m = keyRegex.matchEntire(line) ?: return@forEach
            val key = m.groupValues[1]
            val value = m.groupValues[2]
            // keep last occurrence
            result[key] = value
        }
        return result
    }

    /**
     * Apply changes while preserving comments and unknown lines.
     * - Replaces the value on existing active key lines.
     * - Appends missing keys at the end (with a header).
     * Returns the new content.
     */
    fun applyChanges(original: String, changes: Map<String, String>): String {
        if (changes.isEmpty()) return original
        val remaining = changes.toMutableMap()
        val lines = original.split("\n").toMutableList()
        // handle files without trailing newline consistently
        val hadTrailingNewline = original.endsWith("\n")

        for (i in lines.indices) {
            val line = lines[i]
            val trimmed = line.trimStart()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue
            val m = keyRegex.matchEntire(line) ?: continue
            val key = m.groupValues[1]
            val newValue = remaining.remove(key) ?: continue
            lines[i] = "$key = $newValue"
        }

        if (remaining.isNotEmpty()) {
            // remove trailing empty line before appending to keep it tidy
            while (lines.isNotEmpty() && lines.last().isEmpty()) lines.removeAt(lines.size - 1)
            lines.add("")
            lines.add("# --- Added by WOWSM ${LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)} ---")
            for ((k, v) in remaining) {
                lines.add("$k = $v")
            }
        }

        var result = lines.joinToString("\n")
        if (hadTrailingNewline && !result.endsWith("\n")) result += "\n"
        return result
    }

    fun writeAtomically(path: Path, content: String, makeBackup: Boolean = true) {
        ensureExists(path)
        val parent = path.parent ?: throw IllegalArgumentException("Config path has no parent: $path")
        Files.createDirectories(parent)

        if (makeBackup) {
            val backup = path.resolveSibling(path.fileName.toString() + ".bak")
            try {
                Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING)
            } catch (e: Exception) {
                log.warn("Could not create backup for {}: {}", path, e.message)
            }
        }

        val tmp = Files.createTempFile(parent, path.fileName.toString(), ".tmp")
        try {
            Files.writeString(tmp, content, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING)
            try {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            } catch (_: Exception) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            try { if (Files.exists(tmp)) Files.delete(tmp) } catch (_: Exception) {}
        }
        log.info("Config written: {}", path)
    }

    fun ensureExists(path: Path) {
        if (!Files.exists(path)) {
            throw IllegalArgumentException("Config file not found: $path")
        }
        if (!Files.isRegularFile(path)) {
            throw IllegalArgumentException("Config path is not a file: $path")
        }
    }
}

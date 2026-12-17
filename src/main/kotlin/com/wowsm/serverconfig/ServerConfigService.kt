package com.wowsm.serverconfig

import com.wowsm.common.ApiException
import com.wowsm.config.AppProperties
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.nio.file.Path

@Service
class ServerConfigService(
    private val props: AppProperties,
    private val catalog: ConfigCatalog,
    private val confFileService: ConfFileService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun getDocument(type: ConfigType): ConfigDocumentView {
        val path = pathFor(type)
        val content = confFileService.read(path)
        val values = confFileService.parseValues(content)
        val entries = catalog.keysFor(type).map { def ->
            ConfigEntryView(
                key = def.key,
                label = def.label,
                description = def.description,
                type = def.type,
                category = def.category,
                value = values[def.key] ?: def.defaultValue,
                defaultValue = def.defaultValue,
                min = def.min,
                max = def.max,
                options = def.options,
            )
        }
        return ConfigDocumentView(
            type = type,
            path = path.toString(),
            categories = catalog.categoriesFor(type),
            entries = entries,
        )
    }

    fun getRaw(type: ConfigType): RawConfigView {
        val path = pathFor(type)
        return RawConfigView(type = type, path = path.toString(), content = confFileService.read(path))
    }

    fun applyPatch(type: ConfigType, request: ConfigPatchRequest): ConfigDocumentView {
        if (request.changes.isEmpty()) return getDocument(type)
        val defs = catalog.keysFor(type).associateBy { it.key }
        val normalized = linkedMapOf<String, String>()

        for (change in request.changes) {
            val def = defs[change.key] ?: throw ApiException(HttpStatus.BAD_REQUEST, "Unknown config key: ${change.key}")
            normalized[def.key] = normalizeAndValidate(def, change.value)
        }

        val path = pathFor(type)
        val original = confFileService.read(path)
        val updated = confFileService.applyChanges(original, normalized)
        confFileService.writeAtomically(path, updated, makeBackup = true)
        log.info("Applied {} config changes to {} ({})", normalized.size, type, path)
        return getDocument(type)
    }

    fun updateRaw(type: ConfigType, request: RawConfigUpdateRequest): RawConfigView {
        val content = request.content
        if (content.isBlank()) throw ApiException(HttpStatus.BAD_REQUEST, "Config content cannot be empty")
        // basic sanity: must contain at least one key assignment
        val hasAssignment = content.lineSequence().any { it.contains("=") && !it.trimStart().startsWith("#") }
        if (!hasAssignment) throw ApiException(HttpStatus.BAD_REQUEST, "Config content does not look like a .conf file")
        val path = pathFor(type)
        confFileService.writeAtomically(path, content, makeBackup = true)
        log.info("Raw config replaced for {} ({})", type, path)
        return getRaw(type)
    }

    fun presets(type: ConfigType): List<ConfigPreset> = ConfigPresets.presetsFor(type)

    fun applyPreset(type: ConfigType, presetId: String): ConfigDocumentView {
        val preset = presets(type).find { it.id == presetId }
            ?: throw ApiException(HttpStatus.NOT_FOUND, "Preset not found: $presetId")
        return applyPatch(type, ConfigPatchRequest(preset.changes))
    }

    fun pathFor(type: ConfigType): Path {
        val raw = when (type) {
            ConfigType.WORLD -> props.acore.worldserverConfPath
            ConfigType.AUTH -> props.acore.authserverConfPath
        }
        if (raw.isBlank()) throw ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Config path not configured for $type")
        return Path.of(raw)
    }

    fun normalizeAndValidate(def: ConfigKeyDef, value: String): String {
        val v = value.trim()
        return when (def.type) {
            ConfigValueType.BOOL -> {
                when (v.lowercase()) {
                    "1", "true", "yes", "on" -> "1"
                    "0", "false", "no", "off" -> "0"
                    else -> throw ApiException(HttpStatus.BAD_REQUEST, "${def.key} must be boolean (0/1)")
                }
            }
            ConfigValueType.INT -> {
                val n = v.toLongOrNull() ?: throw ApiException(HttpStatus.BAD_REQUEST, "${def.key} must be an integer")
                def.min?.let { if (n < it.toLong()) throw ApiException(HttpStatus.BAD_REQUEST, "${def.key} must be >= ${it.toLong()}") }
                def.max?.let { if (n > it.toLong()) throw ApiException(HttpStatus.BAD_REQUEST, "${def.key} must be <= ${it.toLong()}") }
                n.toString()
            }
            ConfigValueType.FLOAT -> {
                val n = v.toDoubleOrNull() ?: throw ApiException(HttpStatus.BAD_REQUEST, "${def.key} must be a number")
                def.min?.let { if (n < it) throw ApiException(HttpStatus.BAD_REQUEST, "${def.key} must be >= $it") }
                def.max?.let { if (n > it) throw ApiException(HttpStatus.BAD_REQUEST, "${def.key} must be <= $it") }
                // preserve plain representation
                if (n % 1.0 == 0.0) n.toLong().toString() else n.toString()
            }
            ConfigValueType.STRING -> {
                if (v.contains("\n") || v.contains("\r")) throw ApiException(HttpStatus.BAD_REQUEST, "${def.key} must be single-line")
                v
            }
        }
    }
}

package com.wowsm.serverconfig

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/config")
class ConfigController(
    private val service: ServerConfigService,
) {
    @GetMapping("/{type}")
    fun getConfig(@PathVariable type: String): ConfigDocumentView =
        service.getDocument(parseType(type))

    @PutMapping("/{type}")
    fun patchConfig(
        @PathVariable type: String,
        @RequestBody @Valid request: ConfigPatchRequest,
    ): ConfigDocumentView = service.applyPatch(parseType(type), request)

    @GetMapping("/{type}/raw")
    fun getRaw(@PathVariable type: String): RawConfigView =
        service.getRaw(parseType(type))

    @PutMapping("/{type}/raw")
    fun putRaw(
        @PathVariable type: String,
        @RequestBody @Valid request: RawConfigUpdateRequest,
    ): RawConfigView = service.updateRaw(parseType(type), request)

    @GetMapping("/{type}/presets")
    fun presets(@PathVariable type: String): List<ConfigPreset> =
        service.presets(parseType(type))

    @PostMapping("/{type}/presets/{presetId}/apply")
    fun applyPreset(
        @PathVariable type: String,
        @PathVariable presetId: String,
    ): ConfigDocumentView = service.applyPreset(parseType(type), presetId)

    private fun parseType(type: String): ConfigType = runCatching {
        ConfigType.valueOf(type.trim().uppercase())
    }.getOrElse {
        throw IllegalArgumentException("Invalid config type: $type (use world or auth)")
    }
}

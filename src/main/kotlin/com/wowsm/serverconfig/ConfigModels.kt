package com.wowsm.serverconfig

enum class ConfigType { WORLD, AUTH }

enum class ConfigValueType { STRING, INT, FLOAT, BOOL }

data class ConfigKeyDef(
    val key: String,
    val label: String,
    val description: String,
    val type: ConfigValueType,
    val category: String,
    val defaultValue: String? = null,
    val min: Double? = null,
    val max: Double? = null,
    val options: List<String> = emptyList(),
)

data class ConfigCategory(
    val id: String,
    val name: String,
    val description: String = "",
)

data class ConfigEntryView(
    val key: String,
    val label: String,
    val description: String,
    val type: ConfigValueType,
    val category: String,
    val value: String?,
    val defaultValue: String?,
    val min: Double? = null,
    val max: Double? = null,
    val options: List<String> = emptyList(),
)

data class ConfigDocumentView(
    val type: ConfigType,
    val path: String,
    val categories: List<ConfigCategory>,
    val entries: List<ConfigEntryView>,
)

data class ConfigChange(
    val key: String,
    val value: String,
)

data class ConfigPatchRequest(
    val changes: List<ConfigChange> = emptyList(),
)

data class RawConfigView(
    val type: ConfigType,
    val path: String,
    val content: String,
)

data class RawConfigUpdateRequest(
    val content: String,
)

data class ConfigPreset(
    val id: String,
    val name: String,
    val description: String,
    val changes: List<ConfigChange>,
)

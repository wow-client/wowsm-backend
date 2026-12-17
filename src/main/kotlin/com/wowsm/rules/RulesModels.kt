package com.wowsm.rules

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RuleItem(
    @field:NotBlank val title: String = "",
    @field:NotBlank val text: String = "",
)

data class ServerRules(
    @field:NotBlank val title: String = "Regras do Servidor",
    val intro: String = "",
    val version: String = "1.0",
    @field:Valid @field:Size(max = 100) val rules: List<RuleItem> = emptyList(),
    val requireAcceptance: Boolean = true,
    val updatedAt: String = "",
)

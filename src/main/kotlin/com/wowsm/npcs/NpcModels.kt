package com.wowsm.npcs

import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min

data class NpcDto(
    val entry: Int,
    val name: String,
    val subname: String? = null,
    val minLevel: Int,
    val maxLevel: Int,
    val faction: Int,
    val rank: Int,
    val healthModifier: Double,
    val damageModifier: Double,
    val experienceModifier: Double,
    val npcFlag: Long,
    val aiName: String?,
    val scriptName: String?,
)

data class NpcUpdateRequest(
    @field:Min(1) @field:Max(255) val minLevel: Int? = null,
    @field:Min(1) @field:Max(255) val maxLevel: Int? = null,
    @field:Min(-5000) @field:Max(5000) val faction: Int? = null,
    @field:Min(0) @field:Max(255) val rank: Int? = null,
    @field:DecimalMin("0.0") @field:DecimalMax("100000.0") val healthModifier: Double? = null,
    @field:DecimalMin("0.0") @field:DecimalMax("100000.0") val damageModifier: Double? = null,
    @field:DecimalMin("0.0") @field:DecimalMax("100000.0") val experienceModifier: Double? = null,
    @field:Min(0) val npcFlag: Long? = null,
    val aiName: String? = null,
    val scriptName: String? = null,
)

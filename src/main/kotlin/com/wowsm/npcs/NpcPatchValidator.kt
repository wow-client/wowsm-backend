package com.wowsm.npcs

import com.wowsm.common.ApiException
import org.springframework.http.HttpStatus

/**
 * Whitelist of NPC fields the panel is allowed to change.
 * Prevents accidental writes to unrelated columns of creature_template.
 */
object NpcPatchValidator {
    data class Column(val name: String, val value: String)

    fun toSqlAssignments(request: NpcUpdateRequest): List<Column> {
        val result = mutableListOf<Column>()
        request.minLevel?.let { result.add(Column("minlevel", it.toString())) }
        request.maxLevel?.let { result.add(Column("maxlevel", it.toString())) }
        request.faction?.let { result.add(Column("faction", it.toString())) }
        request.rank?.let { result.add(Column("`rank`", it.toString())) }
        request.healthModifier?.let { result.add(Column("HealthModifier", it.toString())) }
        request.damageModifier?.let { result.add(Column("DamageModifier", it.toString())) }
        request.experienceModifier?.let { result.add(Column("ExperienceModifier", it.toString())) }
        request.npcFlag?.let { result.add(Column("npcflag", it.toString())) }
        request.aiName?.let {
            if (it.length > 64) throw ApiException(HttpStatus.BAD_REQUEST, "aiName must be <= 64 chars")
            result.add(Column("AIName", it))
        }
        request.scriptName?.let {
            if (it.length > 64) throw ApiException(HttpStatus.BAD_REQUEST, "scriptName must be <= 64 chars")
            result.add(Column("ScriptName", it))
        }
        if (result.isEmpty()) throw ApiException(HttpStatus.BAD_REQUEST, "No fields to update")
        return result
    }
}

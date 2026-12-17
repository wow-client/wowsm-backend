package com.wowsm.npcs

import com.wowsm.common.ApiException
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Service
import java.sql.ResultSet

@Service
class NpcService(
    @Qualifier("worldJdbcTemplate") private val jdbc: NamedParameterJdbcTemplate,
) {
    private val baseSelect = """
        SELECT entry, name, subname, minlevel, maxlevel, faction, `rank`,
               HealthModifier, DamageModifier, ExperienceModifier, npcflag,
               AIName, ScriptName
        FROM creature_template
    """.trimIndent()

    fun list(search: String?): List<NpcDto> {
        val sql = if (search.isNullOrBlank()) {
            "$baseSelect ORDER BY entry LIMIT 200"
        } else {
            "$baseSelect WHERE entry = :entry OR LOWER(name) LIKE LOWER(:search) ORDER BY entry LIMIT 200"
        }
        val params = MapSqlParameterSource()
        if (!search.isNullOrBlank()) {
            params.addValue("search", "%$search%")
            params.addValue("entry", search.toIntOrNull() ?: -1)
        }
        return jdbc.query(sql, params) { rs, _ -> mapNpc(rs) }
    }

    fun get(entry: Int): NpcDto {
        return jdbc.query("$baseSelect WHERE entry = :entry", MapSqlParameterSource("entry", entry)) { rs, _ -> mapNpc(rs) }
            .firstOrNull() ?: throw ApiException(HttpStatus.NOT_FOUND, "NPC not found: $entry")
    }

    fun update(entry: Int, request: NpcUpdateRequest): NpcDto {
        get(entry) // ensure exists
        val assignments = NpcPatchValidator.toSqlAssignments(request)
        val setSql = assignments.joinToString(", ") { "${it.name} = :${it.name.trim('`')}" }
        val params = MapSqlParameterSource("entry", entry)
        assignments.forEach { params.addValue(it.name.trim('`'), it.value) }
        jdbc.update("UPDATE creature_template SET $setSql WHERE entry = :entry", params)
        return get(entry)
    }

    private fun mapNpc(rs: ResultSet): NpcDto = NpcDto(
        entry = rs.getInt("entry"),
        name = rs.getString("name"),
        subname = rs.getString("subname"),
        minLevel = rs.getInt("minlevel"),
        maxLevel = rs.getInt("maxlevel"),
        faction = rs.getInt("faction"),
        rank = rs.getInt("rank"),
        healthModifier = rs.getDouble("HealthModifier"),
        damageModifier = rs.getDouble("DamageModifier"),
        experienceModifier = rs.getDouble("ExperienceModifier"),
        npcFlag = rs.getLong("npcflag"),
        aiName = rs.getString("AIName"),
        scriptName = rs.getString("ScriptName"),
    )
}

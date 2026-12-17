package com.wowsm.npcs

import com.wowsm.common.ApiException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class NpcPatchValidatorTest {
    @Test
    fun `maps whitelisted fields to sql columns`() {
        val request = NpcUpdateRequest(
            minLevel = 10,
            maxLevel = 20,
            faction = 7,
            rank = 1,
            healthModifier = 2.0,
            damageModifier = 3.5,
            experienceModifier = 4.0,
            npcFlag = 128,
            aiName = "SmartAI",
            scriptName = "npc_test",
        )
        val columns = NpcPatchValidator.toSqlAssignments(request).associate { it.name to it.value }
        assertEquals("10", columns["minlevel"])
        assertEquals("20", columns["maxlevel"])
        assertEquals("7", columns["faction"])
        assertEquals("1", columns["`rank`"])
        assertEquals("2.0", columns["HealthModifier"])
        assertEquals("3.5", columns["DamageModifier"])
        assertEquals("4.0", columns["ExperienceModifier"])
        assertEquals("128", columns["npcflag"])
        assertEquals("SmartAI", columns["AIName"])
        assertEquals("npc_test", columns["ScriptName"])
        assertEquals(10, columns.size)
    }

    @Test
    fun `rejects empty patch`() {
        assertThrows(ApiException::class.java) { NpcPatchValidator.toSqlAssignments(NpcUpdateRequest()) }
    }

    @Test
    fun `rejects long script name`() {
        assertThrows(ApiException::class.java) {
            NpcPatchValidator.toSqlAssignments(NpcUpdateRequest(scriptName = "x".repeat(65)))
        }
    }
}

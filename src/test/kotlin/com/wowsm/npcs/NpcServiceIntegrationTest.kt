package com.wowsm.npcs

import com.wowsm.common.ApiException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource

class NpcServiceIntegrationTest {
    private lateinit var service: NpcService

    @BeforeEach
    fun setup() {
        val ds = DriverManagerDataSource()
        ds.setDriverClassName("org.h2.Driver")
        ds.url = "jdbc:h2:mem:world-${System.nanoTime()};MODE=MySQL;DB_CLOSE_DELAY=-1"
        ds.username = "sa"
        ds.password = ""
        val jdbc = NamedParameterJdbcTemplate(ds)
        jdbc.jdbcTemplate.execute(
            """
            CREATE TABLE creature_template (
                entry INT PRIMARY KEY,
                name VARCHAR(100),
                subname VARCHAR(100),
                minlevel INT,
                maxlevel INT,
                faction INT,
                `rank` INT,
                HealthModifier FLOAT,
                DamageModifier FLOAT,
                ExperienceModifier FLOAT,
                npcflag BIGINT,
                AIName VARCHAR(64),
                ScriptName VARCHAR(64)
            );
            INSERT INTO creature_template VALUES (1, 'Ragnaros', 'Fire Lord', 63, 63, 1081, 3, 330.0, 13.0, 1.0, 0, 'SmartAI', 'boss_ragnaros');
            INSERT INTO creature_template VALUES (2, 'Hogger', NULL, 11, 11, 25, 1, 2.0, 2.0, 1.5, 128, '', '');
            """.trimIndent(),
        )
        service = NpcService(jdbc)
    }

    @Test
    fun `list returns npcs ordered by entry`() {
        val all = service.list(null)
        assertEquals(2, all.size)
        assertEquals(1, all[0].entry)
    }

    @Test
    fun `list filters by name and entry`() {
        assertEquals(1, service.list("ragnaros").size)
        assertEquals(1, service.list("1").size)
        assertEquals(0, service.list("nonexistent").size)
    }

    @Test
    fun `get existing and missing npc`() {
        val npc = service.get(1)
        assertEquals("Ragnaros", npc.name)
        assertEquals(330.0, npc.healthModifier)
        val ex = assertThrows(ApiException::class.java) { service.get(999) }
        assertEquals(404, ex.status.value())
    }

    @Test
    fun `update whitelisted fields`() {
        val updated = service.update(
            2,
            NpcUpdateRequest(minLevel = 20, maxLevel = 25, rank = 2, healthModifier = 5.0, aiName = "SmartAI"),
        )
        assertEquals(20, updated.minLevel)
        assertEquals(25, updated.maxLevel)
        assertEquals(2, updated.rank)
        assertEquals(5.0, updated.healthModifier)
        assertEquals("SmartAI", updated.aiName)
    }

    @Test
    fun `update missing npc returns 404`() {
        val ex = assertThrows(ApiException::class.java) { service.update(999, NpcUpdateRequest(minLevel = 5)) }
        assertEquals(404, ex.status.value())
    }
}

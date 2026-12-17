package com.wowsm.serverconfig

import com.wowsm.common.ApiException
import com.wowsm.config.AppProperties
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class ServerConfigServiceTest {
    @TempDir
    lateinit var tempDir: Path

    private lateinit var service: ServerConfigService
    private lateinit var worldPath: Path

    @BeforeEach
    fun setup() {
        worldPath = tempDir.resolve("worldserver.conf")
        Files.writeString(worldPath, "RealmID = 1\nRate.XP.Kill = 1\nRate.Drop.Money = 1\n")
        val props = AppProperties().copy(
            acore = AppProperties.Acore(worldserverConfPath = worldPath.toString())
        )
        service = ServerConfigService(props, ConfigCatalog(), ConfFileService())
    }

    @Test
    fun `get document returns values from file`() {
        val doc = service.getDocument(ConfigType.WORLD)
        val xp = doc.entries.find { it.key == "Rate.XP.Kill" }
        assertNotNull(xp)
        assertEquals("1", xp!!.value)
        assertTrue(doc.categories.isNotEmpty())
    }

    @Test
    fun `apply patch writes validated values`() {
        service.applyPatch(ConfigType.WORLD, ConfigPatchRequest(listOf(
            ConfigChange("Rate.XP.Kill", "2.5"),
            ConfigChange("Rate.Drop.Money", "3"),
        )))
        val content = Files.readString(worldPath)
        assertTrue(content.contains("Rate.XP.Kill = 2.5"))
        assertTrue(content.contains("Rate.Drop.Money = 3"))
    }

    @Test
    fun `apply patch rejects unknown key`() {
        assertThrows(ApiException::class.java) {
            service.applyPatch(ConfigType.WORLD, ConfigPatchRequest(listOf(ConfigChange("Nope.Key", "1"))))
        }
    }

    @Test
    fun `apply patch rejects out of range`() {
        assertThrows(ApiException::class.java) {
            service.applyPatch(ConfigType.WORLD, ConfigPatchRequest(listOf(ConfigChange("RealmID", "999"))))
        }
    }

    @Test
    fun `preset blizzlike resets rates to 1`() {
        service.applyPreset(ConfigType.WORLD, "blizzlike")
        val doc = service.getDocument(ConfigType.WORLD)
        val xp = doc.entries.first { it.key == "Rate.XP.Kill" }
        assertEquals("1", xp.value)
    }
}

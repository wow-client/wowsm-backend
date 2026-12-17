package com.wowsm.serverconfig

import com.wowsm.common.ApiException
import com.wowsm.config.AppProperties
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.http.HttpStatus
import java.nio.file.Files
import java.nio.file.Path

class ServerConfigServiceExtraTest {
    @TempDir
    lateinit var tempDir: Path

    private lateinit var worldPath: Path
    private lateinit var authPath: Path
    private lateinit var service: ServerConfigService

    @BeforeEach
    fun setup() {
        worldPath = tempDir.resolve("worldserver.conf")
        authPath = tempDir.resolve("authserver.conf")
        Files.writeString(worldPath, "RealmID = 1\nRate.XP.Kill = 1\nNetwork.TcpNodelay = 1\n")
        Files.writeString(authPath, "RealmServerPort = 3724\n")
        val props = AppProperties(
            acore = AppProperties.Acore(
                worldserverConfPath = worldPath.toString(),
                authserverConfPath = authPath.toString(),
            ),
        )
        service = ServerConfigService(props, ConfigCatalog(), ConfFileService())
    }

    @Test
    fun `raw read and update`() {
        val raw = service.getRaw(ConfigType.AUTH)
        assertEquals("RealmServerPort = 3724\n", raw.content)

        service.updateRaw(ConfigType.AUTH, RawConfigUpdateRequest("RealmServerPort = 4000\n"))
        assertEquals("RealmServerPort = 4000\n", Files.readString(authPath))
        assertTrue(Files.exists(tempDir.resolve("authserver.conf.bak")))
    }

    @Test
    fun `raw update rejects blank`() {
        val ex = assertThrows(ApiException::class.java) {
            service.updateRaw(ConfigType.AUTH, RawConfigUpdateRequest("   "))
        }
        assertEquals(HttpStatus.BAD_REQUEST, ex.status)
    }

    @Test
    fun `raw update rejects content without assignment`() {
        assertThrows(ApiException::class.java) {
            service.updateRaw(ConfigType.AUTH, RawConfigUpdateRequest("# only comment\n"))
        }
    }

    @Test
    fun `unknown preset returns 404`() {
        val ex = assertThrows(ApiException::class.java) { service.applyPreset(ConfigType.WORLD, "nope") }
        assertEquals(HttpStatus.NOT_FOUND, ex.status)
    }

    @Test
    fun `auth presets are empty and auth document works`() {
        assertTrue(service.presets(ConfigType.AUTH).isEmpty())
        val doc = service.getDocument(ConfigType.AUTH)
        assertEquals(ConfigType.AUTH, doc.type)
        assertEquals("3724", doc.entries.first { it.key == "RealmServerPort" }.value)
    }

    @Test
    fun `empty patch returns current document`() {
        val doc = service.applyPatch(ConfigType.WORLD, ConfigPatchRequest(emptyList()))
        assertEquals(ConfigType.WORLD, doc.type)
    }

    @Test
    fun `bool values are normalized`() {
        val def = catalogBool()
        listOf("1", "true", "TRUE", "yes", "Yes", "on", "ON").forEach {
            assertEquals("1", service.normalizeAndValidate(def, it), "expected 1 for $it")
        }
        listOf("0", "false", "FALSE", "no", "No", "off", "OFF").forEach {
            assertEquals("0", service.normalizeAndValidate(def, it), "expected 0 for $it")
        }
        assertThrows(ApiException::class.java) { service.normalizeAndValidate(def, "maybe") }
    }

    @Test
    fun `int values are validated`() {
        val def = ConfigKeyDef("RealmID", "Realm", "", ConfigValueType.INT, "server", min = 1.0, max = 10.0)
        assertEquals("5", service.normalizeAndValidate(def, " 5 "))
        assertThrows(ApiException::class.java) { service.normalizeAndValidate(def, "abc") }
        assertThrows(ApiException::class.java) { service.normalizeAndValidate(def, "0") }
        assertThrows(ApiException::class.java) { service.normalizeAndValidate(def, "11") }
    }

    @Test
    fun `float values are validated`() {
        val def = ConfigKeyDef("Rate.XP.Kill", "XP", "", ConfigValueType.FLOAT, "rates", min = 0.0, max = 10.0)
        assertEquals("2.5", service.normalizeAndValidate(def, "2.5"))
        assertEquals("3", service.normalizeAndValidate(def, "3.0"))
        assertThrows(ApiException::class.java) { service.normalizeAndValidate(def, "x") }
        assertThrows(ApiException::class.java) { service.normalizeAndValidate(def, "-1") }
        assertThrows(ApiException::class.java) { service.normalizeAndValidate(def, "11") }
    }

    @Test
    fun `string values must be single line`() {
        val def = ConfigKeyDef("BindIP", "Bind", "", ConfigValueType.STRING, "server")
        assertEquals("0.0.0.0", service.normalizeAndValidate(def, " 0.0.0.0 "))
        assertThrows(ApiException::class.java) { service.normalizeAndValidate(def, "a\nb") }
        assertThrows(ApiException::class.java) { service.normalizeAndValidate(def, "a\rb") }
    }

    @Test
    fun `missing config file surfaces error`() {
        Files.delete(worldPath)
        assertThrows(IllegalArgumentException::class.java) { service.getDocument(ConfigType.WORLD) }
    }

    @Test
    fun `unconfigured path returns 500`() {
        val blank = ServerConfigService(AppProperties(), ConfigCatalog(), ConfFileService())
        val ex = assertThrows(ApiException::class.java) { blank.pathFor(ConfigType.WORLD) }
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.status)
    }

    @Test
    fun `numeric validation without bounds accepts any value`() {
        val intDef = ConfigKeyDef("AnyInt", "Any", "", ConfigValueType.INT, "server")
        val floatDef = ConfigKeyDef("AnyFloat", "Any", "", ConfigValueType.FLOAT, "server")
        assertEquals("-999", service.normalizeAndValidate(intDef, "-999"))
        assertEquals("-1.5", service.normalizeAndValidate(floatDef, "-1.5"))
    }

    private fun catalogBool(): ConfigKeyDef =
        ConfigCatalog().worldKeys.first { it.type == ConfigValueType.BOOL }
}

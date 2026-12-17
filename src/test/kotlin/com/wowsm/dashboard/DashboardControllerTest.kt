package com.wowsm.dashboard

import com.wowsm.serverconfig.ConfigDocumentView
import com.wowsm.serverconfig.ConfigEntryView
import com.wowsm.serverconfig.ConfigType
import com.wowsm.serverconfig.ConfigValueType
import com.wowsm.serverconfig.ServerConfigService
import com.wowsm.services.DockerService
import com.wowsm.services.ServiceStatus
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.nio.file.Path

class DashboardControllerTest {
    private val configService = mockk<ServerConfigService>()
    private val dockerService = mockk<DockerService>()
    private val controller = DashboardController(configService, dockerService)

    @Test
    fun `summary exposes key rates and services`() {
        every { configService.getDocument(ConfigType.WORLD) } returns ConfigDocumentView(
            type = ConfigType.WORLD,
            path = "/tmp/world.conf",
            categories = emptyList(),
            entries = listOf(
                ConfigEntryView("RealmID", "Realm", "", ConfigValueType.INT, "server", "1", "1"),
                ConfigEntryView("Rate.XP.Kill", "XP", "", ConfigValueType.FLOAT, "rates", "2", "1"),
            ),
        )
        every { configService.pathFor(ConfigType.WORLD) } returns Path.of("/tmp/world.conf")
        every { configService.pathFor(ConfigType.AUTH) } returns Path.of("/tmp/auth.conf")
        every { dockerService.listServices() } returns listOf(ServiceStatus("ac-worldserver", "running", "Up"))

        val summary = controller.summary()
        assertEquals("1", summary.keyRates["RealmID"])
        assertEquals("2", summary.keyRates["Rate.XP.Kill"])
        assertNull(summary.keyRates["Rate.Drop.Money"])
        assertEquals(1, summary.services.size)
        assertEquals("/tmp/world.conf", summary.worldPath)
        assertEquals("/tmp/auth.conf", summary.authPath)
    }
}

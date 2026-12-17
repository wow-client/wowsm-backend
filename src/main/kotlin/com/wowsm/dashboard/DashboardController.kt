package com.wowsm.dashboard

import com.wowsm.serverconfig.ConfigType
import com.wowsm.serverconfig.ServerConfigService
import com.wowsm.services.DockerService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class DashboardSummary(
    val serverName: String = "AzerothCore WotLK",
    val worldPath: String,
    val authPath: String,
    val keyRates: Map<String, String?>,
    val services: List<com.wowsm.services.ServiceStatus>,
)

@RestController
@RequestMapping("/api/dashboard")
class DashboardController(
    private val configService: ServerConfigService,
    private val dockerService: DockerService,
) {
    @GetMapping("/summary")
    fun summary(): DashboardSummary {
        val world = configService.getDocument(ConfigType.WORLD)
        val values = world.entries.associate { it.key to it.value }
        val keys = listOf("RealmID", "WorldServerPort", "MaxPlayerLevel", "Rate.XP.Kill", "Rate.Drop.Money", "Rate.Reputation.Gain")
        return DashboardSummary(
            worldPath = configService.pathFor(ConfigType.WORLD).toString(),
            authPath = configService.pathFor(ConfigType.AUTH).toString(),
            keyRates = keys.associateWith { values[it] },
            services = dockerService.listServices(),
        )
    }
}

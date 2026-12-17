package com.wowsm.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "wowsm")
data class AppProperties(
    val security: Security = Security(),
    val acore: Acore = Acore(),
    val docker: Docker = Docker(),
    val dataPath: String = "",
) {
    data class Security(
        val adminUsername: String = "admin",
        val adminPassword: String = "admin",
        val jwtSecret: String = "change-me-please-change-me-please-32chars",
        val jwtExpirationSeconds: Long = 86400,
    )

    data class Acore(
        val worldserverConfPath: String = "",
        val authserverConfPath: String = "",
        val worldserverDistPath: String = "",
        val authserverDistPath: String = "",
        val worldDbUrl: String = "",
        val worldDbUser: String = "",
        val worldDbPassword: String = "",
    )

    data class Docker(
        val enabled: Boolean = false,
        val socket: String = "unix:///var/run/docker.sock",
        val containerNames: String = "ac-worldserver,ac-authserver,ac-database",
    ) {
        fun containerNameList(): List<String> = containerNames.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}

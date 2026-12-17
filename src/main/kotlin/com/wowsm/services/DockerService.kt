package com.wowsm.services

import com.github.dockerjava.api.DockerClient
import com.github.dockerjava.api.model.Container
import com.github.dockerjava.core.DefaultDockerClientConfig
import com.github.dockerjava.core.DockerClientImpl
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient
import com.github.dockerjava.transport.DockerHttpClient
import com.wowsm.config.AppProperties
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class DockerService(
    private val props: AppProperties,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun listServices(): List<ServiceStatus> {
        if (!props.docker.enabled) {
            return props.docker.containerNameList().map {
                ServiceStatus(it, "unknown", "Docker management disabled")
            }
        }
        return try {
            createClient().use { client ->
                mapContainers(client.listContainersCmd().withShowAll(true).exec())
            }
        } catch (e: Exception) {
            log.warn("Docker unavailable: {}", e.message)
            props.docker.containerNameList().map {
                ServiceStatus(it, "error", e.message ?: "Docker error")
            }
        }
    }

    fun mapContainers(containers: List<Container>): List<ServiceStatus> =
        props.docker.containerNameList().map { name ->
            val container = containers.find { c -> c.names?.any { it.trimStart('/') == name } == true }
            if (container == null) {
                ServiceStatus(name, "missing", "Container not found")
            } else {
                ServiceStatus(
                    name = name,
                    state = container.state ?: "unknown",
                    status = container.status ?: "",
                    image = container.image,
                )
            }
        }

    private fun createClient(): DockerClient {
        val config = DefaultDockerClientConfig.createDefaultConfigBuilder()
            .withDockerHost(props.docker.socket)
            .build()
        val httpClient: DockerHttpClient = ApacheDockerHttpClient.Builder()
            .dockerHost(config.dockerHost)
            .sslConfig(config.sslConfig)
            .build()
        return DockerClientImpl.getInstance(config, httpClient)
    }
}

package com.wowsm.services

import com.github.dockerjava.api.model.Container
import com.wowsm.config.AppProperties
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class DockerServiceTest {
    @Test
    fun `disabled docker returns unknown statuses for each container`() {
        val props = AppProperties(docker = AppProperties.Docker(enabled = false, containerNames = "a,b"))
        val services = DockerService(props).listServices()
        assertEquals(2, services.size)
        assertTrue(services.all { it.state == "unknown" })
    }

    @Test
    fun `enabled docker with unreachable socket returns error statuses`() {
        val props = AppProperties(
            docker = AppProperties.Docker(
                enabled = true,
                socket = "unix:///nonexistent/docker.sock",
                containerNames = "ac-worldserver",
            ),
        )
        val services = DockerService(props).listServices()
        assertEquals(1, services.size)
        assertEquals("ac-worldserver", services[0].name)
        assertNotEquals("unknown", services[0].state)
    }

    @Test
    fun `container names are trimmed and empty entries removed`() {
        val docker = AppProperties.Docker(containerNames = " a , ,b ")
        assertEquals(listOf("a", "b"), docker.containerNameList())
    }

    @Test
    fun `map containers resolves running, missing and empty fields`() {
        val props = AppProperties(docker = AppProperties.Docker(containerNames = "ac-worldserver,ac-authserver,ac-database"))
        val service = DockerService(props)

        val running = mockk<Container> {
            every { names } returns arrayOf("/ac-worldserver")
            every { state } returns "running"
            every { status } returns "Up 2 hours"
            every { image } returns "acore/worldserver"
        }
        val empty = mockk<Container> {
            every { names } returns arrayOf("/ac-authserver")
            every { state } returns null
            every { status } returns null
            every { image } returns null
        }

        val result = service.mapContainers(listOf(running, empty))
        assertEquals(3, result.size)

        val world = result.first { it.name == "ac-worldserver" }
        assertEquals("running", world.state)
        assertEquals("Up 2 hours", world.status)
        assertEquals("acore/worldserver", world.image)

        val auth = result.first { it.name == "ac-authserver" }
        assertEquals("unknown", auth.state)
        assertEquals("", auth.status)

        val db = result.first { it.name == "ac-database" }
        assertEquals("missing", db.state)
    }

    @Test
    fun `map containers tolerates null names`() {
        val props = AppProperties(docker = AppProperties.Docker(containerNames = "ac-worldserver"))
        val container = mockk<Container> {
            every { names } returns null
            every { state } returns "running"
            every { status } returns "Up"
            every { image } returns "img"
        }
        val result = DockerService(props).mapContainers(listOf(container))
        assertEquals("missing", result[0].state)
    }
}

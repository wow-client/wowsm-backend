package com.wowsm.services

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/services")
class ServiceController(
    private val dockerService: DockerService,
) {
    @GetMapping
    fun list(): List<ServiceStatus> = dockerService.listServices()
}

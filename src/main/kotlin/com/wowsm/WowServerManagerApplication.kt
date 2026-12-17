package com.wowsm

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class WowServerManagerApplication

fun main(args: Array<String>) {
    runApplication<WowServerManagerApplication>(*args)
}

package com.wowsm.services

data class ServiceStatus(
    val name: String,
    val state: String,
    val status: String,
    val image: String? = null,
)

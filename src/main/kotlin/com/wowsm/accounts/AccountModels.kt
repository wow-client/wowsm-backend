package com.wowsm.accounts

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class AccountDto(
    val id: Int,
    val username: String,
    val email: String?,
    val joindate: String?,
    val lastIp: String?,
    val locked: Boolean,
    val expansion: Int?,
    val gmLevel: Int = 0,
    val realmId: Int? = null,
    val banned: Boolean = false,
    val banReason: String? = null,
    val unbandate: String? = null,
)

data class CreateAccountRequest(
    @field:NotBlank @field:Size(min = 2, max = 32) val username: String = "",
    @field:NotBlank @field:Size(min = 3, max = 64) val password: String = "",
    val email: String? = null,
    @field:Min(0) @field:Max(6) val gmLevel: Int = 0,
    @field:Min(-1) val realmId: Int = -1,
    @field:Min(0) @field:Max(2) val expansion: Int = 2,
)

data class ChangePasswordRequest(
    @field:NotBlank @field:Size(min = 3, max = 64) val password: String = "",
)

data class SetGmLevelRequest(
    @field:Min(0) @field:Max(6) val gmLevel: Int = 0,
    @field:Min(-1) val realmId: Int = -1,
)

data class BanAccountRequest(
    val reason: String = "Banned by WOWSM",
    @field:Min(0) val durationHours: Long = 0, // 0 = permanent
    val bannedBy: String = "WOWSM",
)

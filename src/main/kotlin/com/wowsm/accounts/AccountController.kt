package com.wowsm.accounts

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/accounts")
class AccountController(
    private val service: AccountService,
) {
    @GetMapping
    fun list(@RequestParam(required = false) search: String?): List<AccountDto> = service.list(search)

    @GetMapping("/{id}")
    fun get(@PathVariable id: Int): AccountDto = service.get(id)

    @PostMapping
    fun create(@RequestBody @Valid request: CreateAccountRequest): AccountDto = service.create(request)

    @PutMapping("/{id}/password")
    fun changePassword(
        @PathVariable id: Int,
        @RequestBody @Valid request: ChangePasswordRequest,
    ): AccountDto {
        service.changePassword(id, request.password)
        return service.get(id)
    }

    @PutMapping("/{id}/gm-level")
    fun setGmLevel(
        @PathVariable id: Int,
        @RequestBody @Valid request: SetGmLevelRequest,
    ): AccountDto {
        service.setGmLevel(id, request.gmLevel, request.realmId)
        return service.get(id)
    }

    @PostMapping("/{id}/ban")
    fun ban(
        @PathVariable id: Int,
        @RequestBody @Valid request: BanAccountRequest,
    ): AccountDto {
        service.ban(id, request.reason, request.durationHours, request.bannedBy)
        return service.get(id)
    }

    @PostMapping("/{id}/unban")
    fun unban(@PathVariable id: Int): AccountDto {
        service.unban(id)
        return service.get(id)
    }
}

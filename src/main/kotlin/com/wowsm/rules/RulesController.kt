package com.wowsm.rules

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/rules")
class RulesController(
    private val service: RulesService,
) {
    @GetMapping
    fun get(): ServerRules = service.get()

    @PutMapping
    fun save(@RequestBody @Valid rules: ServerRules): ServerRules = service.save(rules)
}

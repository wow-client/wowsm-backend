package com.wowsm.npcs

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/npcs")
class NpcController(
    private val service: NpcService,
) {
    @GetMapping
    fun list(@RequestParam(required = false) search: String?): List<NpcDto> = service.list(search)

    @GetMapping("/{entry}")
    fun get(@PathVariable entry: Int): NpcDto = service.get(entry)

    @PutMapping("/{entry}")
    fun update(
        @PathVariable entry: Int,
        @RequestBody @Valid request: NpcUpdateRequest,
    ): NpcDto = service.update(entry, request)
}

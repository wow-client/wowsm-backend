package com.wowsm.serverconfig

object ConfigPresets {
    val worldPresets: List<ConfigPreset> = listOf(
        ConfigPreset(
            id = "blizzlike",
            name = "Blizzlike (1x)",
            description = "Rates padrão oficiais (1x).",
            changes = listOf(
                c("Rate.XP.Kill", "1"),
                c("Rate.XP.Quest", "1"),
                c("Rate.XP.Explore", "1"),
                c("Rate.Drop.Money", "1"),
                c("Rate.Drop.Item.Poor", "1"),
                c("Rate.Drop.Item.Normal", "1"),
                c("Rate.Drop.Item.Uncommon", "1"),
                c("Rate.Drop.Item.Rare", "1"),
                c("Rate.Drop.Item.Epic", "1"),
                c("Rate.Drop.Item.Legendary", "1"),
                c("Rate.Reputation.Gain", "1"),
                c("Rate.Honor", "1"),
            )
        ),
        ConfigPreset(
            id = "casual-2x",
            name = "Casual (2x)",
            description = "Progressão mais rápida sem exagero.",
            changes = listOf(
                c("Rate.XP.Kill", "2"),
                c("Rate.XP.Quest", "2"),
                c("Rate.XP.Explore", "2"),
                c("Rate.Drop.Money", "2"),
                c("Rate.Drop.Item.Poor", "2"),
                c("Rate.Drop.Item.Normal", "2"),
                c("Rate.Drop.Item.Uncommon", "2"),
                c("Rate.Drop.Item.Rare", "2"),
                c("Rate.Drop.Item.Epic", "1.5"),
                c("Rate.Drop.Item.Legendary", "1"),
                c("Rate.Reputation.Gain", "2"),
                c("Rate.Honor", "2"),
            )
        ),
        ConfigPreset(
            id = "fast-5x",
            name = "Fast (5x)",
            description = "Servidor rápido para leveling.",
            changes = listOf(
                c("Rate.XP.Kill", "5"),
                c("Rate.XP.Quest", "5"),
                c("Rate.XP.Explore", "5"),
                c("Rate.Drop.Money", "3"),
                c("Rate.Drop.Item.Poor", "3"),
                c("Rate.Drop.Item.Normal", "3"),
                c("Rate.Drop.Item.Uncommon", "3"),
                c("Rate.Drop.Item.Rare", "2"),
                c("Rate.Drop.Item.Epic", "2"),
                c("Rate.Drop.Item.Legendary", "1"),
                c("Rate.Reputation.Gain", "3"),
                c("Rate.Honor", "3"),
            )
        ),
        ConfigPreset(
            id = "fun-10x",
            name = "Fun (10x)",
            description = "Muito rápido / fun server.",
            changes = listOf(
                c("Rate.XP.Kill", "10"),
                c("Rate.XP.Quest", "10"),
                c("Rate.XP.Explore", "10"),
                c("Rate.Drop.Money", "5"),
                c("Rate.Drop.Item.Poor", "5"),
                c("Rate.Drop.Item.Normal", "5"),
                c("Rate.Drop.Item.Uncommon", "5"),
                c("Rate.Drop.Item.Rare", "3"),
                c("Rate.Drop.Item.Epic", "2"),
                c("Rate.Drop.Item.Legendary", "1"),
                c("Rate.Reputation.Gain", "5"),
                c("Rate.Honor", "5"),
            )
        ),
    )

    val authPresets: List<ConfigPreset> = emptyList()

    fun presetsFor(type: ConfigType): List<ConfigPreset> = when (type) {
        ConfigType.WORLD -> worldPresets
        ConfigType.AUTH -> authPresets
    }

    private fun c(key: String, value: String) = ConfigChange(key, value)
}

package com.wowsm.serverconfig

import org.springframework.stereotype.Component

@Component
class ConfigCatalog {

    val worldCategories: List<ConfigCategory> = listOf(
        ConfigCategory("server", "Servidor & Rede", "Portas, bind, desempenho de rede"),
        ConfigCategory("database", "Banco de Dados & Updates", "Conexões e auto-updates"),
        ConfigCategory("rates_xp", "Rates & XP", "Experiência e rates gerais"),
        ConfigCategory("drops", "Drops & Loot", "Loot, gold e quantidades"),
        ConfigCategory("professions", "Profissões & Gathering", "Coleta e profissões"),
        ConfigCategory("players", "Jogadores & Personagens", "Progressão e regras de player"),
        ConfigCategory("npcs", "NPCs & Criaturas", "Comportamento e força de criaturas"),
        ConfigCategory("pvp", "PvP / BG / Arena", "Campos de batalha e arenas"),
        ConfigCategory("chat_gm", "Chat & GM", "Chat, comandos e permissões GM"),
        ConfigCategory("logs", "Logs", "Nível e destino de logs"),
    )

    val authCategories: List<ConfigCategory> = listOf(
        ConfigCategory("auth_server", "Auth Server", "Porta, bind e banco"),
        ConfigCategory("auth_security", "Segurança", "Proteções de login"),
        ConfigCategory("auth_updates", "Updates", "Auto update do DB auth"),
        ConfigCategory("auth_logs", "Logs", "Logs do authserver"),
    )

    val worldKeys: List<ConfigKeyDef> = listOf(
        // server
        def("RealmID", "Realm ID", "Identificador numérico do realm.", ConfigValueType.INT, "server", "1", 1.0, 255.0),
        def("WorldServerPort", "World Port", "Porta TCP do worldserver.", ConfigValueType.INT, "server", "8085", 1.0, 65535.0),
        def("BindIP", "Bind IP", "Endereço de bind do worldserver.", ConfigValueType.STRING, "server", "0.0.0.0"),
        def("MaxPingTime", "Max Ping (min)", "Tempo máximo de ping antes de desconectar.", ConfigValueType.INT, "server", "30", 1.0, 600.0),
        def("Network.Threads", "Network Threads", "Threads de rede.", ConfigValueType.INT, "server", "1", 1.0, 64.0),
        def("Network.TcpNodelay", "TCP Nodelay", "Habilita TCP_NODELAY.", ConfigValueType.BOOL, "server", "1"),

        // database / updates
        def("LoginDatabaseInfo", "Login DB", "Host;Port;User;Pass;Database do auth.", ConfigValueType.STRING, "database", "127.0.0.1;3306;acore;acore;acore_auth"),
        def("WorldDatabaseInfo", "World DB", "Host;Port;User;Pass;Database do world.", ConfigValueType.STRING, "database", "127.0.0.1;3306;acore;acore;acore_world"),
        def("CharacterDatabaseInfo", "Characters DB", "Host;Port;User;Pass;Database de characters.", ConfigValueType.STRING, "database", "127.0.0.1;3306;acore;acore;acore_characters"),
        def("Updates.EnableDatabases", "Updates.EnableDatabases", "Bitmask de auto-update (0=off, 7=all).", ConfigValueType.INT, "database", "7", 0.0, 15.0),
        def("Updates.AutoSetup", "Auto Setup Updates", "Aplica updates automaticamente.", ConfigValueType.BOOL, "database", "1"),

        // rates / xp
        def("Rate.XP.Kill", "XP Kill", "Multiplicador de XP por kill.", ConfigValueType.FLOAT, "rates_xp", "1", 0.0, 1000.0),
        def("Rate.XP.Quest", "XP Quest", "Multiplicador de XP por quest.", ConfigValueType.FLOAT, "rates_xp", "1", 0.0, 1000.0),
        def("Rate.XP.Quest.DF", "XP Quest (DF)", "Multiplicador de XP de quest em Dungeon Finder.", ConfigValueType.FLOAT, "rates_xp", "1", 0.0, 1000.0),
        def("Rate.XP.Explore", "XP Explore", "Multiplicador de XP por exploração.", ConfigValueType.FLOAT, "rates_xp", "1", 0.0, 1000.0),
        def("Rate.XP.Pet", "XP Pet", "Multiplicador de XP do pet.", ConfigValueType.FLOAT, "rates_xp", "1", 0.0, 1000.0),
        def("Rate.Honor", "Rate Honor", "Multiplicador de honor.", ConfigValueType.FLOAT, "rates_xp", "1", 0.0, 1000.0),
        def("Rate.Rest.InGame", "Rest InGame", "Rate de rest ingame.", ConfigValueType.FLOAT, "rates_xp", "1", 0.0, 100.0),
        def("Rate.Rest.Offline.InTavernOrCity", "Rest Offline (City)", "Rate de rest offline em cidade/taverna.", ConfigValueType.FLOAT, "rates_xp", "1", 0.0, 100.0),
        def("Rate.Rest.Offline.InWilderness", "Rest Offline (Wild)", "Rate de rest offline em wilderness.", ConfigValueType.FLOAT, "rates_xp", "1", 0.0, 100.0),
        def("Rate.Reputation.Gain", "Reputation Gain", "Multiplicador de reputação.", ConfigValueType.FLOAT, "rates_xp", "1", 0.0, 1000.0),

        // drops
        def("Rate.Drop.Item.Poor", "Drop Poor", "Rate de drop de itens Poor.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),
        def("Rate.Drop.Item.Normal", "Drop Normal", "Rate de drop de itens Normal.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),
        def("Rate.Drop.Item.Uncommon", "Drop Uncommon", "Rate de drop de itens Uncommon.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),
        def("Rate.Drop.Item.Rare", "Drop Rare", "Rate de drop de itens Rare.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),
        def("Rate.Drop.Item.Epic", "Drop Epic", "Rate de drop de itens Epic.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),
        def("Rate.Drop.Item.Legendary", "Drop Legendary", "Rate de drop de itens Legendary.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),
        def("Rate.Drop.Item.Artifact", "Drop Artifact", "Rate de drop de itens Artifact.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),
        def("Rate.Drop.Item.Referenced", "Drop Referenced", "Rate de drop referenciado.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),
        def("Rate.Drop.Money", "Drop Money", "Multiplicador de gold.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),
        def("Rate.Drop.Item.ReferencedAmount", "Referenced Amount", "Quantidade de itens referenciados.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),
        def("Rate.Drop.Item.GroupAmount", "Group Amount", "Quantidade de itens em grupo.", ConfigValueType.FLOAT, "drops", "1", 0.0, 1000.0),

        // professions
        def("Rate.Mining.Amount", "Mining Amount", "Quantidade por mineração.", ConfigValueType.FLOAT, "professions", "1", 0.0, 1000.0),
        def("Rate.Mining.Next", "Mining Next", "Chance de próximo minério.", ConfigValueType.FLOAT, "professions", "1", 0.0, 1000.0),
        def("Rate.Herbalism.Amount", "Herbalism Amount", "Quantidade por herb.", ConfigValueType.FLOAT, "professions", "1", 0.0, 1000.0),
        def("Rate.Herbalism.Next", "Herbalism Next", "Chance de próxima herb.", ConfigValueType.FLOAT, "professions", "1", 0.0, 1000.0),
        def("Rate.Skinning", "Skinning Rate", "Rate de skinning.", ConfigValueType.FLOAT, "professions", "1", 0.0, 1000.0),

        // players
        def("StartPlayerLevel", "Start Level", "Level inicial de novos personagens.", ConfigValueType.INT, "players", "1", 1.0, 80.0),
        def("StartHeroicPlayerLevel", "Start Heroic Level", "Level inicial de DK.", ConfigValueType.INT, "players", "55", 1.0, 80.0),
        def("StartPlayerMoney", "Start Money (copper)", "Dinheiro inicial em copper.", ConfigValueType.INT, "players", "0", 0.0, 2_000_000_000.0),
        def("MaxPlayerLevel", "Max Player Level", "Level máximo.", ConfigValueType.INT, "players", "80", 1.0, 255.0),
        def("PlayerLimit", "Player Limit", "Limite de players (0/negativo = sem limite).", ConfigValueType.INT, "players", "-1", -1.0, 100000.0),
        def("AllowTwoSide.Accounts", "Two-Side Accounts", "Permite contas nos dois lados.", ConfigValueType.BOOL, "players", "1"),
        def("AllowTwoSide.Interaction.Chat", "Cross-Faction Chat", "Permite chat cross-faction.", ConfigValueType.BOOL, "players", "0"),
        def("AllowTwoSide.Interaction.Group", "Cross-Faction Group", "Permite grupo cross-faction.", ConfigValueType.BOOL, "players", "0"),

        // npcs
        def("Rate.Creature.Normal.Damage", "Creature Normal Damage", "Multiplicador de dano (normal).", ConfigValueType.FLOAT, "npcs", "1", 0.0, 100.0),
        def("Rate.Creature.Elite.Elite.Damage", "Creature Elite Damage", "Multiplicador de dano (elite).", ConfigValueType.FLOAT, "npcs", "1", 0.0, 100.0),
        def("Rate.Creature.Normal.HP", "Creature Normal HP", "Multiplicador de HP (normal).", ConfigValueType.FLOAT, "npcs", "1", 0.0, 100.0),
        def("Rate.Creature.Elite.Elite.HP", "Creature Elite HP", "Multiplicador de HP (elite).", ConfigValueType.FLOAT, "npcs", "1", 0.0, 100.0),
        def("NpcEvadeIfTargetIsUnreachable", "Evade If Unreachable", "Evade se alvo inalcançável (segundos).", ConfigValueType.INT, "npcs", "5", 0.0, 600.0),
        def("CreatureFamilyFleeAssistanceRadius", "Flee Assist Radius", "Raio de assistência ao fugir.", ConfigValueType.INT, "npcs", "30", 0.0, 100.0),

        // pvp
        def("Battleground.PrematureFinishTimer", "BG Premature Finish (ms)", "Tempo para encerrar BG prematuro.", ConfigValueType.INT, "pvp", "300000", 0.0, 3_600_000.0),
        def("Arena.AutoDistributePoints", "Arena Auto Distribute", "Distribui pontos de arena automaticamente.", ConfigValueType.BOOL, "pvp", "0"),
        def("Arena.AutoDistributeInterval", "Arena Distribute Interval (days)", "Intervalo de distribuição.", ConfigValueType.INT, "pvp", "7", 1.0, 365.0),
        def("Arena.QueueAnnouncer.Enable", "Arena Queue Announcer", "Anuncia fila de arena.", ConfigValueType.BOOL, "pvp", "0"),
        def("Battleground.GiveXPForKills", "BG XP For Kills", "Dar XP por kills em BG.", ConfigValueType.BOOL, "pvp", "0"),

        // chat/gm
        def("AllowPlayerCommands", "Allow Player Commands", "Permite comandos de jogadores.", ConfigValueType.BOOL, "chat_gm", "1"),
        def("GM.LoginState", "GM Login State", "Estado padrão do GM ao logar.", ConfigValueType.INT, "chat_gm", "2", 0.0, 3.0),
        def("GM.Visible", "GM Visible", "Visibilidade padrão do GM.", ConfigValueType.INT, "chat_gm", "2", 0.0, 3.0),
        def("GM.Chat", "GM Chat", "Modo de chat do GM.", ConfigValueType.INT, "chat_gm", "2", 0.0, 3.0),
        def("ChatLevelReq.Channel", "Chat Level Req (Channel)", "Level mínimo para canal.", ConfigValueType.INT, "chat_gm", "1", 1.0, 80.0),
        def("ChatLevelReq.Whisper", "Chat Level Req (Whisper)", "Level mínimo para whisper.", ConfigValueType.INT, "chat_gm", "1", 1.0, 80.0),

        // logs
        def("LogLevel", "Log Level", "Nível de log (0-3).", ConfigValueType.INT, "logs", "3", 0.0, 3.0),
    )

    val authKeys: List<ConfigKeyDef> = listOf(
        def("RealmServerPort", "Auth Port", "Porta do auth/realmlist.", ConfigValueType.INT, "auth_server", "3724", 1.0, 65535.0),
        def("BindIP", "Bind IP", "Endereço de bind do authserver.", ConfigValueType.STRING, "auth_server", "0.0.0.0"),
        def("LoginDatabaseInfo", "Login DB", "Conexão do DB auth.", ConfigValueType.STRING, "auth_server", "127.0.0.1;3306;acore;acore;acore_auth"),
        def("WrongPass.MaxCount", "WrongPass MaxCount", "Tentativas erradas antes de ban (0=desliga).", ConfigValueType.INT, "auth_security", "0", 0.0, 100.0),
        def("WrongPass.BanTime", "WrongPass BanTime (s)", "Tempo de ban por senha errada.", ConfigValueType.INT, "auth_security", "600", 0.0, 86400.0),
        def("WrongPass.BanType", "WrongPass BanType", "Tipo de ban (0=IP,1=Account).", ConfigValueType.INT, "auth_security", "0", 0.0, 1.0),
        def("Updates.EnableDatabases", "Updates.EnableDatabases", "Auto update DB auth.", ConfigValueType.INT, "auth_updates", "1", 0.0, 15.0),
        def("LogLevel", "Log Level", "Nível de log.", ConfigValueType.INT, "auth_logs", "3", 0.0, 3.0),
    )

    fun categoriesFor(type: ConfigType): List<ConfigCategory> = when (type) {
        ConfigType.WORLD -> worldCategories
        ConfigType.AUTH -> authCategories
    }

    fun keysFor(type: ConfigType): List<ConfigKeyDef> = when (type) {
        ConfigType.WORLD -> worldKeys
        ConfigType.AUTH -> authKeys
    }

    private fun def(
        key: String,
        label: String,
        description: String,
        type: ConfigValueType,
        category: String,
        defaultValue: String? = null,
        min: Double? = null,
        max: Double? = null,
        options: List<String> = emptyList(),
    ) = ConfigKeyDef(key, label, description, type, category, defaultValue, min, max, options)
}

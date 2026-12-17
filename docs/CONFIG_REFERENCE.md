# Referência de Configurações (MVP)

O AzerothCore expõe 500+ chaves no `worldserver.conf`. O WOWSM usa um **catálogo curado** para o MVP, agrupado por categoria, e também oferece editor raw para avançado.

Fonte analisada: `azerothcore/env/dist/etc/worldserver.conf.dist` (AzerothCore master).

## 1. Servidor / Rede (worldserver)
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| RealmID | int | 1 | ID do realm |
| WorldServerPort | int | 8085 | Porta do worldserver |
| BindIP | string | 0.0.0.0 | IP de bind |
| MaxPingTime | int | 30 | Ping máximo (min) antes de desconectar |
| Network.Threads | int | 1 | Threads de rede |
| Network.TcpNodelay | bool | 1 | TCP_NODELAY |

## 2. Banco de dados / Atualizações
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| LoginDatabaseInfo | string | ... | Conexão DB auth |
| WorldDatabaseInfo | string | ... | Conexão DB world |
| CharacterDatabaseInfo | string | ... | Conexão DB characters |
| Updates.EnableDatabases | int | 7 | Bitmask de auto-update DB |
| Updates.AutoSetup | bool | 1 | Auto setup de updates |

## 3. Rates / XP (jogabilidade)
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| Rate.XP.Kill | float | 1 | XP por kill |
| Rate.XP.Quest | float | 1 | XP por quest |
| Rate.XP.Quest.DF | float | 1 | XP quest (LFG) |
| Rate.XP.Explore | float | 1 | XP exploração |
| Rate.XP.Pet | float | 1 | XP pet |
| Rate.XP.BattlegroundKill | float | 1 | XP por kill em BG |
| Rate.Honor | float | 1 | Rate de honor |
| Rate.Rest.InGame | float | 1 | Rest ingame |
| Rate.Rest.Offline.InTavernOrCity | float | 1 | Rest offline cidade/taverna |
| Rate.Rest.Offline.InWilderness | float | 1 | Rest offline wilderness |
| Rate.Reputation.Gain | float | 1 | Ganho de reputação |

## 4. Drops / Loot
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| Rate.Drop.Item.Poor | float | 1 | Drop itens poor |
| Rate.Drop.Item.Normal | float | 1 | Drop itens normal |
| Rate.Drop.Item.Uncommon | float | 1 | Drop itens uncommon |
| Rate.Drop.Item.Rare | float | 1 | Drop itens rare |
| Rate.Drop.Item.Epic | float | 1 | Drop itens epic |
| Rate.Drop.Item.Legendary | float | 1 | Drop itens legendary |
| Rate.Drop.Item.Artifact | float | 1 | Drop itens artifact |
| Rate.Drop.Item.Referenced | float | 1 | Drop referenciado |
| Rate.Drop.Money | float | 1 | Drop de gold |
| Rate.Drop.Item.ReferencedAmount | float | 1 | Quantidade referenciada |
| Rate.Drop.Item.GroupAmount | float | 1 | Quantidade em grupo |

## 5. Profissões (gathering)
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| Rate.Mining.Amount | float | 1 | Quantidade mining |
| Rate.Mining.Next | float | 1 | Chance próximo node mining |
| Rate.Herbalism.Amount | float | 1 | Quantidade herbalism |
| Rate.Herbalism.Next | float | 1 | Chance próximo node herbalism |
| Rate.Skinning | float | 1 | Rate skinning |
| Rate.Gathering.ItemChance | float | 1 | Chance item gathering |

## 6. Jogadores / Personagem
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| StartPlayerLevel | int | 1 | Level inicial |
| StartHeroicPlayerLevel | int | 55 | Level inicial DK |
| StartPlayerMoney | int | 0 | Gold inicial (copper) |
| MaxPlayerLevel | int | 80 | Level máximo |
| InstantLogout | bool | 1 | Logout instantâneo (segurança) |
| AllowTwoSide.Accounts | bool | 1 | Contas nos dois lados |
| AllowTwoSide.Interaction.Chat | bool | 0 | Chat cross-faction |
| AllowTwoSide.Interaction.Group | bool | 0 | Grupo cross-faction |

## 7. NPC / Criaturas / Mundo
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| Rate.Creature.Normal.Damage | float | 1 | Dano criaturas normal |
| Rate.Creature.Elite.Elite.Damage | float | 1 | Dano elites |
| Rate.Creature.Normal.HP | float | 1 | HP criaturas normal |
| Rate.Creature.Elite.Elite.HP | float | 1 | HP elites |
| CreatureFamilyFleeAssistanceRadius | int | 30 | Raio de fuga/assistência |
| CreatureFamilyAssistanceDelay | int | 1500 | Delay assistência (ms) |
| NpcEvadeIfTargetIsUnreachable | int | 5 | Evade se alvo inalcançável |

## 8. PvP / Battleground / Arena
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| Battleground.PrematureFinishTimer | int | 300000 | Tempo para encerrar BG prematuro |
| Battleground.PremadeGroupWaitForMatch | int | 1800000 | Espera premade |
| Arena.AutoDistributePoints | bool | 0 | Distribuir pontos arena auto |
| Arena.AutoDistributeInterval | int | 7 | Intervalo (dias) |
| Arena.QueueAnnouncer.Enable | bool | 0 | Anunciar fila arena |

## 9. Chat / Social / GM
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| AllowPlayerCommands | bool | 1 | Permitir comandos de player |
| GM.LoginState | int | 2 | Estado de login GM |
| GM.Visible | int | 2 | Visibilidade GM |
| GM.Chat | int | 2 | Chat GM |
| ChatLevelReq.Channel | int | 1 | Level mínimo canal |
| ChatLevelReq.Whisper | int | 1 | Level mínimo whisper |

## 10. Logs
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| LogLevel | int | 3 | Nível de log |
| Appender.Console | string | ... | Appender console |
| Appender.Server | string | ... | Appender arquivo server |
| Logger.root | string | ... | Logger raiz |

> Nota: logs no AzerothCore usam formato de appender/logger; o MVP expõe os campos principais e o raw editor para ajustes finos.

## 11. NPCs via banco (acore_world)
Além das chaves de configuração, o painel edita `creature_template` com whitelist de campos:

| Campo | Uso |
|---|---|
| minlevel / maxlevel | Faixa de level |
| faction | Fação padrão |
| rank | Normal/Elite/Rare Elite/Boss |
| HealthModifier / DamageModifier / ExperienceModifier | Multiplicadores de combate |
| npcflag | Flags de interação (vendor, trainer, quest...) |
| AIName / ScriptName | Scripts associados |

> Alterações em AIName/ScriptName exigem recarregamento do worldserver para ter efeito.

## 12. Authserver (authserver.conf)
| Chave | Tipo | Default | Descrição |
|---|---|---:|---|
| RealmServerPort | int | 3724 | Porta do auth/realm |
| BindIP | string | 0.0.0.0 | IP de bind |
| LoginDatabaseInfo | string | ... | Conexão DB auth |
| WrongPass.MaxCount | int | 0 | Tentativas erradas antes de ban |
| WrongPass.BanTime | int | 600 | Tempo de ban (s) |
| WrongPass.BanType | int | 0 | Tipo de ban |
| Updates.EnableDatabases | int | 1 | Auto update DB |

## Presets planejados
- **Blizzlike**: todos rates 1x.
- **Casual x2**: XP/Drop/Gold/Rep 2x.
- **Fast x5**: XP 5x, Drop/Gold 3x, Rep 3x.
- **Fun x10**: XP 10x, Drop/Gold 5x, Rep 5x.

# API (MVP)

Base URL: `http://localhost:8080/api`

## Auth
### POST `/auth/login`
Request:
```json
{ "username": "admin", "password": "admin" }
```
Response:
```json
{ "token": "<jwt>", "username": "admin" }
```

## Dashboard
### GET `/dashboard/summary`
Retorna resumo do servidor (realm, portas, rates chave, status).

## Configurações
`{type}` = `world` | `auth`

### GET `/config/{type}`
Retorna catálogo com valores atuais (por categoria).

### PUT `/config/{type}`
Aplica alterações em lote.
```json
{
  "changes": [
    { "key": "Rate.XP.Kill", "value": "2" },
    { "key": "Rate.Drop.Money", "value": "2" }
  ]
}
```

### GET `/config/{type}/raw`
Retorna conteúdo bruto do `.conf`.

### PUT `/config/{type}/raw`
Substitui conteúdo bruto (com validação básica).

### GET `/config/{type}/presets`
Lista presets disponíveis.

### POST `/config/{type}/presets/{id}/apply`
Aplica preset.

## Contas
### GET `/accounts?search=&page=0&size=20`
Lista contas.

### POST `/accounts`
```json
{ "username": "player1", "password": "123456", "gmLevel": 0, "expansion": 2 }
```

### PUT `/accounts/{id}/password`
```json
{ "password": "newpass" }
```

### PUT `/accounts/{id}/gm-level`
```json
{ "gmLevel": 3, "realmId": -1 }
```

### POST `/accounts/{id}/ban`
```json
{ "reason": "cheat", "durationHours": 24, "bannedBy": "admin" }
```

### POST `/accounts/{id}/unban`

## Regras / Termos
### GET `/rules` (público)
Retorna as regras exibidas no login do painel.

### PUT `/rules` (autenticado)
Atualiza título, introdução, itens, exigência de aceite e incrementa a versão.
```json
{
  "title": "Regras do Servidor",
  "intro": "Bem-vindo!",
  "version": "1.0",
  "rules": [{ "title": "Respeito", "text": "Trate todos com respeito." }],
  "requireAcceptance": true,
  "updatedAt": ""
}
```

## NPCs (acore_world)
### GET `/npcs?search=`
Lista NPCs de `creature_template` (limit 200). Busca por entry ou nome.

### GET `/npcs/{entry}`

### PUT `/npcs/{entry}`
Campos permitidos (whitelist):
```json
{
  "minLevel": 10,
  "maxLevel": 20,
  "faction": 7,
  "rank": 1,
  "healthModifier": 2.0,
  "damageModifier": 2.0,
  "experienceModifier": 2.0,
  "npcFlag": 128,
  "aiName": "SmartAI",
  "scriptName": "npc_example"
}
```

## Serviços
### GET `/services`
Lista status dos containers (ac-worldserver, ac-authserver, ac-database etc).

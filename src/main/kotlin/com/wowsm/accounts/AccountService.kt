package com.wowsm.accounts

import com.wowsm.common.ApiException
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Service
import java.sql.ResultSet
import java.time.LocalDateTime
import java.time.ZoneOffset

@Service
class AccountService(
    @Qualifier("authJdbcTemplate") private val jdbc: NamedParameterJdbcTemplate,
) {
    private val baseSelect = """
        SELECT a.id, a.username, a.email, a.joindate, a.last_ip, a.locked, a.expansion,
               COALESCE(aa.gmlevel, 0) AS gmlevel,
               ab.banreason, ab.unbandate,
               CASE WHEN ab.id IS NOT NULL AND (ab.unbandate = 0 OR ab.unbandate > UNIX_TIMESTAMP()) THEN 1 ELSE 0 END AS banned
        FROM account a
        LEFT JOIN account_access aa ON aa.id = a.id AND (aa.RealmID = -1 OR aa.RealmID = (SELECT id FROM realmlist LIMIT 1))
        LEFT JOIN account_banned ab ON ab.id = a.id AND ab.active = 1 AND (ab.unbandate = 0 OR ab.unbandate > UNIX_TIMESTAMP())
    """.trimIndent()

    fun list(search: String?): List<AccountDto> {
        val sql = if (search.isNullOrBlank()) {
            "$baseSelect ORDER BY a.id LIMIT 500"
        } else {
            "$baseSelect WHERE LOWER(a.username) LIKE LOWER(:search) OR LOWER(COALESCE(a.email,'')) LIKE LOWER(:search) ORDER BY a.id LIMIT 500"
        }
        val params = MapSqlParameterSource()
        if (!search.isNullOrBlank()) params.addValue("search", "%$search%")
        return jdbc.query(sql, params) { rs, _ -> mapAccount(rs) }
    }

    fun get(id: Int): AccountDto {
        val sql = "$baseSelect WHERE a.id = :id"
        return jdbc.query(sql, MapSqlParameterSource("id", id)) { rs, _ -> mapAccount(rs) }
            .firstOrNull() ?: throw ApiException(HttpStatus.NOT_FOUND, "Account not found: $id")
    }

    fun create(req: CreateAccountRequest): AccountDto {
        val username = Srp6.normalize(req.username.trim())
        val (salt, verifier) = Srp6.generateSaltAndVerifier(username, req.password)
        val email = (req.email ?: "").uppercase()

        val existing = jdbc.queryForObject(
            "SELECT COUNT(*) FROM account WHERE username = :username",
            MapSqlParameterSource("username", username),
            Int::class.java,
        ) ?: 0
        if (existing > 0) throw ApiException(HttpStatus.CONFLICT, "Username already exists: $username")

        val params = MapSqlParameterSource()
            .addValue("username", username)
            .addValue("salt", salt)
            .addValue("verifier", verifier)
            .addValue("expansion", req.expansion)
            .addValue("email", email)
        try {
            jdbc.update(
                """INSERT INTO account (username, salt, verifier, expansion, reg_mail, email, joindate)
                   VALUES (:username, :salt, :verifier, :expansion, :email, :email, NOW())""",
                params,
            )
        } catch (e: DataIntegrityViolationException) {
            throw ApiException(HttpStatus.CONFLICT, "Username already exists: $username")
        }

        val id = jdbc.queryForObject(
            "SELECT id FROM account WHERE username = :username",
            MapSqlParameterSource("username", username),
            Int::class.java,
        ) ?: throw ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read created account")

        if (req.gmLevel > 0) {
            setGmLevelInternal(id, req.gmLevel, req.realmId)
        }
        // realm characters row is needed by AC for new accounts
        try {
            jdbc.update("INSERT IGNORE INTO realmcharacters (acctid, realmid, numchars) VALUES (:id, :realmid, 0)",
                MapSqlParameterSource("id", id).addValue("realmid", if (req.realmId == -1) 1 else req.realmId))
        } catch (_: Exception) {
            // non-critical on some schemas
        }

        return get(id)
    }

    fun changePassword(id: Int, password: String) {
        val account = get(id)
        val (salt, verifier) = Srp6.generateSaltAndVerifier(account.username, password)
        jdbc.update(
            "UPDATE account SET salt = :salt, verifier = :verifier WHERE id = :id",
            MapSqlParameterSource("id", id).addValue("salt", salt).addValue("verifier", verifier),
        )
    }

    fun setGmLevel(id: Int, gmLevel: Int, realmId: Int) {
        get(id)
        setGmLevelInternal(id, gmLevel, realmId)
    }

    private fun setGmLevelInternal(id: Int, gmLevel: Int, realmId: Int) {
        jdbc.update("DELETE FROM account_access WHERE id = :id AND RealmID = :realmId",
            MapSqlParameterSource("id", id).addValue("realmId", realmId))
        if (gmLevel > 0) {
            jdbc.update("INSERT INTO account_access (id, gmlevel, RealmID) VALUES (:id, :gmLevel, :realmId)",
                MapSqlParameterSource("id", id).addValue("gmLevel", gmLevel).addValue("realmId", realmId))
        }
    }

    fun ban(id: Int, reason: String, durationHours: Long, bannedBy: String) {
        get(id)
        val unbandate = if (durationHours <= 0) 0L else LocalDateTime.now().plusHours(durationHours).toEpochSecond(ZoneOffset.UTC)
        jdbc.update("UPDATE account_banned SET active = 0 WHERE id = :id AND active = 1",
            MapSqlParameterSource("id", id))
        jdbc.update(
            """INSERT INTO account_banned (id, bandate, unbandate, bannedby, banreason, active)
               VALUES (:id, UNIX_TIMESTAMP(), :unbandate, :bannedBy, :reason, 1)""",
            MapSqlParameterSource("id", id)
                .addValue("unbandate", unbandate)
                .addValue("bannedBy", bannedBy.uppercase())
                .addValue("reason", reason.uppercase()),
        )
        jdbc.update("UPDATE account SET locked = 1 WHERE id = :id", MapSqlParameterSource("id", id))
    }

    fun unban(id: Int) {
        get(id)
        jdbc.update("UPDATE account_banned SET active = 0 WHERE id = :id AND active = 1", MapSqlParameterSource("id", id))
        jdbc.update("UPDATE account SET locked = 0 WHERE id = :id", MapSqlParameterSource("id", id))
    }

    private fun mapAccount(rs: ResultSet): AccountDto = AccountDto(
        id = rs.getInt("id"),
        username = rs.getString("username"),
        email = rs.getString("email"),
        joindate = rs.getString("joindate"),
        lastIp = rs.getString("last_ip"),
        locked = rs.getInt("locked") != 0,
        expansion = rs.getInt("expansion"),
        gmLevel = rs.getInt("gmlevel"),
        banned = rs.getInt("banned") != 0,
        banReason = rs.getString("banreason"),
        unbandate = if (rs.getLong("unbandate") > 0) rs.getString("unbandate") else null,
    )
}

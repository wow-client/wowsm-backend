package com.wowsm.accounts

import com.wowsm.common.ApiException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource
import javax.sql.DataSource

class AccountServiceIntegrationTest {
    private lateinit var dataSource: DataSource
    private lateinit var service: AccountService

    @BeforeEach
    fun setup() {
        val ds = DriverManagerDataSource()
        ds.setDriverClassName("org.h2.Driver")
        ds.url = "jdbc:h2:mem:auth-${System.nanoTime()};MODE=MySQL;DB_CLOSE_DELAY=-1"
        ds.username = "sa"
        ds.password = ""
        dataSource = ds

        val jdbc = NamedParameterJdbcTemplate(ds)
        jdbc.jdbcTemplate.execute(
            """
            CREATE TABLE realmlist (id INT PRIMARY KEY, name VARCHAR(32));
            INSERT INTO realmlist (id, name) VALUES (1, 'Test Realm');
            CREATE TABLE account (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(32) UNIQUE NOT NULL,
                salt BINARY(32),
                verifier BINARY(32),
                email VARCHAR(255),
                reg_mail VARCHAR(255),
                joindate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                last_ip VARCHAR(15) DEFAULT '127.0.0.1',
                locked TINYINT DEFAULT 0,
                expansion TINYINT DEFAULT 0
            );
            CREATE TABLE account_access (id INT, gmlevel TINYINT, RealmID INT, PRIMARY KEY (id, RealmID));
            CREATE TABLE account_banned (id INT, bandate BIGINT, unbandate BIGINT, bannedby VARCHAR(50), banreason VARCHAR(255), active TINYINT);
            CREATE TABLE realmcharacters (acctid INT, realmid INT, numchars INT, PRIMARY KEY (acctid, realmid));
            """.trimIndent(),
        )
        service = AccountService(jdbc)
    }

    @Test
    fun `list is empty initially`() {
        assertTrue(service.list(null).isEmpty())
        assertTrue(service.list("").isEmpty())
    }

    @Test
    fun `create account with gm level and find it`() {
        val created = service.create(
            CreateAccountRequest(username = "player1", password = "pass123", email = "p1@test.com", gmLevel = 3, realmId = -1),
        )
        assertEquals("PLAYER1", created.username)
        assertEquals("P1@TEST.COM", created.email)
        assertEquals(3, created.gmLevel)

        val byId = service.get(created.id)
        assertEquals("PLAYER1", byId.username)

        val found = service.list("player")
        assertEquals(1, found.size)
        assertEquals(1, service.list("p1@test").size)
    }

    @Test
    fun `create without gm level`() {
        val created = service.create(CreateAccountRequest(username = "player2", password = "pass123", gmLevel = 0))
        assertEquals(0, created.gmLevel)
    }

    @Test
    fun `create with realm id and gm level inserts realmcharacters row`() {
        val created = service.create(
            CreateAccountRequest(username = "realmuser", password = "pass", gmLevel = 1, realmId = 1),
        )
        assertEquals(1, created.gmLevel)
        val jdbc = NamedParameterJdbcTemplate(dataSource)
        val count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM realmcharacters WHERE acctid = :id",
            mapOf("id" to created.id),
            Int::class.java,
        )
        assertEquals(1, count)
    }

    @Test
    fun `duplicate username is rejected`() {
        service.create(CreateAccountRequest(username = "dupe", password = "pass123"))
        val ex = assertThrows(ApiException::class.java) { service.create(CreateAccountRequest(username = "dupe", password = "x")) }
        assertEquals(409, ex.status.value())
    }

    @Test
    fun `get unknown account returns 404`() {
        val ex = assertThrows(ApiException::class.java) { service.get(999) }
        assertEquals(404, ex.status.value())
    }

    @Test
    fun `change password updates salt and verifier`() {
        val created = service.create(CreateAccountRequest(username = "pwuser", password = "oldpass"))
        val before = saltAndVerifier(created.id)
        service.changePassword(created.id, "newpass")
        val after = saltAndVerifier(created.id)
        assertNotEquals(before.first, after.first)
        assertNotEquals(before.second, after.second)
        val expected = Srp6.calculateVerifier("PWUSER", "newpass", after.first)
        assertArrayEquals(expected, after.second)
    }

    @Test
    fun `set gm level replaces access rows`() {
        val created = service.create(CreateAccountRequest(username = "gmuser", password = "pass"))
        service.setGmLevel(created.id, 2, -1)
        assertEquals(2, service.get(created.id).gmLevel)
        service.setGmLevel(created.id, 0, -1)
        assertEquals(0, service.get(created.id).gmLevel)
    }

    @Test
    fun `ban and unban account`() {
        val created = service.create(CreateAccountRequest(username = "baduser", password = "pass"))
        service.ban(created.id, "cheating", 2, "admin")
        val banned = service.get(created.id)
        assertTrue(banned.banned)
        assertTrue(banned.locked)
        assertEquals("CHEATING", banned.banReason)

        service.unban(created.id)
        val unbanned = service.get(created.id)
        assertFalse(unbanned.banned)
        assertFalse(unbanned.locked)
    }

    @Test
    fun `permanent ban has no unbandate`() {
        val created = service.create(CreateAccountRequest(username = "permban", password = "pass"))
        service.ban(created.id, "permanent", 0, "admin")
        val banned = service.get(created.id)
        assertTrue(banned.banned)
        assertNull(banned.unbandate)
    }

    private fun saltAndVerifier(id: Int): Pair<ByteArray, ByteArray> {
        val jdbc = NamedParameterJdbcTemplate(dataSource)
        return jdbc.query("SELECT salt, verifier FROM account WHERE id = $id") { rs, _ ->
            rs.getBytes("salt") to rs.getBytes("verifier")
        }.first()
    }
}

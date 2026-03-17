package com.example.database.tokens
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import java.util.UUID

object Tokens : Table("tokens") {
    val login = varchar("login", 50).index()
    val token = varchar("token", 255).uniqueIndex()

    fun insert(tokenDTO: TokenDTO) {
        insert {
            it[login] = tokenDTO.login
            it[token] = tokenDTO.token
        }
    }

    fun getTokenByLogin(login: String): String? {
        return selectAll().where { Tokens.login eq login }
            .singleOrNull()?.get(Tokens.token)
    }

    fun generateToken(): String = UUID.randomUUID().toString()

    fun deleteToken(token: String) {
        deleteWhere { Tokens.token eq token }
    }
}
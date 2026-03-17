package com.example.database.users

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.mindrot.jbcrypt.BCrypt

object Users : Table("users") {
    val login = varchar("login", 50).uniqueIndex()
    val password = varchar("password", 255)
    val email = varchar("email", 100)

    override val primaryKey = PrimaryKey(login)  // ИСПРАВЛЕНО

    fun insert(userDTO: UserDTO) {
        val hashedPassword = BCrypt.hashpw(userDTO.password, BCrypt.gensalt())

        insert {
            it[login] = userDTO.login
            it[password] = hashedPassword
            it[email] = userDTO.email
        }
    }

    fun fetchUser(login: String): UserDTO? {
        val result = selectAll().where { Users.login eq login }.singleOrNull()
        return result?.let {
            UserDTO(
                login = it[Users.login],
                password = it[Users.password],
                email = it[Users.email]
            )
        }
    }

    fun checkPassword(inputPassword: String, hashedPassword: String): Boolean {
        return BCrypt.checkpw(inputPassword, hashedPassword)
    }
}
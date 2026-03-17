package com.example.database.library

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

object UserLibrary : Table("user_library") {
    val userId = varchar("user_id", 50)
    val gameId = integer("game_id")
    val status = varchar("status", 20)
    val addedAt = timestamp("added_at")

    override val primaryKey = PrimaryKey(userId, gameId)

    fun addToLibrary(library: LibraryDTO) {
        upsert {
            it[userId] = library.userId
            it[gameId] = library.gameId
            it[status] = library.status
            it[addedAt] = Instant.now()
        }
    }

    fun getUserLibrary(userId: String, status: String? = null): List<LibraryDTO> {
        // ИСПРАВЛЕНО: Правильное построение запроса с условием
        val query = if (status != null) {
            selectAll().where {
                (UserLibrary.userId eq userId) and (UserLibrary.status eq status)
            }
        } else {
            selectAll().where { UserLibrary.userId eq userId }
        }

        return query.map { row ->
            LibraryDTO(
                userId = row[UserLibrary.userId],
                gameId = row[UserLibrary.gameId],
                status = row[UserLibrary.status]
            )
        }
    }

    fun removeFromLibrary(userId: String, gameId: Int) {
        deleteWhere { (UserLibrary.userId eq userId) and (UserLibrary.gameId eq gameId) }
    }
}
package com.example.database.games

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.javatime.date
import java.time.LocalDate
import kotlin.let

object Games : Table("games") {
    val id = integer("id").autoIncrement()
    val title = varchar("title", 100)
    val description = text("description").nullable()
    val coverUrl = varchar("cover_url", 255).nullable()
    val rating = double("rating").nullable()
    val releaseDate: Column<LocalDate?> = date("release_date").nullable()

    override val primaryKey = PrimaryKey(id)

    fun insert(game: GameDTO): Int {
        val result = insert {
            it[title] = game.title
            it[description] = game.description
            game.coverUrl?.let { url -> it[coverUrl] = url }
            game.rating?.let { ratingValue -> it[rating] = ratingValue }
            game.releaseDate?.let { dateValue -> it[releaseDate] = dateValue }
        }
        return result[id]
    }

    fun getAll(): List<GameDTO> {
        return selectAll().map { row ->
            GameDTO(
                id = row[id],
                title = row[title],
                description = row[description],
                coverUrl = row[coverUrl],
                rating = row[rating],
                releaseDate = row[releaseDate]
            )
        }
    }

    fun getById(id: Int): GameDTO? {
        return selectAll().where { Games.id eq id }.singleOrNull()?.let { row ->
            GameDTO(
                id = id,
                title = row[title],
                description = row[description],
                coverUrl = row[coverUrl],
                rating = row[rating],
                releaseDate = row[releaseDate]
            )
        }
    }

    fun search(query: String): List<GameDTO> {
        return selectAll().where { title like "%$query%" }
            .map { row ->
                GameDTO(
                    id = row[id],
                    title = row[title],
                    description = row[description],
                    coverUrl = row[coverUrl],
                    rating = row[rating],
                    releaseDate = row[releaseDate]
                )
            }
    }
}


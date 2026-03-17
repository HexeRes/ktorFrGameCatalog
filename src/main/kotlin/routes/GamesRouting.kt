package com.example.routes
import com.example.Database
import com.example.database.games.GameDTO
import com.example.database.games.Games
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.time.LocalDate
@Serializable
data class CreateGameRequest(
    val title: String,
    val description: String,
    val coverUrl: String?,
    val rating: Double?,
    val releaseDate: String?
)

fun Route.gamesRoute() {
    // Получить все игры
    get("/games") {
        val games = Database.dbQuery { Games.getAll() }
        call.respond(games)
    }

    // Поиск игр
    get("/games/search") {
        val query = call.request.queryParameters["q"] ?: ""
        val games = Database.dbQuery { Games.search(query) }
        call.respond(games)
    }

    // Получить игру по ID
    get("/games/{id}") {
        val id = call.parameters["id"]?.toIntOrNull()
        if (id == null) {
            call.respond(HttpStatusCode.BadRequest, "Invalid ID")
            return@get
        }

        val game = Database.dbQuery { Games.getById(id) }
        if (game == null) {
            call.respond(HttpStatusCode.NotFound, "Game not found")
        } else {
            call.respond(game)
        }
    }

    post("/games") {
        val request = call.receive<CreateGameRequest>()

        val gameDTO = GameDTO(
            title = request.title,
            description = request.description,
            coverUrl = request.coverUrl,
            rating = request.rating,
            releaseDate = request.releaseDate?.let {
                try {
                    LocalDate.parse(it)  // Конвертация String -> LocalDate
                } catch (e: Exception) {
                    null  // Если дата некорректна
                }
            }
        )

        val id = Database.dbQuery { Games.insert(gameDTO) }
        call.respond(HttpStatusCode.Created, mapOf("id" to id))
    }
}
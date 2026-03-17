package com.example.routes
import com.example.Database
import com.example.database.games.Games
import com.example.database.library.LibraryDTO
import com.example.database.library.UserLibrary
import com.example.utils.JWTUtils
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class LibraryRequest(val gameId: Int, val status: String)

@Serializable
data class LibraryGameResponse(
    val gameId: Int,
    val title: String,
    val status: String,
    val coverUrl: String?
)

fun Route.libraryRoute() {
    // Добавить в библиотеку
    post("/library/add") {
        val token = call.request.headers["Authorization"]?.removePrefix("Bearer ")
            ?: run { call.respond(HttpStatusCode.Unauthorized, "No token"); return@post }

        val login = JWTUtils.getLoginFromToken(token)
            ?: run { call.respond(HttpStatusCode.Unauthorized, "Invalid token"); return@post }

        val request = call.receive<LibraryRequest>()

        Database.dbQuery {
            UserLibrary.addToLibrary(
                LibraryDTO(login, request.gameId, request.status)
            )
        }

        call.respond(HttpStatusCode.OK, "Added to library")
    }

    // Получить библиотеку
    get("/library") {
        val token = call.request.headers["Authorization"]?.removePrefix("Bearer ")
            ?: run { call.respond(HttpStatusCode.Unauthorized, "No token"); return@get }

        val login = JWTUtils.getLoginFromToken(token)
            ?: run { call.respond(HttpStatusCode.Unauthorized, "Invalid token"); return@get }

        val status = call.request.queryParameters["status"]

        val library = Database.dbQuery {
            UserLibrary.getUserLibrary(login, status)
        }

        // Получаем информацию об играх
        val gamesWithStatus = library.map { libItem ->
            Database.dbQuery {
                val game = Games.getById(libItem.gameId)
                LibraryGameResponse(
                    gameId = libItem.gameId,
                    title = game?.title ?: "Unknown",
                    status = libItem.status,
                    coverUrl = game?.coverUrl
                )
            }
        }

        call.respond(gamesWithStatus)
    }

    // Удалить из библиотеки
    delete("/library/{gameId}") {
        val token = call.request.headers["Authorization"]?.removePrefix("Bearer ")
            ?: run { call.respond(HttpStatusCode.Unauthorized, "No token"); return@delete }

        val login = JWTUtils.getLoginFromToken(token)
            ?: run { call.respond(HttpStatusCode.Unauthorized, "Invalid token"); return@delete }

        val gameId = call.parameters["gameId"]?.toIntOrNull()
            ?: run { call.respond(HttpStatusCode.BadRequest, "Invalid ID"); return@delete }

        Database.dbQuery {
            UserLibrary.removeFromLibrary(login, gameId)
        }

        call.respond(HttpStatusCode.OK, "Removed from library")
    }
}
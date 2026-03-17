package com.example
import com.example.Database
import com.example.routes.authRoute
import com.example.routes.gamesRoute
import com.example.routes.libraryRoute
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import io.ktor.http.HttpMethod
fun main() {
    // Инициализация БД
    Database.init()

    // Создание таблиц (если не созданы)
    transaction {
        SchemaUtils.createMissingTablesAndColumns(
            com.example.database.users.Users,
            com.example.database.tokens.Tokens,
            com.example.database.games.Games,
            com.example.database.library.UserLibrary
        )
    }

    // Запуск сервера
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // CORS (разрешаем запросы с Android)
    install(CORS) {
        allowHost("10.0.2.2", schemes = listOf("http")) // Эмулятор
        allowHost("localhost", schemes = listOf("http"))
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Delete)
        allowHeader(io.ktor.http.HttpHeaders.Authorization)
        allowHeader(io.ktor.http.HttpHeaders.ContentType)
    }

    // JSON сериализация
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }

    routing {
        get("/") {
            call.respondText("Games Katalog Server is running!")
        }

        // Подключаем маршруты
        authRoute()
        gamesRoute()
        libraryRoute()
    }
}
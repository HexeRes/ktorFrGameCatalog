package com.example.routes
import com.example.Database
import com.example.database.tokens.TokenDTO
import com.example.database.tokens.Tokens
import com.example.database.users.UserDTO
import com.example.database.users.Users
import com.example.utils.JWTUtils
import com.example.utils.Validators
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(val login: String, val password: String, val email: String)

@Serializable
data class LoginRequest(val login: String, val password: String)

@Serializable
data class AuthResponse(val token: String?, val message: String)

fun Route.authRoute() {
    // ==================== РЕГИСТРАЦИЯ ====================
    post("/register") {
        val request = call.receive<RegisterRequest>()

        // Валидация полей (вне транзакции)
        if (!Validators.isValidEmail(request.email)) {
            call.respond(HttpStatusCode.BadRequest, AuthResponse(null, "Invalid email"))
            return@post
        }

        if (!Validators.isValidPassword(request.password)) {
            call.respond(HttpStatusCode.BadRequest, AuthResponse(null, "Password too short"))
            return@post
        }

        // Проверка существования пользователя в БД
        val userExists = Database.dbQuery {
            Users.fetchUser(request.login) != null
        }

        if (userExists) {
            call.respond(HttpStatusCode.Conflict, AuthResponse(null, "User already exists"))
            return@post
        }

        // Создание пользователя и генерация токена
        val token = Database.dbQuery {
            Users.insert(UserDTO(request.login, request.password, request.email))
            val newToken = JWTUtils.generateToken(request.login)
            Tokens.insert(TokenDTO(request.login, newToken))
            newToken
        }

        // Ответ клиенту (вне транзакции)
        call.respond(HttpStatusCode.OK, AuthResponse(token, "Registration successful"))
    }

    // ==================== ЛОГИН ====================
    post("/login") {
        val request = call.receive<LoginRequest>()

        // Поиск пользователя в БД
        val user = Database.dbQuery {
            Users.fetchUser(request.login)
        }

        if (user == null) {
            call.respond(HttpStatusCode.NotFound, AuthResponse(null, "User not found"))
            return@post
        }

        // Проверка пароля (вне транзакции, т.к. это чистая функция)
        if (!Users.checkPassword(request.password, user.password)) {
            call.respond(HttpStatusCode.Unauthorized, AuthResponse(null, "Invalid password"))
            return@post
        }

        // Генерация нового токена
        val token = Database.dbQuery {
            val newToken = JWTUtils.generateToken(request.login)
            Tokens.insert(TokenDTO(request.login, newToken))
            newToken
        }

        // Ответ клиенту (вне транзакции)
        call.respond(HttpStatusCode.OK, AuthResponse(token, "Login successful"))
    }

    // ==================== ВЫХОД ====================
    post("/logout") {
        val token = call.request.headers["Authorization"]?.removePrefix("Bearer ")

        if (token != null) {
            Database.dbQuery {
                Tokens.deleteToken(token)
            }
        }

        call.respond(HttpStatusCode.OK, AuthResponse(null, "Logged out"))
    }
}
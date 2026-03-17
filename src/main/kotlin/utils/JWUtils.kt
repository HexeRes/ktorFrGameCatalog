package com.example.utils


import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.DecodedJWT
import java.util.Date

object JWTUtils {
    private val SECRET_KEY = "your-secret-key-change-this-in-production"
    private val EXPIRATION_TIME = 86400000L // 24 часа

    fun generateToken(login: String): String {
        return JWT.create()
            .withSubject(login)
            .withExpiresAt(Date(System.currentTimeMillis() + EXPIRATION_TIME))
            .sign(Algorithm.HMAC256(SECRET_KEY))
    }

    fun verifyToken(token: String): DecodedJWT? {
        return try {
            JWT.require(Algorithm.HMAC256(SECRET_KEY))
                .build()
                .verify(token)
        } catch (e: Exception) {
            null
        }
    }

    fun getLoginFromToken(token: String): String? {
        return verifyToken(token)?.subject
    }
}
package com.example.database.games

import java.time.LocalDate

data class GameDTO(
    val id: Int? = null,
    val title: String,
    val description: String?,
    val coverUrl: String?,
    val rating: Double?,
    val releaseDate: LocalDate?  // ИСПРАВЛЕНО: используем LocalDate
)
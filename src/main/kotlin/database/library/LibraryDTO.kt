package com.example.database.library
data class LibraryDTO(
    val userId: String,
    val gameId: Int,
    val status: String // 'playing', 'completed', 'recommend', 'wishlist'
)
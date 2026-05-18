package com.example.lab5.domain.model

data class FavoriteFlight(
    val favoriteId: Int,
    val departureCode: String,
    val departureName: String,
    val destinationCode: String,
    val destinationName: String
)


package com.example.lab5.data.local

data class FavoriteFlightDbModel(
    val favoriteId: Int,
    val departureCode: String,
    val departureName: String,
    val destinationCode: String,
    val destinationName: String
)


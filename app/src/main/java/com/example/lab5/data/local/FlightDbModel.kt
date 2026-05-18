package com.example.lab5.data.local

data class FlightDbModel(
    val destinationId: Int,
    val departureCode: String,
    val departureName: String,
    val destinationCode: String,
    val destinationName: String,
    val isFavorite: Boolean
)


package com.example.lab5.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorite WHERE departure_code = :departureCode AND destination_code = :destinationCode")
    suspend fun deleteByRoute(departureCode: String, destinationCode: String)

    @Query(
        """
        SELECT
            favorite.id AS favoriteId,
            departure.iata_code AS departureCode,
            departure.name AS departureName,
            destination.iata_code AS destinationCode,
            destination.name AS destinationName
        FROM favorite
        INNER JOIN airport AS departure ON departure.iata_code = favorite.departure_code
        INNER JOIN airport AS destination ON destination.iata_code = favorite.destination_code
        ORDER BY favorite.id DESC
        """
    )
    fun getFavoriteFlights(): Flow<List<FavoriteFlightDbModel>>
}


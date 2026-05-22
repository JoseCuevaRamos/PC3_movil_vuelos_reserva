package com.example.busquedavueloss.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FavoriteDao {
	@Query("SELECT * FROM favorite ORDER BY id DESC")
	suspend fun getAllFavorites(): List<FavoriteEntity>

	@Query(
		"""
		SELECT * FROM favorite
		WHERE departure_code = :departureCode
		  AND destination_code = :destinationCode
		LIMIT 1
		"""
	)
	suspend fun getFavorite(departureCode: String, destinationCode: String): FavoriteEntity?

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun insertFavorite(favorite: FavoriteEntity)
}


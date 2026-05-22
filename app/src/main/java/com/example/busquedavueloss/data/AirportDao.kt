package com.example.busquedavueloss.data

import androidx.room.Dao
import androidx.room.Query

@Dao
interface AirportDao {
	@Query(
		"""
		SELECT *
		FROM airport
		WHERE name LIKE '%' || :text || '%'
		   OR iata_code LIKE '%' || :text || '%'
		ORDER BY passengers DESC
		"""
	)
	suspend fun searchAirports(text: String): List<AirportEntity>

	@Query("SELECT * FROM airport WHERE iata_code = :iataCode LIMIT 1")
	suspend fun getAirportByIataCode(iataCode: String): AirportEntity?
}


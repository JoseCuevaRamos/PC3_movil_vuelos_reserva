package com.example.busquedavueloss.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "airport")
data class AirportEntity(
	@PrimaryKey
	val id: Long,
	val name: String,
	val iata_code: String,
	val passengers: Long
)

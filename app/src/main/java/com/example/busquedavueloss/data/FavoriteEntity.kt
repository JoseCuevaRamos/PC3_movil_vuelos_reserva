package com.example.busquedavueloss.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite")
data class FavoriteEntity(
	@PrimaryKey(autoGenerate = true)
	val id: Long = 0,
	val departure_code: String,
	val destination_code: String
)


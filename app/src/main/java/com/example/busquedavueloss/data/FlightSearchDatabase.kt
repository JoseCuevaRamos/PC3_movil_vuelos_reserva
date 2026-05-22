package com.example.busquedavueloss.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
	entities = [AirportEntity::class, FavoriteEntity::class],
	version = 1,
	exportSchema = false
)
abstract class FlightSearchDatabase : RoomDatabase() {
	abstract fun airportDao(): AirportDao
	abstract fun favoriteDao(): FavoriteDao

	companion object {
		@Volatile
		private var INSTANCE: FlightSearchDatabase? = null

		fun getInstance(context: Context): FlightSearchDatabase {
			return INSTANCE ?: synchronized(this) {
				Room.databaseBuilder(
					context.applicationContext,
					FlightSearchDatabase::class.java,
					"flight_search.db"
				)
					.createFromAsset("flight_search.db")
					.build()
					.also { INSTANCE = it }
			}
		}
	}
}


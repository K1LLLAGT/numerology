package net.k1lllagt.numerology.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities  = [Profile::class],
    version   = 1,
    exportSchema = false,
)
abstract class NumerisDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
}

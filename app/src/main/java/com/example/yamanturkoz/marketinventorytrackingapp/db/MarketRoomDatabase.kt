package com.example.yamanturkoz.marketinventorytrackingapp.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.yamanturkoz.marketinventorytrackingapp.util.Constants


@Database(entities = [Product::class], version = 1)
abstract class MarketRoomDatabase : RoomDatabase() {
    abstract fun getDao(): MarketDAO

    companion object {
        @Volatile
        private var INSTANCE: MarketRoomDatabase? = null

        fun getDatabase(context: Context): MarketRoomDatabase {
            val tempInstance = INSTANCE
            if (tempInstance != null) {
                return tempInstance
            }
            synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MarketRoomDatabase::class.java,
                    Constants.DATABASE_NAME
                ).build()
                INSTANCE = instance
                return instance
            }
        }
    }
}
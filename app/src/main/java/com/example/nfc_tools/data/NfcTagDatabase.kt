package com.example.nfc_tools.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [NfcTag::class], version = 1, exportSchema = false)
abstract class NfcTagDatabase : RoomDatabase() {

    abstract fun nfcTagDao(): NfcTagDao

    companion object {
        @Volatile
        private var INSTANCE: NfcTagDatabase? = null

        fun getDatabase(context: Context): NfcTagDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NfcTagDatabase::class.java,
                    "nfc_tag_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
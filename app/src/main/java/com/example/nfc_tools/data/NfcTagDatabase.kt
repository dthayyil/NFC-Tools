package com.example.nfc_tools.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [NfcTag::class, NfcTagProperties::class], version = 2, exportSchema = false)
abstract class NfcTagDatabase : RoomDatabase() {

    abstract fun nfcTagDao(): NfcTagDao
    abstract fun nfcTagPropertiesDao(): NfcTagPropertiesDao

    companion object {
        @Volatile
        private var INSTANCE: NfcTagDatabase? = null

        fun getDatabase(context: Context): NfcTagDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NfcTagDatabase::class.java,
                    "nfc_tag_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
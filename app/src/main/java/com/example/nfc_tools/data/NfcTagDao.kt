package com.example.nfc_tools.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NfcTagDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tag: NfcTag)

    @Query("SELECT * FROM nfc_tags ORDER BY name ASC")
    fun getAllTags(): Flow<List<NfcTag>>
}
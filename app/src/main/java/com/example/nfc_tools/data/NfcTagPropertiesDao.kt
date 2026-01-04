package com.example.nfc_tools.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NfcTagPropertiesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(properties: NfcTagProperties)

    @Query("SELECT propertiesJson FROM nfc_tag_properties WHERE tagId = :tagId LIMIT 1")
    suspend fun getPropertiesJsonForTag(tagId: String): String?

    @Query("SELECT * FROM nfc_tag_properties ORDER BY tagId ASC")
    fun getAllProperties(): Flow<List<NfcTagProperties>>
}

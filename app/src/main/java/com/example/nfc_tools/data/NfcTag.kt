package com.example.nfc_tools.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nfc_tags")
data class  NfcTag(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val tagId: String
)
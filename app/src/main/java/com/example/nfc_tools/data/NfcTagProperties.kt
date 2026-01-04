package com.example.nfc_tools.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nfc_tag_properties")
data class NfcTagProperties(
    @PrimaryKey
    val tagId: String,
    val propertiesJson: String
)

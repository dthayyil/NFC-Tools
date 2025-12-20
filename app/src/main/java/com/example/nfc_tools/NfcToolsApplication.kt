package com.example.nfc_tools

import android.app.Application
import com.example.nfc_tools.data.NfcTagDatabase

class NfcToolsApplication : Application() {
    val database: NfcTagDatabase by lazy { NfcTagDatabase.getDatabase(this) }
}
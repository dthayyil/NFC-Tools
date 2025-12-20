package com.example.nfc_tools.hce

import android.nfc.cardemulation.HostApduService
import android.os.Bundle

class MyHostApduService : HostApduService() {

    companion object {
        var selectedTagId: String? = null
    }

    override fun processCommandApdu(commandApdu: ByteArray, extras: Bundle?): ByteArray {
        // For now, we'll just return the selected tag's ID.
        // A real implementation would involve more complex APDU handling.
        return selectedTagId?.toByteArray() ?: ByteArray(0)
    }

    override fun onDeactivated(reason: Int) {
        // This is called when the NFC link is lost or another AID is selected.
    }
}
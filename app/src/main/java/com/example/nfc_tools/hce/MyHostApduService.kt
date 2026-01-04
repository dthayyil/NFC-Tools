package com.example.nfc_tools.hce

import android.nfc.cardemulation.HostApduService
import android.os.Bundle

class MyHostApduService : HostApduService() {

    companion object {
        var selectedTagId: String? = null
    }

    override fun processCommandApdu(commandApdu: ByteArray, extras: Bundle?): ByteArray {
        // Delegate APDU logic to testable helper
        return ApduHandler.handle(commandApdu, selectedTagId)
    }

    override fun onDeactivated(reason: Int) {
        // NFC link lost or another AID selected.
    }
}
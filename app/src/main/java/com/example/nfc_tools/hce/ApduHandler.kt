package com.example.nfc_tools.hce

/**
 * Small helper that handles incoming APDU commands and returns appropriate responses.
 * Kept pure and testable (no Android framework dependencies).
 */
object ApduHandler {

    private val SW_OK = byteArrayOf(0x90.toByte(), 0x00.toByte())
    private val SW_UNKNOWN = byteArrayOf(0x6F.toByte(), 0x00.toByte())

    // Custom INS chosen for fetching the tag id: 0xCA
    private const val INS_GET_TAG: Byte = 0xCA.toByte()

    /**
     * Handle an incoming APDU and return the response bytes.
     * - SELECT (CLA=0x00, INS=0xA4) -> returns SW_OK
     * - GET_TAG (INS=0xCA) -> returns selectedTagId bytes + SW_OK (or SW_OK if no tag selected)
     * - otherwise -> SW_UNKNOWN
     */
    fun handle(commandApdu: ByteArray, selectedTagId: String?): ByteArray {
        if (commandApdu.isEmpty()) return SW_UNKNOWN

        // Check for SELECT (ISO-7816): CLA=0x00, INS=0xA4
        if (commandApdu.size >= 2 && commandApdu[0] == 0x00.toByte() && commandApdu[1] == 0xA4.toByte()) {
            return SW_OK
        }

        // Check INS byte for simple GET_TAG command
        val ins = commandApdu.getOrNull(1) ?: return SW_UNKNOWN
        if (ins == INS_GET_TAG) {
            val payload = selectedTagId?.toByteArray()
            return if (payload != null && payload.isNotEmpty()) payload + SW_OK else SW_OK
        }

        return SW_UNKNOWN
    }
}

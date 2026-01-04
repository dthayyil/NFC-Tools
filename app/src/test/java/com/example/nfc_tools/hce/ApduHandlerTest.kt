package com.example.nfc_tools.hce

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApduHandlerTest {

    @Test
    fun `select apdu returns SW_OK`() {
        // SELECT AID APDU (CLA=00 INS=A4 ... with sample AID payload)
        val apdu = byteArrayOf(0x00, 0xA4.toByte(), 0x04, 0x00, 0x07, 0xF0.toByte(), 0x01, 0x02, 0x03, 0x04, 0x05, 0x06)
        val resp = ApduHandler.handle(apdu, null)
        assertArrayEquals(byteArrayOf(0x90.toByte(), 0x00.toByte()), resp)
    }

    @Test
    fun `get tag returns tag bytes plus SW_OK`() {
        val apdu = byteArrayOf(0x00, 0xCA.toByte(), 0x00, 0x00, 0x00)
        val resp = ApduHandler.handle(apdu, "_AA_BB")
        val expected = "_AA_BB".toByteArray() + byteArrayOf(0x90.toByte(), 0x00.toByte())
        assertArrayEquals(expected, resp)
    }

    @Test
    fun `unknown ins returns unknown status`() {
        val apdu = byteArrayOf(0x00, 0xFF.toByte(), 0x00, 0x00, 0x00)
        val resp = ApduHandler.handle(apdu, "_AA")
        assertArrayEquals(byteArrayOf(0x6F.toByte(), 0x00.toByte()), resp)
    }
}

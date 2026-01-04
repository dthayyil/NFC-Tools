package com.example.nfc_tools.util

object TagIdValidator {
    // Expected format produced by MainActivity.toHexString(): one or more "_XX" sequences
    private val regex = Regex("^(_[0-9A-F]{2})+$")

    fun isValid(tagId: String): Boolean = regex.matches(tagId)
}

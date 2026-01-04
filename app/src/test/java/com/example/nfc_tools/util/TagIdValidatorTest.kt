package com.example.nfc_tools.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TagIdValidatorTest {

    @Test
    fun `valid tag ids pass`() {
        assertTrue(TagIdValidator.isValid("_AA"))
        assertTrue(TagIdValidator.isValid("_AA_BB_CC"))
    }

    @Test
    fun `invalid tag ids fail`() {
        assertFalse(TagIdValidator.isValid("AA_BB"))
        assertFalse(TagIdValidator.isValid("_AAXY"))
        assertFalse(TagIdValidator.isValid(""))
    }
}

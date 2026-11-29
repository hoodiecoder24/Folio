package com.pennywiseai.tracker.presentation.onboarding

import org.junit.Assert.assertEquals
import org.junit.Test

class FolioKeypadInputTest {

    private fun type(keys: String) = keys.fold("") { text, key -> keypadInput(text, key) }

    @Test
    fun `digits build the amount`() = assertEquals("12500", type("12500"))

    @Test
    fun `a leading zero gives way to the next digit`() = assertEquals("7", type("07"))

    @Test
    fun `a point first becomes zero point`() = assertEquals("0.5", type(".5"))

    @Test
    fun `only one point is kept`() = assertEquals("1.25", type("1..2.5"))

    @Test
    fun `at most two decimals`() = assertEquals("9.99", type("9.999"))

    @Test
    fun `backspace removes the last key`() = assertEquals("12", type("123<"))

    @Test
    fun `backspace on nothing stays empty`() = assertEquals("", type("<<"))

    @Test
    fun `whole part stops at twelve digits`() = assertEquals("123456789012", type("1234567890123"))
}

package com.nijatva.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The layout tables are data, and data is where a keyboard goes wrong quietly. */
class LayoutsTest {

    private fun noBrokenKeys(def: KeyboardDef, name: String) {
        for (row in def.rows) {
            for (key in row.keys) {
                assertTrue("$name has a broken key", key.label.isNotEmpty() && key.weight > 0f)
            }
        }
    }

    private fun has(def: KeyboardDef, type: Int): Boolean =
        def.rows.any { row -> row.keys.any { it.type == type } }

    @Test
    fun `english has four rows without a number row`() {
        assertEquals(4, Layouts.english(false, false, "Send").rows.size)
    }

    @Test
    fun `english has five rows with a number row`() {
        assertEquals(5, Layouts.english(false, true, "Enter").rows.size)
    }

    @Test
    fun `hinglish is marked as transliterating`() {
        assertTrue(Layouts.hinglish(false, false, "Enter").transliterate)
    }

    @Test
    fun `english and hindi do not transliterate`() {
        assertFalse(Layouts.english(false, false, "Enter").transliterate)
        assertFalse(Layouts.hindi(false, "Enter").transliterate)
    }

    @Test
    fun `no layout has a broken key`() {
        listOf(
            Layouts.english(false, false, "Send"),
            Layouts.english(true, false, "Send"),
            Layouts.english(false, true, "Enter"),
            Layouts.hinglish(false, false, "Enter"),
            Layouts.hindi(false, "Enter"),
            Layouts.symbols(0, "Enter"),
            Layouts.symbols(1, "Enter"),
        ).forEach { noBrokenKeys(it, "layout") }
    }

    @Test
    fun `every letter layout can reach emoji, enter and space`() {
        listOf(
            Layouts.english(false, false, "Enter"),
            Layouts.hinglish(false, false, "Enter"),
            Layouts.hindi(false, "Enter"),
        ).forEach {
            assertTrue(has(it, Key.EMOJI) && has(it, Key.ENTER) && has(it, Key.SPACE))
        }
    }

    @Test
    fun `the emoji board has five pages`() {
        assertEquals(5, Layouts.emojiPages())
    }

    @Test
    fun `an emoji page is five rows of eight plus a bottom row`() {
        val page = Layouts.emoji(0, "Enter")
        assertEquals(6, page.rows.size)
        assertEquals(8, page.rows[0].keys.size)
    }

    @Test
    fun `the emoji board can get back and delete`() {
        val page = Layouts.emoji(0, "Enter")
        assertTrue(has(page, Key.EMOJI_PAGE) && has(page, Key.ALPHA) && has(page, Key.DELETE))
    }

    @Test
    fun `an out-of-range emoji page wraps`() {
        assertEquals(6, Layouts.emoji(Layouts.emojiPages() + 1, "Enter").rows.size)
        assertEquals(6, Layouts.emoji(-1, "Enter").rows.size)
    }

    @Test
    fun `the emoji board holds two hundred glyphs`() {
        var total = 0
        for (p in 0 until Layouts.emojiPages()) {
            val page = Layouts.emoji(p, "Enter")
            for (r in 0 until 5) {
                total += page.rows[r].keys.count { it.label != " " }
            }
        }
        assertEquals(200, total)
    }

    @Test
    fun `shift lives on the letter layouts`() {
        assertTrue(has(Layouts.english(false, false, "Enter"), Key.SHIFT))
        assertTrue(has(Layouts.hinglish(false, false, "Enter"), Key.SHIFT))
    }

    @Test
    fun `delete lives on letters and symbols`() {
        assertTrue(has(Layouts.english(false, false, "Enter"), Key.DELETE))
        assertTrue(has(Layouts.symbols(1, "Enter"), Key.DELETE))
    }

    @Test
    fun `the second symbol page carries the clipboard actions`() {
        val page = Layouts.symbols(1, "Enter")
        assertTrue(has(page, Key.PASTE) && has(page, Key.COPY) && has(page, Key.SELECT_ALL))
    }

    @Test
    fun `the number pad keeps enter`() {
        assertTrue(has(Layouts.numberPad("Enter"), Key.ENTER))
    }

    @Test
    fun `the phone pad keeps delete`() {
        assertTrue(has(Layouts.phonePad("Enter"), Key.DELETE))
    }
}

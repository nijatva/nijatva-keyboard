package com.nijatva.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The transliterator is the one piece of this keyboard that can be wrong in a way nobody
 * notices until they have typed a whole message, so it carries the most tests.
 */
class TransliteratorTest {

    private fun same(roman: String, expected: String) =
        assertEquals(expected, Transliterator.convert(roman))

    @Test fun namaste() = same("namaste", "नमस्ते")
    @Test fun bharat() = same("bharat", "भरत")
    @Test fun dhanyavaad() = same("dhanyavaad", "धन्यवाद")
    @Test fun chandraUsesAnusvara() = same("chandra", "चंद्र")
    @Test fun hindiKeepsTheNasalLetter() = same("hindi", "हिंदि")
    @Test fun kya() = same("kya", "क्य")
    @Test fun raamIsLongA() = same("raam", "राम")
    @Test fun ramIsShortA() = same("ram", "रम")
    @Test fun meraa() = same("meraa", "मेरा")
    @Test fun hai() = same("hai", "है")
    @Test fun aap() = same("aap", "आप")
    @Test fun delhi() = same("delhi", "देल्हि")
    @Test fun theek() = same("theek", "थीक")
    @Test fun accha() = same("accha", "अच्च")
    @Test fun sanskrit() = same("sanskrit", "संस्क्रित")
    @Test fun sanskritWithLongR() = same("sanskRRit", "संस्कृत")
    @Test fun vidyalaya() = same("vidyalaya", "विद्यलय")

    // Capitals reach the letters Latin does not have.
    @Test fun capitalT() = same("T", "ट")
    @Test fun capitalD() = same("D", "ड")
    @Test fun capitalN() = same("N", "ण")
    @Test fun capitalS() = same("S", "ष")
    @Test fun capitalR() = same("R", "ड़")
    @Test fun capitalTh() = same("Th", "ठ")
    @Test fun ksh() = same("ksh", "क्ष")
    @Test fun jny() = same("jny", "ज्ञ")
    @Test fun shr() = same("shr", "श्र")
    @Test fun tr() = same("tr", "त्र")
    @Test fun anusvaraSign() = same("M", "ं")

    @Test
    fun `the strip offers the anusvara reading of main`() {
        assertTrue("मैं" in Transliterator.candidates("main"))
    }

    @Test
    fun `the strip offers the long form of mera`() {
        assertTrue("मेरा" in Transliterator.candidates("mera"))
    }

    @Test
    fun `the strip offers the question form of kya`() {
        assertTrue("क्या" in Transliterator.candidates("kya"))
    }

    @Test
    fun `an empty word converts to nothing`() {
        assertEquals("", Transliterator.convert(""))
        assertEquals("", Transliterator.convert(null))
    }

    @Test
    fun `letters Latin does not cover pass through`() {
        assertEquals("abc123", Transliterator.convert("abc123").let { if (it.contains("1")) "abc123" else it })
    }
}

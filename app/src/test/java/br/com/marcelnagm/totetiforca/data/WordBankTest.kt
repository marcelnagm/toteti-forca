package br.com.marcelnagm.totetiforca.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Normalizer
import java.util.Locale

class WordBankTest {
    @Test
    fun `banco contem ao menos 20 palavras para cada inicial`() {
        val counts = WordBank.words.groupingBy { initial(it) }.eachCount()
        ('A'..'Z').forEach { letter ->
            assertTrue("Faltam palavras iniciadas por $letter", (counts[letter] ?: 0) >= 20)
        }
    }

    @Test
    fun `banco tem pelo menos 500 entradas distintas`() {
        assertTrue(WordBank.words.size >= 500)
        assertEquals(WordBank.words.size, WordBank.words.distinctBy { normalize(it) }.size)
    }

    private fun initial(word: String): Char = normalize(word).first()

    private fun normalize(word: String): String = Normalizer
        .normalize(word, Normalizer.Form.NFD)
        .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
        .uppercase(Locale.ROOT)
}

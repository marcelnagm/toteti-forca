package br.com.marcelnagm.totetiforca.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HighScoreStoreTest {
    @Test
    fun `mantem somente os dez melhores e ordena por percentual`() {
        val scores = (1..12).map { index ->
            HighScore("Jogador $index", index, 12, index.toLong())
        }

        val result = rankHighScores(scores)

        assertEquals(10, result.size)
        assertTrue(result.zipWithNext().all { (a, b) -> a.percentage >= b.percentage })
        assertEquals("Jogador 12", result.first().playerName)
    }

    @Test
    fun `em empate percentual favorece mais vitorias`() {
        val result = rankHighScores(
            listOf(
                HighScore("Quatro", 4, 4, 1),
                HighScore("Dez", 10, 10, 2)
            )
        )

        assertEquals("Dez", result.first().playerName)
    }
}

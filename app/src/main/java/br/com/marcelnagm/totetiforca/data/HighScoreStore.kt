package br.com.marcelnagm.totetiforca.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Uma partida concluída: taxa de acerto, vitórias e quantidade de palavras contabilizadas. */
data class HighScore(
    val playerName: String,
    val wins: Int,
    val totalWords: Int,
    val recordedAt: Long
) {
    val percentage: Double
        get() = if (totalWords <= 0) 0.0 else wins * 100.0 / totalWords
}

object HighScoreStore {
    private const val PREFERENCES = "toteti_forca_scores"
    private const val SCORES_KEY = "top_ten"

    fun load(context: Context): List<HighScore> {
        val saved = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString(SCORES_KEY, null) ?: return emptyList()
        return try {
            val json = JSONArray(saved)
            val scores = buildList {
                for (index in 0 until json.length()) {
                    val item = json.optJSONObject(index) ?: continue
                    val name = item.optString("playerName", "").trim()
                    val wins = item.optInt("wins", 0)
                    val total = item.optInt("totalWords", 0)
                    if (name.isNotEmpty() && total > 0 && wins in 0..total) {
                        add(HighScore(name, wins, total, item.optLong("recordedAt", 0L)))
                    }
                }
            }
            rankHighScores(scores)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun record(context: Context, score: HighScore): List<HighScore> {
        val ranked = rankHighScores(load(context) + score)
        val json = JSONArray()
        ranked.forEach { entry ->
            json.put(
                JSONObject()
                    .put("playerName", entry.playerName)
                    .put("wins", entry.wins)
                    .put("totalWords", entry.totalWords)
                    .put("recordedAt", entry.recordedAt)
            )
        }
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putString(SCORES_KEY, json.toString())
            .apply()
        return ranked
    }
}

/** Ordena pelo percentual; em empate, mais vitórias, mais palavras e registro mais recente. */
internal fun rankHighScores(scores: List<HighScore>): List<HighScore> = scores
    .filter { it.totalWords > 0 && it.wins in 0..it.totalWords }
    .sortedWith(
        compareByDescending<HighScore> { it.percentage }
            .thenByDescending { it.wins }
            .thenByDescending { it.totalWords }
            .thenByDescending { it.recordedAt }
    )
    .take(10)

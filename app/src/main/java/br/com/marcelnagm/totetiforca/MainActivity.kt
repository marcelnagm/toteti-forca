package br.com.marcelnagm.totetiforca

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.marcelnagm.totetiforca.data.WordBank
import br.com.marcelnagm.totetiforca.data.HighScore
import br.com.marcelnagm.totetiforca.data.HighScoreStore
import java.text.Normalizer
import java.util.Locale

private val BoardRed = Color(0xFFD94336)
private val TileGreen = Color(0xFF57A642)
private val TileYellow = Color(0xFFF4C644)
private val Cream = Color(0xFFFFF8E8)
private val Ink = Color(0xFF253443)
private val Muted = Color(0xFF687582)
private val White = Color.White

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = BoardRed,
                    secondary = TileGreen,
                    tertiary = TileYellow,
                    background = Cream,
                    surface = Cream,
                    onPrimary = White,
                    onSecondary = White,
                    onSurface = Ink
                )
            ) {
                TotetiForcaApp()
            }
        }
    }
}

private enum class FilterMode(val title: String, val description: String) {
    ANY("Livre", "Sem filtro"),
    STARTS("Inicia", "Começam com"),
    ENDS("Termina", "Terminam com"),
    CONTAINS("Contém", "Contêm")
}

private enum class AppPage { SETUP, GAME, RESULTS }
private enum class WordOutcome { PLAYING, WON, LOST }

private data class GameSession(
    val playerName: String,
    val words: List<String>,
    val filterDescription: String,
    val currentIndex: Int = 0,
    val guessedLetters: Set<Char> = emptySet(),
    val mistakes: Int = 0,
    val wins: Int = 0,
    val outcome: WordOutcome = WordOutcome.PLAYING
) {
    val currentWord: String get() = words[currentIndex]
}

private val GameSession.scoredWordsCount: Int
    get() = if (outcome == WordOutcome.PLAYING) currentIndex else currentIndex + 1

@Composable
private fun TotetiForcaApp() {
    val context = LocalContext.current
    var page by remember { mutableStateOf(AppPage.SETUP) }
    var session by remember { mutableStateOf<GameSession?>(null) }
    var highScores by remember { mutableStateOf(HighScoreStore.load(context)) }

    fun finishGame(game: GameSession) {
        val counted = game.scoredWordsCount
        if (counted > 0) {
            highScores = HighScoreStore.record(
                context,
                HighScore(game.playerName, game.wins, counted, System.currentTimeMillis())
            )
        }
        session = game
        page = AppPage.RESULTS
    }

    Surface(modifier = Modifier.fillMaxSize(), color = BoardRed) {
        when (page) {
            AppPage.SETUP -> SetupScreen(highScores = highScores) { name, words, filterDescription ->
                session = GameSession(name, words, filterDescription)
                page = AppPage.GAME
            }
            AppPage.GAME -> session?.let { game ->
                GameScreen(
                    session = game,
                    onGuess = { letter -> session = game.guess(letter) },
                    onNext = {
                        if (game.currentIndex == game.words.lastIndex) {
                            finishGame(game)
                        } else {
                            session = game.copy(
                                currentIndex = game.currentIndex + 1,
                                guessedLetters = emptySet(),
                                mistakes = 0,
                                outcome = WordOutcome.PLAYING
                            )
                        }
                    },
                    onQuit = { finishGame(game) }
                )
            }
            AppPage.RESULTS -> session?.let { result ->
                ResultsScreen(result, highScores) {
                    session = null
                    page = AppPage.SETUP
                }
            }
        }
    }
}

private fun GameSession.guess(letter: Char): GameSession {
    if (outcome != WordOutcome.PLAYING || letter in guessedLetters) return this
    val nextLetters = guessedLetters + letter
    val nextMistakes = mistakes + if (letter in normalizeWord(currentWord)) 0 else 1
    val allLetters = normalizeWord(currentWord).filter { it in 'A'..'Z' }.toSet()
    val nextOutcome = when {
        allLetters.all { it in nextLetters } -> WordOutcome.WON
        nextMistakes >= MAX_MISTAKES -> WordOutcome.LOST
        else -> WordOutcome.PLAYING
    }
    return copy(
        guessedLetters = nextLetters,
        mistakes = nextMistakes,
        outcome = nextOutcome,
        wins = wins + if (nextOutcome == WordOutcome.WON) 1 else 0
    )
}

private const val MAX_MISTAKES = 6

private fun normalizeWord(value: String): String = Normalizer
    .normalize(value, Normalizer.Form.NFD)
    .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
    .uppercase(Locale.ROOT)

@Composable
private fun SetupScreen(highScores: List<HighScore>, onStart: (String, List<String>, String) -> Unit) {
    var playerName by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(FilterMode.ANY) }
    var selectedLetters by remember { mutableStateOf(setOf('A')) }
    var wordCount by remember { mutableIntStateOf(10) }

    val filteredWords = remember(filterMode, selectedLetters) {
        when (filterMode) {
            FilterMode.ANY -> WordBank.words
            FilterMode.STARTS -> WordBank.words.filter { word ->
                val normalized = normalizeWord(word)
                selectedLetters.any { normalized.startsWith(it) }
            }
            FilterMode.ENDS -> WordBank.words.filter { word ->
                val normalized = normalizeWord(word)
                selectedLetters.any { normalized.endsWith(it) }
            }
            FilterMode.CONTAINS -> WordBank.words.filter { word ->
                val normalized = normalizeWord(word)
                selectedLetters.any { it in normalized }
            }
        }
    }
    val selectedLetterLabel = selectedLetters.sorted().joinToString(", ")
    val filterDescription = if (filterMode == FilterMode.ANY) {
        "Alfabeto livre"
    } else {
        "${filterMode.description} ${selectedLetterLabel.ifBlank { "nenhuma letra" }}"
    }
    LaunchedEffect(filteredWords.size) {
        if (filteredWords.isNotEmpty() && wordCount > filteredWords.size) {
            wordCount = filteredWords.size
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeaderBanner(subtitle = "A brincadeira de letras da família")

        Card(colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Quem vai jogar?", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it.take(28) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nome do jogador") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Text("Escolha as palavras", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("Filtre o sorteio ou deixe livre para misturar o alfabeto.", color = Muted, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    FilterMode.entries.forEach { option ->
                        FilterChip(
                            selected = filterMode == option,
                            onClick = { filterMode = option },
                            label = { Text(option.title, fontSize = 12.sp) }
                        )
                    }
                }

                if (filterMode != FilterMode.ANY) {
                    Text("${filterMode.description} (escolha uma ou mais letras):", color = Ink, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ('A'..'Z').forEach { letter ->
                            LetterTile(
                                letter = letter,
                                selected = letter in selectedLetters,
                                enabled = true,
                                onClick = {
                                    selectedLetters = if (letter in selectedLetters) selectedLetters - letter else selectedLetters + letter
                                },
                                compact = true
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Selecionadas: ${selectedLetterLabel.ifBlank { "nenhuma" }}",
                            color = if (selectedLetters.isEmpty()) BoardRed else Muted,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (selectedLetters.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { selectedLetters = emptySet() },
                                contentPadding = ButtonDefaults.TextButtonContentPadding
                            ) { Text("Limpar") }
                        }
                    }
                }

                Surface(color = Cream, shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Palavras nesta partida", color = Ink, fontWeight = FontWeight.SemiBold)
                            Text("${filteredWords.size} disponíveis", color = Muted, fontSize = 13.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { if (wordCount > 1) wordCount-- },
                                enabled = wordCount > 1,
                                contentPadding = ButtonDefaults.TextButtonContentPadding
                            ) { Text("−", fontSize = 20.sp) }
                            Text("$wordCount", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                            OutlinedButton(
                                onClick = { if (wordCount < 50 && wordCount < filteredWords.size) wordCount++ },
                                enabled = wordCount < 50 && wordCount < filteredWords.size,
                                contentPadding = ButtonDefaults.TextButtonContentPadding
                            ) { Text("+", fontSize = 20.sp) }
                        }
                    }
                }

                Text("Você terá 6 erros por palavra. Acentos contam como a mesma letra-base.", color = Muted, fontSize = 13.sp)
                Button(
                    onClick = {
                        val chosen = filteredWords.shuffled().take(wordCount)
                        onStart(playerName.trim(), chosen, filterDescription)
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    enabled = playerName.isNotBlank() && filteredWords.isNotEmpty() && wordCount <= filteredWords.size,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoardRed)
                ) {
                    Text("COMEÇAR PARTIDA", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
            }
        }
        HighScoreBoard(highScores)
        Text(
            "520 palavras • 20 para cada letra • sem internet",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = Ink.copy(alpha = 0.76f),
            fontSize = 13.sp
        )
    }
}

@Composable
private fun GameScreen(
    session: GameSession,
    onGuess: (Char) -> Unit,
    onNext: () -> Unit,
    onQuit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HeaderBanner(subtitle = "Sua vez, ${session.playerName}!")

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Palavra ${session.currentIndex + 1} de ${session.words.size}", color = Ink, fontWeight = FontWeight.Bold)
            Text("Acertos ${session.wins}", color = TileGreen, fontWeight = FontWeight.Bold)
        }
        Text("Filtro: ${session.filterDescription}", color = Muted, fontSize = 13.sp)

        Card(colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Adivinhe a palavra", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    session.currentWord.forEachIndexed { index, char ->
                        if (char.isWhitespace()) {
                            Spacer(Modifier.width(10.dp))
                        } else if (char == '-') {
                            Text("–", modifier = Modifier.padding(horizontal = 3.dp), fontSize = 24.sp, color = Ink)
                        } else {
                            val normalized = normalizeWord(char.toString()).firstOrNull()
                            val revealed = session.outcome != WordOutcome.PLAYING || (normalized != null && normalized in session.guessedLetters)
                            Surface(
                                modifier = Modifier.padding(horizontal = 2.dp).defaultMinSize(minWidth = 29.dp, minHeight = 42.dp),
                                color = if (revealed) TileGreen.copy(alpha = 0.13f) else Cream,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 5.dp)) {
                                    AnimatedContent(
                                        targetState = revealed,
                                        transitionSpec = {
                                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.65f)) togetherWith fadeOut(tween(90))
                                        },
                                        label = "reveal-letter-$index"
                                    ) { isRevealed ->
                                        Text(
                                            if (isRevealed) char.uppercaseChar().toString() else "_",
                                            fontSize = 23.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isRevealed) TileGreen else Ink
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(22.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HangmanDrawing(session.mistakes, Modifier.size(112.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Erros: ${session.mistakes} / $MAX_MISTAKES", color = Ink, fontWeight = FontWeight.Bold)
                    Text("Use as peças do brinquedo e marque aqui cada letra chamada.", color = Muted, fontSize = 13.sp)
                    Text("Letras usadas", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(
                        session.guessedLetters.sorted().joinToString("  ").ifBlank { "Nenhuma ainda" },
                        color = BoardRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        if (session.outcome == WordOutcome.PLAYING) {
            Text("Toque em uma letra", color = Ink, fontWeight = FontWeight.Bold)
            LetterKeyboard(session.guessedLetters, session.currentWord, onGuess)
        } else {
            val won = session.outcome == WordOutcome.WON
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(240)) + slideInVertically { it / 4 } + scaleIn(initialScale = 0.94f)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (won) TileGreen.copy(alpha = 0.13f) else TileYellow.copy(alpha = 0.28f)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (won) "Muito bem, palavra descoberta!" else "Fim das tentativas!", color = if (won) TileGreen else Ink, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        if (!won) Text("A palavra era: ${session.currentWord.uppercase(Locale("pt", "BR"))}", color = Ink, fontWeight = FontWeight.SemiBold)
                        Button(
                            onClick = onNext,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BoardRed)
                        ) {
                            Text(if (session.currentIndex == session.words.lastIndex) "VER MEU RESULTADO" else "PRÓXIMA PALAVRA", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        OutlinedButton(onClick = onQuit, modifier = Modifier.fillMaxWidth()) {
            Text("Encerrar partida", color = BoardRed)
        }
    }
}

@Composable
private fun LetterKeyboard(guessed: Set<Char>, word: String, onGuess: (Char) -> Unit) {
    val normalized = normalizeWord(word)
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        ('A'..'Z').toList().chunked(7).forEach { rowLetters ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowLetters.forEach { letter ->
                    val used = letter in guessed
                    val correct = letter in normalized
                    LetterTile(
                        letter = letter,
                        selected = used,
                        enabled = !used,
                        onClick = { onGuess(letter) },
                        modifier = Modifier.weight(1f),
                        usedCorrectly = correct
                    )
                }
                repeat(7 - rowLetters.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun LetterTile(
    letter: Char,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    usedCorrectly: Boolean? = null
) {
    val base = if ((letter.code - 'A'.code) % 2 == 0) TileGreen else TileYellow
    val face = when {
        compact && selected -> BoardRed
        !enabled && usedCorrectly == true -> TileGreen.copy(alpha = 0.35f)
        !enabled && usedCorrectly == false -> BoardRed.copy(alpha = 0.22f)
        selected -> base.copy(alpha = 0.5f)
        else -> base
    }
    val animatedFace by animateColorAsState(face, animationSpec = tween(180), label = "tile-color-$letter")
    val tileScale by animateFloatAsState(
        targetValue = if (compact && selected) 1.08f else if (!enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow),
        label = "tile-scale-$letter"
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.then(if (compact) Modifier.size(38.dp) else Modifier.height(43.dp))
            .graphicsLayer { scaleX = tileScale; scaleY = tileScale },
        shape = RoundedCornerShape(if (compact) 10.dp else 11.dp),
        color = animatedFace,
        shadowElevation = if (selected || !enabled) 0.dp else 2.dp,
        contentColor = if (compact && selected) White else if (base == TileYellow) Ink else White
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(letter.toString(), fontWeight = FontWeight.ExtraBold, fontSize = if (compact) 16.sp else 18.sp)
        }
    }
}

@Composable
private fun ResultsScreen(session: GameSession, highScores: List<HighScore>, onNewGame: () -> Unit) {
    val wordsCounted = session.scoredWordsCount
    val percentage = if (wordsCounted == 0) 0.0 else session.wins * 100.0 / wordsCounted
    val formatted = String.format(Locale("pt", "BR"), "%.1f", percentage)
    Column(
        modifier = Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        HeaderBanner(subtitle = "Partida encerrada")
        Card(colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(24.dp)) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Placar de ${session.playerName}", color = Ink, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("$formatted%", color = BoardRed, fontWeight = FontWeight.Black, fontSize = 52.sp)
                Text("das palavras foram descobertas", color = Muted, textAlign = TextAlign.Center)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ScoreTile("Vitórias", session.wins.toString(), TileGreen, Modifier.weight(1f))
                    ScoreTile("Não descobertas", (wordsCounted - session.wins).coerceAtLeast(0).toString(), TileYellow, Modifier.weight(1f))
                    ScoreTile("Jogadas", wordsCounted.toString(), BoardRed, Modifier.weight(1f))
                }
                Surface(color = Cream, shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Filtro usado", fontWeight = FontWeight.Bold, color = Ink)
                        Text(session.filterDescription, color = Muted)
                    }
                }
                Text("Boa brincadeira, ${session.playerName}!", color = Ink, textAlign = TextAlign.Center)
            }
        }
        HighScoreBoard(highScores)
        Button(
            onClick = onNewGame,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BoardRed)
        ) { Text("NOVA PARTIDA", fontWeight = FontWeight.ExtraBold) }
    }
}

@Composable
private fun HighScoreBoard(scores: List<HighScore>) {
    Card(colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("PLACAR • TOP 10", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
            Text("Melhores porcentagens de palavras descobertas", color = Muted, fontSize = 13.sp)
            if (scores.isEmpty()) {
                Text("Ainda sem pontuações. Termine uma partida para entrar no placar!", color = Muted, fontSize = 14.sp)
            } else {
                scores.take(10).forEachIndexed { index, score ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(30.dp),
                            color = if (index == 0) TileYellow else Cream,
                            shape = CircleShape
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${index + 1}", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(score.playerName, color = Ink, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${score.wins} de ${score.totalWords} palavras", color = Muted, fontSize = 12.sp)
                        }
                        Text(
                            String.format(Locale("pt", "BR"), "%.1f%%", score.percentage),
                            color = BoardRed,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = accent.copy(alpha = 0.14f), shape = RoundedCornerShape(15.dp)) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp)
            Text(label, color = Ink, textAlign = TextAlign.Center, fontSize = 11.sp)
        }
    }
}

@Composable
private fun HeaderBanner(subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(BoardRed).padding(horizontal = 17.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(color = White, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(46.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = "Mascote Toteti Forca",
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        Column {
            Text("TOTETI FORCA", color = White, fontWeight = FontWeight.Black, letterSpacing = 1.3.sp, fontSize = 20.sp)
            Text(subtitle, color = White.copy(alpha = 0.9f), fontSize = 13.sp)
        }
    }
}

@Composable
private fun HangmanDrawing(mistakes: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val color = Ink
        val stroke = 5.dp.toPx()
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(color, androidx.compose.ui.geometry.Offset(x1, y1), androidx.compose.ui.geometry.Offset(x2, y2), strokeWidth = stroke, cap = StrokeCap.Round)
        }
        val baseY = size.height * 0.88f
        val poleX = size.width * 0.2f
        line(size.width * 0.08f, baseY, size.width * 0.72f, baseY)
        line(poleX, baseY, poleX, size.height * 0.1f)
        line(poleX, size.height * 0.1f, size.width * 0.68f, size.height * 0.1f)
        line(size.width * 0.68f, size.height * 0.1f, size.width * 0.68f, size.height * 0.22f)
        if (mistakes >= 1) drawCircle(color, radius = size.width * 0.09f, center = androidx.compose.ui.geometry.Offset(size.width * 0.68f, size.height * 0.31f), style = Stroke(width = stroke))
        if (mistakes >= 2) line(size.width * 0.68f, size.height * 0.40f, size.width * 0.68f, size.height * 0.62f)
        if (mistakes >= 3) line(size.width * 0.68f, size.height * 0.45f, size.width * 0.52f, size.height * 0.55f)
        if (mistakes >= 4) line(size.width * 0.68f, size.height * 0.45f, size.width * 0.84f, size.height * 0.55f)
        if (mistakes >= 5) line(size.width * 0.68f, size.height * 0.62f, size.width * 0.54f, size.height * 0.80f)
        if (mistakes >= 6) line(size.width * 0.68f, size.height * 0.62f, size.width * 0.82f, size.height * 0.80f)
    }
}

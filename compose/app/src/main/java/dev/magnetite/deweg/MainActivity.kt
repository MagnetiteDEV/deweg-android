package dev.magnetite.deweg

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.deweg_ffi.GroupInfo
import uniffi.deweg_ffi.QuestionInfo
import uniffi.deweg_ffi.SectionInfo
import uniffi.deweg_ffi.WordInfo
import uniffi.deweg_ffi.dueWords
import uniffi.deweg_ffi.grade
import uniffi.deweg_ffi.groups
import uniffi.deweg_ffi.quiz
import uniffi.deweg_ffi.searchWords
import uniffi.deweg_ffi.sections
import uniffi.deweg_ffi.words
import java.io.File
import java.time.LocalDate
import java.util.Locale

private val LightColors = lightColorScheme(
    primary = Color(0xFF0E6B4A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEEDD),
    onPrimaryContainer = Color(0xFF06301F),
    background = Color(0xFFF7F5F0),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1B17),
    onSurfaceVariant = Color(0xFF5B574C),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6FD3A7),
    onPrimary = Color(0xFF06301F),
    primaryContainer = Color(0xFF0E4A32),
    onPrimaryContainer = Color(0xFFCDEEDD),
    background = Color(0xFF121110),
    surface = Color(0xFF1E1D1A),
    onSurface = Color(0xFFF2EFE7),
    onSurfaceVariant = Color(0xFFB8B2A4),
    error = Color(0xFFF2B8B5),
)

// Liquid-glass tokens: translucent surfaces over a static gradient backdrop.
// No backdrop blur is used, so scrolling and animations stay cheap.
@Composable
private fun glassSurface(alpha: Float = 0.58f): Color =
    MaterialTheme.colorScheme.surface.copy(alpha = alpha)

@Composable
private fun glassBorder(): BorderStroke {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val top = if (dark) 0.45f else 0.9f
    return BorderStroke(
        1.dp,
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = top),
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = top * 0.55f),
            ),
        ),
    )
}

@Composable
private fun GlassBackdrop() {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val base = if (dark) {
        Brush.verticalGradient(listOf(Color(0xFF101613), Color(0xFF0C100E), Color(0xFF141210)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF3F7F0), Color(0xFFF7F5F0), Color(0xFFF4EEE3)))
    }
    val glowA = if (dark) Color(0xFF2E7D5B).copy(alpha = 0.30f) else Color(0xFF7FC8A4).copy(alpha = 0.38f)
    val glowB = if (dark) Color(0xFF8A6D3B).copy(alpha = 0.24f) else Color(0xFFF2C879).copy(alpha = 0.34f)
    val glowC = if (dark) Color(0xFF3B5B8A).copy(alpha = 0.20f) else Color(0xFF9DB8E8).copy(alpha = 0.28f)
    Box(modifier = Modifier.fillMaxSize().background(base)) {
        Box(
            modifier = Modifier.size(340.dp).align(Alignment.TopStart)
                .background(Brush.radialGradient(listOf(glowA, Color.Transparent))),
        )
        Box(
            modifier = Modifier.size(300.dp).align(Alignment.CenterEnd)
                .background(Brush.radialGradient(listOf(glowB, Color.Transparent))),
        )
        Box(
            modifier = Modifier.size(280.dp).align(Alignment.BottomStart)
                .background(Brush.radialGradient(listOf(glowC, Color.Transparent))),
        )
    }
}

private fun faDigits(n: Int): String =
    n.toString().map { c -> if (c.isDigit()) "۰۱۲۳۴۵۶۷۸۹"[c - '0'] else c }.joinToString("")

private sealed interface Screen {
    data object Home : Screen
    data object Learn : Screen
    data object Practice : Screen
    data object Progress : Screen
    data class Groups(val section: SectionInfo) : Screen
    data class Words(val section: SectionInfo, val group: GroupInfo) : Screen
    data class Cards(val title: String, val sec: String, val items: List<WordInfo>, val back: Screen = Screen.Home) : Screen
    data class Quiz(val section: SectionInfo, val group: GroupInfo, val back: Screen = Screen.Home) : Screen
    data object Review : Screen
}

/** Top-level tab a screen belongs to, for bottom-bar selection. */
private fun tabOf(screen: Screen): Screen = when (screen) {
    is Screen.Home -> Screen.Home
    is Screen.Learn, is Screen.Groups, is Screen.Words -> Screen.Learn
    is Screen.Practice, is Screen.Cards, is Screen.Quiz -> Screen.Practice
    is Screen.Review -> Screen.Review
    is Screen.Progress -> Screen.Progress
}

/** Where the back button goes from a screen. */
private fun backOf(screen: Screen): Screen = when (screen) {
    is Screen.Groups -> Screen.Learn
    is Screen.Words -> Screen.Groups(screen.section)
    is Screen.Cards -> screen.back
    is Screen.Quiz -> screen.back
    is Screen.Review, is Screen.Learn, is Screen.Practice, is Screen.Progress -> Screen.Home
    Screen.Home -> Screen.Home
}

/** Practical everyday topics shown on Home, each opening one new group. */
private data class Topic(val emoji: String, val fa: String, val secKey: String, val groupId: String)

private val practicalTopics = listOf(
    Topic("🛒", "خرید", "a1", "16"),
    Topic("🩺", "دکتر", "a1", "17"),
    Topic("🚆", "سفر", "a2", "16"),
    Topic("💼", "کار", "b1", "17"),
    Topic("🏛️", "اداره", "a2", "18"),
    Topic("💬", "گفت‌وگو", "b1", "21"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val dark = androidx.compose.foundation.isSystemInDarkTheme()
            MaterialTheme(colorScheme = if (dark) DarkColors else LightColors) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(modifier = Modifier.fillMaxSize()) { App() }
                }
            }
        }
    }
}

@Composable
private fun rememberTts(): (String) -> Unit {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) tts?.language = Locale.GERMAN
        }
        tts = engine
        onDispose { engine.shutdown() }
    }
    return { text ->
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "deweg")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun App() {
    val context = LocalContext.current
    val storeFile = remember { File(context.filesDir, "progress.json") }
    var storeJson by remember { mutableStateOf(if (storeFile.exists()) storeFile.readText() else "") }
    val today = remember { LocalDate.now().toEpochDay() }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    val speak = rememberTts()

    fun save(json: String) {
        storeJson = json
        storeFile.writeText(json)
    }

    val totalDue = remember(storeJson) {
        sections(storeJson, today).sumOf { it.due.toInt() }
    }

    BackHandler(enabled = screen !is Screen.Home) {
        screen = backOf(screen)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GlassBackdrop()
        Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = glassSurface(0.55f)),
                title = {
                    Text(
                        when (val s = screen) {
                            Screen.Home -> "DEweg"
                            Screen.Learn -> "یادگیری"
                            Screen.Practice -> "تمرین"
                            Screen.Progress -> "پیشرفت"
                            is Screen.Groups -> "سطح ${s.section.title}"
                            is Screen.Words -> s.group.fa.ifEmpty { s.group.de }
                            is Screen.Cards -> s.title
                            is Screen.Quiz -> "آزمون"
                            Screen.Review -> "مرور امروز"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    if (screen !is Screen.Home) {
                        IconButton(onClick = { screen = backOf(screen) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                        }
                    }
                },
            )
        },
        bottomBar = {
            val tab = tabOf(screen)
            NavigationBar(containerColor = glassSurface(0.62f), tonalElevation = 0.dp) {
                NavigationBarItem(
                    selected = tab is Screen.Home,
                    onClick = { screen = Screen.Home },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("خانه") },
                )
                NavigationBarItem(
                    selected = tab is Screen.Learn,
                    onClick = { screen = Screen.Learn },
                    icon = { Icon(Icons.Filled.School, contentDescription = null) },
                    label = { Text("یادگیری") },
                )
                NavigationBarItem(
                    selected = tab is Screen.Practice,
                    onClick = { screen = Screen.Practice },
                    icon = { Icon(Icons.Filled.Quiz, contentDescription = null) },
                    label = { Text("تمرین") },
                )
                NavigationBarItem(
                    selected = tab is Screen.Review,
                    onClick = { screen = Screen.Review },
                    icon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
                    label = { Text("مرور") },
                    enabled = totalDue > 0,
                )
                NavigationBarItem(
                    selected = tab is Screen.Progress,
                    onClick = { screen = Screen.Progress },
                    icon = { Icon(Icons.Filled.BarChart, contentDescription = null) },
                    label = { Text("پیشرفت") },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val s = screen) {
                Screen.Home -> HomeScreen(
                    storeJson, today,
                    onSection = { screen = Screen.Groups(it) },
                    onCards = { title, sec, items -> screen = Screen.Cards(title, sec, items, Screen.Home) },
                    onTopic = { sec, group -> screen = Screen.Words(sec, group) },
                )
                Screen.Learn -> LearnScreen(storeJson, today) { screen = Screen.Groups(it) }
                Screen.Practice -> PracticeScreen(
                    storeJson, today,
                    onCards = { title, sec, items -> screen = Screen.Cards(title, sec, items, Screen.Practice) },
                    onQuiz = { sec, group -> screen = Screen.Quiz(sec, group, Screen.Practice) },
                )
                Screen.Progress -> ProgressScreen(storeJson, today)
                is Screen.Groups -> GroupsScreen(s.section, storeJson) { screen = Screen.Words(s.section, it) }
                is Screen.Words -> WordsScreen(
                    s.section, s.group, speak,
                    onCards = {
                        screen = Screen.Cards(
                            "فلش‌کارت", s.section.key,
                            words(s.section.key, s.group.id),
                            Screen.Words(s.section, s.group),
                        )
                    },
                    onQuiz = { screen = Screen.Quiz(s.section, s.group, Screen.Words(s.section, s.group)) },
                )
                is Screen.Cards -> CardsScreen(s.items, speak) { word, correct ->
                    save(grade(storeJson, s.sec, word.id, correct, today))
                }
                is Screen.Quiz -> QuizScreen(s.section, s.group) { wordId, correct ->
                    save(grade(storeJson, s.section.key, wordId, correct, today))
                }
                Screen.Review -> ReviewScreen(storeJson, today, speak) { sec, word, correct ->
                    save(grade(storeJson, sec, word.id, correct, today))
                }
            }
        }
        }
    }
}

@Composable
private fun SectionCard(sec: SectionInfo, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = glassSurface()),
        border = glassBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(sec.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (sec.due > 0u) {
                    Text(
                        "${faDigits(sec.due.toInt())} مرور",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "${faDigits(sec.wordCount.toInt())} واژه در ${faDigits(sec.groupCount.toInt())} گروه",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            val done = sec.mastered.toFloat()
            val animatedProgress by animateFloatAsState(
                targetValue = if (sec.wordCount > 0u) done / sec.wordCount.toFloat() else 0f,
                animationSpec = tween(500),
                label = "progress",
            )
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "یادگرفته‌شده: ${faDigits(sec.mastered.toInt())} از ${faDigits(sec.wordCount.toInt())}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HomeScreen(
    storeJson: String,
    today: Long,
    onSection: (SectionInfo) -> Unit,
    onCards: (String, String, List<WordInfo>) -> Unit,
    onTopic: (SectionInfo, GroupInfo) -> Unit,
) {
    val list = remember(storeJson) { sections(storeJson, today) }
    val totalDue = list.sumOf { it.due.toInt() }
    val heroSec = list.maxByOrNull { it.due.toInt() }?.takeIf { it.due > 0u }
        ?: list.firstOrNull { it.mastered < it.wordCount }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("یادگیری واژگان آلمانی", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "سطح را انتخاب کن و با فلش‌کارت و آزمون تمرین کن.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        }
        if (heroSec != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    ),
                    border = glassBorder(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (totalDue > 0) "ادامه یادگیری" else "از اینجا شروع کن",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (totalDue > 0) {
                                "${faDigits(totalDue)} واژه برای مرور امروز داری."
                            } else {
                                "سطح ${heroSec.title} را ادامه بده."
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (totalDue > 0) {
                                    val due = dueWords(heroSec.key, storeJson, today)
                                    onCards("مرور امروز", heroSec.key, due)
                                } else {
                                    onSection(heroSec)
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Text(if (totalDue > 0) "شروع مرور" else "ادامه بده")
                        }
                    }
                }
            }
        }
        item {
            Text("موضوعات کاربردی", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                practicalTopics.forEach { topic ->
                    Card(
                        modifier = Modifier.clickable {
                            val sec = list.firstOrNull { it.key == topic.secKey } ?: return@clickable
                            val group = groups(topic.secKey, storeJson).firstOrNull { it.id == topic.groupId }
                                ?: return@clickable
                            onTopic(sec, group)
                        },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = glassSurface()),
                        border = glassBorder(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(topic.emoji, fontSize = 26.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(topic.fa, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        items(list, key = { it.key }) { sec ->
            SectionCard(sec) { onSection(sec) }
        }
    }
}

@Composable
private fun LearnScreen(storeJson: String, today: Long, onSection: (SectionInfo) -> Unit) {
    val list = remember(storeJson) { sections(storeJson, today) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("یادگیری", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "سطح را انتخاب کن، بعد گروه و واژه‌ها.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        }
        items(list, key = { it.key }) { sec ->
            SectionCard(sec) { onSection(sec) }
        }
    }
}

@Composable
private fun PracticeScreen(
    storeJson: String,
    today: Long,
    onCards: (String, String, List<WordInfo>) -> Unit,
    onQuiz: (SectionInfo, GroupInfo) -> Unit,
) {
    val list = remember(storeJson) { sections(storeJson, today) }
    val allGroup = GroupInfo("", "", "همه واژه‌ها", "🎯", 0u, 0u)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("تمرین", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "برای هر سطح فلش‌کارت بزن یا آزمون بده.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        }
        items(list, key = { it.key }) { sec ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = glassSurface()),
                border = glassBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(sec.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${faDigits(sec.wordCount.toInt())} واژه",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onCards("فلش‌کارت ${sec.title}", sec.key, words(sec.key, "")) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                        ) { Text("فلش‌کارت") }
                        OutlinedButton(
                            onClick = { onQuiz(sec, allGroup) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            border = glassBorder(),
                        ) { Text("آزمون") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressScreen(storeJson: String, today: Long) {
    val list = remember(storeJson) { sections(storeJson, today) }
    val totalWords = list.sumOf { it.wordCount.toInt() }
    val totalMastered = list.sumOf { it.mastered.toInt() }
    val totalDue = list.sumOf { it.due.toInt() }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("پیشرفت", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "در مجموع ${faDigits(totalMastered)} از ${faDigits(totalWords)} واژه را یاد گرفته‌ای." +
                    if (totalDue > 0) " ${faDigits(totalDue)} واژه برای مرور داری." else "",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        }
        items(list, key = { it.key }) { sec ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = glassSurface()),
                border = glassBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(sec.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        if (sec.due > 0u) {
                            Text(
                                "${faDigits(sec.due.toInt())} مرور",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "یادگرفته‌شده: ${faDigits(sec.mastered.toInt())} از ${faDigits(sec.wordCount.toInt())} واژه",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "در حال یادگیری: ${faDigits(sec.learning.toInt())} واژه",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    val animatedProgress by animateFloatAsState(
                        targetValue = if (sec.wordCount > 0u) sec.mastered.toFloat() / sec.wordCount.toFloat() else 0f,
                        animationSpec = tween(500),
                        label = "progress",
                    )
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupsScreen(section: SectionInfo, storeJson: String, onGroup: (GroupInfo) -> Unit) {
    val list = remember(storeJson) { groups(section.key, storeJson) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(list, key = { it.id }) { g ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onGroup(g) },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = glassSurface()),
                border = glassBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(g.emoji, fontSize = 24.sp)
                    Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                        Text(g.fa.ifEmpty { g.de }, fontWeight = FontWeight.SemiBold)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                g.de,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start,
                            )
                        }
                    }
                    Text(
                        "${faDigits(g.seen.toInt())}/${faDigits(g.wordCount.toInt())}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun WordsScreen(
    section: SectionInfo,
    group: GroupInfo,
    speak: (String) -> Unit,
    onCards: () -> Unit,
    onQuiz: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<WordInfo?>(null) }
    val list = remember(query) {
        if (query.isBlank()) words(section.key, group.id) else searchWords(section.key, query)
    }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = onCards, modifier = Modifier.weight(1f), shape = RoundedCornerShape(18.dp)) { Text("فلش‌کارت") }
            OutlinedButton(onClick = onQuiz, modifier = Modifier.weight(1f), shape = RoundedCornerShape(18.dp), border = glassBorder()) { Text("آزمون") }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("جست‌وجوی واژه") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it.id }) { w ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { selected = w },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = glassSurface()),
                    border = glassBorder(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(w.word, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                            }
                            Text(w.meaning, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        }
                        IconButton(onClick = { speak(w.speech) }) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "تلفظ")
                        }
                    }
                }
            }
        }
    }
    selected?.let { w ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(w.word, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(w.meaning, fontSize = 17.sp)
                    if (w.extra.isNotEmpty()) Text("${w.extraLabel}: ${w.extra}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (w.syn.isNotEmpty()) Text("مترادف: ${w.syn}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (w.beispiel.isNotEmpty()) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(w.beispiel, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                        }
                    }
                    if (w.tarjomeh.isNotEmpty()) Text(w.tarjomeh, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(onClick = { speak(w.speech) }) { Text("تلفظ") }
            },
            dismissButton = {
                TextButton(onClick = { selected = null }) { Text("بستن") }
            },
        )
    }
}

@Composable
private fun CardsScreen(items: List<WordInfo>, speak: (String) -> Unit, onGrade: (WordInfo, Boolean) -> Unit) {
    var index by remember { mutableStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("واژه‌ای برای تمرین نیست.")
        }
        return
    }
    if (index >= items.size) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("تمرین تمام شد.", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("پیشرفتت ذخیره شد.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        return
    }
    val w = items[index]
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(220),
        label = "flip",
    )
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("${faDigits(index + 1)} از ${faDigits(items.size)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth().height(300.dp)
                .graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
                .clickable { flipped = !flipped },
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
            ),
            border = glassBorder(),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                if (rotation < 90f) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(w.word, fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                        Spacer(Modifier.height(10.dp))
                        IconButton(onClick = { speak(w.speech) }) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "تلفظ", modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("برای دیدن معنی روی کارت بزن.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.graphicsLayer { rotationY = 180f },
                    ) {
                        Text(w.meaning, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                        if (w.extra.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text("${w.extraLabel}: ${w.extra}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (w.beispiel.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(w.beispiel, textAlign = TextAlign.Center, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { onGrade(w, false); index++; flipped = false },
                modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(18.dp),
            ) {
                Icon(Icons.Filled.Close, contentDescription = null)
                Text(" بلد نیستم")
            }
            Button(
                onClick = { onGrade(w, true); index++; flipped = false },
                modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(18.dp),
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Text(" بلدم")
            }
        }
    }
}

@Composable
private fun QuizScreen(section: SectionInfo, group: GroupInfo, onAnswer: (String, Boolean) -> Unit) {
    val questions: List<QuestionInfo> = remember {
        quiz(section.key, group.id, System.currentTimeMillis().toULong())
    }
    var index by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableStateOf(0) }
    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("برای این گروه آزمون ساخته نشد.")
        }
        return
    }
    if (index >= questions.size) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("نتیجه آزمون", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "${faDigits(score)} پاسخ درست از ${faDigits(questions.size)} پرسش",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }
    val q = questions[index]
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text("${faDigits(index + 1)} از ${faDigits(questions.size)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text(q.prompt, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(20.dp))
        q.options.forEachIndexed { i, opt ->
            val isPicked = picked == i
            val isCorrect = i == q.correctIndex.toInt()
            val container = when {
                picked == null -> glassSurface()
                isCorrect -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                isPicked -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
                else -> glassSurface()
            }
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                    .clickable(enabled = picked == null) {
                        picked = i
                        val ok = isCorrect
                        if (ok) score++
                        onAnswer(q.wordId, ok)
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = container),
                border = glassBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                if (q.ltrOptions) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(opt, modifier = Modifier.fillMaxWidth().padding(16.dp), textAlign = TextAlign.Start)
                    }
                } else {
                    Text(opt, modifier = Modifier.padding(16.dp))
                }
            }
        }
        if (picked != null) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { index++; picked = null },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(18.dp),
            ) { Text("پرسش بعدی") }
        }
    }
}

@Composable
private fun ReviewScreen(
    storeJson: String,
    today: Long,
    speak: (String) -> Unit,
    onGrade: (String, WordInfo, Boolean) -> Unit,
) {
    val due = remember(storeJson) {
        listOf("a1", "a2", "b1", "b2").flatMap { sec ->
            dueWords(sec, storeJson, today).map { sec to it }
        }
    }
    if (due.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("مروری برای امروز نداری.", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("از صفحه خانه یک سطح را تمرین کن.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        return
    }
    var index by remember { mutableStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    if (index >= due.size) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("مرور امروز تمام شد.", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        return
    }
    val (sec, w) = due[index]
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("${faDigits(index + 1)} از ${faDigits(due.size)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth().height(280.dp).clickable { flipped = !flipped },
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
            ),
            border = glassBorder(),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                if (!flipped) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(w.word, fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                        Spacer(Modifier.height(10.dp))
                        IconButton(onClick = { speak(w.speech) }) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "تلفظ", modifier = Modifier.size(30.dp))
                        }
                    }
                } else {
                    Text(w.meaning, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { onGrade(sec, w, false); index++; flipped = false },
                modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(18.dp),
            ) { Text("بلد نیستم") }
            Button(
                onClick = { onGrade(sec, w, true); index++; flipped = false },
                modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(18.dp),
            ) { Text("بلدم") }
        }
    }
}

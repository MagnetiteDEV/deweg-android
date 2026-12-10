package dev.magnetite.deweg

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.deweg_ffi.GroupInfo
import uniffi.deweg_ffi.QuestionInfo
import uniffi.deweg_ffi.SectionInfo
import uniffi.deweg_ffi.WordInfo
import uniffi.deweg_ffi.completeGroup
import uniffi.deweg_ffi.dueWords
import uniffi.deweg_ffi.grade
import uniffi.deweg_ffi.groups
import uniffi.deweg_ffi.quiz
import uniffi.deweg_ffi.searchWords
import uniffi.deweg_ffi.sections
import uniffi.deweg_ffi.setRepository
import uniffi.deweg_ffi.words
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

// PWA dark palette only (pwa-port-spec.md): the user rejected the bright
// pastel look. The app is always dark, in both system modes.
private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FC7B2),
    onPrimary = Color(0xFF06231C),
    primaryContainer = Color(0xFF234A3E),
    onPrimaryContainer = Color(0xFFCDEEDD),
    background = Color(0xFF131F24),
    surface = Color(0xFF1B2624),
    onSurface = Color(0xFFEEF4F1),
    onSurfaceVariant = Color(0xFFEEF4F1).copy(alpha = 0.72f),
    error = Color(0xFFDA9A8D),
    errorContainer = Color(0xFFA55448),
)

// PWA accent tokens.
private val AccentTeal = Color(0xFF8FC7B2)
private val AccentBlue = Color(0xFF8FB8CC)
private val AccentWarm = Color(0xFFD6AB7A)
private val MeaningGreen = Color(0xFFC4E6D7)
// Duolingo-style chunky palette (v3.5.0); bottom greens deliberately
// deeper than Duolingo's bright #58CC02 at the user's request.
private val DuoGreen = Color(0xFF2E9E4F)
private val DuoGreenDark = Color(0xFF1F7A3D)
private val DuoYellow = Color(0xFFFFC800)
private val DuoYellowDark = Color(0xFFE0A800)
private val DuoLocked = Color(0xFF37464F)
private val DuoLockedDark = Color(0xFF2B383F)
// learn-deutsch gender colour coding: der blue, die red, das green.
private val ArticleDer = Color(0xFF6FA8FF)
private val ArticleDie = Color(0xFFFF7A8A)
private val ArticleDas = Color(0xFF57CC7A)
private val PrimaryGradient = Brush.linearGradient(
    listOf(Color(0xFF2F7D6B).copy(alpha = 0.92f), Color(0xFF2E5F7A).copy(alpha = 0.92f)),
)
private val KnowGradient = Brush.linearGradient(
    listOf(Color(0xFF2F7D6B).copy(alpha = 0.95f), Color(0xFF276857).copy(alpha = 0.95f)),
)
private val DunnoGradient = Brush.linearGradient(
    listOf(Color(0xFFA55448).copy(alpha = 0.95f), Color(0xFF8C3E3A).copy(alpha = 0.95f)),
)

/** Per-level tag gradients from the PWA spec. */
private fun levelTagBrush(key: String): Brush = when (key) {
    "a1" -> Brush.linearGradient(listOf(Color(0xFF2F7D6B), Color(0xFF276857)))
    "a2" -> Brush.linearGradient(listOf(Color(0xFF4A7D99), Color(0xFF2E5F7A)))
    "b1" -> Brush.linearGradient(listOf(Color(0xFFB07A3F), Color(0xFF9C5A33)))
    else -> Brush.linearGradient(listOf(Color(0xFF9A5F74), Color(0xFF7D475E)))
}

// Repository names (must match the native side) and persistence.
private const val PREFS_NAME = "deweg_prefs"
private const val KEY_REPO = "repository"
private const val REPO_CURRENT = "current"
private const val REPO_STARTEN_WIR = "starten-wir"
private const val PASS_RATIO = 0.8f

// Glass tokens (pwa-port-spec.md): translucent white fills over the static
// gradient backdrop. No backdrop blur is used anywhere, so scrolling and
// animations stay cheap.
private fun glassSurface(alpha: Float = 0.09f): Color = Color.White.copy(alpha = alpha)

private fun glassBorder(): BorderStroke {
    return BorderStroke(
        1.dp,
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.45f),
                Color.White.copy(alpha = 0.23f),
                Color.White.copy(alpha = 0.25f),
            ),
        ),
    )
}

/**
 * Glass container WITHOUT Material3 Card: Card's tonal-elevation overlay
 * (surfaceTint = light primary) renders as a glaring light rectangle
 * inside translucent containers on the dark theme (v3.5.0 screenshot).
 * A plain Box with the same glass fill + border has no overlay, so text
 * sits directly on the dark glass.
 */
@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    containerColor: Color = glassSurface(),
    border: BorderStroke = glassBorder(),
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .background(containerColor, shape)
            .border(border, shape)
            .clip(shape),
    ) { content() }
}

/**
 * Static 160° background gradient (#0E1817 → #132022 → #181A20 → #1C161C).
 * The PWA's blurred blobs and dot grain are deliberately OMITTED on Android
 * for RAM: no animated background, no per-frame recomposition.
 */
@Composable
private fun GlassBackdrop() {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val brush = remember(size) {
        val stops = listOf(
            0.0f to Color(0xFF131F24),
            0.45f to Color(0xFF16262C),
            0.78f to Color(0xFF142128),
            1.0f to Color(0xFF101A1F),
        )
        if (size.width > 0 && size.height > 0) {
            // 160° in CSS: from top-right toward bottom-left.
            Brush.linearGradient(
                *stops.toTypedArray(),
                start = Offset(size.width * 0.85f, 0f),
                end = Offset(size.width * 0.15f, size.height.toFloat()),
            )
        } else {
            Brush.verticalGradient(*stops.toTypedArray())
        }
    }
    Box(modifier = Modifier.fillMaxSize().onSizeChanged { size = it }.background(brush))
}

/** Progress track (glass-soft, 10dp) with the teal→blue gradient fill. */
@Composable
private fun GradientProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(1100),
        label = "bar",
    )
    Box(
        modifier = modifier.fillMaxWidth().height(10.dp)
            .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(999.dp))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)), RoundedCornerShape(999.dp)),
    ) {
        Box(
            Modifier.fillMaxWidth(animated).height(10.dp)
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF2F7D6B), Color(0xFF5B8FA8))),
                    RoundedCornerShape(999.dp),
                ),
        )
    }
}

/**
 * Generic extra line for a word. The FFI already folds label+value into
 * `extraLabel` via display_extra ("Plural: …", "Formen: …"); never render
 * "$extraLabel: $extra" or the label doubles.
 */
private fun extraDisplay(w: WordInfo): String = when {
    w.extraLabel.isNotEmpty() -> w.extraLabel
    w.extra.isNotEmpty() -> w.extra
    else -> ""
}

/**
 * Group title. In the Starten wir! repository groups are Lektionen:
 * "01 Super!" renders as «لکسیون ۱: Super!» (counts come from the FFI,
 * never hardcoded). In the current repository the Persian title is used.
 */
private fun groupTitle(g: GroupInfo, repo: String): String {
    if (repo != REPO_STARTEN_WIR) return g.fa.ifEmpty { g.de }
    val num = g.id.toIntOrNull() ?: return g.de
    val name = g.de.removePrefix(g.id).trim()
    return "لکسیون ${faDigits(num)}: $name"
}

private fun faDigits(n: Int): String =
    n.toString().map { c -> if (c.isDigit()) "۰۱۲۳۴۵۶۷۸۹"[c - '0'] else c }.joinToString("")

/**
 * German word with gender colour coding (learn-deutsch convention):
 * der = blue, die = red, das = green. Only the article prefix is
 * coloured, and only when the word actually starts with one
 * (WordInfo.word looks like "der Onkel" / "die Tante" / "geschieden").
 */
@Composable
private fun ArticleText(
    word: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    lineHeight: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
) {
    val article = listOf("der", "die", "das").firstOrNull { word.startsWith("$it ") }
    val annotated = remember(word) {
        buildAnnotatedString {
            when {
                word.startsWith("der/die ") -> {
                    withStyle(SpanStyle(color = ArticleDer)) { append("der") }
                    append("/")
                    withStyle(SpanStyle(color = ArticleDie)) { append("die") }
                    append(word.removePrefix("der/die"))
                }
                article != null -> {
                    val color = when (article) {
                        "der" -> ArticleDer
                        "die" -> ArticleDie
                        else -> ArticleDas
                    }
                    withStyle(SpanStyle(color = color)) { append(article) }
                    append(word.removePrefix(article))
                }
                else -> append(word)
            }
        }
    }
    Text(
        annotated,
        fontSize = fontSize,
        fontWeight = fontWeight,
        modifier = modifier,
        textAlign = textAlign,
        lineHeight = lineHeight,
    )
}

private sealed interface Screen {
    data object Home : Screen
    data object Learn : Screen
    data object Practice : Screen
    data object Progress : Screen
    data class Groups(val section: SectionInfo) : Screen
    data class Words(val section: SectionInfo, val group: GroupInfo) : Screen
    data class Cards(
        val title: String, val sec: String, val items: List<WordInfo>, val back: Screen = Screen.Home,
        val section: SectionInfo? = null, val group: GroupInfo? = null,
    ) : Screen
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
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Always the dark PWA palette (see DarkColors above).
            MaterialTheme(colorScheme = DarkColors) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                    LocalRippleConfiguration provides null,
                ) {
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
    var ready by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Only speak when German is actually available; a missing
                // voice pack must be a safe no-op, not wrong-language TTS.
                val result = engine?.setLanguage(Locale.GERMAN)
                ready = result != null &&
                    result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
        tts = engine
        onDispose { engine.shutdown() }
    }
    return { text ->
        if (ready) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "deweg")
    }
}

@Composable
private fun App() {
    val context = LocalContext.current
    val storeFile = remember { File(context.filesDir, "progress.json") }
    var storeJson by remember {
        mutableStateOf(
            if (storeFile.exists()) {
                val text = storeFile.readText()
                // Suspicious progress file: keep a .bak copy before any
                // save can overwrite it (native grade() also refuses to
                // overwrite unparseable JSON, returning it unchanged).
                if (text.isNotBlank() && !text.trimStart().startsWith("{")) {
                    runCatching { File(storeFile.parent, "progress.json.bak").writeText(text) }
                }
                text
            } else ""
        )
    }
    var today by remember { mutableStateOf(LocalDate.now().toEpochDay()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                today = LocalDate.now().toEpochDay()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val scope = rememberCoroutineScope()
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    val speak = rememberTts()

    // Active vocabulary repository, persisted in SharedPreferences.
    // Default "current" so existing users see no change.
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    var repo by remember { mutableStateOf(prefs.getString(KEY_REPO, REPO_CURRENT) ?: REPO_CURRENT) }
    // Gate: sections()/groups()/words() read the NATIVE active repository,
    // so the UI must wait until setRepository() has applied the choice.
    var repoReady by remember { mutableStateOf(false) }
    LaunchedEffect(repo) {
        setRepository(repo)
        repoReady = true
    }

    fun switchRepo(next: String) {
        if (next == repo) return
        repoReady = false
        prefs.edit().putString(KEY_REPO, next).apply()
        repo = next
        screen = Screen.Home
    }

    val saveMutex = remember { Mutex() }
    fun save(json: String) {
        // In-memory state updates synchronously (UI never races the disk);
        // writes are serialized with a Mutex (one shared tmp file) and
        // atomic (tmp + rename, checked, direct-write fallback).
        storeJson = json
        scope.launch(Dispatchers.IO) {
            saveMutex.withLock {
                val tmp = File(storeFile.parent, "progress.json.tmp")
                tmp.writeText(json)
                if (!tmp.renameTo(storeFile)) {
                    storeFile.writeText(json)
                    tmp.delete()
                }
            }
        }
    }

    val allSections = remember(storeJson, repo, repoReady, today) {
        if (!repoReady) emptyList() else sections(storeJson, today)
    }
    val totalDue = allSections.sumOf { it.due.toInt() }
    val totalMastered = allSections.sumOf { it.mastered.toInt() }
    val currentLevel = (allSections.firstOrNull { it.mastered < it.wordCount }
        ?: allSections.firstOrNull())?.key?.uppercase() ?: "A1"

    // Single streak: the core SRS streak (days with answers), exposed
    // per section by sections(); stale streaks already read as 0.
    val streak = allSections.maxOfOrNull { it.streak.toInt() } ?: 0

    BackHandler(enabled = screen !is Screen.Home) {
        screen = backOf(screen)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GlassBackdrop()
        if (!repoReady) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("در حال بارگذاری…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@Box
        }
        Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            val (title, subtitle) = when (val s = screen) {
                Screen.Home -> "DEweg" to "واژه‌آموز آلمانی"
                Screen.Learn -> "یادگیری" to "سطح را انتخاب کن، بعد گروه و واژه‌ها"
                Screen.Practice -> "تمرین" to "برای هر سطح فلش‌کارت بزن یا آزمون بده"
                Screen.Progress -> "پیشرفت" to "آمار یادگیری"
                is Screen.Groups -> "سطح ${s.section.title}" to
                    "${faDigits(s.section.wordCount.toInt())} واژه در ${faDigits(s.section.groupCount.toInt())} گروه"
                is Screen.Words -> groupTitle(s.group, repo) to "${faDigits(s.group.wordCount.toInt())} واژه"
                is Screen.Cards -> s.title to "${faDigits(s.items.size)} کارت"
                is Screen.Quiz -> "آزمون" to s.section.title
                Screen.Review -> "مرور امروز" to "${faDigits(totalDue)} واژه"
            }
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                if (screen is Screen.Home) {
                    DuoStatsBar(
                        level = currentLevel,
                        streak = streak,
                        xp = totalMastered * 10,
                        due = totalDue,
                    )
                } else {
                    TopBar(
                        title = title,
                        subtitle = subtitle,
                        due = totalDue,
                        showBack = true,
                        onBack = { screen = backOf(screen) },
                    )
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                FloatingNav(tab = tabOf(screen), totalDue = totalDue) { tab ->
                    screen = tab
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val s = screen) {
                Screen.Home -> HomeScreen(
                    allSections, storeJson, today, repo,
                    onSwitchRepo = ::switchRepo,
                    onSection = { screen = Screen.Groups(it) },
                    onCards = { title, sec, items -> screen = Screen.Cards(title, sec, items, Screen.Home) },
                    onTopic = { sec, group -> screen = Screen.Words(sec, group) },
                )
                Screen.Learn -> LearnScreen(allSections, repo, ::switchRepo) { screen = Screen.Groups(it) }
                Screen.Practice -> PracticeScreen(
                    allSections, repo,
                    onCards = { title, sec, items -> screen = Screen.Cards(title, sec, items, Screen.Practice) },
                    onQuiz = { sec, group -> screen = Screen.Quiz(sec, group, Screen.Practice) },
                )
                Screen.Progress -> ProgressScreen(allSections)
                is Screen.Groups -> GroupsScreen(s.section, storeJson, repo) { screen = Screen.Words(s.section, it) }
                is Screen.Words -> WordsScreen(
                    s.section, s.group, speak,
                    onCards = {
                        screen = Screen.Cards(
                            "فلش‌کارت", s.section.key,
                            words(s.section.key, s.group.id),
                            Screen.Words(s.section, s.group),
                            section = s.section, group = s.group,
                        )
                    },
                    onQuiz = { screen = Screen.Quiz(s.section, s.group, Screen.Words(s.section, s.group)) },
                )
                is Screen.Cards -> CardsScreen(
                    s.items, s.sec, speak,
                    onGrade = { word, correct ->
                        save(grade(storeJson, s.sec, word.id, correct, today))
                    },
                    onQuiz = if (s.section != null && s.group != null) {
                        { screen = Screen.Quiz(s.section, s.group, Screen.Words(s.section, s.group)) }
                    } else null,
                )
                is Screen.Quiz -> QuizScreen(
                    s.section, s.group,
                    onAnswer = { wordId, correct ->
                        save(grade(storeJson, s.section.key, wordId, correct, today))
                    },
                    onFinish = { passed ->
                        if (passed && s.group.id.isNotEmpty()) {
                            save(completeGroup(storeJson, s.section.key, s.group.id))
                        }
                    },
                    onNext = {
                        val next = groups(s.section.key, storeJson).firstOrNull { !it.completed }
                        screen = if (next != null) Screen.Words(s.section, next) else Screen.Home
                    },
                )
                Screen.Review -> ReviewScreen(storeJson, today, repo, speak) { sec, word, correct ->
                    save(grade(storeJson, sec, word.id, correct, today))
                }
            }
        }
        }
    }
}

/** Duolingo-style stats bar: level, real streak, XP from mastered words, due count. */
@Composable
private fun DuoStatsBar(level: String, streak: Int, xp: Int, due: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().height(52.dp)
            .background(glassSurface(0.10f), RoundedCornerShape(18.dp))
            .border(glassBorder(), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text("🇩🇪 $level", fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
        Text("🔥 ${faDigits(streak)}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFFFF9600))
        Text("⭐ ${faDigits(xp)}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = DuoYellow)
        Text("❤️ ${faDigits(due)}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFFFF6B6B))
    }
}

/** Glass top bar (PWA spec): DE avatar, title/subtitle, due pill. */
@Composable
private fun TopBar(title: String, subtitle: String, due: Int, showBack: Boolean, onBack: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        containerColor = glassSurface(0.12f),
        border = glassBorder(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showBack) {
                Box(
                    modifier = Modifier.size(40.dp).pressScale { onBack() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                }
            }
            Box(
                modifier = Modifier.size(48.dp)
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF2F7D6B), Color(0xFF2E5F7A))),
                        RoundedCornerShape(16.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text("DE", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
            }
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (due > 0) {
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(999.dp))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)), RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text("🔥 ${faDigits(due)}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

private data class NavTab(val screen: Screen, val icon: ImageVector, val label: String)

/**
 * Floating bottom nav (PWA spec): 999dp pill, max 608dp, sliding 20%-wide
 * teal-blue pill that moves .55s from the PHYSICAL RIGHT in RTL (tab 0
 * خانه at right). No backdrop blur; translucent fills only.
 */
@Composable
private fun FloatingNav(tab: Screen, totalDue: Int, onTab: (Screen) -> Unit) {
    val tabs = listOf(
        NavTab(Screen.Home, Icons.Filled.Home, "خانه"),
        NavTab(Screen.Learn, Icons.Filled.School, "یادگیری"),
        NavTab(Screen.Practice, Icons.Filled.Quiz, "تمرین"),
        NavTab(Screen.Review, Icons.Filled.Refresh, "مرور"),
        NavTab(Screen.Progress, Icons.Filled.BarChart, "پیشرفت"),
    )
    val index = when (tab) {
        is Screen.Home -> 0
        is Screen.Learn -> 1
        is Screen.Practice -> 2
        is Screen.Review -> 3
        else -> 4
    }
    val density = LocalDensity.current
    val animatedIndex by animateFloatAsState(
        targetValue = index.toFloat(),
        animationSpec = tween(550, easing = CubicBezierEasing(0.34f, 1.45f, 0.5f, 1f)),
        label = "navPill",
    )
    BoxWithConstraints(
        modifier = Modifier.widthIn(max = 608.dp).fillMaxWidth().padding(horizontal = 12.dp),
    ) {
        // Explicit tab width: maxWidth already excludes the outer 12dp
        // horizontal padding; only the inner 7dp x2 padding remains. The pill is placed
        // in forced LTR below (tabs reversed, خانه rightmost) because
        // Modifier.offset is mirrored in RTL — the old negative offset
        // moved the pill RIGHT off the bar edge (v3.5.0 screenshot).
        val tabWidthPx = with(density) { (maxWidth - 14.dp).toPx() / 5f }
        val pillOffsetPx = (4f - animatedIndex) * tabWidthPx
        // Explicit height: the indicator's fillMaxHeight() must never be
        // measured against the Scaffold bottomBar's full-screen height
        // (that stretched the pill over the whole screen in v3.4.0).
        Box(
            modifier = Modifier.fillMaxWidth().height(76.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.20f),
                            Color.White.copy(alpha = 0.07f),
                            Color.White.copy(alpha = 0.03f),
                        ),
                    ),
                    RoundedCornerShape(999.dp),
                )
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.18f),
                                Color.White.copy(alpha = 0.30f),
                            ),
                        ),
                    ),
                    RoundedCornerShape(999.dp),
                )
                .padding(7.dp),
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(modifier = Modifier.fillMaxWidth().height(62.dp)) {
                Box(
                    modifier = Modifier.width(with(density) { tabWidthPx.toDp() }).height(62.dp)
                        .align(Alignment.CenterStart)
                        .offset { IntOffset(pillOffsetPx.roundToInt(), 0) }
                        .background(
                            Brush.verticalGradient(
                                listOf(DuoGreen, DuoGreenDark),
                            ),
                            RoundedCornerShape(999.dp),
                        )
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)), RoundedCornerShape(999.dp)),
                )
                Row(modifier = Modifier.fillMaxWidth().selectableGroup()) {
                    tabs.asReversed().forEach { t ->
                        val i = tabs.indexOf(t)
                        val selected = i == index
                        val enabled = t.screen !is Screen.Review || totalDue > 0
                        Column(
                            modifier = Modifier.weight(1f)
                                .selectable(selected = selected, enabled = enabled, role = Role.Tab) { onTab(t.screen) }
                                .pressScale(enabled = enabled) { onTab(t.screen) }
                                .padding(vertical = 8.dp, horizontal = 2.dp)
                                .alpha(if (enabled) 1f else 0.45f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                t.icon,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp).graphicsLayer {
                                    if (selected) {
                                        translationY = -2.dp.toPx()
                                        scaleX = 1.14f
                                        scaleY = 1.14f
                                    }
                                },
                                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                t.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            }
        }
    }
}

/** Repository switcher: shown on Home and in Learn. */
@Composable
private fun RepoSwitcher(repo: String, totalWords: Int, onSwitch: (String) -> Unit) {
    Column {
        Text("مخزن واژه‌ها", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RepoChip(
                title = "مخزن فعلی",
                sub = if (repo == REPO_CURRENT) "${faDigits(totalWords)} واژه" else "A1 تا B2",
                selected = repo == REPO_CURRENT,
                onClick = { onSwitch(REPO_CURRENT) },
                modifier = Modifier.weight(1f),
            )
            RepoChip(
                title = "Starten wir!",
                sub = if (repo == REPO_STARTEN_WIR) "${faDigits(totalWords)} واژه · لکسیون" else "A1–B1 لکسیون + B2 Goethe",
                selected = repo == REPO_STARTEN_WIR,
                onClick = { onSwitch(REPO_STARTEN_WIR) },
                modifier = Modifier.weight(1f),
            )
        }
        if (repo == REPO_STARTEN_WIR) {
            Spacer(Modifier.height(6.dp))
            Text(
                "سطح B2 از مخزن فعلی است؛ Starten wir! جلد B2 ندارد.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RepoChip(title: String, sub: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                if (selected) PrimaryGradient else Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.06f)),
                ),
                RoundedCornerShape(22.dp),
            )
            .border(
                BorderStroke(1.dp, Color.White.copy(alpha = if (selected) 0.25f else 0.14f)),
                RoundedCornerShape(22.dp),
            )
            .pressScale { onClick() }
            .padding(horizontal = 17.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(sub, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun SectionCard(sec: SectionInfo, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth().pressScale { onClick() },
        shape = RoundedCornerShape(26.dp),
        containerColor = glassSurface(),
        border = glassBorder(),
    ) {
        Column(modifier = Modifier.padding(19.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Per-level tag (PWA spec): LTR, 900/21sp, per-level gradient.
                Box(
                    modifier = Modifier.background(levelTagBrush(sec.key), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            sec.key.uppercase(),
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
                if (sec.due > 0u) {
                    Text(
                        "${faDigits(sec.due.toInt())} مرور",
                        color = AccentTeal,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(sec.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "${faDigits(sec.wordCount.toInt())} واژه در ${faDigits(sec.groupCount.toInt())} گروه",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            GradientProgressBar(
                if (sec.wordCount > 0u) sec.mastered.toFloat() / sec.wordCount.toFloat() else 0f,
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


/**
 * Press feedback without ripple: slight scale-down while pressed, plus a
 * thin border when keyboard/TalkBack focused (indication=null removes the
 * default focus highlight, so focus must stay visible some other way).
 */
private fun Modifier.pressScale(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, label = "press")
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .border(
            BorderStroke(1.5.dp, if (focused) AccentTeal else Color.Transparent),
            RoundedCornerShape(16.dp),
        )
        .clickable(
            enabled = enabled,
            interactionSource = interaction,
            indication = null,
            onClick = onClick,
        )
}

/**
 * Duolingo-style chunky button: solid face over a darker bottom edge;
 * pressing translates the face down onto the edge. Fixed height, safe
 * inside LazyColumn items.
 */
@Composable
private fun ChunkyButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, secondary: Boolean = false) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(modifier = modifier.fillMaxWidth().height(62.dp)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(56.dp).offset(y = 6.dp)
                .background(if (secondary) Color(0xFF24343D) else DuoGreenDark, RoundedCornerShape(16.dp)),
        )
        Box(
            modifier = Modifier.fillMaxWidth().height(56.dp)
                .offset(y = if (pressed) 5.dp else 0.dp)
                .background(if (secondary) Color(0xFF37464F) else DuoGreen, RoundedCornerShape(16.dp))
                .clickable(interactionSource = interaction, indication = null) { onClick() },
            contentAlignment = Alignment.Center,
        ) {
            Text(text, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
        }
    }
}

/** Green unit banner with chunky bottom edge (current section + group). */
@Composable
private fun UnitBanner(section: SectionInfo, group: GroupInfo?, repo: String, onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(92.dp)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(86.dp).offset(y = 6.dp)
                .background(DuoGreenDark, RoundedCornerShape(18.dp)),
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(86.dp)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF35B45E), DuoGreen)),
                    RoundedCornerShape(18.dp),
                )
                .pressScale { onClick() }
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        section.key.uppercase(),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                    )
                }
                Text(
                    if (group != null) groupTitle(group, repo) else section.title,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                )
                if (group != null && group.fa.isNotEmpty() && repo == REPO_STARTEN_WIR) {
                    Text(group.fa, color = Color.White.copy(alpha = 0.88f), fontSize = 13.sp)
                }
            }
            Text(group?.emoji ?: "🇩🇪", fontSize = 34.sp)
        }
    }
}

/**
 * One zigzag path node: chunky circle with bottom edge. Completed =
 * green check, current = yellow star with gentle bobbing, upcoming =
 * grey lock (still tappable to browse).
 * Explicit heights only — nothing here may fill the list item.
 */
@Composable
private fun PathNode(
    group: GroupInfo,
    repo: String,
    state: Int, // 0 done, 1 current, 2 upcoming
    offsetDp: Int,
    onClick: () -> Unit,
) {
    val bob = if (state == 1) {
        val transition = rememberInfiniteTransition(label = "nodeBob")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "nodeBobY",
        )
        value
    } else {
        0f
    }
    val face = when (state) {
        0 -> DuoGreen
        1 -> DuoYellow
        else -> DuoLocked
    }
    val edge = when (state) {
        0 -> DuoGreenDark
        1 -> DuoYellowDark
        else -> DuoLockedDark
    }
    Column(
        modifier = Modifier.fillMaxWidth().height(128.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.offset(x = offsetDp.dp).width(96.dp).height(92.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (state == 1) {
                Box(
                    modifier = Modifier.offset(y = bob.dp)
                        .background(
                            Color.White,
                            RoundedCornerShape(10.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) {
                    Text(
                        "شروع کن",
                        color = DuoGreenDark,
                        fontSize = 12.sp, fontWeight = FontWeight.Black,
                    )
                }
            }
            Box(modifier = Modifier.offset(y = 26.dp).size(74.dp)) {
                Box(
                    modifier = Modifier.size(74.dp).offset(y = 7.dp)
                        .background(edge, CircleShape),
                )
                Box(
                    modifier = Modifier.size(74.dp).offset(y = bob.dp)
                        .background(face, CircleShape)
                        .pressScale { onClick() },
                    contentAlignment = Alignment.Center,
                ) {
                    when (state) {
                        0 -> Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp),
                        )
                        1 -> Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFF7A5200),
                            modifier = Modifier.size(34.dp),
                        )
                        else -> Icon(
                            Icons.Filled.Lock,
                            contentDescription = null,
                            tint = Color(0xFF8FA6B3),
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }
        }
        Text(
            groupTitle(group, repo),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (state == 2) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.offset(x = offsetDp.dp).widthIn(max = 200.dp),
        )
    }
}

@Composable
private fun HomeScreen(
    list: List<SectionInfo>,
    storeJson: String,
    today: Long,
    repo: String,
    onSwitchRepo: (String) -> Unit,
    onSection: (SectionInfo) -> Unit,
    onCards: (String, String, List<WordInfo>) -> Unit,
    onTopic: (SectionInfo, GroupInfo) -> Unit,
) {
    val totalDue = list.sumOf { it.due.toInt() }
    val heroSec = list.firstOrNull { it.mastered < it.wordCount } ?: list.firstOrNull()
    val pathGroups = remember(storeJson, repo, heroSec?.key) {
        if (heroSec == null) emptyList() else groups(heroSec.key, storeJson)
    }
    val currentIndex = pathGroups.indexOfFirst { !it.completed }
        .let { if (it < 0) pathGroups.lastIndex else it }
    val currentGroup = pathGroups.getOrNull(currentIndex)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (heroSec != null) {
            item {
                Column {
                    Spacer(Modifier.height(4.dp))
                    UnitBanner(heroSec, currentGroup, repo) { onSection(heroSec) }
                }
            }
            itemsIndexed(pathGroups, key = { _, g -> g.id }) { index, group ->
                val state = when {
                    group.completed -> 0
                    index == currentIndex -> 1
                    else -> 2
                }
                // Zigzag: 0, -56, -84, -56, 0, 56, 84, 56, ... (dp)
                val offsets = listOf(0, -56, -84, -56, 0, 56, 84, 56)
                PathNode(
                    group = group,
                    repo = repo,
                    state = state,
                    offsetDp = offsets[index % offsets.size],
                ) { onTopic(heroSec, group) }
            }
            item {
                ChunkyButton(
                    text = if (totalDue > 0) "ادامه یادگیری · مرور ${faDigits(totalDue)} واژه" else "ادامه یادگیری",
                    onClick = {
                        if (totalDue > 0) {
                            val dueSec = list.maxByOrNull { it.due.toInt() } ?: heroSec
                            onCards("مرور امروز", dueSec.key, dueWords(dueSec.key, storeJson, today))
                        } else if (currentGroup != null) {
                            onTopic(heroSec, currentGroup)
                        } else {
                            onSection(heroSec)
                        }
                    },
                )
            }
        }
        item { RepoSwitcher(repo, list.sumOf { it.wordCount.toInt() }, onSwitchRepo) }
        // Practical topics exist only in the current repository.
        if (repo == REPO_CURRENT) {
            item {
                Text("موضوعات کاربردی", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    practicalTopics.forEach { topic ->
                        GlassCard(
                            modifier = Modifier.pressScale {
                                val sec = list.firstOrNull { it.key == topic.secKey } ?: return@pressScale
                                val group = groups(topic.secKey, storeJson).firstOrNull { it.id == topic.groupId }
                                    ?: return@pressScale
                                onTopic(sec, group)
                            },
                            shape = RoundedCornerShape(22.dp),
                            containerColor = glassSurface(),
                            border = glassBorder(),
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
        }
        items(list, key = { it.key }) { sec ->
            SectionCard(sec) { onSection(sec) }
        }
    }
}

/** Gradient pill button (PWA spec): white text, 1px stroke, min height 44dp. */
@Composable
private fun GradientButton(
    text: String,
    brush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Box(
        modifier = modifier
            .background(brush, RoundedCornerShape(18.dp))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)), RoundedCornerShape(18.dp))
            .pressScale { onClick() }
            .padding(horizontal = 24.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(6.dp))
            }
            Text(text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun LearnScreen(list: List<SectionInfo>, repo: String, onSwitchRepo: (String) -> Unit, onSection: (SectionInfo) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("یادگیری", fontSize = 22.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(4.dp))
            Text(
                "سطح را انتخاب کن، بعد گروه و واژه‌ها.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        }
        item { RepoSwitcher(repo, list.sumOf { it.wordCount.toInt() }, onSwitchRepo) }
        items(list, key = { it.key }) { sec ->
            SectionCard(sec) { onSection(sec) }
        }
    }
}

@Composable
private fun PracticeScreen(
    list: List<SectionInfo>,
    repo: String,
    onCards: (String, String, List<WordInfo>) -> Unit,
    onQuiz: (SectionInfo, GroupInfo) -> Unit,
) {
    val allGroup = GroupInfo("", "", "همه واژه‌ها", "🎯", 0u, 0u, false)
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
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                containerColor = glassSurface(),
                border = glassBorder(),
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
                        ChunkyButton(
                            text = "فلش‌کارت",
                            onClick = { onCards("فلش‌کارت ${sec.title}", sec.key, words(sec.key, "")) },
                            modifier = Modifier.weight(1f),
                        )
                        ChunkyButton(
                            text = "آزمون",
                            onClick = { onQuiz(sec, allGroup) },
                            modifier = Modifier.weight(1f),
                            secondary = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressScreen(list: List<SectionInfo>) {
    val totalWords = list.sumOf { it.wordCount.toInt() }
    val totalMastered = list.sumOf { it.mastered.toInt() }
    val totalDue = list.sumOf { it.due.toInt() }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("پیشرفت", fontSize = 22.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(4.dp))
            Text(
                "در مجموع ${faDigits(totalMastered)} از ${faDigits(totalWords)} واژه را یاد گرفته‌ای." +
                    if (totalDue > 0) " ${faDigits(totalDue)} واژه برای مرور داری." else "",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        }
        item {
            // Stats grid (PWA spec): 3 glass stat cards.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("${faDigits(totalWords)}", "همه واژه‌ها", Modifier.weight(1f))
                StatCard("${faDigits(totalMastered)}", "یادگرفته‌شده", Modifier.weight(1f))
                StatCard("${faDigits(totalDue)}", "مرور امروز", Modifier.weight(1f))
            }
        }
        items(list, key = { it.key }) { sec ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                containerColor = glassSurface(),
                border = glassBorder(),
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
                                color = AccentTeal,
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
                    GradientProgressBar(
                        if (sec.wordCount > 0u) sec.mastered.toFloat() / sec.wordCount.toFloat() else 0f,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        containerColor = glassSurface(),
        border = glassBorder(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 19.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, fontSize = 25.sp, fontWeight = FontWeight.Black)
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun GroupsScreen(section: SectionInfo, storeJson: String, repo: String, onGroup: (GroupInfo) -> Unit) {
    val list = remember(section.key, storeJson, repo) { groups(section.key, storeJson) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(list, key = { it.id }) { g ->
            GlassCard(
                modifier = Modifier.fillMaxWidth().pressScale { onGroup(g) },
                shape = RoundedCornerShape(22.dp),
                containerColor = glassSurface(),
                border = glassBorder(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(g.emoji, fontSize = 24.sp)
                    Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                        if (repo == REPO_STARTEN_WIR) {
                            // «لکسیون ۱: Super!» + Persian lesson title, counts from FFI.
                            Text(groupTitle(g, repo), fontWeight = FontWeight.SemiBold)
                            if (g.fa.isNotEmpty()) {
                                Text(g.fa, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                            }
                        } else {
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
                    }
                    Text(
                        "${faDigits(g.mastered.toInt())}/${faDigits(g.wordCount.toInt())}",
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
    var query by remember(section.key, group.id) { mutableStateOf("") }
    var selected by remember(section.key, group.id) { mutableStateOf<WordInfo?>(null) }
    val list = remember(section.key, group.id, query) {
        if (query.isBlank()) words(section.key, group.id)
        else searchWords(section.key, group.id, query)
    }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ChunkyButton(text = "فلش‌کارت", onClick = onCards, modifier = Modifier.weight(1f))
            ChunkyButton(text = "آزمون", onClick = onQuiz, modifier = Modifier.weight(1f), secondary = true)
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
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (query.isBlank()) "${faDigits(list.size)} واژه"
                else "${faDigits(list.size)} نتیجه در این گروه",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
            )
            if (query.isNotEmpty()) {
                TextButton(onClick = { query = "" }) { Text("پاک کن") }
            }
        }
        Spacer(Modifier.height(4.dp))
        if (list.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("نتیجه‌ای در این گروه پیدا نشد.", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "جست‌وجو فقط داخل همین گروه است.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it.id }) { w ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth().pressScale { selected = w },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = glassSurface(),
                    border = glassBorder(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                ArticleText(
                                    w.word,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Text(w.meaning, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        }
                        Box(
                            modifier = Modifier.size(40.dp).pressScale { speak(w.speech) },
                            contentAlignment = Alignment.Center,
                        ) {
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
                    ArticleText(
                        w.word,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(w.meaning, fontSize = 17.sp)
                    val extra = extraDisplay(w)
                    if (extra.isNotEmpty()) Text(extra, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

/**
 * 3D flip flashcard (PWA spec): 364dp high, radius 34dp, flip .8s,
 * perspective 1400px, content swaps at the midpoint. The level badge sits
 * at the PHYSICAL top-right corner and the speak button at the PHYSICAL
 * top-left — never overlapping, never mirrored. The Persian meaning shows
 * on the FRONT under the German word, as a #C4E6D7 pill.
 */
@Composable
private fun Flashcard(w: WordInfo, level: String, flipped: Boolean, speak: (String) -> Unit, onFlip: () -> Unit) {
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(800, easing = CubicBezierEasing(0.3f, 1.25f, 0.4f, 1f)),
        label = "flip",
    )
    GlassCard(
        modifier = Modifier.fillMaxWidth().heightIn(min = 280.dp, max = 364.dp)
            .graphicsLayer { rotationY = rotation; cameraDistance = 1400f / density }
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { onFlip() },
        shape = RoundedCornerShape(34.dp),
        containerColor = glassSurface(0.14f),
        border = glassBorder(),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (rotation < 90f) {
                // FRONT (top → bottom): word, extra line, meaning pill, example, hint.
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)
                        .padding(top = 72.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.weight(1f))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        ArticleText(
                            w.word,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            lineHeight = 42.sp,
                        )
                    }
                    val extra = extraDisplay(w)
                    if (extra.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            extra,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentTeal,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.09f), RoundedCornerShape(999.dp))
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)), RoundedCornerShape(999.dp))
                            .padding(horizontal = 20.dp, vertical = 5.dp),
                    ) {
                        Text(
                            w.meaning,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MeaningGreen,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (w.beispiel.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                w.beispiel,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                lineHeight = 26.sp,
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "برای ترجمه‌ی مثال بزن",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                // BACK: counter-rotated so the text reads correctly.
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)
                        .padding(top = 72.dp, bottom = 20.dp)
                        .graphicsLayer { rotationY = 180f },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        w.meaning,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        lineHeight = 44.sp,
                    )
                    if (w.tarjomeh.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            w.tarjomeh,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 30.sp,
                        )
                    }
                    val extra = extraDisplay(w)
                    if (extra.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            extra,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentTeal,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "برگرد به لغت",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            // Physical corners (NOT mirrored): badge right, speak left.
            // The inner Box lives under an LTR provider so TopEnd/TopStart
            // are physical; align() needs the inner Box's scope to resolve.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (rotation < 90f) {
                        Box(
                            modifier = Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 20.dp),
                        ) { LevelBadge(level) }
                        Box(
                            modifier = Modifier.align(Alignment.TopStart)
                                .padding(top = 14.dp, start = 16.dp).size(48.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.06f)),
                                    ),
                                    RoundedCornerShape(999.dp),
                                )
                                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.23f)), RoundedCornerShape(999.dp))
                                .pressScale { speak(w.speech) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Filled.VolumeUp,
                                contentDescription = "تلفظ",
                                modifier = Modifier.size(21.dp),
                                tint = AccentTeal,
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 20.dp)
                                .graphicsLayer { rotationY = 180f },
                        ) { LevelBadge(level) }
                    }
                }
            }
        }
    }
}

/** Level badge: glass-strong pill, LTR 900/13sp, top-right corner. */
@Composable
private fun LevelBadge(level: String) {
    Box(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.23f)), RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(level, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
    }
}

@Composable
private fun CardsScreen(
    items: List<WordInfo>, secKey: String, speak: (String) -> Unit,
    onGrade: (WordInfo, Boolean) -> Unit, onQuiz: (() -> Unit)? = null,
) {
    val deckKey = "$secKey:${items.size}:${items.firstOrNull()?.id}:${items.lastOrNull()?.id}"
    var index by remember(deckKey) { mutableStateOf(0) }
    var flipped by remember(deckKey) { mutableStateOf(false) }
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
                if (onQuiz != null) {
                    Spacer(Modifier.height(20.dp))
                    ChunkyButton(text = "برو به آزمون", onClick = onQuiz)
                }
            }
        }
        return
    }
    val w = items[index]
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "کارت ${faDigits(index + 1)} از ${faDigits(items.size)}",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Flashcard(w, secKey.uppercase(), flipped, speak) { flipped = !flipped }
        Spacer(Modifier.height(20.dp))
        // RTL: first child at right — 'بلد نیستم' (red) right, 'بلدم' (green) left.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            GradientButton(
                text = "بلد نیستم",
                brush = DunnoGradient,
                onClick = { onGrade(w, false); index++; flipped = false },
                modifier = Modifier.weight(1f).height(52.dp),
                icon = Icons.Filled.Close,
            )
            GradientButton(
                text = "بلدم",
                brush = KnowGradient,
                onClick = { onGrade(w, true); index++; flipped = false },
                modifier = Modifier.weight(1f).height(52.dp),
                icon = Icons.Filled.Check,
            )
        }
    }
}

@Composable
private fun QuizScreen(
    section: SectionInfo, group: GroupInfo,
    onAnswer: (String, Boolean) -> Unit,
    onFinish: (Boolean) -> Unit,
    onNext: () -> Unit,
) {
    var sessionSeed by remember(section.key, group.id) {
        mutableStateOf(System.currentTimeMillis())
    }
    val questions: List<QuestionInfo> = remember(section.key, group.id, sessionSeed) {
        quiz(section.key, group.id, sessionSeed.toULong())
    }
    var index by remember(section.key, group.id, sessionSeed) { mutableStateOf(0) }
    var picked by remember(section.key, group.id, sessionSeed) { mutableStateOf<Int?>(null) }
    var score by remember(section.key, group.id, sessionSeed) { mutableStateOf(0) }
    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("برای این گروه آزمون ساخته نشد.")
        }
        return
    }
    if (index >= questions.size) {
        val passed = score >= questions.size * PASS_RATIO
        LaunchedEffect(Unit) { onFinish(passed) }
        Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (passed) "درس کامل شد! 🎉" else "کمی دیگر تمرین کن",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "${faDigits(score)} پاسخ درست از ${faDigits(questions.size)} پرسش",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(20.dp))
                if (passed) {
                    ChunkyButton(text = "درس بعدی", onClick = onNext)
                    Spacer(Modifier.height(10.dp))
                }
                ChunkyButton(
                    text = "آزمون دوباره",
                    onClick = { sessionSeed = System.currentTimeMillis() },
                    secondary = true,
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
                isCorrect -> Color(0xFF2F7D6B)
                isPicked -> Color(0xFFA55448)
                else -> glassSurface()
            }
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                    .pressScale(enabled = picked == null) {
                        picked = i
                        val ok = isCorrect
                        if (ok) score++
                        onAnswer(q.wordId, ok)
                    },
                shape = RoundedCornerShape(20.dp),
                containerColor = container,
                border = glassBorder(),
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
            ChunkyButton(text = "پرسش بعدی", onClick = { index++; picked = null })
        }
    }
}

@Composable
private fun ReviewScreen(
    storeJson: String,
    today: Long,
    repo: String,
    speak: (String) -> Unit,
    onGrade: (String, WordInfo, Boolean) -> Unit,
) {
    // Fixed session queue (v3.7.0): built ONCE per session from the
    // store snapshot at session start. Grading updates storeJson (and
    // persists progress) but must NOT rebuild/shift the active queue —
    // the old remember(storeJson) removed the just-answered card while
    // index++ also advanced, skipping the next card. A new queue is
    // built only on repo/day change or explicit restart.
    var sessionId by remember(repo, today) { mutableStateOf(0) }
    val due = remember(repo, today, sessionId) {
        listOf("a1", "a2", "b1", "b2").flatMap { sec ->
            dueWords(sec, storeJson, today).map { sec to it }
        }
    }
    var index by remember(repo, today, sessionId) { mutableStateOf(0) }
    var flipped by remember(repo, today, sessionId) { mutableStateOf(false) }
    if (due.isEmpty() || index >= due.size) {
        Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (due.isEmpty()) "مروری برای امروز نداری." else "مرور امروز تمام شد. 🎉",
                    fontSize = 20.sp, fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (due.isEmpty()) "از صفحه خانه یک سطح را تمرین کن."
                    else "پیشرفتت ذخیره شد.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(20.dp))
                ChunkyButton(
                    text = "شروع مرور تازه",
                    onClick = { sessionId++ },
                    secondary = true,
                )
            }
        }
        return
    }
    val (sec, w) = due[index]
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "کارت ${faDigits(index + 1)} از ${faDigits(due.size)}",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Flashcard(w, sec.uppercase(), flipped, speak) { flipped = !flipped }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            GradientButton(
                text = "بلد نیستم",
                brush = DunnoGradient,
                onClick = { onGrade(sec, w, false); index++; flipped = false },
                modifier = Modifier.weight(1f).height(52.dp),
                icon = Icons.Filled.Close,
            )
            GradientButton(
                text = "بلدم",
                brush = KnowGradient,
                onClick = { onGrade(sec, w, true); index++; flipped = false },
                modifier = Modifier.weight(1f).height(52.dp),
                icon = Icons.Filled.Check,
            )
        }
    }
}

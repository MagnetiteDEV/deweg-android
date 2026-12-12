// v4.2.0 (foundation-only): Material 3 removed entirely at the user's
// order — every component (drawer, bottom sheet, slider, switch, toast,
// dialog, chips, buttons, header, nav) is a custom iOS-style glass
// component built from foundation/ui/animation only, matching the
// approved Space preview / Espresso PWA design. No ripple anywhere:
// press-scale + strong haptics (Vibrator API, max amplitude, needs the
// VIBRATE permission). Latin digits only; "DEweg" brand.
package dev.magnetite.deweg

import android.content.Context
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import android.os.Build
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import uniffi.deweg_ffi.wordById
import uniffi.deweg_ffi.words
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.time.LocalDate
import org.json.JSONObject
import java.util.Locale
import kotlin.math.roundToInt

// Espresso design tokens (v4.1.0): pure black background, charcoal glass,
// pill radii, GlassIcons palette cycling per lesson. No green anywhere.
private object Tokens {
    // PWA: body colour is pure #fff; secondary copy is rgba(255,255,255,.85).
    val Text = Color.White
    val Muted = Color.White.copy(alpha = 0.85f)
    val RadiusCard = 28.dp
    val RadiusButton = 20.dp
    val RadiusNav = 28.dp
    val RadiusTile = 18.dp
    val RadiusNode = 25.dp
    val Space = 16.dp
    val MotionMs = 200
}

/**
 * CSS-exact `linear-gradient(<angle>deg, stops…)`. Compose's
 * Brush.linearGradient runs corner-to-corner, which is NOT the CSS angle on
 * non-square boxes. This brush uses the CSS gradient-line length
 * |w·sinθ| + |h·cosθ| centred on the box, so every 102° / 120° / 135° fill of
 * the PWA renders at the very same angle here.
 */
private fun cssAngleBrush(angleDeg: Float, vararg stops: Pair<Float, Color>): Brush =
    object : ShaderBrush() {
        override fun createShader(size: Size): Shader {
            val rad = Math.toRadians(angleDeg.toDouble())
            val dx = sin(rad).toFloat()
            val dy = (-cos(rad)).toFloat()
            val len = abs(size.width * dx) + abs(size.height * dy)
            val cx = size.width / 2f
            val cy = size.height / 2f
            return LinearGradientShader(
                from = Offset(cx - dx * len / 2f, cy - dy * len / 2f),
                to = Offset(cx + dx * len / 2f, cy + dy * len / 2f),
                colors = stops.map { it.second },
                colorStops = stops.map { it.first },
            )
        }
    }

/** CSS `filter: saturate(s)` on one colour (luma weights of the CSS matrix). */
private fun saturate(c: Color, s: Float): Color {
    val l = 0.213f * c.red + 0.715f * c.green + 0.072f * c.blue
    return Color(
        red = (l + (c.red - l) * s).coerceIn(0f, 1f),
        green = (l + (c.green - l) * s).coerceIn(0f, 1f),
        blue = (l + (c.blue - l) * s).coerceIn(0f, 1f),
        alpha = c.alpha,
    )
}

/**
 * CSS `box-shadow: 0 <offsetY> <blur> rgba(0,0,0,<alpha>)` (blur radius B =
 * gaussian sigma B/2). Like CSS, the shadow is only painted OUTSIDE the box
 * (the body is clipped out), so translucent glass never gets a dark body.
 * API < 28 falls back to the elevation shadow.
 */
private fun Modifier.cssShadow(shape: Shape, offsetY: Dp, blur: Dp, alpha: Float): Modifier =
    if (Build.VERSION.SDK_INT < 28) {
        this.shadow(if (offsetY < 0.dp) -offsetY else offsetY, shape, spotColor = Color.Black.copy(alpha = alpha))
    } else {
        this.drawBehind {
            val outline = shape.createOutline(size, layoutDirection, this)
            val body = Path().apply {
                when (outline) {
                    is Outline.Rectangle -> addRect(outline.rect)
                    is Outline.Rounded -> addRoundRect(outline.roundRect)
                    is Outline.Generic -> addPath(outline.path)
                }
            }
            clipPath(body, ClipOp.Difference) {
                drawIntoCanvas { canvas ->
                    val paint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        color = android.graphics.Color.BLACK
                        setShadowLayer(
                            blur.toPx() * 0.866f, 0f, offsetY.toPx(),
                            Color.Black.copy(alpha = alpha).toArgb(),
                        )
                    }
                    when (outline) {
                        is Outline.Rounded -> {
                            val r = outline.roundRect
                            canvas.nativeCanvas.drawRoundRect(
                                r.left, r.top, r.right, r.bottom,
                                r.topLeftCornerRadius.x, r.topLeftCornerRadius.y, paint,
                            )
                        }
                        is Outline.Rectangle -> canvas.nativeCanvas.drawRect(
                            outline.rect.left, outline.rect.top, outline.rect.right, outline.rect.bottom, paint,
                        )
                        is Outline.Generic -> canvas.nativeCanvas.drawPath(outline.path.asAndroidPath(), paint)
                    }
                }
            }
        }
    }

/**
 * The PWA's INSET box-shadows (Compose has none), painted as gradients
 * clipped to [shape] and drawn BEHIND the content like CSS does. Defaults =
 * `.glass`: `inset 0 1px 0 rgba(255,255,255,.34), inset 0 -18px 30px
 * rgba(0,0,0,.32), inset 14px 0 26px rgba(255,255,255,.045), inset -14px 0
 * 26px rgba(0,0,0,.22)`. Physical left/right, exactly like CSS.
 */
private fun Modifier.glassInset(
    shape: Shape,
    topAlpha: Float = 0.34f,
    topHeight: Dp = 1.dp,
    bottomAlpha: Float = 0.32f,
    bottomSpread: Dp = 30.dp,
    leftAlpha: Float = 0.045f,
    rightAlpha: Float = 0.22f,
    rightLight: Boolean = false,
    sideSpread: Dp = 26.dp,
    topDark: Float = 0f,
    topDarkSpread: Dp = 6.dp,
): Modifier = this.clip(shape).drawBehind {
    val w = size.width
    val h = size.height
    if (topDark > 0f) {
        val s = topDarkSpread.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Black.copy(alpha = topDark), Color.Transparent),
                startY = 0f, endY = s,
            ),
            size = Size(w, s),
        )
    }
    if (bottomAlpha > 0f) {
        val s = bottomSpread.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = bottomAlpha)),
                startY = h - s, endY = h,
            ),
            topLeft = Offset(0f, h - s),
            size = Size(w, s),
        )
    }
    val sp = sideSpread.toPx()
    if (leftAlpha > 0f) {
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.White.copy(alpha = leftAlpha), Color.Transparent),
                startX = 0f, endX = sp,
            ),
            size = Size(sp, h),
        )
    }
    if (rightAlpha > 0f) {
        val c = if (rightLight) Color.White else Color.Black
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, c.copy(alpha = rightAlpha)),
                startX = w - sp, endX = w,
            ),
            topLeft = Offset(w - sp, 0f),
            size = Size(sp, h),
        )
    }
    if (topAlpha > 0f) {
        drawRect(Color.White.copy(alpha = topAlpha), size = Size(w, topHeight.toPx()))
    }
}

/** `.node-glass` inset recipe: inset 0 1.5px 0 white .55, inset 0 -14px 22px
 * black .34, inset 12px 0 20px white .06, inset -10px 0 18px white .10. */
private fun Modifier.nodeGlassInset(shape: Shape): Modifier = glassInset(
    shape,
    topAlpha = 0.55f, topHeight = 1.5.dp,
    bottomAlpha = 0.34f, bottomSpread = 22.dp,
    leftAlpha = 0.06f, rightAlpha = 0.10f, rightLight = true, sideSpread = 20.dp,
)

/** PWA `@keyframes glowpulse` on `.node-current .node-glass`:
 * filter brightness 1 → 1.16 → 1 over 2.2s ease-in-out, infinite. */
private fun Modifier.glowPulse(enabled: Boolean): Modifier = composed {
    if (!enabled) {
        this
    } else {
        val transition = rememberInfiniteTransition(label = "glowpulse")
        val brightness by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.16f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "glowpulseBrightness",
        )
        this.drawWithContent {
            drawIntoCanvas { canvas ->
                val paint = Paint().apply {
                    colorFilter = ColorFilter.colorMatrix(
                        ColorMatrix().apply { setToScale(brightness, brightness, brightness, 1f) },
                    )
                }
                canvas.saveLayer(Rect(Offset.Zero, size), paint)
                drawContent()
                canvas.restore()
            }
        }
    }
}

/** PWA LESSON_ICONS: message, user, coffee, star, home, sparkles, play,
 * coffee, zap, crown — star beyond the tenth lesson. */
private fun lessonNodeIcon(lessonNo: Int): ImageVector = when (lessonNo) {
    1 -> PwaIcons.message
    2 -> PwaIcons.user
    3 -> PwaIcons.coffee
    4 -> PwaIcons.star
    5 -> PwaIcons.home
    6 -> PwaIcons.sparkles
    7 -> PwaIcons.play
    8 -> PwaIcons.coffee
    9 -> PwaIcons.zap
    10 -> PwaIcons.crown
    else -> PwaIcons.star
}

/** GlassIcons palette — EXACT PWA values (espresso-static PALETTE, HSL→hex).
 * grad = 135deg light→dark; solid = --accent-solid. */
private data class PlateColor(val id: String, val fa: String, val solid: Color, val light: Color, val dark: Color) {
    val grad: Brush = cssAngleBrush(135f, 0f to light, 1f to dark)
    /** Locked plate (PWA .node-locked: saturate(.88) + opacity .82):
     * each stop blended 50% toward its grey so the plate reads muted. */
    val mutedGrad: Brush by lazy {
        // PWA .node-locked .node-plate: filter saturate(.88) (+ opacity .82
        // applied by the caller) — a 12% desaturation, not a grey wash.
        cssAngleBrush(135f, 0f to saturate(light, 0.88f), 1f to saturate(dark, 0.88f))
    }
}

private fun muteTowardGrey(c: Color): Color {
    val g = (c.red + c.green + c.blue) / 3f
    return Color(
        red = c.red + (g - c.red) * 0.5f,
        green = c.green + (g - c.green) * 0.5f,
        blue = c.blue + (g - c.blue) * 0.5f,
        alpha = c.alpha,
    )
}

private val PlatePalette = listOf(
    PlateColor("blue", "آبی", Color(0xFF317AF6), Color(0xFF569DFB), Color(0xFF1949E6)),
    PlateColor("indigo", "نیلی", Color(0xFF5E5CEB), Color(0xFF7780F8), Color(0xFF4E3FD5)),
    PlateColor("purple", "بنفش", Color(0xFF9C54E8), Color(0xFFBF72F3), Color(0xFF6F34D5)),
    PlateColor("red", "قرمز", Color(0xFFF33F63), Color(0xFFFB606F), Color(0xFFE7235D)),
    PlateColor("orange", "نارنجی", Color(0xFFFB8B23), Color(0xFFFFB83D), Color(0xFFF8651B)),
    PlateColor("teal", "سبزآبی", Color(0xFF16B9DA), Color(0xFF35DDE9), Color(0xFF108EBC)),
    PlateColor("pink", "صورتی", Color(0xFFEE58BC), Color(0xFFFA80C5), Color(0xFFDC38B5)),
)

/** Current theme plate, set by App() from SharedPreferences. */
private var currentAccent by mutableStateOf(PlatePalette[0])

@Composable
private fun accentBrush(): Brush = currentAccent.grad

@Composable
private fun accentSolid(): Color = currentAccent.solid

/** Charcoal glass (Espresso .stats / .nav-bar): rgba(22,22,28,.65). */
private fun charcoalGlass(alpha: Float = 0.65f): Color = Color(0xFF16161C).copy(alpha = alpha)

/** `.node-glass` face: `linear-gradient(102deg, rgba(7,7,9,.97) 0%,
 * rgba(10,10,13,.93) 34%, rgba(12,12,15,.48) 57%, rgba(255,255,255,.07) 84%)`
 * layered OVER the UNMODIFIED plate gradient. Exact stops per state
 * (.node-done / .node-locked override the 34/57/84 stops). */
private fun nodeFaceBrush(state: Int): Brush {
    val ink0 = Color(0xFF070709)
    val ink1 = Color(0xFF0A0A0D)
    val ink2 = Color(0xFF0C0C0F)
    return when (state) {
        // .node-done
        0 -> cssAngleBrush(
            102f,
            0.00f to ink0.copy(alpha = 0.97f),
            0.34f to ink1.copy(alpha = 0.90f),
            0.57f to ink2.copy(alpha = 0.38f),
            0.84f to Color.White.copy(alpha = 0.14f),
        )
        // .node-locked
        2 -> cssAngleBrush(
            102f,
            0.00f to ink0.copy(alpha = 0.97f),
            0.34f to ink1.copy(alpha = 0.95f),
            0.57f to ink2.copy(alpha = 0.64f),
            0.84f to Color.White.copy(alpha = 0.05f),
        )
        // .node-glass (current / plain)
        else -> cssAngleBrush(
            102f,
            0.00f to ink0.copy(alpha = 0.97f),
            0.34f to ink1.copy(alpha = 0.93f),
            0.57f to ink2.copy(alpha = 0.48f),
            0.84f to Color.White.copy(alpha = 0.07f),
        )
    }
}

/** Darken a colour toward black (keeps alpha). Used for the plate UNDER
 * the node face so the face reads deep navy instead of vivid bright. */
private fun darken(c: Color, amount: Float = 0.50f): Color =
    Color(
        red = c.red * (1f - amount),
        green = c.green * (1f - amount),
        blue = c.blue * (1f - amount),
        alpha = c.alpha,
    )

/** PWA `.node-glass` background = overlay + `var(--plate)`: the plate under
 * the face is the plain, unmodified plate gradient in EVERY state (only the
 * rotated `.node-plate` behind it is desaturated when locked). */
@Suppress("UNUSED_PARAMETER")
private fun facePlateBrush(plate: PlateColor, state: Int): Brush = plate.grad

/** PWA `tinted()`: 120deg dark overlay over a plate (lesson buttons,
 * start pill, big buttons): rgba(14,14,17,.74) → rgba(14,14,17,.52). */
private val TintOverlayBrush = cssAngleBrush(
    120f,
    0f to Color(0xFF0E0E11).copy(alpha = 0.74f),
    1f to Color(0xFF0E0E11).copy(alpha = 0.52f),
)

/**
 * PWA `.glass` top sheen (v4.1.4): the glass is NOT flat dark — the PWA
 * layers `inset 0 1px 0 rgba(255,255,255,.34)` + a soft white wash at the
 * top over the 4-stop dark gradient. Compose has no backdrop blur and no
 * inset shadows, so every glass surface gets this top sheen layer (white
 * 8% fading to transparent over the top 30%) on top of its fill. Applied
 * in GlassCard (lesson/word/progress/quiz cards), the stats pill, the nav
 * bar, and every glass button — no surface stays flat matte dark.
 */
private val GlassSheenBrush = Brush.verticalGradient(
    0.0f to Color.Transparent,
    1.0f to Color.Transparent,
)

/** PWA quiz wrong-pick tint: GREY = 135deg hsl(250,6%,46%) -> hsl(250,8%,22%). */
private val GreyTintBrush = cssAngleBrush(135f, 0f to Color(0xFF716E7C), 1f to Color(0xFF35343D))

/** PWA `.nav-btn.sel` dark overlay over the accent: 135deg
 * rgba(10,10,13,.52) → rgba(10,10,13,.30). */
private val NavSelOverlayBrush = cssAngleBrush(
    135f,
    0f to Color(0xFF0A0A0D).copy(alpha = 0.52f),
    1f to Color(0xFF0A0A0D).copy(alpha = 0.30f),
)

/** PWA `.glass` fill: 135deg rgba(36,36,42,.94) → rgba(21,21,25,.95) 45%
 * → rgba(30,30,36,.94) 78% → rgba(17,17,21,.95). */
private val GlassFillBrush = cssAngleBrush(
    135f,
    0.00f to Color(0xFF24242A).copy(alpha = 0.94f),
    0.45f to Color(0xFF151519).copy(alpha = 0.95f),
    0.78f to Color(0xFF1E1E24).copy(alpha = 0.94f),
    1.00f to Color(0xFF111115).copy(alpha = 0.95f),
)

/** PWA `.glass-soft` fill: 135deg rgba(34,34,40,.92) → rgba(20,20,24,.93). */
private val GlassSoftBrush = cssAngleBrush(
    135f,
    0f to Color(0xFF222228).copy(alpha = 0.92f),
    1f to Color(0xFF141418).copy(alpha = 0.93f),
)

/** Bundled fonts (official releases): Vazirmatn for Persian, Inter for
 * Latin/German. Inter renders Latin digits tabular (tnum) at the same
 * visual size as Persian text; Persian digits elsewhere stay faDigits. */
private val PersianFont = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)
private val LatinFont = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_bold, FontWeight.Bold),
)

/** Own design tokens (no Material theme): the Espresso palette and the
 * two type styles the app actually uses. Every BasicText carries an
 * explicit style built on [AppTextStyle] — white Vazirmatn by default,
 * exactly what the old LocalTextStyle + onSurface colour produced. */
private object Palette {
    val Primary = Color(0xFF317AF6)
    val OnSurface = Tokens.Text
    val OnSurfaceVariant = Tokens.Muted
    val Surface = Color(0xFF16161C)
    val Error = Color(0xFFFF9DB0)
}

private val AppTextStyle = TextStyle(color = Color.White, fontFamily = PersianFont)
private val TypeHeadlineSmall =
    TextStyle(color = Color.White, fontFamily = PersianFont, fontSize = 24.sp, lineHeight = 32.sp)
private val TypeTitleLarge =
    TextStyle(color = Color.White, fontFamily = PersianFont, fontSize = 22.sp, lineHeight = 28.sp)

// Article colours (learn-deutsch convention), readable on black.
private val ArticleDer = Color(0xFF8FC7FF)
private val ArticleDie = Color(0xFFFF9DB0)
private val ArticleDas = Color(0xFF7FD1B9)
private val DunnoGradient = Brush.linearGradient(
    listOf(Color(0xFFB23A3A).copy(alpha = 0.95f), Color(0xFF8C2E2E).copy(alpha = 0.95f)),
)

/** Per-level tag gradients from the GlassIcons palette. */
private fun levelTagBrush(key: String): Brush = when (key) {
    "a1" -> PlatePalette[0].grad
    "a2" -> PlatePalette[1].grad
    "b1" -> PlatePalette[2].grad
    else -> PlatePalette[6].grad
}

// Repository names (must match the native side) and persistence.
private const val PREFS_NAME = "deweg_prefs"
private const val KEY_REPO = "repository"
private const val KEY_DAILY_GOAL = "daily_goal"
private const val KEY_AUTO_SPEAK = "auto_speak"
private const val KEY_HAPTIC_ENABLED = "haptic_enabled"
private const val KEY_THEME = "theme"
private const val REPO_CURRENT = "current"
private const val REPO_STARTEN_WIR = "starten-wir"
private const val PASS_RATIO = 0.8f

// Glass tokens (pwa-port-spec.md): translucent white fills over the static
// gradient backdrop. No backdrop blur is used anywhere, so scrolling and
// animations stay cheap.
private fun glassSurface(alpha: Float = 0.08f): Color = Color.White.copy(alpha = alpha)

/** PWA `.glass` border: 1px solid rgba(255,255,255,.15) — flat, not a
 * gradient. */
private fun glassBorder(): BorderStroke {
    return BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
}

/**
 * Glass container as a plain Box (no Card): a tonal-elevation overlay
 * would render as a glaring light rectangle inside translucent
 * containers on the dark theme (v3.5.0 screenshot). A plain Box with
 * the same glass fill + border has no overlay, so text
 * sits directly on the dark glass. Fill is the exact PWA `.glass`
 * 4-stop gradient (or `.glass-soft` for the flashcard).
 */
@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(Tokens.RadiusCard),
    containerBrush: Brush = GlassFillBrush,
    containerColor: Color? = null,
    overlayBrush: Brush? = null,
    border: BorderStroke = glassBorder(),
    content: @Composable () -> Unit,
) {
    // `.glass-soft` (feedback panels, word rows) is a lighter recipe than
    // `.glass`: shadow 0 12px 28px .5, inset 1px .26 + -12px 22px .28,
    // border white .12.
    val soft = containerBrush === GlassSoftBrush
    Box(
        modifier = modifier
            .then(
                if (soft) Modifier.cssShadow(shape, 12.dp, 28.dp, 0.50f)
                else Modifier.cssShadow(shape, 18.dp, 40.dp, 0.55f),
            )
            .then(
                if (containerColor != null) Modifier.background(containerColor, shape)
                else Modifier.background(containerBrush, shape),
            )
            // PWA `tinted()`: the 120deg dark overlay over a plate colour.
            .then(if (overlayBrush != null) Modifier.background(overlayBrush, shape) else Modifier)
            .then(
                if (soft) Modifier.glassInset(
                    shape,
                    topAlpha = 0.26f, bottomAlpha = 0.28f, bottomSpread = 22.dp,
                    leftAlpha = 0f, rightAlpha = 0f,
                ) else Modifier.glassInset(shape),
            )
            .border(if (soft) BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)) else border, shape)
            .clip(shape),
    ) { content() }
}

/**
 * Espresso background: pure black (#000000). No gradient, no glows.
 */
@Composable
private fun GlassBackdrop() {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black))
}

/** Section progress = the PWA `.progress-track` (flat bar, as in the PWA). */
@Composable
private fun GradientProgressBar(progress: Float, modifier: Modifier = Modifier) {
    ThinProgressBar(progress, modifier.fillMaxWidth())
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
 * "01 Super!" renders as «لکسیون 1: Super!» (counts come from the FFI,
 * never hardcoded). In the current repository the Persian title is used.
 */
private fun groupTitle(g: GroupInfo, repo: String): String {
    if (repo != REPO_STARTEN_WIR) return g.fa.ifEmpty { g.de }
    val num = g.id.toIntOrNull() ?: return g.de
    val name = g.de.removePrefix(g.id).trim()
    return "لکسیون ${faDigits(num)}: $name"
}

private fun faDigits(n: Int): String = n.toString()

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
    BasicText(annotated, modifier = modifier, style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = fontSize, fontWeight = fontWeight, textAlign = textAlign, lineHeight = lineHeight)))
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
    data object QuizTab : Screen
}

/** Top-level tab a screen belongs to, for bottom-bar selection. */
private fun tabOf(screen: Screen): Screen = when (screen) {
    is Screen.Home -> Screen.Home
    is Screen.Learn, is Screen.Groups, is Screen.Words -> Screen.Learn
    is Screen.Practice, is Screen.Cards, is Screen.Quiz, is Screen.Review -> Screen.Practice
    is Screen.QuizTab -> Screen.QuizTab
    is Screen.Progress -> Screen.Progress
}

/** Where the back button goes from a screen. */
private fun backOf(screen: Screen): Screen = when (screen) {
    is Screen.Groups -> Screen.Learn
    is Screen.Words -> Screen.Groups(screen.section)
    is Screen.Cards -> screen.back
    is Screen.Quiz -> screen.back
    is Screen.Review -> Screen.Practice
    is Screen.Learn, is Screen.Practice, is Screen.Progress, is Screen.QuizTab -> Screen.Home
    Screen.Home -> Screen.Home
}

/** Practical everyday topics shown on Home, each opening one new group. */
// Practical topics use PWA line icons, never emoji (the PWA has no
// emoji in its chrome; group emoji from the word data stays as content).
private data class Topic(val icon: ImageVector, val fa: String, val secKey: String, val groupId: String)

private val practicalTopics = listOf(
    Topic(PwaIcons.cart, "خرید", "a1", "16"),
    Topic(PwaIcons.cross, "دکتر", "a1", "17"),
    Topic(PwaIcons.compass, "سفر", "a2", "16"),
    Topic(PwaIcons.briefcase, "کار", "b1", "17"),
    Topic(PwaIcons.landmark, "اداره", "a2", "18"),
    Topic(PwaIcons.message, "گفت‌وگو", "b1", "21"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Foundation only: RTL layout on pure black, no Material
            // theme, no ripple — the custom iOS-style glass UI below.
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black)) { App() }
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
    // Custom iOS-style overlays (no Material): toast pill, sliding
    // drawer from the right, bottom sheet — all spring-animated.
    var toast by remember { mutableStateOf<ToastData?>(null) }
    var toastSeq by remember { mutableStateOf(0) }
    fun showToast(message: String, actionLabel: String? = null, action: (() -> Unit)? = null) {
        toastSeq += 1
        toast = ToastData(toastSeq, message, actionLabel, action)
    }
    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(4000)
            toast = null
        }
    }
    var drawerOpen by remember { mutableStateOf(false) }
    val drawerAnim = remember { Animatable(0f) }
    fun setDrawer(open: Boolean) {
        drawerOpen = open
        scope.launch {
            drawerAnim.animateTo(
                if (open) 1f else 0f,
                spring(dampingRatio = 0.86f, stiffness = 380f),
            )
        }
    }
    var sheetOpen by remember { mutableStateOf(false) }
    val sheetAnim = remember { Animatable(0f) }
    fun setSheet(open: Boolean) {
        sheetOpen = open
        scope.launch {
            sheetAnim.animateTo(
                if (open) 1f else 0f,
                spring(dampingRatio = 0.88f, stiffness = 400f),
            )
        }
    }
    val haptic = rememberStrongHaptic()
    val uriHandler = LocalUriHandler.current
        val clipboard = LocalClipboardManager.current

    // Active vocabulary repository, persisted in SharedPreferences.
    // Default "current" so existing users see no change.
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    var repo by remember { mutableStateOf(prefs.getString(KEY_REPO, REPO_CURRENT) ?: REPO_CURRENT) }
    var dailyGoal by remember { mutableStateOf(prefs.getInt(KEY_DAILY_GOAL, 20)) }
    var autoSpeak by remember { mutableStateOf(prefs.getBoolean(KEY_AUTO_SPEAK, false)) }
    var hapticEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_HAPTIC_ENABLED, true)) }

    fun setHapticEnabled(next: Boolean) {
        // SharedPreferences.apply() updates the in-memory value immediately,
        // so vibrateStrong() sees the new state on the very next call.
        prefs.edit().putBoolean(KEY_HAPTIC_ENABLED, next).apply()
        hapticEnabled = next
        // One demo buzz when turning vibration back on; turning it off
        // must stay silent.
        if (next) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    var themeId by remember { mutableStateOf(prefs.getString(KEY_THEME, "blue") ?: "blue") }
    LaunchedEffect(themeId) {
        currentAccent = PlatePalette.firstOrNull { it.id == themeId } ?: PlatePalette[0]
    }
    // Gate: sections()/groups()/words() read the NATIVE active repository,
    // so the UI must wait until setRepository() has applied the choice.
    var repoReady by remember { mutableStateOf(false) }
    LaunchedEffect(repo) {
        setRepository(repo)
        repoReady = true
    }

    fun switchRepo(next: String, showUndo: Boolean = true) {
        if (next == repo) return
        val prev = repo
        repoReady = false
        prefs.edit().putString(KEY_REPO, next).apply()
        repo = next
        screen = Screen.Home
        if (showUndo) {
            showToast("مخزن عوض شد", actionLabel = "بازگردانی") {
                switchRepo(prev, showUndo = false)
            }
        }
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
    val totalWords = allSections.sumOf { it.wordCount.toInt() }

    // Single streak: the core SRS streak (days with answers), exposed
    // per section by sections(); stale streaks already read as 0.
    val streak = allSections.maxOfOrNull { it.streak.toInt() } ?: 0

    // Answers given today: the store keeps a per-section "days" map
    // (keyed "YYYY-MM-DD", incremented by grade() on every answer), so
    // this is the real done-today count for the PWA-style
    // "امروز X تمرین انجام داده‌ای" line. No FFI change needed.
    val doneToday = remember(storeJson) {
        runCatching {
            val root = JSONObject(storeJson)
            val state = if (root.has("state")) root.getJSONObject("state") else root
            val todayKey = LocalDate.now().toString()
            var n = 0
            val keys = state.keys()
            while (keys.hasNext()) {
                n += state.optJSONObject(keys.next())?.optJSONObject("days")?.optInt(todayKey, 0) ?: 0
            }
            n
        }.getOrDefault(0)
    }

    BackHandler(enabled = drawerOpen) { setDrawer(false) }
    BackHandler(enabled = sheetOpen) { setSheet(false) }
    BackHandler(enabled = screen !is Screen.Home && !drawerOpen && !sheetOpen) {
        screen = backOf(screen)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GlassBackdrop()
        if (!repoReady) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IosSpinner()
                    Spacer(Modifier.height(12.dp))
                    BasicText("در حال بارگذاری…", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
                }
            }
            return@Box
        }
        Column(modifier = Modifier.fillMaxSize()) {
            // Fixed "DEweg" header + stats pill on every screen (the
            // PWA shows its title and stats on all tabs the same way).
            Column(
                modifier = Modifier.fillMaxWidth()
                    // PWA header: sticky, background fades `#000 78% → transparent`.
                    .background(
                        Brush.verticalGradient(0f to Color.Black, 0.78f to Color.Black, 1f to Color.Transparent),
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // PWA `.glass.icon-btn` (44dp circle) glass buttons.
                    if (screen is Screen.Home) {
                        RoundGlassButton(PwaIcons.menu) { setDrawer(true) }
                    } else {
                        RoundGlassButton(PwaIcons.arrowBack) { screen = backOf(screen) }
                    }
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        // PWA .app-title: Inter 18sp / 600, letter-spacing .01em.
                        BasicText("DEweg", style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.18.sp, color = Color.White)))
                    }
                    RoundGlassButton(PwaIcons.gear) { setSheet(true) }
                }
                Spacer(Modifier.height(8.dp))
                DuoStatsBar(
                    overallPct = if (totalWords > 0) totalMastered * 100 / totalWords else 0,
                    todayDue = doneToday,
                    dailyGoal = dailyGoal,
                    xp = totalMastered * 10,
                    streak = streak,
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (val s = screen) {
                Screen.Home -> HomeScreen(
                    allSections, storeJson, today, repo,
                    onSwitchRepo = { switchRepo(it) },
                    onSection = { screen = Screen.Groups(it) },
                    onCards = { title, sec, items -> screen = Screen.Cards(title, sec, items, Screen.Home) },
                    onTopic = { sec, group -> screen = Screen.Words(sec, group) },
                )
                Screen.Learn -> LearnScreen(allSections, repo, { switchRepo(it) }) { screen = Screen.Groups(it) }
                Screen.Practice -> PracticeScreen(
                    allSections, repo,
                    onCards = { title, sec, items -> screen = Screen.Cards(title, sec, items, Screen.Practice) },
                    onQuiz = { sec, group -> screen = Screen.Quiz(sec, group, Screen.Practice) },
                    onReview = { screen = Screen.Review },
                )
                Screen.Progress -> ProgressScreen(
                    allSections,
                    dailyGoal = dailyGoal,
                    onGoalChange = {
                        dailyGoal = it
                        prefs.edit().putInt(KEY_DAILY_GOAL, it).apply()
                    },
                    themeId = themeId,
                    onThemeChange = {
                        themeId = it
                        prefs.edit().putString(KEY_THEME, it).apply()
                    },
                    streak = streak,
                    xp = totalMastered * 10,
                    totalDue = totalDue,
                    doneToday = doneToday,
                    onTestTts = { speak("Guten Tag, wie geht es dir?") },
                    onExport = {
                        val text = runCatching { storeFile.readText() }.getOrNull().orEmpty()
                        scope.launch {
                            if (text.isNotBlank()) {
                                clipboard.setText(AnnotatedString(text))
                                showToast("پیشرفت در حافظه کپی شد")
                            } else {
                                showToast("هنوز پیشرفتی ذخیره نشده است")
                            }
                        }
                    },
                    onImport = {
                        val text = clipboard.getText()?.text.orEmpty()
                        scope.launch {
                            if (text.isBlank()) {
                                showToast("چیزی در حافظه نیست")
                            } else if (!text.trimStart().startsWith("{")) {
                                showToast("فایل پشتیبان معتبر نیست")
                            } else {
                                save(text)
                                showToast("پیشرفت بازیابی شد")
                            }
                        }
                    },
                    onClearProgress = {
                        runCatching { storeFile.delete() }
                        save("")
                        scope.launch { showToast("پیشرفت پاک شد") }
                    },
                )
                is Screen.Groups -> GroupsScreen(s.section, storeJson, repo) { screen = Screen.Words(s.section, it) }
                is Screen.Words -> WordsScreen(
                    s.section, s.group,
                    title = groupTitle(s.group, repo),
                    storeJson = storeJson,
                    speak = speak,
                    onRandomPractice = { items ->
                        screen = Screen.Cards(
                            "تمرین تصادفی", s.section.key, items,
                            Screen.Words(s.section, s.group),
                        )
                    },
                    onToggleLearned = { w, learned ->
                        save(grade(storeJson, s.section.key, w.id, !learned, today))
                    },
                )
                is Screen.Cards -> CardsScreen(
                    s.items, s.sec, speak,
                    autoSpeak = autoSpeak,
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
                Screen.Review -> ReviewScreen(storeJson, today, repo, speak, autoSpeak = autoSpeak) { sec, word, correct ->
                    save(grade(storeJson, sec, word.id, correct, today))
                }
                Screen.QuizTab -> QuizTabScreen(
                    sections = allSections,
                    storeJson = storeJson,
                    speak = speak,
                    onAnswer = { sec, wordId, correct ->
                        save(grade(storeJson, sec, wordId, correct, today))
                    },
                )
            }
            }
        }
        // Floating bottom nav (overlay, PWA nav.bottom: 12dp bottom
        // margin + safe-area).
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .navigationBarsPadding().padding(bottom = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            FloatingNav(tab = tabOf(screen)) { tab -> screen = tab }
        }
        // Toast pill above the nav.
        toast?.let { data ->
            GlassToast(
                data = data,
                onDismiss = { toast = null },
                modifier = Modifier.align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 104.dp, start = 16.dp, end = 16.dp),
            )
        }
        // Settings bottom sheet: scrim + sliding glass panel.
        if (sheetAnim.value > 0.001f) {
            val sheetProgress = sheetAnim.value
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f * sheetProgress))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { setSheet(false) },
            )
            val density = LocalDensity.current
            val sheetTravelPx = with(density) { 520.dp.toPx() }
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .graphicsLayer { translationY = (1f - sheetProgress) * sheetTravelPx }
                    .cssShadow(
                        RoundedCornerShape(topStart = Tokens.RadiusCard, topEnd = Tokens.RadiusCard),
                        (-6).dp, 32.dp, 0.55f,
                    )
                    .background(
                        Color(0xFF111115),
                        RoundedCornerShape(topStart = Tokens.RadiusCard, topEnd = Tokens.RadiusCard),
                    )
                    .glassInset(
                        RoundedCornerShape(topStart = Tokens.RadiusCard, topEnd = Tokens.RadiusCard),
                        bottomAlpha = 0f, leftAlpha = 0f, rightAlpha = 0f,
                    )
                    .border(
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                        RoundedCornerShape(topStart = Tokens.RadiusCard, topEnd = Tokens.RadiusCard),
                    )
                    .navigationBarsPadding(),
            ) {
                // Drag handle: pull down to dismiss, springs back up.
                Box(
                    modifier = Modifier.fillMaxWidth().height(28.dp)
                        .pointerInput(sheetTravelPx) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    scope.launch {
                                        sheetAnim.snapTo(
                                            (sheetAnim.value - dragAmount / sheetTravelPx)
                                                .coerceIn(0f, 1f),
                                        )
                                    }
                                },
                                onDragEnd = { setSheet(sheetAnim.value > 0.6f) },
                                onDragCancel = { setSheet(sheetAnim.value > 0.6f) },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier.width(40.dp).height(5.dp)
                            .background(Color.White.copy(alpha = 0.30f), RoundedCornerShape(999.dp)),
                    )
                }
                SettingsSheet(
                    dailyGoal = dailyGoal,
                    onGoalChange = {
                        dailyGoal = it
                        prefs.edit().putInt(KEY_DAILY_GOAL, it).apply()
                    },
                    autoSpeak = autoSpeak,
                    onAutoSpeakChange = {
                        autoSpeak = it
                        prefs.edit().putBoolean(KEY_AUTO_SPEAK, it).apply()
                    },
                    onClose = { setSheet(false) },
                )
            }
        }
        // Hamburger drawer: scrim + glass panel sliding from the right
        // (RTL start edge), drag right to close.
        if (drawerAnim.value > 0.001f) {
            val drawerProgress = drawerAnim.value
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f * drawerProgress))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { setDrawer(false) },
            )
            val density = LocalDensity.current
            val drawerWidthPx = with(density) { 300.dp.toPx() }
            Column(
                modifier = Modifier.align(Alignment.TopStart).fillMaxHeight().width(300.dp)
                    .graphicsLayer { translationX = (1f - drawerProgress) * drawerWidthPx }
                    .background(
                        Color(0xFF111115),
                        RoundedCornerShape(topEnd = Tokens.RadiusCard, bottomEnd = Tokens.RadiusCard),
                    )
                    .glassInset(
                        RoundedCornerShape(topEnd = Tokens.RadiusCard, bottomEnd = Tokens.RadiusCard),
                        leftAlpha = 0.18f, rightAlpha = 0f,
                    )
                    .border(
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                        RoundedCornerShape(topEnd = Tokens.RadiusCard, bottomEnd = Tokens.RadiusCard),
                    )
                    .pointerInput(drawerWidthPx) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    drawerAnim.snapTo(
                                        (drawerAnim.value - dragAmount / drawerWidthPx)
                                            .coerceIn(0f, 1f),
                                    )
                                }
                            },
                            onDragEnd = { setDrawer(drawerAnim.value > 0.55f) },
                            onDragCancel = { setDrawer(drawerAnim.value > 0.55f) },
                        )
                    }
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
            ) {
                BasicText("DEweg", modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp), style = AppTextStyle.merge(TypeHeadlineSmall).merge(TextStyle(fontWeight = FontWeight.Black)))
                DrawerItem("خانه", PwaIcons.home, selected = screen is Screen.Home) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    screen = Screen.Home
                    setDrawer(false)
                }
                DrawerItem("یادگیری", PwaIcons.grad, selected = screen is Screen.Learn) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    screen = Screen.Learn
                    setDrawer(false)
                }
                DrawerItem("تمرین", PwaIcons.quiz, selected = screen is Screen.Practice) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    screen = Screen.Practice
                    setDrawer(false)
                }
                DrawerItem("آزمون", PwaIcons.zap, selected = screen is Screen.QuizTab) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    screen = Screen.QuizTab
                    setDrawer(false)
                }
                DrawerItem(
                    "مرور امروز", PwaIcons.rotate, selected = screen is Screen.Review,
                    trailing = if (totalDue > 0) {
                        {
                            Box(
                                modifier = Modifier.background(accentBrush(), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                BasicText(totalDue.toString(), style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)))
                            }
                        }
                    } else null,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    screen = Screen.Review
                    setDrawer(false)
                }
                DrawerItem("پیشرفت", PwaIcons.barChart, selected = screen is Screen.Progress) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    screen = Screen.Progress
                    setDrawer(false)
                }
                GlassDivider(modifier = Modifier.padding(vertical = 8.dp))
                DrawerItem("پشتیبان‌گیری پیشرفت", PwaIcons.backup, selected = false) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    setDrawer(false)
                    val text = runCatching { storeFile.readText() }.getOrNull().orEmpty()
                    if (text.isNotBlank()) {
                        clipboard.setText(AnnotatedString(text))
                        showToast("پیشرفت در حافظه کپی شد")
                    } else {
                        showToast("هنوز پیشرفتی ذخیره نشده است")
                    }
                }
                DrawerItem("تنظیمات", PwaIcons.gear, selected = false) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    setDrawer(false)
                    setSheet(true)
                }
                // Vibration toggle in place: the drawer stays open so
                // the user sees the switch change state.
                DrawerItem(
                    "لرزش", PwaIcons.vibrate, selected = false,
                    trailing = {
                        IosSwitch(checked = hapticEnabled) { setHapticEnabled(it) }
                    },
                ) { setHapticEnabled(!hapticEnabled) }
                // Developer section (mirrors the Developer box in
                // ProgressScreen): English title + tappable repo link.
                GlassDivider(modifier = Modifier.padding(vertical = 8.dp))
                BasicText("Developer", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.7f))))
                DrawerItem(
                    "github.com/MagnetiteDEV/deweg-android", PwaIcons.share, selected = false,
                    labelSize = 13.sp, labelLatin = true, labelUnderline = true,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    setDrawer(false)
                    uriHandler.openUri("https://github.com/MagnetiteDEV/deweg-android")
                }
            }
        }
    }
}


/** Toast payload for the custom glass toast pill (replaces Snackbar). */
private data class ToastData(
    val id: Int,
    val message: String,
    val actionLabel: String? = null,
    val action: (() -> Unit)? = null,
)

/** Outline PWA icon (replaces Material Icon): the exact SVG paths from
 * PwaIcons, tinted, no Material icon font anywhere. */
@Composable
private fun PwaIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
) {
    Image(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = ColorFilter.tint(tint),
    )
}

/** iOS-style switch: 52x32 pill track, 28dp white knob sliding on a
 * spring, accent track when on. No ripple; the caller owns haptics. */
@Composable
private fun IosSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val fraction by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "switch",
    )
    val density = LocalDensity.current
    Box(
        modifier = Modifier.width(52.dp).height(32.dp)
            .background(
                lerp(Color.White.copy(alpha = 0.20f), accentSolid(), fraction),
                RoundedCornerShape(999.dp),
            )
            .border(
                BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                RoundedCornerShape(999.dp),
            )
            .semantics { role = Role.Switch; selected = checked }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onCheckedChange(!checked) }
            .padding(horizontal = 2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier.size(28.dp)
                .graphicsLayer {
                    // Physical slide: knob rests at the start edge (right
                    // in RTL) when off and travels left when on.
                    translationX = -with(density) { 20.dp.toPx() } * fraction
                }
                .cssShadow(CircleShape, 2.dp, 6.dp, 0.35f)
                .background(Color.White, CircleShape),
        )
    }
}

/** Hairline divider (replaces HorizontalDivider). */
@Composable
private fun GlassDivider(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.12f)))
}

/** Hamburger-drawer row: 56dp, 16dp radius, accent-tinted when selected.
 * Press feedback is pressScale only (callers own the haptic). */
@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    labelSize: androidx.compose.ui.unit.TextUnit = 16.sp,
    labelLatin: Boolean = false,
    labelUnderline: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp)
            .then(
                if (selected) Modifier.background(
                    accentSolid().copy(alpha = 0.30f),
                    RoundedCornerShape(16.dp),
                ) else Modifier,
            )
            .pressScale(pressedScale = 0.97f, hapticType = null) { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PwaIcon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        BasicText(
            label,
            modifier = Modifier.weight(1f),
            style = AppTextStyle.merge(
                TextStyle(
                    fontFamily = if (labelLatin) LatinFont else PersianFont,
                    fontSize = labelSize,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = Color.White,
                    textDecoration = if (labelUnderline) TextDecoration.Underline else null,
                ),
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

/** Centred glass dialog (replaces AlertDialog): dim scrim, spring
 * scale-in card, tap-outside and Back dismiss. */
@Composable
private fun GlassDialog(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.92f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "dialogScale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(180),
        label = "dialogAlpha",
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
    Box(
        modifier = Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f * alpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onDismiss() }
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()
                .graphicsLayer { scaleX = scale; scaleY = scale; this.alpha = alpha }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { },
            shape = RoundedCornerShape(Tokens.RadiusCard),
            border = glassBorder(),
        ) {
            Column(modifier = Modifier.padding(20.dp)) { content() }
        }
    }
    }
}

/** Glass toast pill (replaces Snackbar): message + optional accent
 * action, spring rise-in. Auto-dismiss is owned by the caller. */
@Composable
private fun GlassToast(data: ToastData, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    var shown by remember(data.id) { mutableStateOf(false) }
    LaunchedEffect(data.id) { shown = true }
    val rise by animateFloatAsState(
        targetValue = if (shown) 0f else 24f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
        label = "toastRise",
    )
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(180),
        label = "toastAlpha",
    )
    val density = LocalDensity.current
    Row(
        modifier = modifier.widthIn(max = 520.dp)
            .graphicsLayer {
                translationY = with(density) { rise.dp.toPx() }
                this.alpha = alpha
            }
            .cssShadow(RoundedCornerShape(Tokens.RadiusButton), 18.dp, 40.dp, 0.55f)
            .background(Color(0xFF16161C), RoundedCornerShape(Tokens.RadiusButton))
            .glassInset(RoundedCornerShape(Tokens.RadiusButton))
            .border(
                BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                RoundedCornerShape(Tokens.RadiusButton),
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            data.message,
            modifier = Modifier.weight(1f, fill = false),
            style = AppTextStyle.merge(TextStyle(fontSize = 15.sp, color = Color.White)),
        )
        if (data.actionLabel != null) {
            Spacer(Modifier.width(16.dp))
            Box(
                modifier = Modifier.pressScale(pressedScale = 0.94f, hapticType = null) {
                    data.action?.invoke()
                    onDismiss()
                }.padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                BasicText(
                    data.actionLabel,
                    style = AppTextStyle.merge(
                        TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = accentSolid()),
                    ),
                )
            }
        }
    }
}

/** iOS-style loading spinner: rotating accent arc on a faint ring. */
@Composable
private fun IosSpinner(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "spinner")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spinnerRotation",
    )
    val accent = accentSolid()
    Canvas(modifier = modifier.size(44.dp)) {
        val stroke = 4.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = Color.White.copy(alpha = 0.15f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = stroke, cap = StrokeCap.Round,
            ),
        )
        drawArc(
            color = accent,
            startAngle = -90f + rotation,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = stroke, cap = StrokeCap.Round,
            ),
        )
    }
}

/** Progress ring (PWA "Me" tab): 115dp ring, 11dp stroke, round cap,
 * white 22% track — drawn on Canvas, no Material indicator. */
@Composable
private fun ProgressRing(progress: Float, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(600, easing = CubicBezierEasing(0.34f, 1.3f, 0.64f, 1f)),
        label = "ring",
    )
    val accent = accentSolid()
    Canvas(modifier = modifier) {
        val stroke = 11.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = Color.White.copy(alpha = 0.22f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = stroke, cap = StrokeCap.Round,
            ),
        )
        if (animated > 0f) {
            drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke, cap = StrokeCap.Round,
                ),
            )
        }
    }
}

/** Stats pill (Espresso .stats): 28dp charcoal-glass pill, padding
 * 13dp vertical / 20dp horizontal (no fixed height — PWA lets the
 * content define it), four white line icons — trophy = overall %,
 * target = due today / daily goal, gem = XP, flame = streak. Latin
 * digits in Inter, 18sp. */
@Composable
private fun DuoStatsBar(overallPct: Int, todayDue: Int, dailyGoal: Int, xp: Int, streak: Int) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .cssShadow(RoundedCornerShape(Tokens.RadiusNav), 18.dp, 40.dp, 0.55f)
            .background(charcoalGlass(), RoundedCornerShape(Tokens.RadiusNav))
            .glassInset(RoundedCornerShape(Tokens.RadiusNav))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(Tokens.RadiusNav))
            .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // PWA DOM order (RTL → flame sits at the right edge):
        // flame 22, gem 21, target 22, trophy 21.
        StatPillItem(PwaIcons.flame, streak.toString(), 22.dp)
        StatPillItem(PwaIcons.gem, xp.toString(), 21.dp)
        StatPillItem(PwaIcons.target, "$todayDue/$dailyGoal", 22.dp)
        StatPillItem(PwaIcons.trophy, "$overallPct%", 21.dp)
    }
}

@Composable
private fun StatPillItem(icon: ImageVector, text: String, iconSize: Dp = 22.dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PwaIcon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(iconSize))
        Spacer(Modifier.width(6.dp))
        BasicText(text, style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)))
    }
}


/** Settings sheet content (custom bottom sheet, opened from the gear):
 * daily-goal glass slider (5-word steps, live value label) and the
 * auto-speak iOS switch. */
@Composable
private fun SettingsSheet(
    dailyGoal: Int,
    onGoalChange: (Int) -> Unit,
    autoSpeak: Boolean,
    onAutoSpeakChange: (Boolean) -> Unit,
    onClose: () -> Unit,
) {
    val haptic = rememberStrongHaptic()
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
    ) {
        BasicText("تنظیمات", style = AppTextStyle.merge(TypeTitleLarge).merge(TextStyle(fontWeight = FontWeight.Black)))
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText("هدف روزانه", style = AppTextStyle.merge(TextStyle(fontWeight = FontWeight.Bold)))
            BasicText("${faDigits(dailyGoal)} واژه در روز", style = AppTextStyle.merge(TextStyle(color = accentSolid(), fontWeight = FontWeight.SemiBold)))
        }
        GlassRangeSlider(
            value = dailyGoal,
            onValueChange = onGoalChange,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BasicText("تلفظ خودکار", style = AppTextStyle.merge(TextStyle(fontWeight = FontWeight.Bold)))
                BasicText("با باز شدن هر فلش‌کارت، تلفظ آلمانی پخش می‌شود", style = AppTextStyle.merge(TextStyle(fontSize = 13.sp, color = Tokens.Muted)))
            }
            IosSwitch(checked = autoSpeak) {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onAutoSpeakChange(it)
            }
        }
        Spacer(Modifier.height(20.dp))
        GlassWideButton("بستن", PwaIcons.x, Modifier.align(Alignment.End).widthIn(min = 96.dp)) { onClose() }
    }
}

private data class NavTab(val screen: Screen, val icon: ImageVector, val label: String)

/**
 * Floating bottom nav (Espresso .nav-bar): 28dp charcoal-glass pill,
 * five 56dp squircle icon-only tiles, no text labels. Selected tile is
 * the accent gradient; unselected tiles are translucent white.
 */
@Composable
private fun FloatingNav(tab: Screen, onTab: (Screen) -> Unit) {
    // PWA bottom deck, RTL order: Home (selected) -> Layers -> Folder
    // -> Zap -> User. The screens behind them stay DEweg's five tabs:
    // Learn = layers of levels, Practice = folders of decks,
    // QuizTab = the PWA quiz (word-bank, works at 0 progress),
    // Progress = my profile/stats. The SRS review lives in the drawer
    // ("مرور امروز") and the Practice screen, not on this bar.
    val tabs = listOf(
        NavTab(Screen.Home, PwaIcons.home, "خانه"),
        NavTab(Screen.Learn, PwaIcons.layers, "یادگیری"),
        NavTab(Screen.Practice, PwaIcons.folder, "تمرین"),
        NavTab(Screen.QuizTab, PwaIcons.zap, "آزمون"),
        NavTab(Screen.Progress, PwaIcons.user, "پیشرفت"),
    )
    val index = when (tab) {
        is Screen.Home -> 0
        is Screen.Learn -> 1
        is Screen.Practice -> 2
        is Screen.QuizTab -> 3
        else -> 4
    }
    Box(
        // PWA nav.bottom: 16dp side margins, 12dp bottom margin.
        modifier = Modifier.widthIn(max = 576.dp).fillMaxWidth().padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(72.dp)
                .cssShadow(RoundedCornerShape(Tokens.RadiusNav), 18.dp, 40.dp, 0.55f)
                .background(charcoalGlass(), RoundedCornerShape(Tokens.RadiusNav))
                // .nav-bar has no side insets: inset 0 1px 0 .34 + inset 0 -18px 30px .32
                .glassInset(RoundedCornerShape(Tokens.RadiusNav), leftAlpha = 0f, rightAlpha = 0f)
                .border(
                    BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                    RoundedCornerShape(Tokens.RadiusNav),
                )
                // PWA .nav-bar: padding 8dp, gap 4dp, space-evenly.
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { i, t ->
                val selected = i == index
                // The bolt (quiz) tab is NEVER disabled: the PWA quiz is
                // built from the word bank and works at 0 progress. The
                // v4.1.3 bug was gating this tile on totalDue > 0.
                Box(
                    modifier = Modifier.size(56.dp)
                        .semantics { role = Role.Tab; this.selected = selected }
                        // PWA .glass-btn:active press scale .94.
                        .pressScale(pressedScale = 0.94f) { onTab(t.screen) }
                        .then(
                            if (selected) Modifier
                                .cssShadow(RoundedCornerShape(Tokens.RadiusTile), 8.dp, 20.dp, 0.5f)
                                // PWA .nav-btn.sel: accent UNDER the dark overlay
                                // gradient — NOT a bright solid blue.
                                .background(accentBrush(), RoundedCornerShape(Tokens.RadiusTile))
                                .background(NavSelOverlayBrush, RoundedCornerShape(Tokens.RadiusTile))
                                // PWA inset top highlight rgba(255,255,255,.55):
                                // approximated with a top sheen (no inset
                                // shadows in Compose).
                                .glassInset(
                                    RoundedCornerShape(Tokens.RadiusTile),
                                    topAlpha = 0.55f, bottomAlpha = 0.30f, bottomSpread = 14.dp,
                                    leftAlpha = 0f, rightAlpha = 0f,
                                )
                            // PWA unselected .nav-btn: dark glass only (the
                            // bar's glass shows through), no fill, no border.
                            else Modifier,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    PwaIcon(
                        t.icon,
                        contentDescription = t.label,
                        modifier = Modifier.size(25.dp),
                        tint = Color.White,
                    )
                }
            }
        }
    }
}

/**
 * Strong haptics (v4.1.5): the user asked for much stronger feedback.
 * Compose's HapticFeedbackType intensities are fixed by the system and
 * feel weak, so the four types this app uses are mapped onto raw
 * Vibrator patterns at max amplitude (255):
 *  - LongPress (every press/tap): one firm 40 ms buzz;
 *  - SegmentTick (slider steps, theme dots, settings switch): a short
 *    sharp 15 ms tick, clearly distinct from the press buzz;
 *  - Confirm (quiz correct): two pulses, 30 ms then 40 ms;
 *  - Reject (quiz wrong): a heavier double pulse, 60 ms then 90 ms.
 * minSdk is 26, so VibrationEffect is always available; if the device
 * has no vibrator (or vibrate() throws, e.g. the VIBRATE permission is
 * missing), it falls back to the Compose haptic so feedback never
 * crashes. Requires the VIBRATE permission in the manifest.
 *
 * The drawer "لرزش" toggle gates everything here: when the persisted
 * preference is off this returns before touching the Vibrator AND
 * before the Compose fallback, so no call site can buzz. Reading the
 * preference through the passed context keeps the gate impossible to
 * desync from the toggle (Android caches the SharedPreferences
 * instance, and apply() updates it in memory immediately).
 */
private fun vibrateStrong(context: Context, type: HapticFeedbackType, fallback: HapticFeedback) {
    val hapticEnabled = context
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean(KEY_HAPTIC_ENABLED, true)
    if (!hapticEnabled) return
    val effect = when (type) {
        HapticFeedbackType.LongPress ->
            VibrationEffect.createOneShot(40, 255)
        HapticFeedbackType.SegmentTick ->
            VibrationEffect.createOneShot(15, 255)
        HapticFeedbackType.Confirm ->
            VibrationEffect.createWaveform(
                longArrayOf(0, 30, 40, 40),
                intArrayOf(0, 255, 0, 255),
                -1,
            )
        HapticFeedbackType.Reject ->
            VibrationEffect.createWaveform(
                longArrayOf(0, 60, 50, 90),
                intArrayOf(0, 255, 0, 255),
                -1,
            )
        else -> null
    }
    val vibrator = if (effect != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.getSystemService(Vibrator::class.java)
    } else {
        null
    }
    if (effect == null || vibrator == null || !vibrator.hasVibrator()) {
        fallback.performHapticFeedback(type)
        return
    }
    runCatching { vibrator.vibrate(effect) }
        .onFailure { fallback.performHapticFeedback(type) }
}

/**
 * Drop-in replacement for the Compose [HapticFeedback] handle: same
 * `performHapticFeedback(type)` call shape at every existing call site,
 * but routed through [vibrateStrong] for real amplitude control.
 */
private class StrongHaptic(
    private val context: Context,
    private val fallback: HapticFeedback,
) {
    fun performHapticFeedback(type: HapticFeedbackType) =
        vibrateStrong(context, type, fallback)
}

@Composable
private fun rememberStrongHaptic(): StrongHaptic {
    val context = LocalContext.current
    val fallback = LocalHapticFeedback.current
    return remember(context, fallback) { StrongHaptic(context, fallback) }
}

/**
 * Press feedback without ripple: slight scale-down while pressed, plus a
 * thin border when keyboard/TalkBack focused (indication=null removes the
 * default focus highlight, so focus must stay visible some other way).
 */
private fun Modifier.pressScale(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    hapticType: HapticFeedbackType? = HapticFeedbackType.LongPress,
    onClick: () -> Unit,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val haptic = rememberStrongHaptic()
    // Strong haptic on press-down via vibrateStrong: LongPress (a firm
    // 40 ms max-amplitude buzz) by default. Call sites override it for
    // step ticks (SegmentTick, 15 ms) or pass null when the result
    // carries its own feedback (quiz Confirm/Reject).
    LaunchedEffect(pressed) {
        if (pressed && hapticType != null) haptic.performHapticFeedback(hapticType)
    }
    val scale by animateFloatAsState(
        if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "press",
    )
    this
        .graphicsLayer {
            scaleX = scale; scaleY = scale
            alpha = if (pressed) 0.94f else 1f
        }
        .border(
            BorderStroke(1.5.dp, if (focused) accentSolid() else Color.Transparent),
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
 * Espresso primary button: 56dp, 16dp radius, accent-gradient face
 * (secondary: charcoal glass). Press feedback via pressScale (0.96 spring).
 */
@Composable
private fun ChunkyButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, secondary: Boolean = false) {
    Box(
        modifier = modifier.fillMaxWidth().height(56.dp)
            .cssShadow(RoundedCornerShape(Tokens.RadiusButton), 18.dp, 40.dp, 0.55f)
            .then(
                if (secondary) Modifier.background(GlassFillBrush, RoundedCornerShape(Tokens.RadiusButton))
                // PWA big-btn: accent UNDER the 120deg dark tint overlay.
                else Modifier.background(accentBrush(), RoundedCornerShape(Tokens.RadiusButton))
                    .background(TintOverlayBrush, RoundedCornerShape(Tokens.RadiusButton)),
            )
            .glassInset(RoundedCornerShape(Tokens.RadiusButton))
            .border(
                BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                RoundedCornerShape(Tokens.RadiusButton),
            )
            .pressScale(pressedScale = 0.94f) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text, style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)))
    }
}

/** PWA `.progress-track` / `.progress-fill`: 14dp pill, white 10% fill, 1px
 * white 14% border, `inset 0 2px 5px rgba(0,0,0,.5)`; the fill is the accent
 * gradient with `inset 0 1px 0 rgba(255,255,255,.55)`. */
@Composable
private fun ThinProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(500, easing = CubicBezierEasing(0.34f, 1.3f, 0.64f, 1f)),
        label = "thinbar",
    )
    val track = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier.height(14.dp)
            .background(Color.White.copy(alpha = 0.10f), track)
            .glassInset(
                track,
                topAlpha = 0f, bottomAlpha = 0f, leftAlpha = 0f, rightAlpha = 0f,
                topDark = 0.5f, topDarkSpread = 6.dp,
            )
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)), track),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(animated).fillMaxHeight()
                .background(accentBrush(), track)
                .glassInset(
                    track,
                    topAlpha = 0.55f, bottomAlpha = 0f, leftAlpha = 0f, rightAlpha = 0f,
                ),
        )
    }
}

/**
 * Daily-goal slider, exact preview/PWA `.glass-range`, hand-built from
 * foundation gestures (no Material Slider): 18dp glass track (white
 * 20%, white 22% border, inset shading) with the accent fill growing
 * from the right (RTL), 34dp accent thumb with a 2dp white 90% border
 * and soft shadow, 5/50 end labels, discrete 5-word steps over 5..50,
 * a haptic tick per crossed step. The thumb centre reaches the track
 * ends exactly at min/max.
 */
@Composable
private fun GlassRangeSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = rememberStrongHaptic()
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val fraction = ((value - 5).toFloat() / 45f).coerceIn(0f, 1f)
    Column(modifier = modifier) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().height(44.dp)
                .semantics { contentDescription = "هدف روزانه" }
                .pointerInput(Unit) {
                    fun update(xPx: Float) {
                        val inset = 17.dp.toPx()
                        val trackWidth = (size.width - 2f * inset).coerceAtLeast(1f)
                        // RTL: min sits at the right end, max at the left.
                        val f = ((size.width - inset - xPx) / trackWidth).coerceIn(0f, 1f)
                        val next = 5 + (f * 45f / 5f).roundToInt() * 5
                        if (next != currentValue) {
                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            currentOnValueChange(next)
                        }
                    }
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> update(offset.x) },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            update(change.position.x)
                        },
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val inset = 17.dp.toPx()
                        val trackWidth = (size.width - 2f * inset).coerceAtLeast(1f)
                        val f = ((size.width - inset - offset.x) / trackWidth).coerceIn(0f, 1f)
                        val next = 5 + (f * 45f / 5f).roundToInt() * 5
                        if (next != currentValue) {
                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            currentOnValueChange(next)
                        }
                    }
                },
        ) {
            val trackWidth = maxWidth - 34.dp
            // Track (inset by the thumb radius so its ends line up with
            // the thumb centres at min/max).
            Box(
                modifier = Modifier.align(Alignment.Center)
                    .fillMaxWidth().padding(horizontal = 17.dp).height(18.dp)
                    .background(Color.White.copy(alpha = 0.20f), RoundedCornerShape(999.dp))
                    .glassInset(
                        RoundedCornerShape(999.dp),
                        topAlpha = 0.35f, bottomAlpha = 0f, leftAlpha = 0f, rightAlpha = 0f,
                        topDark = 0.45f, topDarkSpread = 8.dp,
                    )
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)), RoundedCornerShape(999.dp)),
            )
            // Accent fill from the right (RTL start) up to the thumb.
            if (fraction > 0f) {
                Box(
                    modifier = Modifier.align(Alignment.CenterStart)
                        .padding(start = 17.dp)
                        .width(trackWidth * fraction).height(18.dp)
                        .background(accentBrush(), RoundedCornerShape(999.dp))
                        .glassInset(
                            RoundedCornerShape(999.dp),
                            topAlpha = 0.35f, bottomAlpha = 0f, leftAlpha = 0f, rightAlpha = 0f,
                        ),
                )
            }
            // Thumb: centre travels the track between its two ends.
            val density = LocalDensity.current
            Box(
                modifier = Modifier.align(Alignment.CenterStart)
                    .graphicsLayer {
                        val travel = with(density) { trackWidth.toPx() }
                        translationX = -travel * fraction
                    }
                    .size(34.dp)
                    .cssShadow(CircleShape, 6.dp, 16.dp, 0.55f)
                    .background(accentBrush(), CircleShape)
                    .border(BorderStroke(2.dp, Color.White.copy(alpha = 0.9f)), CircleShape),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText("5", style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 12.sp, color = Tokens.Muted)))
            BasicText("50", style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 12.sp, color = Tokens.Muted)))
        }
    }
}

/** Glass pill button (Espresso .lesson-actions): 48dp, 16dp radius.
 * PWA buttons are `glass` + `tinted(plate)`: the plate colour UNDER
 * the 120deg dark overlay — never the raw saturated gradient. */
@Composable
private fun GlassPillButton(text: String, icon: ImageVector, brush: Brush, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.height(48.dp)
            .cssShadow(RoundedCornerShape(16.dp), 18.dp, 40.dp, 0.55f)
            .background(brush, RoundedCornerShape(16.dp))
            .background(TintOverlayBrush, RoundedCornerShape(16.dp))
            .glassInset(RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(16.dp))
            .pressScale(pressedScale = 0.94f) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PwaIcon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
            Spacer(Modifier.width(8.dp))
            BasicText(text, style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)))
        }
    }
}

/**
 * Espresso lesson card (28dp charcoal glass): big German title 30sp +
 * Persian subtitle, 82dp glass node with coloured plate, thin blue
 * progress bar, two coloured-glass pill buttons (flashcards / word list).
 */
@Composable
private fun LessonCard(
    group: GroupInfo,
    lessonNo: Int,
    plate: PlateColor,
    nextPlate: PlateColor,
    onCards: () -> Unit,
    onWords: () -> Unit,
) {
    val plateBrush = plate.grad
    val nextBrush = nextPlate.grad
    val deTitle = if (group.id.isNotEmpty() && group.de.startsWith(group.id)) {
        group.de.removePrefix(group.id).trim()
    } else {
        group.de
    }
    val pct = if (group.wordCount > 0u) group.mastered.toFloat() / group.wordCount.toFloat() else 0f
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Tokens.RadiusCard),
        border = glassBorder(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    BasicText("درس ${faDigits(lessonNo)}", style = AppTextStyle.merge(TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.85f))))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        BasicText(deTitle, modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color.White, textAlign = TextAlign.Start, lineHeight = 38.sp)))
                    }
                    if (group.fa.isNotEmpty()) {
                        BasicText(group.fa, style = AppTextStyle.merge(TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Box(modifier = Modifier.size(82.dp), contentAlignment = Alignment.Center) {
                    // PWA .node-plate: inset 2px -> 78dp plate, rotate 24 deg,
                    // translate (+9,-9)dp, peeking out top-right; shadow
                    // 0 18px 34px black 60%.
                    Box(
                        modifier = Modifier.size(78.dp).offset(x = 9.dp, y = (-9).dp)
                            .rotate(24f)
                            .cssShadow(RoundedCornerShape(Tokens.RadiusNode), 18.dp, 34.dp, 0.6f)
                            .alpha(0.98f)
                            .background(plateBrush, RoundedCornerShape(Tokens.RadiusNode)),
                    )
                    // PWA .node-glass: the dark gradient is layered OVER
                    // the plate colour, so the plate tints the face. The
                    // plate UNDER the face is darkened 50% so the face
                    // reads deep navy, not vivid bright.
                    Box(
                        modifier = Modifier.size(82.dp)
                            .cssShadow(RoundedCornerShape(Tokens.RadiusNode), 16.dp, 32.dp, 0.55f)
                            .background(facePlateBrush(plate, 1), RoundedCornerShape(Tokens.RadiusNode))
                            .background(nodeFaceBrush(1), RoundedCornerShape(Tokens.RadiusNode))
                            .nodeGlassInset(RoundedCornerShape(Tokens.RadiusNode))
                            .border(
                                BorderStroke(1.dp, Color.White.copy(alpha = 0.38f)),
                                RoundedCornerShape(Tokens.RadiusNode),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        PwaIcon(
                            lessonNodeIcon(lessonNo),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // PWA .progress-row: track FIRST, percent last, gap 12 (in RTL the
            // track sits at the right and the percent at the left).
            Row(verticalAlignment = Alignment.CenterVertically) {
                ThinProgressBar(pct, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                BasicText("${(pct * 100).roundToInt()}%", style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)))
            }
            Spacer(Modifier.height(4.dp))
            BasicText("${faDigits(group.mastered.toInt())} از ${faDigits(group.wordCount.toInt())} لغت یاد گرفته شده", style = AppTextStyle.merge(TextStyle(fontSize = 14.sp, color = Color.White.copy(alpha = 0.85f))))
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPillButton("فلش‌کارت", PwaIcons.copy, plateBrush, Modifier.weight(1f), onCards)
                GlassPillButton("فهرست لغات", PwaIcons.book, nextBrush, Modifier.weight(1f), onWords)
            }
        }
    }
}

/**
 * Espresso zigzag path node: 82dp squircle, coloured plate behind
 * rotated 24° and offset (9,-9)dp, dark glass face. Plates cycle the
 * GlassIcons palette, re-anchored so the current node is the accent.
 * Completed = white check, current = white star + "شروع کن" pill,
 * upcoming = white lock. Label below is mastered/total.
 */
@Composable
private fun PathNode(
    group: GroupInfo,
    state: Int, // 0 done, 1 current, 2 upcoming
    offsetDp: Int,
    plate: PlateColor,
    onClick: () -> Unit,
) {
    val nodeShape = RoundedCornerShape(Tokens.RadiusNode)
    // Locked plate (PWA .node-locked): muted grey-purple + opacity .82.
    val plateBrush = if (state == 2) plate.mutedGrad else plate.grad
    // Layout (no overlap by construction): pill row (current only) with a
    // 8dp gap (PWA .start-pill margin-bottom 8px), then the 82dp node,
    // then an 8dp gap (PWA .node-label margin-top 8px), then the label
    // fully below the node + rotated plate. The pill draws above the plate
    // (zIndex) so the plate can never clip it. Non-current nodes get a
    // matching 32dp top spacer so the zigzag rhythm stays aligned.
    Column(
        // PWA .path: gap 20 between nodes (list spacing 12 + 8).
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (state == 1) {
            Box(
                modifier = Modifier.offset(x = offsetDp.dp).zIndex(2f)
                    // PWA start-pill: `glass` + `tinted(accent)` — the
                    // accent plate UNDER the 120deg dark overlay.
                    .cssShadow(RoundedCornerShape(999.dp), 18.dp, 40.dp, 0.55f)
                    .background(accentBrush(), RoundedCornerShape(999.dp))
                    .background(TintOverlayBrush, RoundedCornerShape(999.dp))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                BasicText("شروع کن", style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)))
            }
            Spacer(Modifier.height(8.dp))
        }
        Box(
            modifier = Modifier.offset(x = offsetDp.dp).size(82.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Offset rotated plate behind the glass tile.
            // PWA .node-plate: inset 2px -> 78dp plate, rotate 24 deg,
            // translate (+9,-9)dp, peeking out top-right; shadow
            // 0 18px 34px black 60%; locked opacity .82.
            Box(
                modifier = Modifier.size(78.dp).offset(x = 9.dp, y = (-9).dp)
                    .rotate(24f)
                    .cssShadow(nodeShape, 18.dp, 34.dp, 0.6f)
                    .alpha(if (state == 2) 0.82f else 0.98f)
                    .background(plateBrush, nodeShape),
            )
            // PWA .node-glass: the dark gradient is layered OVER the
            // plate colour, so the plate tints the face. The plate UNDER
            // the face is darkened 50% so the face reads deep navy.
            Box(
                modifier = Modifier.size(82.dp)
                    // PWA .node-current .node-glass { animation: glowpulse 2.2s }
                    .glowPulse(state == 1)
                    .cssShadow(nodeShape, 16.dp, 32.dp, 0.55f)
                    .background(facePlateBrush(plate, state), nodeShape)
                    .background(nodeFaceBrush(state), nodeShape)
                    .nodeGlassInset(nodeShape)
                    .border(
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.38f)),
                        nodeShape,
                    )
                    // PWA .node-wrap:active scale .92.
                    .pressScale(pressedScale = 0.92f) { onClick() },
                contentAlignment = Alignment.Center,
            ) {
                when (state) {
                    0 -> PwaIcon(
                        PwaIcons.check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                    1 -> PwaIcon(
                        PwaIcons.star,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                    else -> PwaIcon(
                        PwaIcons.lock,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        BasicText("${group.mastered}/${group.wordCount}", modifier = Modifier.offset(x = offsetDp.dp), style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.85f), textAlign = TextAlign.Center)))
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
    val heroSec = list.firstOrNull { it.mastered < it.wordCount } ?: list.firstOrNull()
    val pathGroups = remember(storeJson, repo, heroSec?.key) {
        if (heroSec == null) emptyList() else groups(heroSec.key, storeJson)
    }
    val currentIndex = pathGroups.indexOfFirst { !it.completed }
        .let { if (it < 0) pathGroups.lastIndex else it }
    val currentGroup = pathGroups.getOrNull(currentIndex)
    // GlassIcons plate cycle, re-anchored so the current node is the accent.
    val accentIdx = PlatePalette.indexOf(currentAccent)
    fun plateFor(index: Int): PlateColor {
        val n = PlatePalette.size
        val idx = ((accentIdx + (index - currentIndex)) % n + n) % n
        return PlatePalette[idx]
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        // Bottom clearance so the last path item scrolls fully clear of
        // the floating pill nav (nav ~92dp + 24dp clearance).
        contentPadding = PaddingValues(bottom = 150.dp),
    ) {
        if (heroSec != null && currentGroup != null) {
            item {
                Column {
                    Spacer(Modifier.height(4.dp))
                    LessonCard(
                        group = currentGroup,
                        lessonNo = currentIndex + 1,
                        plate = plateFor(currentIndex),
                        nextPlate = plateFor(currentIndex + 1),
                        onCards = {
                            onCards(
                                "فلش‌کارت ${groupTitle(currentGroup, repo)}",
                                heroSec.key,
                                words(heroSec.key, currentGroup.id),
                            )
                        },
                        onWords = { onTopic(heroSec, currentGroup) },
                    )
                }
            }
            itemsIndexed(pathGroups, key = { _, g -> g.id }) { index, group ->
                val state = when {
                    group.completed -> 0
                    index == currentIndex -> 1
                    else -> 2
                }
                // Zigzag: 0, -56, -84, -56, 0, 56, 84, 56, ... (dp)
                val offsets = listOf(0, -58, -88, -58, 0, 58, 88, 58)
                PathNode(
                    group = group,
                    state = state,
                    offsetDp = offsets[index % offsets.size],
                    plate = plateFor(index),
                ) { onTopic(heroSec, group) }
            }
        }
        item { RepoSwitcher(repo, list.sumOf { it.wordCount.toInt() }, onSwitchRepo) }
        // Practical topics exist only in the current repository.
        if (repo == REPO_CURRENT) {
            item {
                BasicText("موضوعات کاربردی", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)))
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
                            shape = RoundedCornerShape(16.dp),
                            border = glassBorder(),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                PwaIcon(topic.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.height(4.dp))
                                BasicText(topic.fa, style = AppTextStyle.merge(TextStyle(fontWeight = FontWeight.SemiBold)))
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

/** Repository switcher in Espresso glass: two 20dp glass buttons side by
 * side (PWA `.chips button`): the selected one wears the accent plate under
 * the dark tint, the other is plain `.glass`. */
@Composable
private fun RepoSwitcher(repo: String, totalWords: Int, onSwitch: (String) -> Unit) {
    Column {
        BasicText("مخزن واژه‌ها", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)))
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RepoOption(
                title = "مخزن فعلی",
                subtitle = if (repo == REPO_CURRENT) "${faDigits(totalWords)} واژه" else "A1 تا B2",
                selected = repo == REPO_CURRENT,
                modifier = Modifier.weight(1f),
            ) { onSwitch(REPO_CURRENT) }
            RepoOption(
                title = "Starten wir!",
                subtitle = if (repo == REPO_STARTEN_WIR) "${faDigits(totalWords)} واژه · لکسیون" else "A1–B1 لکسیون + B2 Goethe",
                selected = repo == REPO_STARTEN_WIR,
                modifier = Modifier.weight(1f),
            ) { onSwitch(REPO_STARTEN_WIR) }
        }
        if (repo == REPO_STARTEN_WIR) {
            Spacer(Modifier.height(6.dp))
            BasicText("سطح B2 از مخزن فعلی است؛ Starten wir! جلد B2 ندارد.", style = AppTextStyle.merge(TextStyle(fontSize = 13.sp, color = Tokens.Muted)))
        }
    }
}

@Composable
private fun RepoOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(Tokens.RadiusButton)
    Box(
        modifier = modifier
            .cssShadow(shape, 18.dp, 40.dp, 0.55f)
            .then(
                if (selected) Modifier.background(accentBrush(), shape).background(TintOverlayBrush, shape)
                else Modifier.background(GlassFillBrush, shape),
            )
            .glassInset(shape)
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), shape)
            .pressScale(pressedScale = 0.94f) { onClick() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BasicText(title, style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)))
            BasicText(subtitle, style = AppTextStyle.merge(TextStyle(color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, textAlign = TextAlign.Center)))
        }
    }
}

@Composable
private fun SectionCard(sec: SectionInfo, onClick: () -> Unit) {
    // Espresso `.glass.lesson-card`: 28dp glass, 16dp padding.
    GlassCard(
        modifier = Modifier.fillMaxWidth().pressScale(pressedScale = 0.97f) { onClick() },
        shape = RoundedCornerShape(Tokens.RadiusCard),
        border = glassBorder(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Per-level tag (PWA spec): LTR, 900/21sp, per-level gradient.
                Box(
                    modifier = Modifier.background(levelTagBrush(sec.key), RoundedCornerShape(14.dp))
                        // PWA tinted(): plate under the 120deg dark overlay
                        .background(TintOverlayBrush, RoundedCornerShape(14.dp))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        BasicText(sec.key.uppercase(), style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)))
                    }
                }
                if (sec.due > 0u) {
                    BasicText("${faDigits(sec.due.toInt())} مرور", style = AppTextStyle.merge(TextStyle(color = accentSolid(), fontWeight = FontWeight.SemiBold)))
                }
            }
            Spacer(Modifier.height(8.dp))
            BasicText(sec.title, style = AppTextStyle.merge(TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)))
            Spacer(Modifier.height(6.dp))
            BasicText("${faDigits(sec.wordCount.toInt())} واژه در ${faDigits(sec.groupCount.toInt())} گروه", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
            Spacer(Modifier.height(10.dp))
            GradientProgressBar(
                if (sec.wordCount > 0u) sec.mastered.toFloat() / sec.wordCount.toFloat() else 0f,
            )
            Spacer(Modifier.height(6.dp))
            BasicText("یادگرفته‌شده: ${faDigits(sec.mastered.toInt())} از ${faDigits(sec.wordCount.toInt())}", style = AppTextStyle.merge(TextStyle(fontSize = 13.sp, color = Tokens.Muted)))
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
            .cssShadow(RoundedCornerShape(16.dp), 18.dp, 40.dp, 0.55f)
            // PWA action buttons are `glass` + `tinted(brush)`: the brush
            // UNDER the 120deg dark overlay, never raw saturated colour.
            .background(brush, RoundedCornerShape(16.dp))
            .background(TintOverlayBrush, RoundedCornerShape(16.dp))
            .glassInset(RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(16.dp))
            .pressScale(pressedScale = 0.94f) { onClick() }
            .padding(horizontal = 24.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                PwaIcon(icon, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(6.dp))
            }
            BasicText(text, style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)))
        }
    }
}

@Composable
private fun LearnScreen(list: List<SectionInfo>, repo: String, onSwitchRepo: (String) -> Unit, onSection: (SectionInfo) -> Unit) {
    var levelFilter by remember { mutableStateOf<String?>(null) }
    val shown = if (levelFilter == null) list else list.filter { it.key == levelFilter }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        // Bottom clearance so the last card scrolls fully clear of
        // the floating pill nav (nav ~92dp + 24dp clearance).
        contentPadding = PaddingValues(bottom = 150.dp),
    ) {
        item {
            BasicText("یادگیری", style = AppTextStyle.merge(TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Black)))
            Spacer(Modifier.height(4.dp))
            BasicText("سطح را انتخاب کن، بعد گروه و واژه‌ها.", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
            Spacer(Modifier.height(8.dp))
        }
        item { RepoSwitcher(repo, list.sumOf { it.wordCount.toInt() }, onSwitchRepo) }
        item {
            // Level filter chips (custom glass chips).
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LessonFilterChip("همه", levelFilter == null) { levelFilter = null }
                listOf("a1", "a2", "b1", "b2").forEach { key ->
                    LessonFilterChip(key.uppercase(), levelFilter == key) {
                        levelFilter = if (levelFilter == key) null else key
                    }
                }
            }
        }
        items(shown, key = { it.key }) { sec ->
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
    onReview: () -> Unit,
) {
    val allGroup = GroupInfo("", "", "همه واژه‌ها", "", 0u, 0u, false)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            BasicText("تمرین", style = AppTextStyle.merge(TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold)))
            Spacer(Modifier.height(4.dp))
            BasicText("برای هر سطح فلش‌کارت بزن یا آزمون بده.", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
            Spacer(Modifier.height(8.dp))
        }
        // Review-today (the PWA
        // has no floating menu, so it lives here as a plain glass button).
        item { GlassWideButton("مرور امروز", PwaIcons.rotate, Modifier.fillMaxWidth(), onReview) }
        items(list, key = { it.key }) { sec ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                border = glassBorder(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BasicText(sec.title, style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)))
                    Spacer(Modifier.height(4.dp))
                    BasicText("${faDigits(sec.wordCount.toInt())} واژه", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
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
/**
 * Progress screen rebuilt to match the Espresso PWA "Me" tab exactly:
 * stats pill, big progress ring, theme picker, daily goal, per-lesson
 * progress rows, TTS test, backup, Developer box, clear progress.
 * All numbers Latin, all icons OUTLINE, all surfaces dark PWA glass.
 * Values are real (store-driven); only layout/styling follows the PWA.
 */
private fun ProgressScreen(
    list: List<SectionInfo>,
    dailyGoal: Int,
    onGoalChange: (Int) -> Unit,
    themeId: String,
    onThemeChange: (String) -> Unit,
    streak: Int,
    xp: Int,
    totalDue: Int,
    doneToday: Int,
    onTestTts: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onClearProgress: () -> Unit,
) {
    val totalWords = list.sumOf { it.wordCount.toInt() }
    val totalMastered = list.sumOf { it.mastered.toInt() }
    val overallPct = if (totalWords > 0) (totalMastered * 100 / totalWords) else 0
    val pctFloat = if (totalWords > 0) totalMastered.toFloat() / totalWords.toFloat() else 0f
    var showClearConfirm by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        // Bottom clearance so the last item scrolls fully clear of
        // the floating pill nav (nav ~92dp + 24dp clearance).
        contentPadding = PaddingValues(bottom = 150.dp),
    ) {
        // 1. Big progress ring (PWA "Me" tab).
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Tokens.RadiusCard),
                border = glassBorder(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // PWA ring: 128 box, r=52 + stroke 11 → 115dp ring, track white
                    // 22%, round cap, no gap between progress and track.
                    Box(modifier = Modifier.size(128.dp), contentAlignment = Alignment.Center) {
                        ProgressRing(progress = pctFloat, modifier = Modifier.size(115.dp))
                        BasicText("$overallPct%", style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color.White)))
                    }
                    Spacer(Modifier.height(12.dp))
                    BasicText("${faDigits(totalMastered)} از ${faDigits(totalWords)} لغت را یاد گرفتی", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, color = Color.White)))
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        RingMeta(PwaIcons.flame, "${faDigits(streak)} روز پیاپی")
                        BasicText("·", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted, fontSize = 18.sp)))
                        RingMeta(PwaIcons.gem, "${faDigits(xp)} امتیاز")
                        BasicText("·", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted, fontSize = 18.sp)))
                        RingMeta(PwaIcons.heart, "${faDigits(totalDue)} برای مرور")
                    }
                }
            }
        }
        // 2. Theme picker (Espresso): 7 GlassIcons plate colours.
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Tokens.RadiusCard),
                border = glassBorder(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BasicText("رنگ تم", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)))
                    Spacer(Modifier.height(4.dp))
                    BasicText("رنگ گره فعلی، نوار پیشرفت و دکمه‌ها را عوض می‌کند.", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, color = Tokens.Muted)))
                    Spacer(Modifier.height(12.dp))
                    // 7 fixed 44dp circles; horizontally scrollable so
                    // none is ever squeezed — all stay perfect circles.
                    // PWA .theme-row: flex-wrap + space-between of 44dp dots.
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        PlatePalette.forEach { plate ->
                            val selected = plate.id == themeId
                            // PWA .theme-dot: 44dp outer, inner .sw 34dp
                            // with a 1px white 35% border; the selected dot
                            // carries a white ring + an 18dp white check.
                            Box(
                                modifier = Modifier.size(44.dp)
                                    // PWA `.theme-dot.sel .sw`: 0 0 0 2px #000,
                                    // 0 0 0 4.5px #fff around the swatch.
                                    .then(
                                        if (selected) Modifier
                                            .border(BorderStroke(2.dp, Color.Black), CircleShape)
                                            .border(BorderStroke(4.5.dp, Color.White), CircleShape)
                                        else Modifier,
                                    )
                                    .pressScale(hapticType = HapticFeedbackType.SegmentTick) { onThemeChange(plate.id) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier.size(34.dp)
                                        .cssShadow(CircleShape, 8.dp, 18.dp, 0.5f)
                                        .background(plate.grad, CircleShape)
                                        .glassInset(
                                            CircleShape,
                                            topAlpha = 0.55f, topHeight = 1.5.dp,
                                            bottomAlpha = 0.28f, bottomSpread = 14.dp,
                                            leftAlpha = 0f, rightAlpha = 0f,
                                        )
                                        .border(
                                            BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                            CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        PwaIcon(
                                            PwaIcons.check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        // 3. Daily goal (PWA): value top-left, glass slider, done line,
        // second thin empty track.
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                border = glassBorder(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicText("هدف روزانه", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)))
                        BasicText(faDigits(dailyGoal), style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)))
                    }
                    GlassRangeSlider(
                        value = dailyGoal,
                        onValueChange = onGoalChange,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    BasicText("امروز ${faDigits(doneToday)} تمرین انجام داده‌ای.", style = AppTextStyle.merge(TextStyle(fontSize = 15.sp, color = Tokens.Muted)))
                    Spacer(Modifier.height(8.dp))
                    // PWA progressBar under the goal line: 14dp track with
                    // the accent fill for today's progress (was an empty
                    // unfilled box in v4.1.3).
                    ThinProgressBar(
                        if (dailyGoal > 0) doneToday.toFloat() / dailyGoal.toFloat() else 0f,
                        Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        // 4. Per-lesson progress (PWA "پیشرفت درس‌ها"): one row per
        // section — numbered plate-colour chip, Latin name, thin track,
        // percent at the left. Rows in lesson order.
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                border = glassBorder(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BasicText("پیشرفت درس‌ها", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)))
                    Spacer(Modifier.height(12.dp))
                    list.forEachIndexed { index, sec ->
                        val pct = if (sec.wordCount > 0u) sec.mastered.toFloat() / sec.wordCount.toFloat() else 0f
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp)
                                    .background(
                                        PlatePalette[index % PlatePalette.size].grad,
                                        RoundedCornerShape(14.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                BasicText("${index + 1}", style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    BasicText(sec.key.uppercase(), modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White, textAlign = TextAlign.Start)))
                                }
                                Spacer(Modifier.height(5.dp))
                                RowTrack(pct)
                            }
                            Spacer(Modifier.width(10.dp))
                            BasicText("${(pct * 100).roundToInt()}%", modifier = Modifier.width(48.dp), style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White, textAlign = TextAlign.End)))
                        }
                        if (index < list.lastIndex) Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
        // 5. Pronunciation test (PWA "صدای تلفظ").
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                border = glassBorder(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BasicText("صدای تلفظ", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)))
                    Spacer(Modifier.height(4.dp))
                    BasicText("صدای آلمانی، واضح و با سرعت انسانی.", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, color = Tokens.Muted)))
                    Spacer(Modifier.height(12.dp))
                    GlassWideButton("آزمایش صدا", PwaIcons.volume, Modifier.fillMaxWidth(), onTestTts)
                }
            }
        }
        // 6. Progress backup (PWA "پشتیبان پیشرفت").
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                border = glassBorder(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BasicText("پشتیبان پیشرفت", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)))
                    Spacer(Modifier.height(4.dp))
                    BasicText("پیشرفت روی همین دستگاه ذخیره می‌شود. برای نگه‌داشتنش فایل پشتیبان بگیر.", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, color = Tokens.Muted)))
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GlassWideButton("خروجی پشتیبان", PwaIcons.download, Modifier.weight(1f), onExport)
                        GlassWideButton("وارد کردن", PwaIcons.upload, Modifier.weight(1f), onImport)
                    }
                }
            }
        }
        // 7. Developer box (PWA-style, English title, DEweg repo link).
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth().pressScale {
                    uriHandler.openUri("https://github.com/MagnetiteDEV/deweg-android")
                },
                shape = RoundedCornerShape(28.dp),
                border = glassBorder(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BasicText("Developer", modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Left)))
                    Spacer(Modifier.height(4.dp))
                    BasicText("github.com/MagnetiteDEV/deweg-android", modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 16.sp, color = Color.White.copy(alpha = 0.9f), textAlign = TextAlign.Left, textDecoration = TextDecoration.Underline)))
                }
            }
        }
        // 8. Clear progress (PWA bottom action; confirm dialog).
        item {
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp).pressScale { showClearConfirm = true },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PwaIcon(
                    PwaIcons.trash,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(6.dp))
                BasicText("پاک کردن پیشرفت", style = AppTextStyle.merge(TextStyle(color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)))
            }
        }
    }
    if (showClearConfirm) {
        // PWA confirm panel: "همهٔ پیشرفت پاک شود؟" with نه / بله، پاک کن.
        GlassDialog(onDismiss = { showClearConfirm = false }) {
            PwaIcon(PwaIcons.trash, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(12.dp))
            BasicText("همهٔ پیشرفت پاک شود؟", style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)))
            Spacer(Modifier.height(8.dp))
            BasicText("همه واژه‌های یادگرفته‌شده و زنجیره روزها پاک می‌شود.", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted, fontSize = 15.sp)))
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassWideButton("نه", PwaIcons.x, Modifier.weight(1f)) { showClearConfirm = false }
                GlassPillButton("بله، پاک کن", PwaIcons.trash, GreyTintBrush, Modifier.weight(1f)) {
                    showClearConfirm = false
                    onClearProgress()
                }
            }
        }
    }
}

/** Small muted icon + text used under the progress ring. */
@Composable
private fun RingMeta(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PwaIcon(icon, contentDescription = null, tint = Tokens.Muted, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        BasicText(text, style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, color = Tokens.Muted)))
    }
}

/** Thin 8dp progress track for the per-lesson rows (PWA row track). */
@Composable
private fun RowTrack(progress: Float, modifier: Modifier = Modifier) {
    // PWA uses the same 14dp progressBar() in the per-lesson rows.
    ThinProgressBar(progress, modifier.fillMaxWidth())
}

/** Wide dark-glass button (PWA .glass button): 48dp, 16dp radius,
 * .glass fill + white 15% border — no colour tint, no saturated gradient. */
@Composable
private fun GlassWideButton(text: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.height(48.dp)
            .cssShadow(RoundedCornerShape(18.dp), 18.dp, 40.dp, 0.55f)
            .background(GlassFillBrush, RoundedCornerShape(18.dp))
            .glassInset(RoundedCornerShape(18.dp))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(18.dp))
            .pressScale(pressedScale = 0.94f) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PwaIcon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            BasicText(text, style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)))
        }
    }
}

@Composable
private fun GroupsScreen(section: SectionInfo, storeJson: String, repo: String, onGroup: (GroupInfo) -> Unit) {
    val list = remember(section.key, storeJson, repo) { groups(section.key, storeJson) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 120.dp),
    ) {
        items(list, key = { it.id }) { g ->
            GlassCard(
                modifier = Modifier.fillMaxWidth().pressScale { onGroup(g) },
                shape = RoundedCornerShape(16.dp),
                border = glassBorder(),
            ) {
                // Custom glass row: leading emoji, headline + supporting
                // text, trailing mastered/word count.
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (g.emoji.isNotEmpty()) {
                        BasicText(g.emoji, style = AppTextStyle.merge(TextStyle(fontSize = 24.sp)))
                    } else {
                        PwaIcon(PwaIcons.target, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        if (repo == REPO_STARTEN_WIR) {
                            BasicText(groupTitle(g, repo), style = AppTextStyle.merge(TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)))
                            if (g.fa.isNotEmpty()) {
                                BasicText(g.fa, style = AppTextStyle.merge(TextStyle(color = Tokens.Muted, fontSize = 13.sp)))
                            }
                        } else {
                            BasicText(g.fa.ifEmpty { g.de }, style = AppTextStyle.merge(TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                BasicText(g.de, modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(color = Tokens.Muted, fontSize = 13.sp, textAlign = TextAlign.Start)))
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    BasicText("${faDigits(g.mastered.toInt())}/${faDigits(g.wordCount.toInt())}", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted, fontSize = 13.sp)))
                }
            }
        }
    }
}

@Composable
/**
 * Words list (PWA «لغات» screen — same structure): stats pill, big bold
 * title, search pill, lesson filter chips, count line, random-practice
 * button, then one glass card per word (word big bold, meaning, muted
 * meta «extra · درس N», example + translation, two 44dp round glass
 * buttons top-left: speaker + check). All numbers Latin, all icons
 * OUTLINE, all surfaces dark PWA glass. Search/filter/TTS/mark-learned
 * logic is the existing one — only layout/styling follows the PWA.
 */
private fun WordsScreen(
    section: SectionInfo,
    group: GroupInfo,
    title: String,
    storeJson: String,
    speak: (String) -> Unit,
    onRandomPractice: (List<WordInfo>) -> Unit,
    onToggleLearned: (WordInfo, Boolean) -> Unit,
) {
    var query by remember(section.key, group.id) { mutableStateOf("") }
    // Lesson filter chips: «همه» (null) + one per group of the section,
    // in lesson order. Default = the group this screen was opened for.
    val sectionGroups = remember(section.key, storeJson) { groups(section.key, storeJson) }
    var selectedGroupId by remember(section.key, group.id) { mutableStateOf<String?>(group.id) }
    var selected by remember(section.key, group.id) { mutableStateOf<WordInfo?>(null) }
    // Words the user has answered correctly at least once (or mastered):
    // the check button's state. Recomputed when the store changes.
    val learnedIds = remember(storeJson, section.key) {
        runCatching {
            val root = JSONObject(storeJson)
            val state = if (root.has("state")) root.getJSONObject("state") else root
            val sec = state.optJSONObject(section.key) ?: return@runCatching emptySet<String>()
            val cards = sec.optJSONObject("cards") ?: return@runCatching emptySet<String>()
            val ids = mutableSetOf<String>()
            val keys = cards.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val c = cards.optJSONObject(id) ?: continue
                if (c.optInt("c", 0) > 0 || c.optDouble("m", 0.0) != 0.0) ids.add(id)
            }
            ids
        }.getOrDefault(emptySet())
    }
    val baseList = remember(section.key, selectedGroupId) {
        if (selectedGroupId == null) words(section.key, "")
        else words(section.key, selectedGroupId!!)
    }
    val list = remember(baseList, query, selectedGroupId) {
        if (query.isBlank()) baseList
        else if (selectedGroupId == null) {
            baseList.filter { it.word.contains(query, ignoreCase = true) || it.meaning.contains(query) }
        } else searchWords(section.key, selectedGroupId!!, query)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        // Bottom clearance so the last card scrolls fully clear of
        // the floating pill nav (nav ~92dp + 24dp clearance).
        contentPadding = PaddingValues(top = 8.dp, bottom = 120.dp),
    ) {
        // 1. Big bold title, right-aligned.
        item {
            BasicText(title, modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold)))
        }
        // 2. Search pill: full-width, radius 28dp, dark glass, thin
        // white border, magnifier OUTLINE icon on the right.
        item {
            Box(
                modifier = Modifier.fillMaxWidth().height(56.dp)
                    .cssShadow(RoundedCornerShape(28.dp), 18.dp, 40.dp, 0.55f)
                    .background(GlassFillBrush, RoundedCornerShape(28.dp))
                    .glassInset(RoundedCornerShape(28.dp))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(28.dp))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PwaIcon(
                        PwaIcons.search,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(21.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            BasicText("جست‌وجو: واژه یا معنی…", style = AppTextStyle.merge(TextStyle(color = Color.White.copy(alpha = 0.55f), fontSize = 18.sp)))
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 18.sp,
                                fontFamily = PersianFont,
                            ),
                            cursorBrush = SolidColor(Color.White),
                        )
                    }
                    if (query.isNotEmpty()) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.size(28.dp).pressScale(pressedScale = 0.94f) { query = "" },
                            contentAlignment = Alignment.Center,
                        ) {
                            PwaIcon(
                                PwaIcons.x,
                                contentDescription = "پاک کن",
                                tint = Color.White.copy(alpha = 0.70f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
        // 3. Filter chips (horizontally scrollable): «همه» + «درس N».
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LessonFilterChip("همه", selectedGroupId == null) { selectedGroupId = null }
                sectionGroups.forEachIndexed { index, g ->
                    LessonFilterChip("درس ${index + 1}", selectedGroupId == g.id) { selectedGroupId = g.id }
                }
            }
        }
        // 4. Count line, right-aligned, muted, Latin digits.
        item {
            BasicText(if (query.isBlank()) "${list.size} لغت"
                else "${list.size} نتیجه", modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(color = Color.White.copy(alpha = 0.80f), fontSize = 15.sp)))
        }
        // 5. Random-practice button: 15 random words from the current list.
        item {
            // PWA: `glass` + tinted(accent)
            GlassPillButton(
                text = "تمرین تصادفی 15 لغت",
                icon = PwaIcons.shuffle,
                brush = accentBrush(),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val items = list.shuffled().take(15)
                    if (items.isNotEmpty()) onRandomPractice(items)
                },
            )
        }
        // 6. Word cards.
        if (list.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BasicText("نتیجه‌ای پیدا نشد.", style = AppTextStyle.merge(TextStyle(fontWeight = FontWeight.SemiBold)))
                        Spacer(Modifier.height(6.dp))
                        BasicText("جست‌وجو فقط داخل همین بخش است.", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted, fontSize = 13.sp)))
                    }
                }
            }
        }
        items(list, key = { it.id }) { w ->
            val lessonNo = sectionGroups.indexOfFirst { it.id == w.group }
                .let { if (it >= 0) it + 1 else 1 }
            WordCard(
                w = w,
                lessonNo = lessonNo,
                learned = learnedIds.contains(w.id),
                speak = speak,
                onToggleLearned = { onToggleLearned(w, learnedIds.contains(w.id)) },
            ) { selected = w }
        }
    }
    selected?.let { w ->
        GlassDialog(onDismiss = { selected = null }) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                ArticleText(
                    w.word,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BasicText(w.meaning, style = AppTextStyle.merge(TextStyle(fontSize = 17.sp)))
                val extra = extraDisplay(w)
                if (extra.isNotEmpty()) BasicText(extra, style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
                if (w.syn.isNotEmpty()) BasicText("مترادف: ${w.syn}", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
                if (w.beispiel.isNotEmpty()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        BasicText(w.beispiel, modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(textAlign = TextAlign.Start)))
                    }
                }
                if (w.tarjomeh.isNotEmpty()) BasicText(w.tarjomeh, style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassWideButton("بستن", PwaIcons.x, Modifier.weight(1f)) { selected = null }
                GlassPillButton("تلفظ", PwaIcons.volume, accentBrush(), Modifier.weight(1f)) { speak(w.speech) }
            }
        }
    }
}

/** One PWA word card: dark glass, radius 28dp. German word big bold
 * (LTR, right-aligned like the PWA), Persian meaning, muted meta
 * «extra · درس N», example + translation below; top-left two 44dp round
 * glass buttons — speaker (TTS) and check (mark learned). */
@Composable
private fun WordCard(
    w: WordInfo,
    lessonNo: Int,
    learned: Boolean,
    speak: (String) -> Unit,
    onToggleLearned: () -> Unit,
    onSelect: () -> Unit,
) {
    val extra = extraDisplay(w)
    val meta = if (extra.isNotEmpty()) "$extra · درس $lessonNo" else "درس $lessonNo"
    // PWA word row = `.glass-soft.word-item`: radius 24, padding 16.
    GlassCard(
        modifier = Modifier.fillMaxWidth().pressScale { onSelect() },
        shape = RoundedCornerShape(24.dp),
        containerBrush = GlassSoftBrush,
        border = glassBorder(),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        ArticleText(
                            w.word,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    BasicText(w.meaning, style = AppTextStyle.merge(TextStyle(fontSize = 18.sp)))
                    Spacer(Modifier.height(4.dp))
                    BasicText(meta, style = AppTextStyle.merge(TextStyle(color = Tokens.Muted, fontSize = 14.sp)), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoundGlassButton(PwaIcons.volume) { speak(w.speech) }
                    // PWA: known → the button wears tinted(accent), icon stays white.
                    RoundGlassButton(PwaIcons.check, activeBrush = if (learned) accentBrush() else null) {
                        onToggleLearned()
                    }
                }
            }
            if (w.beispiel.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    BasicText(w.beispiel, modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, textAlign = TextAlign.End)))
                }
            }
            if (w.tarjomeh.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                BasicText(w.tarjomeh, style = AppTextStyle.merge(TextStyle(color = Color.White.copy(alpha = 0.90f), fontSize = 18.sp)))
            }
        }
    }
}

/** PWA `.glass.glass-btn.icon-btn`: 44dp circle, `.glass` recipe; the
 * "known" state wears tinted(accent). */
@Composable
private fun RoundGlassButton(
    icon: ImageVector,
    iconTint: Color = Color.White,
    activeBrush: Brush? = null,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier.size(44.dp)
            .cssShadow(CircleShape, 18.dp, 40.dp, 0.55f)
            .background(GlassFillBrush, CircleShape)
            .then(
                if (activeBrush != null) Modifier.background(activeBrush, CircleShape).background(TintOverlayBrush, CircleShape)
                else Modifier,
            )
            .glassInset(CircleShape)
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), CircleShape)
            .pressScale(pressedScale = 0.94f) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        PwaIcon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
    }
}

/** PWA `.chips button`: `glass glass-btn`, pill, 10×16 padding, 16sp/700.
 * Selected = `tinted(accent)` (accent plate under the 120deg dark overlay). */
@Composable
private fun LessonFilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .cssShadow(shape, 18.dp, 40.dp, 0.55f)
            .then(
                if (selected) Modifier.background(accentBrush(), shape).background(TintOverlayBrush, shape)
                else Modifier.background(GlassFillBrush, shape),
            )
            .glassInset(shape)
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), shape)
            .pressScale(pressedScale = 0.94f) { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text, style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)))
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
        animationSpec = tween(550, easing = CubicBezierEasing(0.34f, 1.3f, 0.64f, 1f)),
        label = "flip",
    )
    GlassCard(
        // PWA .flip-inner: height 380, perspective 1200px.
        modifier = Modifier.fillMaxWidth().height(380.dp)
            .graphicsLayer { rotationY = rotation; cameraDistance = 1200f * density }
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { onFlip() },
        shape = RoundedCornerShape(34.dp),
        // PWA .flip-face is `.glass` (not .glass-soft).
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
                        BasicText(extra, style = AppTextStyle.merge(TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = accentSolid(), textAlign = TextAlign.Center)))
                    }
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.09f), RoundedCornerShape(999.dp))
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)), RoundedCornerShape(999.dp))
                            .padding(horizontal = 20.dp, vertical = 5.dp),
                    ) {
                        BasicText(w.meaning, style = AppTextStyle.merge(TextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center)))
                    }
                    if (w.beispiel.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            BasicText(w.beispiel, style = AppTextStyle.merge(TextStyle(fontSize = 15.sp, color = Tokens.Muted, textAlign = TextAlign.Center, lineHeight = 26.sp)))
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    BasicText("برای ترجمه‌ی مثال بزن", style = AppTextStyle.merge(TextStyle(fontSize = 12.sp, color = Tokens.Muted)))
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
                    BasicText(w.meaning, style = AppTextStyle.merge(TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, lineHeight = 44.sp)))
                    if (w.tarjomeh.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        BasicText(w.tarjomeh, style = AppTextStyle.merge(TextStyle(fontSize = 15.sp, color = Tokens.Muted, textAlign = TextAlign.Center, lineHeight = 30.sp)))
                    }
                    val extra = extraDisplay(w)
                    if (extra.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        BasicText(extra, style = AppTextStyle.merge(TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = accentSolid(), textAlign = TextAlign.Center)))
                    }
                    Spacer(Modifier.weight(1f))
                    BasicText("برگرد به لغت", style = AppTextStyle.merge(TextStyle(fontSize = 12.sp, color = Tokens.Muted)))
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
                                .background(GlassFillBrush, RoundedCornerShape(999.dp))
                                .glassInset(RoundedCornerShape(999.dp))
                                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(999.dp))
                                .pressScale { speak(w.speech) },
                            contentAlignment = Alignment.Center,
                        ) {
                            PwaIcon(
                                PwaIcons.volume,
                                contentDescription = "تلفظ",
                                modifier = Modifier.size(21.dp),
                                tint = accentSolid(),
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

/** Level badge = PWA `.glass-soft.chip`: pill, 4×12 padding, 14sp. */
@Composable
private fun LevelBadge(level: String) {
    val pill = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .background(GlassSoftBrush, pill)
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), pill)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BasicText(level, style = AppTextStyle.merge(TextStyle(fontSize = 14.sp, color = Color.White)))
        }
    }
}

/** PWA flash progress row: `.progress-track` + `.pct` "N/M". */
@Composable
private fun FlashProgressRow(index: Int, total: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        ThinProgressBar(index.toFloat() / total.coerceAtLeast(1).toFloat(), Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        BasicText("${index + 1}/$total", style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)))
    }
}

/** PWA flashcard action row: «هنوز نه» (grey tint) · 64dp speaker (glass) ·
 * «بلدم» (accent tint + check). Heights 64, radius 22, 18sp/700, gap 12. */
@Composable
private fun FlashActionRow(onNo: () -> Unit, onSpeak: () -> Unit, onYes: () -> Unit) {
    val r = RoundedCornerShape(22.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.weight(1f).height(64.dp)
                .cssShadow(r, 18.dp, 40.dp, 0.55f)
                .background(GreyTintBrush, r)
                .background(TintOverlayBrush, r)
                .glassInset(r)
                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), r)
                .pressScale(pressedScale = 0.94f) { onNo() },
            contentAlignment = Alignment.Center,
        ) {
            BasicText("هنوز نه", style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)))
        }
        Box(
            modifier = Modifier.size(64.dp)
                .cssShadow(r, 18.dp, 40.dp, 0.55f)
                .background(GlassFillBrush, r)
                .glassInset(r)
                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), r)
                .pressScale(pressedScale = 0.94f) { onSpeak() },
            contentAlignment = Alignment.Center,
        ) {
            PwaIcon(PwaIcons.volume, contentDescription = "تلفظ", tint = Color.White, modifier = Modifier.size(27.dp))
        }
        Box(
            modifier = Modifier.weight(1f).height(64.dp)
                .cssShadow(r, 18.dp, 40.dp, 0.55f)
                .background(accentBrush(), r)
                .background(TintOverlayBrush, r)
                .glassInset(r)
                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), r)
                .pressScale(pressedScale = 0.94f) { onYes() },
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PwaIcon(PwaIcons.check, contentDescription = null, tint = Color.White, modifier = Modifier.size(23.dp))
                Spacer(Modifier.width(8.dp))
                BasicText("بلدم", style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)))
            }
        }
    }
}

@Composable
private fun CardsScreen(
    items: List<WordInfo>, secKey: String, speak: (String) -> Unit,
    autoSpeak: Boolean = false,
    onGrade: (WordInfo, Boolean) -> Unit, onQuiz: (() -> Unit)? = null,
) {
    val deckKey = "$secKey:${items.size}:${items.firstOrNull()?.id}:${items.lastOrNull()?.id}"
    var index by remember(deckKey) { mutableStateOf(0) }
    var flipped by remember(deckKey) { mutableStateOf(false) }
    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BasicText("واژه‌ای برای تمرین نیست.", style = AppTextStyle)
        }
        return
    }
    if (index >= items.size) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BasicText("تمرین تمام شد.", style = AppTextStyle.merge(TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)))
                Spacer(Modifier.height(8.dp))
                BasicText("پیشرفتت ذخیره شد.", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
                if (onQuiz != null) {
                    Spacer(Modifier.height(20.dp))
                    ChunkyButton(text = "برو به آزمون", onClick = onQuiz)
                }
            }
        }
        return
    }
    val w = items[index]
    // Auto-speak (settings): play the German pronunciation whenever a
    // new card appears.
    LaunchedEffect(w.id, autoSpeak) { if (autoSpeak) speak(w.speech) }
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp).padding(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FlashProgressRow(index, items.size)
        Spacer(Modifier.height(16.dp))
        Flashcard(w, secKey.uppercase(), flipped, speak) { flipped = !flipped }
        Spacer(Modifier.height(20.dp))
        FlashActionRow(onNo = { onGrade(w, false); index++; flipped = false }, onSpeak = { speak(w.speech) }, onYes = { onGrade(w, true); index++; flipped = false })
    }
}

/**
 * Quiz tab (bottom-nav bolt) — Espresso PWA `quizHtml()` exactly: title,
 * lesson chips, progress bar + N/M counter, question card with a speak
 * pill when the German word is asked, 4 option buttons (correct = accent
 * tint, wrong pick = grey tint), feedback card with the example, result
 * card with trophy + "آزمون تازه".
 *
 * Built from the word bank via the FFI `quiz(sec, group, seed)` — whole
 * section when the group is empty, capped at 10 questions like the PWA —
 * NOT from due/learned words. That was the v4.1.3 bug: the bolt tab opened
 * the SRS review (empty at 0 progress) and the tile itself was disabled
 * while totalDue == 0. A quiz tab that shows nothing at 0 progress is a
 * bug, not a state. Answers grade through the same SRS path as the group
 * quiz, so XP/streak/progress all update.
 */
@Composable
private fun QuizTabScreen(
    sections: List<SectionInfo>,
    storeJson: String,
    speak: (String) -> Unit,
    onAnswer: (String, String, Boolean) -> Unit,
) {
    val heroSec = sections.firstOrNull { it.mastered < it.wordCount } ?: sections.firstOrNull()
    var sectionKey by remember { mutableStateOf(heroSec?.key ?: "a1") }
    val sectionGroups = remember(sectionKey, storeJson) { groups(sectionKey, storeJson) }
    var lessonGroupId by remember { mutableStateOf<String?>(null) }
    var seed by remember { mutableStateOf(System.currentTimeMillis()) }
    val questions: List<QuestionInfo> = remember(sectionKey, lessonGroupId, seed) {
        runCatching { quiz(sectionKey, lessonGroupId ?: "", seed.toULong()) }
            .getOrDefault(emptyList()).take(10)
    }
    var index by remember(seed) { mutableStateOf(0) }
    var picked by remember(seed) { mutableStateOf<Int?>(null) }
    val haptic = rememberStrongHaptic()
    var score by remember(seed) { mutableStateOf(0) }
    // Current question + its word record. These MUST live here, at the
    // top of the composable: `remember` cannot be called inside the
    // LazyColumn content lambda (LazyListScope is not a @Composable scope).
    val currentQ = questions.getOrNull(index)
    val target = remember(currentQ?.wordId) {
        currentQ?.let { runCatching { wordById(it.wordId) }.getOrNull() }
    }
    val asksGerman = currentQ?.prompt?.startsWith("معادل آلمانی") == true

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 120.dp),
    ) {
        // Title (PWA .headword 26px).
        item {
            BasicText("آزمون لغت", modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold)))
        }
        // Section chips (DEweg has 4 levels; the PWA has one — the lesson
        // chips below are the PWA row, this row only picks the level).
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                sections.forEach { sec ->
                    LessonFilterChip(sec.key.uppercase(), sectionKey == sec.key) {
                        sectionKey = sec.key
                        lessonGroupId = null
                        seed = System.currentTimeMillis()
                    }
                }
            }
        }
        // Lesson chips (PWA .chips): "همه" + "درس N", Latin digits.
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LessonFilterChip("همه", lessonGroupId == null) {
                    lessonGroupId = null
                    seed = System.currentTimeMillis()
                }
                sectionGroups.forEachIndexed { idx, g ->
                    LessonFilterChip("درس ${idx + 1}", lessonGroupId == g.id) {
                        lessonGroupId = g.id
                        seed = System.currentTimeMillis()
                    }
                }
            }
        }
        if (questions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText("برای این درس آزمون ساخته نشد.", style = AppTextStyle.merge(TextStyle(fontWeight = FontWeight.SemiBold)))
                }
            }
        } else if (index >= questions.size) {
            // Result card (PWA: trophy, "نتیجه: X از Y", "آزمون تازه").
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    border = glassBorder(),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PwaIcon(
                            PwaIcons.trophy,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        BasicText("نتیجه: ${faDigits(score)} از ${faDigits(questions.size)}", style = AppTextStyle.merge(TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold)))
                        Spacer(Modifier.height(20.dp))
                        ChunkyButton(
                            text = "آزمون تازه",
                            onClick = { seed = System.currentTimeMillis() },
                        )
                    }
                }
            }
        } else if (currentQ != null) {
            val q = currentQ
            // PWA shows the speak pill when the German word is the prompt
            // (meaning question); when the Persian meaning is the prompt
            // ("معادل آلمانی …") there is no pill.
            // Progress row: thin accent track + "N/M" counter, Latin.
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ThinProgressBar(index.toFloat() / questions.size.toFloat(), Modifier.weight(1f))
                    Spacer(Modifier.width(12.dp))
                    BasicText("${faDigits(index + 1)}/${faDigits(questions.size)}", style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)))
                }
            }
            // Question card (PWA `.glass.card`: radius 32, padding 24).
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    border = glassBorder(),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        BasicText(if (asksGerman) "معادل آلمانی کدام است؟" else "معنی فارسی کدام است؟", style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, color = Color.White.copy(alpha = 0.85f))))
                        Spacer(Modifier.height(12.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            BasicText(if (asksGerman) (target?.meaning ?: q.prompt) else (target?.word ?: q.prompt), modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color.White, textAlign = TextAlign.Center)))
                        }
                        if (!asksGerman && target != null) {
                            Spacer(Modifier.height(16.dp))
                            Box(
                                modifier = Modifier.height(48.dp)
                                    .cssShadow(RoundedCornerShape(999.dp), 18.dp, 40.dp, 0.55f)
                                    .background(GlassFillBrush, RoundedCornerShape(999.dp))
                                    .glassInset(RoundedCornerShape(999.dp))
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(999.dp))
                                    .pressScale(pressedScale = 0.94f) { speak(target.speech) }
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    PwaIcon(
                                        PwaIcons.volume,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(21.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    BasicText("تلفظ", style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)))
                                }
                            }
                        }
                    }
                }
            }
            // 4 option buttons (PWA .opt: radius 22dp, padding 16dp).
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    q.options.forEachIndexed { i, opt ->
                        val isPicked = picked == i
                        val isCorrect = i == q.correctIndex.toInt()
                        val brush = when {
                            picked != null && isCorrect -> accentBrush()
                            picked != null && isPicked -> GreyTintBrush
                            else -> GlassFillBrush
                        }
                        GlassCard(
                            modifier = Modifier.fillMaxWidth()
                                .pressScale(enabled = picked == null, hapticType = null) {
                                    picked = i
                                    val ok = isCorrect
                                    if (ok) score++
                                    haptic.performHapticFeedback(if (ok) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
                                    onAnswer(sectionKey, q.wordId, ok)
                                },
                            shape = RoundedCornerShape(22.dp),
                            containerBrush = brush,
                            overlayBrush = if (picked != null && (isCorrect || isPicked)) TintOverlayBrush else null,
                            border = glassBorder(),
                        ) {
                            if (q.ltrOptions) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    BasicText(opt, modifier = Modifier.fillMaxWidth().padding(16.dp), style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Start)))
                                }
                            } else {
                                BasicText(opt, modifier = Modifier.padding(16.dp), style = AppTextStyle.merge(TextStyle(fontSize = 18.sp)))
                            }
                        }
                    }
                }
            }
            // Feedback card after a pick (PWA .glass-soft, radius 24dp):
            // verdict + correct answer + example + "سؤال بعدی".
            if (picked != null) {
                val pickedCorrect = picked == q.correctIndex.toInt()
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        containerBrush = GlassSoftBrush,
                        border = glassBorder(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            BasicText(if (pickedCorrect) "درست است! آفرین"
                                else "پاسخ درست: ${q.options[q.correctIndex.toInt()]}", style = AppTextStyle.merge(TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, textAlign = TextAlign.Center)))
                            // Hoisted to locals: `target?.x == true` does not
                            // smart-cast `target`, so direct `target.x` use
                            // inside that `if` would not compile.
                            val ex = target?.beispiel.orEmpty()
                            val exFa = target?.tarjomeh.orEmpty()
                            if (ex.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    BasicText(ex, modifier = Modifier.fillMaxWidth(), style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, textAlign = TextAlign.Center)))
                                }
                                if (exFa.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    BasicText(exFa, style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, color = Color.White.copy(alpha = 0.90f), textAlign = TextAlign.Center)))
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Box(
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                    .cssShadow(RoundedCornerShape(18.dp), 18.dp, 40.dp, 0.55f)
                                    .background(accentBrush(), RoundedCornerShape(18.dp))
                                    .background(TintOverlayBrush, RoundedCornerShape(18.dp))
                                    .glassInset(RoundedCornerShape(18.dp))
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(18.dp))
                                    .pressScale(pressedScale = 0.94f) { index++; picked = null },
                                contentAlignment = Alignment.Center,
                            ) {
                                BasicText("سؤال بعدی", style = AppTextStyle.merge(TextStyle(color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)))
                            }
                        }
                    }
                }
            }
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
    val haptic = rememberStrongHaptic()
    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BasicText("برای این گروه آزمون ساخته نشد.", style = AppTextStyle)
        }
        return
    }
    if (index >= questions.size) {
        val passed = score >= questions.size * PASS_RATIO
        LaunchedEffect(Unit) { onFinish(passed) }
        Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PwaIcon(
                    PwaIcons.trophy,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp),
                )
                Spacer(Modifier.height(12.dp))
                BasicText(if (passed) "درس کامل شد!" else "کمی دیگر تمرین کن", style = AppTextStyle.merge(TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold)))
                Spacer(Modifier.height(8.dp))
                BasicText("نتیجه: ${faDigits(score)} از ${faDigits(questions.size)}", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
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
    Column(modifier = Modifier.fillMaxSize().padding(20.dp).padding(bottom = 96.dp)) {
        // PWA quiz progress: thin accent track + "N/M" counter, Latin.
        Row(verticalAlignment = Alignment.CenterVertically) {
            ThinProgressBar(index.toFloat() / questions.size.toFloat(), Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            BasicText("${faDigits(index + 1)}/${faDigits(questions.size)}", style = AppTextStyle.merge(TextStyle(fontFamily = LatinFont, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)))
        }
        Spacer(Modifier.height(16.dp))
        // PWA question card: centred glass card, prompt inside.
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            border = glassBorder(),
        ) {
            BasicText(q.prompt, modifier = Modifier.fillMaxWidth().padding(24.dp), style = AppTextStyle.merge(TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)))
        }
        Spacer(Modifier.height(16.dp))
        q.options.forEachIndexed { i, opt ->
            val isPicked = picked == i
            val isCorrect = i == q.correctIndex.toInt()
            // PWA option states: neutral = dark glass, correct pick =
            // accent tint, wrong pick = grey tint. Never green/red fills.
            val containerBrush = when {
                picked != null && isCorrect -> accentBrush()
                picked != null && isPicked -> GreyTintBrush
                else -> GlassFillBrush
            }
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                    .pressScale(enabled = picked == null, hapticType = null) {
                        picked = i
                        val ok = isCorrect
                        if (ok) score++
                        haptic.performHapticFeedback(if (ok) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
                        onAnswer(q.wordId, ok)
                    },
                shape = RoundedCornerShape(22.dp),
                containerBrush = containerBrush,
                overlayBrush = if (picked != null && (isCorrect || isPicked)) TintOverlayBrush else null,
                border = glassBorder(),
            ) {
                if (q.ltrOptions) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        BasicText(opt, modifier = Modifier.fillMaxWidth().padding(16.dp), style = AppTextStyle.merge(TextStyle(fontSize = 18.sp, textAlign = TextAlign.Start)))
                    }
                } else {
                    BasicText(opt, modifier = Modifier.padding(16.dp), style = AppTextStyle.merge(TextStyle(fontSize = 18.sp)))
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
    autoSpeak: Boolean = false,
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
                BasicText(if (due.isEmpty()) "مروری برای امروز نداری." else "مرور امروز تمام شد.", style = AppTextStyle.merge(TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)))
                Spacer(Modifier.height(6.dp))
                BasicText(if (due.isEmpty()) "از صفحه خانه یک سطح را تمرین کن."
                    else "پیشرفتت ذخیره شد.", style = AppTextStyle.merge(TextStyle(color = Tokens.Muted)))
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
    // Auto-speak (settings): play the German pronunciation whenever a
    // new review card appears.
    LaunchedEffect(w.id, autoSpeak) { if (autoSpeak) speak(w.speech) }
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp).padding(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FlashProgressRow(index, due.size)
        Spacer(Modifier.height(16.dp))
        Flashcard(w, sec.uppercase(), flipped, speak) { flipped = !flipped }
        Spacer(Modifier.height(20.dp))
        FlashActionRow(onNo = { onGrade(sec, w, false); index++; flipped = false }, onSpeak = { speak(w.speech) }, onYes = { onGrade(sec, w, true); index++; flipped = false })
    }
}

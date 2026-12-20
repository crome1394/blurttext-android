package app.messages.ui

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import app.lantext.theme.PaletteColors
import app.lantext.theme.Palettes
import app.messages.data.Persisted

data class ThemeChoice(
    val id: String,
    val label: String,
    val swatch: Color,
    val light: ColorScheme,
    val dark: ColorScheme,
)

private fun scheme(
    dark: Boolean,
    primary: Long,
    strong: Long,
    bg: Long,
    ink: Long,
    muted: Long,
    line: Long,
    incoming: Long,
    outgoing: Long,
    outgoingInk: Long,
    danger: Long,
): ColorScheme {
    val args =
        ColorSet(
            primary = Color(primary),
            strong = Color(strong),
            bg = Color(bg),
            ink = Color(ink),
            muted = Color(muted),
            line = Color(line),
            incoming = Color(incoming),
            outgoing = Color(outgoing),
            outgoingInk = Color(outgoingInk),
            danger = Color(danger),
        )
    return if (dark) args.dark() else args.light()
}

private data class ColorSet(
    val primary: Color,
    val strong: Color,
    val bg: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val incoming: Color,
    val outgoing: Color,
    val outgoingInk: Color,
    val danger: Color,
) {
    fun light() = roles(dark = false)

    fun dark() = roles(dark = true)

    /**
     * Fills every Material role from the palette. Roles left unset fall back to
     * Material's purple baseline, which showed up as lavender sheets and menus.
     * Text colors are checked against what they sit on and swapped or deepened
     * when a palette pair would be hard to read.
     */
    private fun roles(dark: Boolean): ColorScheme {
        val darkText = if (dark) bg else ink
        val canvas = canvasFor(bg)
        val accent = ensureContrast(primary, listOf(bg, canvas), toward = ink)
        val second = ensureContrast(strong, listOf(bg, canvas), toward = ink)
        val onAccent = readableOn(accent, if (dark) outgoingInk else Color.White, darkText)
        val onSecond = readableOn(second, onAccent, darkText)
        // A sent bubble keeps its palette ink. When that ink is too faint, the bubble deepens.
        val bubble =
            ensureContrast(
                outgoing,
                listOf(outgoingInk),
                toward = if (outgoingInk.luminance() > 0.5f) Color.Black else Color.White,
            )
        val onOutgoing = readableOn(bubble, outgoingInk, darkText)
        val onIncoming = readableOn(incoming, ink, darkText)
        // Text on the error color is checked against the adjusted color, not the raw palette red.
        val alarm = ensureContrast(danger, listOf(bg, canvas), toward = ink)
        val toward = if (dark) Color.White else Color.Black

        val steps = if (dark) DarkSurfaceSteps else LightSurfaceSteps

        fun step(amount: Float) = bg.toward(toward, amount)
        val base = if (dark) darkColorScheme() else lightColorScheme()
        return base.copy(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = bubble,
            onPrimaryContainer = onOutgoing,
            inversePrimary = primary,
            secondary = second,
            onSecondary = onSecond,
            secondaryContainer = incoming,
            onSecondaryContainer = onIncoming,
            tertiary = second,
            onTertiary = onSecond,
            tertiaryContainer = incoming,
            onTertiaryContainer = onIncoming,
            background = bg,
            onBackground = ink,
            surface = bg,
            onSurface = ink,
            surfaceVariant = incoming,
            onSurfaceVariant = ensureContrast(muted, listOf(bg, canvas, incoming), toward = ink),
            surfaceTint = accent,
            inverseSurface = ink,
            inverseOnSurface = bg,
            error = alarm,
            onError = readableOn(alarm, Color.White, darkText),
            outline = line,
            outlineVariant = line,
            surfaceDim = if (dark) bg else step(steps.edge),
            surfaceBright = if (dark) step(steps.edge) else bg,
            surfaceContainerLowest = if (dark) bg.toward(Color.Black, DARK_LOWEST_DEEPEN) else Color.White,
            surfaceContainerLow = step(steps.low),
            surfaceContainer = step(steps.mid),
            surfaceContainerHigh = step(steps.high),
            surfaceContainerHighest = step(steps.highest),
        )
    }
}

/** WCAG AA contrast for body text. */
private const val READABLE = 4.5f

/** WCAG adds this to both luminances so pure black does not divide by zero. */
private const val WCAG_FLARE = 0.05f
private const val CONTRAST_STEP = 0.05f
private const val DARK_SURFACE_LUMINANCE = 0.4f
private const val MID_LUMINANCE = 0.5f
private const val CANVAS_LIFT = 0.20f
private const val CANVAS_DEEPEN = 0.07f
private const val STRIPE_LIFT = 0.06f
private const val STRIPE_DEEPEN = 0.04f
private const val SEARCH_LIFT = 0.12f
private const val SEARCH_DEEPEN = 0.05f
private const val DARK_LOWEST_DEEPEN = 0.30f

/** How far each Material surface container steps from the page, from low to highest. */
private data class SurfaceSteps(
    val low: Float,
    val mid: Float,
    val high: Float,
    val highest: Float,
    val edge: Float,
)

private val DarkSurfaceSteps = SurfaceSteps(low = 0.04f, mid = 0.07f, high = 0.10f, highest = 0.14f, edge = 0.16f)
private val LightSurfaceSteps = SurfaceSteps(low = 0.02f, mid = 0.04f, high = 0.06f, highest = 0.09f, edge = 0.10f)

/** [preferred] when it reads on [background], otherwise whichever of [dark] or white reads better. */
internal fun readableOn(
    background: Color,
    preferred: Color,
    dark: Color,
): Color {
    if (contrastRatio(preferred, background) >= READABLE) return preferred
    return if (contrastRatio(dark, background) >= contrastRatio(Color.White, background)) dark else Color.White
}

/** Moves [color] toward [toward] in small steps until it reads on every one of [backgrounds]. */
internal fun ensureContrast(
    color: Color,
    backgrounds: List<Color>,
    toward: Color,
): Color {
    var amount = 0f
    var out = color
    while (amount < 1f && backgrounds.any { contrastRatio(out, it) < READABLE }) {
        amount += CONTRAST_STEP
        out = color.toward(toward, amount.coerceAtMost(1f))
    }
    return out
}

private fun Color.toward(
    other: Color,
    amount: Float,
): Color = lerp(this, other, amount)

/** Page behind the inbox rows and the open conversation. A lighter step of the theme surface in dark mode, a slightly deeper step in light mode. */
fun ColorScheme.mailCanvas(): Color = canvasFor(surface)

private fun canvasFor(surface: Color): Color = surface.stepAway(lighten = CANVAS_LIFT, deepen = CANVAS_DEEPEN)

/** Lighter on a dark color, deeper on a light one. */
private fun Color.stepAway(
    lighten: Float,
    deepen: Float,
    darkBelow: Float = DARK_SURFACE_LUMINANCE,
): Color = if (luminance() < darkBelow) toward(Color.White, lighten) else toward(Color.Black, deepen)

/** Solid card sitting on [mailCanvas]. */
fun ColorScheme.mailCard(): Color = surface

/** Alternating inbox card, still in the same palette as [mailCard]. */
fun ColorScheme.mailCardStripe(): Color = mailCard().stepAway(lighten = STRIPE_LIFT, deepen = STRIPE_DEEPEN)

/** Search field, one step lighter or deeper than the page. */
fun ColorScheme.mailSearch(): Color = mailCanvas().stepAway(lighten = SEARCH_LIFT, deepen = SEARCH_DEEPEN, darkBelow = MID_LUMINANCE)

/**
 * Text and icons on the mail page and cards. Uses the palette ink when it
 * stays readable, and falls back when a palette's ink would disappear.
 */
fun ColorScheme.mailInk(): Color {
    val ink = onSurface
    val card = mailCard()
    val canvas = mailCanvas()
    if (contrastRatio(ink, card) >= READABLE && contrastRatio(ink, canvas) >= READABLE) return ink
    return if (card.luminance() < DARK_SURFACE_LUMINANCE) Color.White else Color.Black
}

fun contrastRatio(
    foreground: Color,
    background: Color,
): Float {
    val lighter = maxOf(foreground.luminance(), background.luminance())
    val darker = minOf(foreground.luminance(), background.luminance())
    return (lighter + WCAG_FLARE) / (darker + WCAG_FLARE)
}

/**
 * Same palettes as FreshRSS Android, shared with the computer inbox and the
 * widget through LanText's [Palettes]. Sent bubbles use the accent, received
 * ones the raised surface.
 */
val ThemeChoices: List<ThemeChoice> =
    Palettes.ALL.map { p ->
        ThemeChoice(
            id = p.id,
            label = p.label,
            swatch = Color(p.light.primary),
            light = p.light.toScheme(dark = false),
            dark = p.dark.toScheme(dark = true),
        )
    }

private fun PaletteColors.toScheme(dark: Boolean): ColorScheme =
    scheme(
        dark = dark,
        primary = primary,
        strong = secondary,
        bg = background,
        ink = onSurface,
        muted = muted,
        line = outline,
        incoming = surfaceVariant,
        outgoing = primary,
        outgoingInk = onPrimary,
        danger = error,
    )

fun resolvedPalette(id: String): String = Palettes.resolve(id)

@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        colors =
            SwitchDefaults.colors(
                checkedThumbColor = scheme.onPrimary,
                checkedTrackColor = scheme.primary,
                checkedBorderColor = scheme.primary,
                uncheckedThumbColor = scheme.onSurface,
                uncheckedTrackColor = scheme.surfaceVariant,
                uncheckedBorderColor = scheme.onSurface,
            ),
    )
}

@Composable
fun MessagesTheme(
    settings: Persisted,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val colors = colorsFor(settings, context, systemDark)
    val base = LocalDensity.current
    MaterialTheme(colorScheme = colors) {
        CompositionLocalProvider(
            LocalDensity provides Density(base.density, base.fontScale * settings.fontScale),
        ) {
            content()
        }
    }
}

private fun colorsFor(
    settings: Persisted,
    context: Context,
    systemDark: Boolean,
): ColorScheme {
    val dark =
        when (settings.theme) {
            "light" -> false
            "dark" -> true
            else -> systemDark
        }
    if (settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        return if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    val choice = ThemeChoices.first { it.id == resolvedPalette(settings.palette) }
    return if (dark) choice.dark else choice.light
}

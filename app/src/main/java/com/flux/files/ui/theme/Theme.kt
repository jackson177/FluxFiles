package com.flux.files.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.flux.files.R
import com.flux.files.data.FileRepo

val Figtree = FontFamily(
    Font(R.font.figtree_400, FontWeight.Normal),
    Font(R.font.figtree_500, FontWeight.Medium),
    Font(R.font.figtree_600, FontWeight.SemiBold),
    Font(R.font.figtree_700, FontWeight.Bold),
    Font(R.font.figtree_800, FontWeight.ExtraBold),
    Font(R.font.figtree_900, FontWeight.Black),
)

val Bg @Composable get() = MaterialTheme.colorScheme.surface
val Surf @Composable get() = MaterialTheme.colorScheme.surfaceContainer
val SurfHigh @Composable get() = MaterialTheme.colorScheme.surfaceContainerHigh
val SurfHighest @Composable get() = MaterialTheme.colorScheme.surfaceContainerHighest
val NavBg @Composable get() = MaterialTheme.colorScheme.surfaceContainerLow
val Pri @Composable get() = MaterialTheme.colorScheme.primary
val OnPri @Composable get() = MaterialTheme.colorScheme.onPrimary
val PriBox @Composable get() = MaterialTheme.colorScheme.primaryContainer
val OnPriBox @Composable get() = MaterialTheme.colorScheme.onPrimaryContainer
val SecBox @Composable get() = MaterialTheme.colorScheme.secondaryContainer
val OnSecBox @Composable get() = MaterialTheme.colorScheme.onSecondaryContainer
val Ink @Composable get() = MaterialTheme.colorScheme.onSurface
val Muted @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
val Outline @Composable get() = MaterialTheme.colorScheme.outline

@Composable
fun FluxFilesTheme(content: @Composable () -> Unit) {
    // theme: 0 = System, 1 = Dark, 2 = Light, 3 = AMOLED
    val dark = when (FileRepo.theme) {
        1, 3 -> true
        2 -> false
        else -> isSystemInDarkTheme()
    }
    val amoled = FileRepo.theme == 3
    val ctx = LocalContext.current
    val base: ColorScheme = when {
        Build.VERSION.SDK_INT >= 31 && FileRepo.dynamic -> fluxDynamicPalette(ctx, dark, amoled)
        dark -> darkColorScheme(
            primary = Color(0xFFC2C7CF),
            onPrimary = Color(0xFF2B2E34),
            primaryContainer = Color(0xFF253046),
            onPrimaryContainer = Color(0xFFB7D0FA),
            secondaryContainer = Color(0xFF444647),
            onSecondaryContainer = Color(0xFFF1F1F0),
            surface = if (amoled) Color.Black else Color(0xFF1B1C1C),
            background = if (amoled) Color.Black else Color(0xFF1B1C1C),
            surfaceContainerLow = if (amoled) Color(0xFF0E0F10) else Color(0xFF262728),
            surfaceContainer = if (amoled) Color(0xFF161718) else Color(0xFF2F3031),
            surfaceContainerHigh = if (amoled) Color(0xFF202224) else Color(0xFF38393B),
            surfaceContainerHighest = if (amoled) Color(0xFF2C2F32) else Color(0xFF3D3F40),
            onSurface = Color(0xFFF1F1F0),
            onSurfaceVariant = Color(0xFFC2C7CF),
            outline = Color(0xFF55585A),
        )
        else -> lightColorScheme(
            primary = Color(0xFF3B4A63),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD5E4FF),
            onPrimaryContainer = Color(0xFF162C48),
            secondaryContainer = Color(0xFFDCE3EE),
            onSecondaryContainer = Color(0xFF1A2538),
            surface = Color(0xFFF6F7FA),
            background = Color(0xFFF6F7FA),
            surfaceContainerLow = Color(0xFFECEFF4),
            surfaceContainer = Color(0xFFE7EAF0),
            surfaceContainerHigh = Color(0xFFDDE2EB),
            surfaceContainerHighest = Color(0xFFD2D8E3),
            onSurface = Color(0xFF14181F),
            onSurfaceVariant = Color(0xFF4B5563),
            outline = Color(0xFF94A3B8),
        )
    }
    MaterialExpressiveTheme(
        colorScheme = base,
        motionScheme = if (FileRepo.m3eMotion) MotionScheme.expressive() else MotionScheme.standard(),
        typography = fluxTypography(FileRepo.m3eType),
        content = content,
    )
}

/** Figtree everywhere; with Expressive type on, titles and labels get heavier weights. */
private fun fluxTypography(emphasized: Boolean): Typography {
    val b = Typography()
    fun TextStyle.f(w: FontWeight) = copy(fontFamily = Figtree, fontWeight = w)
    val heavy = if (emphasized) FontWeight.ExtraBold else FontWeight.Bold
    val mid = if (emphasized) FontWeight.Bold else FontWeight.SemiBold
    return Typography(
        displayLarge = b.displayLarge.f(heavy),
        displayMedium = b.displayMedium.f(heavy),
        displaySmall = b.displaySmall.f(heavy),
        headlineLarge = b.headlineLarge.f(heavy),
        headlineMedium = b.headlineMedium.f(heavy),
        headlineSmall = b.headlineSmall.f(heavy),
        titleLarge = b.titleLarge.f(mid),
        titleMedium = b.titleMedium.f(mid),
        titleSmall = b.titleSmall.f(mid),
        bodyLarge = b.bodyLarge.f(FontWeight.Medium),
        bodyMedium = b.bodyMedium.f(FontWeight.Medium),
        bodySmall = b.bodySmall.f(FontWeight.Medium),
        labelLarge = b.labelLarge.f(mid),
        labelMedium = b.labelMedium.f(mid),
        labelSmall = b.labelSmall.f(mid),
    )
}

@androidx.annotation.RequiresApi(31)
private fun fluxDynamicPalette(
    ctx: android.content.Context,
    dark: Boolean,
    amoled: Boolean,
): ColorScheme {
    fun tone(d: Int, l: Int) = Color(ctx.getColor(if (dark) d else l))
    val base = if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
    val bg = when {
        amoled -> Color.Black
        dark -> Color(ctx.getColor(android.R.color.system_neutral1_900))
        else -> Color(ctx.getColor(android.R.color.system_neutral1_10))
    }
    val card = when {
        amoled -> Color(0xFF161718)
        dark -> Color(ctx.getColor(android.R.color.system_neutral2_800))
        else -> Color(ctx.getColor(android.R.color.system_neutral2_100))
    }
    val nav = if (amoled) Color(0xFF0E0F10) else Color(
        android.graphics.Color.rgb(
            (android.graphics.Color.red(ctx.getColor(if (dark) android.R.color.system_neutral1_900 else android.R.color.system_neutral1_10)) +
                android.graphics.Color.red(ctx.getColor(if (dark) android.R.color.system_neutral2_800 else android.R.color.system_neutral2_100))) / 2,
            (android.graphics.Color.green(ctx.getColor(if (dark) android.R.color.system_neutral1_900 else android.R.color.system_neutral1_10)) +
                android.graphics.Color.green(ctx.getColor(if (dark) android.R.color.system_neutral2_800 else android.R.color.system_neutral2_100))) / 2,
            (android.graphics.Color.blue(ctx.getColor(if (dark) android.R.color.system_neutral1_900 else android.R.color.system_neutral1_10)) +
                android.graphics.Color.blue(ctx.getColor(if (dark) android.R.color.system_neutral2_800 else android.R.color.system_neutral2_100))) / 2,
        )
    )
    return base.copy(
        primary = tone(android.R.color.system_accent1_200, android.R.color.system_accent1_600),
        onPrimary = tone(android.R.color.system_accent1_800, android.R.color.system_accent1_0),
        primaryContainer = tone(android.R.color.system_accent3_800, android.R.color.system_accent3_100),
        onPrimaryContainer = tone(android.R.color.system_accent3_100, android.R.color.system_accent3_900),
        secondaryContainer = if (Build.VERSION.SDK_INT >= 34) {
            tone(android.R.color.system_secondary_container_dark, android.R.color.system_secondary_container_light)
        } else {
            tone(android.R.color.system_accent2_700, android.R.color.system_accent2_100)
        },
        onSecondaryContainer = if (Build.VERSION.SDK_INT >= 34) {
            tone(android.R.color.system_on_secondary_container_dark, android.R.color.system_on_secondary_container_light)
        } else {
            tone(android.R.color.system_accent2_100, android.R.color.system_accent2_900)
        },
        background = bg,
        surface = bg,
        surfaceContainerLow = nav,
        surfaceContainer = card,
        surfaceContainerHigh = tone(android.R.color.system_neutral2_700, android.R.color.system_neutral2_200),
        surfaceContainerHighest = tone(android.R.color.system_neutral2_700, android.R.color.system_neutral2_200),
        onSurface = if (dark) Color(0xFFF2F3F6) else Color(0xFF16191D),
        onSurfaceVariant = if (dark) Color(0xFFC1C7CE) else Color(0xFF464B54),
    )
}

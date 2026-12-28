package com.northfield.cruxledger.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val EditorialLightColorScheme = lightColorScheme(
    primary = BurntOchrePrimary,
    onPrimary = OnBurntOchre,
    primaryContainer = AmberBrandSignal,
    onPrimaryContainer = InkOnAmberSignal,
    secondary = LichenSecondary,
    onSecondary = OnLichen,
    secondaryContainer = LichenContainerLight,
    onSecondaryContainer = OnLichenContainerLight,
    background = PaperBackground,
    onBackground = InkOnPaper,
    surface = PaperBackground,
    onSurface = InkOnPaper,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = MutedInkOnPaper,
    surfaceContainer = PaperSurfaceContainer,
    surfaceContainerLow = PaperSurfaceContainer,
    surfaceContainerHigh = PaperSurfaceVariant,
    outline = PaperOutline,
    error = EditorialErrorLight,
)

private val BasaltDarkColorScheme = darkColorScheme(
    primary = AmberGoldDarkPrimary,
    onPrimary = InkOnAmberGold,
    primaryContainer = AmberContainerDark,
    onPrimaryContainer = OnAmberContainerDark,
    secondary = LichenLimeDarkSecondary,
    onSecondary = InkOnLichenLime,
    secondaryContainer = LichenContainerDark,
    onSecondaryContainer = OnLichenContainerDark,
    background = BasaltBackground,
    onBackground = BoneOnBasalt,
    surface = BasaltBackground,
    onSurface = BoneOnBasalt,
    surfaceVariant = BasaltSurfaceVariant,
    onSurfaceVariant = MutedBoneOnBasalt,
    surfaceContainer = BasaltSurfaceContainer,
    surfaceContainerLow = BasaltSurfaceContainer,
    surfaceContainerHigh = BasaltSurfaceVariant,
    outline = BasaltOutline,
    error = EditorialErrorDark,
)

@Composable
fun CruxLedgerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> BasaltDarkColorScheme
        else -> EditorialLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CruxTypography,
        content = content,
    )
}

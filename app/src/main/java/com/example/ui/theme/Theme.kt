package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class KinNestAccessibilityConfig(
    val reducedMotion: Boolean = false,
    val quietHoursActive: Boolean = false,
    val malayalamVoiceEnabled: Boolean = true
)

val LocalKinNestAccessibility = staticCompositionLocalOf { KinNestAccessibilityConfig() }

val KinNestShapes = ClayShapes

@Composable
fun KinNestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    accessibilityConfig: KinNestAccessibilityConfig = KinNestAccessibilityConfig(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalKinNestAccessibility provides accessibilityConfig) {
        ClayMaterialTheme(
            darkTheme = darkTheme,
            dynamicColor = dynamicColor,
            typography = KinNestTypography,
            shapes = KinNestShapes,
            content = content
        )
    }
}

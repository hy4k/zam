package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// =============================================================================
// Modular Design System — LiquidGlass + 3D Claymorphism + Material 3 Theme
// =============================================================================

/**
 * Semantic design tokens for LiquidGlass refraction and 3D Claymorphism lighting.
 * Automatically adapts between Light and Dark themes via [ClayMaterialTheme].
 */
@Immutable
data class ClayDesignTokens(
    val glassTint: Color,
    val glassSpecularHighlight: Color,
    val glassBorderRim: Color,
    val glassAmbientShadow: Color,
    val clayLightSource: Color,
    val clayDropShadow: Color,
    val clayInsetShadow: Color,
    val clayAccentCyan: Color,
    val clayAccentCoral: Color,
    val clayAccentTangerine: Color,
    val clayAccentMint: Color,
    val clayAccentLavender: Color,
    val clayAccentPeach: Color
)

private val LightClayDesignTokens = ClayDesignTokens(
    glassTint = ClayVanillaLight,
    glassSpecularHighlight = Color(0xFFFFFFFF),
    glassBorderRim = ClayVanillaDeep,
    glassAmbientShadow = ClayTealShadow,
    clayLightSource = Color(0xFFFFFFFF),
    clayDropShadow = ClayTealShadow,
    clayInsetShadow = Color(0xFF0E223D),
    clayAccentCyan = ClayAqua,
    clayAccentCoral = ClayCoral,
    clayAccentTangerine = ClayHoney,
    clayAccentMint = ClaySage,
    clayAccentLavender = VibrantViolet,
    clayAccentPeach = ClayPeach
)

private val DarkClayDesignTokens = ClayDesignTokens(
    glassTint = Color(0xFF1F2D48),
    glassSpecularHighlight = Color(0xFFEAF4FF),
    glassBorderRim = Color(0xFF476089),
    glassAmbientShadow = Color(0xFF050A14),
    clayLightSource = Color(0xFFD6E9FF),
    clayDropShadow = Color(0xFF040812),
    clayInsetShadow = Color(0xFF070E1C),
    clayAccentCyan = ClayAquaLight,
    clayAccentCoral = ClayCoralLight,
    clayAccentTangerine = ClayHoneyLight,
    clayAccentMint = ClaySageLight,
    clayAccentLavender = VibrantVioletTop,
    clayAccentPeach = Color(0xFF3E3142)
)

val LocalClayDesignTokens = staticCompositionLocalOf { LightClayDesignTokens }

/**
 * Convenience accessor for the active [ClayDesignTokens] inside any Composable
 * wrapped in [ClayMaterialTheme].
 */
object ClayDesignSystem {
    val tokens: ClayDesignTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalClayDesignTokens.current
}

// =============================================================================
// Material 3 Color Schemes & Plush Clay Shape System
// =============================================================================

val ClayLightColorScheme: ColorScheme = lightColorScheme(
    primary = ClayAqua,
    onPrimary = ClayTextCream,
    primaryContainer = Color(0xFFD9F5FF),
    onPrimaryContainer = ClayDeepTealInk,
    secondary = ClayCoral,
    onSecondary = ClayTextCream,
    secondaryContainer = ClayPeach,
    onSecondaryContainer = ClayDeepTealInk,
    tertiary = VibrantViolet,
    onTertiary = ClayTextCream,
    tertiaryContainer = Color(0xFFECE5FF),
    onTertiaryContainer = ClayDeepTealInk,
    error = ClayCoralDeep,
    onError = ClayTextCream,
    errorContainer = Color(0xFFFFDAD9),
    onErrorContainer = Color(0xFF410006),
    background = ClayTealWallMid,
    onBackground = ClayDeepTealInk,
    surface = ClayVanillaLight,
    onSurface = ClayDeepTealInk,
    surfaceVariant = ClayPeachLight,
    onSurfaceVariant = ClayMutedInk,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6FBFF),
    surfaceContainer = ClayVanilla,
    surfaceContainerHigh = Color(0xFFEAF4FC),
    surfaceContainerHighest = Color(0xFFE0ECF8),
    outline = ClayVanillaDeep,
    outlineVariant = Color(0xFFE2EEF8)
)

val ClayDarkColorScheme: ColorScheme = darkColorScheme(
    primary = ClayAquaLight,
    onPrimary = DarkBackgroundTop,
    primaryContainer = Color(0xFF153852),
    onPrimaryContainer = DarkOnSurface,
    secondary = ClayCoralLight,
    onSecondary = DarkBackgroundTop,
    secondaryContainer = Color(0xFF4A2130),
    onSecondaryContainer = DarkOnSurface,
    tertiary = VibrantVioletTop,
    onTertiary = DarkBackgroundTop,
    tertiaryContainer = Color(0xFF33265A),
    onTertiaryContainer = DarkOnSurface,
    error = ClayCoralLight,
    onError = DarkBackgroundTop,
    errorContainer = Color(0xFF641522),
    onErrorContainer = Color(0xFFFFDAD9),
    background = DarkBackgroundTop,
    onBackground = DarkOnSurface,
    surface = DarkSurfaceClay,
    onSurface = DarkOnSurface,
    surfaceVariant = Color(0xFF2B3B5C),
    onSurfaceVariant = DarkOnSurfaceMuted,
    surfaceContainerLowest = Color(0xFF0C1220),
    surfaceContainerLow = Color(0xFF141E33),
    surfaceContainer = Color(0xFF1C2842),
    surfaceContainerHigh = DarkSurfaceClay,
    surfaceContainerHighest = Color(0xFF2C3E61),
    outline = Color(0xFF4E658A),
    outlineVariant = Color(0xFF304364)
)

val ClayShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

// =============================================================================
// Custom Modifier Extensions: LiquidGlass & Claymorphism
// =============================================================================

/**
 * **LiquidGlass** Modifier Extension — Backdrop Blur + Specular Border:
 *
 * Renders an iOS-inspired luminous frosted glass panel featuring:
 *  - Soft atmospheric shadow lift
 *  - Optional RenderEffect backdrop blur on Android 12+ (`API 31+`) via [blurRadius]
 *    when [enableBackdropBlur] is true (with a clean frosted gradient fallback on API 24–30)
 *  - Translucent frosted vertical glaze tinted by [tintColor]
 *  - Multi-stop diagonal **specular border** with crisp upper-left light refraction
 *    and delicate inner top catchlight sheen.
 */
fun Modifier.LiquidGlass(
    cornerRadius: Dp = 26.dp,
    tintColor: Color = ClayVanillaLight,
    surfaceAlpha: Float = 0.86f,
    blurRadius: Dp = 18.dp,
    borderWidth: Dp = 1.4.dp,
    specularColor: Color = Color.White,
    shadowColor: Color = ClayTealShadow,
    elevation: Dp = 14.dp,
    enableBackdropBlur: Boolean = false
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val clampedAlpha = surfaceAlpha.coerceIn(0.15f, 0.98f)
    val topFrost = lerp(tintColor, specularColor, 0.42f).copy(
        alpha = (clampedAlpha + 0.08f).coerceAtMost(0.97f)
    )
    val midFrost = tintColor.copy(alpha = clampedAlpha)
    val bottomFrost = lerp(tintColor, shadowColor, 0.06f).copy(
        alpha = (clampedAlpha - 0.06f).coerceAtLeast(0.18f)
    )

    val blurModifier = if (
        enableBackdropBlur &&
        blurRadius > 0.dp &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        Modifier.blur(
            radius = blurRadius,
            edgeTreatment = BlurredEdgeTreatment.Unbounded
        )
    } else {
        Modifier
    }

    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = shadowColor.copy(alpha = 0.16f),
            spotColor = shadowColor.copy(alpha = 0.22f)
        )
        .clip(shape)
        .then(blurModifier)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(topFrost, midFrost, bottomFrost)
            )
        )
        .drawWithContent {
            drawContent()
            if (size.width <= 2f || size.height <= 2f) return@drawWithContent

            val maxR = minOf(size.width, size.height) / 2f
            val cr = cornerRadius.toPx().coerceAtMost(maxR)
            val strokePx = borderWidth.toPx()

            // Subtle upper specular glass reflection band
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        specularColor.copy(alpha = 0.34f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.42f
                ),
                cornerRadius = CornerRadius(cr, cr)
            )

            // Crisp diagonal specular border rim
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        specularColor.copy(alpha = 0.96f),
                        specularColor.copy(alpha = 0.48f),
                        tintColor.copy(alpha = 0.26f),
                        specularColor.copy(alpha = 0.62f)
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                ),
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(
                    (size.width - strokePx).coerceAtLeast(1f),
                    (size.height - strokePx).coerceAtLeast(1f)
                ),
                cornerRadius = CornerRadius(
                    (cr - strokePx / 2f).coerceAtLeast(0f),
                    (cr - strokePx / 2f).coerceAtLeast(0f)
                ),
                style = Stroke(width = strokePx)
            )
        }
}

/**
 * **Claymorphism** Modifier Extension — 3D Outer Shadow + Sculpted Inner Inset Shadow:
 *
 * Renders a tactile, plush 3D clay surface inspired by matte 3D studio illustrations:
 *  - **3D outer shadow**: Tinted ambient glow + crisp 3D extruded bottom bevel lip
 *  - **Pillowed studio fill**: Sunlit top-to-bottom vertical gradient face
 *  - **Inner inset shadow**: Clipped inner top-left specular highlight rim paired with
 *    a soft bottom-right inner inset shadow gradient & bevel stroke for genuine 3D volume.
 */
fun Modifier.Claymorphism(
    surfaceColor: Color = ClayPeach,
    cornerRadius: Dp = 26.dp,
    elevation: Dp = 14.dp,
    ledgeDepth: Dp = 4.5.dp,
    lightShadowColor: Color = Color.White,
    darkShadowColor: Color = ClayTealShadow,
    innerHighlightAlpha: Float = 0.72f,
    innerShadowAlpha: Float = 0.22f
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val isLightSurface = surfaceColor.luminance() > 0.68f
    val clampedLedge = ledgeDepth.coerceIn(0.dp, 8.dp)

    val topLit = lerp(surfaceColor, lightShadowColor, if (isLightSurface) 0.34f else 0.24f)
    val bottomFace = lerp(surfaceColor, darkShadowColor, if (isLightSurface) 0.05f else 0.10f)
    val extrudedLedge = lerp(surfaceColor, darkShadowColor, if (isLightSurface) 0.15f else 0.30f)
    val glowShadow = if (isLightSurface) darkShadowColor else lerp(surfaceColor, darkShadowColor, 0.35f)

    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = glowShadow.copy(alpha = if (isLightSurface) 0.20f else 0.36f),
            spotColor = glowShadow.copy(alpha = if (isLightSurface) 0.26f else 0.44f)
        )
        .clip(shape)
        .background(extrudedLedge)
        .drawBehind {
            if (size.width <= 2f || size.height <= 2f) return@drawBehind
            val maxR = minOf(size.width, size.height) / 2f
            val cr = cornerRadius.toPx().coerceAtMost(maxR)
            val lipPx = clampedLedge.toPx().coerceAtMost(size.height * 0.16f)
            val bodyHeight = (size.height - lipPx).coerceAtLeast(1f)

            // Main sculpted 3D clay body resting on top of the extruded bottom ledge
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topLit, surfaceColor, bottomFace)
                ),
                topLeft = Offset.Zero,
                size = Size(size.width, bodyHeight),
                cornerRadius = CornerRadius(cr, cr)
            )
        }
        .drawWithContent {
            drawContent()
            if (size.width <= 4f || size.height <= 4f) return@drawWithContent

            val maxR = minOf(size.width, size.height) / 2f
            val cr = cornerRadius.toPx().coerceAtMost(maxR)
            val lipPx = clampedLedge.toPx().coerceAtMost(size.height * 0.16f)
            val bodyHeight = (size.height - lipPx).coerceAtLeast(1f)
            val insetStroke = 2.2.dp.toPx()

            val bodyPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = bodyHeight,
                        cornerRadius = CornerRadius(cr, cr)
                    )
                )
            }

            clipPath(bodyPath) {
                // Soft inner top-left clay pillow highlight (inset light)
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            lightShadowColor.copy(alpha = innerHighlightAlpha * 0.34f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.18f, bodyHeight * 0.12f),
                        radius = maxOf(size.width, bodyHeight) * 0.72f
                    ),
                    size = Size(size.width, bodyHeight),
                    cornerRadius = CornerRadius(cr, cr)
                )

                // Soft inner bottom-right inset shadow for plush 3D clay curvature
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            darkShadowColor.copy(alpha = innerShadowAlpha * 0.75f)
                        ),
                        start = Offset(size.width * 0.30f, bodyHeight * 0.25f),
                        end = Offset(size.width, bodyHeight)
                    ),
                    size = Size(size.width, bodyHeight),
                    cornerRadius = CornerRadius(cr, cr)
                )

                // Crisp inner bevel stroke: glossy top-left highlight fading to deep inner inset rim
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            lightShadowColor.copy(alpha = innerHighlightAlpha),
                            lightShadowColor.copy(alpha = innerHighlightAlpha * 0.25f),
                            Color.Transparent,
                            darkShadowColor.copy(alpha = innerShadowAlpha)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, bodyHeight)
                    ),
                    topLeft = Offset(insetStroke / 2f, insetStroke / 2f),
                    size = Size(
                        (size.width - insetStroke).coerceAtLeast(1f),
                        (bodyHeight - insetStroke).coerceAtLeast(1f)
                    ),
                    cornerRadius = CornerRadius(
                        (cr - insetStroke / 2f).coerceAtLeast(0f),
                        (cr - insetStroke / 2f).coerceAtLeast(0f)
                    ),
                    style = Stroke(width = insetStroke)
                )
            }
        }
}

// =============================================================================
// ClayMaterialTheme Wrapper
// =============================================================================

/**
 * Material 3 Theme wrapper supporting the vibrant **Claymorphism + LiquidGlass** aesthetic.
 *
 * Supplies [ClayLightColorScheme] / [ClayDarkColorScheme] (or optional Android 12+ dynamic colors),
 * [ClayShapes], [KinNestTypography], and adaptive [LocalClayDesignTokens].
 */
@Composable
fun ClayMaterialTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    typography: Typography = KinNestTypography,
    shapes: Shapes = ClayShapes,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ClayDarkColorScheme
        else -> ClayLightColorScheme
    }

    val tokens = if (darkTheme) DarkClayDesignTokens else LightClayDesignTokens

    CompositionLocalProvider(LocalClayDesignTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}

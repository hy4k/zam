package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// Holy Moly ! — Magical Realism 3D Seafoam, Pearl Clay & Lagoon Glass Palette
// Directly crafted from the 3 reference aesthetics:
//   1. Sculpted Seafoam & Warm Pearl-Ivory 3D Clay (#B8DFE2, #FAF6EC, #2C97A4)
//   2. Miniature 3D Botanical Diorama Depth (#6CB848, #448E34, #A9E472)
//   3. Cosmic Lagoon Twilight Frosted Glass & Glowing Mint-Aqua (#052227, #1FE3C4)
// =============================================================================

// Signature Reference Palette Tokens
val SeafoamBackdropTop = Color(0xFFCEE9EC)       // Sunlit coastal seafoam mist
val SeafoamBackdropMid = Color(0xFFB4DCE0)       // Serene aqua-seafoam studio backdrop
val SeafoamBackdropBottom = Color(0xFFD7EFEF)    // Soft pearl-seafoam horizon
val SeafoamShadowTint = Color(0xFF1B5763)        // Cool coastal ambient shadow

val PearlClayLight = Color(0xFFFFFDF8)           // Luminous sunlit pearl top face
val PearlClaySurface = Color(0xFFF8F3E8)         // Sculpted warm pearl-ivory ceramic tile
val PearlClayBevel = Color(0xFFDDD4C2)           // Tactile 3D pearl clay bottom lip
val PearlGroove = Color(0xFFE5EFEF)              // Soft recessed seafoam-pearl groove

val LagoonTealLight = Color(0xFF6BCAD3)          // Glossy seafoam-teal specular edge
val LagoonTeal = Color(0xFF2E9AA6)               // Signature coastal lagoon teal
val LagoonTealDeep = Color(0xFF155C69)           // Sculpted deep lagoon 3D bevel
val LagoonTealInk = Color(0xFF103F4A)            // Crisp high-contrast primary ink
val LagoonMutedInk = Color(0xFF497580)           // Refined calm caption ink

val ButtercupGoldLight = Color(0xFFFFDF85)       // Sunlit buttercup star highlight
val ButtercupGold = Color(0xFFF4C450)            // Warm starfish honey-gold
val ButtercupGoldDeep = Color(0xFFC99220)        // Sculpted golden bevel

val MeadowBokehTop = Color(0xFF6BB547)           // Botanical miniature diorama sunlight
val MeadowLeafBright = Color(0xFF83D450)         // Fresh sunlit grass leaf highlight
val MeadowMossMid = Color(0xFF468E35)            // Rich velvety moss ground
val MeadowMossDeep = Color(0xFF235624)           // Deep miniature bokeh foliage

val LagoonNightTop = Color(0xFF041D22)           // Deep cosmic emerald-teal sky
val LagoonNightMid = Color(0xFF0A333B)           // Luminous lagoon twilight mid
val LagoonNightBottom = Color(0xFF0F4A54)        // Glowing turquoise lagoon horizon
val LagoonGlassSurface = Color(0xFF123B43)       // Translucent frosted glass panel base
val LagoonGlassRim = Color(0xFF9AF5E8)           // Specular luminous glass edge rim
val MintGlowCta = Color(0xFF1FE3C4)              // Vibrant glowing mint-aqua CTA
val MintGlowCtaDeep = Color(0xFF0EB39A)          // Rich mint-teal 3D bevel
val MintGlowInk = Color(0xFF042B30)              // Crisp dark-lagoon ink on mint CTA

// Warm Studio Backdrop Accents (for doorway/call overlays)
val AtelierDeskDarkTop = LagoonNightTop
val AtelierDeskDarkMid = LagoonNightMid
val AtelierDeskDarkBottom = Color(0xFF031519)
val AtelierLampGlow = ButtercupGoldLight
val AtelierWoodFrameLight = LagoonTealLight
val AtelierWoodFrameMid = LagoonTeal
val AtelierWoodFrameDeep = LagoonTealDeep
val AtelierDoorInterior = LagoonNightTop
val AtelierBrassHandle = ButtercupGold
val AtelierRedPresenceDot = Color(0xFFF26B6B)

// Unified Daylight Seafoam Canvas
val ClayTealWallTop = SeafoamBackdropTop
val ClayTealWallMid = SeafoamBackdropMid
val ClayTealWallBottom = SeafoamBackdropBottom
val ClayTealShadow = SeafoamShadowTint

// Warm Sculpted Pearl-Sand 3D Clay Cards & Circular Badges
val ClayPeachLight = PearlClayLight
val ClayPeach = PearlClaySurface
val ClayPeachDeep = PearlClayBevel

// Crisp Pearl-Ivory Elevated 3D Surfaces
val ClayVanillaLight = PearlClayLight
val ClayVanilla = PearlClaySurface
val ClayVanillaDeep = PearlClayBevel

// Coastal Lagoon Teal 3D Block
val ClayAquaLight = LagoonTealLight
val ClayAqua = LagoonTeal
val ClayAquaDeep = LagoonTealDeep

// Warm Storybook Coral Accent (used sparingly for active call / alerts)
val ClayCoralLight = Color(0xFFFF9B9B)
val ClayCoral = Color(0xFFF06A6A)
val ClayCoralDeep = Color(0xFFC6454B)

// Sunny Buttercup Starfish Gold 3D Block
val ClayHoneyLight = ButtercupGoldLight
val ClayHoney = ButtercupGold
val ClayHoneyDeep = ButtercupGoldDeep

// Glowing Mint-Aqua / Seafoam 3D Block
val ClaySageLight = Color(0xFF7BF2DC)
val ClaySage = MintGlowCta
val ClaySageDeep = MintGlowCtaDeep

// Soft Coastal Mist-Periwinkle Accent (harmonized with Seafoam)
val VibrantVioletTop = Color(0xFF9ADBD6)
val VibrantViolet = Color(0xFF4F9BA8)
val VibrantVioletDeep = Color(0xFF286975)

// High-Contrast Coastal Lagoon Ink Tokens
val ClayTextCream = Color(0xFFFFFDF8)
val ClayTextPeachExtrude = Color(0xFF134854)
val ClayTextTealCast = Color(0xFF0C3039)
val ClayDeepTealInk = LagoonTealInk
val ClayCocoaInk = Color(0xFF225864)
val ClayMutedInk = LagoonMutedInk

// Magical Lagoon Twilight Dark Theme (Reference Image 3)
val DarkBackgroundTop = LagoonNightTop
val DarkBackgroundBottom = LagoonNightBottom
val DarkSurfaceClay = LagoonGlassSurface
val DarkOnSurface = Color(0xFFF3FBF9)
val DarkOnSurfaceMuted = Color(0xFFA6D2D6)

// =============================================================================
// Semantic & Compatibility Token Mapping (100% cohesive across all screens)
// =============================================================================
val VibrantOrangeTop = ButtercupGoldLight
val VibrantOrange = ButtercupGold
val VibrantOrangeDeep = ButtercupGoldDeep

val VibrantCyanTop = LagoonTealLight
val VibrantCyan = LagoonTeal
val VibrantCyanDeep = LagoonTealDeep

val VibrantMagentaTop = ClayCoralLight
val VibrantMagenta = ClayCoral
val VibrantMagentaDeep = ClayCoralDeep

val VibrantMintTop = ClaySageLight
val VibrantMint = MintGlowCta
val VibrantMintDeep = MintGlowCtaDeep

val VibrantYellowTop = ButtercupGoldLight
val VibrantYellow = ButtercupGold
val VibrantYellowDeep = ButtercupGoldDeep

val PlushCobaltLight = LagoonTealLight
val PlushCobalt = LagoonTeal
val PlushCobaltDeep = LagoonTealDeep

val PlushCrimsonLight = ClayCoralLight
val PlushCrimson = ClayCoral
val PlushCrimsonDeep = ClayCoralDeep

val PlushEmeraldLight = ClaySageLight
val PlushEmerald = MintGlowCta
val PlushEmeraldDeep = MintGlowCtaDeep

val PlushMarigoldLight = ButtercupGoldLight
val PlushMarigold = ButtercupGold
val PlushMarigoldDeep = ButtercupGoldDeep

val PlushCreamLight = PearlClayLight
val PlushCreamFleece = PearlClaySurface
val PlushCreamDeep = PearlClayBevel

val PlushPeachLight = PearlClayLight
val PlushPeachFleece = PearlClaySurface
val PlushPeachDeep = PearlClayBevel

val PlushInkDark = LagoonTealInk

val VibrantBackdropTop = SeafoamBackdropTop
val VibrantBackdropMid = SeafoamBackdropMid
val VibrantBackdropLow = SeafoamBackdropBottom
val VibrantBackdropWarm = PearlClaySurface

val Text3DShadowDark = Color(0x380B323B)
val Text3DExtrudeTint = ClayTextPeachExtrude

val PastelSkyPink = Color(0xFFFBECEB)
val PastelSkyLavender = Color(0xFFE3F2F3)
val PastelSkyPeach = PearlClaySurface
val PastelSkyCream = PearlClayLight

val ClayBlushCard = PearlClaySurface
val ClayButterCard = PearlClaySurface
val ClayButterSoft = PearlClayLight
val ClayLavenderCard = Color(0xFFE4F3F4)
val ClayPinkMistCard = Color(0xFFFBF0EE)
val ClaySeafoamCard = LagoonTeal

val AmalfiBerry = ClayCoral
val AmalfiBerryDeep = ClayCoralDeep
val CoralRoseLight = ClayCoralLight
val CoralRose = ClayCoral
val WisteriaLight = VibrantVioletTop
val WisteriaCore = VibrantViolet
val WisteriaDeep = VibrantVioletDeep
val ApricotLight = ButtercupGoldLight
val ApricotCore = ButtercupGold
val ApricotDeep = ButtercupGoldDeep
val SeafoamLight = ClaySageLight
val SeafoamCore = LagoonTeal
val SeafoamDeep = LagoonTealDeep

val CoastalInk = LagoonTealInk
val PlumInk = ClayCocoaInk
val SoftPlumMuted = LagoonMutedInk

// Bottom Dock 3 Sculpted Coastal 3D Medallions
val TabLightHome = LagoonTeal
val TabLightCall = ClayCoral
val TabLightChat = ButtercupGold
val TabLightPlay = MintGlowCtaDeep
val TabLightUs = ButtercupGoldDeep

val StudioTeal = LagoonTeal
val StudioTealDeep = ClayAquaDeep
val StudioTealSoft = ClayAquaLight

val CoralSalmon = ClayCoral
val CoralSalmonDeep = ClayCoralDeep
val CoralSalmonSoft = ClayCoralLight

val OchreGold = ClayHoney
val OchreGoldBright = ClayHoneyLight
val OchreGoldSoft = ClayVanilla

val PowderSky = ClayAquaLight
val PowderSkyDeep = ClayAqua

val PeriwinklePop = VibrantViolet
val OrchidPink = ClayCoral
val CitrusLime = ClaySageLight

val MintTreehouse = ClaySage
val MintTreehouseDeep = ClaySageDeep
val MintTreehouseSoft = ClaySageLight

val ElectricRocket = ClayAqua
val ElectricRocketSoft = ClayAquaLight

val BubblePink = ClayCoral
val BubblePinkSoft = ClayCoralLight

val PurpleChest = VibrantViolet
val PurpleChestSoft = VibrantVioletTop

val ConstellationGold = VibrantYellow
val ConstellationSoft = VibrantYellowTop

val WalkieAmber = ClayHoney
val WalkieAmberDeep = ClayCoral
val EmeraldAccept = Color(0xFF1CC98A)
val CrimsonDecline = ClayCoral

// Per-Member Vibrant Halos
val MithunSkyHalo = ClayAqua
val MafithaRoseHalo = ClayCoral
val ZaynSunHalo = ClayHoney

// Light Theme Canvas & Surface Tokens
val LightBackgroundTop = ClayTealWallTop
val LightBackgroundBottom = ClayTealWallBottom
val LightSurfaceClay = ClayVanillaLight
val LightOnSurface = ClayDeepTealInk
val LightOnSurfaceMuted = ClayMutedInk

// Bedtime Storyteller Luxury Ivory & Botanical Forest Palette (Reference-Matched)
val StoryCanvasIvory = Color(0xFFF2EBDC)
val StoryCardIvory = Color(0xFFFAF6EC)
val StoryRecessedSand = Color(0xFFE7DCC5)
val StoryCaramelShadow = Color(0xFFC49A6C)
val StoryCaramelAccent = Color(0xFFE2A66B)
val StoryForestDeep = Color(0xFF1B2B25)
val StoryForestMid = Color(0xFF283D35)
val StoryForestInk = Color(0xFF14211C)
val StoryMutedOlive = Color(0xFF66766E)
val StoryHairlineSand = Color(0xFFD8CCB3)
val StoryAmberGlow = Color(0xFFF2BE7E)
val StorySpiderRed = Color(0xFFC95A4B)
val StoryPapaRose = Color(0xFFD17D8E)
val StoryHolyMint = Color(0xFF2A9D8F)

// Animated Christmas Winter Wonderland Palette (Landing Page)
val XmasNightTop = Color(0xFF061124)
val XmasNightMid = Color(0xFF0E2342)
val XmasNightHorizon = Color(0xFF1A3C61)
val XmasAuroraTeal = Color(0xFF33E6C6)
val XmasAuroraEmerald = Color(0xFF36D986)
val XmasAuroraViolet = Color(0xFF8E7CFF)
val XmasPineDeep = Color(0xFF0B382B)
val XmasPineMid = Color(0xFF155C45)
val XmasPineBright = Color(0xFF217F58)
val XmasPineFrost = Color(0xFF8CD3B5)
val XmasCranberry = Color(0xFFD92B44)
val XmasCranberryLight = Color(0xFFFF5E74)
val XmasCranberryDeep = Color(0xFF99172D)
val XmasGoldGlow = Color(0xFFFFDF7A)
val XmasGoldWarm = Color(0xFFF5A623)
val XmasWarmHearth = Color(0xFFFFC154)
val XmasSnowWhite = Color(0xFFF8FCFF)
val XmasSnowMid = Color(0xFFE3F0FC)
val XmasSnowShadow = Color(0xFFC2DAEE)
val XmasFrostBlue = Color(0xFF7FD4FF)
val XmasCabinWood = Color(0xFF5D3324)
val XmasCabinWoodDark = Color(0xFF3B1E14)
val XmasGlassMidnight = Color(0xFF0B1C34)



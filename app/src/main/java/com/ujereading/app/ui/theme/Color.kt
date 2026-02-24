package com.ujereading.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
// Primary coffee brown
val Primary = Color(0xFFA76E39)

// Latte gold
val Latte = Color(0xFFE6A866)

// Background colors
val BackgroundLight = Color(0xFFFFFBF5)  // --color-background
val BackgroundDark = Color(0xFF161412)   // dark --color-background

// Dark theme surface colors
val SurfaceDark = Color(0xFF1E1914)      // dark --color-surface-dim
val BorderDark = Color(0xFF35302C)

// Accent color
val Accent = Color(0xFFC45D3B)

// Common Colors (consolidated)
val PrimaryOrange = Color(0xFFCF7317)
val PrimaryOrangeDark = Color(0xFFA85D12)
val PrimaryHover = Color(0xFF7A5C40)
val TextMuted = Color(0xFF887563)
val TextMain = Color(0xFF2C1F17)

// Surface colors
val SurfaceLight = Color(0xFFF5EDE4)
val SurfaceActive = Color(0xFFFFFFFF)
val InputDark = Color(0xFF393028)

// Brand colors
val BrandGoogle = Color(0xFFDB4437)
val BrandFacebook = Color(0xFF4267B2)

// Register Screen Colors
val PrimaryRegister = Color(0xFFC87941)
val PrimaryDarkRegister = Color(0xFFA65D2A)
val AccentRegister = Color(0xFFDFA268)
val AccentLightRegister = Color(0xFFEBC89F)
val BackgroundDarkRegister = Color(0xFF161412)
val BackgroundLightRegister: Color
    @Composable get() = if (LocalAppThemeIsDark.current) BackgroundDarkRegister else Color(0xFFFFFBF5)

val SurfaceDarkRegister = Color(0xFF1E1914)
val TextMutedRegister = Color(0xFF887563)

// Onboarding Colors
val PrimaryDarkOrange = Color(0xFFE65100)
val BackgroundCream = Color(0xFFFFFBF5)
val BackgroundEspresso = Color(0xFF161412)
val TextCoffee = Color(0xFF2C1F17)
val TagInactive = Color(0xFFFFF3E0)
val TagTextInactive = Color(0xFF795548)

// Home Screen Colors
val PrimaryCoffee = Color(0xFFB86C2D) // Updated to Caramel
val HighlightLatte = Color(0xFFE6A866)
val BackgroundHomeDark = Color(0xFF161412)
val BackgroundHomeLight: Color
    @Composable get() = if (LocalAppThemeIsDark.current) BackgroundHomeDark else Color(0xFFFFF7F2) // Updated to Warm Cream

val SurfaceHomeDark = Color(0xFF1E1914)
val SurfaceHomeLight: Color
    @Composable get() = if (LocalAppThemeIsDark.current) SurfaceHomeDark else Color(0xFFFFFFFF)


// Explore Screen Colors
val BackgroundDarkPaper = Color(0xFF161412)
val BackgroundPaper: Color
    @Composable get() = if (LocalAppThemeIsDark.current) BackgroundDarkPaper else Color(0xFFFDFBF7)


// Biji Kopi Colors (Coffee Bean Currency)
val BijiKopiBrown = Color(0xFF8B4513)      // Saddle brown - main
val BijiKopiLight = Color(0xFFD2691E)      // Chocolate - accent
val BijiKopiBackground = Color(0xFFFFF5E6) // Light coffee cream - bg

// ============================================
// MODERN REDESIGN COLORS
// ============================================

// --- Modern Premium Light Theme Colors ---
val CaramelPrimary = Color(0xFFA66E38)      // Synced with Admin Panel 'primary'
val CreamPrimaryContainer = Color(0xFFE6A866) // Synced with Admin Panel 'primary-light'
val OnCreamPrimaryContainer = Color(0xFF402000) // Dark brown text for contrast
val LatteSecondaryVariant = Color(0xFFF5EDE4) // Synced with Admin Panel 'surface-variant'
val WarmCreamBackground = Color(0xFFFFFBF5) // Synced with Admin Panel 'background'
val GlassBorderVibrant = Color(0x33A66E38)  // Stronger border for better definition

// Glassmorphism Surface Colors
val GlassSurfaceWhite = Color(0xFFFFFFFF)
val GlassSurfaceDark = Color(0xFF1E1914)
val GlassSurface: Color
    @Composable get() = if (LocalAppThemeIsDark.current) GlassSurfaceDark else GlassSurfaceWhite

val GlassSurfaceLightDark = Color(0xFF25201A)
val GlassSurfaceLight: Color
    @Composable get() = if (LocalAppThemeIsDark.current) GlassSurfaceLightDark else Color(0xFFFFFBF5) // Synced with WarmCreamBackground

val GlassBorderLight = Color(0x26A66E38)      // Synced with Admin Panel 'border-light'
val GlassBorderDark = Color(0xFF35302C)  // rgba(255, 255, 255, 0.10)
val GlassBorder: Color
    @Composable get() = if (LocalAppThemeIsDark.current) GlassBorderDark else GlassBorderLight

val GlassOverlay = Color(0x0DFFFFFF)

// Quote Card Gradient Colors (Dark Coffee)
val QuoteGradientStart = Color(0xFF6B4423)
val QuoteGradientMid = Color(0xFF4A3728)
val QuoteGradientEnd = Color(0xFF3D2E1F)
val QuoteTextAccent = Color(0xFFE6C9A8)

// Rank Badge Colors (Metallic Gradients)
val RankGold = Color(0xFFFFD700)
val RankGoldDark = Color(0xFFB8860B)
val RankGoldLight = Color(0xFFFFE55C)
val RankSilver = Color(0xFFC0C0C0)
val RankSilverDark = Color(0xFF808080)
val RankSilverLight = Color(0xFFE8E8E8)
val RankBronze = Color(0xFFCD7F32)
val RankBronzeDark = Color(0xFF8B5A2B)
val RankBronzeLight = Color(0xFFDEB887)

// Category Chip Colors
val ChipFiqih = Color(0xFF10B981)
val ChipTafsir = Color(0xFF8B5CF6)
val ChipHadits = Color(0xFFF59E0B)
val ChipAkidah = Color(0xFF3B82F6)
val ChipSirah = Color(0xFFEC4899)

// Progress & Stats Colors
val ProgressGradientStart = Color(0xFFE6A866)
val ProgressGradientEnd = Color(0xFFA66E38)
val StatIconTint = Color(0xFF8B6B4D)

// Shadow & Depth Colors
val SoftShadow = Color(0x1A000000)
val DeepShadow = Color(0x33000000)
val CardElevated = Color(0xFFFFFFFE)

// Streak Colors
val StreakFire = Color(0xFFFF9800)
val StreakFireDark = Color(0xFFE65100)
val StreakFrozen = Color(0xFF2196F3)
val StreakFrozenDark = Color(0xFF1565C0)

// Enhanced Text Colors
val TextPrimary = Color(0xFF2C1F17)
val TextSecondary = Color(0xFF7A5C40) // Warmer text secondary
val TextTertiary = Color(0xFF999999)
val TextOnDark = Color(0xFFFFFFFF)
val TextOnDarkMuted = Color(0xFFD7CCC8)

// New Premium Gradients
val CoffeeGradientStart = Color(0xFFA66E38) // Synced Caramel Primary
val CoffeeGradientEnd = Color(0xFF8B6B4D)   // Synced with Primary Hover

val GoldGradientStart = Color(0xFFFFD700)
val GoldGradientEnd = Color(0xFFDAA520)

val RoyalGradientStart = Color(0xFF2C3E50)
val RoyalGradientEnd = Color(0xFF000000)

val WarmBgGradientStart = Color(0xFFFFFBF5) // Warmer cream top
val WarmBgGradientEnd = Color(0xFFF5EDE4) // Latte bottom
val WarmBgGradientStartDark = Color(0xFF161412)
val WarmBgGradientEndDark = Color(0xFF161412)


// Specialized Shadows
val ShadowColor = Color(0x26A66E38)      // rgba(166, 110, 56, 0.15)
val ShadowAmbient = Color(0x1AE6A866)    // rgba(230, 168, 102, 0.1)
val ShadowColorDark = Color(0x66000000)  // rgba(0, 0, 0, 0.4)
val ShadowAmbientDark = Color(0x33000000)// rgba(0, 0, 0, 0.2)

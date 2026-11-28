package com.example.model

enum class KeyDensity(val displayName: String, val keyHeightDp: Float, val rowSpacingDp: Float) {
    COMPACT("Compact", 40f, 4f),
    STANDARD("Standard", 46f, 5f),
    COMFORTABLE("Comfortable", 52f, 6f)
}

/**
 * Strictly UI, Flex Mode, and modifier/capitalization preferences.
 * Always-white frosted glassmorphism theme; zero typed history or user dictionaries.
 */
data class KeyboardPreferences(
    val flexMode: Boolean = false,
    val multiActionModifiers: Boolean = true,
    val autoCapitalization: Boolean = true,
    val hapticFeedback: Boolean = true,
    val keyPopups: Boolean = true,
    val showNumberRow: Boolean = false,
    val keyDensity: KeyDensity = KeyDensity.STANDARD
)

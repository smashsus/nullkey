package com.example.model

enum class KeyboardLayer {
    ALPHA,
    SYMBOLS_PRIMARY,
    SYMBOLS_EXTRA,
    FUNCTION_NAV
}

enum class ModifierState {
    OFF,
    LATCHED,
    LOCKED
}

data class ModifierStatus(
    val shift: ModifierState = ModifierState.OFF,
    val ctrl: ModifierState = ModifierState.OFF,
    val alt: ModifierState = ModifierState.OFF,
    val fn: Boolean = false
) {
    val isShifted: Boolean get() = shift != ModifierState.OFF
    val isCtrlActive: Boolean get() = ctrl != ModifierState.OFF
    val isAltActive: Boolean get() = alt != ModifierState.OFF
    val hasAnyModifier: Boolean get() = isShifted || isCtrlActive || isAltActive || fn
}

sealed interface KeyAction {
    data class Character(
        val normal: String,
        val shifted: String = normal.uppercase(),
        val keyCode: Int,
        val longPressAlt: String? = null
    ) : KeyAction

    data class SpecialKey(
        val keyCode: Int,
        val label: String,
        val repeatOnHold: Boolean = false
    ) : KeyAction

    data object Backspace : KeyAction
    data object Enter : KeyAction
    data object Space : KeyAction
    data object ShiftModifier : KeyAction
    data object CtrlModifier : KeyAction
    data object AltModifier : KeyAction
    data object FnToggle : KeyAction
    data object ToggleFlexMode : KeyAction
    data object ToggleMultiAction : KeyAction
    data class SwitchLayer(val target: KeyboardLayer) : KeyAction
    data object SwitchIme : KeyAction
}

data class KeySpec(
    val id: String,
    val primaryLabel: String,
    val secondaryLabel: String? = null,
    val action: KeyAction,
    val weight: Float = 1f,
    val isModifierStyle: Boolean = false
)

package com.example.keyboard

import android.view.KeyEvent
import com.example.model.KeyAction
import com.example.model.KeySpec
import com.example.model.KeyboardLayer

object KeyboardLayouts {

    /**
     * Revealed when Flex Mode is ON: gives full PC/terminal control keys
     * (Esc, Tab, Ctrl, Alt, Shift toggle, Fn for F1-F12, and Arrow cluster).
     */
    val flexUtilityStripKeys: List<KeySpec> = listOf(
        KeySpec("flex_esc", "ESC", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_ESCAPE, "ESC"), weight = 1.0f, isModifierStyle = true),
        KeySpec("flex_tab", "TAB", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_TAB, "TAB"), weight = 1.0f, isModifierStyle = true),
        KeySpec("flex_ctrl", "CTRL", null, KeyAction.CtrlModifier, weight = 1.15f, isModifierStyle = true),
        KeySpec("flex_alt", "ALT", null, KeyAction.AltModifier, weight = 1.0f, isModifierStyle = true),
        KeySpec("flex_shift", "SHFT", null, KeyAction.ShiftModifier, weight = 1.1f, isModifierStyle = true),
        KeySpec("flex_fn", "FN", null, KeyAction.FnToggle, weight = 0.95f, isModifierStyle = true),
        KeySpec("flex_left", "←", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_DPAD_LEFT, "LEFT", repeatOnHold = true), weight = 0.88f, isModifierStyle = true),
        KeySpec("flex_down", "↓", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_DPAD_DOWN, "DOWN", repeatOnHold = true), weight = 0.88f, isModifierStyle = true),
        KeySpec("flex_up", "↑", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_DPAD_UP, "UP", repeatOnHold = true), weight = 0.88f, isModifierStyle = true),
        KeySpec("flex_right", "→", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_DPAD_RIGHT, "RIGHT", repeatOnHold = true), weight = 0.88f, isModifierStyle = true)
    )

    val numberRow: List<KeySpec> = listOf(
        charKey("1", "!", KeyEvent.KEYCODE_1, "!"),
        charKey("2", "@", KeyEvent.KEYCODE_2, "@"),
        charKey("3", "#", KeyEvent.KEYCODE_3, "#"),
        charKey("4", "$", KeyEvent.KEYCODE_4, "$"),
        charKey("5", "%", KeyEvent.KEYCODE_5, "%"),
        charKey("6", "^", KeyEvent.KEYCODE_6, "^"),
        charKey("7", "&", KeyEvent.KEYCODE_7, "&"),
        charKey("8", "*", KeyEvent.KEYCODE_8, "*"),
        charKey("9", "(", KeyEvent.KEYCODE_9, "("),
        charKey("0", ")", KeyEvent.KEYCODE_0, ")")
    )

    private val alphaRow1 = listOf(
        charKey("q", "Q", KeyEvent.KEYCODE_Q, "1"),
        charKey("w", "W", KeyEvent.KEYCODE_W, "2"),
        charKey("e", "E", KeyEvent.KEYCODE_E, "3"),
        charKey("r", "R", KeyEvent.KEYCODE_R, "4"),
        charKey("t", "T", KeyEvent.KEYCODE_T, "5"),
        charKey("y", "Y", KeyEvent.KEYCODE_Y, "6"),
        charKey("u", "U", KeyEvent.KEYCODE_U, "7"),
        charKey("i", "I", KeyEvent.KEYCODE_I, "8"),
        charKey("o", "O", KeyEvent.KEYCODE_O, "9"),
        charKey("p", "P", KeyEvent.KEYCODE_P, "0")
    )

    private val alphaRow2 = listOf(
        charKey("a", "A", KeyEvent.KEYCODE_A, "@"),
        charKey("s", "S", KeyEvent.KEYCODE_S, "#"),
        charKey("d", "D", KeyEvent.KEYCODE_D, "$"),
        charKey("f", "F", KeyEvent.KEYCODE_F, "_"),
        charKey("g", "G", KeyEvent.KEYCODE_G, "&"),
        charKey("h", "H", KeyEvent.KEYCODE_H, "-"),
        charKey("j", "J", KeyEvent.KEYCODE_J, "+"),
        charKey("k", "K", KeyEvent.KEYCODE_K, "("),
        charKey("l", "L", KeyEvent.KEYCODE_L, ")")
    )

    private val alphaRow3 = listOf(
        KeySpec("alpha_shift", "SHIFT", null, KeyAction.ShiftModifier, weight = 1.45f, isModifierStyle = true),
        charKey("z", "Z", KeyEvent.KEYCODE_Z, "*"),
        charKey("x", "X", KeyEvent.KEYCODE_X, "\""),
        charKey("c", "C", KeyEvent.KEYCODE_C, "'"),
        charKey("v", "V", KeyEvent.KEYCODE_V, ":"),
        charKey("b", "B", KeyEvent.KEYCODE_B, ";"),
        charKey("n", "N", KeyEvent.KEYCODE_N, "!"),
        charKey("m", "M", KeyEvent.KEYCODE_M, "?"),
        KeySpec("alpha_bksp", "DEL", null, KeyAction.Backspace, weight = 1.45f, isModifierStyle = true)
    )

    private val alphaRow4: List<KeySpec> = listOf(
        KeySpec("alpha_sym", "?123", null, KeyAction.SwitchLayer(KeyboardLayer.SYMBOLS_PRIMARY), weight = 1.4f, isModifierStyle = true),
        charKey(",", "<", KeyEvent.KEYCODE_COMMA, ";", weight = 1.0f),
        KeySpec("alpha_space", "SPACE", null, KeyAction.Space, weight = 4.6f),
        charKey(".", ">", KeyEvent.KEYCODE_PERIOD, "?", weight = 1.0f),
        KeySpec("alpha_enter", "RET", null, KeyAction.Enter, weight = 1.5f, isModifierStyle = true)
    )

    private val symPrimaryRows: List<List<KeySpec>> = listOf(
        listOf(
            charKey("!", "!", KeyEvent.KEYCODE_1),
            charKey("@", "@", KeyEvent.KEYCODE_2),
            charKey("#", "#", KeyEvent.KEYCODE_3),
            charKey("$", "$", KeyEvent.KEYCODE_4),
            charKey("%", "%", KeyEvent.KEYCODE_5),
            charKey("^", "^", KeyEvent.KEYCODE_6),
            charKey("&", "&", KeyEvent.KEYCODE_7),
            charKey("*", "*", KeyEvent.KEYCODE_8),
            charKey("(", "(", KeyEvent.KEYCODE_9),
            charKey(")", ")", KeyEvent.KEYCODE_0)
        ),
        listOf(
            charKey("-", "-", KeyEvent.KEYCODE_MINUS),
            charKey("_", "_", KeyEvent.KEYCODE_MINUS),
            charKey("=", "=", KeyEvent.KEYCODE_EQUALS),
            charKey("+", "+", KeyEvent.KEYCODE_PLUS),
            charKey("[", "[", KeyEvent.KEYCODE_LEFT_BRACKET),
            charKey("]", "]", KeyEvent.KEYCODE_RIGHT_BRACKET),
            charKey("{", "{", KeyEvent.KEYCODE_LEFT_BRACKET),
            charKey("}", "}", KeyEvent.KEYCODE_RIGHT_BRACKET),
            charKey("|", "|", KeyEvent.KEYCODE_BACKSLASH),
            charKey("\\", "\\", KeyEvent.KEYCODE_BACKSLASH)
        ),
        listOf(
            KeySpec("sym1_extra", "=\\<", null, KeyAction.SwitchLayer(KeyboardLayer.SYMBOLS_EXTRA), weight = 1.45f, isModifierStyle = true),
            charKey(";", ";", KeyEvent.KEYCODE_SEMICOLON),
            charKey(":", ":", KeyEvent.KEYCODE_SEMICOLON),
            charKey("'", "'", KeyEvent.KEYCODE_APOSTROPHE),
            charKey("\"", "\"", KeyEvent.KEYCODE_APOSTROPHE),
            charKey("~", "~", KeyEvent.KEYCODE_GRAVE),
            charKey("`", "`", KeyEvent.KEYCODE_GRAVE),
            charKey("/", "/", KeyEvent.KEYCODE_SLASH),
            KeySpec("sym1_bksp", "DEL", null, KeyAction.Backspace, weight = 1.45f, isModifierStyle = true)
        ),
        listOf(
            KeySpec("sym1_abc", "ABC", null, KeyAction.SwitchLayer(KeyboardLayer.ALPHA), weight = 1.4f, isModifierStyle = true),
            charKey("<", "<", KeyEvent.KEYCODE_COMMA, weight = 1f),
            KeySpec("sym1_space", "SPACE", null, KeyAction.Space, weight = 4.2f),
            charKey(">", ">", KeyEvent.KEYCODE_PERIOD, weight = 1f),
            charKey("?", "?", KeyEvent.KEYCODE_SLASH, weight = 1f),
            KeySpec("sym1_enter", "RET", null, KeyAction.Enter, weight = 1.4f, isModifierStyle = true)
        )
    )

    private val symExtraRows: List<List<KeySpec>> = listOf(
        listOf(
            charKey("~", "~", KeyEvent.KEYCODE_GRAVE),
            charKey("`", "`", KeyEvent.KEYCODE_GRAVE),
            charKey("±", "±", KeyEvent.KEYCODE_UNKNOWN),
            charKey("×", "×", KeyEvent.KEYCODE_UNKNOWN),
            charKey("÷", "÷", KeyEvent.KEYCODE_UNKNOWN),
            charKey("√", "√", KeyEvent.KEYCODE_UNKNOWN),
            charKey("π", "π", KeyEvent.KEYCODE_UNKNOWN),
            charKey("€", "€", KeyEvent.KEYCODE_UNKNOWN),
            charKey("£", "£", KeyEvent.KEYCODE_UNKNOWN),
            charKey("¥", "¥", KeyEvent.KEYCODE_UNKNOWN)
        ),
        listOf(
            charKey("«", "«", KeyEvent.KEYCODE_UNKNOWN),
            charKey("»", "»", KeyEvent.KEYCODE_UNKNOWN),
            charKey("‹", "‹", KeyEvent.KEYCODE_UNKNOWN),
            charKey("›", "›", KeyEvent.KEYCODE_UNKNOWN),
            charKey("“", "“", KeyEvent.KEYCODE_UNKNOWN),
            charKey("”", "”", KeyEvent.KEYCODE_UNKNOWN),
            charKey("‘", "‘", KeyEvent.KEYCODE_UNKNOWN),
            charKey("’", "’", KeyEvent.KEYCODE_UNKNOWN),
            charKey("§", "§", KeyEvent.KEYCODE_UNKNOWN),
            charKey("¶", "¶", KeyEvent.KEYCODE_UNKNOWN)
        ),
        listOf(
            KeySpec("sym2_prim", "?123", null, KeyAction.SwitchLayer(KeyboardLayer.SYMBOLS_PRIMARY), weight = 1.45f, isModifierStyle = true),
            charKey("°", "°", KeyEvent.KEYCODE_UNKNOWN),
            charKey("•", "•", KeyEvent.KEYCODE_UNKNOWN),
            charKey("…", "…", KeyEvent.KEYCODE_UNKNOWN),
            charKey("—", "—", KeyEvent.KEYCODE_UNKNOWN),
            charKey("–", "–", KeyEvent.KEYCODE_UNKNOWN),
            charKey("©", "©", KeyEvent.KEYCODE_UNKNOWN),
            charKey("®", "®", KeyEvent.KEYCODE_UNKNOWN),
            KeySpec("sym2_bksp", "DEL", null, KeyAction.Backspace, weight = 1.45f, isModifierStyle = true)
        ),
        listOf(
            KeySpec("sym2_abc", "ABC", null, KeyAction.SwitchLayer(KeyboardLayer.ALPHA), weight = 1.4f, isModifierStyle = true),
            charKey("(", "(", KeyEvent.KEYCODE_9, weight = 1f),
            KeySpec("sym2_space", "SPACE", null, KeyAction.Space, weight = 4.2f),
            charKey(")", ")", KeyEvent.KEYCODE_0, weight = 1f),
            charKey("✓", "✓", KeyEvent.KEYCODE_UNKNOWN, weight = 1f),
            KeySpec("sym2_enter", "RET", null, KeyAction.Enter, weight = 1.4f, isModifierStyle = true)
        )
    )

    private val functionNavRows: List<List<KeySpec>> = listOf(
        listOf(
            fnKey("F1", KeyEvent.KEYCODE_F1),
            fnKey("F2", KeyEvent.KEYCODE_F2),
            fnKey("F3", KeyEvent.KEYCODE_F3),
            fnKey("F4", KeyEvent.KEYCODE_F4),
            fnKey("F5", KeyEvent.KEYCODE_F5),
            fnKey("F6", KeyEvent.KEYCODE_F6)
        ),
        listOf(
            fnKey("F7", KeyEvent.KEYCODE_F7),
            fnKey("F8", KeyEvent.KEYCODE_F8),
            fnKey("F9", KeyEvent.KEYCODE_F9),
            fnKey("F10", KeyEvent.KEYCODE_F10),
            fnKey("F11", KeyEvent.KEYCODE_F11),
            fnKey("F12", KeyEvent.KEYCODE_F12)
        ),
        listOf(
            KeySpec("fn_esc", "ESC", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_ESCAPE, "ESC"), weight = 1f, isModifierStyle = true),
            KeySpec("fn_home", "HOME", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_MOVE_HOME, "HOME"), weight = 1f),
            KeySpec("fn_up", "↑", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_DPAD_UP, "UP", repeatOnHold = true), weight = 1f, isModifierStyle = true),
            KeySpec("fn_end", "END", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_MOVE_END, "END"), weight = 1f),
            KeySpec("fn_pgup", "PGUP", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_PAGE_UP, "PGUP"), weight = 1f),
            KeySpec("fn_ins", "INS", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_INSERT, "INS"), weight = 1f)
        ),
        listOf(
            KeySpec("fn_tab", "TAB", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_TAB, "TAB"), weight = 1f, isModifierStyle = true),
            KeySpec("fn_left", "←", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_DPAD_LEFT, "LEFT", repeatOnHold = true), weight = 1f, isModifierStyle = true),
            KeySpec("fn_down", "↓", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_DPAD_DOWN, "DOWN", repeatOnHold = true), weight = 1f, isModifierStyle = true),
            KeySpec("fn_right", "→", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_DPAD_RIGHT, "RIGHT", repeatOnHold = true), weight = 1f, isModifierStyle = true),
            KeySpec("fn_pgdn", "PGDN", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_PAGE_DOWN, "PGDN"), weight = 1f),
            KeySpec("fn_fwddel", "FWD DEL", null, KeyAction.SpecialKey(KeyEvent.KEYCODE_FORWARD_DEL, "FORWARD_DEL", repeatOnHold = true), weight = 1f, isModifierStyle = true)
        ),
        listOf(
            KeySpec("fn_exit", "ABC", null, KeyAction.FnToggle, weight = 1.25f, isModifierStyle = true),
            KeySpec("fn_shift", "SHIFT", null, KeyAction.ShiftModifier, weight = 1.15f, isModifierStyle = true),
            KeySpec("fn_ctrl", "CTRL", null, KeyAction.CtrlModifier, weight = 1.15f, isModifierStyle = true),
            KeySpec("fn_alt", "ALT", null, KeyAction.AltModifier, weight = 1.0f, isModifierStyle = true),
            KeySpec("fn_space", "SPACE", null, KeyAction.Space, weight = 2.0f),
            KeySpec("fn_bksp", "DEL", null, KeyAction.Backspace, weight = 1.1f, isModifierStyle = true),
            KeySpec("fn_enter", "RET", null, KeyAction.Enter, weight = 1.2f, isModifierStyle = true)
        )
    )

    fun rowsForLayer(
        layer: KeyboardLayer,
        showNumberRow: Boolean
    ): List<List<KeySpec>> {
        return when (layer) {
            KeyboardLayer.ALPHA -> buildList {
                if (showNumberRow) add(numberRow)
                add(alphaRow1)
                add(alphaRow2)
                add(alphaRow3)
                add(alphaRow4)
            }
            KeyboardLayer.SYMBOLS_PRIMARY -> buildList {
                if (showNumberRow) add(numberRow)
                addAll(symPrimaryRows)
            }
            KeyboardLayer.SYMBOLS_EXTRA -> buildList {
                if (showNumberRow) add(numberRow)
                addAll(symExtraRows)
            }
            KeyboardLayer.FUNCTION_NAV -> functionNavRows
        }
    }

    private fun charKey(
        normal: String,
        shifted: String,
        keyCode: Int,
        longPressAlt: String? = null,
        weight: Float = 1f
    ): KeySpec {
        return KeySpec(
            id = "char_${normal}_${keyCode}",
            primaryLabel = normal,
            secondaryLabel = longPressAlt,
            action = KeyAction.Character(
                normal = normal,
                shifted = shifted,
                keyCode = keyCode,
                longPressAlt = longPressAlt
            ),
            weight = weight
        )
    }

    private fun fnKey(label: String, keyCode: Int): KeySpec {
        return KeySpec(
            id = "fn_$label",
            primaryLabel = label,
            secondaryLabel = null,
            action = KeyAction.SpecialKey(keyCode = keyCode, label = label),
            weight = 1f
        )
    }
}

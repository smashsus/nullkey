package com.example.keyboard

import android.os.SystemClock
import android.text.InputType
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.example.model.KeyAction
import com.example.model.KeyboardLayer
import com.example.model.ModifierState
import com.example.model.ModifierStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface KeyDispatcher {
    fun commitText(text: String)
    fun sendKeyEvent(keyCode: Int, metaState: Int, label: String, shiftedChar: String? = null)
    fun backspace(metaState: Int)
    fun enter(metaState: Int)
    fun tab(metaState: Int)
    fun switchToNextIme()
}

enum class SentenceCapsState {
    EXPECTING_CAP,
    MID_SENTENCE,
    AFTER_PUNCTUATION
}

data class KeyboardUiState(
    val layer: KeyboardLayer = KeyboardLayer.ALPHA,
    val modifiers: ModifierStatus = ModifierStatus()
)

class KeyboardController(
    private val dispatcher: KeyDispatcher,
    private val onToggleFlexMode: (() -> Unit)? = null,
    private val onToggleMultiAction: (() -> Unit)? = null
) {
    private val _uiState = MutableStateFlow(KeyboardUiState())
    val uiState: StateFlow<KeyboardUiState> = _uiState.asStateFlow()

    private var lastNonFnLayer: KeyboardLayer = KeyboardLayer.ALPHA
    private var sentenceState: SentenceCapsState = SentenceCapsState.MID_SENTENCE

    fun onKeyPressed(
        action: KeyAction,
        isLongPress: Boolean = false,
        multiActionToggle: Boolean = true,
        autoCapEnabled: Boolean = false
    ) {
        when (action) {
            is KeyAction.ShiftModifier -> handleModifierToggle(
                isLongPress = isLongPress,
                multiActionToggle = multiActionToggle,
                allowDoubleTapLock = true,
                current = { it.shift },
                updateWith = { m, next -> m.copy(shift = next) }
            )
            is KeyAction.CtrlModifier -> handleModifierToggle(
                isLongPress = isLongPress,
                multiActionToggle = multiActionToggle,
                allowDoubleTapLock = false,
                current = { it.ctrl },
                updateWith = { m, next -> m.copy(ctrl = next) }
            )
            is KeyAction.AltModifier -> handleModifierToggle(
                isLongPress = isLongPress,
                multiActionToggle = multiActionToggle,
                allowDoubleTapLock = false,
                current = { it.alt },
                updateWith = { m, next -> m.copy(alt = next) }
            )
            is KeyAction.FnToggle -> handleFnToggle()
            is KeyAction.ToggleFlexMode -> onToggleFlexMode?.invoke()
            is KeyAction.ToggleMultiAction -> onToggleMultiAction?.invoke()
            is KeyAction.SwitchLayer -> {
                if (action.target != KeyboardLayer.FUNCTION_NAV) {
                    lastNonFnLayer = action.target
                }
                _uiState.update {
                    it.copy(
                        layer = action.target,
                        modifiers = it.modifiers.copy(fn = action.target == KeyboardLayer.FUNCTION_NAV)
                    )
                }
            }
            is KeyAction.SwitchIme -> dispatcher.switchToNextIme()
            is KeyAction.Character -> handleCharacter(action, isLongPress)
            is KeyAction.SpecialKey -> handleSpecialKey(action)
            is KeyAction.Backspace -> {
                val meta = computeMetaState(_uiState.value.modifiers)
                dispatcher.backspace(meta)
                if (_uiState.value.modifiers.shift == ModifierState.LATCHED) {
                    _uiState.update { it.copy(modifiers = it.modifiers.copy(shift = ModifierState.OFF)) }
                }
                sentenceState = SentenceCapsState.MID_SENTENCE
                consumeLatchedModifiers()
            }
            is KeyAction.Enter -> {
                val mods = _uiState.value.modifiers
                val meta = computeMetaState(mods)
                dispatcher.enter(meta)
                consumeLatchedModifiers()
                if (!mods.isCtrlActive && !mods.isAltActive) {
                    sentenceState = SentenceCapsState.EXPECTING_CAP
                    maybeLatchAutoCap(autoCapEnabled)
                }
            }
            is KeyAction.Space -> {
                val mods = _uiState.value.modifiers
                if (mods.isCtrlActive || mods.isAltActive) {
                    dispatcher.sendKeyEvent(KeyEvent.KEYCODE_SPACE, computeMetaState(mods), "SPACE")
                    consumeLatchedModifiers()
                } else {
                    dispatcher.commitText(" ")
                    consumeLatchedModifiers()
                    if (sentenceState == SentenceCapsState.AFTER_PUNCTUATION) {
                        sentenceState = SentenceCapsState.EXPECTING_CAP
                    }
                    if (sentenceState == SentenceCapsState.EXPECTING_CAP) {
                        maybeLatchAutoCap(autoCapEnabled)
                    }
                }
            }
        }
    }

    fun syncSentenceState(expectingCap: Boolean, autoCapEnabled: Boolean) {
        sentenceState = if (expectingCap) {
            SentenceCapsState.EXPECTING_CAP
        } else {
            SentenceCapsState.MID_SENTENCE
        }
        _uiState.update { state ->
            val currentShift = state.modifiers.shift
            val nextShift = when {
                expectingCap && autoCapEnabled && currentShift == ModifierState.OFF -> ModifierState.LATCHED
                !expectingCap && currentShift == ModifierState.LATCHED -> ModifierState.OFF
                else -> currentShift
            }
            state.copy(modifiers = state.modifiers.copy(shift = nextShift))
        }
    }

    fun onFlexModeChanged(enabled: Boolean) {
        if (!enabled && _uiState.value.layer == KeyboardLayer.FUNCTION_NAV) {
            _uiState.update {
                it.copy(
                    layer = KeyboardLayer.ALPHA,
                    modifiers = it.modifiers.copy(fn = false)
                )
            }
        }
    }

    fun resetModifiersAndLayer() {
        lastNonFnLayer = KeyboardLayer.ALPHA
        sentenceState = SentenceCapsState.MID_SENTENCE
        _uiState.value = KeyboardUiState()
    }

    private fun maybeLatchAutoCap(autoCapEnabled: Boolean) {
        if (!autoCapEnabled) return
        _uiState.update { state ->
            val mods = state.modifiers
            if (mods.shift == ModifierState.OFF &&
                !mods.isCtrlActive &&
                !mods.isAltActive &&
                state.layer != KeyboardLayer.FUNCTION_NAV
            ) {
                state.copy(modifiers = mods.copy(shift = ModifierState.LATCHED))
            } else {
                state
            }
        }
    }

    private inline fun handleModifierToggle(
        isLongPress: Boolean,
        multiActionToggle: Boolean,
        allowDoubleTapLock: Boolean,
        crossinline current: (ModifierStatus) -> ModifierState,
        crossinline updateWith: (ModifierStatus, ModifierState) -> ModifierStatus
    ) {
        _uiState.update { state ->
            val prev = current(state.modifiers)
            val next = if (isLongPress) {
                if (prev == ModifierState.LOCKED) ModifierState.OFF else ModifierState.LOCKED
            } else if (multiActionToggle) {
                if (prev == ModifierState.OFF) ModifierState.LOCKED else ModifierState.OFF
            } else {
                when (prev) {
                    ModifierState.OFF -> ModifierState.LATCHED
                    ModifierState.LATCHED -> if (allowDoubleTapLock) ModifierState.LOCKED else ModifierState.OFF
                    ModifierState.LOCKED -> ModifierState.OFF
                }
            }
            state.copy(modifiers = updateWith(state.modifiers, next))
        }
    }

    private fun handleFnToggle() {
        _uiState.update { state ->
            val enteringFn = state.layer != KeyboardLayer.FUNCTION_NAV
            if (enteringFn) {
                lastNonFnLayer = state.layer
                state.copy(
                    layer = KeyboardLayer.FUNCTION_NAV,
                    modifiers = state.modifiers.copy(fn = true)
                )
            } else {
                state.copy(
                    layer = lastNonFnLayer,
                    modifiers = state.modifiers.copy(fn = false)
                )
            }
        }
    }

    private fun handleCharacter(action: KeyAction.Character, isLongPress: Boolean) {
        val mods = _uiState.value.modifiers
        if (isLongPress && action.longPressAlt != null && !mods.isCtrlActive && !mods.isAltActive) {
            val altText = action.longPressAlt
            dispatcher.commitText(altText)
            updateSentenceStateAfterText(altText)
            consumeLatchedModifiers()
            return
        }

        val text = if (mods.isShifted) action.shifted else action.normal
        if ((mods.isCtrlActive || mods.isAltActive) && action.keyCode != KeyEvent.KEYCODE_UNKNOWN) {
            dispatcher.sendKeyEvent(
                keyCode = action.keyCode,
                metaState = computeMetaState(mods),
                label = text,
                shiftedChar = text
            )
            sentenceState = SentenceCapsState.MID_SENTENCE
        } else {
            dispatcher.commitText(text)
            updateSentenceStateAfterText(text)
        }
        consumeLatchedModifiers()
    }

    private fun updateSentenceStateAfterText(text: String) {
        sentenceState = when {
            text == "." || text == "!" || text == "?" -> SentenceCapsState.AFTER_PUNCTUATION
            text.any { it.isLetterOrDigit() } -> SentenceCapsState.MID_SENTENCE
            else -> sentenceState
        }
    }

    private fun handleSpecialKey(action: KeyAction.SpecialKey) {
        val mods = _uiState.value.modifiers
        val meta = computeMetaState(mods)
        if (action.keyCode == KeyEvent.KEYCODE_TAB) {
            dispatcher.tab(meta)
        } else {
            dispatcher.sendKeyEvent(action.keyCode, meta, action.label)
        }
        if (action.keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
            action.keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
            action.keyCode == KeyEvent.KEYCODE_DPAD_UP ||
            action.keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
            action.keyCode == KeyEvent.KEYCODE_MOVE_HOME ||
            action.keyCode == KeyEvent.KEYCODE_MOVE_END
        ) {
            sentenceState = SentenceCapsState.MID_SENTENCE
        }
        consumeLatchedModifiers()
    }

    private fun consumeLatchedModifiers() {
        _uiState.update { state ->
            val m = state.modifiers
            state.copy(
                modifiers = m.copy(
                    shift = if (m.shift == ModifierState.LATCHED) ModifierState.OFF else m.shift,
                    ctrl = if (m.ctrl == ModifierState.LATCHED) ModifierState.OFF else m.ctrl,
                    alt = if (m.alt == ModifierState.LATCHED) ModifierState.OFF else m.alt
                )
            )
        }
    }

    companion object {
        fun computeMetaState(mods: ModifierStatus): Int {
            var meta = 0
            if (mods.isShifted) {
                meta = meta or KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON
            }
            if (mods.isCtrlActive) {
                meta = meta or KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON
            }
            if (mods.isAltActive) {
                meta = meta or KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON
            }
            return meta
        }
    }
}

class ImeKeyDispatcher(
    private val inputConnectionProvider: () -> InputConnection?,
    private val editorInfoProvider: () -> EditorInfo?,
    private val switchImeAction: () -> Unit
) : KeyDispatcher {

    override fun commitText(text: String) {
        inputConnectionProvider()?.commitText(text, 1)
    }

    override fun sendKeyEvent(keyCode: Int, metaState: Int, label: String, shiftedChar: String?) {
        val ic = inputConnectionProvider() ?: return
        dispatchHardwareKey(ic, keyCode, metaState)
    }

    override fun backspace(metaState: Int) {
        val ic = inputConnectionProvider() ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
            return
        }
        if (metaState != 0 || isRawTerminalInput()) {
            dispatchHardwareKey(ic, KeyEvent.KEYCODE_DEL, metaState)
        } else {
            ic.deleteSurroundingText(1, 0)
        }
    }

    override fun enter(metaState: Int) {
        val ic = inputConnectionProvider() ?: return
        val editorInfo = editorInfoProvider()
        if (metaState != 0 || isRawTerminalInput()) {
            dispatchHardwareKey(ic, KeyEvent.KEYCODE_ENTER, metaState)
            return
        }
        val imeAction = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val hasMultiLineFlag = (editorInfo?.inputType ?: 0) and InputType.TYPE_TEXT_FLAG_MULTI_LINE != 0
        val noEnterAction = (editorInfo?.imeOptions ?: 0) and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0
        if (!hasMultiLineFlag && !noEnterAction &&
            imeAction != EditorInfo.IME_ACTION_NONE &&
            imeAction != EditorInfo.IME_ACTION_UNSPECIFIED
        ) {
            ic.performEditorAction(imeAction)
        } else {
            dispatchHardwareKey(ic, KeyEvent.KEYCODE_ENTER, 0)
        }
    }

    override fun tab(metaState: Int) {
        val ic = inputConnectionProvider() ?: return
        dispatchHardwareKey(ic, KeyEvent.KEYCODE_TAB, metaState)
    }

    override fun switchToNextIme() {
        switchImeAction()
    }

    private fun isRawTerminalInput(): Boolean {
        val info = editorInfoProvider() ?: return false
        return info.inputType == InputType.TYPE_NULL
    }

    private fun dispatchHardwareKey(ic: InputConnection, keyCode: Int, metaState: Int) {
        val now = SystemClock.uptimeMillis()
        val flags = KeyEvent.FLAG_SOFT_KEYBOARD or KeyEvent.FLAG_KEEP_TOUCH_MODE
        val downEvent = KeyEvent(
            now,
            now,
            KeyEvent.ACTION_DOWN,
            keyCode,
            0,
            metaState,
            KeyCharacterMap.VIRTUAL_KEYBOARD,
            0,
            flags
        )
        val upEvent = KeyEvent(
            now,
            now,
            KeyEvent.ACTION_UP,
            keyCode,
            0,
            metaState,
            KeyCharacterMap.VIRTUAL_KEYBOARD,
            0,
            flags
        )
        ic.sendKeyEvent(downEvent)
        ic.sendKeyEvent(upEvent)
    }
}

package com.example

import android.view.KeyEvent
import com.example.keyboard.KeyDispatcher
import com.example.keyboard.KeyboardController
import com.example.model.KeyAction
import com.example.model.KeyboardLayer
import com.example.model.ModifierState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardControllerTest {

    private class FakeDispatcher : KeyDispatcher {
        val committed = mutableListOf<String>()
        val keyEvents = mutableListOf<Pair<Int, Int>>()
        val tabs = mutableListOf<Int>()
        var backspaces = 0
        var enters = 0

        override fun commitText(text: String) {
            committed.add(text)
        }

        override fun sendKeyEvent(keyCode: Int, metaState: Int, label: String, shiftedChar: String?) {
            keyEvents.add(keyCode to metaState)
        }

        override fun backspace(metaState: Int) {
            backspaces++
        }

        override fun enter(metaState: Int) {
            enters++
        }

        override fun tab(metaState: Int) {
            tabs.add(metaState)
        }

        override fun switchToNextIme() = Unit
    }

    @Test
    fun oneShotShiftLatchAndCapsLockBehavior() {
        val dispatcher = FakeDispatcher()
        val controller = KeyboardController(dispatcher)
        val keyA = KeyAction.Character("a", "A", KeyEvent.KEYCODE_A)

        // Single tap Shift in 1-shot mode -> LATCHED -> emits 'A' then resets to OFF
        controller.onKeyPressed(KeyAction.ShiftModifier, multiActionToggle = false)
        assertEquals(ModifierState.LATCHED, controller.uiState.value.modifiers.shift)
        controller.onKeyPressed(keyA, multiActionToggle = false)
        controller.onKeyPressed(keyA, multiActionToggle = false)
        assertEquals(listOf("A", "a"), dispatcher.committed)
        assertEquals(ModifierState.OFF, controller.uiState.value.modifiers.shift)

        // Double tap Shift in 1-shot mode -> LOCKED -> stays locked across multiple keys
        controller.onKeyPressed(KeyAction.ShiftModifier, multiActionToggle = false)
        controller.onKeyPressed(KeyAction.ShiftModifier, multiActionToggle = false)
        assertEquals(ModifierState.LOCKED, controller.uiState.value.modifiers.shift)
        controller.onKeyPressed(keyA, multiActionToggle = false)
        controller.onKeyPressed(keyA, multiActionToggle = false)
        assertEquals(listOf("A", "a", "A", "A"), dispatcher.committed)
    }

    @Test
    fun multiActionToggleKeepsCtrlAltShiftActiveAcrossMultipleActions() {
        val dispatcher = FakeDispatcher()
        val controller = KeyboardController(dispatcher)
        val keyA = KeyAction.Character("a", "A", KeyEvent.KEYCODE_A)
        val keyC = KeyAction.Character("c", "C", KeyEvent.KEYCODE_C)

        // Toggle Ctrl and Shift ON for multiple actions
        controller.onKeyPressed(KeyAction.CtrlModifier, multiActionToggle = true)
        controller.onKeyPressed(KeyAction.ShiftModifier, multiActionToggle = true)
        assertEquals(ModifierState.LOCKED, controller.uiState.value.modifiers.ctrl)
        assertEquals(ModifierState.LOCKED, controller.uiState.value.modifiers.shift)

        // Fire two consecutive actions without re-tapping modifiers
        controller.onKeyPressed(keyA, multiActionToggle = true)
        controller.onKeyPressed(keyC, multiActionToggle = true)

        assertEquals(2, dispatcher.keyEvents.size)
        assertTrue((dispatcher.keyEvents[0].second and KeyEvent.META_CTRL_ON) != 0)
        assertTrue((dispatcher.keyEvents[0].second and KeyEvent.META_SHIFT_ON) != 0)
        assertTrue((dispatcher.keyEvents[1].second and KeyEvent.META_CTRL_ON) != 0)
        assertTrue((dispatcher.keyEvents[1].second and KeyEvent.META_SHIFT_ON) != 0)

        // Tap Ctrl and Shift again to toggle OFF
        controller.onKeyPressed(KeyAction.CtrlModifier, multiActionToggle = true)
        controller.onKeyPressed(KeyAction.ShiftModifier, multiActionToggle = true)
        assertEquals(ModifierState.OFF, controller.uiState.value.modifiers.ctrl)
        assertEquals(ModifierState.OFF, controller.uiState.value.modifiers.shift)
    }

    @Test
    fun fnLayerAndAltShiftTabDispatchCorrectly() {
        val dispatcher = FakeDispatcher()
        val controller = KeyboardController(dispatcher)

        controller.onKeyPressed(KeyAction.FnToggle)
        assertTrue(controller.uiState.value.modifiers.fn)
        assertEquals(KeyboardLayer.FUNCTION_NAV, controller.uiState.value.layer)

        // Alt + F4
        controller.onKeyPressed(KeyAction.AltModifier, multiActionToggle = false)
        controller.onKeyPressed(KeyAction.SpecialKey(KeyEvent.KEYCODE_F4, "F4"), multiActionToggle = false)
        val (code, meta) = dispatcher.keyEvents.first()
        assertEquals(KeyEvent.KEYCODE_F4, code)
        assertTrue((meta and KeyEvent.META_ALT_ON) != 0)

        // Shift + Tab
        controller.onKeyPressed(KeyAction.ShiftModifier, multiActionToggle = false)
        controller.onKeyPressed(KeyAction.SpecialKey(KeyEvent.KEYCODE_TAB, "TAB"), multiActionToggle = false)
        assertEquals(1, dispatcher.tabs.size)
        assertTrue((dispatcher.tabs.first() and KeyEvent.META_SHIFT_ON) != 0)

        // Disabling Flex Mode exits Fn layer back to ALPHA
        controller.onFlexModeChanged(false)
        assertFalse(controller.uiState.value.modifiers.fn)
        assertEquals(KeyboardLayer.ALPHA, controller.uiState.value.layer)
    }
}

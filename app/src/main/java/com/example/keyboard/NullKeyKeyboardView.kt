package com.example.keyboard

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.KeyAction
import com.example.model.KeySpec
import com.example.model.KeyboardLayer
import com.example.model.KeyboardPreferences
import com.example.model.ModifierState
import com.example.model.ModifierStatus
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalKeyboardPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class ActiveKeyPopup(
    val label: String,
    val rootPos: Offset,
    val size: IntSize
)

@Composable
fun NullKeyKeyboard(
    uiState: KeyboardUiState,
    preferences: KeyboardPreferences,
    onKeyAction: (KeyAction, Boolean) -> Unit,
    showImeSwitchKey: Boolean = true,
    applyNavigationBarPadding: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalKeyboardPalette.current
    val density = LocalDensity.current
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var activePopup by remember { mutableStateOf<ActiveKeyPopup?>(null) }

    val rows = remember(
        uiState.layer,
        preferences.showNumberRow
    ) {
        KeyboardLayouts.rowsForLayer(
            layer = uiState.layer,
            showNumberRow = preferences.showNumberRow
        )
    }

    val trayBrush = remember(palette) {
        Brush.verticalGradient(
            colors = listOf(palette.trayGradientTop, palette.trayGradientBottom)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(trayBrush)
            .border(width = 1.dp, color = palette.keyBorderSpecular)
            .then(if (applyNavigationBarPadding) Modifier.navigationBarsPadding() else Modifier)
            .onGloballyPositioned { coords ->
                rootOrigin = coords.positionInRoot()
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 5.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(preferences.keyDensity.rowSpacingDp.dp)
        ) {
            // Frosted Glass Header Bar: Privacy label + active modifier badges + FLEX & MULTI toggles
            KeyboardGlassHeader(
                layer = uiState.layer,
                modifiers = uiState.modifiers,
                flexMode = preferences.flexMode,
                multiActionModifiers = preferences.multiActionModifiers,
                showImeSwitchKey = showImeSwitchKey,
                onToggleFlex = { onKeyAction(KeyAction.ToggleFlexMode, false) },
                onToggleMulti = { onKeyAction(KeyAction.ToggleMultiAction, false) },
                onSwitchIme = { onKeyAction(KeyAction.SwitchIme, false) }
            )

            // Flex Mode Expanded Utility Bar (Esc, Tab, Ctrl, Alt, Shift, Fn, Arrows)
            AnimatedVisibility(
                visible = preferences.flexMode,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(1.dp, RoundedCornerShape(9.dp), ambientColor = Color(0x140F172A))
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.stripGlass)
                        .border(1.dp, palette.keyBorderOuter, RoundedCornerShape(9.dp))
                        .padding(horizontal = 3.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    KeyboardLayouts.flexUtilityStripKeys.forEach { spec ->
                        KeyCap(
                            spec = spec,
                            modifiers = uiState.modifiers,
                            layer = uiState.layer,
                            keyHeightDp = 34f,
                            isCompactStrip = true,
                            hapticEnabled = preferences.hapticFeedback,
                            onAction = onKeyAction,
                            onPopupChange = { popup -> activePopup = popup },
                            modifier = Modifier.weight(spec.weight)
                        )
                    }
                }
            }

            // Main frosted white glass keycap rows
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    row.forEach { spec ->
                        KeyCap(
                            spec = spec,
                            modifiers = uiState.modifiers,
                            layer = uiState.layer,
                            keyHeightDp = preferences.keyDensity.keyHeightDp,
                            isCompactStrip = false,
                            hapticEnabled = preferences.hapticFeedback,
                            onAction = onKeyAction,
                            onPopupChange = { popup -> activePopup = popup },
                            modifier = Modifier.weight(spec.weight)
                        )
                    }
                }
            }
        }

        // Frosted floating key preview popup
        if (preferences.keyPopups) {
            activePopup?.let { popup ->
                val relX = popup.rootPos.x - rootOrigin.x
                val relY = popup.rootPos.y - rootOrigin.y
                val popupWidthPx = with(density) { 46.dp.toPx() }
                val popupHeightPx = with(density) { 52.dp.toPx() }
                val xOffset = (relX + (popup.size.width - popupWidthPx) / 2f).roundToInt()
                val yOffset = (relY - popupHeightPx - with(density) { 6.dp.toPx() }).roundToInt()

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset { IntOffset(xOffset, yOffset) }
                        .size(width = 46.dp, height = 52.dp)
                        .shadow(4.dp, RoundedCornerShape(10.dp), ambientColor = Color(0x220F172A))
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.popupGlass)
                        .border(1.2.dp, palette.latchedBackground.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = popup.label,
                        color = palette.popupText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyboardGlassHeader(
    layer: KeyboardLayer,
    modifiers: ModifierStatus,
    flexMode: Boolean,
    multiActionModifiers: Boolean,
    showImeSwitchKey: Boolean,
    onToggleFlex: () -> Unit,
    onToggleMulti: () -> Unit,
    onSwitchIme: () -> Unit
) {
    val palette = LocalKeyboardPalette.current
    val view = LocalView.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 3.dp, vertical = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Offline label + active latched/toggled modifier pills
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "NULLKEY",
                color = palette.keySecondaryText,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
                maxLines = 1
            )

            if (modifiers.ctrl != ModifierState.OFF) {
                MicroStatusBadge(
                    text = if (modifiers.ctrl == ModifierState.LOCKED) "CTRL ON" else "CTRL",
                    color = if (modifiers.ctrl == ModifierState.LOCKED) palette.toggledBackground else palette.latchedBackground
                )
            }
            if (modifiers.alt != ModifierState.OFF) {
                MicroStatusBadge(
                    text = if (modifiers.alt == ModifierState.LOCKED) "ALT ON" else "ALT",
                    color = if (modifiers.alt == ModifierState.LOCKED) palette.toggledBackground else palette.latchedBackground
                )
            }
            if (modifiers.shift != ModifierState.OFF) {
                MicroStatusBadge(
                    text = if (modifiers.shift == ModifierState.LOCKED) "SHIFT ON" else "SHIFT",
                    color = if (modifiers.shift == ModifierState.LOCKED) palette.toggledBackground else palette.latchedBackground
                )
            }
            if (modifiers.fn || layer == KeyboardLayer.FUNCTION_NAV) {
                MicroStatusBadge(text = "FN", color = palette.flexBackground)
            }
        }

        // Right: Multi-Action Toggle Pill (when Flex active), Flex Mode Pill, and IME Switcher
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (flexMode) {
                HeaderGlassPill(
                    label = if (multiActionModifiers) "MULTI ON" else "1-SHOT",
                    active = multiActionModifiers,
                    activeColor = palette.latchedBackground,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        onToggleMulti()
                    },
                    testTag = "pill_multi_action"
                )
            }

            HeaderGlassPill(
                label = if (flexMode) "FLEX ON" else "FLEX",
                active = flexMode,
                activeColor = palette.flexBackground,
                leadingBolt = true,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onToggleFlex()
                },
                testTag = "pill_flex_mode"
            )

            if (showImeSwitchKey) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.keyGlass)
                        .border(1.dp, palette.keyBorderOuter, RoundedCornerShape(6.dp))
                        .clickable { onSwitchIme() }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .testTag("pill_switch_ime"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = "Switch Keyboard",
                        tint = palette.modifierKeyText,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderGlassPill(
    label: String,
    active: Boolean,
    activeColor: Color,
    leadingBolt: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LocalKeyboardPalette.current
    val bg = if (active) activeColor else palette.keyGlass
    val fg = if (active) Color.White else palette.modifierKeyText
    val border = if (active) activeColor else palette.keyBorderOuter

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 7.dp, vertical = 3.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (leadingBolt) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(11.dp)
            )
        }
        Text(
            text = label,
            color = fg,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun MicroStatusBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.14f))
            .border(0.75.dp, color.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun KeyCap(
    spec: KeySpec,
    modifiers: ModifierStatus,
    layer: KeyboardLayer,
    keyHeightDp: Float,
    isCompactStrip: Boolean,
    hapticEnabled: Boolean,
    onAction: (KeyAction, Boolean) -> Unit,
    onPopupChange: (ActiveKeyPopup?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalKeyboardPalette.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val latestAction by rememberUpdatedState(onAction)
    val latestPopupChange by rememberUpdatedState(onPopupChange)
    val latestHaptic by rememberUpdatedState(hapticEnabled)

    var isPressed by remember { mutableStateOf(false) }
    var keyPosition by remember { mutableStateOf(Offset.Zero) }
    var keySize by remember { mutableStateOf(IntSize.Zero) }

    val displayLabel = remember(spec, modifiers.shift) {
        when (val act = spec.action) {
            is KeyAction.Character -> if (modifiers.isShifted) act.shifted else act.normal
            else -> spec.primaryLabel
        }
    }

    val modifierVisualState = when (spec.action) {
        is KeyAction.ShiftModifier -> modifiers.shift
        is KeyAction.CtrlModifier -> modifiers.ctrl
        is KeyAction.AltModifier -> modifiers.alt
        else -> null
    }
    val isFnActive = spec.action is KeyAction.FnToggle &&
        (modifiers.fn || layer == KeyboardLayer.FUNCTION_NAV)

    val targetBg = when {
        isPressed -> palette.keyPressedGlass
        isFnActive -> palette.flexBackground
        modifierVisualState == ModifierState.LOCKED -> palette.toggledBackground
        modifierVisualState == ModifierState.LATCHED -> palette.latchedBackground
        spec.isModifierStyle -> palette.modifierKeyGlass
        else -> palette.keyGlass
    }

    val targetTextColor = when {
        isFnActive -> palette.flexText
        modifierVisualState == ModifierState.LOCKED -> palette.toggledText
        modifierVisualState == ModifierState.LATCHED -> palette.latchedText
        spec.isModifierStyle -> palette.modifierKeyText
        else -> palette.keyText
    }

    val bgColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = tween(durationMillis = 55),
        label = "key_glass_bg"
    )

    val isRepeatable = spec.action is KeyAction.Backspace ||
        (spec.action is KeyAction.SpecialKey && spec.action.repeatOnHold)

    val supportsLongPressAlt = (spec.action is KeyAction.Character && spec.action.longPressAlt != null) ||
        spec.action is KeyAction.ShiftModifier ||
        spec.action is KeyAction.CtrlModifier ||
        spec.action is KeyAction.AltModifier

    val shape = RoundedCornerShape(if (isCompactStrip) 6.dp else 8.dp)

    Box(
        modifier = modifier
            .height(keyHeightDp.dp)
            .shadow(
                elevation = if (isPressed || isCompactStrip) 0.dp else 1.5.dp,
                shape = shape,
                ambientColor = Color(0x1A0F172A),
                spotColor = Color(0x1A0F172A)
            )
            .clip(shape)
            .background(bgColor)
            .border(
                width = 1.dp,
                color = when {
                    isFnActive -> palette.flexBackground
                    modifierVisualState == ModifierState.LOCKED -> palette.toggledBackground
                    modifierVisualState == ModifierState.LATCHED -> palette.latchedBackground
                    else -> palette.keyBorderOuter
                },
                shape = shape
            )
            .onGloballyPositioned { coords ->
                keyPosition = coords.positionInRoot()
                keySize = coords.size
            }
            .pointerInput(spec.id, isRepeatable, supportsLongPressAlt) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    if (latestHaptic) {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                    if (!spec.isModifierStyle && !isCompactStrip && spec.action !is KeyAction.Space) {
                        latestPopupChange(ActiveKeyPopup(displayLabel, keyPosition, keySize))
                    }

                    var longPressHandled = false
                    val repeatOrHoldJob = if (isRepeatable) {
                        latestAction(spec.action, false)
                        scope.launch {
                            delay(360L)
                            while (true) {
                                latestAction(spec.action, false)
                                if (latestHaptic) {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                }
                                delay(48L)
                            }
                        }
                    } else if (supportsLongPressAlt) {
                        scope.launch {
                            delay(420L)
                            longPressHandled = true
                            if (latestHaptic) {
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            }
                            latestAction(spec.action, true)
                        }
                    } else {
                        null
                    }

                    val up = waitForUpOrCancellation()
                    repeatOrHoldJob?.cancel()
                    isPressed = false
                    latestPopupChange(null)

                    if (up != null && !isRepeatable && !longPressHandled) {
                        latestAction(spec.action, false)
                    }
                }
            }
            .semantics {
                contentDescription = when (spec.action) {
                    is KeyAction.Backspace -> "Backspace"
                    is KeyAction.Enter -> "Enter"
                    is KeyAction.Space -> "Space"
                    is KeyAction.ShiftModifier -> "Shift"
                    is KeyAction.CtrlModifier -> "Control"
                    is KeyAction.AltModifier -> "Alt"
                    is KeyAction.FnToggle -> "Function Layer"
                    is KeyAction.SwitchIme -> "Switch Keyboard"
                    else -> displayLabel
                }
            }
            .testTag("key_${spec.id}"),
        contentAlignment = Alignment.Center
    ) {
        if (!isCompactStrip && spec.secondaryLabel != null) {
            Text(
                text = spec.secondaryLabel,
                color = palette.keySecondaryText,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 4.dp)
            )
        }

        if (modifierVisualState != null && modifierVisualState != ModifierState.OFF) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 4.dp, start = 5.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(targetTextColor)
            )
        }

        when (spec.action) {
            is KeyAction.Backspace -> {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "Backspace",
                    tint = targetTextColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            is KeyAction.Enter -> {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardReturn,
                    contentDescription = "Enter",
                    tint = targetTextColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            is KeyAction.ShiftModifier -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (modifiers.shift == ModifierState.LOCKED) {
                            Icons.Filled.Lock
                        } else {
                            Icons.Filled.ArrowUpward
                        },
                        contentDescription = "Shift",
                        tint = targetTextColor,
                        modifier = Modifier.size(14.dp)
                    )
                    if (spec.weight >= 1.2f) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = if (modifiers.shift == ModifierState.LOCKED) "ON" else "SHFT",
                            color = targetTextColor,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }
            }
            is KeyAction.Space -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SpaceBar,
                        contentDescription = "Space",
                        tint = targetTextColor.copy(alpha = 0.55f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "NULLKEY",
                        color = palette.keySecondaryText.copy(alpha = 0.7f),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        maxLines = 1
                    )
                }
            }
            is KeyAction.SwitchIme -> {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = "Switch Input Method",
                    tint = targetTextColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            else -> {
                val fontSize = when {
                    isCompactStrip -> 10.sp
                    displayLabel.length >= 4 -> 10.sp
                    displayLabel.length >= 2 -> 12.sp
                    else -> 16.sp
                }
                Text(
                    text = displayLabel,
                    color = targetTextColor,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = if (spec.isModifierStyle || displayLabel.length >= 2) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Medium
                    },
                    fontSize = fontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

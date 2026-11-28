package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.KeyboardPreferences
import com.example.ui.ImeSetupStatus
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun SystemKeyboardScreen(
    imeStatus: ImeSetupStatus,
    preferences: KeyboardPreferences,
    systemTestText: String,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit,
    onFlexModeChange: (Boolean) -> Unit,
    onMultiActionChange: (Boolean) -> Unit,
    onSystemTestTextChange: (String) -> Unit,
    onClearSystemTestText: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card 1: Replace Gboard System-Wide
            SystemSetupGlassCard(
                imeStatus = imeStatus,
                onOpenImeSettings = onOpenImeSettings,
                onShowImePicker = onShowImePicker
            )

            // Card 2: Flex Mode & Multi-Action Modifier Toggle
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "FLEX MODE & MULTI-ACTION KEYS",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onFlexModeChange(!preferences.flexMode) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        ) {
                            Text(
                                text = "Flex Mode",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Off: clean normal keyboard. On: adds Esc, Tab, Ctrl, Alt, Shift, Fn (F1–F12) & arrows.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = preferences.flexMode,
                            onCheckedChange = onFlexModeChange,
                            modifier = Modifier.testTag("home_toggle_flex_mode")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onMultiActionChange(!preferences.multiActionModifiers) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        ) {
                            Text(
                                text = "Multi-Action Modifier Toggle",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tap Ctrl, Alt, or Shift to stay toggled ON across multiple shortcuts until tapped again.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = preferences.multiActionModifiers,
                            onCheckedChange = onMultiActionChange,
                            modifier = Modifier.testTag("home_toggle_multi_action")
                        )
                    }
                }
            }

            // Card 3: Real System Keyboard Test Input (triggers Android IME)
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Keyboard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "TEST SYSTEM KEYBOARD",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (systemTestText.isNotEmpty()) {
                            IconButton(
                                onClick = onClearSystemTestText,
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("clear_system_test_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Backspace,
                                    contentDescription = "Clear test field",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = systemTestText,
                        onValueChange = onSystemTestTextChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .testTag("system_ime_test_field"),
                        placeholder = {
                            Text(
                                text = "Tap here to open the system NullKey keyboard and test Normal Mode, FLEX toggle, Multi-Action Ctrl/Alt/Shift, Tab, and F1–F12…",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 14.sp
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.85f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.65f),
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Layers,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "You can also switch between Normal and Flex Mode directly from the FLEX pill at the top of the system keyboard.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SystemSetupGlassCard(
    imeStatus: ImeSetupStatus,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit
) {
    val isReady = imeStatus.isEnabledInSystem && imeStatus.isDefaultIme

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (isReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        tintColor = if (isReady) Color(0xD9F0FDF7) else Color.White.copy(alpha = 0.84f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isReady) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Active",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                }
                Text(
                    text = when {
                        isReady -> "NullKey Is Your System Keyboard"
                        imeStatus.isEnabledInSystem -> "Step 2: Replace Gboard as Default"
                        else -> "Step 1: Enable NullKey System-Wide"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = when {
                    isReady -> "NullKey is active across all apps (Messages, browsers, terminals, editors) with zero history and zero learning."
                    imeStatus.isEnabledInSystem -> "NullKey is enabled in Android settings. Tap Select Default below to switch from Gboard to NullKey."
                    else -> "Enable NullKey in Android Language & Input settings, then select it as your default system keyboard to replace Gboard."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isReady) {
                    Button(
                        onClick = onOpenImeSettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("enable_ime_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (imeStatus.isEnabledInSystem) "Settings" else "1. Enable", maxLines = 1)
                    }

                    FilledTonalButton(
                        onClick = onShowImePicker,
                        enabled = imeStatus.isEnabledInSystem,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_ime_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("2. Select", maxLines = 1)
                    }
                } else {
                    OutlinedButton(
                        onClick = onShowImePicker,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("switch_ime_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open System Keyboard Switcher")
                    }
                }
            }
        }
    }
}

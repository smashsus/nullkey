package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.KeyDensity
import com.example.model.KeyboardPreferences
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun SettingsScreen(
    preferences: KeyboardPreferences,
    onFlexModeChange: (Boolean) -> Unit,
    onMultiActionChange: (Boolean) -> Unit,
    onAutoCapChange: (Boolean) -> Unit,
    onKeyDensityChange: (KeyDensity) -> Unit,
    onNumberRowChange: (Boolean) -> Unit,
    onKeyPopupsChange: (Boolean) -> Unit,
    onHapticFeedbackChange: (Boolean) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionHeader(
                icon = Icons.Outlined.Bolt,
                title = "FLEX MODE & MODIFIER TOGGLES"
            )

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    ToggleRow(
                        title = "Flex Mode",
                        subtitle = "Reveal Esc, Tab, Ctrl, Alt, Shift, Fn (F1–F12) and arrow keys",
                        checked = preferences.flexMode,
                        onCheckedChange = onFlexModeChange,
                        testTag = "toggle_flex_mode"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    ToggleRow(
                        title = "Multi-Action Modifier Toggle",
                        subtitle = "Keep Ctrl, Alt & Shift toggled ON across multiple actions until tapped again",
                        checked = preferences.multiActionModifiers,
                        onCheckedChange = onMultiActionChange,
                        testTag = "toggle_multi_action_modifiers"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    ToggleRow(
                        title = "Auto-Capitalize Sentences",
                        subtitle = "Automatically capitalize at the start of sentences and after . ! ?",
                        checked = preferences.autoCapitalization,
                        onCheckedChange = onAutoCapChange,
                        testTag = "toggle_auto_capitalization"
                    )
                }
            }

            SectionHeader(
                icon = Icons.Outlined.GridView,
                title = "LAYOUT"
            )

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    ToggleRow(
                        title = "Dedicated Number Row (1–0)",
                        subtitle = "Show numeric row above QWERTY in Normal and Symbol layers",
                        checked = preferences.showNumberRow,
                        onCheckedChange = onNumberRowChange,
                        testTag = "toggle_number_row"
                    )
                }
            }

            SectionHeader(
                icon = Icons.Outlined.TouchApp,
                title = "TACTILE & POPUPS"
            )

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    ToggleRow(
                        title = "Haptic Key Feedback",
                        subtitle = "Uses Android system tap haptics with zero extra permissions",
                        checked = preferences.hapticFeedback,
                        onCheckedChange = onHapticFeedbackChange,
                        testTag = "toggle_haptics"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    ToggleRow(
                        title = "Frosted Key Preview Popups",
                        subtitle = "Show magnified glass glyph above pressed keycaps",
                        checked = preferences.keyPopups,
                        onCheckedChange = onKeyPopupsChange,
                        testTag = "toggle_popups"
                    )
                }
            }

            SectionHeader(
                icon = Icons.Outlined.Vibration,
                title = "KEYCAP DENSITY"
            )

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    KeyDensity.entries.forEachIndexed { index, density ->
                        SegmentedButton(
                            selected = preferences.keyDensity == density,
                            onClick = { onKeyDensityChange(density) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = KeyDensity.entries.size
                            ),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                activeContentColor = MaterialTheme.colorScheme.primary,
                                inactiveContainerColor = Color.White.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.testTag("density_${density.name.lowercase()}")
                        ) {
                            Text(density.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = title,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

package com.dndcompanion.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndThemeMode

/**
 * SCR-G08 — Settings, Dual-Theme Switcher (System / Dark / Light) & Mandatory Legal Attributions.
 * Includes exact SRD 5.2.1 (CC BY 4.0), Game-Icons.net (CC BY 3.0), and Kenney (CC0 1.0) notices.
 */
@Composable
fun SettingsDialog(
    displayName: String,
    email: String,
    themeMode: DndThemeMode,
    onSelectTheme: (DndThemeMode) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settings & Attributions") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            ) {
                DndSectionHeader("ACCOUNT")
                Text(
                    text = "$displayName${if (email.isNotBlank()) " · $email" else ""}",
                    style = MaterialTheme.typography.bodyMedium,
                )

                HorizontalDivider()

                DndSectionHeader("APPEARANCE (DESIGN v0.4)")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val modes = listOf(
                        DndThemeMode.SYSTEM to "System",
                        DndThemeMode.DARK to "Obsidian",
                        DndThemeMode.LIGHT to "Vellum",
                    )
                    modes.forEachIndexed { index, (mode, label) ->
                        SegmentedButton(
                            selected = themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                        ) {
                            Text(label)
                        }
                    }
                }

                HorizontalDivider()

                DndSectionHeader("LEGAL & CONTENT ATTRIBUTIONS")
                Text(
                    text = "This work includes material from the System Reference Document 5.2.1 (\"SRD 5.2.1\") by Wizards of the Coast LLC, available at https://www.dndbeyond.com/srd. The SRD 5.2.1 is licensed under the Creative Commons Attribution 4.0 International License (CC BY 4.0).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Icons: Game-Icons.net (CC BY 3.0) · UI Ornaments: Kenney RPG UI (CC0 1.0) · Fonts: Cinzel & Alegreya Sans (SIL OFL 1.1).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        dismissButton = {
            TextButton(onClick = onSignOut) {
                Text("Sign Out", color = MaterialTheme.colorScheme.error)
            }
        },
    )
}

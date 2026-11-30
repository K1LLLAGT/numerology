package net.k1lllagt.numerology.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.k1lllagt.numerology.engine.NumerologySystem
import net.k1lllagt.numerology.engine.YRule
import net.k1lllagt.numerology.ui.components.NumerisTopBar
import net.k1lllagt.numerology.ui.theme.AppTheme
import net.k1lllagt.numerology.ui.viewmodel.SettingsViewModel
import net.k1lllagt.numerology.worker.scheduleDailyNotification
import net.k1lllagt.numerology.worker.cancelDailyNotification
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateUp: () -> Unit,
    onOpenAbout: () -> Unit = {},
    vm: SettingsViewModel = koinViewModel(),
) {
    val prefs by vm.userPrefs.collectAsState()
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            vm.setNotificationsEnabled(true)
            scheduleDailyNotification(context, prefs.notificationHour)
        }
    }

    Scaffold(
        topBar = { NumerisTopBar(title = "Settings", onNavigateUp = onNavigateUp) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {

            // ── Theme ─────────────────────────────────────────────────────────
            SettingLabel("APPEARANCE")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTheme.entries.forEach { t ->
                    FilterChip(
                        selected = prefs.theme == t.name,
                        onClick  = { vm.setTheme(t.name) },
                        label    = { Text(t.name.lowercase().replaceFirstChar { it.uppercase() }) },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(16.dp))

            // ── Numerology settings ───────────────────────────────────────────
            SettingLabel("NUMEROLOGY")
            Spacer(Modifier.height(8.dp))
            Text("Default system", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumerologySystem.entries.forEach { s ->
                    FilterChip(
                        selected = prefs.defaultSystem == s.name,
                        onClick  = { vm.setDefaultSystem(s.name) },
                        label    = { Text(s.name.lowercase().replaceFirstChar { it.uppercase() }) },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Y rule", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(YRule.AUTO to "Auto", YRule.ALWAYS_VOWEL to "Y=vowel", YRule.NEVER_VOWEL to "Y=consonant").forEach { (r, l) ->
                    FilterChip(
                        selected = prefs.defaultYRule == r.name,
                        onClick  = { vm.setDefaultYRule(r.name) },
                        label    = { Text(l, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(16.dp))

            // ── Notifications ─────────────────────────────────────────────────
            SettingLabel("NOTIFICATIONS")
            Spacer(Modifier.height(8.dp))
            Row(
                modifier            = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment   = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Daily number reminder", style = MaterialTheme.typography.bodyMedium)
                    Text("Off by default", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked         = prefs.notificationsEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                vm.setNotificationsEnabled(true)
                                scheduleDailyNotification(context, prefs.notificationHour)
                            }
                        } else {
                            vm.setNotificationsEnabled(false)
                            cancelDailyNotification(context)
                        }
                    },
                )
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(16.dp))

            // ── Data ──────────────────────────────────────────────────────────
            SettingLabel("DATA")
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Delete all data", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(16.dp))

            SettingLabel("ABOUT")
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick  = onOpenAbout,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("About Numeris & disclaimer")
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text  = "Numeris stores all data locally on your device. No data is sent to any server.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(32.dp))
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title   = { Text("Delete all data?") },
            text    = { Text("All profiles and preferences will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteAllData(); showDeleteConfirm = false }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingLabel(text: String) {
    Text(
        text  = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        letterSpacing = 1.5.sp,
    )
}

package net.k1lllagt.numerology.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import net.k1lllagt.numerology.data.db.Profile
import net.k1lllagt.numerology.engine.NumerologySystem
import net.k1lllagt.numerology.engine.YRule
import net.k1lllagt.numerology.ui.components.NumerisTopBar
import net.k1lllagt.numerology.ui.viewmodel.ProfilesViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ProfilesScreen(
    onOpenReading: (Long) -> Unit,
    onOpenCompatibility: () -> Unit,
    onOpenNameAnalyzer: () -> Unit,
    onOpenSettings: () -> Unit,
    isExpanded: Boolean = false,
    vm: ProfilesViewModel = koinViewModel(),
) {
    val profiles by vm.profiles.collectAsState()
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var deleteTarget by rememberSaveable { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            NumerisTopBar(
                title = "Numeris",
                actions = {
                    IconButton(onClick = onOpenCompatibility) {
                        Icon(Icons.Default.Favorite, contentDescription = "Compatibility")
                    }
                    IconButton(onClick = onOpenNameAnalyzer) {
                        Icon(Icons.Default.Search, contentDescription = "Name analyzer")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add profile")
            }
        },
    ) { innerPadding ->
        if (profiles.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text  = "Tap + to add a profile",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            if (isExpanded) {
                LazyVerticalGrid(
                    columns        = GridCells.Fixed(2),
                    modifier       = Modifier.padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement   = Arrangement.spacedBy(12.dp),
                ) {
                    items(profiles, key = { it.id }) { profile ->
                        ProfileCard(
                            profile  = profile,
                            onClick  = { onOpenReading(profile.id) },
                            onDelete = { deleteTarget = profile.id },
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier      = Modifier.padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(profiles, key = { it.id }) { profile ->
                        ProfileCard(
                            profile   = profile,
                            onClick   = { onOpenReading(profile.id) },
                            onDelete  = { deleteTarget = profile.id },
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddProfileDialog(
            onDismiss = { showAdd = false },
            onSave    = { name, birthDate, system, yRule ->
                vm.save(Profile(name = name, birthDate = birthDate, system = system, yRule = yRule))
                showAdd = false
            },
        )
    }

    deleteTarget?.let { targetId ->
        val profile = profiles.find { it.id == targetId }
        if (profile != null) {
            AlertDialog(
                onDismissRequest = { deleteTarget = null },
                title   = { Text("Delete ${profile.name}?") },
                text    = { Text("This cannot be undone.") },
                confirmButton = {
                    TextButton(onClick = { vm.delete(profile); deleteTarget = null }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ProfileCard(
    profile: Profile,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    var showMenu by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick      = onClick,
                onLongClick  = { showMenu = true },
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier            = Modifier.padding(16.dp),
            verticalAlignment   = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint  = if (profile.isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = profile.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                if (profile.birthDate.isNotEmpty()) {
                    Text(
                        text  = profile.birthDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (profile.isMe) {
                Text(
                    text  = "ME",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            DropdownMenuItem(
                text    = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                onClick = { showMenu = false; onDelete() },
            )
        }
    }
}

@Composable
private fun AddProfileDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
) {
    var name       by rememberSaveable { mutableStateOf("") }
    var birthDate  by rememberSaveable { mutableStateOf("") }
    var system     by rememberSaveable { mutableStateOf(NumerologySystem.PYTHAGOREAN.name) }
    var yRule      by rememberSaveable { mutableStateOf(YRule.AUTO.name) }
    var dateError  by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add person") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it },
                    label         = { Text("Full name at birth") },
                    singleLine    = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier      = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value         = birthDate,
                    onValueChange = { birthDate = it; dateError = false },
                    label         = { Text("Birth date (YYYY-MM-DD)") },
                    singleLine    = true,
                    isError       = dateError,
                    supportingText = if (dateError) {{ Text("Invalid date") }} else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier      = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    if (birthDate.isNotEmpty()) {
                        try { java.time.LocalDate.parse(birthDate) }
                        catch (_: Exception) { dateError = true; return@TextButton }
                    }
                    onSave(name.trim(), birthDate, system, yRule)
                },
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

package net.k1lllagt.numerology.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.k1lllagt.numerology.ui.components.NumerisTopBar
import net.k1lllagt.numerology.ui.theme.CormorantGaramond
import net.k1lllagt.numerology.ui.viewmodel.CompatibilityViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompatibilityScreen(
    onNavigateUp: () -> Unit,
    vm: CompatibilityViewModel = koinViewModel(),
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = { NumerisTopBar(title = "Compatibility", onNavigateUp = onNavigateUp) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text  = "Compare two people's core numbers.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = CormorantGaramond,
                    fontStyle  = FontStyle.Italic,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value         = state.nameA,
                onValueChange = { vm.update(nameA = it) },
                label         = { Text("Person A — full name at birth") },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier      = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value         = state.birthA,
                onValueChange = { vm.update(birthA = it) },
                label         = { Text("Person A — birth date (YYYY-MM-DD, optional)") },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier      = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value         = state.nameB,
                onValueChange = { vm.update(nameB = it) },
                label         = { Text("Person B — full name at birth") },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier      = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value         = state.birthB,
                onValueChange = { vm.update(birthB = it) },
                label         = { Text("Person B — birth date (YYYY-MM-DD, optional)") },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier      = Modifier.fillMaxWidth(),
            )

            Button(
                onClick  = { vm.calculate() },
                enabled  = state.nameA.isNotBlank() && state.nameB.isNotBlank() && !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Compare") }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            state.result?.let { result ->
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text  = "${result.score}",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = CormorantGaramond,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text  = "%",
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = CormorantGaramond),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.align(Alignment.Bottom).padding(bottom = 6.dp, start = 2.dp),
                            )
                        }
                        Text(
                            text  = "compatibility",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 2.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text  = result.notes.firstOrNull() ?: "",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = CormorantGaramond,
                                fontStyle  = FontStyle.Italic,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            MiniScore("LP",         result.lifePathScore)
                            MiniScore("Expression", result.expressionScore)
                            MiniScore("Soul Urge",  result.soulUrgeScore)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text  = "Numerology compatibility is for playful self-reflection. It is not a substitute for communication or professional relationship guidance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MiniScore(label: String, score: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text  = "$score%",
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = CormorantGaramond),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text  = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

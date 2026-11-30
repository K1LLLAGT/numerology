package net.k1lllagt.numerology.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import net.k1lllagt.numerology.engine.NumerologySystem
import net.k1lllagt.numerology.engine.YRule
import net.k1lllagt.numerology.ui.components.NumerisTopBar
import net.k1lllagt.numerology.ui.theme.CormorantGaramond
import net.k1lllagt.numerology.ui.viewmodel.NameAnalyzerViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NameAnalyzerScreen(
    onNavigateUp: () -> Unit,
    vm: NameAnalyzerViewModel = koinViewModel(),
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = { NumerisTopBar(title = "Name Analyzer", onNavigateUp = onNavigateUp) },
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
                text  = "Explore the numerology of any name — a baby's name, a business, a pet, or a creative alias.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = CormorantGaramond,
                    fontStyle  = FontStyle.Italic,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value         = state.query,
                onValueChange = { vm.setQuery(it) },
                label         = { Text("Name to analyze") },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier      = Modifier.fillMaxWidth(),
            )

            // System picker
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumerologySystem.entries.forEach { s ->
                    FilterChip(
                        selected  = state.system == s,
                        onClick   = { vm.setSystem(s) },
                        label     = { Text(s.name.lowercase().replaceFirstChar { it.uppercase() }) },
                    )
                }
            }

            // Y-rule
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(YRule.AUTO to "Auto", YRule.ALWAYS_VOWEL to "Y=vowel", YRule.NEVER_VOWEL to "Y=consonant").forEach { (r, l) ->
                    FilterChip(
                        selected = state.yRule == r,
                        onClick  = { vm.setYRule(r) },
                        label    = { Text(l, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }

            Button(
                onClick  = { vm.analyze() },
                enabled  = state.query.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Analyze") }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            val result = state.result
            if (result != null) {
                val names = result.nameNumbers
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(4.dp))

                NameResultRow("Expression",  names.expression,  false)
                NameResultRow("Soul Urge",   names.soulUrge,    false)
                NameResultRow("Personality", names.personality, false)
                NameResultRow("Balance",     result.balance,    false)
                NameResultRow("Cornerstone", names.cornerstone, false)
                NameResultRow("Capstone",    names.capstone,    false)
            }
        }
    }
}

@Composable
private fun NameResultRow(key: String, value: Int, isMaster: Boolean, label: String = key) {
    Row(
        modifier              = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text  = value.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = CormorantGaramond,
                    fontWeight = FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.primary,
            )
            if (isMaster) Text(
                text  = "✦",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

package net.k1lllagt.numerology.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import net.k1lllagt.numerology.engine.NumerologySystem
import net.k1lllagt.numerology.engine.YRule
import net.k1lllagt.numerology.ui.theme.CormorantGaramond
import net.k1lllagt.numerology.ui.viewmodel.OnboardingViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun OnboardingScreen(
    onDone: () -> Unit,
    vm: OnboardingViewModel = koinViewModel(),
) {
    val done by vm.done.collectAsState()
    LaunchedEffect(done) { if (done) onDone() }

    var name      by rememberSaveable { mutableStateOf("") }
    var birthDate by rememberSaveable { mutableStateOf("") }
    var system    by rememberSaveable { mutableStateOf(NumerologySystem.PYTHAGOREAN.name) }
    var yRule     by rememberSaveable { mutableStateOf(YRule.AUTO.name) }
    var dateError by rememberSaveable { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Text(
                text  = "Welcome to Numeris",
                style = MaterialTheme.typography.headlineLarge.copy(fontFamily = CormorantGaramond),
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text  = "Your numbers, your story.",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic, fontFamily = CormorantGaramond),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(32.dp))

            // Name field
            OutlinedTextField(
                value         = name,
                onValueChange = { name = it },
                label         = { Text("Full name at birth") },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier      = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))

            // Birth date
            OutlinedTextField(
                value         = birthDate,
                onValueChange = {
                    birthDate = it
                    dateError = false
                },
                label         = { Text("Birth date (YYYY-MM-DD)") },
                singleLine    = true,
                isError       = dateError,
                supportingText = if (dateError) {{ Text("Use format YYYY-MM-DD, e.g. 1990-05-14") }} else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier      = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))

            // Numerology system
            Text(
                text  = "System",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = androidx.compose.ui.unit.TextUnit(1.5f, androidx.compose.ui.unit.TextUnitType.Sp),
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumerologySystem.entries.forEach { s ->
                    FilterChip(
                        selected  = system == s.name,
                        onClick   = { system = s.name },
                        label     = { Text(s.name.lowercase().replaceFirstChar { it.uppercase() }) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Y-rule
            Text(
                text  = "Y treated as",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = androidx.compose.ui.unit.TextUnit(1.5f, androidx.compose.ui.unit.TextUnitType.Sp),
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    YRule.AUTO         to "Auto",
                    YRule.ALWAYS_VOWEL to "Always vowel",
                    YRule.NEVER_VOWEL  to "Never vowel",
                ).forEach { (rule, label) ->
                    FilterChip(
                        selected = yRule == rule.name,
                        onClick  = { yRule = rule.name },
                        label    = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    if (!isValidDate(birthDate)) { dateError = true; return@Button }
                    vm.finish(name, birthDate, system, yRule)
                },
                enabled  = name.isNotBlank() && birthDate.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Calculate my numbers")
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text  = "Numerology is for reflection and self-discovery. It is not predictive and makes no guarantees about events, health, or finances.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun isValidDate(s: String): Boolean {
    return try {
        java.time.LocalDate.parse(s)
        true
    } catch (_: Exception) {
        false
    }
}

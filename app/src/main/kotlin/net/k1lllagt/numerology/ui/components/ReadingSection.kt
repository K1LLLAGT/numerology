package net.k1lllagt.numerology.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import net.k1lllagt.numerology.ui.theme.CormorantGaramond
import net.k1lllagt.numerology.ui.theme.NumerisTheme
import net.k1lllagt.numerology.ui.theme.rememberReduceMotion

/**
 * Expandable section that shows an interpretation entry:
 * essence → reading paragraph → strengths / challenges chips → reflective question.
 *
 * State is preserved across recomposition via [rememberSaveable].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadingSection(
    title: String,
    number: Int,
    essence: String,
    reading: String,
    strengths: List<String>,
    challenges: List<String>,
    question: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
) {
    val reduceMotion = rememberReduceMotion()
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }

    val animSpec = if (reduceMotion) tween<Float>(0) else tween(220)
    val expandSpec = if (reduceMotion) tween<androidx.compose.ui.unit.IntSize>(0) else tween(220)

    Column(modifier = modifier.fillMaxWidth()) {
        // Header row — always visible, tap to expand
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClickLabel = if (expanded) "Collapse $title" else "Expand $title",
                ) { expanded = !expanded }
                .semantics { role = Role.Button }
                .padding(vertical = 16.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text  = number.toString(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = CormorantGaramond,
                        fontWeight = FontWeight.Medium,
                        color      = MaterialTheme.colorScheme.primary,
                    ),
                )
                if (!expanded) {
                    Text(
                        text  = essence,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = CormorantGaramond,
                            fontStyle  = FontStyle.Italic,
                        ),
                        color   = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            Icon(
                imageVector        = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint               = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier           = Modifier.size(24.dp),
            )
        }

        // Expanded content
        AnimatedVisibility(
            visible = expanded,
            enter   = expandVertically(expandSpec) + fadeIn(animSpec),
            exit    = shrinkVertically(expandSpec) + fadeOut(animSpec),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                // Essence
                Text(
                    text  = essence,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = CormorantGaramond,
                        fontStyle  = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                    ),
                    color    = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                    modifier = Modifier.padding(bottom = 12.dp),
                )

                // Reading paragraph
                Text(
                    text  = reading,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(Modifier.height(16.dp))

                // Strengths
                if (strengths.isNotEmpty()) {
                    Text(
                        text  = "STRENGTHS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        letterSpacing = androidx.compose.ui.unit.TextUnit(
                            value = 1.5f,
                            type  = androidx.compose.ui.unit.TextUnitType.Sp,
                        ),
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(8.dp),
                    ) {
                        strengths.forEach { s ->
                            FilterChip(
                                selected = false,
                                onClick  = {},
                                label    = { Text(s, style = MaterialTheme.typography.labelMedium) },
                                colors   = FilterChipDefaults.filterChipColors(
                                    containerColor         = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                                    labelColor             = MaterialTheme.colorScheme.onTertiaryContainer,
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                ),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                // Challenges
                if (challenges.isNotEmpty()) {
                    Text(
                        text  = "CHALLENGES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        letterSpacing = androidx.compose.ui.unit.TextUnit(
                            value = 1.5f,
                            type  = androidx.compose.ui.unit.TextUnitType.Sp,
                        ),
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(8.dp),
                    ) {
                        challenges.forEach { c ->
                            FilterChip(
                                selected = false,
                                onClick  = {},
                                label    = { Text(c, style = MaterialTheme.typography.labelMedium) },
                                colors   = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                    labelColor     = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                // Reflective question
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text  = "REFLECT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                            letterSpacing = androidx.compose.ui.unit.TextUnit(
                                value = 1.5f,
                                type  = androidx.compose.ui.unit.TextUnitType.Sp,
                            ),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text  = question,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = CormorantGaramond,
                                fontStyle  = FontStyle.Italic,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(horizontal = 0.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Preview(showBackground = true, backgroundColor = 0xFF0E0E16)
@Composable
private fun ReadingSectionPreview() {
    NumerisTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ReadingSection(
                title      = "Life Path",
                number     = 8,
                essence    = "Mastery, authority, and the wisdom to use power in service of something larger.",
                reading    = "Your life moves through cycles of ambition and power — acquiring, losing, and reconfiguring material and social resources in ways that test both your capability and your character.",
                strengths  = listOf("Ambition", "Strategic thinking", "Resilience"),
                challenges = listOf("Difficulty delegating", "Using achievement to measure worth"),
                question   = "If you removed achievement from the picture, how would you know that you are living well?",
                initiallyExpanded = true,
                modifier   = Modifier.padding(16.dp),
            )
        }
    }
}

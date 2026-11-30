package net.k1lllagt.numerology.ui.screens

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.k1lllagt.numerology.engine.InterpretationRole
import net.k1lllagt.numerology.engine.NumerologyCalculator
import net.k1lllagt.numerology.engine.NumerologyReading
import net.k1lllagt.numerology.engine.Pinnacle
import net.k1lllagt.numerology.ui.components.NumberCard
import net.k1lllagt.numerology.ui.components.NumerisTopBar
import net.k1lllagt.numerology.ui.components.ReadingSection
import net.k1lllagt.numerology.ui.theme.CormorantGaramond
import net.k1lllagt.numerology.ui.viewmodel.ReadingUiState
import net.k1lllagt.numerology.ui.viewmodel.ReadingViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(
    profileId: Long,
    onNavigateUp: () -> Unit,
    vm: ReadingViewModel = koinViewModel(parameters = { parametersOf(profileId) }),
) {
    val uiState by vm.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        topBar = {
            NumerisTopBar(
                title          = when (val s = uiState) {
                    is ReadingUiState.Success -> s.profile.name
                    else                     -> "Reading"
                },
                onNavigateUp   = onNavigateUp,
                scrollBehavior = scrollBehavior,
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { innerPadding ->
        when (val s = uiState) {
            is ReadingUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            is ReadingUiState.Error -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { Text(s.message, color = MaterialTheme.colorScheme.error) }

            is ReadingUiState.Success -> ReadingContent(
                state       = s,
                getInterp   = { n, r -> vm.getInterpretation(n, r) },
                contentPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun ReadingContent(
    state: ReadingUiState.Success,
    getInterp: (Int, InterpretationRole) -> net.k1lllagt.numerology.engine.InterpretationEntry?,
    contentPadding: PaddingValues,
) {
    val r = state.reading
    val names = r.nameNumbers
    val dates = r.dateNumbers

    LazyColumn(
        contentPadding      = contentPadding,
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        // ── Hero card ─────────────────────────────────────────────────────────
        item {
            val lpInterp = dates?.let { getInterp(it.lifePath, InterpretationRole.LIFE_PATH) }
            Column(
                modifier            = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (dates != null) {
                    NumberCard(
                        number     = dates.lifePath,
                        label      = "Life Path",
                        subtitle   = lpInterp?.essence,
                        isMaster   = dates.lifePathIsMaster,
                        karmicDebt = dates.lifePathKarmicDebt,
                    )
                } else {
                    val exInterp = getInterp(names.expression, InterpretationRole.EXPRESSION)
                    NumberCard(
                        number   = names.expression,
                        label    = "Expression",
                        subtitle = exInterp?.essence,
                        isMaster = false,
                    )
                }
            }
        }

        // ── Daily / personal year ──────────────────────────────────────────
        if (dates != null && state.profile.birthDate.isNotEmpty()) {
            item {
                DailySection(
                    reading        = r,
                    today          = state.today,
                    birthDateStr   = state.profile.birthDate,
                    getInterp      = getInterp,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }

        // ── Core numbers ──────────────────────────────────────────────────────
        item {
            SectionHeader("Core Numbers")
        }

        if (dates != null) {
            item {
                val interp = getInterp(dates.lifePath, InterpretationRole.LIFE_PATH)
                ReadingSection(
                    title      = "Life Path",
                    number     = dates.lifePath,
                    essence    = interp?.essence ?: "",
                    reading    = interp?.reading ?: "",
                    strengths  = interp?.strengths ?: emptyList(),
                    challenges = interp?.challenges ?: emptyList(),
                    question   = interp?.question ?: "",
                    modifier   = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        item {
            val interp = getInterp(names.expression, InterpretationRole.EXPRESSION)
            ReadingSection(
                title      = "Expression",
                number     = names.expression,
                essence    = interp?.essence ?: "",
                reading    = interp?.reading ?: "",
                strengths  = interp?.strengths ?: emptyList(),
                challenges = interp?.challenges ?: emptyList(),
                question   = interp?.question ?: "",
                modifier   = Modifier.padding(horizontal = 16.dp),
            )
        }
        item {
            val interp = getInterp(names.soulUrge, InterpretationRole.SOUL_URGE)
            ReadingSection(
                title      = "Soul Urge",
                number     = names.soulUrge,
                essence    = interp?.essence ?: "",
                reading    = interp?.reading ?: "",
                strengths  = interp?.strengths ?: emptyList(),
                challenges = interp?.challenges ?: emptyList(),
                question   = interp?.question ?: "",
                modifier   = Modifier.padding(horizontal = 16.dp),
            )
        }
        item {
            val interp = getInterp(names.personality, InterpretationRole.PERSONALITY)
            ReadingSection(
                title      = "Personality",
                number     = names.personality,
                essence    = interp?.essence ?: "",
                reading    = interp?.reading ?: "",
                strengths  = interp?.strengths ?: emptyList(),
                challenges = interp?.challenges ?: emptyList(),
                question   = interp?.question ?: "",
                modifier   = Modifier.padding(horizontal = 16.dp),
            )
        }

        if (dates != null) {
            item {
                val interp = getInterp(dates.birthday, InterpretationRole.BIRTHDAY)
                ReadingSection(
                    title      = "Birthday",
                    number     = dates.birthday,
                    essence    = interp?.essence ?: "",
                    reading    = interp?.reading ?: "",
                    strengths  = interp?.strengths ?: emptyList(),
                    challenges = interp?.challenges ?: emptyList(),
                    question   = interp?.question ?: "",
                    modifier   = Modifier.padding(horizontal = 16.dp),
                )
            }
            item {
                val interp = getInterp(dates.attitude, InterpretationRole.ATTITUDE)
                ReadingSection(
                    title      = "Attitude",
                    number     = dates.attitude,
                    essence    = interp?.essence ?: "",
                    reading    = interp?.reading ?: "",
                    strengths  = interp?.strengths ?: emptyList(),
                    challenges = interp?.challenges ?: emptyList(),
                    question   = interp?.question ?: "",
                    modifier   = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        r.maturity?.let { maturity ->
            item {
                val interp = getInterp(maturity, InterpretationRole.MATURITY)
                ReadingSection(
                    title      = "Maturity",
                    number     = maturity,
                    essence    = interp?.essence ?: "",
                    reading    = interp?.reading ?: "",
                    strengths  = interp?.strengths ?: emptyList(),
                    challenges = interp?.challenges ?: emptyList(),
                    question   = interp?.question ?: "",
                    modifier   = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        // ── Pinnacles ─────────────────────────────────────────────────────────
        if (dates != null) {
            item { SectionHeader("Pinnacles & Challenges") }
            item {
                PinnacleTimeline(
                    pinnacles   = dates.pinnacles,
                    challenges  = dates.challenges,
                    today       = state.today,
                    birthYear   = java.time.LocalDate.parse(state.profile.birthDate).year,
                    getInterp   = getInterp,
                    modifier    = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        // ── Name details ──────────────────────────────────────────────────────
        item { SectionHeader("Name Details") }
        item {
            NameDetailsSection(
                reading  = r,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        item { Spacer(Modifier.height(32.dp)) }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text  = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
    )
}

@Composable
private fun DailySection(
    reading: NumerologyReading,
    today: LocalDate,
    birthDateStr: String,
    getInterp: (Int, InterpretationRole) -> net.k1lllagt.numerology.engine.InterpretationEntry?,
) {
    val birthDate = runCatching { LocalDate.parse(birthDateStr) }.getOrNull() ?: return
    val py = NumerologyCalculator.personalYear(birthDate, today.year)
    val pm = NumerologyCalculator.personalMonth(birthDate, today.year, today.monthValue)
    val pd = NumerologyCalculator.personalDay(birthDate, today.year, today.monthValue, today.dayOfMonth)
    val pyInterp = getInterp(py, InterpretationRole.PERSONAL_YEAR)

    Surface(
        color    = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text  = "TODAY · ${today.month.name.take(3)} ${today.dayOfMonth}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.5.sp,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                CycleNumber(label = "Personal Year",  number = py)
                CycleNumber(label = "Personal Month", number = pm)
                CycleNumber(label = "Personal Day",   number = pd)
            }
            if (pyInterp != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text  = pyInterp.essence,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = CormorantGaramond,
                        fontStyle  = FontStyle.Italic,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CycleNumber(label: String, number: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text  = number.toString(),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = CormorantGaramond,
                fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text  = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PinnacleTimeline(
    pinnacles: List<Pinnacle>,
    challenges: List<Int>,
    today: LocalDate,
    birthYear: Int,
    getInterp: (Int, InterpretationRole) -> net.k1lllagt.numerology.engine.InterpretationEntry?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        pinnacles.forEachIndexed { i, p ->
            val ageNow  = today.year - birthYear
            val endAge  = p.endAge
            val isCurrent = ageNow >= p.startAge && (endAge == null || ageNow < endAge)
            val challenge = challenges.getOrNull(i)

            Surface(
                shape    = MaterialTheme.shapes.medium,
                color    = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                           else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val endAgeStr = p.endAge?.toString() ?: "∞"
                        Text(
                            text  = "Pinnacle ${i + 1}  •  ages ${p.startAge}–$endAgeStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (isCurrent) Text(
                            text  = "YOU ARE HERE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(4.dp))
                        val interp = getInterp(p.number, InterpretationRole.PINNACLE)
                        if (interp != null) {
                            Text(
                                text  = interp.essence,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = CormorantGaramond,
                                    fontStyle  = FontStyle.Italic,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text  = p.number.toString(),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = CormorantGaramond,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (challenge != null) {
                            Text(
                                text  = "Ch. $challenge",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NameDetailsSection(
    reading: NumerologyReading,
    modifier: Modifier = Modifier,
) {
    val names = reading.nameNumbers
    Column(modifier = modifier) {
        DetailRow("Balance",     reading.balance.toString())
        DetailRow("Cornerstone", names.cornerstone.toString())
        DetailRow("Capstone",    names.capstone.toString())
        names.firstVowelValue?.let { DetailRow("First vowel", it.toString()) }

        val planes = names.planes
        Spacer(Modifier.height(12.dp))
        Text(
            text  = "PLANES OF EXPRESSION",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.5.sp,
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PlaneItem("Mental",    planes.mental)
            PlaneItem("Physical",  planes.physical)
            PlaneItem("Emotional", planes.emotional)
            PlaneItem("Intuitive", planes.intuitive)
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PlaneItem(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text  = value.toString(),
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = CormorantGaramond),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text  = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

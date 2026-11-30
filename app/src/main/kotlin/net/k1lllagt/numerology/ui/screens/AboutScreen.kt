package net.k1lllagt.numerology.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.k1lllagt.numerology.BuildConfig
import net.k1lllagt.numerology.ui.components.NumerisTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onNavigateUp: () -> Unit) {
    Scaffold(
        topBar = { NumerisTopBar(title = "About Numeris", onNavigateUp = onNavigateUp) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Text(
                text  = "Numeris",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text  = "Version ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(24.dp))
            SectionHead("What this app is")
            Spacer(Modifier.height(8.dp))
            BodyText(
                "Numeris is a personal reflection tool. It applies numerological systems — " +
                "Pythagorean and Chaldean — to names and birth dates and presents the results " +
                "as a lens for self-exploration, not as fact or prophecy."
            )

            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(20.dp))

            SectionHead("Disclaimer")
            Spacer(Modifier.height(8.dp))
            BodyText(
                "Numeris is for entertainment and personal reflection only. The readings it " +
                "produces are not predictions, guarantees, or advice of any kind — medical, " +
                "legal, financial, psychological, or otherwise."
            )
            Spacer(Modifier.height(10.dp))
            BodyText(
                "Numbers and interpretations are drawn from established numerological traditions " +
                "and are presented as one possible way of thinking about patterns in a name or " +
                "date. They say nothing definitive about your future, your personality, or your " +
                "relationships."
            )
            Spacer(Modifier.height(10.dp))
            BodyText(
                "If you are experiencing difficulties, please speak with a qualified professional."
            )

            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(20.dp))

            SectionHead("Privacy")
            Spacer(Modifier.height(8.dp))
            BodyText(
                "Numeris collects no data. Everything you enter — names, birth dates, settings — " +
                "stays on your device and is never transmitted anywhere. The app requires no " +
                "internet connection and requests no network permission."
            )
            Spacer(Modifier.height(10.dp))
            BodyText(
                "You can delete all stored data at any time from Settings → Data → Delete all data."
            )

            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(20.dp))

            SectionHead("Open-source licences")
            Spacer(Modifier.height(8.dp))
            BodyText(
                "Numeris is built on Jetpack Compose, Room, DataStore, WorkManager, Glance, " +
                "Koin, and the Coroutines library — all under the Apache 2.0 licence. " +
                "Fonts: Cormorant Garamond (SIL OFL 1.1) by Christian Thalmann; " +
                "DM Sans (SIL OFL 1.1) by Colophon Foundry."
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionHead(text: String) {
    Text(
        text  = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun BodyText(text: String) {
    Text(
        text  = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

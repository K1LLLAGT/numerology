package net.k1lllagt.numerology.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.k1lllagt.numerology.ui.theme.CormorantGaramond
import net.k1lllagt.numerology.ui.theme.NumerisTheme

/**
 * Composable that renders a shareable reading card — displayed in-screen and
 * also used as the source for [renderToBitmap].
 *
 * Layout is fixed-width (360 dp equivalent) so that the bitmap output is
 * consistent regardless of the host screen width.
 */
@Composable
fun ShareCard(
    name: String,
    primaryLabel: String,
    primaryNumber: Int,
    secondaryRows: List<Pair<String, Int>> = emptyList(),
    essenceText: String = "",
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // App brand mark
            Text(
                text  = "NUMERIS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 3.sp,
            )

            Spacer(Modifier.height(20.dp))

            // Name
            Text(
                text  = name,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = CormorantGaramond,
                    fontWeight = FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(24.dp))

            // Primary hero number
            Text(
                text  = primaryNumber.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = CormorantGaramond,
                    fontWeight = FontWeight.Normal,
                    fontSize   = 80.sp,
                ),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text  = primaryLabel.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 2.sp,
            )

            if (essenceText.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text  = essenceText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = CormorantGaramond,
                        fontStyle  = FontStyle.Italic,
                    ),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                )
            }

            if (secondaryRows.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    secondaryRows.forEach { (label, number) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text  = number.toString(),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = CormorantGaramond,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text  = label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.5.sp,
                            )
                        }
                        if (label != secondaryRows.last().first) {
                            Spacer(Modifier.width(8.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Footer rule
            androidx.compose.material3.HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text  = "numeris.app",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Renders [ShareCard] into a [Bitmap] off-screen for sharing via FileProvider.
 *
 * Must be called from the main thread. The returned bitmap is 1080 px wide at
 * 3× density (matches a 360 dp card width).
 */
fun renderShareCardToBitmap(
    context: Context,
    name: String,
    primaryLabel: String,
    primaryNumber: Int,
    secondaryRows: List<Pair<String, Int>> = emptyList(),
    essenceText: String = "",
): Bitmap {
    val widthPx  = 1080
    val density  = 3f

    val composeView = ComposeView(context).apply {
        setContent {
            NumerisTheme {
                ShareCard(
                    name           = name,
                    primaryLabel   = primaryLabel,
                    primaryNumber  = primaryNumber,
                    secondaryRows  = secondaryRows,
                    essenceText    = essenceText,
                    modifier       = Modifier.size((widthPx / density).dp),
                )
            }
        }
    }

    // Force measure + layout at target size
    val widthSpec  = View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY)
    val heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
    composeView.measure(widthSpec, heightSpec)
    composeView.layout(0, 0, composeView.measuredWidth, composeView.measuredHeight)

    val bitmap = Bitmap.createBitmap(
        composeView.measuredWidth,
        composeView.measuredHeight,
        Bitmap.Config.ARGB_8888,
    )
    val canvas = Canvas(bitmap)
    composeView.draw(canvas)
    return bitmap
}

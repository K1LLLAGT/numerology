package net.k1lllagt.numerology.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import net.k1lllagt.numerology.MainActivity
import net.k1lllagt.numerology.engine.reduce
import net.k1lllagt.numerology.ui.theme.NumerisDarkColorScheme
import net.k1lllagt.numerology.ui.theme.NumerisLightColorScheme
import java.time.LocalDate

class NumerisWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today    = LocalDate.now()
        val dayNum   = reduce(today.monthValue + today.dayOfMonth + today.year)
        val dateStr  = "${today.month.name.take(3)} ${today.dayOfMonth}"

        provideContent {
            val colors = ColorProviders(
                light = NumerisLightColorScheme,
                dark  = NumerisDarkColorScheme,
            )

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(colors.surface)
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text  = dayNum.toString(),
                        style = TextStyle(
                            color      = colors.primary,
                            fontSize   = 36.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                    Text(
                        text  = "universal day",
                        style = TextStyle(
                            color    = colors.onSurfaceVariant,
                            fontSize = 10.sp,
                        ),
                    )
                    Text(
                        text  = dateStr,
                        style = TextStyle(
                            color    = colors.onSurfaceVariant,
                            fontSize = 10.sp,
                        ),
                    )
                }
            }
        }
    }
}

class NumerisWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = NumerisWidget()
}

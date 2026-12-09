package com.example.goldliquidwidget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.util.Locale

class GoldLiquidWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = MarketRepository(context)
        val prefs = repo.loadPrefs()
        val snapshot = repo.fetchLatestSnapshot()

        provideContent {
            IndexWidgetContent(
                snapshot = snapshot,
                prefs = prefs
            )
        }
    }
}

@Composable
private fun IndexWidgetContent(
    snapshot: MarketSnapshot,
    prefs: WidgetPrefs
) {
    val glassSurface = Color(0xFF141B2D).copy(alpha = prefs.glassAlpha.coerceIn(0.35f, 0.95f))
    val accentGold = Color(0xFFF5C451)
    val textPrimary = Color(0xFFF8FAFC)
    val textSecondary = Color(0xFFCBD5E1)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(glassSurface))
            .clickable(actionStartActivity<MainActivity>())
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Index",
                    style = TextStyle(
                        color = ColorProvider(accentGold),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = snapshot.updatedAtLabel,
                    style = TextStyle(
                        color = ColorProvider(textSecondary),
                        fontSize = 11.sp
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Text(
                text = String.format(Locale.US, "21K: %.0f EGP", snapshot.goldGram21Egp),
                style = TextStyle(
                    color = ColorProvider(textPrimary),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Text(
                text = String.format(Locale.US, "Oz: $%.1f", snapshot.goldOunceUsd),
                style = TextStyle(
                    color = ColorProvider(textSecondary),
                    fontSize = 12.sp
                )
            )

            if (prefs.showUsdRate) {
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = String.format(Locale.US, "USD/EGP: %.2f", snapshot.usdToEgp),
                    style = TextStyle(
                        color = ColorProvider(textPrimary),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}

class GoldLiquidWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GoldLiquidWidget()
}

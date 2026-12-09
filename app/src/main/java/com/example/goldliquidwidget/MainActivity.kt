package com.example.goldliquidwidget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = MarketRepository(this)
        val initialPrefs = repo.loadPrefs()
        GoldUpdateWorker.schedule(this, initialPrefs.refreshMinutes)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                IndexHomeScreen(
                    repo = repo,
                    initialPrefs = initialPrefs
                )
            }
        }
    }
}

@Composable
private fun IndexHomeScreen(
    repo: MarketRepository,
    initialPrefs: WidgetPrefs
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var refreshMinutes by remember { mutableIntStateOf(initialPrefs.refreshMinutes) }
    var glassAlpha by remember { mutableFloatStateOf(initialPrefs.glassAlpha) }
    var showUsdRate by remember { mutableStateOf(initialPrefs.showUsdRate) }
    var statusMessage by remember { mutableStateOf("Liquid Glass Engine Ready") }

    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0B1020),
            Color(0xFF131D36),
            Color(0xFF0A0F1C)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Index",
                color = Color(0xFFF5C451),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Market prices, charts, economic news & optional home widget",
                color = Color(0xFFCBD5E1),
                fontSize = 13.sp
            )

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E293B).copy(alpha = 0.65f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Gold & Exchange Overview",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Gold 21K: 3,720 EGP  •  Gold Oz: $2,650.0",
                        color = Color(0xFFF8FAFC),
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "USD/EGP: 49.50",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E293B).copy(alpha = 0.65f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Widget & Sync Settings",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = String.format(Locale.US, "Glass Opacity: %.0f%%", glassAlpha * 100),
                        color = Color(0xFFE2E8F0),
                        fontSize = 13.sp
                    )
                    Slider(
                        value = glassAlpha,
                        onValueChange = { glassAlpha = it },
                        valueRange = 0.35f..0.95f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Show USD/EGP on Widget",
                            color = Color(0xFFE2E8F0),
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = showUsdRate,
                            onCheckedChange = { showUsdRate = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(15, 30, 60).forEach { mins ->
                            Button(
                                onClick = { refreshMinutes = mins }
                            ) {
                                Text(text = "${mins}m")
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    repo.savePrefs(
                        WidgetPrefs(
                            refreshMinutes = refreshMinutes,
                            glassAlpha = glassAlpha,
                            showUsdRate = showUsdRate
                        )
                    )
                    GoldUpdateWorker.schedule(context, refreshMinutes)
                    scope.launch {
                        statusMessage = "Saved (${refreshMinutes}m) — updating widget..."
                        GoldLiquidWidget().updateAll(context)
                        statusMessage = "Synced (${refreshMinutes}m)"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Save & Sync Widget")
            }

            Text(
                text = statusMessage,
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )
        }
    }
}

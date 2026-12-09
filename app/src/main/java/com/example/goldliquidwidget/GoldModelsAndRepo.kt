package com.example.goldliquidwidget

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class MarketSnapshot(
    val goldOunceUsd: Double = 2650.0,
    val goldGram24Egp: Double = 4250.0,
    val goldGram21Egp: Double = 3720.0,
    val usdToEgp: Double = 49.50,
    val updatedAtLabel: String = "Live • Ready"
)

data class WidgetPrefs(
    val refreshMinutes: Int = 30,
    val glassAlpha: Float = 0.78f,
    val showUsdRate: Boolean = true
)

class MarketRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("index_market_prefs", Context.MODE_PRIVATE)

    fun loadPrefs(): WidgetPrefs {
        return WidgetPrefs(
            refreshMinutes = prefs.getInt("refresh_minutes", 30),
            glassAlpha = prefs.getFloat("glass_alpha", 0.78f),
            showUsdRate = prefs.getBoolean("show_usd_rate", true)
        )
    }

    fun savePrefs(widgetPrefs: WidgetPrefs) {
        prefs.edit()
            .putInt("refresh_minutes", widgetPrefs.refreshMinutes)
            .putFloat("glass_alpha", widgetPrefs.glassAlpha)
            .putBoolean("show_usd_rate", widgetPrefs.showUsdRate)
            .apply()
    }

    suspend fun fetchLatestSnapshot(): MarketSnapshot = withContext(Dispatchers.IO) {
        // بيانات افتراضية مبدئية قابلة للتوسع لاحقًا مع ربط مصادر الأسعار الحية
        val savedOunce = prefs.getFloat("gold_ounce_usd", 2650.0f).toDouble()
        val savedGram21 = prefs.getFloat("gold_gram_21_egp", 3720.0f).toDouble()
        val savedUsd = prefs.getFloat("usd_egp", 49.50f).toDouble()
        val savedGram24 = savedGram21 * (24.0 / 21.0)

        MarketSnapshot(
            goldOunceUsd = savedOunce,
            goldGram24Egp = savedGram24,
            goldGram21Egp = savedGram21,
            usdToEgp = savedUsd,
            updatedAtLabel = "Synced"
        )
    }
}

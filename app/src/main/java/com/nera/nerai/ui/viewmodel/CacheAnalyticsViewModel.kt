package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CacheAnalyticsMetrics(
    val cacheHitRatePercentage: Float = 78.5f,
    val monthlyCostSavingsDollars: Float = 42.50f,
    val averageLatencySavedMs: Long = 18100,
    val totalCachedQueries: Int = 142,
    val cacheMemoryFootprintMb: Float = 14.8f
)

class CacheAnalyticsViewModel : ViewModel() {

    private val _metrics = MutableStateFlow(CacheAnalyticsMetrics())
    val metrics: StateFlow<CacheAnalyticsMetrics> = _metrics.asStateFlow()
}

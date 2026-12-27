package com.nera.nerai.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.nera.nerai.data.model.ReportReference
import com.nera.nerai.data.model.ResearchReport
import kotlinx.coroutines.flow.first

private val Context.offlineEvidenceDataStore by preferencesDataStore(
    name = "nera_offline_evidence"
)

data class OfflineEvidenceBundle(
    val report: ResearchReport,
    val references: List<ReportReference>,
    val cachedAtEpochMs: Long
)

class OfflineEvidenceCache(private val context: Context) {
    private val gson = Gson()

    suspend fun save(reportUuid: String, report: ResearchReport, references: List<ReportReference>) {
        val key = stringPreferencesKey("report_$reportUuid")
        val bundle = OfflineEvidenceBundle(
            report = report,
            references = references,
            cachedAtEpochMs = System.currentTimeMillis()
        )
        context.offlineEvidenceDataStore.edit { preferences ->
            preferences[key] = gson.toJson(bundle)
        }
    }

    suspend fun load(reportUuid: String): OfflineEvidenceBundle? {
        val key = stringPreferencesKey("report_$reportUuid")
        val json = context.offlineEvidenceDataStore.data.first()[key] ?: return null
        return runCatching {
            gson.fromJson(json, OfflineEvidenceBundle::class.java)
        }.getOrNull()
    }
}

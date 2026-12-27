package com.nera.nerai.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.nera.nerai.data.model.ClaimReview
import kotlinx.coroutines.flow.first

private val Context.claimReviewDataStore by preferencesDataStore(
    name = "nera_claim_reviews"
)

class ClaimReviewCache(private val context: Context) {
    private val gson = Gson()

    suspend fun loadAll(): Map<String, ClaimReview> {
        val preferences = context.claimReviewDataStore.data.first()
        return preferences.asMap()
            .mapNotNull { (key, value) ->
                if (!key.name.startsWith("finding_") || value !is String) {
                    null
                } else {
                    runCatching {
                        val findingUuid = key.name.removePrefix("finding_")
                        val review = gson.fromJson(value, ClaimReview::class.java)
                        findingUuid to review
                    }.getOrNull()
                }
            }
            .toMap()
    }

    suspend fun save(review: ClaimReview) {
        val key = stringPreferencesKey("finding_${review.findingUuid}")
        context.claimReviewDataStore.edit { preferences ->
            preferences[key] = gson.toJson(review)
        }
    }
}

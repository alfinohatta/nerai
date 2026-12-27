package com.nera.nerai.data.model

import com.google.gson.annotations.SerializedName

enum class FeedbackCategory(val label: String) {
    @SerializedName("accuracy") ACCURACY("Accuracy"),
    @SerializedName("source_quality") SOURCE_QUALITY("Source Quality"),
    @SerializedName("completeness") COMPLETENESS("Completeness"),
    @SerializedName("readability") READABILITY("Readability"),
    @SerializedName("other") OTHER("Other")
}

data class FeedbackRequest(
    val rating: Int, // 1 to 5
    @SerializedName("feedback_text") val feedbackText: String? = null,
    @SerializedName("feedback_category") val feedbackCategory: String = "readability"
)

data class UserFeedback(
    val id: Long? = null,
    val uuid: String,
    @SerializedName("user_id") val userId: Long? = null,
    @SerializedName("report_id") val reportId: Long? = null,
    val rating: Int,
    @SerializedName("feedback_text") val feedbackText: String? = null,
    @SerializedName("feedback_category") val feedbackCategory: FeedbackCategory = FeedbackCategory.READABILITY,
    @SerializedName("created_at") val createdAt: String? = null
)

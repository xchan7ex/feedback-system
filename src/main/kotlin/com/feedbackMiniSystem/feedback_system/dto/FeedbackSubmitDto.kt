package com.feedbackMiniSystem.feedback_system.dto

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull

data class FeedbackSubmitDto(
    @field:NotNull(message = "Rating must be provided")
    @field:Min(value = 1, message = "Rating must be at least 1")
    @field:Max(value = 5, message = "Rating must be at most 5")
    val rating: Int
)

data class PublicFeedbackViewDto(
    val id: String,
    val enterpriseId: String,
    val status: String,
    val config: FeedbackFormConfigDto?
)

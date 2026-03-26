package com.feedbackMiniSystem.feedback_system.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class FeedbackFormConfigDto(
    @field:NotBlank(message = "headerText is required")
    @field:Size(max = 100, message = "headerText cannot exceed 100 characters")
    val headerText: String,

    @field:NotBlank(message = "headerDescription is required")
    @field:Size(max = 255, message = "headerDescription cannot exceed 255 characters")
    val headerDescription: String,

    @field:NotBlank(message = "footerText is required")
    @field:Size(max = 100, message = "footerText cannot exceed 100 characters")
    val footerText: String,

    @field:Size(min = 5, max = 5, message = "ratingLabels must contain exactly 5 items")
    val ratingLabels: List<@NotBlank(message = "Rating label cannot be blank") String>,

    @field:NotBlank(message = "thankYouText is required")
    @field:Size(max = 200, message = "thankYouText cannot exceed 200 characters")
    val thankYouText: String,

    @field:NotBlank(message = "invalidReplyText is required")
    @field:Size(max = 200, message = "invalidReplyText cannot exceed 200 characters")
    val invalidReplyText: String,

    @field:NotBlank(message = "expiredReplyText is required")
    @field:Size(max = 200, message = "expiredReplyText cannot exceed 200 characters")
    val expiredReplyText: String,

    val skipForChannels: List<@NotBlank(message = "Channel name cannot be blank") String> = emptyList()
)

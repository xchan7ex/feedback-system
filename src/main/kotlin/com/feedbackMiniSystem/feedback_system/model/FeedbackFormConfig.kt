package com.feedbackMiniSystem.feedback_system.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "feedback_form_configs")
data class FeedbackFormConfig(
    @Id
    val id: String? = null,
    
    @Indexed(unique = true)
    val enterpriseId: String,
    
    val headerText: String,
    val headerDescription: String,
    val footerText: String,
    
    val ratingLabels: List<String>,
    
    val thankYouText: String,
    val invalidReplyText: String,
    val expiredReplyText: String,
    
    val skipForChannels: List<String>
)

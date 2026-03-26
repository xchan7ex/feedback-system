package com.feedbackMiniSystem.feedback_system.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

enum class FeedbackStatus {
    PENDING, RESPONDED, EXPIRED
}

@Document(collection = "feedback_requests")
data class FeedbackRequest(
    @Id
    val id: String,
    
    val enterpriseId: String,
    val customerId: String,
    val channel: String,
    
    var status: FeedbackStatus = FeedbackStatus.PENDING,
    var rating: Int? = null,
    
    val createdAt: Instant = Instant.now(),
    val expiresAt: Instant,
    var respondedAt: Instant? = null
)

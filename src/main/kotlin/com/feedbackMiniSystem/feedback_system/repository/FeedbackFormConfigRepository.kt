package com.feedbackMiniSystem.feedback_system.repository

import com.feedbackMiniSystem.feedback_system.model.FeedbackFormConfig
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface FeedbackFormConfigRepository : MongoRepository<FeedbackFormConfig, String> {
    fun findByEnterpriseId(enterpriseId: String): FeedbackFormConfig?
}

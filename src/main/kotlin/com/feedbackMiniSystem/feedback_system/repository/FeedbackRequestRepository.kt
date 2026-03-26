package com.feedbackMiniSystem.feedback_system.repository

import com.feedbackMiniSystem.feedback_system.model.FeedbackRequest
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface FeedbackRequestRepository : MongoRepository<FeedbackRequest, String>

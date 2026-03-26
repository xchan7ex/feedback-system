package com.feedbackMiniSystem.feedback_system.component

import com.feedbackMiniSystem.feedback_system.model.Enterprise
import com.feedbackMiniSystem.feedback_system.model.FeedbackFormConfig
import com.feedbackMiniSystem.feedback_system.model.FeedbackRequest
import com.feedbackMiniSystem.feedback_system.model.FeedbackStatus
import com.feedbackMiniSystem.feedback_system.repository.EnterpriseRepository
import com.feedbackMiniSystem.feedback_system.repository.FeedbackFormConfigRepository
import com.feedbackMiniSystem.feedback_system.repository.FeedbackRequestRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import java.time.Instant
import java.time.temporal.ChronoUnit

@Component
class DataLoader(
    private val enterpriseRepository: EnterpriseRepository,
    private val configRepository: FeedbackFormConfigRepository,
    private val requestRepository: FeedbackRequestRepository
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        // Clear existing data for a clean demo state
        enterpriseRepository.deleteAll()
        configRepository.deleteAll()
        requestRepository.deleteAll()

        // 1. Create a demo Enterprise
        val enterprise = Enterprise(id = "ent-demo-123", name = "Acme Corp")
        enterpriseRepository.save(enterprise)

        // 2. Create a demo Feedback Form Configuration
        val config = FeedbackFormConfig(
            id = "cfg-123",
            enterpriseId = enterprise.id,
            headerText = "Rate Your Chat Experience",
            headerDescription = "We value your feedback to improve our services.",
            footerText = "Powered by ChatbotPlatform",
            ratingLabels = listOf("Terrible", "Poor", "Okay", "Good", "Excellent"),
            thankYouText = "Thank you for sharing your feedback!",
            invalidReplyText = "Please select a valid rating between 1 and 5.",
            expiredReplyText = "Sorry, this feedback link has expired.",
            skipForChannels = listOf("WebChat")
        )
        configRepository.save(config)

        // 3. Create Demo Feedback Requests
        val now = Instant.now()
        
        // a) Valid, pending request
        val validRequest = FeedbackRequest(
            id = "req-valid-456",
            enterpriseId = enterprise.id,
            customerId = "cust-01",
            channel = "WhatsApp",
            status = FeedbackStatus.PENDING,
            expiresAt = now.plus(7, ChronoUnit.DAYS)
        )
        
        // b) Expired request
        val expiredRequest = FeedbackRequest(
            id = "req-expired-789",
            enterpriseId = enterprise.id,
            customerId = "cust-02",
            channel = "Messenger",
            status = FeedbackStatus.PENDING,
            expiresAt = now.minus(1, ChronoUnit.DAYS) // Expired yesterday
        )
        
        // c) Already responded request
        val respondedRequest = FeedbackRequest(
            id = "req-responded-012",
            enterpriseId = enterprise.id,
            customerId = "cust-03",
            channel = "Instagram",
            status = FeedbackStatus.RESPONDED,
            rating = 5,
            expiresAt = now.plus(7, ChronoUnit.DAYS),
            respondedAt = now.minus(2, ChronoUnit.DAYS)
        )
        
        requestRepository.saveAll(listOf(validRequest, expiredRequest, respondedRequest))
        
        println("===============================================")
        println("Seed Data Loaded Successfully!")
        println("Enterprise ID: \${enterprise.id}")
        println("Valid Request ID: \${validRequest.id}")
        println("Expired Request ID: \${expiredRequest.id}")
        println("Responded Request ID: \${respondedRequest.id}")
        println("===============================================")
    }
}

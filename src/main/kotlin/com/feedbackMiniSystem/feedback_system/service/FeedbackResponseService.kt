package com.feedbackMiniSystem.feedback_system.service

import com.feedbackMiniSystem.feedback_system.dto.FeedbackSubmitDto
import com.feedbackMiniSystem.feedback_system.dto.PublicFeedbackViewDto
import com.feedbackMiniSystem.feedback_system.model.FeedbackStatus
import com.feedbackMiniSystem.feedback_system.repository.FeedbackRequestRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class FeedbackResponseService(
    private val requestRepository: FeedbackRequestRepository,
    private val configService: FeedbackConfigService
) {

    fun getFeedbackRequestDetails(feedbackId: String): PublicFeedbackViewDto {
        val request = requestRepository.findById(feedbackId)
            .orElseThrow { IllegalArgumentException("Feedback request not found") }

        return try {
            val config = configService.getConfigForEnterprise(request.enterpriseId)
            
            // If request is expired but hasn't been updated in DB, we check here
            var status = request.status
            if (status == FeedbackStatus.PENDING && request.expiresAt.isBefore(Instant.now())) {
                status = FeedbackStatus.EXPIRED
            }

            PublicFeedbackViewDto(
                id = request.id,
                enterpriseId = request.enterpriseId,
                status = status.name,
                config = config
            )
        } catch (e: Exception) {
            // Config doesn't exist for enterprise
            PublicFeedbackViewDto(
                id = request.id,
                enterpriseId = request.enterpriseId,
                status = request.status.name,
                config = null
            )
        }
    }

    @Transactional
    fun submitFeedback(feedbackId: String, dto: FeedbackSubmitDto): Map<String, Any> {
        val request = requestRepository.findById(feedbackId)
            .orElseThrow { IllegalArgumentException("Feedback request not found") }

        if (request.status == FeedbackStatus.RESPONDED) {
            throw IllegalStateException("Feedback request has already been responded to")
        }

        if (request.status == FeedbackStatus.EXPIRED || request.expiresAt.isBefore(Instant.now())) {
            // Ensure DB accurately reflects expired status if we caught it lazily
            if (request.status != FeedbackStatus.EXPIRED) {
                request.status = FeedbackStatus.EXPIRED
                requestRepository.save(request)
            }
            throw IllegalStateException("Feedback request has expired")
        }
        
        // Custom validations could also check if the channel is in skipped channels
        // But the customer shouldn't probably get a feedback link for skipped channels anyway.

        request.rating = dto.rating
        request.status = FeedbackStatus.RESPONDED
        request.respondedAt = Instant.now()
        
        requestRepository.save(request)
        
        return mapOf(
            "success" to true,
            "message" to "Feedback submitted successfully"
        )
    }
}

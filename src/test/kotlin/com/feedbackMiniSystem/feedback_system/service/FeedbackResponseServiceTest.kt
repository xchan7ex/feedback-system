package com.feedbackMiniSystem.feedback_system.service

import com.feedbackMiniSystem.feedback_system.dto.FeedbackFormConfigDto
import com.feedbackMiniSystem.feedback_system.dto.FeedbackSubmitDto
import com.feedbackMiniSystem.feedback_system.model.FeedbackRequest
import com.feedbackMiniSystem.feedback_system.model.FeedbackStatus
import com.feedbackMiniSystem.feedback_system.repository.FeedbackRequestRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.*
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.*

class FeedbackResponseServiceTest {

    private val requestRepository = mock(FeedbackRequestRepository::class.java)
    private val configService = mock(FeedbackConfigService::class.java)
    private val responseService = FeedbackResponseService(requestRepository, configService)

    @Test
    fun `submitFeedback throws exception if already responded`() {
        val request = FeedbackRequest(
            id = "req-1",
            enterpriseId = "ent-1",
            customerId = "cust-1",
            channel = "WebChat",
            status = FeedbackStatus.RESPONDED,
            expiresAt = Instant.now().plus(1, ChronoUnit.DAYS)
        )

        `when`(requestRepository.findById("req-1")).thenReturn(Optional.of(request))

        val dto = FeedbackSubmitDto(rating = 4)

        val exception = assertThrows<IllegalStateException> {
            responseService.submitFeedback("req-1", dto)
        }
        assertEquals("Feedback request has already been responded to", exception.message)
    }

    @Test
    fun `submitFeedback throws exception if expired`() {
        val request = FeedbackRequest(
            id = "req-1",
            enterpriseId = "ent-1",
            customerId = "cust-1",
            channel = "WebChat",
            status = FeedbackStatus.PENDING,
            expiresAt = Instant.now().minus(1, ChronoUnit.DAYS)
        )

        `when`(requestRepository.findById("req-1")).thenReturn(Optional.of(request))

        val dto = FeedbackSubmitDto(rating = 4)

        val exception = assertThrows<IllegalStateException> {
            responseService.submitFeedback("req-1", dto)
        }
        assertEquals("Feedback request has expired", exception.message)
    }

    @Test
    fun `submitFeedback succeeds for valid request`() {
        val request = FeedbackRequest(
            id = "req-1",
            enterpriseId = "ent-1",
            customerId = "cust-1",
            channel = "WebChat",
            status = FeedbackStatus.PENDING,
            expiresAt = Instant.now().plus(1, ChronoUnit.DAYS)
        )

        `when`(requestRepository.findById("req-1")).thenReturn(Optional.of(request))

        val dto = FeedbackSubmitDto(rating = 4)
        val result = responseService.submitFeedback("req-1", dto)

        assertTrue(result["success"] as Boolean)
        assertEquals(FeedbackStatus.RESPONDED, request.status)
        assertEquals(4, request.rating)
        verify(requestRepository, times(1)).save(request)
    }
}

package com.feedbackMiniSystem.feedback_system.controller

import com.feedbackMiniSystem.feedback_system.dto.FeedbackSubmitDto
import com.feedbackMiniSystem.feedback_system.dto.PublicFeedbackViewDto
import com.feedbackMiniSystem.feedback_system.service.FeedbackResponseService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/public/feedback")
class PublicFeedbackController(
    private val responseService: FeedbackResponseService
) {

    @GetMapping("/{feedbackId}")
    fun getFeedbackPageDetails(@PathVariable feedbackId: String): ResponseEntity<PublicFeedbackViewDto> {
        return try {
            val details = responseService.getFeedbackRequestDetails(feedbackId)
            ResponseEntity.ok(details)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.notFound().build()
        }
    }

    @PostMapping("/{feedbackId}/respond")
    fun submitFeedback(
        @PathVariable feedbackId: String,
        @Valid @RequestBody dto: FeedbackSubmitDto
    ): ResponseEntity<Any> {
        return try {
            val response = responseService.submitFeedback(feedbackId, dto)
            ResponseEntity.ok(response)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.notFound().build()
        } catch (e: IllegalStateException) {
            // E.g. Already responded or expired
            ResponseEntity.status(HttpStatus.CONFLICT).body(mapOf("error" to (e.message ?: "Conflict")))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("error" to (e.message ?: "Bad Request")))
        }
    }
}

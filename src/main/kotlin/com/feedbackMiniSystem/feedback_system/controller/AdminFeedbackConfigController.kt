package com.feedbackMiniSystem.feedback_system.controller

import com.feedbackMiniSystem.feedback_system.dto.FeedbackFormConfigDto
import com.feedbackMiniSystem.feedback_system.service.FeedbackConfigService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/admin/enterprises")
class AdminFeedbackConfigController(
    private val feedbackConfigService: FeedbackConfigService
) {

    @GetMapping("/{enterpriseId}/session-feedback-form")
    fun getFeedbackConfig(@PathVariable enterpriseId: String): ResponseEntity<FeedbackFormConfigDto> {
        return try {
            val config = feedbackConfigService.getConfigForEnterprise(enterpriseId)
            ResponseEntity.ok(config)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.notFound().build()
        }
    }

    @PutMapping("/{enterpriseId}/session-feedback-form")
    fun updateFeedbackConfig(
        @PathVariable enterpriseId: String,
        @Valid @RequestBody dto: FeedbackFormConfigDto
    ): ResponseEntity<Any> {
        return try {
            val updated = feedbackConfigService.saveConfigForEnterprise(enterpriseId, dto)
            ResponseEntity.ok(updated)
        } catch (e: IllegalArgumentException) {
            // Using Map for cleaner error response
            ResponseEntity.badRequest().body(mapOf("error" to (e.message ?: "Invalid request")))
        }
    }
}

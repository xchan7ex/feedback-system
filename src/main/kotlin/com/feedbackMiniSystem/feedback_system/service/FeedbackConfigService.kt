package com.feedbackMiniSystem.feedback_system.service

import com.feedbackMiniSystem.feedback_system.dto.FeedbackFormConfigDto
import com.feedbackMiniSystem.feedback_system.model.FeedbackFormConfig
import com.feedbackMiniSystem.feedback_system.repository.EnterpriseRepository
import com.feedbackMiniSystem.feedback_system.repository.FeedbackFormConfigRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class FeedbackConfigService(
    private val configRepository: FeedbackFormConfigRepository,
    private val enterpriseRepository: EnterpriseRepository
) {
    fun getConfigForEnterprise(enterpriseId: String): FeedbackFormConfigDto {
        // We verify the enterprise exists
        if (!enterpriseRepository.existsById(enterpriseId)) {
            throw IllegalArgumentException("Enterprise not found")
        }
        
        val config = configRepository.findByEnterpriseId(enterpriseId)
            ?: throw IllegalArgumentException("Feedback configuration not found for enterprise")

        return mapToDto(config)
    }

    @Transactional
    fun saveConfigForEnterprise(enterpriseId: String, dto: FeedbackFormConfigDto): FeedbackFormConfigDto {
        if (!enterpriseRepository.existsById(enterpriseId)) {
            throw IllegalArgumentException("Enterprise not found")
        }

        // Custom validation rules
        if (dto.ratingLabels.any { it.isBlank() }) {
            throw IllegalArgumentException("Rating labels cannot contain blank values")
        }
        
        val uniqueChannels = dto.skipForChannels.toSet()
        if (uniqueChannels.size != dto.skipForChannels.size) {
            throw IllegalArgumentException("skipForChannels cannot contain duplicate values")
        }
        
        val allowedChannels = setOf("WhatsApp", "Instagram", "Messenger", "WebChat")
        dto.skipForChannels.forEach {
            if (!allowedChannels.contains(it)) {
                throw IllegalArgumentException("Unknown channel: $it. Allowed: \${allowedChannels.joinToString()}")
            }
        }

        val existingConfig = configRepository.findByEnterpriseId(enterpriseId)

        val newConfig = FeedbackFormConfig(
            id = existingConfig?.id,
            enterpriseId = enterpriseId,
            headerText = dto.headerText,
            headerDescription = dto.headerDescription,
            footerText = dto.footerText,
            ratingLabels = dto.ratingLabels,
            thankYouText = dto.thankYouText,
            invalidReplyText = dto.invalidReplyText,
            expiredReplyText = dto.expiredReplyText,
            skipForChannels = uniqueChannels.toList() // standardized and deduplicated
        )

        val saved = configRepository.save(newConfig)
        return mapToDto(saved)
    }

    private fun mapToDto(config: FeedbackFormConfig): FeedbackFormConfigDto {
        return FeedbackFormConfigDto(
            headerText = config.headerText,
            headerDescription = config.headerDescription,
            footerText = config.footerText,
            ratingLabels = config.ratingLabels,
            thankYouText = config.thankYouText,
            invalidReplyText = config.invalidReplyText,
            expiredReplyText = config.expiredReplyText,
            skipForChannels = config.skipForChannels
        )
    }
}

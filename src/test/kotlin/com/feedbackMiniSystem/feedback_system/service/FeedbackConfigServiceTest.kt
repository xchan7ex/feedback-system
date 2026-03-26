package com.feedbackMiniSystem.feedback_system.service

import com.feedbackMiniSystem.feedback_system.dto.FeedbackFormConfigDto
import com.feedbackMiniSystem.feedback_system.model.Enterprise
import com.feedbackMiniSystem.feedback_system.model.FeedbackFormConfig
import com.feedbackMiniSystem.feedback_system.repository.EnterpriseRepository
import com.feedbackMiniSystem.feedback_system.repository.FeedbackFormConfigRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.*

class FeedbackConfigServiceTest {

    private val configRepository = mock(FeedbackFormConfigRepository::class.java)
    private val enterpriseRepository = mock(EnterpriseRepository::class.java)
    private val feedbackConfigService = FeedbackConfigService(configRepository, enterpriseRepository)

    @Test
    fun `saveConfigForEnterprise should throw exception when rating labels have blank values`() {
        val enterpriseId = "ent-demo-123"
        `when`(enterpriseRepository.existsById(enterpriseId)).thenReturn(true)

        val dto = FeedbackFormConfigDto(
            headerText = "Rate Us",
            headerDescription = "Please provide feedback",
            footerText = "Thanks",
            ratingLabels = listOf("1", "2", "", "4", "5"), // One blank label
            thankYouText = "Thanks",
            invalidReplyText = "Invalid",
            expiredReplyText = "Expired",
            skipForChannels = listOf()
        )

        val exception = assertThrows<IllegalArgumentException> {
            feedbackConfigService.saveConfigForEnterprise(enterpriseId, dto)
        }
        assertEquals("Rating labels cannot contain blank values", exception.message)
    }
    
    @Test
    fun `saveConfigForEnterprise should successfully save valid config`() {
        val enterpriseId = "ent-demo-123"
        `when`(enterpriseRepository.existsById(enterpriseId)).thenReturn(true)
        `when`(configRepository.findByEnterpriseId(enterpriseId)).thenReturn(null)
        
        val dto = FeedbackFormConfigDto(
            headerText = "Rate Us",
            headerDescription = "Please provide feedback",
            footerText = "Thanks",
            ratingLabels = listOf("1", "2", "3", "4", "5"),
            thankYouText = "Thanks",
            invalidReplyText = "Invalid",
            expiredReplyText = "Expired",
            skipForChannels = listOf("WhatsApp")
        )

        `when`(configRepository.save(any())).thenAnswer { it.arguments[0] as FeedbackFormConfig }

        val savedDto = feedbackConfigService.saveConfigForEnterprise(enterpriseId, dto)
        
        assertNotNull(savedDto)
        assertEquals("WhatsApp", savedDto.skipForChannels[0])
    }
}

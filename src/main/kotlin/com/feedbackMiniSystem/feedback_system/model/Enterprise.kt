package com.feedbackMiniSystem.feedback_system.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "enterprises")
data class Enterprise(
    @Id
    val id: String,
    val name: String
)

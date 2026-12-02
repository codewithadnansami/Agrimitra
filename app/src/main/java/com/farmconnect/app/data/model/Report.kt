package com.farmconnect.app.data.model

data class Report(
    val id: String = "",
    val reporterId: String = "",
    val targetType: String = "", // "PRODUCT", "QUESTION", "USER"
    val targetId: String = "",
    val reason: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

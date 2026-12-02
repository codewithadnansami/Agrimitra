package com.farmconnect.app.data.model

enum class OrderStatus(val displayName: String) {
    AWAITING_CONFIRMATION("Awaiting Confirmation"),
    CONFIRMED("Confirmed"),
    PREPARING("Preparing"),
    READY_FOR_PICKUP("Ready for Pickup"),
    DISPATCHED("Dispatched"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled"),
    DISPUTED("Disputed");

    companion object {
        fun fromString(value: String?): OrderStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: AWAITING_CONFIRMATION
        }
    }
}

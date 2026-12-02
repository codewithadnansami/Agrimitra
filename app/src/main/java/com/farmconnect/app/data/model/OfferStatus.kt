package com.farmconnect.app.data.model

enum class OfferStatus(val displayName: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    COUNTERED("Countered"),
    CANCELLED("Cancelled"),
    EXPIRED("Expired");

    companion object {
        fun fromString(value: String?): OfferStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: PENDING
        }
    }
}

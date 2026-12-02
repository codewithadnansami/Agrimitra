package com.farmconnect.app.data.model

enum class ListingStatus(val displayName: String) {
    ACTIVE("Active"),
    PAUSED("Paused"),
    SOLD("Sold"),
    REMOVED("Removed");

    companion object {
        fun fromString(value: String?): ListingStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: ACTIVE
        }
    }
}

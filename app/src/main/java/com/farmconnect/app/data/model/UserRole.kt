package com.farmconnect.app.data.model

enum class UserRole(val displayName: String) {
    FARMER("Farmer"),
    BUYER("Buyer"),
    BROKER("Broker");

    companion object {
        fun fromString(value: String?): UserRole {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: BUYER
        }
    }
}

package com.farmconnect.app.data.model

enum class Category(val displayName: String, val iconResName: String) {
    VEGETABLES("Vegetables", "ic_vegetables"),
    FRUITS("Fruits", "ic_fruits"),
    GRAINS("Grains", "ic_grains"),
    PULSES("Pulses", "ic_pulses"),
    SPICES("Spices", "ic_spices"),
    SEEDS("Seeds", "ic_seeds"),
    FERTILIZERS("Fertilizers", "ic_fertilizers"),
    FLOWERS("Flowers", "ic_flowers"),
    OTHER("Other", "ic_other");

    companion object {
        fun fromString(value: String?): Category {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: OTHER
        }
    }
}

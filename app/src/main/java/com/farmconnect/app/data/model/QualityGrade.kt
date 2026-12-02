package com.farmconnect.app.data.model

enum class QualityGrade(val displayName: String) {
    PREMIUM("Premium"),
    GRADE_A("Grade A"),
    GRADE_B("Grade B"),
    GRADE_C("Grade C");

    companion object {
        fun fromString(value: String?): QualityGrade {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: GRADE_A
        }
    }
}

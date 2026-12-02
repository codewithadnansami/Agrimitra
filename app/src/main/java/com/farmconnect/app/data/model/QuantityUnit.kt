package com.farmconnect.app.data.model

enum class QuantityUnit(val displayName: String, val shortName: String) {
    KG("Kilogram", "kg"),
    QUINTAL("Quintal", "qtl"),
    METRIC_TONNE("Metric Tonne", "MT"),
    LITRE("Litre", "L"),
    BAG("Bag", "bag"),
    PIECE("Piece", "pc");

    companion object {
        fun fromString(value: String?): QuantityUnit {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: KG
        }
    }
}

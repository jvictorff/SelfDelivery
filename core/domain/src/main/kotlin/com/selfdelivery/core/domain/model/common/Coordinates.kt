package com.selfdelivery.core.domain.model.common

data class Coordinates(
    val latitude: Latitude,
    val longitude: Longitude
) {
    companion object {
        fun from(lat: Number, lng: Number): Coordinates {
            val validLat = Latitude.from(lat)
            val validLng = Longitude.from(lng)
            return Coordinates(validLat, validLng)
        }

        fun fromOrNull(lat: Number, lng: Number): Coordinates? {
            val validLat = Latitude.fromOrNull(lat)
            val validLng = Longitude.fromOrNull(lng)
            return if (validLat == null || validLng == null) null else Coordinates(
                validLat,
                validLng
            )
        }
    }
}

@JvmInline
value class Latitude private constructor(val value: Double) {
    init {
        require(isValid(value)) {
            "Latitude inválida: $value (deve estar entre -90.0 e 90.0)"
        }
    }

    companion object {
        fun isValid(value: Number): Boolean {
            val d = value.toDouble()
            return d.isFinite() && d in -90.0..90.0
        }

        fun from(value: Number): Latitude = Latitude(value.toDouble())
        fun fromOrNull(value: Number): Latitude? =
            if (isValid(value)) Latitude(value.toDouble()) else null
    }
}

@JvmInline
value class Longitude private constructor(val value: Double) {
    init {
        require(isValid(value)) {
            "Longitude inválida: $value (deve estar entre -180.0 e 180.0)"
        }
    }

    companion object {
        fun isValid(value: Number): Boolean {
            val d = value.toDouble()
            return d.isFinite() && d in -180.0..180.0
        }

        fun from(value: Number): Longitude = Longitude(value.toDouble())
        fun fromOrNull(value: Number): Longitude? =
            if (isValid(value)) Longitude(value.toDouble()) else null
    }
}
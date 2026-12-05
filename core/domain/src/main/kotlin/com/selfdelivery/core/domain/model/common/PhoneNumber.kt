package com.selfdelivery.core.domain.model.common

@JvmInline
value class PhoneNumber private constructor(val value: String) {
    companion object {
        fun from(raw: String): PhoneNumber? {
            val digits = raw.filter { it.isDigit() }
            val normalized = if (digits.length == 13 && digits.startsWith("55")) {
                digits.drop(2)
            } else {
                digits
            }

            return if (normalized.length == 11) {
                PhoneNumber(value = normalized)
            } else {
                null
            }
        }
    }
}
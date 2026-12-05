package com.selfdelivery.core.domain.model.common

@JvmInline
value class ZipCode private constructor(val value: String) {

    init {
        require(isValid(value)) {
            "Código postal inválido: $value"
        }
    }

    companion object {

        private fun isValid(value: String) = value.length in 3..10

        fun from(raw: String?): ZipCode? {
            if (raw.isNullOrBlank()) return null

            val normalized = raw
                .trim()
                .uppercase()
                .replace(Regex("[^A-Z0-9]"), "")

            return if (isValid(normalized)) ZipCode(normalized) else null
        }
    }
}

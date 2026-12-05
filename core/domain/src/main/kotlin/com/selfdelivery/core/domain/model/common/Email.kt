package com.selfdelivery.core.domain.model.common

@JvmInline
value class Email private constructor(val value: String) {
    companion object {

        fun from(raw: String): Email? {
            val email = raw.trim()
            return if ("@" in email && email.length <= 254) {
                Email(value = email)
            } else null
        }
    }
}
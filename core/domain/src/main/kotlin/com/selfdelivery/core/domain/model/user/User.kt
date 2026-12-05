package com.selfdelivery.core.domain.model.user

import com.selfdelivery.core.domain.model.common.Email
import com.selfdelivery.core.domain.model.common.PhoneNumber
import kotlin.uuid.Uuid

@JvmInline
value class UserId private constructor(val value: Uuid) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): UserId = UserId(Uuid.random())
        fun from(raw: String): UserId = UserId(Uuid.parse(raw))
        fun fromOrNull(raw: String): UserId? = Uuid.parseOrNull(raw)?.let(::UserId)
    }
}

data class User(
    val userId: UserId,
    val email: Email?,
    val cell: PhoneNumber
)

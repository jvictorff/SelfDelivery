package com.selfdelivery.core.domain.model.sender

import com.selfdelivery.core.domain.model.common.Address
import com.selfdelivery.core.domain.model.common.PhoneNumber
import kotlin.uuid.Uuid

@JvmInline
value class SenderId private constructor(val value: Uuid) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): SenderId = SenderId(Uuid.random())
        fun from(raw: String): SenderId = SenderId(Uuid.parse(raw))
        fun fromOrNull(raw: String): SenderId? = Uuid.parseOrNull(raw)?.let(::SenderId)
    }
}

data class Sender(
    val senderId: SenderId,
    val name: String,
    val phoneNumber: PhoneNumber?,
    val address: Address
)
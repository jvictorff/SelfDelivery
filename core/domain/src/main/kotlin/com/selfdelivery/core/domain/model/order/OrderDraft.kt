package com.selfdelivery.core.domain.model.order

import com.selfdelivery.core.domain.model.common.Address
import com.selfdelivery.core.domain.model.common.Money
import com.selfdelivery.core.domain.model.common.PhoneNumber
import com.selfdelivery.core.domain.model.sender.SenderId
import kotlin.uuid.Uuid

@JvmInline
value class OrderDraftId private constructor(val value: Uuid) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): OrderDraftId = OrderDraftId(Uuid.random())
        fun from(raw: String): OrderDraftId = OrderDraftId(Uuid.parse(raw))
        fun fromOrNull(raw: String): OrderDraftId? = Uuid.parseOrNull(raw)?.let(::OrderDraftId)
    }
}

data class OrderDraft(
    val orderDraftId: OrderDraftId,
    val senderId: SenderId?,
    val description: String?,
    val observation: String?,
    val pickupAddress: Address?,
    val totalCost: Money?,
    val deliveryFee: Money?,
    val paymentMethod: PaymentMethod?,
    val receiverName: String?,
    val receiverPhoneNumber: PhoneNumber?,
    val deliveryAddress: Address?

)
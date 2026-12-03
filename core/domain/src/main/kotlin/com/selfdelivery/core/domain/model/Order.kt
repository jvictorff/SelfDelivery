package com.selfdelivery.core.domain.model

import kotlin.uuid.Uuid

@JvmInline
value class OrderId private constructor(val value: Uuid) {
    override fun toString(): String = value.toString()
    companion object {
        fun generate(): OrderId = OrderId(Uuid.random())
        fun from(raw: String): OrderId = OrderId(Uuid.parse(raw))
        fun fromOrNull(raw: String): OrderId? = Uuid.parseOrNull(raw)?.let(::OrderId)
    }
}

data class Order (
    val orderId: OrderId,
    val senderId: SenderId,
    val description: String,
    val observation: String?,
    val pickupAddress: Address?,
    val totalCost: Money?,
    val deliveryFee: Money?,
    val paymentMethod: PaymentMethod?,
    val orderStatus: OrderStatus,
    val receiverName: String,
    val receiverPhoneNumber: PhoneNumber,
    val deliveryAddress: Address,

)
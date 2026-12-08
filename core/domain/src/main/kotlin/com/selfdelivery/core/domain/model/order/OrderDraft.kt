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
) {

    /** Campos que podem impedir a aprovação de um rascunho. */
    enum class RequiredField { DeliveryAddress, ReceiverPhoneNumber, PickupAddress }

    /**Tudo o que falta para aprovar um rascunho.*/
    fun missingFields(initialStatus: OrderStatus.Initial): Set<RequiredField> = buildSet {
        if (deliveryAddress == null) add(RequiredField.DeliveryAddress)
        if (receiverPhoneNumber == null) add(RequiredField.ReceiverPhoneNumber)
        val needsPickup = when (initialStatus) {
            OrderStatus.ToCollect -> true
            OrderStatus.InTransit -> false
        }
        if (needsPickup && pickupAddress == null) add(RequiredField.PickupAddress)
    }

    /**Transforma o rascunho em pedido.*/
    fun approve(initialStatus: OrderStatus.Initial): Order {
        val missing = missingFields(initialStatus)
        require(missing.isEmpty()) { "Rascunho incompleto para $initialStatus: faltam $missing" }

        return Order(
            orderId = OrderId.generate(),
            senderId = senderId,
            description = description,
            observation = observation,
            pickupAddress = pickupAddress,
            totalCost = totalCost,
            deliveryFee = deliveryFee,
            paymentMethod = paymentMethod,
            orderStatus = initialStatus,
            receiverName = receiverName,
            receiverPhoneNumber = checkNotNull(receiverPhoneNumber),
            deliveryAddress = checkNotNull(deliveryAddress),
        )
    }
}
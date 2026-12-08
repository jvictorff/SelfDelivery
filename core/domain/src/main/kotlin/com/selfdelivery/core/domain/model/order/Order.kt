package com.selfdelivery.core.domain.model.order

import com.selfdelivery.core.domain.model.common.Address
import com.selfdelivery.core.domain.model.common.Money
import com.selfdelivery.core.domain.model.common.PhoneNumber
import com.selfdelivery.core.domain.model.sender.SenderId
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
    val senderId: SenderId?,
    val description: String?,
    val observation: String?,
    val pickupAddress: Address?,
    val totalCost: Money?,
    val deliveryFee: Money?,
    val paymentMethod: PaymentMethod?,
    val orderStatus: OrderStatus,
    val receiverName: String?,
    val receiverPhoneNumber: PhoneNumber,
    val deliveryAddress: Address
){
    companion object{
        const val MAX_DESCRIPTION = 500
        const val MAX_NAME = 50
        const val MAX_OBSERVATION = 250
    }
    init {

        if (orderStatus == OrderStatus.ToCollect){
            require(pickupAddress!=null){
                "Não é possível criar uma coleta sem o endereço de coleta"
            }
        }

        if (!description.isNullOrBlank()) {
            require(description.length <= MAX_DESCRIPTION){
                "Descrição não pode ter mais de $MAX_DESCRIPTION caracteres"
            }
        }

        if (!observation.isNullOrBlank()) {
            require(observation.length <= MAX_OBSERVATION){
                "Observação não pode ter mais de $MAX_OBSERVATION caracteres"
            }
        }

        if (!receiverName.isNullOrBlank()) {
            require(receiverName.length <= MAX_NAME){
                "Nome não pode ter mais de $MAX_NAME caracteres"
            }
        }

        if (paymentMethod is PaymentMethod.Cash && paymentMethod.changeFor != null) {
            requireNotNull(totalCost){
                "o Troco para ${paymentMethod.changeFor} deveria ter um valor total para ser cobrado"
            }
            require(paymentMethod.changeFor >= totalCost){
                "O troco para ${paymentMethod.changeFor} não pode ser menor que $totalCost"
            }
        }
    }

    fun changeStatusTo(status: OrderStatus): Order {
        val isValidTransition = when (status) {
            is OrderStatus.ToCollect -> {
                false
            }
            is OrderStatus.InTransit -> {
                orderStatus is OrderStatus.ToCollect || orderStatus is OrderStatus.Declined
            }
            is OrderStatus.Canceled -> {
                orderStatus is OrderStatus.ToCollect
            }
            is OrderStatus.Delivered -> {
                orderStatus is OrderStatus.InTransit
            }
            is OrderStatus.Declined -> {
                orderStatus is OrderStatus.InTransit
            }
            is OrderStatus.ToReturn -> {
                orderStatus is OrderStatus.Declined
            }
            is OrderStatus.Returned -> {
                orderStatus is OrderStatus.ToReturn
            }
        }

        require(isValidTransition) {
            "Não é possível alterar o status de $orderStatus para $status"
        }

        return this.copy(orderStatus = status)
    }

}
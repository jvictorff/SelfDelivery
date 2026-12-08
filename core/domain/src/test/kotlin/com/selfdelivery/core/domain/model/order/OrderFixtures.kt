package com.selfdelivery.core.domain.model.order

import com.selfdelivery.core.domain.model.common.Address
import com.selfdelivery.core.domain.model.common.Money
import com.selfdelivery.core.domain.model.common.PhoneNumber

internal val defaultPickupAddress = Address("Rua dos bobos, N0", null, null, null, null, null)
private val deliveryAddress = Address("Rua dos espertos, N1000", null, null, null, null, null)
private val receiverPhone = PhoneNumber.from("38992018223")!!

/** Pedido válido por padrão. Cada teste muda só o que está testando. */
internal fun anOrder(
    status: OrderStatus = OrderStatus.InTransit,
    pickupAddress: Address? = defaultPickupAddress,
    description: String? = null,
    observation: String? = null,
    receiverName: String? = null,
    paymentMethod: PaymentMethod? = null,
    totalCost: Money? = null,
    deliveryFee: Money? = null,
) = Order(
    orderId = OrderId.generate(),
    senderId = null,
    description = description,
    observation = observation,
    pickupAddress = pickupAddress,
    totalCost = totalCost,
    deliveryFee = deliveryFee,
    paymentMethod = paymentMethod,
    orderStatus = status,
    receiverName = receiverName,
    receiverPhoneNumber = receiverPhone,
    deliveryAddress = deliveryAddress,
)
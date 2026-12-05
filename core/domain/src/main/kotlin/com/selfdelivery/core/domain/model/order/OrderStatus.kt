package com.selfdelivery.core.domain.model.order


import kotlin.time.Instant

sealed interface OrderStatus {
    data object ToCollect : OrderStatus
    data object InTransit : OrderStatus
    data object ToReturn : OrderStatus
    data object Returned : OrderStatus
    data class Delivered(val receiverName: String, val deliveredAt: Instant) : OrderStatus
    data class Declined(val reason: String) : OrderStatus
    data class Canceled(val reason: String) : OrderStatus
}
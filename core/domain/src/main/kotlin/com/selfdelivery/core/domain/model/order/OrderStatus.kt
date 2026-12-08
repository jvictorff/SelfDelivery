package com.selfdelivery.core.domain.model.order


import kotlin.time.Instant

sealed interface OrderStatus {
    /** Status com que um pedido pode nascer, ao aprovar um rascunho ([OrderDraft.approve]). */
    sealed interface Initial : OrderStatus

    data object ToCollect : Initial
    data object InTransit : Initial
    data object ToReturn : OrderStatus
    data class Returned(val returnedAt: Instant) : OrderStatus
    data class Delivered(val receiverName: String, val deliveredAt: Instant) : OrderStatus
    data class Declined(val reason: String) : OrderStatus
    data class Canceled(val reason: String, val canceledAt: Instant) : OrderStatus
}
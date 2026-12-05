package com.selfdelivery.core.domain.model.order

import com.selfdelivery.core.domain.model.common.Money

sealed interface PaymentMethod {
    data object Paid : PaymentMethod
    data object Card : PaymentMethod
    data object Pix : PaymentMethod
    data class Cash(val changeFor: Money? = null) : PaymentMethod
}
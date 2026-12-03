package com.selfdelivery.core.domain.model

sealed interface PaymentMethod {
    data object Paid : PaymentMethod
    data object Card : PaymentMethod
    data object Pix : PaymentMethod
    data class Cash(val changeFor: Money? = null) : PaymentMethod
}
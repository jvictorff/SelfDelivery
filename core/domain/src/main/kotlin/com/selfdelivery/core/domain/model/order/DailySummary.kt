package com.selfdelivery.core.domain.model.order

import com.selfdelivery.core.domain.model.common.Money

data class DailySummary(
    val cashCollected: Money,
    val earnings: Money,
    val delivered: Int,
    val failed: Int,
) {
    companion object {
        fun from(orders: List<Order>): DailySummary {
            val delivered = orders.count {
                it.orderStatus is OrderStatus.Delivered || it.orderStatus is OrderStatus.Returned
            }

            val failed = orders.count {
                it.orderStatus is OrderStatus.Canceled || it.orderStatus is OrderStatus.Declined
            }

            val cashCollected = orders
                .filter { it.orderStatus is OrderStatus.Delivered && it.paymentMethod is PaymentMethod.Cash }
                .mapNotNull { it.totalCost }
                .fold(Money.ZERO) { acc, cost -> acc + cost }

            val earnings = orders
                .mapNotNull { it.deliveryFee }
                .fold(Money.ZERO) { acc, fee -> acc + fee }

            return DailySummary(
                cashCollected = cashCollected,
                earnings = earnings,
                delivered = delivered,
                failed = failed,
            )
        }
    }
}

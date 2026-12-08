package com.selfdelivery.core.domain.model.order

import com.selfdelivery.core.domain.model.common.Money

data class DailySummary(val cashCollected: Money, val earnings: Money,val delivered: Int, val failed: Int) {

    companion object {
        fun from(orders: List<Order>): DailySummary {
            var totalEarned = Money.ZERO
            var cashReceived = Money.ZERO
            var totalDelivered = 0
            var totalFailed = 0

            for (order in orders) {
                if (order.orderStatus is OrderStatus.Delivered || order.orderStatus is OrderStatus.Returned) {
                    totalDelivered += 1
                }

                if (order.orderStatus is OrderStatus.Delivered && order.paymentMethod is PaymentMethod.Cash && order.totalCost != null) {
                    cashReceived = cashReceived.plus(order.totalCost)
                }

                totalEarned = order.deliveryFee?.plus(totalEarned) ?: totalEarned
                totalFailed = if (order.orderStatus is OrderStatus.Canceled ||
                    order.orderStatus is OrderStatus.Declined
                ) totalFailed + 1 else totalFailed
            }
            return DailySummary(
                earnings = totalEarned,
                cashCollected = cashReceived,
                delivered = totalDelivered,
                failed = totalFailed
            )
        }
    }

}

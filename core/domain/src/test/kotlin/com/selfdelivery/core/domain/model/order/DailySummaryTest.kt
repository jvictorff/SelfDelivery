package com.selfdelivery.core.domain.model.order

import com.selfdelivery.core.domain.model.common.Money
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class DailySummaryTest {

    private val epoch = Instant.fromEpochMilliseconds(0)
    private val deliveredStatus = OrderStatus.Delivered(receiverName = "João", deliveredAt = epoch)
    private val returnedStatus = OrderStatus.Returned(returnedAt = epoch)
    private val canceledStatus = OrderStatus.Canceled(reason = "Desistência", canceledAt = epoch)
    private val declinedStatus = OrderStatus.Declined(reason = "Endereço não encontrado")

    private fun reais(valor: String): Money = Money.ofReais(BigDecimal(valor))

    @Test
    fun `lista de pedidos vazia retorna resumo zerado`() {
        val result = DailySummary.from(emptyList())

        assertEquals(Money.ZERO, result.cashCollected)
        assertEquals(Money.ZERO, result.earnings)
        assertEquals(0, result.delivered)
        assertEquals(0, result.failed)
    }

    @Test
    fun `pedidos entregues ou devolvidos incrementam contagem de entregues`() {
        val orders = listOf(
            anOrder(status = deliveredStatus),
            anOrder(status = returnedStatus),
        )

        val result = DailySummary.from(orders)

        assertEquals(2, result.delivered)
        assertEquals(0, result.failed)
    }

    @Test
    fun `pedidos cancelados ou recusados incrementam contagem de falhos`() {
        val orders = listOf(
            anOrder(status = canceledStatus),
            anOrder(status = declinedStatus),
        )

        val result = DailySummary.from(orders)

        assertEquals(0, result.delivered)
        assertEquals(2, result.failed)
    }

    @Test
    fun `pedidos em andamento nao alteram contagem de entregues nem de falhos`() {
        val orders = listOf(
            anOrder(status = OrderStatus.ToCollect),
            anOrder(status = OrderStatus.InTransit),
            anOrder(status = OrderStatus.ToReturn),
        )

        val result = DailySummary.from(orders)

        assertEquals(0, result.delivered)
        assertEquals(0, result.failed)
    }

    @Test
    fun `pedido entregue com pagamento em dinheiro soma totalCost em cashCollected`() {
        val orders = listOf(
            anOrder(
                status = deliveredStatus,
                paymentMethod = PaymentMethod.Cash(),
                totalCost = reais("50.00"),
            ),
        )

        val result = DailySummary.from(orders)

        assertEquals(reais("50.00"), result.cashCollected)
    }

    @Test
    fun `pedido devolvido com pagamento em dinheiro nao soma em cashCollected`() {
        val orders = listOf(
            anOrder(
                status = returnedStatus,
                paymentMethod = PaymentMethod.Cash(),
                totalCost = reais("30.00"),
            ),
        )

        val result = DailySummary.from(orders)

        assertEquals(Money.ZERO, result.cashCollected)
        assertEquals(1, result.delivered)
    }

    @Test
    fun `pedido entregue em dinheiro sem totalCost nao soma em cashCollected`() {
        val orders = listOf(
            anOrder(
                status = deliveredStatus,
                paymentMethod = PaymentMethod.Cash(),
                totalCost = null,
            ),
        )

        val result = DailySummary.from(orders)

        assertEquals(Money.ZERO, result.cashCollected)
    }

    @Test
    fun `pedido entregue com outros meios de pagamento nao soma em cashCollected`() {
        val orders = listOf(
            anOrder(
                status = deliveredStatus,
                paymentMethod = PaymentMethod.Pix,
                totalCost = reais("50.00"),
            ),
            anOrder(
                status = deliveredStatus,
                paymentMethod = PaymentMethod.Card,
                totalCost = reais("40.00"),
            ),
            anOrder(
                status = deliveredStatus,
                paymentMethod = PaymentMethod.Paid,
                totalCost = reais("30.00"),
            ),
        )

        val result = DailySummary.from(orders)

        assertEquals(Money.ZERO, result.cashCollected)
        assertEquals(3, result.delivered)
    }

    @Test
    fun `pedido nao entregue com pagamento em dinheiro nao soma em cashCollected`() {
        val orders = listOf(
            anOrder(
                status = OrderStatus.InTransit,
                paymentMethod = PaymentMethod.Cash(),
                totalCost = reais("50.00"),
            ),
            anOrder(
                status = canceledStatus,
                paymentMethod = PaymentMethod.Cash(),
                totalCost = reais("40.00"),
            ),
        )

        val result = DailySummary.from(orders)

        assertEquals(Money.ZERO, result.cashCollected)
    }

    @Test
    fun `soma a taxa de entrega de todos os pedidos independente do status`() {
        val orders = listOf(
            anOrder(status = deliveredStatus, deliveryFee = reais("10.00")),
            anOrder(status = OrderStatus.InTransit, deliveryFee = reais("15.50")),
            anOrder(status = canceledStatus, deliveryFee = reais("5.00")),
            anOrder(status = declinedStatus, deliveryFee = null),
        )

        val result = DailySummary.from(orders)

        assertEquals(reais("30.50"), result.earnings)
    }

    @Test
    fun `resumo diario com multiplos pedidos calcula corretamente todos os campos`() {
        val orders = listOf(
            anOrder(
                status = deliveredStatus,
                paymentMethod = PaymentMethod.Cash(),
                totalCost = reais("40.00"),
                deliveryFee = reais("8.00"),
            ),
            anOrder(
                status = deliveredStatus,
                paymentMethod = PaymentMethod.Pix,
                totalCost = reais("60.00"),
                deliveryFee = reais("10.00"),
            ),
            anOrder(
                status = returnedStatus,
                paymentMethod = PaymentMethod.Cash(),
                totalCost = reais("25.00"),
                deliveryFee = reais("7.00"),
            ),
            anOrder(
                status = canceledStatus,
                deliveryFee = reais("5.00"),
            ),
            anOrder(
                status = declinedStatus,
                deliveryFee = null,
            ),
            anOrder(
                status = OrderStatus.InTransit,
                paymentMethod = PaymentMethod.Cash(),
                totalCost = reais("100.00"),
                deliveryFee = reais("12.00"),
            ),
        )

        val result = DailySummary.from(orders)

        assertEquals(reais("40.00"), result.cashCollected)
        assertEquals(reais("42.00"), result.earnings)
        assertEquals(3, result.delivered)
        assertEquals(2, result.failed)
    }
}

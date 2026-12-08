package com.selfdelivery.core.domain.model.order

import com.selfdelivery.core.domain.model.common.Address
import com.selfdelivery.core.domain.model.common.Money
import com.selfdelivery.core.domain.model.common.PhoneNumber
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant

class OrderTest {

    private val pickupAddress = Address("Rua dos bobos, N0", null, null, null, null, null)
    private val deliveryAddress = Address("Rua dos espertos, N1000", null, null, null, null, null)
    private val receiverPhone = PhoneNumber.from("38992018223")!!

    private val orderValue = Money.ofReais(BigDecimal("50"))
    private val oneCent = Money.ofCents(1)

    /** Pedido válido por padrão. Cada teste muda só o que está testando. */
    private fun anOrder(
        status: OrderStatus = OrderStatus.InTransit,
        pickupAddress: Address? = this.pickupAddress,
        description: String? = null,
        observation: String? = null,
        receiverName: String? = null,
        paymentMethod: PaymentMethod? = null,
        totalCost: Money? = null

    ) = Order(
        orderId = OrderId.generate(),
        senderId = null,
        description = description,
        observation = observation,
        pickupAddress = pickupAddress,
        totalCost = totalCost,
        deliveryFee = null,
        paymentMethod = paymentMethod,
        orderStatus = status,
        receiverName = receiverName,
        receiverPhoneNumber = receiverPhone,
        deliveryAddress = deliveryAddress,
    )

    // --- Invariantes ---

    @Test
    fun `pedido para coletar exige endereço de coleta`() {
        assertFailsWith<IllegalArgumentException> {
            anOrder(status = OrderStatus.ToCollect, pickupAddress = null)
        }
    }

    @Test
    fun `pedido para coletar com endereço de coleta é criado`() {
        assertEquals(pickupAddress, anOrder(status = OrderStatus.ToCollect).pickupAddress)
    }

    @Test
    fun `descrição aceita até o limite e recusa acima dele`() {
        anOrder(description = "a".repeat(Order.MAX_DESCRIPTION))
        assertFailsWith<IllegalArgumentException> { anOrder(description = "a".repeat(Order.MAX_DESCRIPTION + 1)) }
    }

    @Test
    fun `observação aceita até o limite e recusa acima dele`() {
        anOrder(observation = "a".repeat(Order.MAX_OBSERVATION))
        assertFailsWith<IllegalArgumentException> { anOrder(observation = "a".repeat(Order.MAX_OBSERVATION + 1)) }
    }

    @Test
    fun `nome do destinatário aceita até o limite e recusa acima dele`() {
        anOrder(receiverName = "a".repeat(Order.MAX_NAME))
        assertFailsWith<IllegalArgumentException> { anOrder(receiverName = "a".repeat(Order.MAX_NAME + 1)) }
    }

    @Test
    fun `troco aceita a partir do valor a cobrar e recusa abaixo dele`() {
        anOrder(paymentMethod = PaymentMethod.Cash(orderValue + oneCent), totalCost = orderValue)
        anOrder(paymentMethod = PaymentMethod.Cash(orderValue), totalCost = orderValue)
        assertFailsWith<IllegalArgumentException> {
            anOrder(paymentMethod = PaymentMethod.Cash(orderValue - oneCent), totalCost = orderValue)
        }
    }

    @Test
    fun `troco sem valor a cobrar é um erro`() {
        assertFailsWith<IllegalArgumentException>(
            message = "Troco para $orderValue sem custo total é um erro. "
        ) {
            anOrder(paymentMethod = PaymentMethod.Cash(orderValue), totalCost = null)
        }
    }

    @Test
    fun `dinheiro sem troco e sem valor a cobrar é aceito`() {
        anOrder(paymentMethod = PaymentMethod.Cash(changeFor = null), totalCost = null)
    }

    // --- Transições ---

    private val epoch = Instant.fromEpochMilliseconds(0)

    private val allStatuses = listOf(
        OrderStatus.ToCollect,
        OrderStatus.InTransit,
        OrderStatus.ToReturn,
        OrderStatus.Returned(returnedAt = epoch),
        OrderStatus.Delivered(receiverName = "João Silva", deliveredAt = epoch),
        OrderStatus.Declined(reason = "Endereço não encontrado"),
        OrderStatus.Canceled(reason = "Cancelado pelo cliente", canceledAt = epoch),
    )

    // Existe para não compilar quando surgir um status novo
    @Suppress("unused")
    private fun remindToUpdateAllStatuses(status: OrderStatus): Unit = when (status) {
        OrderStatus.ToCollect, OrderStatus.InTransit, OrderStatus.ToReturn, is OrderStatus.Returned,
        is OrderStatus.Delivered, is OrderStatus.Declined, is OrderStatus.Canceled -> Unit
    }

    // O diagrama de estados como dados: cada par é uma seta permitida.
    private val allowedTransitions = setOf(
        OrderStatus.ToCollect::class to OrderStatus.InTransit::class,
        OrderStatus.ToCollect::class to OrderStatus.Canceled::class,
        OrderStatus.InTransit::class to OrderStatus.Delivered::class,
        OrderStatus.InTransit::class to OrderStatus.Declined::class,
        OrderStatus.Declined::class to OrderStatus.InTransit::class,
        OrderStatus.Declined::class to OrderStatus.ToReturn::class,
        OrderStatus.ToReturn::class to OrderStatus.Returned::class,
    )

    private val allPairs = allStatuses.flatMap { from -> allStatuses.map { to -> from to to } }
    private val allowedPairs = allPairs.filter { (from, to) -> (from::class to to::class) in allowedTransitions }
    private val refusedPairs = allPairs - allowedPairs.toSet()

    @Test
    fun `transições do diagrama são permitidas`() {
        // Cada seta precisa ter casado com um exemplo; senão o laço passaria sem testar nada.
        assertEquals(allowedTransitions.size, allowedPairs.size)

        for ((from, to) in allowedPairs) {
            val changed = anOrder(status = from).changeStatusTo(to)
            assertEquals(to, changed.orderStatus, "$from → $to deveria ser permitida")
        }
    }

    @Test
    fun `qualquer transição fora do diagrama é recusada`() {
        for ((from, to) in refusedPairs) {
            val order = anOrder(status = from)
            assertFailsWith<IllegalArgumentException>("$from → $to deveria ser recusada") {
                order.changeStatusTo(to)
            }
        }
    }
}

package com.selfdelivery.core.domain.model.order

import com.selfdelivery.core.domain.model.common.Address
import com.selfdelivery.core.domain.model.common.Money
import com.selfdelivery.core.domain.model.common.PhoneNumber
import com.selfdelivery.core.domain.model.order.OrderDraft.RequiredField
import com.selfdelivery.core.domain.model.sender.SenderId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OrderDraftTest {

    private val pickupAddress = Address("Rua da Coleta, 10", null, null, null, null, null)
    private val deliveryAddress = Address("Rua da Entrega, 20", null, null, null, null, null)
    private val receiverPhone = PhoneNumber.from("38992018223")!!

    /** Por padrão, o mínimo para aprovar como Em trânsito. Cada teste muda só o que está testando. */
    private fun aDraft(
        senderId: SenderId? = null,
        description: String? = null,
        observation: String? = null,
        pickupAddress: Address? = null,
        totalCost: Money? = null,
        deliveryFee: Money? = null,
        paymentMethod: PaymentMethod? = null,
        receiverName: String? = null,
        receiverPhoneNumber: PhoneNumber? = receiverPhone,
        deliveryAddress: Address? = this.deliveryAddress,
    ) = OrderDraft(
        orderDraftId = OrderDraftId.generate(),
        senderId = senderId,
        description = description,
        observation = observation,
        pickupAddress = pickupAddress,
        totalCost = totalCost,
        deliveryFee = deliveryFee,
        paymentMethod = paymentMethod,
        receiverName = receiverName,
        receiverPhoneNumber = receiverPhoneNumber,
        deliveryAddress = deliveryAddress,
    )

    // --- O que falta ---

    @Test
    fun `informa todos os campos que faltam de uma vez`() {
        val draft = aDraft(receiverPhoneNumber = null, deliveryAddress = null)

        assertEquals(
            setOf(RequiredField.DeliveryAddress, RequiredField.ReceiverPhoneNumber, RequiredField.PickupAddress),
            draft.missingFields(OrderStatus.ToCollect),
        )
    }

    @Test
    fun `em trânsito não exige endereço de coleta`() {
        val draft = aDraft(receiverPhoneNumber = null, deliveryAddress = null)

        assertEquals(
            setOf(RequiredField.DeliveryAddress, RequiredField.ReceiverPhoneNumber),
            draft.missingFields(OrderStatus.InTransit),
        )
    }

    @Test
    fun `rascunho com o mínimo não tem campos faltando`() {
        assertEquals(emptySet(), aDraft().missingFields(OrderStatus.InTransit))
        assertEquals(emptySet(), aDraft(pickupAddress = pickupAddress).missingFields(OrderStatus.ToCollect))
    }

    // --- Aprovação ---

    @Test
    fun `aprovar rascunho incompleto falha`() {
        val draft = aDraft(receiverPhoneNumber = null)

        assertFailsWith<IllegalArgumentException> { draft.approve(OrderStatus.InTransit) }
    }

    @Test
    fun `aprovar como coleta sem endereço de coleta falha`() {
        val draft = aDraft(pickupAddress = null)

        assertFailsWith<IllegalArgumentException> { draft.approve(OrderStatus.ToCollect) }
    }

    @Test
    fun `aprovar cria o pedido com o status inicial escolhido`() {
        assertEquals(OrderStatus.InTransit, aDraft().approve(OrderStatus.InTransit).orderStatus)
        assertEquals(
            OrderStatus.ToCollect,
            aDraft(pickupAddress = pickupAddress).approve(OrderStatus.ToCollect).orderStatus,
        )
    }

    @Test
    fun `aprovar leva todos os dados do rascunho para o pedido`() {
        // Tudo preenchido: se os campos fossem null, "copiar null para null" passaria sem copiar nada.
        val senderId = SenderId.generate()
        val draft = aDraft(
            senderId = senderId,
            description = "2 caixas de pizza",
            observation = "Interfone quebrado",
            pickupAddress = pickupAddress,
            totalCost = Money.ofCents(5_000),
            deliveryFee = Money.ofCents(800),
            paymentMethod = PaymentMethod.Pix,
            receiverName = "Maria",
        )

        val order = draft.approve(OrderStatus.ToCollect)

        // O objeto inteiro de uma vez: um campo novo esquecido no approve também quebra este teste.
        val expected = Order(
            orderId = order.orderId, // gerado na aprovação; o resto vem do rascunho
            senderId = senderId,
            description = "2 caixas de pizza",
            observation = "Interfone quebrado",
            pickupAddress = pickupAddress,
            totalCost = Money.ofCents(5_000),
            deliveryFee = Money.ofCents(800),
            paymentMethod = PaymentMethod.Pix,
            orderStatus = OrderStatus.ToCollect,
            receiverName = "Maria",
            receiverPhoneNumber = receiverPhone,
            deliveryAddress = deliveryAddress,
        )
        assertEquals(expected, order)
    }

    @Test
    fun `em trânsito mantém o endereço de coleta se ele foi informado`() {
        val order = aDraft(pickupAddress = pickupAddress).approve(OrderStatus.InTransit)

        assertEquals(pickupAddress, order.pickupAddress)
    }
}

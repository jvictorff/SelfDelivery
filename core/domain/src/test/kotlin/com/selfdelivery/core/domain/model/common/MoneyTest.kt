package com.selfdelivery.core.domain.model.common

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MoneyTest {

    @Test
    fun `ofCents guarda o valor em centavos`() {
        assertEquals(1050L, Money.ofCents(1050).cents)
    }

    @Test
    fun `zero centavos é válido e igual a ZERO`() {
        assertEquals(Money.ZERO, Money.ofCents(0))
    }

    @ParameterizedTest
    @ValueSource(longs = [-1L, Long.MIN_VALUE])
    fun `ofCents rejeita centavos negativos`(cents: Long) {
        assertFailsWith<IllegalArgumentException> { Money.ofCents(cents) }
    }

    @ParameterizedTest
    @CsvSource(
        "10.50, 1050",
        "10.5, 1050",
        "10, 1000",
        "10.500, 1050",
        "0.01, 1",
        "0, 0",
    )
    fun `ofReais converte reais em centavos independente da escala`(reais: BigDecimal, expectedCents: Long) {
        assertEquals(Money.ofCents(expectedCents), Money.ofReais(reais))
    }

    @ParameterizedTest
    @ValueSource(strings = ["10.505", "0.001", "-0.004"])
    fun `ofReais rejeita fração de centavo em vez de arredondar`(reais: BigDecimal) {
        assertFailsWith<IllegalArgumentException> { Money.ofReais(reais) }
    }

    @Test
    fun `ofReais rejeita valor negativo`() {
        assertFailsWith<IllegalArgumentException> { Money.ofReais(BigDecimal("-0.01")) }
    }

    @Test
    fun `ofReais rejeita valor que não cabe em Long`() {
        assertFailsWith<IllegalArgumentException> { Money.ofReais(BigDecimal("92233720368547758.08")) }
    }

    @Test
    fun `soma dois valores`() {
        assertEquals(Money.ofCents(1300), Money.ofCents(1050) + Money.ofCents(250))
    }

    @Test
    fun `soma que estoura Long lança ArithmeticException`() {
        assertFailsWith<ArithmeticException> { Money.ofCents(Long.MAX_VALUE) + Money.ofCents(1) }
    }

    @Test
    fun `subtrai dois valores`() {
        assertEquals(Money.ofCents(800), Money.ofCents(1050) - Money.ofCents(250))
    }

    @Test
    fun `subtrair valor igual resulta em ZERO`() {
        assertEquals(Money.ZERO, Money.ofCents(500) - Money.ofCents(500))
    }

    @Test
    fun `subtrair valor maior é rejeitado`() {
        assertFailsWith<IllegalArgumentException> { Money.ofCents(500) - Money.ofCents(501) }
    }

    @Test
    fun `valor menor é menor que valor maior`() {
        assertTrue(Money.ofCents(999) < Money.ofCents(1000))
        assertFalse(Money.ofCents(1000) < Money.ofCents(999))
    }

    @Test
    fun `valores iguais não são menores nem maiores um que o outro`() {
        assertTrue(Money.ofCents(1000) <= Money.ofCents(1000))
        assertTrue(Money.ofCents(1000) >= Money.ofCents(1000))
    }
}

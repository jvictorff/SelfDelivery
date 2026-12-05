package com.selfdelivery.core.domain.model.common

import java.math.BigDecimal
import java.math.RoundingMode

@JvmInline
value class Money private constructor(val cents: Long) {

    init {
        require(isZeroOrPositive(cents)) {
            "Valor inválido: $cents não pode ser negativo"
        }
    }

    companion object {
        val ZERO = Money(0L)
        private fun isZeroOrPositive(cents: Long) = cents >= 0

        fun ofCents(cents: Long): Money = Money(cents)
        fun ofCentsOrNull(cents: Long): Money? = if (isZeroOrPositive(cents)) Money(cents) else null
        fun ofReais(reais: Long): Money = Money(Math.multiplyExact(reais, 100L))
        fun ofReaisOrNull(reais: Long): Money? =
            if (isZeroOrPositive(reais)) Money(Math.multiplyExact(reais, 100L)) else null

        fun ofReais(reais: BigDecimal): Money {
            val cents = reais
                .multiply(BigDecimal(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact()
            return Money(cents)
        }
    }
}
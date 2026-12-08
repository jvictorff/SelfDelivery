package com.selfdelivery.core.domain.model.common

import java.math.BigDecimal

/**
 * Valor monetário em reais, guardado como centavos inteiros.
 *
 * Decisões:
 * - `Long` em centavos (e não `Double`) para que toda conta seja exata.
 * - Nunca negativo: o app não tem conceito de saldo devedor. O invariante fica no `init`,
 *   então nenhum caminho de criação ou operação o contorna.
 * - Sem moeda: o app opera só em BRL (YAGNI; reavaliar se houver outra moeda).
 * - Fração de centavo é rejeitada, não arredondada: este domínio não gera frações
 *   (não há porcentagens nem rateios), então uma fração indica entrada inválida.
 */
@JvmInline
value class Money private constructor(val cents: Long) : Comparable<Money> {

    init {
        require(cents >= 0) { "Money não pode ser negativo: $cents centavos" }
    }

    override fun compareTo(other: Money): Int = cents.compareTo(other.cents)

    operator fun plus(other: Money): Money = Money(Math.addExact(cents, other.cents))

    operator fun minus(other: Money): Money {
        require(other <= this) { "Não é possível subtrair $other de $this: o resultado seria negativo" }
        return Money(cents - other.cents)
    }

    fun toBigDecimal(): BigDecimal = BigDecimal.valueOf(cents, 2)
    override fun toString(): String = toBigDecimal().toPlainString()

    companion object {
        val ZERO = Money(0)

        // Usa java.math, o que prende este módulo à JVM (bloqueia KMP). Decisão consciente por ora.
        private val MAX_CENTS = BigDecimal.valueOf(Long.MAX_VALUE)

        fun ofCents(cents: Long): Money = Money(cents)

        fun ofReais(reais: BigDecimal): Money {
            require(reais.stripTrailingZeros().scale() <= 2) {
                "Money não aceita fração de centavo: $reais"
            }
            val cents = reais.movePointRight(2)
            require(cents <= MAX_CENTS) { "Valor excede o máximo suportado: $reais" }
            return Money(cents.longValueExact())
        }
    }
}

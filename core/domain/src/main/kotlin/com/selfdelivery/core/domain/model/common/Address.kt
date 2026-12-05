package com.selfdelivery.core.domain.model.common

data class Address(
    val completeAddress: String,
    val number: String?,
    val street: String?,
    val complement: String?,
    val city: String?,
    val zipCode: ZipCode?,
    val coordinates: Coordinates? = null

)



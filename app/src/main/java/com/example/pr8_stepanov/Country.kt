package com.example.pr8_stepanov

data class Country(
    val name: Name?,
    val capital: List<String>?,
    val population: Long?,
    val region: String?
)

data class Name(
    val common: String?,
    val official: String?
)

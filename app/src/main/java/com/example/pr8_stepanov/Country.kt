package com.example.pr8_stepanov

import com.google.gson.annotations.SerializedName

data class Country(
    @SerializedName("name")
    val name: String?,
    @SerializedName("capital")
    val capital: String?,
    @SerializedName("population")
    val population: Long?,
    @SerializedName("region")
    val region: String?
)
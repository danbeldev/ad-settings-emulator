package ru.herman.project.data.network.models

data class PayoutRequest(
    val account: String,      // номер аккаунта Payeer
    val amount: Double,       // сумма вывода
    val currency: String = "RUB",     // валюта (например, USD, RUB)
    val apiId: String,        // ID вашего API в Payeer
    val apiKey: String        // Ключ API Payeer
)
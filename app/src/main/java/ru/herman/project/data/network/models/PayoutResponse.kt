package ru.herman.project.data.network.models

data class PayoutResponse(
    val status: String,       // статус запроса (например, success или error)
    val message: String?      // сообщение в случае ошибки
)
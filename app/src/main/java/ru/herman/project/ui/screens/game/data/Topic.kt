package ru.herman.project.ui.screens.game.data

data class Topic(
    val title: String
)

fun getTopics(): List<Topic> = listOf(
    Topic("Сложения и вычетания"),
    Topic("Таблица умножения"),
    Topic("Сравнения"),
    Topic("Математическая арифметика"),
).sortedBy { it.title }
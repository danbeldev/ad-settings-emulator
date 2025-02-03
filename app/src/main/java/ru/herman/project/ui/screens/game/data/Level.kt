package ru.herman.project.ui.screens.game.data

data class Level(
    val oneNumber: Int,
    val twoNumber: Int,
    val primer: String,
    val correctAnswer: String,
    val answers: List<String>,
    val question: String,
)
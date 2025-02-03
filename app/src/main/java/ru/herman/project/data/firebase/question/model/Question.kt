package ru.herman.project.data.firebase.question.model

import com.google.firebase.database.DataSnapshot

data class Question(
    val id: String,
    val url: String,
    val title: String,
    val text: String,
    val reward: Double,
    val timeSec: Int,

    val use: List<String> // users id
)

fun DataSnapshot.mapQuestion(): Question {
    return Question(
        id = child("id").value.toString(),
        url = child("url").value.toString(),
        title = child("title").value.toString(),
        text = child("text").value.toString(),
        timeSec = child("timeSec").value.toString().toIntOrNull() ?: 30,
        reward = child("reward").value.toString().toDoubleOrNull() ?: 0.0,
        use = child("use").children.map { it.value.toString() }
    )
}

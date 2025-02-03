package ru.herman.project.ui.screens.game.data

import com.google.firebase.database.DataSnapshot

data class Rating(
    val rating: Int?,
    val username: String,
    val userId: String
)

enum class RatingType(val text: String, val to: Int) {
    Beginner("Новичок", 0),
    Average("Среднее", 500),
    Experienced("Опытный", 1000),
    Professional("Профессионал", 2000)
}

fun getRatingType(rating: Int): Pair<RatingType, RatingType> {
    return if(rating < 500){
        Pair(RatingType.Beginner, RatingType.Average)
    }else if(rating in 500..999){
        Pair(RatingType.Average, RatingType.Experienced)
    }else if(rating in 1000..1999){
        Pair(RatingType.Average, RatingType.Experienced)
    }else {
        Pair(RatingType.Professional, RatingType.Professional)
    }
}

fun DataSnapshot.mapRating(): Rating {
    return Rating(
        rating = child("rating").value.toString().toIntOrNull(),
        username = child("username").value.toString(),
        userId = child("userId").value.toString()
    )
}
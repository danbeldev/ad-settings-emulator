package ru.herman.project.ui.screens.game.data

import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlin.math.pow
import kotlin.math.sqrt

class GameDataStore {

    private val db = Firebase.database

    fun getAll(onSuccess: (List<Rating>) -> Unit) {
        db.reference.child("ratings").limitToFirst(500).get()
            .addOnSuccessListener { onSuccess(it.children.map { it.mapRating() }.sortedByDescending { it.rating }) }
    }

    fun getLevels(
        topic: String
    ): List<Level> {
        return when(topic){
            "Таблица умножения" -> {
                val levels = ArrayList<Level>()

                repeat(10){
                    val one = (2..9).random()
                    val two = (2..9).random()
                    var correctAnswer = (one * two).toString()
                    val answers = ArrayList<String>()
                    val type = getType(one, two)
                    var primer = ""

                    if(type == "Выберите истина или ложь"){
                        answers.add("👎")
                        answers.add("👍")
                        val i = (0..1).random()
                        if(i == 0){
                            primer = "$one * $two = $correctAnswer"
                            correctAnswer = "👍"
                        }else {
                            primer = "$one * $two = ${(correctAnswer.toInt() + (1..5).random())}"
                            correctAnswer = "👎"
                        }
                    }else if(type == "Используйте картинку, чтобы выполнить действия"){
                        repeat(one){
                            primer += "\uD83C\uDF4E"
                        }

                        primer += "\n"
                        primer += "×"
                        primer += "\n"

                        repeat(two){
                            primer += "\uD83C\uDF4E"
                        }

                        answers.add(correctAnswer)
                        repeat(4){
                            val answer = ((correctAnswer.toInt() / 2)..correctAnswer.toInt() + 10).random()
                            answers.add(answer.toString())
                        }
                    }else{
                        primer = "$one * $two = ?"
                        answers.add(correctAnswer)
                        repeat(4){
                            val answer = ((correctAnswer.toInt() / 2)..correctAnswer.toInt() + 10).random()
                            answers.add(answer.toString())
                        }
                    }

                    val level = Level(
                        oneNumber = one,
                        twoNumber = two,
                        correctAnswer = correctAnswer,
                        answers = answers.shuffled(),
                        question = type,
                        primer = primer
                    )

                    levels.add(level)
                }

                levels
            }
            "Сравнения" -> {
                val levels = ArrayList<Level>()

                repeat(10){
                    val one = (2..9).random()
                    val two = (2..9).random()
                    var correctAnswer = (one * two).toString()
                    val answers = ArrayList<String>()
                    val type = "Выберите истина или ложь"
                    var primer = ""

                    answers.add("👎")
                    answers.add("👍")
                    when ((0..4).random()) {
                        0 -> {
                            primer = "$one = $two"
                            correctAnswer = if(one == two) "👍" else "👎"
                        }
                        1 -> {
                            primer = "$one > $two"
                            correctAnswer = if(one > two) "👍" else "👎"
                        }
                        2 -> {
                            primer = "$one >= $two"
                            correctAnswer = if(one >= two) "👍" else "👎"
                        }
                        3 -> {
                            primer = "$one <= $two"
                            correctAnswer = if(one <= two) "👍" else "👎"
                        }
                        else -> {
                            primer = "$one < $two"
                            correctAnswer = if(one < two) "👍" else "👎"
                        }
                    }

                    val level = Level(
                        oneNumber = one,
                        twoNumber = two,
                        correctAnswer = correctAnswer,
                        answers = answers.shuffled(),
                        question = type,
                        primer = primer
                    )

                    levels.add(level)
                }

                levels
            }
            "Дроби" -> {
                val levels = ArrayList<Level>()

                repeat(10){
                    val one = (2..9).random()
                    val two = (2..9).random()
                    var correctAnswer = (one / two).toString()
                    val answers = ArrayList<String>()
                    val type = getType(one, two)
                    var primer = ""

                    if(type == "Выберите истина или ложь"){
                        answers.add("👎")
                        answers.add("👍")
                        val i = (0..1).random()
                        if(i == 0){
                            primer = "$one ÷ $two = $correctAnswer"
                            correctAnswer = "👍"
                        }else {
                            primer = "$one ÷ $two = ${(correctAnswer.toInt() + (1..5).random())}"
                            correctAnswer = "👎"
                        }
                    }else if(type == "Используйте картинку, чтобы выполнить действия"){
                        repeat(one){
                            primer += "\uD83C\uDF4E"
                        }

                        primer += "\n"
                        primer += "÷"
                        primer += "\n"

                        repeat(two){
                            primer += "\uD83C\uDF4E"
                        }

                        answers.add(correctAnswer)
                        repeat(4){
                            val answer = ((correctAnswer.toInt() / 2)..correctAnswer.toInt() + 10).random()
                            answers.add(answer.toString())
                        }
                    }else{
                        primer = "$one ÷ $two = ?"
                        answers.add(correctAnswer)
                        repeat(4){
                            val answer = ((correctAnswer.toInt() / 2)..correctAnswer.toInt() + 10).random()
                            answers.add(answer.toString())
                        }
                    }

                    val level = Level(
                        oneNumber = one,
                        twoNumber = two,
                        correctAnswer = correctAnswer,
                        answers = answers.shuffled(),
                        question = "$type, если округлить до целых",
                        primer = primer
                    )

                    levels.add(level)
                }

                levels
            }
            "Сложения и вычетания", "Математическая арифметика" -> {
                val levels = ArrayList<Level>()

                repeat(10){

                    val znack = (0..1).random()
                    val znackText = if(znack == 0) "+" else "-"

                    val one = (2..9).random()
                    val two = (2..9).random()
                    var correctAnswer = (if(znack == 0) (one + two) else (one - two)).toString()
                    val answers = ArrayList<String>()
                    val type = getType(one, two)
                    var primer = ""

                    if(type == "Выберите истина или ложь"){
                        answers.add("👎")
                        answers.add("👍")
                        val i = (0..1).random()
                        if(i == 0){
                            primer = "$one $znackText $two = $correctAnswer"
                            correctAnswer = "👍"
                        }else {
                            primer = "$one $znackText $two = ${(correctAnswer.toInt() + (1..5).random())}"
                            correctAnswer = "👎"
                        }
                    }else if(type == "Используйте картинку, чтобы выполнить действия"){
                        repeat(one){
                            primer += "\uD83C\uDF4E"
                        }

                        primer += "\n"
                        primer += znackText
                        primer += "\n"

                        repeat(two){
                            primer += "\uD83C\uDF4E"
                        }

                        answers.add(correctAnswer)
                        repeat(4){
                            val answer = ((correctAnswer.toInt() / 2)..correctAnswer.toInt() + 10).random()
                            answers.add(answer.toString())
                        }
                    }else{
                        primer = "$one $znackText $two = ?"
                        answers.add(correctAnswer)
                        repeat(4){
                            val answer = ((correctAnswer.toInt() / 2)..correctAnswer.toInt() + 10).random()
                            answers.add(answer.toString())
                        }
                    }

                    val level = Level(
                        oneNumber = one,
                        twoNumber = two,
                        correctAnswer = correctAnswer,
                        answers = answers.shuffled(),
                        question = type,
                        primer = primer
                    )

                    levels.add(level)
                }

                levels
            }
            "Экспернеты и корни" -> {
                val levels = ArrayList<Level>()

                repeat(10){

                    val znack = (0..1).random()
                    val znackText = if(znack == 0) "^" else "√"

                    val one = (2..9).random()
                    val two = (2..9).random()
                    var correctAnswer = (if(znack == 0) (one.toDouble().pow(two)) else (sqrt(one.toDouble()))).toString()
                    val answers = ArrayList<String>()
                    val type = getType(one, two)
                    var primer = ""

                    if(type == "Выберите истина или ложь"){
                        answers.add("👎")
                        answers.add("👍")
                        val i = (0..1).random()
                        if(i == 0){
                            primer = "$one $znackText $two = $correctAnswer"
                            correctAnswer = "👍"
                        }else {
                            primer = "$one $znackText $two = ${(correctAnswer.toDouble() + (1..5).random())}"
                            correctAnswer = "👎"
                        }
                    }else if(type == "Используйте картинку, чтобы выполнить действия"){
                        repeat(one){
                            primer += "\uD83C\uDF4E"
                        }

                        primer += "\n"
                        primer += znackText
                        primer += "\n"

                        repeat(two){
                            primer += "\uD83C\uDF4E"
                        }

                        answers.add(correctAnswer)
                        repeat(4){
                            val answer = ((correctAnswer.toInt() / 2)..correctAnswer.toInt() + 10).random()
                            answers.add(answer.toString())
                        }
                    }else{
                        primer = "$one $znackText $two = ?"
                        answers.add(correctAnswer)
                        repeat(4){
                            val answer = ((correctAnswer.toInt() / 2)..correctAnswer.toInt() + 10).random()
                            answers.add(answer.toString())
                        }
                    }

                    val level = Level(
                        oneNumber = one,
                        twoNumber = two,
                        correctAnswer = correctAnswer,
                        answers = answers.shuffled(),
                        question = type,
                        primer = primer
                    )

                    levels.add(level)
                }

                levels
            }
            else -> emptyList()
        }
    }

    private fun getType(one: Int, two: Int): String {
        return "Выберите истина или ложь"
//        if(one <= 5 && two <= 5){
//            return when ((0..2).random()) {
//                0 -> {
//                    "Сколько будет"
//                }
//                1 -> {
//                    "Выберите истина или ложь"
//                }
//                else -> {
//                    "Используйте картинку, чтобы выполнить действия"
//                }
//            }
//        }else{
//            return when ((0..1).random()) {
//                0 -> {
//                    "Сколько будет"
//                }
//                else -> {
//                    "Выберите истина или ложь"
//                }
//            }
//        }
    }
}
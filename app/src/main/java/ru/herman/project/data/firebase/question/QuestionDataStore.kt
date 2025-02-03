package ru.herman.project.data.firebase.question

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.database
import ru.herman.project.data.firebase.question.model.Question
import ru.herman.project.data.firebase.question.model.mapQuestion

class QuestionDataStore {

    private val database = Firebase.database

    fun getAll(onSuccess: (List<Question>) -> Unit) {
        database.reference.child("questions").get()
            .addOnSuccessListener {
                onSuccess(it.children.map { it.mapQuestion() })
            }
    }

    fun getById(id: String, onSuccess: (Question) -> Unit) {
        database.reference.child("questions").child(id).get()
            .addOnSuccessListener { onSuccess(it.mapQuestion()) }
    }

    fun completed(id: String, balance: Double, questionBalance: Double, onSuccess: () -> Unit) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        database.reference.child("questions").child(id).child("use")
            .child(userId).setValue(userId)
            .addOnSuccessListener {
                database.reference.child("users").child(userId).child("balance")
                    .setValue(balance)
                    .addOnSuccessListener {
                        database.reference.child("users").child(userId).child("questionBalance")
                            .setValue(questionBalance)
                            .addOnSuccessListener {
                                onSuccess()
                            }
                    }
            }
    }

    fun create(question: Question, onSuccess: () -> Unit) {
        database.reference.child("questions").child(question.id).setValue(question)
            .addOnSuccessListener { onSuccess() }
    }

    fun remove(id: String, onSuccess: () -> Unit) {
        database.reference.child("questions").child(id).setValue(null)
            .addOnSuccessListener { onSuccess() }
    }
}
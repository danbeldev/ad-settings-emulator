package ru.herman.project.data.firebase.link

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.database
import ru.herman.project.data.firebase.link.models.Link
import ru.herman.project.data.firebase.link.models.LinkType
import ru.herman.project.data.firebase.link.models.mapLink

class LinkDataStore {

    private val database = Firebase.database

    fun getAll(onSuccess: (List<Link>) -> Unit) {
        database.reference.child("links").get().addOnSuccessListener {
            onSuccess(it.children.map { it.mapLink() })
        }
    }

    fun getRandom(type: LinkType, onSuccess: (Link) -> Unit) {
        getAll {
            it.filter { it.type == type }.randomOrNull()?.let { onSuccess(it) }
        }
    }

    fun completed(id: String, balance: Double, onSuccess: () -> Unit) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        database.reference.child("links").child(id).child("use")
            .child(userId).setValue(userId)
            .addOnSuccessListener {
                database.reference.child("users").child(userId).child("balance")
                    .setValue(balance)
                    .addOnSuccessListener { onSuccess() }
            }
    }

    fun create(link: Link, onSuccess: () -> Unit) {
        database.reference.child("links").child(link.id).setValue(link)
            .addOnSuccessListener { onSuccess() }
    }

    fun remove(id: String, onSuccess: () -> Unit) {
        database.reference.child("links").child(id).setValue(null)
            .addOnSuccessListener { onSuccess() }
    }
}
package ru.herman.project.data.firebase

import com.google.firebase.database.FirebaseDatabase
import ru.herman.project.data.firebase.user.model.User
import java.util.UUID

class MyLeadService {

    private val database = FirebaseDatabase.getInstance().reference

    fun getPlayerId(user: User, onSuccess: (String) -> Unit) {
        user.myLeadPlayerId?.let { myLeadPlayerId ->
            onSuccess(myLeadPlayerId)
            return
        }
        val playerId = UUID.randomUUID().toString()
        database.child("my_lead_players").child(playerId).child("user_id")
            .setValue(user.id)
            .addOnSuccessListener {
                database.child("users").child(user.id).child("myLeadPlayerId")
                    .setValue(playerId)
                    .addOnSuccessListener {
                        user.myLeadPlayerId = playerId
                        onSuccess(playerId)
                    }
            }
    }
}
package ru.herman.project.data.firebase.referral_link

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import ru.herman.project.data.firebase.referral_link.model.ReferralLink
import ru.herman.project.data.firebase.referral_link.model.mapReferralLink
import ru.herman.project.data.firebase.user.UserDataStore
import ru.herman.project.data.firebase.user.model.mapUser

class ReferralLinkDataStore {

    private val db = Firebase.database
    private val auth = FirebaseAuth.getInstance()
    private val userDataStore = UserDataStore()

    fun get(id: String, onSuccess: (ReferralLink) -> Unit, onFailed: (String) -> Unit) {
        try {
            db.reference.child("referral_link_1").child(id).get()
                .addOnSuccessListener {
                    val referralLink = it.mapReferralLink()

                    if(referralLink.id == "null" || referralLink.userId == "null"){
                        onFailed("Not found")
                        return@addOnSuccessListener
                    }

                    userDataStore.updateActiveReferralLink(referralLink){
                        onSuccess(referralLink)
                    }
                }
                .addOnFailureListener { onFailed(it.message.toString()) }
        }catch (e:Exception){
            onFailed("try " + e.message.toString())
        }
    }

    fun create(onSuccess: (String) -> Unit) {
        val userId = auth.currentUser?.uid ?: return
        val id = getRandomString(6)

        val model = ReferralLink(
            id = id,
            userId = userId
        )

        userDataStore.getReferralLink { link ->
            if(link == "null"){
                db.reference.child("referral_link_1").child(id).setValue(model)
                    .addOnSuccessListener {
                        userDataStore.updateReferralLink(id){
                            onSuccess(id)
                        }
                    }
            }else {
                onSuccess(link)
            }
        }
    }

    fun referralReward(reward: Double, onSuccess: () -> Unit) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        db.reference.child("users_1").child(userId).get()
            .addOnSuccessListener {
                val user = it.mapUser()
                db.reference.child("users_1").child(userId).child("balance")
                    .setValue((user.balance.toString().toDoubleOrNull() ?: 0.0) + reward)
                    .addOnSuccessListener {
                        db.reference.child("users_1").child(userId).child("refSum")
                            .setValue(user.refSum + reward)
                            .addOnSuccessListener { onSuccess() }
                    }
            }
    }

    private fun getRandomString(length: Int) : String {
        val allowedChars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
        return (1..length)
            .map { allowedChars.random() }
            .joinToString("")
    }
}
package ru.herman.project.data.firebase.user

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import org.joda.time.LocalDate
import ru.herman.project.data.firebase.referral_link.model.ReferralLink
import ru.herman.project.data.firebase.referral_link.model.mapReferralLink
import ru.herman.project.data.firebase.user.model.User
import ru.herman.project.data.firebase.user.model.UserIsOnline
import ru.herman.project.data.firebase.user.model.mapUser

class UserDataStore {

    private val database = Firebase.database
    private val userId = FirebaseAuth.getInstance().currentUser?.uid

    fun get(
        onSuccess: (User) -> Unit
    ) {
        userId ?: return

        database.reference.child("users")
            .child(userId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val user = snapshot.mapUser()
                    onSuccess(user)
                }

                override fun onCancelled(error: DatabaseError) {

                }
            })
    }

    fun getSingle(
        onSuccess: (User) -> Unit
    ) {
        userId ?: return

        database.reference.child("users").child(userId).get()
            .addOnSuccessListener { onSuccess(it.mapUser()) }
    }

    fun getAll(onSuccess: (List<User>) -> Unit) {
        database.reference.child("users").get()
            .addOnSuccessListener { onSuccess(it.children.map { it.mapUser() }) }
    }

    fun updateBalance(balance: Double, countAd: Int) {
        userId ?: return

        database.reference.child("users")
            .child(userId)
            .child("balance")
            .setValue(balance)
            .addOnSuccessListener {
                database.reference.child("users")
                    .child(userId)
                    .child("countAd")
                    .setValue(countAd)
            }
    }

    fun getReferralLink(onSuccess: (String) -> Unit) {
        userId ?: return

        database.reference.child("users")
            .child(userId)
            .child("referralLink")
            .get()
            .addOnSuccessListener { onSuccess(it.value.toString()) }
    }

    fun updateReferralLink(link: String, onSuccess: () -> Unit) {
        userId ?: return

        database.reference.child("users")
            .child(userId)
            .child("referralLink")
            .setValue(link)
            .addOnSuccessListener { onSuccess() }
    }

    fun updateActiveReferralLink(
        referralLink: ReferralLink,
        onSuccess: () -> Unit
    ) {
        userId ?: return

        database.reference.child("users")
            .child(userId)
            .child("activeReferralLink")
            .setValue(referralLink)
            .addOnSuccessListener {
                database.reference.child("users")
                    .child(referralLink.userId)
                    .child("countReferral")
                    .get()
                    .addOnSuccessListener {
                        database.reference.child("users")
                            .child(referralLink.userId)
                            .child("countReferral")
                            .setValue((it.value.toString().toIntOrNull() ?: 0) + 1)
                            .addOnSuccessListener { onSuccess() }
                    }
            }
    }

    fun getActiveReferralLink(
        onSuccess: (ReferralLink) -> Unit
    ) {
        userId ?: return

        database.reference.child("users")
            .child(userId)
            .child("activeReferralLink")
            .get()
            .addOnSuccessListener { onSuccess(it.mapReferralLink()) }
    }

    fun updateRewardPositions(id: String, rewardPositions: List<Int>) {
        database.reference.child("users")
            .child(id)
            .child("rewardPositions")
            .setValue(rewardPositions)
    }

    fun updateCountAdCaptcha(count: Int) {
        userId ?: return

        database.reference.child("users")
            .child(userId)
            .child("countAdCaptcha")
            .setValue(count)
    }

    fun updateCurrentCountAdInDays(count: Long) {
        userId ?: return

        database.reference.child("users")
            .child(userId)
            .child("currentCountAdInDays")
            .setValue(count)
            .addOnSuccessListener {
                database.reference.child("users")
                    .child(userId)
                    .child("lastDateUpdateCountAd")
                    .setValue(LocalDate.now().dayOfYear)
            }
    }

    fun updateMaxCountAdInDays(userId: String, count: Long, onSuccess: () -> Unit) {
        database.reference.child("users")
            .child(userId)
            .child("maxCountAdInDays")
            .setValue(count)
            .addOnSuccessListener { onSuccess() }
    }

    companion object {
        fun updateIsOnline(
            isOnline: Boolean,
            ip: String,
            deviceId: String,
            userId: String? = Firebase.auth.currentUser?.uid,
            onSuccess: () -> Unit = {}
        ) {
            userId ?: return

            val ref = Firebase.database.reference.child("ip_users_v2").child(ip.replace(".", "_"))

            if (isOnline) {
                val model = UserIsOnline(ip = ip, deviceId = deviceId)
                ref.setValue(model).addOnSuccessListener { onSuccess() }
            }else {
                ref.removeValue().addOnSuccessListener { onSuccess() }
            }
        }

        fun checkUserPublicIp(ip: String, deviceId: String, onSuccess: (Boolean) -> Unit) {
            Firebase.database.reference.child("ip_users_v2").child(ip.replace(".", "_")).get()
                .addOnSuccessListener {
                    onSuccess(!it.exists() || it.child("deviceId").value == deviceId)
                }
        }

        fun updateEnable60Seconds(enable60Seconds: Boolean, userId: String? = Firebase.auth.currentUser?.uid) {
            userId ?: return
            Firebase.database.reference.child("users")
                .child(userId)
                .child("enable60Seconds")
                .setValue(enable60Seconds)
        }

        fun updateCountWatchAd60Seconds(countWatchAd60Seconds: Int, userId: String? = Firebase.auth.currentUser?.uid) {
            userId ?: return
            Firebase.database.reference.child("users")
                .child(userId)
                .child("countWatchAd60Seconds")
                .setValue(countWatchAd60Seconds)
        }
    }
}
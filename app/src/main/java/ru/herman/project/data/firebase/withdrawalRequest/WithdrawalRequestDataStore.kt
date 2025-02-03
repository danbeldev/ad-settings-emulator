package ru.herman.project.data.firebase.withdrawalRequest

import android.content.Context
import android.os.Debug
import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import com.scottyab.rootbeer.RootBeer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import ru.herman.project.common.RootUtils
import ru.herman.project.data.firebase.referral_link.model.ReferralLink
import ru.herman.project.data.firebase.user.model.User
import ru.herman.project.data.firebase.user.model.mapUser
import ru.herman.project.data.firebase.user.model.roundToDecimals
import ru.herman.project.data.firebase.utils.model.Utils
import ru.herman.project.data.firebase.withdrawalRequest.model.WithdrawalRequest
import ru.herman.project.data.firebase.withdrawalRequest.model.WithdrawalRequestStatistics
import ru.herman.project.data.firebase.withdrawalRequest.model.WithdrawalRequestStatus
import ru.herman.project.data.firebase.withdrawalRequest.model.WithdrawalRequestType
import ru.herman.project.data.firebase.withdrawalRequest.model.mapWithdrawalRequest
import ru.herman.project.data.network.payeerApi
import java.util.Date
import java.util.UUID

class WithdrawalRequestDataStore {

    private val auth = FirebaseAuth.getInstance()
    private val database = Firebase.database
    private val userId = auth.currentUser?.uid

    private val key = "withdrawal_request"

    fun getAll(onSuccess: (List<WithdrawalRequest>) -> Unit, onError: (message: String) -> Unit = {}) {
        database.reference.child(key).get()
            .addOnSuccessListener {
                val withdrawalRequests = it.children.map { it.mapWithdrawalRequest() }

                onSuccess(withdrawalRequests.sortedByDescending { it.date ?: 0 })
            }
            .addOnFailureListener {
                onError(it.message ?: "Ошибка")
            }
    }

    fun create(
        context: Context,
        refLinkPercent: Int,
        withdrawalRequest: WithdrawalRequest,
        activeReferralLink: ReferralLink? = null,
        utils: Utils,
        user: User,
        enableFullMode: Boolean,
        onMessage: (String) -> Unit,
        onCompleteListener: (Task<Void>) -> Unit = {}
    ) {
        userId ?: return

        if (RootUtils.isVirtualSpaceDetected(context) || RootUtils.checkVirtualEnvironment() || RootUtils.checkRunningProcesses(
                context
            ) || RootUtils.isFakeDevice() || Debug.isDebuggerConnected() || RootBeer(context).isRooted
        ) {
            return
        }

        val id = UUID.randomUUID().toString()

        withdrawalRequest.id = id
        withdrawalRequest.userId = userId
        withdrawalRequest.date = Date().time

        database.reference.child("users").child(userId).child("balance").get()
            .addOnSuccessListener { res ->
               if (withdrawalRequest.sum != roundToDecimals(res.value.toString().toDoubleOrNull() ?: 0.0, 3)) {
                   return@addOnSuccessListener
               }

                withdrawalRequest.sum = if (enableFullMode) withdrawalRequest.sum else utils.min_price_withdrawal_request

                database.reference.child(key).child(id)
                    .setValue(withdrawalRequest)
                    .addOnSuccessListener {

                        database.reference.child(key).child(id).child("sum")
                            .setValue(if (enableFullMode) res.value.toString().toDoubleOrNull() ?: 0.0 else utils.min_price_withdrawal_request)

                        database.reference.child("users").child(userId)
                            .setValue(user.clearReward(withdrawalRequest.sum))
                            .addOnCompleteListener {
                                if (activeReferralLink != null) {
                                    database.reference.child("users")
                                        .child(activeReferralLink.userId)
                                        .get()
                                        .addOnSuccessListener {
                                            val refUser = it.mapUser()
                                            val sum =
                                                refUser.balance.toString().toDoubleOrNull() ?: 0.0
                                            database.reference.child("users")
                                                .child(activeReferralLink.userId)
                                                .child("balance")
                                                .setValue(sum + ((refLinkPercent.toDouble() * withdrawalRequest.sum) / 100))
                                                .addOnSuccessListener {
                                                    database.reference.child("users")
                                                        .child(activeReferralLink.userId)
                                                        .child("refSum")
                                                        .setValue(refUser.refSum + ((refLinkPercent.toDouble() * withdrawalRequest.sum) / 100))
                                                        .addOnCompleteListener {
                                                            CoroutineScope(Dispatchers.IO).launch {
                                                                transfer(
                                                                    user,
                                                                    utils,
                                                                    withdrawalRequest,
                                                                    onMessage,
                                                                    onSuccess = {
                                                                        onCompleteListener(it)
                                                                    })
                                                            }
                                                        }
                                                }
                                        }
                                } else {
                                    CoroutineScope(Dispatchers.IO).launch {
                                        transfer(
                                            user,
                                            utils,
                                            withdrawalRequest,
                                            onMessage,
                                            onSuccess = {
                                                onCompleteListener(it)
                                            })
                                    }
                                }
                            }
                    }
            }
    }

    private suspend fun transfer(
        user: User,
        utils: Utils,
        withdrawalRequest: WithdrawalRequest,
        onMessage: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        try {
            database.reference.child(key).child(withdrawalRequest.id)
                .child("isSuspicion")
                .setValue(!validBalance(user, utils))
                .await()

            if (withdrawalRequest.type == WithdrawalRequestType.Payeer && utils.payeer_transfer_enable && validBalance(
                    user,
                    utils
                ) && user.balance <= utils.maxSumAutoRequest
            ) {
                val response =
                    payeerApi.transfer(withdrawalRequest.sum, withdrawalRequest.payerrNumber!!)
                withContext(Dispatchers.Main) {
                    if (!response.isSuccessful) {
                        onMessage("Ваша заявка на ручной проверки проверка занимает до 24 часов")
                        onSuccess()
                    } else {
                        database.reference.child(key).child(withdrawalRequest.id)
                            .child("transfer").setValue(true).addOnSuccessListener {
                                onSuccess()
                            }
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    onMessage("Ваша заявка на ручной проверки проверка занимает до 24 часов")
                    onSuccess()
                }
            }
        } catch (e: Exception) {
            Log.e("transfer", e.toString())
            withContext(Dispatchers.Main) {
                onMessage("Ваша заявка на ручной проверки проверка занимает до 24 часов")
                onSuccess()
            }
        }
    }

    private fun validBalance(user: User, utils: Utils): Boolean { // 112 329 23 12
        val chancesMax = maxOf(
            utils.chances.maxByOrNull { it.probability }?.value ?: 0.0,
            utils.adClickChances.maxByOrNull { it.probability }?.value ?: 0.0,
            utils.adBtNextChances.maxByOrNull { it.probability }?.value ?: 0.0,
            utils.adBtNextClickChances.maxByOrNull { it.probability }?.value ?: 0.0,
            utils.reward60Seconds.maxByOrNull { it.probability }?.value ?: 0.0
        )
        val myLead = user.my_lead_virtual_amount * utils.myLoadPriceOneVirtualAmount
        return (((user.countAd.toDouble() * chancesMax) + user.refSum) + myLead) + user.questionBalance >= user.balance
    }

    fun deleteById(id: String, onSuccess: () -> Unit, onError: (message: String) -> Unit) {
        database.reference.child(key).child(id).removeValue()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Ошибка") }
    }

    fun updateStatus(
        id: String,
        status: WithdrawalRequestStatus,
        message: String?,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit,
    ) {
        database.reference.child(key)
            .child(id)
            .child("status")
            .setValue(status)
            .addOnSuccessListener {
                database.reference.child(key)
                    .child(id)
                    .child("date")
                    .setValue(Date().time)
                    .addOnSuccessListener {
                        database.reference.child(key)
                            .child(id)
                            .child("message")
                            .setValue(message)
                            .addOnSuccessListener {
                                onSuccess()
                            }
                            .addOnFailureListener { onError(it.message ?: "Ошибка") }
                    }
                    .addOnFailureListener { onError(it.message ?: "Ошибка") }
            }
            .addOnFailureListener { onError(it.message ?: "Ошибка") }
    }

    fun getStatistics(
        isUser: Boolean,
        onSuccess: (WithdrawalRequestStatistics) -> Unit
    ) {
        getAll(onSuccess = {
            var data = it

            if (isUser) data = data.filter { it.userId == userId }

            val dataPaid = data.filter { it.status == WithdrawalRequestStatus.PAID }
            val dataWaiting = data.filter { it.status == WithdrawalRequestStatus.WAITING }
            val dataBlock = data.filter { it.status == WithdrawalRequestStatus.BLOCK }

            onSuccess(
                WithdrawalRequestStatistics(
                    sumPaid = dataPaid.sumOf { item ->
                        item.sum
                    },
                    countPaid = dataPaid.size,
                    sumWaiting = dataWaiting.sumOf { item ->
                        item.sum
                    },
                    countWaiting = dataWaiting.size,
                    countBlock = dataBlock.size,
                    sumBlock = dataBlock.sumOf { item ->
                        item.sum
                    }
                )
            )
        }, onError = {})
    }
}
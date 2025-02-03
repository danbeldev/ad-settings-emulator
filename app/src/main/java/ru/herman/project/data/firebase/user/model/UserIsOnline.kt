package ru.herman.project.data.firebase.user.model

import com.google.firebase.database.DataSnapshot

data class UserIsOnline(
    val ip: String,
    val deviceId: String
)

fun DataSnapshot.mapUserIsOnline(): UserIsOnline {
    return UserIsOnline(
        ip = child("ip").value.toString(),
        deviceId = child("deviceId").value.toString()
    )
}

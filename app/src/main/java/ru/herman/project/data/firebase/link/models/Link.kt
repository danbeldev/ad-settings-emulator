package ru.herman.project.data.firebase.link.models

import com.google.firebase.database.DataSnapshot

enum class LinkType {
    BANNER,
    SITE
}

data class Link(
    val id: String,
    val url: String,
    val reward: Double,
    val type: LinkType,

    val use: List<String> // users id
)

fun DataSnapshot.mapLink(): Link {
    return Link(
        id = child("id").value.toString(),
        url = child("url").value.toString(),
        reward = child("reward").value.toString().toDoubleOrNull() ?: 0.0,
        use = child("use").children.map { it.value.toString() },
        type = try {
            enumValueOf(child("type").value.toString())
        }catch (e: Exception) {
            LinkType.BANNER
        }
    )
}

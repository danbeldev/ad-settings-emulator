//package ru.herman.project.common
//
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.database.DatabaseReference
//import com.google.firebase.database.FirebaseDatabase
//import kotlinx.coroutines.tasks.await
//
////private const val BAN_DURATION_MS = 24 * 60 * 60 * 1000L // 24 часов в миллисекундах
//
//class WRManager(
//    private val BAN_DURATION_MS: Long
//) {
//
//    private val userId = FirebaseAuth.getInstance().currentUser?.uid!!
//
//    private val database: DatabaseReference = FirebaseDatabase.getInstance().getReference("users").child(userId)
//
//    suspend fun getSavedAdId(): String? {
//        return try {
//            val snapshot = database.child("ad_id").get().await()
//            snapshot.getValue(String::class.java)
//        } catch (e: Exception) {
//            null
//        }
//    }
//
//    suspend fun getLastUpdateTime(): Long {
//        return try {
//            val snapshot = database.child("last_update_time").get().await()
//            snapshot.getValue(Long::class.java) ?: 0
//        } catch (e: Exception) {
//            0
//        }
//    }
//
//    fun saveAdId(adId: String, isBan: Boolean) {
//        database.child("ad_id").setValue(adId)
//        if (isBan) {
//            database.child("last_update_time").setValue(System.currentTimeMillis())
//        }
//    }
//
//    suspend fun isBanned(): Boolean {
//        val lastUpdateTime = getLastUpdateTime()
//        val currentTime = System.currentTimeMillis()
//        return (currentTime - lastUpdateTime) < BAN_DURATION_MS
//    }
//
//    suspend fun getTimeUntilBanEnds(): String? {
//        val lastUpdateTime = getLastUpdateTime()
//        val banEndTime = lastUpdateTime + BAN_DURATION_MS
//        val currentTime = System.currentTimeMillis()
//
//        // Если бан уже истек, возвращаем null
//        if (currentTime >= banEndTime) return null
//
//        // Рассчитываем оставшееся время до конца бана в миллисекундах
//        val timeLeftMs = banEndTime - currentTime
//
//        // Переводим оставшееся время в часы и минуты
//        val hoursLeft = (timeLeftMs / (60 * 60 * 1000)).toInt()
//        val minutesLeft = ((timeLeftMs % (60 * 60 * 1000)) / (60 * 1000)).toInt()
//
//        // Формируем строку с правильным склонением
//        val hoursString = when (hoursLeft) {
//            1 -> "Остался 1 час"
//            in 2..4 -> "Осталось $hoursLeft часа"
//            else -> "Осталось $hoursLeft часов"
//        }
//
//        val minutesString = when (minutesLeft) {
//            1 -> "1 минута"
//            in 2..4 -> "$minutesLeft минуты"
//            else -> "$minutesLeft минут"
//        }
//
//        return "$hoursString и $minutesString"
//    }
//}
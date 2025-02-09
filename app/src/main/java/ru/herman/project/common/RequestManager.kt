//package ru.herman.project.common
//
//import com.google.firebase.database.DatabaseReference
//import com.google.firebase.database.FirebaseDatabase
//import org.joda.time.DateTime
//import org.joda.time.DateTimeZone
//import org.joda.time.format.DateTimeFormat
//
//class RequestManager(
//    private val maxSum: Double
//) {
//
//    private val database: DatabaseReference = FirebaseDatabase.getInstance().getReference("date_requests")
//    private val mskZone: DateTimeZone = DateTimeZone.forID("Europe/Moscow")
//    private val dateFormatter = DateTimeFormat.forPattern("yyyy-MM-dd")
//
//    // Метод для проверки текущей суммы за сегодня
//    fun checkAvailableSum(sum: Double, onComplete: (Boolean) -> Unit) {
//        val currentDate = DateTime.now(mskZone).toString(dateFormatter)
//
//        // Получаем текущую сумму за сегодня
//        database.child(currentDate).get().addOnSuccessListener { snapshot ->
//            val currentSum = (snapshot.child("sum").getValue(Double::class.java) ?: 0.0) + sum
//
//            // Проверяем, превышена ли максимальная сумма
//            if (currentSum < maxSum) {
//                onComplete(true)  // Можно добавлять
//            } else {
//                onComplete(false)  // Превышен лимит
//            }
//        }.addOnFailureListener {
//            onComplete(false)  // Ошибка при чтении данных
//        }
//    }
//
//    // Метод для добавления суммы к текущей
//    fun addRequest(amount: Double, onComplete: (Boolean, Double) -> Unit) {
//        val currentDate = DateTime.now(mskZone).toString(dateFormatter)
//
//        // Считываем текущую сумму за сегодня
//        database.child(currentDate).get().addOnSuccessListener { snapshot ->
//            val currentSum = snapshot.child("sum").getValue(Double::class.java) ?: 0.0
//            val newSum = currentSum + amount
//
//            if (newSum <= maxSum) {
//                // Обновляем сумму в Firebase
//                database.child(currentDate).child("sum").setValue(newSum)
//                onComplete(true, newSum)  // Успешно добавлено
//            } else {
//                onComplete(false, currentSum)  // Превышен лимит
//            }
//        }.addOnFailureListener {
//            onComplete(false, 0.0)  // Ошибка при чтении
//        }
//    }
//}
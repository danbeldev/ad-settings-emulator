package ru.herman.project.data

enum class AdType {
    REWARD_CAS,
    INTERNAL_CAS
//    Yandex,
//    Unity,
//    Chartboot,
//    PangleApp, // +-
//    IronSource, // +-
//    Liftoff,
//    MyTarget; // +
    ;

    fun next(): AdType {
        val inx = this.ordinal + 1
        return if(inx == AdType.entries.size)
            AdType.entries.first()
        else
            AdType.entries[inx]
    }
}

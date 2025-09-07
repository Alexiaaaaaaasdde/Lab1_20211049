package com.example.teleahorcado.data

object StatsRepo {
    enum class Outcome { WIN, LOSE, CANCEL }
    data class Item(val index: Int, val outcome: Outcome, val seconds: Int)

    var playerName: String = ""
    var sessionStartMillis: Long = System.currentTimeMillis()

    private var nextIndex = 1
    val history = mutableListOf<Item>()

    fun beginSession(name: String) {
        if (playerName != name) {
            playerName = name
            sessionStartMillis = System.currentTimeMillis()
            history.clear()
            nextIndex = 1
        }
    }

    fun add(outcome: Outcome, seconds: Int) {
        history += Item(nextIndex++, outcome, seconds)
    }
}


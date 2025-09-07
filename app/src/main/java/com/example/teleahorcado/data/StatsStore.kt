package com.example.teleahorcado.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class GameOutcome { WIN, LOSE, CANCEL, IN_PROGRESS }

data class GameEntry(
    val number: Int,
    var outcome: GameOutcome,
    var seconds: Int = 0
)

object StatsStore {
    var playerName: String = ""
    var sessionStart: Long = System.currentTimeMillis()
    private var currentStart: Long = 0L
    val games = mutableListOf<GameEntry>()

    fun startSession(name: String) {
        playerName = name
        sessionStart = System.currentTimeMillis()
        games.clear()
        currentStart = 0L
    }

    fun beginGame() {
        currentStart = System.currentTimeMillis()
        games += GameEntry(games.size + 1, GameOutcome.IN_PROGRESS, 0)
    }

    fun finishWin()  = finish(GameOutcome.WIN)
    fun finishLose() = finish(GameOutcome.LOSE)
    fun cancelIfInProgress() {
        if (games.lastOrNull()?.outcome == GameOutcome.IN_PROGRESS) finish(GameOutcome.CANCEL)
    }

    private fun finish(out: GameOutcome) {
        val last = games.lastOrNull() ?: return
        if (last.outcome != GameOutcome.IN_PROGRESS) return
        val secs = ((System.currentTimeMillis() - currentStart) / 1000.0).roundToInt()
        last.outcome = out
        last.seconds = secs
        currentStart = 0L
    }

    fun formattedSessionStart(): String {
        val df = SimpleDateFormat("dd/MM/yyyy — hh:mma", Locale("es", "ES"))
        return df.format(Date(sessionStart))
    }
}

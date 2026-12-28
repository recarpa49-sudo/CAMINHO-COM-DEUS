package com.caminhocomdeus.data

import android.content.Context
import java.util.Calendar
import java.util.TimeZone

/**
 * Sequência de dias (streak) de leitura da Bíblia.
 *
 * Regra do diretor: conta dias seguidos; para manter a sequência, a
 * pessoa precisa entrar no app e ler pelo menos um versículo da Bíblia
 * naquele dia. Se passar um dia sem ler, a sequência é perdida e
 * recomeça em 1 na próxima leitura.
 *
 * A leitura é marcada quando um capítulo da Bíblia é exibido na tela de
 * leitura (ver MainActivity, rota "bible") — abrir o app sozinho não
 * conta.
 *
 * Usa a data local do aparelho via [Calendar] (e não java.time) porque
 * o minSdk é 24 e o projeto não usa coreLibraryDesugaring; java.time
 * quebraria no Android 7.
 */
object StreakManager {

    private const val PREFS = "streak"
    private const val KEY_LAST_READ_DAY = "last_read_day"
    private const val KEY_CURRENT = "current_streak"
    private const val KEY_BEST = "best_streak"

    data class StreakState(
        /** Dias seguidos válidos hoje (0 se a sequência já foi perdida). */
        val current: Int,
        /** Maior sequência já alcançada. */
        val best: Int,
        /** true se já leu pelo menos um versículo hoje. */
        val readToday: Boolean,
    )

    /** Estado atual, já considerando se a sequência foi perdida. */
    fun state(context: Context): StreakState {
        val prefs = prefs(context)
        val last = prefs.getLong(KEY_LAST_READ_DAY, NO_DAY)
        val stored = prefs.getInt(KEY_CURRENT, 0)
        val best = prefs.getInt(KEY_BEST, 0)
        val today = todayEpochDay()
        val current = when {
            last == today || last == today - 1 -> stored
            else -> 0 // pulou um dia (ou nunca leu): sequência perdida
        }
        return StreakState(
            current = current,
            best = best,
            readToday = last == today,
        )
    }

    /**
     * Marca a leitura de hoje. Deve ser chamado quando um capítulo da
     * Bíblia é exibido na tela de leitura. Idempotente no mesmo dia.
     */
    fun recordReadingToday(context: Context): StreakState {
        val prefs = prefs(context)
        val today = todayEpochDay()
        val last = prefs.getLong(KEY_LAST_READ_DAY, NO_DAY)
        if (last == today) return state(context)

        val stored = prefs.getInt(KEY_CURRENT, 0)
        val newCurrent = if (last == today - 1) stored + 1 else 1
        val newBest = maxOf(prefs.getInt(KEY_BEST, 0), newCurrent)
        prefs.edit()
            .putLong(KEY_LAST_READ_DAY, today)
            .putInt(KEY_CURRENT, newCurrent)
            .putInt(KEY_BEST, newBest)
            .apply()
        return StreakState(current = newCurrent, best = newBest, readToday = true)
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /**
     * Dia de hoje na data local do aparelho, como número de dias desde
     * 1970-01-01 (só a data, sem hora), para comparar dias seguidos sem
     * problema de fuso/horário de verão.
     */
    private fun todayEpochDay(): Long {
        val local = Calendar.getInstance()
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        utc.clear()
        utc.set(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH),
        )
        return utc.timeInMillis / MILLIS_PER_DAY
    }

    private const val NO_DAY = Long.MIN_VALUE
    private const val MILLIS_PER_DAY = 86_400_000L
}

package com.bob.duas

import android.content.Context
import java.time.LocalDate

object Store {
    val START: Long = LocalDate.of(2026, 11, 29).toEpochDay()
    const val NIGHTS = 7

    private fun p(c: Context) = c.getSharedPreferences("duas", Context.MODE_PRIVATE)

    fun hour(c: Context): Int = p(c).getInt("h", 22)
    fun minute(c: Context): Int = p(c).getInt("m", 0)

    fun setTime(c: Context, h: Int, m: Int) {
        p(c).edit().putInt("h", h).putInt("m", m).apply()
    }

    fun sound(c: Context): String? = p(c).getString("sound", null)

    fun setSound(c: Context, uri: String?) {
        p(c).edit().putString("sound", uri).apply()
    }

    fun mask(c: Context, night: Int): Int = p(c).getInt("n$night", 0)

    fun toggle(c: Context, night: Int, index: Int) {
        p(c).edit().putInt("n$night", mask(c, night) xor (1 shl index)).apply()
    }

    fun count(c: Context, night: Int): Int = Integer.bitCount(mask(c, night))

    fun complete(c: Context, night: Int): Boolean = count(c, night) == DUAS.size

    fun reset(c: Context) {
        val e = p(c).edit()
        for (n in 0 until NIGHTS) e.remove("n$n")
        e.apply()
    }

    fun today(): Int = (LocalDate.now().toEpochDay() - START).toInt()
}

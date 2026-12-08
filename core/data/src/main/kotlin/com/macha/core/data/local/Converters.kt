package com.macha.core.data.local

import androidx.room.TypeConverter

/** Stores `List<String>` (ordered queue, etc.) as a null-delimited string. */
object Converters {
    private const val SEP = "\u0000"

    @TypeConverter
    fun fromStringList(list: List<String>): String = list.joinToString(SEP)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(SEP)
}

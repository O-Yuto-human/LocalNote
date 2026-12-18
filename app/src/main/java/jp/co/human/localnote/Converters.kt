package jp.co.human.localnote

import androidx.room3.ColumnTypeConverter
import java.util.Date

class Converters {

    @ColumnTypeConverter
    fun fromDate(date: Date): Long = date.time

    @ColumnTypeConverter
    fun toDate(value: Long): Date = Date(value)
}
package jp.co.human.localnote

import androidx.room3.*
import java.util.Date

@Entity(tableName = "memos")
data class Memo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val title: String,
    val body: String,

    // Kotlin → Room → SQLite(DB)

    // Kotlin側の初期値
    val createdAt: Date = Date(),

    val updatedAt: Date = Date()
)
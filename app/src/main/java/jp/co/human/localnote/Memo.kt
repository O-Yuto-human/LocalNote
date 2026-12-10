package jp.co.human.localnote

import androidx.room3.*

@Entity(tableName = "memos")
data class Memo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val title: String,
    val body: String,

    // Kotlin → Room → SQLite(DB)

    // メモの初期値 = 0
    @ColumnInfo(defaultValue = "0")
    // Kotlin側の初期値
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(defaultValue = "0")
    val updatedAt: Long = System.currentTimeMillis()
)
package jp.co.human.localnote

import androidx.room3.*

@Dao
interface MemoDao {
    @Insert
    suspend fun insert(memo: Memo): Long
}
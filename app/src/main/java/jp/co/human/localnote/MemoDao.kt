package jp.co.human.localnote

import androidx.room3.*

@Dao
interface MemoDao {
    @Insert
    // suspend関数 処理を一時中断・再開できる関数定義のためのキーワード
    suspend fun insert(memo: Memo): Long

    // 更新のための関数　memos tableの更新 更新する項目と値指定
    @Query("UPDATE memos SET title = :title, body = :body, " +
            "updatedAt = :updatedAt WHERE id = :id")
    suspend fun update(
        id: Long,
        title: String,
        body: String,
        updatedAt: Long = System.currentTimeMillis()
    ): Int

    // 全カラム取得、対象 memo table 指定したユーザーのメモを取得 更新日時を並び替える 降順(昇順：ASC)
    @Query("SELECT * FROM memos WHERE userId = :userId ORDER BY updatedAt DESC")
    suspend fun findByUserId(userId: String): List<Memo> // 戻り値はList
}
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
    suspend fun findByUserId(userId: String): List<Memo> // 戻り値はList(配列)

    @Query("""SELECT * FROM memos
        WHERE userId = :userId ORDER BY id DESC""")
    fun observeByUser(userId: String):
            kotlinx.coroutines.flow.Flow<List<Memo>>

    // ↑Listを使ったやり方と、Flowを使ったやり方
    // 使い分けをする

    // メモIDと持ち主の両方を条件に
    @Query("""SELECT * FROM memos
        WHERE id = :id AND userId = :userId LIMIT 1""")
    suspend fun findById(id: Long, userId: String): Memo?

    @Query("""UPDATE memos SET title = :title, body = :body
         Where id = :id AND userId = :userId""")
    suspend fun update(id: Long, userId: String,
                       title: String,body: String): Int

    @Query("DELETE FROM memos WHERE id = :id AND userId = :userId")
    suspend fun delete(id: Long, userId: String): Int

    @Query("""SELECT * FROM memos WHERE userId = :userId
         AND instr(title, :keyword) > 0 ORDER BY id DESC""")
    fun search(userId: String, keyword: String):
            kotlinx.coroutines.flow.Flow<List<Memo>>

}
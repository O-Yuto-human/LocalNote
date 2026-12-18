package jp.co.human.localnote

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.*
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@Entity(tableName = "users")
data class User(
    @PrimaryKey val loginId: String,
    val password: String,
    val name: String
)

@Dao
interface UserDao{
    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert (user: User): Long

    @Query("SELECT * FROM users WHERE loginId = :id LIMIT 1") // 一件だけ返す
    suspend fun findById(id: String): User?

    @Query("UPDATE users SET name = :name WHERE loginId = :id")
    suspend fun updateName(id: String, name: String): Int
}

@Database(entities = [User::class, Memo::class],
    version = 3, exportSchema = false)
@ColumnTypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase(){
    abstract fun userDao(): UserDao // abstract 中身を書かない
    abstract fun memoDao(): MemoDao
}

// Ver移行時の処理    Migrationクラスを継承したオブジェクト(Ver2→3)
val MiGRATION_2_3 = object : Migration(2,3){
    override suspend fun migrate(connection: SQLiteConnection){
        // カラム追加処理
        // SQL実行         memos tableの構造変更 カラム追加　 追加するカラム名 整数型 NULL許可× デフォルト値0
        connection.execSQL("ALTER TABLE memos ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
        connection.execSQL("ALTER TABLE memos ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
    } // 次にRoom登録
}
package jp.co.human.localnote

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.*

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
    version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase(){
    abstract fun userDao(): UserDao // abstract 中身を書かない
    abstract fun memoDao(): MemoDao
}
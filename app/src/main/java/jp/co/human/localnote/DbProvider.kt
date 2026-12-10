package jp.co.human.localnote

import android.content.Context
import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL

object DbProvider{
    @Volatile private var instance: AppDatabase? = null
    fun get(context: Context): AppDatabase{
        return instance ?: synchronized(this){
            instance ?: Room.databaseBuilder<AppDatabase>(
                context.applicationContext, "local-note.db"
            ).setDriver(BundledSQLiteDriver())
                // Migrationを適用
                .addMigrations(MIGRATION_1_2,MiGRATION_2_3)
                .build().also { instance = it}
        }
    }
}

val MIGRATION_1_2 = object : Migration(1,2) {
    override suspend fun migrate(db: SQLiteConnection){
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS memos (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            userId TEXT NOT NULL,
            title TEXT NOT NULL,
            body TEXT NOT NULL)
        """.trimIndent())
    }
}


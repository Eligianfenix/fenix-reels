package com.fenix.reels.shared.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File

class JvmDatabaseFactory(private val databasePath: File) {
    fun create(): FenixReelsDatabase {
        databasePath.parentFile?.mkdirs()
        val isNew = !databasePath.exists()
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:${databasePath.absolutePath}")
        driver.execute(null, "PRAGMA foreign_keys = ON", 0)
        driver.execute(null, "PRAGMA journal_mode = WAL", 0)
        driver.execute(null, "PRAGMA busy_timeout = 5000", 0)
        if (isNew) {
            FenixReelsDatabase.Schema.create(driver)
        }
        return FenixReelsDatabase(driver)
    }
}

package com.fenix.reels.shared.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File

class JvmDatabaseFactory(private val databasePath: File) {
    fun create(): FenixReelsDatabase {
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:${databasePath.absolutePath}")
        FenixReelsDatabase.Schema.create(driver)
        return FenixReelsDatabase(driver)
    }
}

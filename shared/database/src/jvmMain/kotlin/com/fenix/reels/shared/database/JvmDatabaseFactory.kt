package com.fenix.reels.shared.database

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File

class JvmDatabaseFactory(private val databasePath: File) {
    fun create(): FenixReelsDatabase {
        databasePath.parentFile?.mkdirs()
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:${databasePath.absolutePath}")
        driver.execute(null, "PRAGMA foreign_keys = ON", 0)
        driver.execute(null, "PRAGMA journal_mode = WAL", 0)
        driver.execute(null, "PRAGMA busy_timeout = 5000", 0)

        val version = FenixReelsDatabase.Schema.version
        val current = currentVersion(driver)
        val hasSchema = hasTable(driver, "category")
        when {
            !hasSchema -> {
                FenixReelsDatabase.Schema.create(driver)
                setVersion(driver, version)
            }
            !hasTable(driver, "chat_message") -> {
                FenixReelsDatabase.Schema.migrate(driver, oldVersion = 1, newVersion = version)
                setVersion(driver, version)
            }
            current < version -> {
                FenixReelsDatabase.Schema.migrate(driver, oldVersion = current, newVersion = version)
                setVersion(driver, version)
            }
            current > version -> setVersion(driver, version)
        }
        return FenixReelsDatabase(driver)
    }

    private fun setVersion(driver: SqlDriver, version: Long) {
        driver.execute(null, "PRAGMA user_version = $version", 0)
    }

    private fun hasTable(driver: SqlDriver, table: String): Boolean =
        driver.executeQuery(
            identifier = null,
            sql = "SELECT name FROM sqlite_master WHERE type = 'table' AND name = '$table'",
            mapper = { cursor -> QueryResult.Value(cursor.next().value) },
            parameters = 0,
        ).value

    private fun currentVersion(driver: SqlDriver): Long =
        driver.executeQuery(
            identifier = null,
            sql = "PRAGMA user_version",
            mapper = { cursor ->
                QueryResult.Value(
                    if (cursor.next().value) cursor.getLong(0) ?: 0L else 0L,
                )
            },
            parameters = 0,
        ).value
}

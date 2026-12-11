package com.fenix.reels.shared.database

class SettingsRepository(private val database: FenixReelsDatabase) {
    fun get(key: String): String? =
        database.settingsQueries.selectSetting(key).executeAsOneOrNull()

    fun set(key: String, value: String, now: String) {
        database.settingsQueries.upsertSetting(key, value, now)
    }

    fun delete(key: String) {
        database.settingsQueries.deleteSetting(key)
    }

    fun all(): Map<String, String> =
        database.settingsQueries.selectAllSettings().executeAsList()
            .associate { it.setting_key to it.setting_value }
}

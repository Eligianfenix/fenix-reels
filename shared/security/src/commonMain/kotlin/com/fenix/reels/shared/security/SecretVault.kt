package com.fenix.reels.shared.security

/**
 * Almacén de secretos. Cada plataforma implementa el suyo:
 * - Android: Android Keystore + AES-GCM.
 * - Linux: Secret Service/libsecret o archivo 600 como fallback.
 */
interface SecretVault {
    suspend fun put(alias: String, secret: String)
    suspend fun get(alias: String): String?
    suspend fun delete(alias: String)
}

class InMemorySecretVault : SecretVault {
    private val values = mutableMapOf<String, String>()

    override suspend fun put(alias: String, secret: String) {
        values[alias] = secret
    }

    override suspend fun get(alias: String): String? = values[alias]

    override suspend fun delete(alias: String) {
        values.remove(alias)
    }
}

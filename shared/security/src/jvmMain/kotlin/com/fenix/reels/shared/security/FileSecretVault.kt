package com.fenix.reels.shared.security

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.nio.file.attribute.PosixFilePermissions
import java.util.Properties

/**
 * Fallback de escritorio. Guarda en un archivo con permisos 600.
 * En producción se reemplaza por libsecret/Secret Service.
 */
class FileSecretVault(private val path: Path) : SecretVault {
    private val lock = Any()

    override suspend fun put(alias: String, secret: String) = synchronized(lock) {
        val props = load()
        props.setProperty(alias, secret)
        save(props)
    }

    override suspend fun get(alias: String): String? = synchronized(lock) {
        load().getProperty(alias)
    }

    override suspend fun delete(alias: String) = synchronized(lock) {
        val props = load()
        props.remove(alias)
        save(props)
    }

    private fun load(): Properties {
        val props = Properties()
        if (Files.exists(path)) {
            Files.newInputStream(path).use { props.load(it) }
        }
        return props
    }

    private fun save(props: Properties) {
        path.parent?.let { Files.createDirectories(it) }
        val tmp = path.resolveSibling(path.fileName.toString() + ".tmp")
        Files.newOutputStream(tmp, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING).use {
            props.store(it, "Fénix Reels secret vault")
        }
        try {
            Files.setPosixFilePermissions(tmp, PosixFilePermissions.fromString("rw-------"))
        } catch (_: Exception) {
            // Windows u otros FS sin POSIX.
        }
        Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING)
    }
}

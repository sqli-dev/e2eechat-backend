package sqli.common.security

import de.mkammerer.argon2.Argon2Factory
import sqli.config.AppConfig

val argon2 = Argon2Factory.create()!!

fun hash(str: String): String {
    return argon2.hash(
        AppConfig.HASH_ITERATIONS,
        AppConfig.HASH_MAX_MEMORY,
        AppConfig.HASH_PARALLELISM,
        str.toCharArray()
    ) ?: error("Argon2 hashing failed")
}

fun verify(hash: String, str: String): Boolean {
    return argon2.verify(hash, str.toCharArray())
}
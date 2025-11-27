package sqli.config

object AppConfig {
    const val USER_MESSAGE_LENGTH = 2000
    const val USER_USERNAME_LENGTH = 16
    const val USER_ALIAS_LENGTH = 24

    //hash options
    const val HASH_MAX_MEMORY = 64 * 1024
    const val HASH_ITERATIONS = 10
    const val HASH_PARALLELISM = 1

    //general config
    const val DEV = true
}
package vip.blackchapel.evenly.data.auth

/** Holds one small secret on the phone. */
interface SecretStore {
    fun read(): String?

    fun write(value: String)

    fun clear()
}

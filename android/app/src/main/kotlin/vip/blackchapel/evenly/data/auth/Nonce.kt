package vip.blackchapel.evenly.data.auth

import java.security.MessageDigest
import java.security.SecureRandom

/** Stops a captured ID token being replayed: Google signs the hash, the server checks the raw value. */
class Nonce(val raw: String) {
    val hashed: String = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray()).toHex()

    companion object {
        fun random(): Nonce = Nonce(ByteArray(32).also { SecureRandom().nextBytes(it) }.toHex())

        private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
    }
}

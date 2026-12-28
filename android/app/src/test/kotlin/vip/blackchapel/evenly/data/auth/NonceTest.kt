package vip.blackchapel.evenly.data.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class NonceTest {
    @Test
    fun `hashed is the SHA-256 of raw in hex`() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", Nonce("abc").hashed)
    }

    @Test
    fun `every request gets a new nonce`() {
        assertNotEquals(Nonce.random().raw, Nonce.random().raw)
    }
}

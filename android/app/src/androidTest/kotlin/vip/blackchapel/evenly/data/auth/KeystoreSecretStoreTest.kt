package vip.blackchapel.evenly.data.auth

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

/** Needs a phone or emulator: the Keystore does not exist on a computer. */
@RunWith(AndroidJUnit4::class)
class KeystoreSecretStoreTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val store = KeystoreSecretStore(context, name = "test")

    @After
    fun tidy() = store.clear()

    @Test
    fun keepsAValueWithoutWritingItInPlainText() {
        store.write("a-refresh-token")

        assertEquals("a-refresh-token", KeystoreSecretStore(context, name = "test").read())
        val onDisk = context.getSharedPreferences("secret_test", Context.MODE_PRIVATE).all.values.toString()
        assertFalse(onDisk.contains("a-refresh-token"))
    }

    @Test
    fun forgetsAClearedValue() {
        store.write("a-refresh-token")
        store.clear()
        assertNull(store.read())
    }
}

// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * AES-256-Schlüssel im Android-Keystore. Er wird auf dem Gerät erzeugt, wenn möglich in gesicherter
 * Hardware, und kann nicht ausgelesen oder exportiert werden. Nur diese App kann ihn benutzen.
 */
class KeystoreKey(private val alias: String) : IndexKey {
    private val store: KeyStore by lazy { KeyStore.getInstance(PROVIDER).apply { load(null) } }

    @Synchronized
    override fun get(): SecretKey =
        (store.getKey(alias, null) as? SecretKey) ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
            .apply {
                init(
                    KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .build()
                )
            }
            .generateKey()

    @Synchronized
    override fun delete() {
        if (store.containsAlias(alias)) store.deleteEntry(alias)
    }

    private companion object {
        const val PROVIDER = "AndroidKeyStore"
    }
}

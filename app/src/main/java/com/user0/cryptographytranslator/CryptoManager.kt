package com.user0.cryptographytranslator

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.InputStream
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class CryptoManager {

    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply {
        load(null)
    }

    private fun getKey(): SecretKey {
        val existingKey = keyStore.getEntry("crypto_key", null) as? KeyStore.SecretKeyEntry
        return existingKey?.secretKey ?: createKey()
    }

    private fun createKey(): SecretKey {
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(
                KeyGenParameterSpec.Builder(
                    "crypto_key",
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
        }.generateKey()
    }

    private val encryptCipher = Cipher.getInstance("AES/GCM/NoPadding")
    private val decryptCipher = Cipher.getInstance("AES/GCM/NoPadding")

    fun encrypt(data: ByteArray): ByteArray {
        encryptCipher.init(Cipher.ENCRYPT_MODE, getKey())
        val iv = encryptCipher.iv
        val encrypted = encryptCipher.doFinal(data)
        return iv + encrypted
    }

    fun decrypt(inputStream: InputStream): ByteArray {
        val iv = ByteArray(12)
        inputStream.read(iv)
        decryptCipher.init(Cipher.DECRYPT_MODE, getKey(), GCMParameterSpec(128, iv))
        val encryptedData = inputStream.readBytes()
        return decryptCipher.doFinal(encryptedData)
    }
}
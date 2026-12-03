package com.example.moveperu.util

import java.security.MessageDigest

object HashUtil {
    fun sha256(valor: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(valor.toByteArray())
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }
}

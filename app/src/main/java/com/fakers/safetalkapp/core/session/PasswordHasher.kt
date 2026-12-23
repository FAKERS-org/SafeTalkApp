package com.fakers.safetalkapp.core.session

import java.security.MessageDigest

/** DEMO-ONLY salted SHA-256 password hashing. */
object PasswordHasher {
    fun hash(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((salt + password).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

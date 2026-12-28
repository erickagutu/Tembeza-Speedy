package com.example.core

object TembezaConfig {
    const val DEFAULT_CONTACT_PHONE = "+254724017554"
    const val DEFAULT_CONTACT_EMAIL = "gimaniart@gmail.com"
    const val PRIMARY_ADMIN_EMAIL = "agootooz@gmail.com"

    val BOOTSTRAPPED_ADMIN_EMAILS: Set<String> = setOf(
        PRIMARY_ADMIN_EMAIL,
        DEFAULT_CONTACT_EMAIL
    )

    fun isVerifiedAdminEmail(email: String?, isEmailVerified: Boolean): Boolean =
        isEmailVerified && email != null && email.lowercase() in BOOTSTRAPPED_ADMIN_EMAILS
}

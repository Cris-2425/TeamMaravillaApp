package com.example.teammaravillaapp.integration

import com.example.teammaravillaapp.data.repository.users.AuthValidation
import org.junit.Assert.*
import org.junit.Test
import java.util.Locale

class AuthValidationTests {
    @Test fun usernameUsesRootLocaleAndBackendRules() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            assertEquals("cris.i", AuthValidation.username(" CRIS.I "))
            assertTrue(AuthValidation.validUsername("Cris_123"))
            listOf("ab", "x".repeat(31), "cris@", "cri s").forEach { assertFalse(AuthValidation.validUsername(it)) }
        } finally { Locale.setDefault(previous) }
    }
    @Test fun registerRequires12CharactersAnd72Utf8Bytes() {
        assertFalse(AuthValidation.validPassword("x".repeat(11), true))
        assertTrue(AuthValidation.validPassword("é".repeat(36), true))
        assertFalse(AuthValidation.validPassword("é".repeat(37), true))
        assertTrue(AuthValidation.validPassword("x".repeat(72), true))
        assertFalse(AuthValidation.validPassword("x".repeat(73), true))
    }
    @Test fun passwordIsNotTrimmedOrLowercased() {
        val password = " A1234567890 "
        assertTrue(AuthValidation.validPassword(password, true))
        assertFalse(AuthValidation.validPassword(password.trim(), true))
        assertFalse(AuthValidation.validPassword(" ".repeat(12), true))
    }
    @Test fun invalidEmailIsRejected() {
        assertTrue(AuthValidation.validEmail("cris@example.com"))
        assertFalse(AuthValidation.validEmail("cris"))
        assertFalse(AuthValidation.validEmail("a b@example.com"))
    }
}

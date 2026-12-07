package com.dndcompanion.feature.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {

    @Test
    fun `isValidEmail rejects malformed addresses and accepts standard ones`() {
        assertFalse(AuthValidation.isValidEmail(""))
        assertFalse(AuthValidation.isValidEmail("@"))
        assertFalse(AuthValidation.isValidEmail("a@b"))
        assertFalse(AuthValidation.isValidEmail("hero@domain"))
        assertFalse(AuthValidation.isValidEmail("hero domain@example.com"))

        assertTrue(AuthValidation.isValidEmail("aria@guildhall.com"))
        assertTrue(AuthValidation.isValidEmail("  aria.vale+dm@tabletop.co.id  "))
    }

    @Test
    fun `evaluatePasswordStrength distinguishes weak fair and strong passwords`() {
        assertEquals(PasswordStrength.NONE, AuthValidation.evaluatePasswordStrength(""))
        assertEquals(PasswordStrength.WEAK, AuthValidation.evaluatePasswordStrength("12345"))
        assertEquals(PasswordStrength.WEAK, AuthValidation.evaluatePasswordStrength("abcdef"))
        assertEquals(PasswordStrength.FAIR, AuthValidation.evaluatePasswordStrength("hero1234"))
        assertEquals(PasswordStrength.STRONG, AuthValidation.evaluatePasswordStrength("Hero#2024!"))
    }

    @Test
    fun `validate enforces display name and confirm password on register only`() {
        val signInResult = AuthValidation.validate(
            mode = AuthMode.SIGN_IN,
            displayName = "",
            email = "dm@table.com",
            password = "password1",
            confirmPassword = "",
        )
        assertTrue(signInResult.isValid)
        assertNull(signInResult.displayNameError)
        assertNull(signInResult.confirmPasswordError)

        val mismatchRegister = AuthValidation.validate(
            mode = AuthMode.REGISTER,
            displayName = "A",
            email = "bad-email",
            password = "password1",
            confirmPassword = "password2",
        )
        assertFalse(mismatchRegister.isValid)
        assertNotNull(mismatchRegister.displayNameError)
        assertNotNull(mismatchRegister.emailError)
        assertNull(mismatchRegister.passwordError)
        assertNotNull(mismatchRegister.confirmPasswordError)

        val validRegister = AuthValidation.validate(
            mode = AuthMode.REGISTER,
            displayName = "Aria",
            email = "aria@table.com",
            password = "Password1!",
            confirmPassword = "Password1!",
        )
        assertTrue(validRegister.isValid)
    }
}

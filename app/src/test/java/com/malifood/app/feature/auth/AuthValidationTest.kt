package com.malifood.app.feature.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {

    @Test
    fun signUpForm_allValid_returnsNoErrors() {
        val errors = validateSignUpForm(
            fullName = "Awa Diallo",
            phoneDigits = "70 12 34 56",
            email = "awa@example.com",
            password = "password123",
            confirmPassword = "password123"
        )
        assertFalse(errors.hasErrors)
        assertEquals("+22370123456", formatMalianPhoneE164("70 12 34 56"))
    }

    @Test
    fun signUpForm_emptyFields_returnsRequiredErrors() {
        val errors = validateSignUpForm(
            fullName = "   ",
            phoneDigits = "",
            email = " ",
            password = "",
            confirmPassword = ""
        )
        assertEquals(AuthFieldError.REQUIRED, errors.fullNameError)
        assertEquals(AuthFieldError.REQUIRED, errors.phoneError)
        assertEquals(AuthFieldError.REQUIRED, errors.emailError)
        assertEquals(AuthFieldError.REQUIRED, errors.passwordError)
        assertEquals(AuthFieldError.REQUIRED, errors.confirmPasswordError)
    }

    @Test
    fun signUpForm_invalidEmail_returnsInvalidEmail() {
        val errors = validateSignUpForm(
            fullName = "Awa Diallo",
            phoneDigits = "70123456",
            email = "awa-invalid@",
            password = "password123",
            confirmPassword = "password123"
        )
        assertEquals(AuthFieldError.INVALID_EMAIL, errors.emailError)
        assertNull(errors.phoneError)
    }

    @Test
    fun signUpForm_phoneNotEightDigits_returnsInvalidPhone() {
        assertFalse(isValidMalianPhone("7012345"))
        assertFalse(isValidMalianPhone("701234567"))
        assertFalse(isValidMalianPhone("7012345a"))
        assertTrue(isValidMalianPhone("70123456"))
        assertTrue(isValidMalianPhone("70-12-34-56"))

        val errors = validateSignUpForm(
            fullName = "Awa Diallo",
            phoneDigits = "7012345",
            email = "awa@example.com",
            password = "password123",
            confirmPassword = "password123"
        )
        assertEquals(AuthFieldError.INVALID_PHONE, errors.phoneError)
    }

    @Test
    fun signUpForm_shortPasswordAndMismatch_returnsExpectedErrors() {
        val errors = validateSignUpForm(
            fullName = "Awa Diallo",
            phoneDigits = "70123456",
            email = "awa@example.com",
            password = "short",
            confirmPassword = "different"
        )
        assertEquals(AuthFieldError.PASSWORD_TOO_SHORT, errors.passwordError)
        assertEquals(AuthFieldError.PASSWORDS_DO_NOT_MATCH, errors.confirmPasswordError)
    }

    @Test
    fun signUpForm_exactEightCharPasswordMatching_isValid() {
        val errors = validateSignUpForm(
            fullName = "Awa Diallo",
            phoneDigits = "70123456",
            email = "awa@example.com",
            password = "12345678",
            confirmPassword = "12345678"
        )
        assertFalse(errors.hasErrors)
    }

    @Test
    fun signInForm_validAndInvalidCases() {
        val valid = validateSignInForm(email = "awa@example.com", password = "secret")
        assertFalse(valid.hasErrors)

        val empty = validateSignInForm(email = "", password = "")
        assertEquals(AuthFieldError.REQUIRED, empty.emailError)
        assertEquals(AuthFieldError.REQUIRED, empty.passwordError)

        val badEmail = validateSignInForm(email = "not-an-email", password = "secret")
        assertEquals(AuthFieldError.INVALID_EMAIL, badEmail.emailError)
        assertNull(badEmail.passwordError)
    }
}

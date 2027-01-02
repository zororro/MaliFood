package com.malifood.app.feature.auth

enum class AuthFieldError {
    REQUIRED,
    INVALID_EMAIL,
    INVALID_PHONE,
    PASSWORD_TOO_SHORT,
    PASSWORDS_DO_NOT_MATCH
}

data class SignUpFormErrors(
    val fullNameError: AuthFieldError? = null,
    val phoneError: AuthFieldError? = null,
    val emailError: AuthFieldError? = null,
    val passwordError: AuthFieldError? = null,
    val confirmPasswordError: AuthFieldError? = null
) {
    val hasErrors: Boolean
        get() = fullNameError != null ||
            phoneError != null ||
            emailError != null ||
            passwordError != null ||
            confirmPasswordError != null
}

data class SignInFormErrors(
    val emailError: AuthFieldError? = null,
    val passwordError: AuthFieldError? = null
) {
    val hasErrors: Boolean
        get() = emailError != null || passwordError != null
}

private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
private val MALIAN_PHONE_DIGITS_REGEX = Regex("^\\d{8}$")
const val MIN_PASSWORD_LENGTH = 8

fun isValidEmail(email: String): Boolean {
    val trimmed = email.trim()
    return trimmed.isNotEmpty() && EMAIL_REGEX.matches(trimmed)
}

fun extractLocalMalianPhoneDigits(rawPhone: String): String =
    rawPhone.filterNot { it.isWhitespace() || it == '-' }

fun isValidMalianPhone(rawPhone: String): Boolean =
    MALIAN_PHONE_DIGITS_REGEX.matches(extractLocalMalianPhoneDigits(rawPhone))

fun formatMalianPhoneE164(rawPhone: String): String =
    "+223${extractLocalMalianPhoneDigits(rawPhone)}"

fun stripMalianCountryCode(storedPhone: String): String {
    val cleaned = storedPhone.trim().filterNot { it.isWhitespace() || it == '-' }
    return if (cleaned.startsWith("+223")) cleaned.removePrefix("+223") else cleaned
}

data class ProfileInfoFormErrors(
    val fullNameError: AuthFieldError? = null,
    val phoneError: AuthFieldError? = null
) {
    val hasErrors: Boolean
        get() = fullNameError != null || phoneError != null
}

fun validateProfileInfoForm(
    fullName: String,
    phoneDigits: String
): ProfileInfoFormErrors {
    val fullNameError = if (fullName.trim().isEmpty()) AuthFieldError.REQUIRED else null

    val cleanedPhone = extractLocalMalianPhoneDigits(phoneDigits)
    val phoneError = when {
        cleanedPhone.isEmpty() -> AuthFieldError.REQUIRED
        !MALIAN_PHONE_DIGITS_REGEX.matches(cleanedPhone) -> AuthFieldError.INVALID_PHONE
        else -> null
    }

    return ProfileInfoFormErrors(
        fullNameError = fullNameError,
        phoneError = phoneError
    )
}

data class AddressFormErrors(
    val labelError: AuthFieldError? = null,
    val addressError: AuthFieldError? = null
) {
    val hasErrors: Boolean
        get() = labelError != null || addressError != null
}

fun validateAddressForm(
    label: String,
    address: String
): AddressFormErrors = AddressFormErrors(
    labelError = if (label.trim().isEmpty()) AuthFieldError.REQUIRED else null,
    addressError = if (address.trim().isEmpty()) AuthFieldError.REQUIRED else null
)

fun validateSignUpForm(
    fullName: String,
    phoneDigits: String,
    email: String,
    password: String,
    confirmPassword: String
): SignUpFormErrors {
    val fullNameError = if (fullName.trim().isEmpty()) AuthFieldError.REQUIRED else null

    val cleanedPhone = extractLocalMalianPhoneDigits(phoneDigits)
    val phoneError = when {
        cleanedPhone.isEmpty() -> AuthFieldError.REQUIRED
        !MALIAN_PHONE_DIGITS_REGEX.matches(cleanedPhone) -> AuthFieldError.INVALID_PHONE
        else -> null
    }

    val trimmedEmail = email.trim()
    val emailError = when {
        trimmedEmail.isEmpty() -> AuthFieldError.REQUIRED
        !EMAIL_REGEX.matches(trimmedEmail) -> AuthFieldError.INVALID_EMAIL
        else -> null
    }

    val passwordError = when {
        password.isEmpty() -> AuthFieldError.REQUIRED
        password.length < MIN_PASSWORD_LENGTH -> AuthFieldError.PASSWORD_TOO_SHORT
        else -> null
    }

    val confirmPasswordError = when {
        confirmPassword.isEmpty() -> AuthFieldError.REQUIRED
        confirmPassword != password -> AuthFieldError.PASSWORDS_DO_NOT_MATCH
        else -> null
    }

    return SignUpFormErrors(
        fullNameError = fullNameError,
        phoneError = phoneError,
        emailError = emailError,
        passwordError = passwordError,
        confirmPasswordError = confirmPasswordError
    )
}

fun validateSignInForm(
    email: String,
    password: String
): SignInFormErrors {
    val trimmedEmail = email.trim()
    val emailError = when {
        trimmedEmail.isEmpty() -> AuthFieldError.REQUIRED
        !EMAIL_REGEX.matches(trimmedEmail) -> AuthFieldError.INVALID_EMAIL
        else -> null
    }

    val passwordError = if (password.isEmpty()) AuthFieldError.REQUIRED else null

    return SignInFormErrors(
        emailError = emailError,
        passwordError = passwordError
    )
}

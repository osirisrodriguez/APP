package com.yomu.xvideos.data

/** Resultado de iniciar sesión o crear una cuenta local. */
sealed class AuthResult {
    data object Success : AuthResult()
    data object UserExists : AuthResult()
    data object UserNotFound : AuthResult()
    data object WrongPassword : AuthResult()
    data class Invalid(val message: String) : AuthResult()
}

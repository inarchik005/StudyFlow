package com.example.studyflow.presentation.auth

import androidx.annotation.StringRes
import com.example.studyflow.R
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

@StringRes
fun Throwable.toUserMessageRes(): Int = when (this) {
    is FirebaseAuthWeakPasswordException -> R.string.auth_error_weak_password
    is FirebaseAuthInvalidCredentialsException -> R.string.auth_error_wrong_credentials
    is FirebaseAuthInvalidUserException -> R.string.auth_error_wrong_credentials
    is FirebaseAuthUserCollisionException -> R.string.auth_error_email_in_use
    is FirebaseNetworkException -> R.string.auth_error_network
    is FirebaseTooManyRequestsException -> R.string.auth_error_too_many
    else -> R.string.auth_error_generic
}

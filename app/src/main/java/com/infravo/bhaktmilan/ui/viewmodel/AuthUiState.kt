
package com.infravo.bhaktmilan.ui.viewmodel

data class AuthUiState(

    val isLoading: Boolean = false,

    val isResendingOtp: Boolean = false,

    // Incremented after each successful resend
    val resendSuccessCount: Int = 0,

    val otpSent: Boolean = false,

    val loginSuccess: Boolean = false,

    val isNewUser: Boolean = false,

    val isProfileCompleted: Boolean = false,

    val error: String? = null
)

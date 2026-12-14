
package com.infravo.bhaktmilan.ui.screens.auth

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.infravo.bhaktmilan.R
import com.infravo.bhaktmilan.ui.navigation.AppRoutes
import com.infravo.bhaktmilan.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun OtpScreen(
    mobile: String,
    navController: NavHostController,
    viewModel: AuthViewModel = hiltViewModel()
) {

    var otp by remember {
        mutableStateOf("")
    }

    // Resend OTP countdown
    var resendSeconds by remember {
        mutableIntStateOf(90)
    }

    val uiState by viewModel.uiState.collectAsState()

    val context = LocalContext.current

    // ==========================================
    // RESEND COUNTDOWN
    // ==========================================

    LaunchedEffect(resendSeconds) {

        if (resendSeconds > 0) {
            delay(1000)
            resendSeconds--
        }
    }

    // ==========================================
    // RESEND SUCCESS HANDLING
    // ==========================================

    LaunchedEffect(uiState.resendSuccessCount) {

        if (uiState.resendSuccessCount > 0) {

            otp = ""

            resendSeconds = 90

            Toast.makeText(
                context,
                "OTP sent successfully.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ==========================================
    // LOGIN SUCCESS NAVIGATION
    // ==========================================

    LaunchedEffect(uiState.loginSuccess) {

        if (!uiState.loginSuccess) {
            return@LaunchedEffect
        }

        when {

            uiState.isNewUser -> {

                navController.navigate(
                    AppRoutes.ONBOARDING
                ) {
                    popUpTo(AppRoutes.LOGIN) {
                        inclusive = true
                    }
                }
            }

            !uiState.isProfileCompleted -> {

                navController.navigate(
                    AppRoutes.ONBOARDING
                ) {
                    popUpTo(AppRoutes.LOGIN) {
                        inclusive = true
                    }
                }
            }

            else -> {

                navController.navigate(
                    AppRoutes.HOME
                ) {
                    popUpTo(AppRoutes.LOGIN) {
                        inclusive = true
                    }
                }
            }
        }

        viewModel.clearState()
    }

    // ==========================================
    // ERROR HANDLING
    // ==========================================

    LaunchedEffect(uiState.error) {

        uiState.error?.let { message ->

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
            ).show()

            viewModel.clearState()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.bhaktmilan_cream))
    ) {

        // =====================================
        // BACKGROUND ARTWORK
        // =====================================

        Image(
            painter = painterResource(
                id = R.drawable.bhaktmilan_splash
            ),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.18f),
            contentScale = ContentScale.Crop
        )

        // =====================================
        // CENTER CONTENT
        // =====================================

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 20.dp,
                    vertical = 24.dp
                ),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorResource(R.color.bhaktmilan_surface)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    colorResource(R.color.bhaktmilan_divider_soft)
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // =================================
                    // OTP ICON
                    // =================================

//                    Box(
//                        modifier = Modifier
//                            .size(58.dp)
//                            .clip(RoundedCornerShape(18.dp))
//                            .background(colorResource(R.color.bhaktmilan_cream))
//                            .border(
//                                1.dp,
//                                colorResource(R.color.bhaktmilan_border),
//                                RoundedCornerShape(18.dp)
//                            ),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Image(
//                            painter = painterResource(R.drawable.ic_launcher_foreground),
//                            contentDescription = "BhaktMilan logo",
//                            modifier = Modifier.size(42.dp),
//                            contentScale = ContentScale.Fit
//                        )
//                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // =================================
                    // TITLE
                    // =================================

                    Text(
                        text = "Verify your number",
                        color = colorResource(R.color.bhaktmilan_text),
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    Text(
                        text = "Enter the 6-digit verification code sent to",
                        color = colorResource(R.color.bhaktmilan_text_secondary),
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "+91 $mobile",
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // =================================
                    // OTP FIELD
                    // =================================

                    OutlinedTextField(
                        value = otp,
                        onValueChange = { value ->

                            if (
                                value.length <= 6 &&
                                value.all(Char::isDigit)
                            ) {
                                otp = value
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        leadingIcon = {

                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = colorResource(R.color.bhaktmilan_burgundy)
                            )
                        },
                        label = {
                            Text("Verification Code")
                        },
                        placeholder = {
                            Text(
                                "Enter 6 digit OTP",
                                color = colorResource(R.color.bhaktmilan_text_muted)
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorResource(R.color.bhaktmilan_burgundy),
                            unfocusedBorderColor = colorResource(R.color.bhaktmilan_input_border),
                            focusedLabelColor = colorResource(R.color.bhaktmilan_burgundy),
                            unfocusedLabelColor = colorResource(R.color.bhaktmilan_text_secondary),
                            cursorColor = colorResource(R.color.bhaktmilan_burgundy),
                            focusedContainerColor = colorResource(R.color.bhaktmilan_surface),
                            unfocusedContainerColor = colorResource(R.color.bhaktmilan_surface)
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // =================================
                    // OTP EXPIRY MESSAGE
                    // =================================

                    Text(
                        text = "Your OTP will expire in 5 minutes.",
                        color = colorResource(R.color.bhaktmilan_text_secondary),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // =================================
                    // VERIFY BUTTON
                    // =================================

                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        enabled = otp.length == 6 &&
                                !uiState.isLoading &&
                                !uiState.isResendingOtp,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.bhaktmilan_burgundy),
                            disabledContainerColor = colorResource(R.color.bhaktmilan_burgundy).copy(alpha = 0.45f)
                        ),
                        onClick = {

                            viewModel.verifyOtp(
                                mobile = mobile,
                                otp = otp
                            )
                        }
                    ) {

                        if (uiState.isLoading) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(21.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )

                        } else {

                            Text(
                                text = "Verify & Continue",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // =================================
                    // RESEND OTP COUNTDOWN / BUTTON
                    // =================================

                    if (resendSeconds > 0) {

                        Text(
                            text = "Resend OTP in ${
                                String.format(
                                    "%02d:%02d",
                                    resendSeconds / 60,
                                    resendSeconds % 60
                                )
                            }",
                            color = colorResource(R.color.bhaktmilan_text_muted),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )

                    } else {

                        Text(
                            text = "Didn't receive the OTP?",
                            color = colorResource(R.color.bhaktmilan_text_secondary),
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        TextButton(
                            enabled = !uiState.isResendingOtp,
                            onClick = {
                                viewModel.resendOtp(mobile)
                            }
                        ) {

                            if (uiState.isResendingOtp) {

                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = colorResource(R.color.bhaktmilan_burgundy),
                                    strokeWidth = 2.dp
                                )

                            } else {

                                Text(
                                    text = "Resend OTP",
                                    color = colorResource(R.color.bhaktmilan_burgundy),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // =================================
                    // SECURITY DIVIDER
                    // =================================

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = colorResource(R.color.bhaktmilan_divider_soft)
                        )

                        Text(
                            text = "  Secure verification  ",
                            color = colorResource(R.color.bhaktmilan_text_muted),
                            fontSize = 10.sp
                        )

                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = colorResource(R.color.bhaktmilan_divider_soft)
                        )
                    }
                }
            }
        }

        // =====================================
        // FOOTER
        // =====================================

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .imePadding()
                .padding(
                    horizontal = 20.dp,
                    vertical = 10.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Your information is protected and secure.",
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Bhakt Milan • Secure Login",
                color = colorResource(R.color.bhaktmilan_text_muted),
                fontSize = 10.sp
            )
        }
    }
}

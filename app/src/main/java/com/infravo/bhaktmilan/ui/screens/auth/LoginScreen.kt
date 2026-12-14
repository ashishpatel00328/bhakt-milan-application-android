package com.infravo.bhaktmilan.ui.screens.auth

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.infravo.bhaktmilan.R
import com.infravo.bhaktmilan.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    onSendOtp: (String) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var mobile by remember { mutableStateOf("") }

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Preserve the existing OTP navigation and ViewModel state flow.
    LaunchedEffect(uiState.otpSent) {
        if (uiState.otpSent) {
            onSendOtp(mobile)
            viewModel.clearState()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearState()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.bhaktmilan_cream))
    ) {
        Image(
            painter = painterResource(id = R.drawable.bhaktmilan_splash),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.07f),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Brand header follows the approved BhaktMilan visual identity.
//            LoginBrandHeader()

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorResource(R.color.bhaktmilan_surface)
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = colorResource(R.color.bhaktmilan_divider_soft)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Text(
                        text = "Welcome back",
                        color = colorResource(R.color.bhaktmilan_text),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    Text(
                        text = "Enter your mobile number to continue your journey towards a meaningful connection.",
                        color = colorResource(R.color.bhaktmilan_text_secondary),
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Mobile Number",
                        color = colorResource(R.color.bhaktmilan_text),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(9.dp))

                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { value ->
                            // Accept only numeric input and cap it at 10 digits.
                            if (value.length <= 10 && value.all { it in '0'..'9' }) {
                                mobile = value
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = "Mobile number",
                                tint = colorResource(R.color.bhaktmilan_burgundy)
                            )
                        },
                        prefix = {
                            Text(
                                text = "+91 ",
                                color = colorResource(R.color.bhaktmilan_text),
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        placeholder = {
                            Text(
                                text = "mobile number",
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

                    Spacer(modifier = Modifier.height(9.dp))

                    Text(
                        text = "We'll send a one-time verification code to this number.",
                        color = colorResource(R.color.bhaktmilan_text_muted),
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { viewModel.sendOtp(mobile) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        enabled = mobile.length == 10 && !uiState.isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.bhaktmilan_burgundy),
                            contentColor = Color.White,
                            disabledContainerColor = colorResource(R.color.bhaktmilan_burgundy)
                                .copy(alpha = 0.45f),
                            disabledContentColor = Color.White.copy(alpha = 0.85f)
                        )
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(21.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Continue with OTP",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = colorResource(R.color.bhaktmilan_divider_soft)
                        )

                        Text(
                            text = "  Secure & simple  ",
                            color = colorResource(R.color.bhaktmilan_text_muted),
                            style = MaterialTheme.typography.labelSmall
                        )

                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = colorResource(R.color.bhaktmilan_divider_soft)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Your journey to a meaningful relationship begins here.",
                color = colorResource(R.color.bhaktmilan_text_secondary),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = "By continuing, you agree to our Terms & Privacy Policy.",
                color = colorResource(R.color.bhaktmilan_text_muted),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

//@Composable
//private fun LoginBrandHeader() {
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .clip(RoundedCornerShape(26.dp))
//            .background(
//                brush = Brush.linearGradient(
//                    colors = listOf(
//                        colorResource(R.color.bhaktmilan_burgundy),
//                        colorResource(R.color.bhaktmilan_accent),
//                        colorResource(R.color.bhaktmilan_burgundy_dark)
//                    )
//                )
//            )
//            .padding(horizontal = 22.dp, vertical = 22.dp),
//        verticalArrangement = Arrangement.spacedBy(10.dp)
//    ) {
//        Row(
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(10.dp)
//        ) {
//            Box(
//                modifier = Modifier
//                    .size(42.dp)
//                    .clip(RoundedCornerShape(12.dp))
//                    .background(colorResource(R.color.bhaktmilan_cream)),
//                contentAlignment = Alignment.Center
//            ) {
//                Image(
//                    painter = painterResource(R.drawable.ic_launcher_foreground),
//                    contentDescription = "BhaktMilan logo",
//                    modifier = Modifier.size(42.dp),
//                    contentScale = ContentScale.Fit
//                )
//            }
//
//            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
//                Text(
//                    text = "BhaktMilan",
//                    color = colorResource(R.color.bhaktmilan_gold_soft),
//                    style = MaterialTheme.typography.labelLarge,
//                    fontWeight = FontWeight.Bold,
//                    letterSpacing = 1.2.sp
//                )
//                Text(
//                    text = "Find Your Soulmate, Share Your Faith.",
//                    color = Color.White.copy(alpha = 0.88f),
//                    style = MaterialTheme.typography.labelSmall
//                )
//            }
//        }
//
////        Text(
////            text = "A beautiful connection\nbegins with a simple hello.",
////            color = Color.White,
////            style = MaterialTheme.typography.headlineSmall,
////            fontWeight = FontWeight.Bold,
////            lineHeight = 31.sp
////        )
//
//        Text(
//            text = "Sign in securely and take the next step in your journey.",
//            color = Color.White.copy(alpha = 0.86f),
//            style = MaterialTheme.typography.bodySmall,
//            lineHeight = 18.sp
//        )
//    }
//}

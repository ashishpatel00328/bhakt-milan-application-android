
package com.infravo.bhaktmilan.ui.screens.interactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BhaktMaroon = Color(0xFF681B32)
private val BhaktMaroonDark = Color(0xFF3F0A1A)
private val BhaktMaroonLight = Color(0xFFF8EDEF)
private val BhaktSurface = Color(0xFFFFFBF9)
private val BhaktTextPrimary = Color(0xFF2A1218)
private val BhaktTextSecondary = Color(0xFF80636A)
private val BhaktBorder = Color(0xFFEBD6C9)

@Composable
fun SendInterestDialog(
    message: String,
    isLoading: Boolean,
    error: String?,
    onMessageChange: (String) -> Unit,
    onSend: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!isLoading) onDismiss()
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = BhaktSurface,
        tonalElevation = 8.dp,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
//                Box(
//                    modifier = Modifier
//                        .size(58.dp)
//                        .background(
//                            color = BhaktMaroonLight,
//                            shape = CircleShape
//                        ),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Icon(
//                        imageVector = Icons.Outlined.FavoriteBorder,
//                        contentDescription = null,
//                        tint = BhaktMaroon,
//                        modifier = Modifier.size(28.dp)
//                    )
//                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Send Interest",
                    color = BhaktTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Start a beautiful conversation",
                    color = BhaktTextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Write a personal message to express your interest.",
                    color = BhaktTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = onMessageChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 125.dp),
                    enabled = !isLoading,
                    placeholder = {
                        Text(
                            text = "Hi, I viewed your profile and would love to connect...",
                            color = BhaktTextSecondary.copy(alpha = 0.65f),
                            fontSize = 13.sp
                        )
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BhaktMaroon,
                        unfocusedBorderColor = BhaktBorder,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = BhaktTextPrimary,
                        unfocusedTextColor = BhaktTextPrimary,
                        cursorColor = BhaktMaroon
                    ),
                    singleLine = false,
                    minLines = 4,
                    maxLines = 5
                )

                if (!error.isNullOrBlank()) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSend,
                enabled = message.isNotBlank() && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BhaktMaroon,
                    contentColor = Color.White,
                    disabledContainerColor = BhaktMaroon.copy(alpha = 0.35f),
                    disabledContentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 3.dp,
                    pressedElevation = 1.dp
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.size(9.dp))
                    Text("Sending...")
                } else {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Send Interest",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = BhaktMaroon
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    BhaktBorder
                )
            ) {
                Text(
                    text = "Maybe Later",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

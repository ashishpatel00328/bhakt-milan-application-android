package com.infravo.bhaktmilan.ui.screens.premium

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.colorResource
import com.infravo.bhaktmilan.R

@Composable
fun PremiumPendingDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            onDismiss()
        },

        containerColor = colorResource(R.color.bhaktmilan_surface),

        shape = RoundedCornerShape(28.dp),

        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Status icon
                Column(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.bhaktmilan_gold_soft)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "!",
                        color = colorResource(R.color.bhaktmilan_gold),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Request Pending",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colorResource(R.color.bhaktmilan_text)
                    )

                    Text(
                        text = "Premium Membership",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorResource(R.color.bhaktmilan_gold),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },

        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Your premium request has already been submitted and is waiting for admin approval.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorResource(R.color.bhaktmilan_text_secondary)
                )

                // Information card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(17.dp))
                        .background(colorResource(R.color.bhaktmilan_cream))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(colorResource(R.color.bhaktmilan_burgundy)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "✓",
                            color = colorResource(R.color.bhaktmilan_text_on_primary),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Request already submitted",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.bhaktmilan_text),
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Please wait while the admin reviews your payment and approves your premium membership.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.bhaktmilan_text_secondary)
                        )
                    }
                }

                // Duplicate request warning
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(17.dp))
                        .background(colorResource(R.color.bhaktmilan_gold_soft))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(colorResource(R.color.bhaktmilan_gold)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "i",
                            color = colorResource(R.color.bhaktmilan_surface),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "No action needed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.bhaktmilan_text),
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "You do not need to submit another premium request.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.bhaktmilan_text_secondary)
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.size(2.dp)
                )
            }
        },

        confirmButton = {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),

                onClick = {
                    onDismiss()
                },

                shape = RoundedCornerShape(15.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.bhaktmilan_burgundy),
                    contentColor = colorResource(R.color.bhaktmilan_text_on_primary)
                )
            ) {
                Text(
                    text = "Okay, Got It",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

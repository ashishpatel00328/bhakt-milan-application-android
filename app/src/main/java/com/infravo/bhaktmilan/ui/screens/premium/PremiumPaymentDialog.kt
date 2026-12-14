package com.infravo.bhaktmilan.ui.screens.premium

import androidx.compose.ui.res.colorResource
import com.infravo.bhaktmilan.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.infravo.bhaktmilan.data.remote.response.PremiumPlan

@Composable
fun PremiumPaymentDialog(
    plans: List<PremiumPlan>,
    selectedPlanId: Int?,
    isSubmitting: Boolean,
    onPlanSelected: (Int) -> Unit,
    onPremiumRequest: () -> Unit,
    onDismiss: () -> Unit
) {

    val selectedPlan =
        plans.firstOrNull {
            it.id == selectedPlanId
        }

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) {
                onDismiss()
            }
        },
        containerColor = colorResource(R.color.bhaktmilan_surface),
        shape = RoundedCornerShape(28.dp),

        title = {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = "Premium Membership",
                    style =
                        MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                    color = colorResource(R.color.bhaktmilan_text)
                )

                Text(
                    text =
                        "Choose a plan and complete your premium membership.",
                    style =
                        MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.bhaktmilan_text_secondary)
                )
            }
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(
                        rememberScrollState()
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                // ==========================================
                // PLAN SELECTION
                // ==========================================

                DialogSectionHeader(
                    number = "01",
                    title = "Choose Your Plan",
                    subtitle =
                        "Select the membership plan you prefer."
                )

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    plans.forEach { plan ->

                        PlanOption(
                            plan = plan,
                            selected =
                                plan.id == selectedPlanId,
                            enabled =
                                !isSubmitting,
                            onClick = {
                                onPlanSelected(plan.id)
                            }
                        )
                    }
                }

                // ==========================================
                // SELECTED PLAN
                // ==========================================

                selectedPlan?.let { plan ->

                    SelectedPlanCard(
                        plan = plan
                    )

                    // ======================================
                    // PAYMENT
                    // ======================================

                    DialogSectionHeader(
                        number = "02",
                        title = "Make Payment",
                        subtitle =
                            "Scan the QR code and pay the selected amount."
                    )

                    PaymentCard(
                        plan = plan
                    )

                    // ======================================
                    // AFTER PAYMENT
                    // ======================================

                    DialogSectionHeader(
                        number = "03",
                        title = "After Payment",
                        subtitle =
                            "Complete these steps after making the payment."
                    )

                    AfterPaymentCard()

                    // ======================================
                    // NOTE
                    // ======================================

                    NoteCard()
                }
            }
        },

        confirmButton = {

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled =
                    selectedPlanId != null &&
                            !isSubmitting,
                onClick = {
                    onPremiumRequest()
                },
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.bhaktmilan_burgundy),
                    contentColor = colorResource(R.color.bhaktmilan_text_on_primary),
                    disabledContainerColor =
                        colorResource(R.color.bhaktmilan_burgundy).copy(alpha = 0.45f),
                    disabledContentColor =
                        colorResource(R.color.bhaktmilan_text_on_primary).copy(alpha = 0.8f)
                )
            ) {

                if (isSubmitting) {

                    CircularProgressIndicator(
                        modifier =
                            Modifier.size(20.dp),
                        color = colorResource(R.color.bhaktmilan_text_on_primary),
                        strokeWidth = 2.dp
                    )

                } else {

                    Text(
                        text = "Premium Request",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },

        dismissButton = {

            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !isSubmitting,
                onClick = {
                    onDismiss()
                },
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(
                    1.dp,
                    colorResource(R.color.bhaktmilan_border)
                )
            ) {

                Text(
                    text = "Cancel",
                    color = colorResource(R.color.bhaktmilan_burgundy),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}


// =========================================================
// PLAN OPTION
// =========================================================

@Composable
private fun PlanOption(
    plan: PremiumPlan,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {

    val backgroundColor =
        if (selected) {
            colorResource(R.color.bhaktmilan_cream)
        } else {
            colorResource(R.color.bhaktmilan_cream)
        }

    val borderColor =
        if (selected) {
            colorResource(R.color.bhaktmilan_burgundy)
        } else {
            colorResource(R.color.bhaktmilan_divider_soft)
        }

    OutlinedButton(
        modifier = Modifier
            .fillMaxWidth(),
        enabled = enabled,
        onClick = onClick,
        shape = RoundedCornerShape(17.dp),
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            borderColor
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = backgroundColor,
            contentColor = colorResource(R.color.bhaktmilan_text)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 3.dp
                ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier =
                    Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(3.dp),
                horizontalAlignment =
                    Alignment.Start
            ) {

                Text(
                    text = plan.name,
                    style =
                        MaterialTheme.typography.bodyLarge,
                    color =
                        if (selected) {
                            colorResource(R.color.bhaktmilan_burgundy)
                        } else {
                            colorResource(R.color.bhaktmilan_text)
                        },
                    fontWeight =
                        FontWeight.SemiBold
                )

                Text(
                    text =
                        "${plan.duration_days} days",
                    style =
                        MaterialTheme.typography.labelSmall,
                    color = colorResource(R.color.bhaktmilan_text_secondary)
                )
            }

            Text(
                text =
                    "₹${plan.price}",
                style =
                    MaterialTheme.typography.titleMedium.copy(
                        fontWeight =
                            FontWeight.Bold
                    ),
                color =
                    if (selected) {
                        colorResource(R.color.bhaktmilan_burgundy)
                    } else {
                        colorResource(R.color.bhaktmilan_gold)
                    }
            )

            if (selected) {

                Spacer(
                    modifier =
                        Modifier.width(10.dp)
                )

                Box(
                    modifier = Modifier
                        .size(25.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.bhaktmilan_burgundy)),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text = "✓",
                        color = colorResource(R.color.bhaktmilan_text_on_primary),
                        style =
                            MaterialTheme.typography.labelSmall,
                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }
        }
    }
}


// =========================================================
// SELECTED PLAN
// =========================================================

@Composable
private fun SelectedPlanCard(
    plan: PremiumPlan
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colorResource(R.color.bhaktmilan_gold_soft))
            .padding(15.dp)
    ) {

        Row(
            modifier =
                Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier =
                    Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(3.dp)
            ) {

                Text(
                    text = "Selected Plan",
                    style =
                        MaterialTheme.typography.labelSmall,
                    color = colorResource(R.color.bhaktmilan_text_secondary)
                )

                Text(
                    text = plan.name,
                    style =
                        MaterialTheme.typography.titleMedium,
                    color = colorResource(R.color.bhaktmilan_text),
                    fontWeight =
                        FontWeight.SemiBold
                )

                Text(
                    text =
                        "${plan.duration_days} days membership",
                    style =
                        MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.bhaktmilan_text_secondary)
                )
            }

            Text(
                text =
                    "₹${plan.price}",
                style =
                    MaterialTheme.typography.titleLarge.copy(
                        fontWeight =
                            FontWeight.Bold
                    ),
                color = colorResource(R.color.bhaktmilan_burgundy)
            )
        }
    }
}


// =========================================================
// PAYMENT CARD
// =========================================================

@Composable
private fun PaymentCard(
    plan: PremiumPlan
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colorResource(R.color.bhaktmilan_cream))
            .padding(15.dp)
    ) {

        Column(
            modifier =
                Modifier.fillMaxWidth(),
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = "Payment Amount",
                style =
                    MaterialTheme.typography.labelMedium,
                color = colorResource(R.color.bhaktmilan_text_secondary)
            )

            Text(
                text = "₹${plan.price}",
                style =
                    MaterialTheme.typography.headlineMedium.copy(
                        fontWeight =
                            FontWeight.Bold
                    ),
                color = colorResource(R.color.bhaktmilan_burgundy)
            )

            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colorResource(R.color.bhaktmilan_surface))
                    .padding(8.dp)
            ) {

                Image(
                    painter = painterResource(
                        id =
                            PremiumPaymentConfig
                                .QR_IMAGE_RES
                    ),
                    contentDescription =
                        "Premium payment QR",
                    modifier =
                        Modifier.fillMaxWidth(),
                    contentScale =
                        ContentScale.Fit
                )
            }

            Text(
                text =
                    "Scan the QR code and pay ₹${plan.price}.",
                style =
                    MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.bhaktmilan_text_secondary)
            )
        }
    }
}


// =========================================================
// AFTER PAYMENT
// =========================================================

@Composable
private fun AfterPaymentCard() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colorResource(R.color.bhaktmilan_surface))
            .padding(15.dp)
    ) {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            PaymentStep(
                number = "1",
                title = "Complete the payment",
                description =
                    "Pay the amount shown for your selected plan."
            )

            HorizontalDivider(
                color = colorResource(R.color.bhaktmilan_divider_soft)
            )

            PaymentStep(
                number = "2",
                title = "Send payment screenshot",
                description =
                    "Send your payment screenshot on WhatsApp to " +
                            PremiumPaymentConfig
                                .WHATSAPP_NUMBER
            )

            HorizontalDivider(
                color = colorResource(R.color.bhaktmilan_divider_soft)
            )

            PaymentStep(
                number = "3",
                title = "Wait for verification",
                description =
                    "After manual verification, the admin will approve your premium request."
            )
        }
    }
}


// =========================================================
// PAYMENT STEP
// =========================================================

@Composable
private fun PaymentStep(
    number: String,
    title: String,
    description: String
) {

    Row(
        modifier =
            Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(10.dp),
        verticalAlignment =
            Alignment.Top
    ) {

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.bhaktmilan_burgundy)),
            contentAlignment =
                Alignment.Center
        ) {

            Text(
                text = number,
                color = colorResource(R.color.bhaktmilan_text_on_primary),
                style =
                    MaterialTheme.typography.labelSmall,
                fontWeight =
                    FontWeight.Bold
            )
        }

        Column(
            modifier =
                Modifier.weight(1f),
            verticalArrangement =
                Arrangement.spacedBy(3.dp)
        ) {

            Text(
                text = title,
                style =
                    MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.bhaktmilan_text),
                fontWeight =
                    FontWeight.SemiBold
            )

            Text(
                text = description,
                style =
                    MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.bhaktmilan_text_secondary)
            )
        }
    }
}


// =========================================================
// NOTE CARD
// =========================================================

@Composable
private fun NoteCard() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colorResource(R.color.bhaktmilan_gold_soft))
            .padding(14.dp)
    ) {

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(10.dp),
            verticalAlignment =
                Alignment.Top
        ) {

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.bhaktmilan_gold)),
                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text = "!",
                    color = colorResource(R.color.bhaktmilan_surface),
                    style =
                        MaterialTheme.typography.labelMedium,
                    fontWeight =
                        FontWeight.Bold
                )
            }

            Column(
                modifier =
                    Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(3.dp)
            ) {

                Text(
                    text = "Important",
                    style =
                        MaterialTheme.typography.labelMedium,
                    color = colorResource(R.color.bhaktmilan_text),
                    fontWeight =
                        FontWeight.SemiBold
                )

                Text(
                    text =
                        "Please make the payment only for the selected plan and send the payment screenshot after payment.",
                    style =
                        MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.bhaktmilan_text_secondary)
                )
            }
        }
    }
}


// =========================================================
// SECTION HEADER
// =========================================================

@Composable
private fun DialogSectionHeader(
    number: String,
    title: String,
    subtitle: String
) {

    Row(
        modifier =
            Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(10.dp),
        verticalAlignment =
            Alignment.Top
    ) {

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.bhaktmilan_cream)),
            contentAlignment =
                Alignment.Center
        ) {

            Text(
                text = number,
                style =
                    MaterialTheme.typography.labelSmall,
                color = colorResource(R.color.bhaktmilan_burgundy),
                fontWeight =
                    FontWeight.Bold
            )
        }

        Column(
            modifier =
                Modifier.weight(1f),
            verticalArrangement =
                Arrangement.spacedBy(2.dp)
        ) {

            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleSmall,
                color = colorResource(R.color.bhaktmilan_text),
                fontWeight =
                    FontWeight.SemiBold
            )

            Text(
                text = subtitle,
                style =
                    MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.bhaktmilan_text_secondary)
            )
        }
    }
}

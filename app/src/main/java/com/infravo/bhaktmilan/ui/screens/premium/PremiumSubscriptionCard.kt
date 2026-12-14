package com.infravo.bhaktmilan.ui.screens.premium

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infravo.bhaktmilan.R
import com.infravo.bhaktmilan.data.remote.response.MySubscription

@Composable
fun SubscriptionStatusCard(subscription: MySubscription) {
    Log.d("PremiumSubscriptionCard", "Rendering subscription status=${subscription.status}")

    val status = subscription.status?.trim()?.uppercase().orEmpty()
    val active = subscription.is_premium
    val statusLabel = when {
        active -> "Active"
        status == "PENDING" -> "Pending approval"
        status == "REJECTED" -> "Request rejected"
        status == "EXPIRED" -> "Expired"
        else -> "Not active"
    }
    val detail = when {
        active && !subscription.expires_at.isNullOrBlank() ->
            "Valid till ${subscription.expires_at}  •  ${subscription.days_left ?: 0} days left"
        status == "PENDING" -> "Your request is waiting for approval"
        status == "REJECTED" -> "Your previous request was rejected"
        status == "EXPIRED" -> "Your membership has expired"
        else -> subscription.plan?.takeIf { it.isNotBlank() } ?: "Explore plans below"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        shape = RoundedCornerShape(19.dp),
        border = BorderStroke(
            1.dp,
            colorResource(R.color.bhaktmilan_border)
        ),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.bhaktmilan_cream)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        colorResource(R.color.bhaktmilan_gold_soft),
                        RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = colorResource(R.color.bhaktmilan_gold),
                    modifier = Modifier.size(31.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Your Subscription",
                    color = colorResource(R.color.bhaktmilan_text),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                if (active) {
                                    colorResource(R.color.bhaktmilan_success_green)
                                } else {
                                    colorResource(R.color.bhaktmilan_gold)
                                },
                                CircleShape
                            )
                    )
                    Text(
                        text = statusLabel,
                        color = if (active) {
                            colorResource(R.color.bhaktmilan_success_green)
                        } else {
                            colorResource(R.color.bhaktmilan_burgundy)
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = detail,
                    color = colorResource(R.color.bhaktmilan_text_secondary),
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    maxLines = 2
                )
            }

            if (active) {
                Row(
                    modifier = Modifier
                        .background(
                            colorResource(R.color.bhaktmilan_cream),
                            RoundedCornerShape(22.dp)
                        )
                        .padding(
                            start = 10.dp,
                            end = 5.dp,
                            top = 8.dp,
                            bottom = 8.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View Details",
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colorResource(R.color.bhaktmilan_burgundy),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

package com.infravo.bhaktmilan.ui.screens.premium

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import com.infravo.bhaktmilan.data.remote.response.PremiumPlan

private const val TAG = "PremiumPlanCard"

@Composable
fun PremiumPlanCard(
    plan: PremiumPlan,
    isSelected: Boolean,
    isPremium: Boolean,
    isSubmitting: Boolean,
    onClick: () -> Unit
) {
    val isPopular = plan.duration_days == 90
    val description = when (plan.duration_days) {
        90 -> "Best value for serious matches"
        180 -> "More time, more possibilities"
        365 -> "Maximum benefits and visibility"
        else -> "Enjoy Premium membership benefits"
    }

    Log.d(TAG, "plan=${plan.id}, selected=$isSelected, activePremium=$isPremium, submitting=$isSubmitting")

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 5.dp)) {
        Box {
            Card(
                modifier = Modifier.fillMaxWidth().clickable(enabled = !isSubmitting) {
                    Log.d(TAG, "Plan selected: ${plan.id}")
                    onClick()
                },
                shape = RoundedCornerShape(17.dp),
                border = BorderStroke(
                    if (isSelected) 1.7.dp else 1.dp,
                    colorResource(if (isSelected) R.color.bhaktmilan_burgundy else R.color.bhaktmilan_border)
                ),
                colors = CardDefaults.cardColors(
                    containerColor = colorResource(if (isSelected) R.color.bhaktmilan_gold_soft else R.color.bhaktmilan_cream)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(43.dp)
                            .background(colorResource(R.color.bhaktmilan_gold_soft), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DateRange,
                            contentDescription = "Plan duration",
                            tint = colorResource(R.color.bhaktmilan_burgundy),
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f).padding(start = 10.dp, end = 8.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(plan.name, color = colorResource(R.color.bhaktmilan_text), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(3.dp))
                        Text(description, color = colorResource(R.color.bhaktmilan_text_secondary), fontSize = 10.sp, lineHeight = 13.sp)
                    }
                    Column(
                        modifier = Modifier.padding(start = 7.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("₹${plan.price}", color = colorResource(R.color.bhaktmilan_burgundy), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(2.dp))
                        Text(plan.duration_days?.let { "Valid for $it days" } ?: "Premium plan", color = colorResource(R.color.bhaktmilan_text_secondary), fontSize = 9.sp)
                    }
                    Spacer(Modifier.size(9.dp))
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = if (isSelected) "Selected plan" else "Select plan",
                        tint = if (isSelected) colorResource(R.color.bhaktmilan_burgundy) else colorResource(R.color.bhaktmilan_gold),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (isPopular) {
                Text(
                    text = "★  Most Popular",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 16.dp)
                        .background(colorResource(R.color.bhaktmilan_burgundy), RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomEnd = 7.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    color = colorResource(R.color.bhaktmilan_cream),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

package com.infravo.bhaktmilan.ui.screens.premium

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infravo.bhaktmilan.R

@Composable
fun PremiumBenefitsCard(modifier: Modifier = Modifier) {
    Log.d("PremiumBenefitsCard", "Rendering four premium benefit tiles")

    val benefits = listOf(
        BenefitItem("View\nContact Details", Icons.Filled.People, false),
        BenefitItem("Send Unlimited\nInterests", Icons.Filled.AllInclusive, true),
        BenefitItem("Get Priority\nin Search", Icons.Filled.Star, false),
        BenefitItem("Higher Profile\nVisibility", Icons.Filled.Bolt, false)
    )

    Column(modifier = modifier.fillMaxWidth()) {
        PremiumSectionTitle(text = "Premium Benefits")
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            benefits.forEach { benefit ->
                Card(
                    modifier = Modifier.weight(1f).height(106.dp),
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, colorResource(R.color.bhaktmilan_border)),
                    colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_cream)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 11.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = benefit.icon,
                            contentDescription = null,
                            modifier = Modifier.size(25.dp),
                            tint = if (benefit.goldIcon) colorResource(R.color.bhaktmilan_burgundy)
                            else colorResource(R.color.bhaktmilan_gold)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = benefit.label,
                            color = colorResource(R.color.bhaktmilan_text),
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PremiumSectionTitle(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.weight(1f).height(1.dp).background(colorResource(R.color.bhaktmilan_gold)))
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp),
            color = colorResource(R.color.bhaktmilan_burgundy),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.weight(1f).height(1.dp).background(colorResource(R.color.bhaktmilan_gold)))
    }
}

private data class BenefitItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val goldIcon: Boolean
)

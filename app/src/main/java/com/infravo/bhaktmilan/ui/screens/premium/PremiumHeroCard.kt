package com.infravo.bhaktmilan.ui.screens.premium

import android.util.Log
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infravo.bhaktmilan.R

/** Intro block only. Deliberately contains no top toolbar or right-side artwork. */
@Composable
fun PremiumHeroCard(modifier: Modifier = Modifier) {
    Log.d("PremiumHeroCard", "Rendering compact premium introduction")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colorResource(R.color.bhaktmilan_cream))
            .padding(horizontal = 18.dp, vertical = 17.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = colorResource(R.color.bhaktmilan_gold),
                modifier = Modifier.size(27.dp)
            )
            Text(
                text = "Premium Membership",
                color = colorResource(R.color.bhaktmilan_burgundy),
                fontSize = 23.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = "Unlock the best of BhaktMilan and find your perfect match faster.",
            color = colorResource(R.color.bhaktmilan_text),
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}

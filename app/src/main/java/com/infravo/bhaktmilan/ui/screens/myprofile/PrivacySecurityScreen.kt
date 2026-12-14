package com.infravo.bhaktmilan.ui.screens.myprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import com.infravo.bhaktmilan.R
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
@Composable
fun PrivacySecurityScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.bhaktmilan_cream))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorResource(R.color.bhaktmilan_surface))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = colorResource(R.color.bhaktmilan_burgundy_dark)
                )
            }

            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = "Privacy & Security",
                    color = colorResource(R.color.bhaktmilan_text),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Your privacy matters to us",
                    color = colorResource(R.color.bhaktmilan_text_muted),
                    fontSize = 12.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 30.dp)
        ) {
            TrustHeroCard()
            Spacer(Modifier.height(16.dp))
            PrivacyMessageCard()
            Spacer(Modifier.height(13.dp))
            CommitmentCard()
            Spacer(Modifier.height(14.dp))
            TrustFooter()
        }
    }
}

@Composable
private fun TrustHeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_burgundy_dark)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .size(145.dp)
                    .align(Alignment.TopEnd)
                    .background(colorResource(R.color.bhaktmilan_burgundy).copy(alpha = 0.55f), CircleShape)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 25.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.bhaktmilan_gold).copy(alpha = 0.15f))
                        .border(1.dp, colorResource(R.color.bhaktmilan_gold).copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = colorResource(R.color.bhaktmilan_gold),
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    "Your Privacy Matters",
                    color = colorResource(R.color.bhaktmilan_surface),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Trust is the foundation of every meaningful relationship.",
                    color = colorResource(R.color.bhaktmilan_surface).copy(alpha = 0.84f),
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(15.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(23.dp).height(1.dp).background(colorResource(R.color.bhaktmilan_gold)))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "TRUST • RESPECT • PRIVACY",
                        color = colorResource(R.color.bhaktmilan_gold),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.width(23.dp).height(1.dp).background(colorResource(R.color.bhaktmilan_gold)))
                }
            }
        }
    }
}

@Composable
private fun PrivacyMessageCard() {
    Card(
        Modifier.fillMaxWidth().border(1.dp, colorResource(R.color.bhaktmilan_divider_soft).copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_surface)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(19.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconContainer(Icons.Outlined.Lock)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Your data is in safe hands.",
                        color = colorResource(R.color.bhaktmilan_text),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "We respect your privacy.",
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(15.dp))
            Text(
                "At Bhakt Milan, your personal information is handled with care. We take appropriate measures to help keep your information secure and to provide you with a safe and comfortable experience.",
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 12.sp,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(11.dp))
            Text(
                "Your information is used to provide and improve your Bhakt Milan experience and is not meant to be shared carelessly.",
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 12.sp,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(colorResource(R.color.bhaktmilan_gold_soft))
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = colorResource(R.color.bhaktmilan_burgundy),
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Your privacy matters, your data is in safe hands.",
                    color = colorResource(R.color.bhaktmilan_burgundy_dark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun CommitmentCard() {
    Card(
        Modifier.fillMaxWidth().border(1.dp, colorResource(R.color.bhaktmilan_divider_soft).copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_surface)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(19.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconContainer(Icons.Outlined.Security, gold = true)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Our Commitment",
                        color = colorResource(R.color.bhaktmilan_text),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "Built around trust and respect",
                        color = colorResource(R.color.bhaktmilan_text_muted),
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(Modifier.height(17.dp))
            CommitmentRow(
                title = "Privacy comes first",
                description = "We treat your personal information with care."
            )
            CommitmentDivider()
            CommitmentRow(
                title = "Respect for your information",
                description = "Your information is handled thoughtfully."
            )
            CommitmentDivider()
            CommitmentRow(
                title = "A trusted experience",
                description = "We aim to make every connection feel comfortable and meaningful."
            )
        }
    }
}

@Composable
private fun CommitmentRow(
    title: String,
    description: String
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .size(29.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.bhaktmilan_cream)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = colorResource(R.color.bhaktmilan_burgundy),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = colorResource(R.color.bhaktmilan_text),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                description,
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 11.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun CommitmentDivider() {
    Spacer(Modifier.height(13.dp))
    HorizontalDivider(color = colorResource(R.color.bhaktmilan_divider_soft))
    Spacer(Modifier.height(13.dp))
}

@Composable
private fun IconContainer(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gold: Boolean = false
) {
    Box(
        Modifier
            .size(43.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (gold) colorResource(R.color.bhaktmilan_gold_soft) else colorResource(R.color.bhaktmilan_cream)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (gold) colorResource(R.color.bhaktmilan_gold) else colorResource(R.color.bhaktmilan_burgundy),
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun TrustFooter() {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.bhaktmilan_cream)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.VerifiedUser,
                contentDescription = null,
                tint = colorResource(R.color.bhaktmilan_burgundy),
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Your trust is important to us.",
            color = colorResource(R.color.bhaktmilan_burgundy_dark),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Built on Trust • Designed for Meaningful Connections",
            color = colorResource(R.color.bhaktmilan_text_muted),
            fontSize = 10.sp,
            textAlign = TextAlign.Center
        )
    }
}
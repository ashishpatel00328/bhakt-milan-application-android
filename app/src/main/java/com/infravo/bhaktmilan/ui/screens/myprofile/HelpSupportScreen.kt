package com.infravo.bhaktmilan.ui.screens.myprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import com.infravo.bhaktmilan.R
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
@Composable
fun HelpSupportScreen(
    onBack: () -> Unit,
    onContactSupport: () -> Unit = {},
    onReportProblem: () -> Unit = {}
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
                    text = "Help & Support",
                    color = colorResource(R.color.bhaktmilan_text),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "We're here to help",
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
            SupportHeroCard()

            Spacer(Modifier.height(24.dp))

            SectionHeading(
                title = "How can we help?",
                subtitle = "Choose the support you need"
            )

            Spacer(Modifier.height(12.dp))

            HelpOptionCard(
                icon = Icons.Outlined.HelpOutline,
                title = "Frequently Asked Questions",
                description = "Find answers to common questions about using Bhakt Milan.",
                onClick = {}
            )

            Spacer(Modifier.height(10.dp))

            HelpOptionCard(
                icon = Icons.Outlined.Security,
                title = "Safety & Privacy",
                description = "Learn how to keep your profile and conversations safe.",
                onClick = {}
            )

            Spacer(Modifier.height(10.dp))

            HelpOptionCard(
                icon = Icons.Outlined.ReportProblem,
                title = "Report a Problem",
                description = "Tell us about an issue that needs our attention.",
                onClick = onReportProblem
            )

            Spacer(Modifier.height(20.dp))

            SupportContactCard(onClick = onContactSupport)

            Spacer(Modifier.height(14.dp))

            CommunityMessageCard()

            Spacer(Modifier.height(22.dp))

            Text(
                text = "Bhakt Milan",
                color = colorResource(R.color.bhaktmilan_burgundy_dark),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Helping you connect with confidence.",
                color = colorResource(R.color.bhaktmilan_text_muted),
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SupportHeroCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_burgundy_dark)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(138.dp)
                    .align(Alignment.TopEnd)
                    .background(
                        color = colorResource(R.color.bhaktmilan_burgundy).copy(alpha = 0.55f),
                        shape = CircleShape
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.bhaktmilan_gold).copy(alpha = 0.17f))
                        .border(1.dp, colorResource(R.color.bhaktmilan_gold).copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SupportAgent,
                        contentDescription = null,
                        tint = colorResource(R.color.bhaktmilan_gold),
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(Modifier.height(15.dp))

                Text(
                    text = "We're here for you",
                    color = colorResource(R.color.bhaktmilan_surface),
                    fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Serif
                )

                Spacer(Modifier.height(7.dp))

                Text(
                    text = "Every meaningful journey deserves a little support.",
                    color = colorResource(R.color.bhaktmilan_surface).copy(alpha = 0.82f),
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(15.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        Modifier
                            .width(24.dp)
                            .height(1.dp)
                            .background(colorResource(R.color.bhaktmilan_gold).copy(alpha = 0.8f))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "WE'RE LISTENING",
                        color = colorResource(R.color.bhaktmilan_gold),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .width(24.dp)
                            .height(1.dp)
                            .background(colorResource(R.color.bhaktmilan_gold).copy(alpha = 0.8f))
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String
) {
    Column(modifier = Modifier.padding(start = 2.dp)) {
        Text(
            text = title,
            color = colorResource(R.color.bhaktmilan_text),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            color = colorResource(R.color.bhaktmilan_text_muted),
            fontSize = 11.sp
        )
    }
}

@Composable
private fun HelpOptionCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, colorResource(R.color.bhaktmilan_divider_soft).copy(alpha = 0.75f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_surface)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorResource(R.color.bhaktmilan_cream)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorResource(R.color.bhaktmilan_burgundy),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(13.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = colorResource(R.color.bhaktmilan_text),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    color = colorResource(R.color.bhaktmilan_text_secondary),
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(Modifier.width(7.dp))

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = colorResource(R.color.bhaktmilan_gold),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun SupportContactCard(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, colorResource(R.color.bhaktmilan_gold).copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_gold_soft)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colorResource(R.color.bhaktmilan_surface)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = colorResource(R.color.bhaktmilan_burgundy),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Need personal assistance?",
                        color = colorResource(R.color.bhaktmilan_text),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Our support team is ready to help.",
                        color = colorResource(R.color.bhaktmilan_text_secondary),
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(15.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorResource(R.color.bhaktmilan_surface).copy(alpha = 0.78f))
                    .padding(horizontal = 13.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null,
                    tint = colorResource(R.color.bhaktmilan_burgundy),
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Contact Support",
                    color = colorResource(R.color.bhaktmilan_burgundy),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = colorResource(R.color.bhaktmilan_burgundy),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun CommunityMessageCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_surface)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(17.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(colorResource(R.color.bhaktmilan_cream)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = colorResource(R.color.bhaktmilan_burgundy),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(11.dp))

                Text(
                    text = "We're building this journey together.",
                    color = colorResource(R.color.bhaktmilan_text),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(14.dp))

            androidx.compose.material3.HorizontalDivider(
                color = colorResource(R.color.bhaktmilan_divider_soft).copy(alpha = 0.8f)
            )

            Spacer(Modifier.height(13.dp))

            Text(
                text = "Your feedback helps us make Bhakt Milan a more welcoming, respectful and meaningful place for everyone.",
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 11.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = colorResource(R.color.bhaktmilan_burgundy),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "Your voice matters.",
                    color = colorResource(R.color.bhaktmilan_burgundy),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
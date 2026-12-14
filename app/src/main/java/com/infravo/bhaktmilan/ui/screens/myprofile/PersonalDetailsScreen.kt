package com.infravo.bhaktmilan.ui.screens.myprofile

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.WorkOutline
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.infravo.bhaktmilan.data.remote.response.ProfileDetail
import com.infravo.bhaktmilan.utils.ProfilePhotoUtils

@Composable
fun PersonalDetailsScreen(
    profile: ProfileDetail,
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
            Column(Modifier.padding(start = 12.dp)) {
                Text(
                    "Personal Details",
                    color = colorResource(R.color.bhaktmilan_burgundy_dark),
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Your profile information",
                    color = colorResource(R.color.bhaktmilan_text_muted),
                    fontSize = 12.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 17.dp)
                .padding(bottom = 32.dp)
        ) {
            ProfileHeroCard(profile)
            Spacer(Modifier.height(18.dp))

            DetailSectionCard(
                title = "Basic Information",
                subtitle = "Essential profile details",
                icon = Icons.Outlined.Person
            ) {
                DetailGrid(
                    listOf(
                        DetailItem("Full Name", profile.full_name.orEmpty().ifBlank { "Not specified" }),
                        DetailItem("Age", profile.age?.let { "$it years" } ?: "Not specified"),
                        DetailItem("Date of Birth", profile.date_of_birth.orEmpty().ifBlank { "Not specified" }, Icons.Outlined.Cake),
                        DetailItem("Gender", displayIdValue(profile.gender)),
                        DetailItem("Marital Status", displayIdValue(profile.marital_status)),
                        DetailItem("Height", profile.height_cm?.let { "$it cm" } ?: "Not specified"),
                        DetailItem("Weight", profile.weight_kg?.let { "$it kg" } ?: "Not specified"),
                        DetailItem("Manglik", yesNoValue(profile.manglik))
                    )
                )
            }
            Spacer(Modifier.height(14.dp))

            DetailSectionCard(
                title = "Religious & Community",
                subtitle = "Spiritual and community background",
                icon = Icons.Outlined.SelfImprovement
            ) {
                DetailGrid(
                    listOf(
                        DetailItem("Sampradaya", profile.sampraday.orEmpty().ifBlank { "Not specified" }, highlight = true),
                        DetailItem("Guru", profile.guru.orEmpty().ifBlank { "Not specified" }),
                        DetailItem("Caste", profile.caste.orEmpty().ifBlank { "Not specified" }),
                        DetailItem("Sub Caste", profile.sub_caste.orEmpty().ifBlank { "Not specified" }),
                        DetailItem("Gotra", profile.gotra.orEmpty().ifBlank { "Not specified" }),
                        DetailItem("Nakshatra", profile.nakshatra.orEmpty().ifBlank { "Not specified" }),
                        DetailItem("Zodiac", profile.zodiac.orEmpty().ifBlank { "Not specified" }),
                        DetailItem("Family is Satsangi", yesNoValue(profile.family_is_satsangi))
                    )
                )
            }
            Spacer(Modifier.height(14.dp))

            DetailSectionCard(
                title = "Education & Career",
                subtitle = "Professional and educational background",
                icon = Icons.Outlined.School
            ) {
                DetailGrid(
                    listOf(
                        DetailItem("Education", profile.education.orEmpty().ifBlank { "Not specified" }, Icons.Outlined.MenuBook),
                        DetailItem("Occupation", profile.occupation.orEmpty().ifBlank { "Not specified" }, Icons.Outlined.WorkOutline),
                        DetailItem("Annual Income", profile.annual_income.orEmpty().ifBlank { "Not specified" }),
                        DetailItem("Father's Occupation", profile.father_occupation.orEmpty().ifBlank { "Not specified" })
                    )
                )
            }
            Spacer(Modifier.height(14.dp))

            DetailSectionCard(
                title = "Family Information",
                subtitle = "Family and sibling details",
                icon = Icons.Outlined.Person
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    FamilyNameRow("Father", profile.father_name.orEmpty().ifBlank { "Not specified" })
                    HorizontalDivider(color = colorResource(R.color.bhaktmilan_divider_soft))
                    FamilyNameRow("Mother", profile.mother_name.orEmpty().ifBlank { "Not specified" })
                    HorizontalDivider(color = colorResource(R.color.bhaktmilan_divider_soft))
                    SiblingStatsRow("Brothers", profile.married_brothers ?: 0, profile.unmarried_brothers ?: 0)
                    HorizontalDivider(color = colorResource(R.color.bhaktmilan_divider_soft))
                    SiblingStatsRow("Sisters", profile.married_sisters ?: 0, profile.unmarried_sisters ?: 0)
                }
            }
            Spacer(Modifier.height(14.dp))

            DetailSectionCard(
                title = "Location & Contact",
                subtitle = "Location and communication details",
                icon = Icons.Outlined.LocationOn
            ) {
                DetailGrid(
                    listOf(
                        DetailItem("Birth Place", profile.birth_place.orEmpty().ifBlank { "Not specified" }, Icons.Outlined.LocationOn),
                        DetailItem("Country", displayIdValue(profile.country)),
                        DetailItem("State", displayIdValue(profile.state)),
                        DetailItem("City", displayIdValue(profile.city)),
                        DetailItem("Mother Tongue", profile.mother_tongue.orEmpty().ifBlank { "Not specified" }),
                        DetailItem("WhatsApp", profile.whatsapp_number.orEmpty().ifBlank { "Not specified" }, Icons.Outlined.Phone)
                    )
                )
            }
            Spacer(Modifier.height(14.dp))

            AboutMeCard(profile.about_me)
            Spacer(Modifier.height(14.dp))
            ProfileStatusCard(profile)
            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.bhaktmilan_cream)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = colorResource(R.color.bhaktmilan_burgundy), modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "Your privacy matters, your data is in safe hands.",
                    color = colorResource(R.color.bhaktmilan_text_muted),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun ProfileHeroCard(profile: ProfileDetail) {
    Card(
        Modifier.fillMaxWidth().padding(top = 7.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_burgundy_dark)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colorResource(R.color.bhaktmilan_burgundy_dark),
                            colorResource(R.color.bhaktmilan_burgundy),
                            colorResource(R.color.bhaktmilan_burgundy_dark)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(118.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.bhaktmilan_cream))
                    .border(3.dp, colorResource(R.color.bhaktmilan_gold), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (!profile.profile_photo.isNullOrBlank()) {
                    AsyncImage(
                        model = ProfilePhotoUtils.resolveUrl(profile.profile_photo),
                        contentDescription = "Profile photo",
                        modifier = Modifier.size(112.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = colorResource(R.color.bhaktmilan_burgundy), modifier = Modifier.size(48.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                profile.full_name.orEmpty().ifBlank { "Your Profile" },
                color = colorResource(R.color.bhaktmilan_surface),
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Serif,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            val headline = buildHeadline(profile)
            if (headline.isNotBlank()) {
                Text(
                    headline,
                    color = colorResource(R.color.bhaktmilan_surface).copy(alpha = 0.82f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(13.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (profile.age != null) ProfilePill("${profile.age} years")
                if (!profile.sampraday.isNullOrBlank()) ProfilePill(profile.sampraday)
                ProfilePill(if (profile.is_active == true) "Active" else "Profile", isGold = profile.is_active == true)
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .border(1.dp, colorResource(R.color.bhaktmilan_border).copy(alpha = 0.75f), RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_surface)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 19.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(colorResource(R.color.bhaktmilan_gold_soft)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = colorResource(R.color.bhaktmilan_burgundy_dark), modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = colorResource(R.color.bhaktmilan_text), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(3.dp))
                    Text(subtitle, color = colorResource(R.color.bhaktmilan_text_muted), fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(15.dp))
            content()
        }
    }
}

@Composable
private fun DetailGrid(items: List<DetailItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                rowItems.forEach { item ->
                    DetailValueBox(item, Modifier.weight(1f))
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DetailValueBox(item: DetailItem, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(13.dp))
            .background(if (item.highlight) colorResource(R.color.bhaktmilan_gold_soft) else colorResource(R.color.bhaktmilan_cream))
            .border(
                1.dp,
                if (item.highlight) colorResource(R.color.bhaktmilan_gold).copy(alpha = 0.45f) else colorResource(R.color.bhaktmilan_divider_soft),
                RoundedCornerShape(13.dp)
            )
            .padding(horizontal = 13.dp, vertical = 13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (item.icon != null) {
                Icon(item.icon, contentDescription = null, tint = colorResource(R.color.bhaktmilan_burgundy), modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(item.label, color = colorResource(R.color.bhaktmilan_text_muted), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(5.dp))
        Text(
            item.value,
            color = if (item.highlight) colorResource(R.color.bhaktmilan_text_on_gold) else colorResource(R.color.bhaktmilan_text),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 17.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FamilyNameRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(colorResource(R.color.bhaktmilan_cream)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Person, contentDescription = null, tint = colorResource(R.color.bhaktmilan_burgundy), modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = colorResource(R.color.bhaktmilan_text_muted), fontSize = 11.sp)
            Spacer(Modifier.height(2.dp))
            Text(value, color = colorResource(R.color.bhaktmilan_text), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SiblingStatsRow(title: String, married: Int, unmarried: Int) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = colorResource(R.color.bhaktmilan_text), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        MiniStatChip("Married", married)
        Spacer(Modifier.width(7.dp))
        MiniStatChip("Unmarried", unmarried)
    }
}

@Composable
private fun MiniStatChip(label: String, value: Int) {
    Row(
        Modifier.clip(RoundedCornerShape(10.dp)).background(colorResource(R.color.bhaktmilan_cream))
            .border(1.dp, colorResource(R.color.bhaktmilan_divider_soft), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(value.toString(), color = colorResource(R.color.bhaktmilan_burgundy), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(4.dp))
        Text(label, color = colorResource(R.color.bhaktmilan_text_muted), fontSize = 9.sp)
    }
}

@Composable
private fun AboutMeCard(about: String?) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_surface)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 19.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(colorResource(R.color.bhaktmilan_gold_soft)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = colorResource(R.color.bhaktmilan_burgundy_dark), modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("About Me", color = colorResource(R.color.bhaktmilan_text), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("A little about yourself", color = colorResource(R.color.bhaktmilan_text_muted), fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(13.dp))
            Text(
                about.orEmpty().ifBlank { "No introduction has been added yet." },
                color = if (about.isNullOrBlank()) colorResource(R.color.bhaktmilan_text_muted) else colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 13.sp,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun ProfileStatusCard(profile: ProfileDetail) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_surface)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 19.dp)) {
            Text("Profile Status", color = colorResource(R.color.bhaktmilan_text), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(13.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatusPill(
                    "Active",
                    if (profile.is_active == true) "Yes" else "No",
                    profile.is_active == true,
                    Modifier.weight(1f)
                )
                StatusPill(
                    "Status",
                    profile.status.orEmpty().ifBlank { "Not specified" },
                    false,
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatusPill(title: String, value: String, active: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(13.dp))
            .background(if (active) colorResource(R.color.bhaktmilan_cream) else colorResource(R.color.bhaktmilan_cream))
            .border(1.dp, if (active) colorResource(R.color.bhaktmilan_burgundy).copy(alpha = 0.18f) else colorResource(R.color.bhaktmilan_divider_soft), RoundedCornerShape(13.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(title, color = colorResource(R.color.bhaktmilan_text_muted), fontSize = 9.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Text(value, color = if (active) colorResource(R.color.bhaktmilan_burgundy_dark) else colorResource(R.color.bhaktmilan_text), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ProfilePill(text: String, isGold: Boolean = false) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(if (isGold) colorResource(R.color.bhaktmilan_gold_soft) else colorResource(R.color.bhaktmilan_cream))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text,
            color = if (isGold) colorResource(R.color.bhaktmilan_text_on_gold) else colorResource(R.color.bhaktmilan_burgundy),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private data class DetailItem(
    val label: String,
    val value: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val highlight: Boolean = false
)

private fun yesNoValue(value: Boolean?): String = when (value) {
    true -> "Yes"
    false -> "No"
    null -> "Not specified"
}

private fun displayIdValue(value: Int?): String = value?.toString() ?: "Not specified"

private fun buildHeadline(profile: ProfileDetail): String {
    val parts = mutableListOf<String>()
    profile.age?.let { parts.add("$it years") }
    if (!profile.education.isNullOrBlank()) parts.add(profile.education)
    if (!profile.occupation.isNullOrBlank()) parts.add(profile.occupation)
    return parts.joinToString(" • ")
}
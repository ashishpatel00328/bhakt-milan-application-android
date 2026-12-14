package com.infravo.bhaktmilan.ui.screens.myprofile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.infravo.bhaktmilan.R
import com.infravo.bhaktmilan.data.remote.response.ProfileDetail
import com.infravo.bhaktmilan.ui.viewmodel.MyProfileUiState
import com.infravo.bhaktmilan.utils.ProfilePhotoUtils

/** Single source of truth: values are read directly from res/values/colors.xml. */
private object ProfileColors {
    val Background: Color @Composable get() = colorResource(R.color.bhaktmilan_cream)
    val Burgundy: Color @Composable get() = colorResource(R.color.bhaktmilan_burgundy)
    val BurgundyDark: Color @Composable get() = colorResource(R.color.bhaktmilan_burgundy_dark)
    val BurgundySoft: Color @Composable get() = colorResource(R.color.bhaktmilan_accent).copy(alpha = 0.09f)
    val Gold: Color @Composable get() = colorResource(R.color.bhaktmilan_gold)
    val GoldSoft: Color @Composable get() = colorResource(R.color.bhaktmilan_gold_soft)
    val Surface: Color @Composable get() = colorResource(R.color.bhaktmilan_surface)
    val Border: Color @Composable get() = colorResource(R.color.bhaktmilan_border)
    val Divider: Color @Composable get() = colorResource(R.color.bhaktmilan_divider_soft)
    val TextPrimary: Color @Composable get() = colorResource(R.color.bhaktmilan_text)
    val TextSecondary: Color @Composable get() = colorResource(R.color.bhaktmilan_text_secondary)
    val TextMuted: Color @Composable get() = colorResource(R.color.bhaktmilan_text_muted)
}

@Composable
fun MyProfileScreen(
    uiState: MyProfileUiState,
    onClearError: () -> Unit,
    onViewProfile: (ProfileDetail) -> Unit,
    onEditProfile: () -> Unit,
    onPersonalDetailsClick: () -> Unit,
    onPrivacySecurityClick: () -> Unit,
    onHelpSupportClick: () -> Unit,
    onPremiumClick: () -> Unit,
    onLogout: () -> Unit,
    onUploadPhoto: (Uri) -> Unit
) {
    val context = LocalContext.current
    var showProfilePhotoPreview by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }

    val cropImageLauncher = rememberLauncherForActivityResult(
        contract = CropImageContract()
    ) { result ->
        if (result.isSuccessful) {
            val croppedUri = result.uriContent
            if (croppedUri != null) {
                onUploadPhoto(croppedUri)
            } else {
                Toast.makeText(
                    context,
                    "Unable to crop image. Please try again.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            result.error?.let { error ->
                Toast.makeText(
                    context,
                    error.localizedMessage ?: "Image cropping failed.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            cropImageLauncher.launch(
                CropImageContractOptions(
                    uri = uri,
                    cropImageOptions = CropImageOptions()
                )
            )
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            onClearError()
        }
    }

    LaunchedEffect(uiState.photoUploadSuccess) {
        uiState.photoUploadSuccess?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(uiState.photoUploadError) {
        uiState.photoUploadError?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ProfileColors.Background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ProfileColors.Burgundy)
            }
        }

        uiState.profile != null -> {
            val profile = uiState.profile

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ProfileColors.Background)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                // Screen heading and privacy promise
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Profile",
                            color = ProfileColors.Burgundy,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Security,
                                contentDescription = "Privacy and security",
                                tint = ProfileColors.Burgundy,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Your privacy matters, your data is in safe hands.",
                                color = ProfileColors.BurgundyDark,
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onEditProfile,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ProfileColors.Surface)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit profile",
                            tint = ProfileColors.Burgundy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                ProfileHeroCard(
                    profile = profile,
                    onViewPhoto = { showProfilePhotoPreview = true },
                    onChangePhoto = {
                        if (!uiState.isUploadingPhoto) {
                            photoPickerLauncher.launch("image/*")
                        }
                    },
                    isUploadingPhoto = uiState.isUploadingPhoto
                )

                if (showProfilePhotoPreview && !profile.profile_photo.isNullOrBlank()) {
                    Dialog(
                        onDismissRequest = { showProfilePhotoPreview = false }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(ProfileColors.Surface)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = ProfilePhotoUtils.resolveUrl(profile.profile_photo),
                                contentDescription = "Profile photo preview",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(440.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ProfileCompletionCard(profile = profile)

                Spacer(modifier = Modifier.height(14.dp))

                // One consolidated account menu: each destination appears once.
                ProfileMenuCard {
                    ProfileMenuRow(
                        icon = Icons.Outlined.Person,
                        title = "Profile Details",
                        subtitle = "View your personal and profile information",
                        onClick = onPersonalDetailsClick
                    )

                    ProfileMenuDivider()

                    ProfileMenuRow(
                        icon = Icons.Outlined.Lock,
                        title = "Privacy & Security",
                        subtitle = "Manage privacy and account security",
                        onClick = onPrivacySecurityClick
                    )

                    ProfileMenuDivider()

                    ProfileMenuRow(
                        icon = Icons.Outlined.HelpOutline,
                        title = "Help & Support",
                        subtitle = "FAQs, safety guidance and contact support",
                        onClick = onHelpSupportClick
                    )

                    ProfileMenuDivider()

                    ProfileMenuRow(
                        icon = Icons.Outlined.Star,
                        title = "Membership",
                        subtitle = "Explore BhaktMilan premium benefits",
                        iconTint = ProfileColors.Gold,
                        onClick = onPremiumClick
                    )

                    ProfileMenuDivider()

                    ProfileMenuRow(
                        icon = Icons.Outlined.ExitToApp,
                        title = "Logout",
                        subtitle = "Sign out from this device",
                        titleColor = ProfileColors.Burgundy,
                        iconTint = ProfileColors.Burgundy,
                        onClick = { showLogoutConfirmation = true }
                    )
                }

                if (showLogoutConfirmation) {
                    AlertDialog(
                        onDismissRequest = { showLogoutConfirmation = false },
                        title = {
                            Text(
                                text = "Logout?",
                                color = ProfileColors.Burgundy,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                text = "Are you sure you want to logout from BhaktMilan?",
                                color = ProfileColors.TextSecondary
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showLogoutConfirmation = false
                                    onLogout()
                                }
                            ) {
                                Text("Logout", color = ProfileColors.Burgundy)
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { showLogoutConfirmation = false }
                            ) {
                                Text("Cancel", color = ProfileColors.TextSecondary)
                            }
                        },
                        containerColor = ProfileColors.Surface,
                        titleContentColor = ProfileColors.Burgundy,
                        textContentColor = ProfileColors.TextSecondary,
                        shape = RoundedCornerShape(22.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Bhakt Milan",
                    color = ProfileColors.BurgundyDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Devotion meets destiny.",
                    color = ProfileColors.TextMuted,
                    fontSize = 10.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        else -> ProfileNotFoundState()
    }
}

@Composable
private fun ProfileHeroCard(
    profile: ProfileDetail,
    onViewPhoto: () -> Unit,
    onChangePhoto: () -> Unit,
    isUploadingPhoto: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 94.dp, height = 116.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(ProfileColors.BurgundySoft)
                    .border(2.dp, ProfileColors.Gold, RoundedCornerShape(18.dp))
                    .clickable(
                        enabled = !isUploadingPhoto && !profile.profile_photo.isNullOrBlank(),
                        onClick = onViewPhoto
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!profile.profile_photo.isNullOrBlank()) {
                    AsyncImage(
                        model = ProfilePhotoUtils.resolveUrl(profile.profile_photo),
                        contentDescription = "Profile photo. Tap to preview.",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "No profile photo",
                        tint = ProfileColors.Burgundy,
                        modifier = Modifier.size(42.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .size(29.dp)
                        .clip(CircleShape)
                        .background(ProfileColors.Burgundy)
                        .border(2.dp, ProfileColors.Surface, CircleShape)
                        .clickable(
                            enabled = !isUploadingPhoto,
                            onClick = onChangePhoto
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = "Change profile photo",
                        tint = ProfileColors.Surface,
                        modifier = Modifier.size(15.dp)
                    )
                }

                if (isUploadingPhoto) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(ProfileColors.Burgundy.copy(alpha = 0.62f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = ProfileColors.Surface,
                            strokeWidth = 3.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = profile.full_name.orEmpty().ifBlank { "Your Profile" },
                    color = ProfileColors.Burgundy,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                ProfileMetaText(profile = profile)

                Spacer(modifier = Modifier.height(9.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ProfileColors.GoldSoft)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = ProfileColors.Burgundy,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = profile.sampraday.orEmpty().ifBlank { "Add Sampradaya" },
                        color = ProfileColors.BurgundyDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

            }
        }
    }
}

@Composable
private fun ProfileMetaText(profile: ProfileDetail) {
    val parts = buildList {
        profile.age?.let { add("$it yrs") }
        profile.occupation?.takeIf { it.isNotBlank() }?.let { add(it) }
        profile.education?.takeIf { it.isNotBlank() }?.let { add(it) }
    }

    Text(
        text = parts.joinToString(" • ").ifBlank { "Complete your profile" },
        color = ProfileColors.TextSecondary,
        fontSize = 10.sp,
        lineHeight = 15.sp,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun ProfileCompletionCard(profile: ProfileDetail) {
    // Completion is calculated locally from meaningful profile fields; no API/model changes.
    val completionItems = listOf(
        !profile.full_name.isNullOrBlank(),
        !profile.profile_photo.isNullOrBlank(),
        !profile.date_of_birth.isNullOrBlank(),
        profile.age != null,
        profile.gender != null,
        profile.marital_status != null,
        profile.height_cm != null,
        profile.weight_kg != null,
        !profile.sampraday.isNullOrBlank(),
        !profile.guru.isNullOrBlank(),
        !profile.caste.isNullOrBlank(),
        !profile.gotra.isNullOrBlank(),
        !profile.education.isNullOrBlank(),
        !profile.occupation.isNullOrBlank(),
        !profile.annual_income.isNullOrBlank(),
        !profile.father_name.isNullOrBlank(),
        !profile.mother_name.isNullOrBlank(),
        profile.country != null,
        profile.state != null,
        profile.city != null,
        profile.family_is_satsangi != null,
        profile.manglik != null,
        !profile.mother_tongue.isNullOrBlank(),
        !profile.whatsapp_number.isNullOrBlank(),
        !profile.about_me.isNullOrBlank()
    )
    val completedCount = completionItems.count { it }
    val completion = (completedCount * 100 / completionItems.size).coerceIn(0, 100)
    val progress = completion / 100f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Profile strength",
                        color = ProfileColors.Burgundy,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "$completedCount of ${completionItems.size} details completed",
                        color = ProfileColors.TextSecondary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(ProfileColors.GoldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$completion%",
                        color = ProfileColors.Burgundy,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
            Spacer(modifier = Modifier.height(13.dp))
            androidx.compose.material3.LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = ProfileColors.Burgundy,
                trackColor = ProfileColors.GoldSoft
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when {
                    completion >= 90 -> "Excellent! Your profile is almost complete."
                    completion >= 60 -> "Good progress. Add a few more details."
                    completion >= 30 -> "Keep going — a complete profile builds trust."
                    else -> "Add your details to help others know you better."
                },
                color = ProfileColors.TextMuted,
                fontSize = 10.sp,
                lineHeight = 15.sp,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

@Composable
private fun QuickActionsCard(
    onPersonalDetails: () -> Unit,
    onPrivacy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickActionItem(
                icon = Icons.Outlined.Person,
                label = "Personal Details",
                onClick = onPersonalDetails,
                modifier = Modifier.weight(1f)
            )
            QuickActionDivider()
            QuickActionItem(
                icon = Icons.Outlined.Lock,
                label = "Privacy & Security",
                onClick = onPrivacy,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 3.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(ProfileColors.BurgundySoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label.replace("\n", " "),
                tint = ProfileColors.Burgundy,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = ProfileColors.TextPrimary,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun QuickActionDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(58.dp)
            .background(ProfileColors.Divider)
    )
}

@Composable
private fun AboutMeCard(about: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "About Me",
                    color = ProfileColors.Burgundy,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = about,
                color = ProfileColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun BasicInformationCard(profile: ProfileDetail) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Basic Information",
                    color = ProfileColors.Burgundy,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val rows = buildList {
                profile.date_of_birth
                    ?.takeIf { it.isNotBlank() }
                    ?.let { add("Date of Birth" to it) }
                profile.age?.let { add("Age" to "$it years") }
                profile.height_cm?.let { add("Height" to "$it cm") }
                profile.weight_kg?.let { add("Weight" to "$it kg") }
                profile.birth_place
                    ?.takeIf { it.isNotBlank() }
                    ?.let { add("Birth Place" to it) }
            }

            if (rows.isEmpty()) {
                Text(
                    text = "Add your basic information to complete your profile.",
                    color = ProfileColors.TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            } else {
                rows.chunked(2).forEachIndexed { index, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { (label, value) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ProfileColors.Background)
                                    .padding(horizontal = 11.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = ProfileColors.TextMuted,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = value,
                                    color = ProfileColors.TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    if (index != rows.chunked(2).lastIndex) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MembershipCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                width = 1.dp,
                color = ProfileColors.Gold.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp)
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileColors.GoldSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Star,
                contentDescription = null,
                tint = ProfileColors.Gold,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Membership",
                    color = ProfileColors.Burgundy,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Explore premium benefits and plans.",
                    color = ProfileColors.TextSecondary,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
            Text(
                text = "View Plans  ›",
                color = ProfileColors.Burgundy,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ProfileMenuCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    titleColor: androidx.compose.ui.graphics.Color = Color(0xFF321923),
    iconTint: androidx.compose.ui.graphics.Color = Color(0xFF850D2D),
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(39.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    if (iconTint == ProfileColors.Gold) ProfileColors.GoldSoft else ProfileColors.BurgundySoft
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = titleColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = ProfileColors.TextMuted,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = ProfileColors.TextMuted,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun ProfileMenuDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 65.dp, end = 14.dp),
        color = ProfileColors.Divider
    )
}

@Composable
private fun ProfileNotFoundState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileColors.Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(CircleShape)
                    .background(ProfileColors.BurgundySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = ProfileColors.Burgundy,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Profile not found",
                color = ProfileColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "We couldn't load your profile information.",
                color = ProfileColors.TextMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

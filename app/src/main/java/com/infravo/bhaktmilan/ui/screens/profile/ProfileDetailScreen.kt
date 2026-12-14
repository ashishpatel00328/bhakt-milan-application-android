package com.infravo.bhaktmilan.ui.screens.profile

import androidx.compose.ui.res.colorResource
import com.infravo.bhaktmilan.R
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.infravo.bhaktmilan.data.remote.cache.LocationCache
import com.infravo.bhaktmilan.data.remote.cache.MastersCache
import com.infravo.bhaktmilan.ui.screens.interactions.SendInterestDialog
import com.infravo.bhaktmilan.ui.screens.premium.PremiumGate
import com.infravo.bhaktmilan.ui.viewmodel.InteractionViewModel
import com.infravo.bhaktmilan.ui.viewmodel.PremiumViewModel
import com.infravo.bhaktmilan.ui.viewmodel.ProfileDetailViewModel
import com.infravo.bhaktmilan.ui.viewmodel.PresenceViewModel
import com.infravo.bhaktmilan.data.remote.response.OnlineStatusResponse
import com.infravo.bhaktmilan.utils.ProfilePhotoUtils
import kotlinx.coroutines.delay
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun ProfileDetailScreen(
    profileCode: String,
    userId: Int = 0,
    viewModel: ProfileDetailViewModel = hiltViewModel(),
    interactionViewModel: InteractionViewModel = hiltViewModel(),
    premiumViewModel: PremiumViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()

    // Use the same shared live-presence stream as HomeScreen.
    val presenceViewModel: PresenceViewModel = hiltViewModel()
    val liveStatuses by presenceViewModel.statuses.collectAsState()
    val detailOwner = remember(profileCode) { "profile-detail-$profileCode" }
    var currentTimeMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            currentTimeMillis = System.currentTimeMillis()
        }
    }

    LaunchedEffect(detailOwner, userId) {
        presenceViewModel.setTrackedUsers(
            owner = detailOwner,
            userIds = if (userId > 0) listOf(userId) else emptyList()
        )
    }

    DisposableEffect(presenceViewModel, detailOwner) {
        onDispose {
            presenceViewModel.setTrackedUsers(owner = detailOwner, userIds = emptyList())
        }
    }

    val interactionState by
    interactionViewModel.uiState.collectAsState()

    val premiumState by
    premiumViewModel.uiState.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current

    var showInterestDialog by remember {
        mutableStateOf(false)
    }

    var interestMessage by remember {
        mutableStateOf("")
    }

    // ==========================================
    // Load Profile
    // ==========================================

    LaunchedEffect(profileCode) {
        viewModel.loadProfile(profileCode)
        // Periodically refresh the profile response as a fallback if the
        // presence WebSocket has not emitted a newer status yet.
        while (true) {
            delay(60_000L)
            viewModel.loadProfile(profileCode)
        }
    }

    // ==========================================
    // Profile Error
    // ==========================================

    LaunchedEffect(uiState.error) {

        uiState.error?.let { message ->

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
            ).show()

            viewModel.clearError()
        }
    }

    // ==========================================
    // Interaction Error
    // ==========================================

    LaunchedEffect(interactionState.error) {

        interactionState.error?.let { message ->

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
            ).show()

            interactionViewModel.clearError()
        }
    }

    // ==========================================
    // Interaction Success
    // ==========================================

    LaunchedEffect(
        interactionState.lastActionSuccess
    ) {

        if (interactionState.lastActionSuccess) {

            interactionState.message?.let { message ->

                Toast.makeText(
                    context,
                    message,
                    Toast.LENGTH_SHORT
                ).show()
            }

            showInterestDialog = false
            interestMessage = ""

            interactionViewModel.clearActionState()
        }
    }

    // ==========================================
    // UI
    // ==========================================

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.bhaktmilan_cream))
    ) {

        when {

            // ==========================================
            // Loading
            // ==========================================

            uiState.isLoading && uiState.profile == null -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = colorResource(R.color.bhaktmilan_burgundy)
                    )
                }
            }

            // ==========================================
            // Profile Loaded
            // ==========================================

            uiState.profile != null -> {

                val profile = uiState.profile!!
                val detailScrollState = rememberScrollState()
                val photoFade = (detailScrollState.value / 650f).coerceIn(0f, 1f)

                Box(modifier = Modifier.fillMaxSize()) {
                    ProfilePhotoBackdrop(profile = profile, fadeProgress = photoFade)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(detailScrollState)
                            .padding(bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Spacer(modifier = Modifier.height(300.dp))

                        ProfileHeroInfoCard(
                            profile = profile,
                            onlineStatus = liveStatuses[userId],
                            currentTimeMillis = currentTimeMillis
                        )

                        // ==========================================
                        // ABOUT
                        // ==========================================

                        if (!profile.about_me.isNullOrBlank()) {

                            DetailSectionCard(
                                title = "About",
                                subtitle = "A little about this person"
                            ) {

                                Text(
                                    text = profile.about_me.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorResource(R.color.bhaktmilan_text_secondary),
                                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                                )
                            }
                        }

                        // ==========================================
                        // QUICK FACTS
                        // ==========================================

                        DetailSectionCard(
                            title = "Quick Facts",
                            subtitle = "At a glance"
                        ) {

                            QuickFactsGrid(
                                items = listOf(
                                    QuickFact(
                                        "Age",
                                        profile.age?.toString() ?: "-"
                                    ),
                                    QuickFact(
                                        "Height",
                                        profile.height_cm?.let {
                                            "$it cm"
                                        } ?: "-"
                                    ),
                                    QuickFact(
                                        "Marital Status",
                                        MastersCache
                                            .getMaritalStatusName(
                                                profile.marital_status
                                            )
                                    ),
                                    QuickFact(
                                        "Gender",
                                        MastersCache
                                            .getGenderName(
                                                profile.gender
                                            )
                                    ),
                                    QuickFact(
                                        "Education",
                                        profile.education ?: "-"
                                    ),
                                    QuickFact(
                                        "Occupation",
                                        profile.occupation ?: "-"
                                    )
                                )
                            )
                        }

                        // ==========================================
                        // PERSONAL INFORMATION
                        // ==========================================

                        DetailSectionCard(
                            title = "Personal Information",
                            subtitle = "Personal and lifestyle details"
                        ) {

                            InfoRow(
                                label = "Date of Birth",
                                value =
                                    profile.date_of_birth ?: "-"
                            )

                            InfoRow(
                                label = "Weight",
                                value =
                                    profile.weight_kg?.let {
                                        "$it kg"
                                    } ?: "-"
                            )

                            InfoRow(
                                label = "Blood Group",
                                value =
                                    MastersCache
                                        .getBloodGroupName(
                                            profile.blood_group
                                        )
                            )

                            InfoRow(
                                label = "Diet Preference",
                                value =
                                    MastersCache
                                        .getDietPreferenceName(
                                            profile.diet_preference
                                        )
                            )

                            InfoRow(
                                label = "Mother Tongue",
                                value =
                                    profile.mother_tongue ?: "-"
                            )

                            InfoRow(
                                label = "Disability",
                                value =
                                    MastersCache
                                        .getDisabilityName(
                                            profile.disability
                                        )
                            )
                        }

                        // ==========================================
                        // RELIGIOUS & COMMUNITY
                        // ==========================================

                        DetailSectionCard(
                            title = "Religious & Community",
                            subtitle = "Spiritual and family background"
                        ) {

                            InfoRow(
                                label = "Sampraday",
                                value =
                                    profile.sampraday ?: "-"
                            )

                            InfoRow(
                                label = "Guru",
                                value =
                                    profile.guru ?: "-"
                            )

                            InfoRow(
                                label = "Caste",
                                value =
                                    profile.caste ?: "-"
                            )

                            InfoRow(
                                label = "Sub Caste",
                                value =
                                    profile.sub_caste ?: "-"
                            )

                            InfoRow(
                                label = "Gotra",
                                value =
                                    profile.gotra ?: "-"
                            )

                            InfoRow(
                                label = "Nakshatra",
                                value =
                                    profile.nakshatra ?: "-"
                            )

                            InfoRow(
                                label = "Zodiac",
                                value =
                                    profile.zodiac ?: "-"
                            )

                            InfoRow(
                                label = "Manglik",
                                value =
                                    when (profile.manglik) {
                                        true -> "Yes"
                                        false -> "No"
                                        null -> "-"
                                    }
                            )
                        }

                        // ==========================================
                        // EDUCATION & CAREER
                        // ==========================================

                        DetailSectionCard(
                            title = "Education & Career",
                            subtitle = "Professional background"
                        ) {

                            InfoRow(
                                label = "Education",
                                value =
                                    profile.education ?: "-"
                            )

                            InfoRow(
                                label = "Occupation",
                                value =
                                    profile.occupation ?: "-"
                            )

                            InfoRow(
                                label = "Annual Income",
                                value =
                                    profile.annual_income ?: "-"
                            )
                        }

                        // ==========================================
                        // FAMILY
                        // ==========================================

                        DetailSectionCard(
                            title = "Family Information",
                            subtitle = "Family background"
                        ) {

                            InfoRow(
                                label = "Father Name",
                                value =
                                    profile.father_name ?: "-"
                            )

                            InfoRow(
                                label = "Father Occupation",
                                value =
                                    profile.father_occupation ?: "-"
                            )

                            InfoRow(
                                label = "Mother Name",
                                value =
                                    profile.mother_name ?: "-"
                            )

                            InfoRow(
                                label = "Married Brothers",
                                value =
                                    profile.married_brothers
                                        ?.toString()
                                        ?: "-"
                            )

                            InfoRow(
                                label = "Unmarried Brothers",
                                value =
                                    profile.unmarried_brothers
                                        ?.toString()
                                        ?: "-"
                            )

                            InfoRow(
                                label = "Married Sisters",
                                value =
                                    profile.married_sisters
                                        ?.toString()
                                        ?: "-"
                            )

                            InfoRow(
                                label = "Unmarried Sisters",
                                value =
                                    profile.unmarried_sisters
                                        ?.toString()
                                        ?: "-"
                            )

                            InfoRow(
                                label = "Family Satsangi",
                                value =
                                    when (
                                        profile.family_is_satsangi
                                    ) {
                                        true -> "Yes"
                                        false -> "No"
                                        null -> "-"
                                    }
                            )
                        }

                        // ==========================================
                        // LOCATION
                        // ==========================================

                        DetailSectionCard(
                            title = "Location",
                            subtitle = "Current and birth location"
                        ) {

                            InfoRow(
                                label = "Country",
                                value =
                                    LocationCache
                                        .getCountryName(
                                            profile.country
                                        )
                            )

                            InfoRow(
                                label = "State",
                                value =
                                    LocationCache.getStateName(
                                        countryId =
                                            profile.country,
                                        stateId =
                                            profile.state
                                    )
                            )

                            InfoRow(
                                label = "City",
                                value =
                                    LocationCache.getCityName(
                                        stateId =
                                            profile.state,
                                        cityId =
                                            profile.city
                                    )
                            )

                            InfoRow(
                                label = "Birth Place",
                                value =
                                    profile.birth_place ?: "-"
                            )
                        }

                        // ==========================================
                        // CONTACT
                        // ==========================================

                        DetailSectionCard(
                            title = "Contact",
                            subtitle = "Contact information"
                        ) {

                            InfoRow(
                                label = "WhatsApp",
                                value =
                                    profile.whatsapp_number ?: "-"
                            )

                            InfoRow(
                                label = "Profile Managed By",
                                value =
                                    MastersCache
                                        .getProfileManagedByName(
                                            profile.profile_managed_by
                                        )
                            )
                        }

                        // ==========================================
                        // SEND INTEREST
                        // ==========================================

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        // ==========================================
                        // FOOTER
                        // ==========================================

                        Text(
                            text =
                                "Bhakt Milan • Devotion meets destiny",
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                            style =
                                MaterialTheme.typography.labelSmall,
                            color = colorResource(R.color.bhaktmilan_text_muted)
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(colorResource(R.color.bhaktmilan_surface))
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        PremiumGate(

                            subscription =
                                premiumState.subscription,

                            plans =
                                premiumState.plans,

                            selectedPlanId =
                                premiumState.selectedPlanId,

                            isSubmitting =
                                premiumState.isSubscribing,

                            subscribeSuccess =
                                premiumState.subscribeSuccess,

                            // Subscribe Response Code
                            subscribeResponseCode =
                                premiumState.subscribeResponseCode,

                            // Fresh Premium Check
                            onCheckPremium = {

                                premiumViewModel
                                    .getLatestSubscription()
                            },

                            // Premium Plan
                            onPlanSelected = { planId ->

                                premiumViewModel
                                    .selectPlan(planId)
                            },

                            // Premium Request
                            onPremiumRequest = {

                                premiumViewModel
                                    .subscribe()
                            },

                            onClearSubscribeSuccess = {

                                premiumViewModel
                                    .clearSubscribeSuccess()
                            },

                            // Protected Action
                            onProtectedAction = {

                                showInterestDialog = true
                            },

                            // Send Interest Button
                            content = { onClick ->

                                Button(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                    enabled =
                                        !interactionState
                                            .isActionLoading,
                                    shape =
                                        RoundedCornerShape(28.dp),
                                    colors =
                                        ButtonDefaults.buttonColors(
                                            containerColor =
                                                colorResource(R.color.bhaktmilan_burgundy),
                                            contentColor =
                                                colorResource(R.color.bhaktmilan_surface),
                                            disabledContainerColor =
                                                colorResource(R.color.bhaktmilan_burgundy)
                                                    .copy(
                                                        alpha = 0.45f
                                                    )
                                        ),
                                    onClick = onClick
                                ) {

                                    if (
                                        interactionState
                                            .isActionLoading
                                    ) {

                                        CircularProgressIndicator(
                                            modifier =
                                                Modifier.size(
                                                    21.dp
                                                ),
                                            color =
                                                colorResource(R.color.bhaktmilan_surface),
                                            strokeWidth = 2.dp
                                        )

                                    } else {

                                        Text(
                                            text = "➤   Send Interest",
                                            fontWeight =
                                                FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        )


                    }
                }

                // ==========================================
                // SEND INTEREST DIALOG
                // ==========================================

                if (showInterestDialog) {

                    SendInterestDialog(

                        message = interestMessage,

                        isLoading =
                            interactionState
                                .isActionLoading,

                        error =
                            interactionState.error,

                        onMessageChange = { message ->

                            interestMessage = message
                        },

                        onSend = {

                            profile.id?.let { profileId ->

                                interactionViewModel
                                    .sendInterest(
                                        receiverProfileId =
                                            profileId,
                                        message =
                                            interestMessage
                                                .trim()
                                    )
                            }
                        },

                        onDismiss = {

                            if (
                                !interactionState
                                    .isActionLoading
                            ) {

                                showInterestDialog = false

                                interestMessage = ""

                                interactionViewModel
                                    .clearError()
                            }
                        }
                    )
                }
            }

            // ==========================================
            // PROFILE NOT FOUND
            // ==========================================

            else -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Card(
                        modifier =
                            Modifier.padding(24.dp),
                        shape =
                            RoundedCornerShape(20.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    colorResource(R.color.bhaktmilan_surface)
                            ),
                        border =
                            BorderStroke(
                                1.dp,
                                colorResource(R.color.bhaktmilan_divider_soft)
                            )
                    ) {

                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = "Profile not found",
                                style =
                                    MaterialTheme.typography
                                        .titleMedium,
                                color = colorResource(R.color.bhaktmilan_text),
                                fontWeight =
                                    FontWeight.SemiBold
                            )

                            Text(
                                text =
                                    "This profile may no longer be available.",
                                style =
                                    MaterialTheme.typography
                                        .bodySmall,
                                color = colorResource(R.color.bhaktmilan_text_secondary)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// PROFILE PHOTO BACKDROP
// ==========================================

@Composable
private fun ProfilePhotoBackdrop(
    profile: com.infravo.bhaktmilan.data.remote.response.ProfileDetail,
    fadeProgress: Float
) {
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val visibleAlpha = (1f - fadeProgress).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(390.dp)
            .graphicsLayer { alpha = visibleAlpha }
            .background(colorResource(R.color.bhaktmilan_cream))
    ) {
        AsyncImage(
            model = ProfilePhotoUtils.resolveUrl(profile.profile_photo),
            contentDescription = profile.full_name ?: "Profile photo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, colorResource(R.color.bhaktmilan_text))))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 20.dp, top = 28.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.bhaktmilan_burgundy_dark))
                .clickable { backDispatcher?.onBackPressed() },
            contentAlignment = Alignment.Center
        ) {
            Text("‹", color = colorResource(R.color.bhaktmilan_text_on_primary), style = MaterialTheme.typography.headlineLarge)
        }
    }
}

// ==========================================
// PROFILE HERO INFO SHEET
// ==========================================

@Composable
private fun ProfileHeroInfoCard(
    profile: com.infravo.bhaktmilan.data.remote.response.ProfileDetail,
    onlineStatus: OnlineStatusResponse?,
    currentTimeMillis: Long
) {
    val isOnline = onlineStatus?.isOnline ?: profile.is_online
    val lastSeen = onlineStatus?.lastSeen ?: profile.last_seen
    val minutesAgo = onlineStatus?.minutesAgo ?: profile.minutes_ago
    val relativeLastSeen = formatProfileLastSeen(lastSeen, currentTimeMillis)
        ?: minutesAgo?.let { minutes ->
            when {
                minutes <= 0 -> "Just now"
                minutes == 1 -> "1 min ago"
                minutes < 60 -> "$minutes min ago"
                minutes < 1_440 -> {
                    val hours = minutes / 60
                    if (hours == 1) "1 hour ago" else "$hours hours ago"
                }
                else -> {
                    val days = minutes / 1_440
                    if (days == 1) "1 day ago" else "$days days ago"
                }
            }
        }

    val location = LocationCache.getCityName(stateId = profile.state, cityId = profile.city)
    val stateName = LocationCache.getStateName(countryId = profile.country, stateId = profile.state)
    val locationText = listOf(location, stateName).filter { it.isNotBlank() }.distinct().joinToString(", ")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
            .background(colorResource(R.color.bhaktmilan_surface))
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = profile.full_name ?: "Bhakt Milan Member",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colorResource(R.color.bhaktmilan_text)
            )
            if (isOnline == true) {
                Row(
                    modifier = Modifier.clip(CircleShape).background(colorResource(R.color.bhaktmilan_success_green_light))
                        .padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(colorResource(R.color.bhaktmilan_success_green)))
                    Text("Online", color = colorResource(R.color.bhaktmilan_success_green), fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        val ageLocation = buildList {
            profile.age?.let { add("$it yrs") }
            if (locationText.isNotBlank()) add(locationText)
        }.joinToString(" · ")
        if (ageLocation.isNotBlank()) {
            Text("⌖  $ageLocation", style = MaterialTheme.typography.bodyLarge, color = colorResource(R.color.bhaktmilan_text_secondary))
        }

        // Last-seen is displayed here for any offline duration, not only the first 20 minutes.
        if (isOnline != true && !relativeLastSeen.isNullOrBlank()) {
            Spacer(Modifier.height(7.dp))
            Text("Last active · $relativeLastSeen", style = MaterialTheme.typography.bodyMedium, color = colorResource(R.color.bhaktmilan_text_secondary))
        }

        if (!profile.sampraday.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.clip(CircleShape).background(colorResource(R.color.bhaktmilan_cream)).padding(horizontal = 16.dp, vertical = 9.dp)) {
                Text(profile.sampraday.orEmpty(), color = colorResource(R.color.bhaktmilan_burgundy), fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge)
            }
        }
        if (!profile.status.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(profile.status.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = colorResource(R.color.bhaktmilan_text_secondary))
        }
    }
}

// ==========================================
// HERO BADGE
// ==========================================

@Composable
private fun HeroBadge(
    text: String,
    isGold: Boolean
) {

    Box(
        modifier = Modifier
            .clip(
                RoundedCornerShape(50.dp)
            )
            .background(
                if (isGold) {
                    colorResource(R.color.bhaktmilan_gold_soft)
                } else {
                    colorResource(R.color.bhaktmilan_cream)
                }
            )
            .padding(
                horizontal = 12.dp,
                vertical = 7.dp
            )
    ) {

        Text(
            text = text,
            style =
                MaterialTheme.typography.labelSmall,
            color = if (isGold) {
                colorResource(R.color.bhaktmilan_gold)
            } else {
                colorResource(R.color.bhaktmilan_burgundy)
            },
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ==========================================
// SECTION CARD
// ==========================================

@Composable
private fun DetailSectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.bhaktmilan_surface)
        ),
        border = BorderStroke(
            1.dp,
            colorResource(R.color.bhaktmilan_divider_soft)
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                color = colorResource(R.color.bhaktmilan_text)
            )

            Text(
                text = subtitle,
                style =
                    MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.bhaktmilan_text_secondary)
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            HorizontalDivider(
                color = colorResource(R.color.bhaktmilan_divider_soft)
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            content()
        }
    }
}

// ==========================================
// QUICK FACT
// ==========================================

private data class QuickFact(
    val label: String,
    val value: String
)

// ==========================================
// QUICK FACTS GRID
// ==========================================

@Composable
private fun QuickFactsGrid(
    items: List<QuickFact>
) {

    Column(
        verticalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        items.chunked(2).forEach { rowItems ->

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                rowItems.forEach { item ->

                    QuickFactCard(
                        item = item,
                        modifier =
                            Modifier.weight(1f)
                    )
                }

                if (rowItems.size == 1) {

                    Spacer(
                        modifier =
                            Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// ==========================================
// QUICK FACT CARD
// ==========================================

@Composable
private fun QuickFactCard(
    item: QuickFact,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.bhaktmilan_cream)
        ),
        border = BorderStroke(
            1.dp,
            colorResource(R.color.bhaktmilan_divider_soft)
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = item.label,
                style =
                    MaterialTheme.typography.labelSmall,
                color = colorResource(R.color.bhaktmilan_text_muted)
            )

            Text(
                text = item.value.ifBlank {
                    "-"
                },
                style =
                    MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.bhaktmilan_text),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ==========================================
// INFO ROW
// ==========================================

@Composable
private fun InfoRow(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 8.dp
                ),
            horizontalArrangement =
                Arrangement.SpaceBetween,
            verticalAlignment =
                Alignment.Top
        ) {

            Text(
                text = label,
                modifier =
                    Modifier.weight(
                        0.42f
                    ),
                style =
                    MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.bhaktmilan_text_secondary)
            )

            Text(
                text = value.ifBlank {
                    "-"
                },
                modifier =
                    Modifier.weight(
                        0.58f
                    ),
                style =
                    MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                color = colorResource(R.color.bhaktmilan_text)
            )
        }

        HorizontalDivider(
            color = colorResource(R.color.bhaktmilan_divider_soft)
        )
    }
}

/** Formats an ISO-8601 timestamp as a relative last-seen label. */
private fun formatProfileLastSeen(lastSeen: String?, nowMillis: Long): String? {
    if (lastSeen.isNullOrBlank()) return null
    val normalized = lastSeen.trim().replace(
        Regex("""\.(\d{3})\d+(?=[Zz]|[+-]\d{2}:?\d{2}$)"""),
        ".$1"
    )
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSX",
        "yyyy-MM-dd'T'HH:mm:ssX"
    )
    var parsed: Date? = null
    for (pattern in patterns) {
        try {
            val formatter = SimpleDateFormat(pattern, Locale.US).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val position = ParsePosition(0)
            val candidate = formatter.parse(normalized, position)
            if (candidate != null && position.index == normalized.length) {
                parsed = candidate
                break
            }
        } catch (_: IllegalArgumentException) {
            // Try the next supported ISO-8601 pattern.
        }
    }
    val timestamp = parsed?.time ?: return null
    val minutes = ((nowMillis - timestamp).coerceAtLeast(0L)) / 60_000L
    return when {
        minutes == 0L -> "Just now"
        minutes < 60L -> "$minutes min ago"
        minutes < 1_440L -> {
            val hours = minutes / 60L
            if (hours == 1L) "1 hour ago" else "$hours hours ago"
        }
        else -> {
            val days = minutes / 1_440L
            if (days == 1L) "1 day ago" else "$days days ago"
        }
    }
}

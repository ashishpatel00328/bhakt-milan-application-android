package com.infravo.bhaktmilan.ui.screens.premium

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.ContactPage
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.infravo.bhaktmilan.R
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.material.icons.outlined.Star
import com.infravo.bhaktmilan.ui.viewmodel.PremiumViewModel
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PremiumScreen(
    viewModel: PremiumViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var showPaymentDialog by remember {
        mutableStateOf(false)
    }

    // =========================================================
    // SUBSCRIBE SUCCESS
    // =========================================================

    LaunchedEffect(
        uiState.subscribeSuccess
    ) {
        if (uiState.subscribeSuccess) {
            showPaymentDialog = false
            viewModel.clearSubscribeSuccess()
        }
    }

    // =========================================================
    // SUBSCRIBE RESPONSE
    // =========================================================
    // Keep the response dialog state-driven. Do not mutate
    // showPaymentDialog from inside the composition/render block.
    LaunchedEffect(
        uiState.subscribeResponseCode,
        uiState.subscribeResponseMessage
    ) {
        if (
            uiState.subscribeResponseCode != null ||
            !uiState.subscribeResponseMessage.isNullOrBlank()
        ) {
            showPaymentDialog = false
        }
    }

    // =========================================================
    // SCREEN
    // =========================================================

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.bhaktmilan_surface))
    ) {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 28.dp
            ),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // =====================================================
            // HEADER
            // =====================================================

            item {
                PremiumHeader()
            }

            // =====================================================
            // PREMIUM HERO
            // =====================================================

            item {
                PremiumHeroCard()
            }

            // =====================================================
            // ERROR
            // =====================================================

            uiState.error?.let { message ->

                item {
                    ErrorCard(
                        message = message
                    )
                }
            }

            // =====================================================
            // LOADING
            // =====================================================

            if (uiState.isLoading) {

                item {
                    LoadingCard()
                }
            }

            // =====================================================
            // CURRENT SUBSCRIPTION
            // =====================================================

            uiState.subscription?.let { subscription ->

                item {
                    SubscriptionStatusCard(
                        isPremium = subscription.is_premium,
                        status = subscription.status,
                        plan = subscription.plan,
                        daysLeft = subscription.days_left,
                        startsAt = subscription.starts_at,
                        expiresAt = subscription.expires_at
                    )
                }
            }

            // =====================================================
            // BENEFITS
            // =====================================================

            item {
                PremiumBenefitsCard()
            }

            // =====================================================
            // AVAILABLE PLANS
            // =====================================================

            item {
                PlansHeader()
            }

            // =====================================================
            // PLANS
            // =====================================================

            items(
                items = uiState.plans,
                key = { plan ->
                    plan.id
                }
            ) { plan ->

                val isPremium =
                    uiState.subscription?.is_premium == true

                val isPending =
                    uiState.subscription?.status.equals(
                        "PENDING",
                        ignoreCase = true
                    )

                PremiumPlanCard(
                    name = plan.name,
                    price = plan.price,
                    durationDays = plan.duration_days,
                    selected =
                        uiState.selectedPlanId == plan.id,
                    isPremium = isPremium,
                    isPending = isPending,
                    isSubmitting = uiState.isSubscribing,
                    onClick = {
                        // Keep the plan card selectable for active users too.
                        // The ViewModel and backend response determine the next step.
                        viewModel.selectPlan(plan.id)
                        showPaymentDialog = true
                    }
                )
            }

            // =====================================================
            // TRUST FOOTER
            // =====================================================

            item {
                PremiumTrustFooter()
            }
        }

        // =========================================================
        // REQUEST / RESPONSE DIALOGS
        // =========================================================
        // Only one dialog is rendered at a time. A backend response
        // always takes priority over the payment dialog.

        when {
            uiState.subscribeResponseCode == 409 -> {

                PremiumPendingDialog(
                    onDismiss = {
                        viewModel.clearSubscribeResponse()
                    }
                )
            }

            uiState.subscribeResponseCode != null &&
                    !uiState.subscribeResponseMessage.isNullOrBlank() -> {

                PremiumSubscribeResponseDialog(
                    message = uiState.subscribeResponseMessage,
                    isConflict = false,
                    onDismiss = {
                        viewModel.clearSubscribeResponse()
                    }
                )
            }

            showPaymentDialog -> {
                PremiumPaymentDialog(
                    plans = uiState.plans,
                    selectedPlanId = uiState.selectedPlanId,
                    isSubmitting = uiState.isSubscribing,
                    onPlanSelected = { planId ->
                        viewModel.selectPlan(planId)
                    },
                    onPremiumRequest = {
                        viewModel.subscribe()
                    },
                    onDismiss = {
                        if (!uiState.isSubscribing) {
                            showPaymentDialog = false
                        }
                    }
                )
            }
        }
    }
}

// =================================================================
// SUBSCRIBE RESPONSE DIALOG
// =================================================================

@Composable
private fun PremiumSubscribeResponseDialog(
    message: String?,
    isConflict: Boolean,
    onDismiss: () -> Unit
) {
    if (message.isNullOrBlank()) {
        return
    }

    val containerColor =
        if (isConflict) {
            colorResource(R.color.bhaktmilan_cream)
        } else {
            colorResource(R.color.bhaktmilan_success_green_light)
        }

    val iconTint =
        if (isConflict) {
            colorResource(R.color.bhaktmilan_burgundy)
        } else {
            colorResource(R.color.bhaktmilan_success_green)
        }

    val title =
        if (isConflict) {
            "Request Already Exists"
        } else {
            "Request Submitted"
        }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor =
                    colorResource(R.color.bhaktmilan_surface)
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 22.dp,
                        vertical = 24.dp
                    ),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                // =====================================================
                // ICON
                // =====================================================

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(
                            RoundedCornerShape(18.dp)
                        )
                        .background(
                            containerColor
                        ),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            if (isConflict) {
                                Icons.Outlined.Lock
                            } else {
                                Icons.Outlined.CheckCircle
                            },
                        contentDescription = null,
                        tint = iconTint,
                        modifier =
                            Modifier.size(28.dp)
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(14.dp)
                )

                // =====================================================
                // TITLE
                // =====================================================

                Text(
                    text = title,
                    color = colorResource(R.color.bhaktmilan_text),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                // =====================================================
                // API MESSAGE
                // =====================================================

                Text(
                    text = message,
                    color = colorResource(R.color.bhaktmilan_text_secondary),
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                Text(
                    text =
                        if (isConflict) {
                            "Your premium request is already awaiting approval."
                        } else {
                            "Your premium request has been created successfully."
                        },
                    color = colorResource(R.color.bhaktmilan_text_muted),
                    fontSize = 10.sp,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.bhaktmilan_burgundy),
                        contentColor = colorResource(R.color.bhaktmilan_surface)
                    )
                ) {
                    Text(
                        text = "OK",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// =================================================================
// HEADER
// =================================================================

@Composable
private fun PremiumHeader() {
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current
        ?.onBackPressedDispatcher

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { backDispatcher?.onBackPressed() },
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Go back",
                tint = colorResource(R.color.bhaktmilan_text),
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Premium Membership",
                color = colorResource(R.color.bhaktmilan_text),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = "Choose the plan that works for you",
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =================================================================
// DATE FORMAT
// =================================================================

private fun formatPremiumDate(
    value: String?
): String {

    if (value.isNullOrBlank()) {
        return "—"
    }

    return try {

        val dateTime =
            OffsetDateTime.parse(value)

        dateTime
            .toLocalDate()
            .format(
                DateTimeFormatter.ofPattern(
                    "dd MMM yyyy",
                    Locale.getDefault()
                )
            )

    } catch (e: Exception) {
        value
    }
}

// =================================================================
// PREMIUM HERO
// =================================================================

@Composable
private fun PremiumHeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_burgundy_dark)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Make every connection count.",
                    color = colorResource(R.color.bhaktmilan_surface),
                    fontSize = 24.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    text = "More ways to connect. More control over your journey.",
                    color = colorResource(R.color.bhaktmilan_surface).copy(alpha = 0.86f),
                    fontSize = 11.sp,
                    lineHeight = 17.sp
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colorResource(R.color.bhaktmilan_surface).copy(alpha = 0.14f))
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Verified,
                        contentDescription = null,
                        tint = colorResource(R.color.bhaktmilan_surface),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "A more confident way to find your match",
                        color = colorResource(R.color.bhaktmilan_surface),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(colorResource(R.color.bhaktmilan_surface).copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.WorkspacePremium,
                    contentDescription = null,
                    tint = colorResource(R.color.bhaktmilan_surface),
                    modifier = Modifier.size(35.dp)
                )
            }
        }
    }
}

// =================================================================
// MINI BADGE
// =================================================================

@Composable
private fun PremiumMiniBadge(
    icon: ImageVector,
    text: String
) {

    Row(
        modifier = Modifier
            .clip(
                RoundedCornerShape(10.dp)
            )
            .background(
                colorResource(R.color.bhaktmilan_surface).copy(
                    alpha = 0.72f
                )
            )
            .padding(
                horizontal = 9.dp,
                vertical = 6.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colorResource(R.color.bhaktmilan_burgundy),
            modifier =
                Modifier.size(14.dp)
        )

        Spacer(
            modifier =
                Modifier.width(4.dp)
        )

        Text(
            text = text,
            color = colorResource(R.color.bhaktmilan_burgundy_dark),
            fontSize = 9.sp,
            fontWeight =
                FontWeight.SemiBold
        )
    }
}

// =================================================================
// ERROR CARD
// =================================================================

@Composable
private fun ErrorCard(
    message: String
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(16.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    colorResource(R.color.bhaktmilan_cream)
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
    ) {

        Text(
            text = message,
            color = colorResource(R.color.bhaktmilan_burgundy_dark),
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier =
                Modifier.padding(14.dp)
        )
    }
}

// =================================================================
// LOADING CARD
// =================================================================

@Composable
private fun LoadingCard() {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(18.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    colorResource(R.color.bhaktmilan_surface)
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),

            contentAlignment =
                Alignment.Center
        ) {

            CircularProgressIndicator(
                color = colorResource(R.color.bhaktmilan_burgundy),
                modifier =
                    Modifier.size(28.dp)
            )
        }
    }
}

// =================================================================
// SUBSCRIPTION STATUS
// =================================================================

@Composable
private fun SubscriptionStatusCard(
    isPremium: Boolean,
    status: String?,
    plan: String?,
    daysLeft: Int,
    startsAt: String?,
    expiresAt: String?
) {

    val isPending =
        status.equals(
            "PENDING",
            ignoreCase = true
        )

    val containerColor = colorResource(R.color.bhaktmilan_surface)

    val iconTint =
        when {

            isPremium ->
                colorResource(R.color.bhaktmilan_burgundy)

            isPending ->
                colorResource(R.color.bhaktmilan_burgundy)

            else ->
                colorResource(R.color.bhaktmilan_text_secondary)
        }

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colorResource(R.color.bhaktmilan_border))
    ) {

        Column(
            modifier =
                Modifier.padding(18.dp)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(
                            RoundedCornerShape(12.dp)
                        )
                        .background(
                            colorResource(R.color.bhaktmilan_cream)
                        ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            when {

                                isPremium ->
                                    Icons.Outlined.Verified

                                isPending ->
                                    Icons.Outlined.Lock

                                else ->
                                    Icons.Outlined.Star
                            },

                        contentDescription =
                            null,

                        tint = iconTint,

                        modifier =
                            Modifier.size(21.dp)
                    )
                }

                Spacer(
                    modifier =
                        Modifier.width(11.dp)
                )

                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text =
                            when {

                                isPremium ->
                                    "Premium Active"

                                isPending ->
                                    "Premium Request Pending"

                                else ->
                                    "Premium Not Active"
                            },

                        color =
                            colorResource(R.color.bhaktmilan_text),

                        fontSize = 15.sp,

                        fontWeight =
                            FontWeight.SemiBold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(3.dp)
                    )

                    Text(
                        text =
                            when {

                                isPremium ->
                                    "Your premium membership is active."

                                isPending ->
                                    "Your request is waiting for admin approval."

                                else ->
                                    "Choose a plan to unlock premium benefits."
                            },

                        color =
                            colorResource(R.color.bhaktmilan_text_secondary),

                        fontSize = 10.sp,

                        lineHeight =
                            16.sp
                    )
                }
            }

            // =====================================================
            // ACTIVE SUBSCRIPTION DETAILS
            // =====================================================

            if (isPremium) {

                Spacer(
                    modifier =
                        Modifier.height(16.dp)
                )

                androidx.compose.material3.HorizontalDivider(
                    color =
                        colorResource(R.color.bhaktmilan_divider_soft)
                )

                Spacer(
                    modifier =
                        Modifier.height(14.dp)
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    SubscriptionStat(
                        title = "Plan",
                        value =
                            plan ?: "Premium",
                        modifier =
                            Modifier.weight(1f)
                    )

                    SubscriptionStat(
                        title = "Days Left",
                        value =
                            daysLeft.toString(),
                        modifier =
                            Modifier.weight(1f)
                    )
                }

                if (
                    !startsAt.isNullOrBlank() ||
                    !expiresAt.isNullOrBlank()
                ) {

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        if (
                            !startsAt.isNullOrBlank()
                        ) {

                            SubscriptionStat(
                                title = "Started",
                                value =
                                    formatPremiumDate(
                                        startsAt
                                    ),
                                modifier =
                                    Modifier.weight(1f)
                            )
                        }

                        if (
                            !expiresAt.isNullOrBlank()
                        ) {

                            SubscriptionStat(
                                title = "Expires",
                                value =
                                    formatPremiumDate(
                                        expiresAt
                                    ),
                                modifier =
                                    Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // =====================================================
            // PENDING MESSAGE
            // =====================================================

            if (isPending) {

                Spacer(
                    modifier =
                        Modifier.height(13.dp)
                )

                Text(
                    text =
                        "Please do not submit another premium request while this one is pending.",

                    color =
                        colorResource(R.color.bhaktmilan_burgundy_dark),

                    fontSize = 10.sp,

                    lineHeight =
                        16.sp
                )
            }
        }
    }
}

// =================================================================
// SUBSCRIPTION STAT
// =================================================================

@Composable
private fun SubscriptionStat(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .clip(
                RoundedCornerShape(12.dp)
            )
            .background(
                colorResource(R.color.bhaktmilan_cream)
            )
            .padding(
                horizontal = 11.dp,
                vertical = 9.dp
            )
    ) {

        Text(
            text = title,
            color = colorResource(R.color.bhaktmilan_text_muted),
            fontSize = 9.sp
        )

        Spacer(
            modifier =
                Modifier.height(3.dp)
        )

        Text(
            text = value,
            color = colorResource(R.color.bhaktmilan_text),
            fontSize = 11.sp,
            fontWeight =
                FontWeight.SemiBold,
            maxLines = 2,
            overflow =
                TextOverflow.Ellipsis
        )
    }
}

// =================================================================
// BENEFITS
// =================================================================

@Composable
private fun PremiumBenefitsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.bhaktmilan_surface)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colorResource(R.color.bhaktmilan_border))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "A better way to connect",
                color = colorResource(R.color.bhaktmilan_text),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Thoughtful features designed around your search.",
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 10.sp
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PremiumBenefitTile(Icons.Outlined.ContactPage, "Contact", "Details")
                PremiumBenefitTile(Icons.Outlined.Send, "Send More", "Interests")
                PremiumBenefitTile(Icons.Outlined.Visibility, "Shortlist", "Insights")
                PremiumBenefitTile(Icons.Outlined.RocketLaunch, "Profile", "Visibility")
            }
        }
    }
}

@Composable
private fun PremiumBenefitTile(
    icon: ImageVector,
    lineOne: String,
    lineTwo: String
) {
    Column(
        modifier = Modifier.width(66.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(colorResource(R.color.bhaktmilan_cream)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "$lineOne $lineTwo",
                tint = colorResource(R.color.bhaktmilan_burgundy),
                modifier = Modifier.size(23.dp)
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = lineOne,
            color = colorResource(R.color.bhaktmilan_text),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Text(
            text = lineTwo,
            color = colorResource(R.color.bhaktmilan_text),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

// =================================================================
// BENEFIT ROW
// =================================================================

@Composable
private fun PremiumBenefitRow(
    icon: ImageVector,
    title: String,
    description: String
) {

    Row(
        modifier =
            Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.Top
    ) {

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(
                    RoundedCornerShape(11.dp)
                )
                .background(
                    colorResource(R.color.bhaktmilan_cream)
                ),

            contentAlignment =
                Alignment.Center
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colorResource(R.color.bhaktmilan_burgundy),
                modifier =
                    Modifier.size(19.dp)
            )
        }

        Spacer(
            modifier =
                Modifier.width(11.dp)
        )

        Column(
            modifier =
                Modifier.weight(1f)
        ) {

            Text(
                text = title,
                color = colorResource(R.color.bhaktmilan_text),
                fontSize = 13.sp,
                fontWeight =
                    FontWeight.SemiBold
            )

            Spacer(
                modifier =
                    Modifier.height(3.dp)
            )

            Text(
                text = description,
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 10.sp,
                lineHeight =
                    16.sp
            )
        }
    }
}

// =================================================================
// BENEFIT DIVIDER
// =================================================================

@Composable
private fun PremiumBenefitDivider() {

    Spacer(
        modifier =
            Modifier.height(12.dp)
    )

    androidx.compose.material3.HorizontalDivider(
        color =
            colorResource(R.color.bhaktmilan_divider_soft)
    )

    Spacer(
        modifier =
            Modifier.height(12.dp)
    )
}

// =================================================================
// PLANS HEADER
// =================================================================

@Composable
private fun PlansHeader() {

    Column(
        modifier =
            Modifier.padding(
                horizontal = 2.dp
            )
    ) {

        Text(
            text =
                "Choose your plan",

            color =
                colorResource(R.color.bhaktmilan_text),

            fontSize =
                18.sp,

            fontWeight =
                FontWeight.SemiBold
        )

        Spacer(
            modifier =
                Modifier.height(3.dp)
        )

        Text(
            text =
                "Select the membership that suits your journey.",

            color =
                colorResource(R.color.bhaktmilan_text_muted),

            fontSize =
                10.sp
        )
    }
}

// =================================================================
// PLAN CARD
// =================================================================

@Composable
private fun PremiumPlanCard(
    name: String,
    price: Any,
    durationDays: Int,
    selected: Boolean,
    isPremium: Boolean,
    isPending: Boolean,
    isSubmitting: Boolean,
    onClick: () -> Unit
) {
    val cardColor = if (selected) colorResource(R.color.bhaktmilan_cream) else colorResource(R.color.bhaktmilan_surface)
    val outlineColor = when {
        selected -> colorResource(R.color.bhaktmilan_burgundy)
        isPending -> colorResource(R.color.bhaktmilan_burgundy)
        else -> colorResource(R.color.bhaktmilan_border)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = outlineColor,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(
                enabled = !isSubmitting,
                onClick = onClick
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colorResource(R.color.bhaktmilan_cream)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (name.trim().lowercase(Locale.ROOT)) {
                            "platinum plan", "platinum" -> Icons.Outlined.Diamond
                            else -> Icons.Outlined.WorkspacePremium
                        },
                        contentDescription = null,
                        tint = colorResource(R.color.bhaktmilan_burgundy),
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(13.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        color = colorResource(R.color.bhaktmilan_text),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$durationDays days membership",
                        color = colorResource(R.color.bhaktmilan_text_secondary),
                        fontSize = 11.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹$price",
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Plan price",
                        color = colorResource(R.color.bhaktmilan_text_muted),
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            androidx.compose.material3.HorizontalDivider(color = colorResource(R.color.bhaktmilan_divider_soft))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when {
                        isSubmitting -> Icons.Outlined.Lock
                        selected -> Icons.Outlined.CheckCircle
                        isPremium -> Icons.Outlined.Verified
                        isPending -> Icons.Outlined.Lock
                        else -> Icons.Outlined.AutoAwesome
                    },
                    contentDescription = null,
                    tint = when {
                        selected -> colorResource(R.color.bhaktmilan_burgundy)
                        isPending -> colorResource(R.color.bhaktmilan_burgundy)
                        else -> colorResource(R.color.bhaktmilan_burgundy)
                    },
                    modifier = Modifier.size(17.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = when {
                        isSubmitting -> "Please wait..."
                        selected -> "Selected — continue to payment request"
                        isPremium -> "Choose this plan to submit a request"
                        isPending -> "Choose to check request status"
                        else -> "Choose this plan"
                    },
                    color = colorResource(R.color.bhaktmilan_text),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "›",
                    color = colorResource(R.color.bhaktmilan_burgundy),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light
                )
            }
        }
    }
}

// =================================================================
// TRUST FOOTER
// =================================================================

@Composable
private fun PremiumTrustFooter() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 10.dp,
                vertical = 8.dp
            ),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    colorResource(R.color.bhaktmilan_cream)
                ),

            contentAlignment =
                Alignment.Center
        ) {

            Icon(
                imageVector =
                    Icons.Outlined.Security,

                contentDescription =
                    null,

                tint =
                    colorResource(R.color.bhaktmilan_burgundy),

                modifier =
                    Modifier.size(20.dp)
            )
        }

        Spacer(
            modifier =
                Modifier.height(9.dp)
        )

        Text(
            text =
                "A meaningful connection starts with trust.",

            color =
                colorResource(R.color.bhaktmilan_burgundy_dark),

            fontSize =
                12.sp,

            fontWeight =
                FontWeight.SemiBold,

            fontFamily =
                FontFamily.Serif,

            textAlign =
                TextAlign.Center
        )

        Spacer(
            modifier =
                Modifier.height(4.dp)
        )

        Text(
            text =
                "Premium membership • Bhakt Milan",

            color =
                colorResource(R.color.bhaktmilan_text_muted),

            fontSize =
                9.sp,

            textAlign =
                TextAlign.Center
        )
    }
}



package com.infravo.bhaktmilan.ui.screens.requests

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.infravo.bhaktmilan.R
import com.infravo.bhaktmilan.data.remote.response.Interest
import com.infravo.bhaktmilan.ui.screens.premium.PremiumGate
import com.infravo.bhaktmilan.ui.viewmodel.InteractionViewModel
import com.infravo.bhaktmilan.ui.viewmodel.PremiumViewModel
import com.infravo.bhaktmilan.utils.ProfilePhotoUtils
import androidx.compose.ui.res.colorResource
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.TextButton

private val PendingBg = Color(0xFFFFF0D9)
private val PendingFg = Color(0xFF94631D)
private val AcceptedBg = Color(0xFFE8F3E9)
private val AcceptedFg = Color(0xFF39764B)
private val DeclinedBg = Color(0xFFFBE8E8)
private val DeclinedFg = Color(0xFFA33C43)

private enum class RequestTab { RECEIVED, SENT }

@Composable
fun RequestsScreen(
    onProfileClick: (String) -> Unit = {},
    interactionViewModel: InteractionViewModel = hiltViewModel(),
    premiumViewModel: PremiumViewModel = hiltViewModel()
) {
    val interactionState by interactionViewModel.uiState.collectAsState()
    val premiumState by premiumViewModel.uiState.collectAsState()
    var selectedTab by remember { mutableStateOf(RequestTab.RECEIVED) }

    LaunchedEffect(Unit) {
        interactionViewModel.loadInteractions()
    }

    val requests = when (selectedTab) {
        RequestTab.RECEIVED -> interactionState.receivedInterests
        RequestTab.SENT -> interactionState.sentInterests
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.bhaktmilan_cream))
    ) {
        RequestsHeader()

        RequestTabs(
            selectedTab = selectedTab,
            receivedCount = interactionState.receivedInterests.size,
            sentCount = interactionState.sentInterests.size,
            onTabSelected = { selectedTab = it }
        )

        Spacer(Modifier.height(12.dp))

        if (interactionState.isLoading && requests.isEmpty()) {
            LoadingRequests()
        } else {
            if (interactionState.isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        strokeWidth = 2.dp
                    )
                    Text(
                        "Refreshing requests",
                        color = colorResource(R.color.bhaktmilan_text_secondary),
                        fontSize = 12.sp
                    )
                }
            }

            interactionState.error?.takeIf { it.isNotBlank() }?.let { error ->
                Text(
                    text = "Couldn't refresh requests: $error",
                    color = colorResource(R.color.bhaktmilan_burgundy),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp)
                )
            }

            if (requests.isEmpty()) {
                EmptyRequests(selectedTab == RequestTab.RECEIVED)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 4.dp,
                        bottom = 104.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(requests, key = { it.id }) { interest ->
                        InterestRequestCard(
                            interest = interest,
                            isReceived = selectedTab == RequestTab.RECEIVED,
                            isActionLoading = interactionState.isActionLoading,
                            premiumState = premiumState,
                            premiumViewModel = premiumViewModel,
                            interactionViewModel = interactionViewModel,
                            onProfileClick = onProfileClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 14.dp, top = 16.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .width(4.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(50))
                .background(colorResource(R.color.bhaktmilan_gold))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Requests",
                color = colorResource(R.color.bhaktmilan_burgundy),
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp
            )
            Text(
                "Manage your matrimonial connections",
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(
            onClick = { },
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(50))
                .background(colorResource(R.color.bhaktmilan_surface))
                .border(1.dp, colorResource(R.color.bhaktmilan_border), RoundedCornerShape(50))
        ) {
            Icon(
                Icons.Outlined.NotificationsNone,
                contentDescription = "Notifications",
                tint = colorResource(R.color.bhaktmilan_burgundy),
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun RequestTabs(
    selectedTab: RequestTab,
    receivedCount: Int,
    sentCount: Int,
    onTabSelected: (RequestTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(50.dp))
            .background(colorResource(R.color.bhaktmilan_surface))
            .border(1.dp, colorResource(R.color.bhaktmilan_border), RoundedCornerShape(50.dp))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RequestTabItem(
            "Received", receivedCount, Icons.Outlined.Group,
            selectedTab == RequestTab.RECEIVED, Modifier.weight(1f)
        ) { onTabSelected(RequestTab.RECEIVED) }

        RequestTabItem(
            "Sent", sentCount, Icons.Outlined.Send,
            selectedTab == RequestTab.SENT, Modifier.weight(1f)
        ) { onTabSelected(RequestTab.SENT) }
    }
}

@Composable
private fun RequestTabItem(
    text: String,
    count: Int,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50.dp))
            .background(
                if (selected) colorResource(R.color.bhaktmilan_burgundy)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) colorResource(R.color.bhaktmilan_cream)
            else colorResource(R.color.bhaktmilan_text),
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            color = if (selected) colorResource(R.color.bhaktmilan_cream)
            else colorResource(R.color.bhaktmilan_text),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
        Spacer(Modifier.width(6.dp))
        Box(
            Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (selected) colorResource(R.color.bhaktmilan_cream)
                    else colorResource(R.color.bhaktmilan_gold_soft)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                count.toString(),
                color = colorResource(R.color.bhaktmilan_burgundy),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun InterestRequestCard(
    interest: Interest,
    isReceived: Boolean,
    isActionLoading: Boolean,
    premiumState: com.infravo.bhaktmilan.ui.viewmodel.PremiumUiState,
    premiumViewModel: PremiumViewModel,
    interactionViewModel: InteractionViewModel,
    onProfileClick: (String) -> Unit
) {
    val name = if (isReceived) interest.sender_name else interest.receiver_name
    val profileId = if (isReceived) interest.sender_profile_id else interest.receiver_profile_id
    val photoUrl = if (isReceived) interest.sender_profile_photo else interest.receiver_profile_photo
    val city = (if (isReceived) interest.sender_city else interest.receiver_city)?.trim().orEmpty()
    val state = (if (isReceived) interest.sender_state else interest.receiver_state)?.trim().orEmpty()
    val sampradaya = (if (isReceived) interest.sender_sampradaya else interest.receiver_sampradaya)
        ?.trim().orEmpty()
    val location = listOf(city, state).filter(String::isNotBlank).distinct().joinToString(", ")
    val message = interest.message.trim()
    val hasMessage = message.isNotBlank() &&
            !message.equals("null", ignoreCase = true) &&
            !message.equals("string", ignoreCase = true)

    var showRequestMenu by remember(interest.id) { mutableStateOf(false) }
    var showDeleteConfirmation by remember(interest.id) { mutableStateOf(false) }
    var isMessageExpanded by remember(interest.id, message) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.bhaktmilan_surface)
        ),
        border = BorderStroke(1.dp, colorResource(R.color.bhaktmilan_border)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileThumbnail(name = name, imageUrl = photoUrl)
                Spacer(Modifier.width(11.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { if (profileId.isNotBlank()) onProfileClick(profileId) },
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        name.ifBlank { "BhaktMilan Member" },
                        color = colorResource(R.color.bhaktmilan_text),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (profileId.isNotBlank()) {
                        Text(
                            "ID: $profileId",
                            color = colorResource(R.color.bhaktmilan_text_secondary),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (location.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = colorResource(R.color.bhaktmilan_text_muted),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                location,
                                color = colorResource(R.color.bhaktmilan_text_secondary),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (sampradaya.isNotBlank()) {
                        Text(
                            sampradaya,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colorResource(R.color.bhaktmilan_gold_soft))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            color = colorResource(R.color.bhaktmilan_burgundy),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(4.dp))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box {
                        IconButton(
                            onClick = { showRequestMenu = true },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                Icons.Outlined.MoreVert,
                                contentDescription = "Request options",
                                tint = colorResource(R.color.bhaktmilan_text_secondary),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showRequestMenu,
                            onDismissRequest = { showRequestMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Delete Request") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        tint = colorResource(R.color.bhaktmilan_burgundy)
                                    )
                                },
                                onClick = {
                                    showRequestMenu = false
                                    showDeleteConfirmation = true
                                }
                            )
                        }
                    }
                    RequestStatusBadge(interest.status)
                }
            }

            // The sent message is displayed in its own full-width area. It wraps
            // independently of the profile row and expands without changing card width.
            if (!isReceived && hasMessage) {
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorResource(R.color.bhaktmilan_cream))
                        .border(
                            1.dp,
                            colorResource(R.color.bhaktmilan_divider_soft),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Your message",
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = message,
                        color = colorResource(R.color.bhaktmilan_text_secondary),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        maxLines = if (isMessageExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (message.length > 100) {
                        Text(
                            text = if (isMessageExpanded) "Show less" else "Read more",
                            color = colorResource(R.color.bhaktmilan_burgundy),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .align(Alignment.End)
                                .clickable { isMessageExpanded = !isMessageExpanded }
                                .padding(top = 2.dp)
                        )
                    }
                }
            }

            if (isReceived) {
                Spacer(Modifier.height(11.dp))
                HorizontalDivider(color = colorResource(R.color.bhaktmilan_divider_soft))
                Spacer(Modifier.height(10.dp))
                ReceivedActions(
                    interest, isActionLoading, premiumState,
                    premiumViewModel, interactionViewModel
                )
            } else {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = colorResource(R.color.bhaktmilan_divider_soft))
                Spacer(Modifier.height(8.dp))
                SentAction(
                    interest, isActionLoading, premiumState,
                    premiumViewModel, interactionViewModel
                )
            }
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = {
                if (!isActionLoading) showDeleteConfirmation = false
            },
            title = {
                Text(
                    "Delete request?",
                    color = colorResource(R.color.bhaktmilan_text),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "This request will be removed from your list only. The other person's request will remain unaffected.",
                    color = colorResource(R.color.bhaktmilan_text_secondary)
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isActionLoading,
                    onClick = {
                        showDeleteConfirmation = false
                        interactionViewModel.deleteInterest(interest.id)
                    }
                ) {
                    Text(
                        "Delete",
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isActionLoading,
                    onClick = { showDeleteConfirmation = false }
                ) {
                    Text("Keep request", color = colorResource(R.color.bhaktmilan_text_secondary))
                }
            },
            containerColor = colorResource(R.color.bhaktmilan_surface),
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun ProfileThumbnail(name: String, imageUrl: String?) {
    val resolvedImageUrl = ProfilePhotoUtils.resolveUrl(imageUrl)
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(colorResource(R.color.bhaktmilan_gold_soft)),
        contentAlignment = Alignment.Center
    ) {
        if (resolvedImageUrl != null) {
            AsyncImage(
                model = resolvedImageUrl,
                contentDescription = "$name profile photo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                Icons.Outlined.Person,
                contentDescription = "Profile photo unavailable",
                tint = colorResource(R.color.bhaktmilan_burgundy),
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
private fun RequestStatusBadge(status: String) {
    val normalized = status.trim().lowercase()
    val (bg, fg, label, icon) = when (normalized) {
        "pending" -> StatusStyle(PendingBg, PendingFg, "Pending", Icons.Outlined.Schedule)
        "accepted" -> StatusStyle(AcceptedBg, AcceptedFg, "Accepted", Icons.Outlined.Check)
        "rejected", "declined" -> StatusStyle(DeclinedBg, DeclinedFg, "Declined", Icons.Outlined.Close)
        else -> StatusStyle(
            colorResource(R.color.bhaktmilan_gold_soft),
            colorResource(R.color.bhaktmilan_burgundy),
            status.trim().ifBlank { "Unknown" }.replaceFirstChar { it.uppercase() },
            Icons.Outlined.Schedule
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
        Text(label, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

private data class StatusStyle(
    val background: Color,
    val foreground: Color,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun ReceivedActions(
    interest: Interest,
    isActionLoading: Boolean,
    premiumState: com.infravo.bhaktmilan.ui.viewmodel.PremiumUiState,
    premiumViewModel: PremiumViewModel,
    interactionViewModel: InteractionViewModel
) {
    val status = interest.status.trim().lowercase()

    if (status != "pending") {
        val label = when (status) {
            "accepted" -> "Accepted"
            "rejected", "declined" -> "Declined"
            "cancelled", "canceled" -> "Cancelled"
            else -> interest.status.trim().ifBlank { "Unavailable" }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier.weight(1f).height(43.dp),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
            ) {
                Icon(Icons.Outlined.Check, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(label, fontSize = 12.sp, maxLines = 1)
            }
            OutlinedButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.weight(1f).height(43.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colorResource(R.color.bhaktmilan_border)),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
            ) {
                Text(
                    if (status == "accepted") "Remove" else "Unavailable",
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
        return
    }

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        PremiumGate(
            subscription = premiumState.subscription,
            plans = premiumState.plans,
            selectedPlanId = premiumState.selectedPlanId,
            isSubmitting = premiumState.isSubscribing,
            subscribeSuccess = premiumState.subscribeSuccess,
            subscribeResponseCode = premiumState.subscribeResponseCode,
            onCheckPremium = { premiumViewModel.getLatestSubscription() },
            onPlanSelected = { premiumViewModel.selectPlan(it) },
            onPremiumRequest = { premiumViewModel.subscribe() },
            onClearSubscribeSuccess = { premiumViewModel.clearSubscribeSuccess() },
            onProtectedAction = { interactionViewModel.acceptInterest(interest.id) },
            content = { onClick ->
                Button(
                    onClick = onClick,
                    enabled = !isActionLoading,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.bhaktmilan_burgundy),
                        contentColor = Color.White,
                        disabledContainerColor = colorResource(R.color.bhaktmilan_burgundy).copy(alpha = 0.5f)
                    )
                ) {
                    if (isActionLoading) {
                        CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.Check, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Accept", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        )

        PremiumGate(
            subscription = premiumState.subscription,
            plans = premiumState.plans,
            selectedPlanId = premiumState.selectedPlanId,
            isSubmitting = premiumState.isSubscribing,
            subscribeSuccess = premiumState.subscribeSuccess,
            subscribeResponseCode = premiumState.subscribeResponseCode,
            onCheckPremium = { premiumViewModel.getLatestSubscription() },
            onPlanSelected = { premiumViewModel.selectPlan(it) },
            onPremiumRequest = { premiumViewModel.subscribe() },
            onClearSubscribeSuccess = { premiumViewModel.clearSubscribeSuccess() },
            onProtectedAction = { interactionViewModel.rejectInterest(interest.id) },
            content = { onClick ->
                OutlinedButton(
                    onClick = onClick,
                    enabled = !isActionLoading,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, colorResource(R.color.bhaktmilan_burgundy)),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = colorResource(R.color.bhaktmilan_burgundy)
                    )
                ) {
                    if (isActionLoading) {
                        CircularProgressIndicator(
                            Modifier.size(16.dp),
                            color = colorResource(R.color.bhaktmilan_burgundy),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Outlined.Close, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Decline", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        )
    }
}

@Composable
private fun SentAction(
    interest: Interest,
    isActionLoading: Boolean,
    premiumState: com.infravo.bhaktmilan.ui.viewmodel.PremiumUiState,
    premiumViewModel: PremiumViewModel,
    interactionViewModel: InteractionViewModel
) {
    val status = interest.status.trim().lowercase()
    val canCancel = status == "pending"

    if (!canCancel) {
        val (icon, label, tint) = when (status) {
            "accepted" -> Triple(Icons.Outlined.Check, "Your interest has been accepted", AcceptedFg)
            "rejected", "declined" -> Triple(Icons.Outlined.Close, "This request was declined", DeclinedFg)
            "cancelled", "canceled" -> Triple(Icons.Outlined.Close, "This request is no longer active", colorResource(R.color.bhaktmilan_text_muted))
            else -> Triple(Icons.Outlined.Schedule, interest.status.trim().ifBlank { "Request status unavailable" }, colorResource(R.color.bhaktmilan_text_secondary))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                label,
                color = tint,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
        }
        return
    }

    PremiumGate(
        subscription = premiumState.subscription,
        plans = premiumState.plans,
        selectedPlanId = premiumState.selectedPlanId,
        isSubmitting = premiumState.isSubscribing,
        subscribeSuccess = premiumState.subscribeSuccess,
        subscribeResponseCode = premiumState.subscribeResponseCode,
        onCheckPremium = { premiumViewModel.getLatestSubscription() },
        onPlanSelected = { premiumViewModel.selectPlan(it) },
        onPremiumRequest = { premiumViewModel.subscribe() },
        onClearSubscribeSuccess = { premiumViewModel.clearSubscribeSuccess() },
        onProtectedAction = { interactionViewModel.cancelInterest(interest.id) },
        content = { onClick ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = colorResource(R.color.bhaktmilan_text_muted),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        "Awaiting response",
                        color = colorResource(R.color.bhaktmilan_text_secondary),
                        fontSize = 11.sp
                    )
                }
                TextButton(
                    onClick = onClick,
                    enabled = !isActionLoading,
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 2.dp)
                ) {
                    if (isActionLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = colorResource(R.color.bhaktmilan_burgundy),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "Withdraw",
                            color = colorResource(R.color.bhaktmilan_burgundy),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun LoadingRequests() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = colorResource(R.color.bhaktmilan_burgundy))
    }
}

@Composable
private fun EmptyRequests(isReceived: Boolean) {
    Box(
        modifier = Modifier.fillMaxSize().padding(30.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.bhaktmilan_gold_soft)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = colorResource(R.color.bhaktmilan_burgundy),
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                if (isReceived) "No Requests Yet" else "No Sent Requests",
                color = colorResource(R.color.bhaktmilan_text),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(7.dp))
            Text(
                if (isReceived) {
                    "When someone sends you an interest,\nit will appear here."
                } else {
                    "Your sent interests will appear here."
                },
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

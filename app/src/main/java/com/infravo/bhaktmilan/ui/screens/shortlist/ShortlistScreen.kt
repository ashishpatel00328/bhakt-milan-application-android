package com.infravo.bhaktmilan.ui.screens.shortlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.infravo.bhaktmilan.R
import com.infravo.bhaktmilan.data.remote.response.ShortlistedProfile
import com.infravo.bhaktmilan.ui.viewmodel.InteractionViewModel
import com.infravo.bhaktmilan.utils.ProfilePhotoUtils

@Composable
fun ShortlistScreen(
    onInterestClick: (String) -> Unit = {},
    interactionViewModel: InteractionViewModel = hiltViewModel()
) {
    val interactionState by interactionViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        interactionViewModel.loadShortlistedProfiles()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.bhaktmilan_cream))
    ) {
        ShortlistHeader(count = interactionState.shortlistedProfiles.size)

        when {
            interactionState.isShortlistLoading &&
                    interactionState.shortlistedProfiles.isEmpty() -> ShortlistLoading()

            !interactionState.shortlistError.isNullOrBlank() &&
                    interactionState.shortlistedProfiles.isEmpty() -> ShortlistError(
                message = interactionState.shortlistError
                    ?: "Unable to load shortlisted profiles."
            )

            interactionState.shortlistedProfiles.isEmpty() -> EmptyShortlist()

            else -> {
                if (interactionState.isShortlistLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = colorResource(R.color.bhaktmilan_burgundy),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Updating shortlist",
                            color = colorResource(R.color.bhaktmilan_text_secondary),
                            fontSize = 11.sp
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 8.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = interactionState.shortlistedProfiles,
                        key = { it.profile_id }
                    ) { profile ->
                        ShortlistCard(
                            profile = profile,
                            isRemoveLoading =
                                interactionState.shortlistActionProfileId == profile.profile_id,
                            onRemoveClick = {
                                interactionViewModel.removeFromShortlist(profile.profile_id)
                            },
                            onInterestClick = {
                                onInterestClick(profile.profile_id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortlistHeader(count: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colorResource(R.color.bhaktmilan_gold))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Shortlist",
                    color = colorResource(R.color.bhaktmilan_burgundy),
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = "Your saved and preferred profiles",
                    color = colorResource(R.color.bhaktmilan_text_secondary),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(colorResource(R.color.bhaktmilan_surface))
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = colorResource(R.color.bhaktmilan_gold),
                modifier = Modifier.size(21.dp)
            )
            Text(
                text = count.toString(),
                color = colorResource(R.color.bhaktmilan_burgundy),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Shortlisted Profiles",
                color = colorResource(R.color.bhaktmilan_text),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ShortlistCard(
    profile: ShortlistedProfile,
    isRemoveLoading: Boolean,
    onRemoveClick: () -> Unit,
    onInterestClick: () -> Unit
) {
    var showRemoveDialog by remember(profile.profile_id) { mutableStateOf(false) }

    val professionText = when {
        profile.occupation.isNotBlank() -> profile.occupation
        profile.education.isNotBlank() -> profile.education
        else -> ""
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.bhaktmilan_surface)
        ),
        border = BorderStroke(1.dp, colorResource(R.color.bhaktmilan_border)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShortlistProfileImage(
                imageUrl = profile.profile_photo.orEmpty(),
                name = profile.full_name
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = profile.full_name.ifBlank { "BhaktMilan Member" },
                    color = colorResource(R.color.bhaktmilan_burgundy),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (profile.age > 0 || professionText.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (profile.age > 0) {
                            Text(
                                text = "${profile.age} yrs",
                                color = colorResource(R.color.bhaktmilan_text_secondary),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                        if (profile.age > 0 && professionText.isNotBlank()) {
                            Text(
                                text = "•",
                                color = colorResource(R.color.bhaktmilan_gold),
                                fontSize = 11.sp
                            )
                        }
                        if (professionText.isNotBlank()) {
                            Text(
                                text = professionText,
                                color = colorResource(R.color.bhaktmilan_text_secondary),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (!profile.sampraday.isNullOrBlank()) {
                    Text(
                        text = profile.sampraday.orEmpty(),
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

            Spacer(modifier = Modifier.width(6.dp))

            Column(
                modifier = Modifier.width(112.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    modifier = Modifier.size(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isRemoveLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(17.dp),
                            color = colorResource(R.color.bhaktmilan_burgundy),
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(
                            onClick = { showRemoveDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorResource(R.color.bhaktmilan_gold_soft))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Remove from shortlist",
                                tint = colorResource(R.color.bhaktmilan_burgundy),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onInterestClick,
                    enabled = !isRemoveLoading,
                    modifier = Modifier
                        .width(112.dp)
                        .height(34.dp),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        width = 1.dp,
                        color = colorResource(R.color.bhaktmilan_gold)
                    ),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        containerColor = colorResource(R.color.bhaktmilan_cream),
                        contentColor = colorResource(R.color.bhaktmilan_burgundy),
                        disabledContentColor = colorResource(R.color.bhaktmilan_text_muted)
                    ),
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Send,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Send Interest",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showRemoveDialog) {
        AlertDialog(
            onDismissRequest = { showRemoveDialog = false },
            title = {
                Text(
                    text = "Remove from shortlist?",
                    color = colorResource(R.color.bhaktmilan_text),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This profile will be removed from your saved shortlist.",
                    color = colorResource(R.color.bhaktmilan_text_secondary)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemoveDialog = false
                        onRemoveClick()
                    }
                ) {
                    Text(
                        text = "Remove",
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDialog = false }) {
                    Text(
                        text = "Keep",
                        color = colorResource(R.color.bhaktmilan_text_secondary)
                    )
                }
            },
            containerColor = colorResource(R.color.bhaktmilan_surface),
            shape = RoundedCornerShape(22.dp)
        )
    }
}

@Composable
private fun ShortlistProfileImage(
    imageUrl: String,
    name: String
) {
    val resolvedImageUrl = ProfilePhotoUtils.resolveUrl(imageUrl)

    Box(
        modifier = Modifier
            .size(width = 72.dp, height = 86.dp)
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
                imageVector = Icons.Outlined.Person,
                contentDescription = "Profile photo unavailable",
                tint = colorResource(R.color.bhaktmilan_burgundy),
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun ShortlistLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = colorResource(R.color.bhaktmilan_burgundy),
            strokeWidth = 2.5.dp
        )
    }
}

@Composable
private fun EmptyShortlist() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 30.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(colorResource(R.color.bhaktmilan_gold_soft)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.StarOutline,
                    contentDescription = null,
                    tint = colorResource(R.color.bhaktmilan_burgundy),
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(17.dp))
            Text(
                text = "Your shortlist is waiting",
                color = colorResource(R.color.bhaktmilan_text),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = "Save profiles you like and they will appear here for easy access.",
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun ShortlistError(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = colorResource(R.color.bhaktmilan_burgundy),
                modifier = Modifier.size(42.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Unable to load shortlist",
                color = colorResource(R.color.bhaktmilan_text),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = message,
                color = colorResource(R.color.bhaktmilan_text_secondary),
                fontSize = 13.sp
            )
        }
    }
}

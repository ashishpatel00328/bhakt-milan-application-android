package com.infravo.bhaktmilan.ui.navigation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.infravo.bhaktmilan.data.mapper.toOnboardingFormData
import com.infravo.bhaktmilan.ui.screens.auth.LoginScreen
import com.infravo.bhaktmilan.ui.screens.auth.OtpScreen
import com.infravo.bhaktmilan.ui.screens.home.HomeScreen
import com.infravo.bhaktmilan.ui.screens.myprofile.HelpSupportScreen
import com.infravo.bhaktmilan.ui.screens.myprofile.MyProfileScreen
import com.infravo.bhaktmilan.ui.screens.onboarding.OnboardingScreen
import com.infravo.bhaktmilan.ui.screens.premium.PremiumScreen
import com.infravo.bhaktmilan.ui.screens.profile.ProfileDetailScreen
import com.infravo.bhaktmilan.ui.screens.requests.RequestsScreen
import com.infravo.bhaktmilan.ui.screens.shortlist.ShortlistScreen
import com.infravo.bhaktmilan.ui.viewmodel.ProfileViewModel
import com.infravo.bhaktmilan.ui.viewmodel.SessionViewModel
import com.infravo.bhaktmilan.ui.viewmodel.UserViewModel
import com.infravo.bhaktmilan.ui.screens.splash.SplashScreen
import com.infravo.bhaktmilan.ui.screens.myprofile.PersonalDetailsScreen

import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import com.infravo.bhaktmilan.R

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String,
    userViewModel: UserViewModel,
    modifier: Modifier = Modifier
) {

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
            .background(colorResource(R.color.bhaktmilan_cream))
    ) {

        // =========================================================
        // LOGIN
        // =========================================================
        composable(AppRoutes.LOGIN) {

            LoginScreen(
                onSendOtp = { mobile ->

                    navController.navigate(
                        "${AppRoutes.OTP}/$mobile"
                    )
                }
            )
        }


        // =========================================================
        // OTP
        // =========================================================
        composable(
            route = "${AppRoutes.OTP}/{mobile}",
            arguments = listOf(
                navArgument("mobile") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val mobile =
                backStackEntry.arguments
                    ?.getString("mobile")
                    ?: ""

            OtpScreen(
                mobile = mobile,
                navController = navController
            )
        }


        // =========================================================
        // HOME
        // =========================================================
        composable(AppRoutes.HOME) {

            val profileViewModel: ProfileViewModel =
                hiltViewModel()

            val uiState by
            profileViewModel.uiState.collectAsState()

            // Refresh the Home profile list whenever this destination
            // becomes active again, including returning from another screen.
            val currentBackStackEntry by
            navController.currentBackStackEntryAsState()

            var hasEnteredHomeOnce by remember {
                mutableStateOf(false)
            }

            LaunchedEffect(currentBackStackEntry) {
                if (currentBackStackEntry?.destination?.route == AppRoutes.HOME) {
                    if (hasEnteredHomeOnce) {
                        profileViewModel.refresh()
                    } else {
                        // ProfileViewModel already loads profiles on initialization.
                        hasEnteredHomeOnce = true
                    }
                }
            }

            HomeScreen(
                profiles = uiState.profiles,

                onProfileClick = { profile ->

                    navController.navigate(
                        "${AppRoutes.USER_PROFILE}/${profile.profileId}"
                    )
                },

                onSendInterest = { profile ->

                    navController.navigate(
                        "${AppRoutes.USER_PROFILE}/${profile.profileId}"
                    )
                }
            )
        }


        // =========================================================
        // USER PROFILE DETAIL
        // =========================================================
        composable(
            route = "${AppRoutes.USER_PROFILE}/{profileCode}",
            arguments = listOf(
                navArgument("profileCode") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val profileCode =
                backStackEntry.arguments
                    ?.getString("profileCode")
                    ?: ""

            ProfileDetailScreen(
                profileCode = profileCode
            )
        }


        // =========================================================
        // MY PROFILE
        // =========================================================
        composable(AppRoutes.MY_PROFILE) {

            val context = LocalContext.current

            val myProfileViewModel: UserViewModel =
                hiltViewModel()

            val uiState by
            myProfileViewModel.uiState.collectAsState()

            LaunchedEffect(Unit) {
                myProfileViewModel.loadMyProfile()
            }

            MyProfileScreen(
                uiState = uiState,

                onClearError =
                    myProfileViewModel::clearError,

                // -------------------------------------------------
                // View Profile
                // -------------------------------------------------

                onViewProfile = { profile ->

                    profile.id?.let { profileId ->

                        navController.navigate(
                            "${AppRoutes.USER_PROFILE}/$profileId"
                        )
                    }


                },
                onUploadPhoto = { uri: Uri ->
                    myProfileViewModel.uploadProfilePhoto(
                        context = context,
                        imageUri = uri
                    )
                },

                // -------------------------------------------------
                // Edit Profile
                // -------------------------------------------------

                onEditProfile = {

                    navController.navigate(
                        AppRoutes.EDIT_PROFILE
                    )
                },

                // -------------------------------------------------
                // Personal Details
                // -------------------------------------------------

                onPersonalDetailsClick = {

                    navController.navigate(
                        AppRoutes.PERSONAL_DETAILS
                    )
                },

                // -------------------------------------------------
                // Account Settings
                // -------------------------------------------------

//                onAccountSettingsClick = {
//
//                    navController.navigate(
//                        AppRoutes.ACCOUNT_SETTINGS
//                    )
//                },

                // -------------------------------------------------
                // Privacy & Security
                // -------------------------------------------------

                onPrivacySecurityClick = {

                    navController.navigate(
                        AppRoutes.PRIVACY_SECURITY
                    )
                },

                // -------------------------------------------------
                // Help & Support
                // -------------------------------------------------

                onHelpSupportClick = {

                    navController.navigate(
                        AppRoutes.HELP_SUPPORT
                    )
                },

                // -------------------------------------------------
                // Premium
                // -------------------------------------------------

                onPremiumClick = {

                    navController.navigate(
                        AppRoutes.PREMIUM
                    )
                },

                // -------------------------------------------------
                // Logout
                // -------------------------------------------------

                onLogout = {

                    myProfileViewModel.logout()

                    navController.navigate(
                        AppRoutes.LOGIN
                    ) {

                        popUpTo(AppRoutes.HOME) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }


        // =========================================================
        // EDIT PROFILE
        // =========================================================
        composable(AppRoutes.EDIT_PROFILE) {

            val myProfileViewModel: UserViewModel =
                hiltViewModel()

            val uiState by
            myProfileViewModel.uiState.collectAsState()

            LaunchedEffect(Unit) {
                myProfileViewModel.loadMyProfile()
            }

            val profile = uiState.profile

            when {

                uiState.isLoading -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = colorResource(R.color.bhaktmilan_burgundy)
                        )
                    }
                }

                profile != null -> {

                    OnboardingScreen(
                        initialForm =
                            profile.toOnboardingFormData(),

                        isEditMode = true,

                        onSuccess = {
                            navController.popBackStack()
                        }
                    )
                }

                uiState.error != null -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text =
                                uiState.error
                                    ?: "Unable to load profile",
                            color = colorResource(R.color.bhaktmilan_text_secondary)
                        )
                    }
                }

                else -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "Profile not found",
                            color = colorResource(R.color.bhaktmilan_text_secondary)
                        )
                    }
                }
            }
        }


        // =========================================================
        // PERSONAL DETAILS
        // =========================================================
        // =========================================================
// PERSONAL DETAILS
// =========================================================

        composable(AppRoutes.PERSONAL_DETAILS) {

            val personalDetailsViewModel: UserViewModel =
                hiltViewModel()

            val uiState by
            personalDetailsViewModel.uiState.collectAsState()

            LaunchedEffect(Unit) {
                personalDetailsViewModel.loadMyProfile()
            }

            when {

                uiState.isLoading -> {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colorResource(R.color.bhaktmilan_cream)),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = colorResource(R.color.bhaktmilan_burgundy)
                        )
                    }
                }

                uiState.profile != null -> {

                    PersonalDetailsScreen(
                        profile = uiState.profile!!,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                uiState.error != null -> {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colorResource(R.color.bhaktmilan_cream)),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = uiState.error
                                ?: "Unable to load profile",
                            color = colorResource(R.color.bhaktmilan_text_secondary)
                        )
                    }
                }

                else -> {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colorResource(R.color.bhaktmilan_cream)),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "Profile not found",
                            color = colorResource(R.color.bhaktmilan_text_secondary)
                        )
                    }
                }
            }
        }


        // =========================================================
        // ACCOUNT SETTINGS
        // =========================================================
        composable(AppRoutes.ACCOUNT_SETTINGS) {

            AccountSettingsPlaceholderScreen(
                title = "Account Settings",
                subtitle = "Manage your account preferences",
                icon = Icons.Outlined.Settings,
                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // =========================================================
        // PRIVACY & SECURITY
        // =========================================================
        composable(AppRoutes.PRIVACY_SECURITY) {

            AccountSettingsPlaceholderScreen(
                title = "Privacy & Security",
                subtitle = "Manage your privacy and security",
                icon = Icons.Outlined.Lock,
                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // =========================================================
        // HELP & SUPPORT
        // =========================================================
        composable(AppRoutes.HELP_SUPPORT) {
            HelpSupportScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // =========================================================
        // REQUESTS
        // =========================================================
        composable(AppRoutes.REQUESTS) {

            RequestsScreen()
        }


        // =========================================================
        // SHORTLIST
        // =========================================================
        // =========================================================

        composable(AppRoutes.SHORTLIST) {

            ShortlistScreen(
                onInterestClick = { profileId ->

                    navController.navigate(
                        "${AppRoutes.USER_PROFILE}/$profileId"
                    )
                }
            )
        }


        // =========================================================
        // ONBOARDING
        // =========================================================
        composable(AppRoutes.ONBOARDING) {

            OnboardingScreen(

                onSuccess = {

                    navController.navigate(
                        AppRoutes.HOME
                    ) {

                        popUpTo(AppRoutes.LOGIN) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }


        // =========================================================
        // SPLASH / SESSION CHECK
        // =========================================================
        composable(AppRoutes.SPLASH) {

            val sessionViewModel: SessionViewModel =
                hiltViewModel()

            val sessionState by
            sessionViewModel.uiState.collectAsState()

            var splashFinished by remember {
                mutableStateOf(false)
            }

            /*
             * Custom BhaktMilan splash screen.
             *
             * SplashScreen itself keeps the artwork visible
             * for 1.8 seconds.
             */
            SplashScreen(
                onFinished = {
                    splashFinished = true
                }
            )

            /*
             * Keep the existing SessionViewModel logic.
             *
             * Navigation starts only after:
             * 1. Splash animation/time is finished
             * 2. Session check is completed
             */
            LaunchedEffect(
                splashFinished,
                sessionState.isChecking,
                sessionState.isLoggedIn
            ) {

                if (!splashFinished || sessionState.isChecking) {
                    return@LaunchedEffect
                }

                if (sessionState.isLoggedIn) {

                    navController.navigate(
                        AppRoutes.HOME
                    ) {

                        popUpTo(AppRoutes.SPLASH) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }

                } else {

                    navController.navigate(
                        AppRoutes.LOGIN
                    ) {

                        popUpTo(AppRoutes.SPLASH) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            }
        }


        // =========================================================
        // PREMIUM
        // =========================================================
        composable(AppRoutes.PREMIUM) {

            PremiumScreen()
        }


    }
}


// =================================================================
// ACCOUNT / SETTINGS PLACEHOLDER
// =================================================================

@Composable
private fun AccountSettingsPlaceholderScreen(
    title: String,
    subtitle: String,
    icon: ImageVector,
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
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = colorResource(R.color.bhaktmilan_burgundy)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            ) {
                Text(
                    text = title,
                    color = colorResource(R.color.bhaktmilan_text),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = colorResource(R.color.bhaktmilan_text_secondary),
                    fontSize = 12.sp
                )
            }
        }

        // Subtle burgundy-to-gold brand accent.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = listOf(
                            colorResource(R.color.bhaktmilan_burgundy),
                            colorResource(R.color.bhaktmilan_gold),
                            colorResource(R.color.bhaktmilan_burgundy)
                        )
                    )
                )
        )

        // Center content sits directly on the cream canvas.
        // No white card/background block is placed behind it.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(colorResource(R.color.bhaktmilan_cream))
                    .padding(horizontal = 24.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colorResource(R.color.bhaktmilan_surface)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colorResource(R.color.bhaktmilan_burgundy),
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = title,
                    color = colorResource(R.color.bhaktmilan_text),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = subtitle,
                    color = colorResource(R.color.bhaktmilan_text_secondary),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colorResource(R.color.bhaktmilan_surface))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "COMING SOON",
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "We're preparing this space to give you a better and more secure BhaktMilan experience.",
                    color = colorResource(R.color.bhaktmilan_text_muted),
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

package com.infravo.bhaktmilan

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.infravo.bhaktmilan.BuildConfig
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.infravo.bhaktmilan.data.storage.TokenManager
import com.infravo.bhaktmilan.data.websocket.PresenceWebSocketManager
import com.infravo.bhaktmilan.ui.navigation.AppNavHost
import com.infravo.bhaktmilan.ui.navigation.AppRoutes
import com.infravo.bhaktmilan.ui.navigation.BottomBar
import com.infravo.bhaktmilan.ui.viewmodel.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val userViewModel: UserViewModel by viewModels()

    @Inject
    lateinit var presenceWebSocketManager: PresenceWebSocketManager

    @Inject
    lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Draw edge-to-edge so the system navigation-bar area has no white rectangle.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.TRANSPARENT

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            // Dark navigation-bar icons are suitable when the area behind them is light.
            // Switch to false if the navigation-bar area behind the icons is dark.
            isAppearanceLightNavigationBars = true
        }

        setContent {
            val navController = rememberNavController()

            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            val showBottomBar = currentRoute in listOf(
                AppRoutes.HOME,
                AppRoutes.REQUESTS,
                AppRoutes.SHORTLIST,
                AppRoutes.MY_PROFILE
            )

            // Connect only after leaving public authentication screens.
            val isPublicRoute =
                currentRoute == null ||
                        currentRoute == AppRoutes.SPLASH ||
                        currentRoute == AppRoutes.LOGIN ||
                        currentRoute.startsWith("${AppRoutes.OTP}/")

            LaunchedEffect(isPublicRoute) {
                if (isPublicRoute) {
                    presenceWebSocketManager.disconnect()
                } else {
                    val accessToken = tokenManager.getAccessToken()

                    if (!accessToken.isNullOrBlank()) {
                        presenceWebSocketManager.connect(
                            serverBaseUrl = BuildConfig.WS_SERVER_BASE_URL,
                            accessToken = accessToken
                        )
                    } else {
                        presenceWebSocketManager.disconnect()
                    }
                }
            }

            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    if (showBottomBar) {
                        BottomBar(navController)
                    }
                }
            ) { paddingValues ->
                AppNavHost(
                    navController = navController,
                    startDestination = AppRoutes.SPLASH,
                    userViewModel = userViewModel,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        lifecycleScope.launch {
            presenceWebSocketManager.setForeground(true)

            val token = tokenManager.getAccessToken()
            if (!token.isNullOrBlank()) {
                presenceWebSocketManager.connect(
                    serverBaseUrl = BuildConfig.WS_SERVER_BASE_URL,
                    accessToken = token
                )
            }
        }
    }

    override fun onStop() {
        presenceWebSocketManager.setForeground(false)
        super.onStop()
    }
}

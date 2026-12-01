package com.fakers.safetalkapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fakers.safetalkapp.feature.auth.login.LoginScreen
import com.fakers.safetalkapp.feature.auth.signup.SignUpScreen
import com.fakers.safetalkapp.feature.auth.welcome.WelcomeScreen
import com.fakers.safetalkapp.feature.home.HomeScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier
) {
    // Navigation Controller
    val navController = rememberNavController()

    // Navigation Host
    NavHost(
        navController = navController,
        startDestination = AppRoute.Welcome,
        modifier = modifier
    ) {
        composable<AppRoute.Welcome> {
            WelcomeScreen(
                onGetStartedClick = {
                    navController.navigate(route = AppRoute.SignUp)
                },
                onSignInClick = {
                    navController.navigate(route = AppRoute.SignIn)
                }
            )
        }

        composable<AppRoute.SignIn> {
            LoginScreen(
                onLoginClick = {
                    navController.navigate(route = AppRoute.Home) {
                        popUpTo<AppRoute.Welcome> { inclusive = true }
                    }
                },
                onCreateAccountClick = {
                    navController.navigate(route = AppRoute.SignUp)
                }
            )
        }

        composable<AppRoute.SignUp> {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(route = AppRoute.Home) {
                        popUpTo<AppRoute.Welcome> { inclusive = true }
                    }
                },
                onSignInClick = {
                    navController.navigate(route = AppRoute.SignIn)
                }
            )
        }

        composable<AppRoute.Home> {
            HomeScreen()
        }
    }
}

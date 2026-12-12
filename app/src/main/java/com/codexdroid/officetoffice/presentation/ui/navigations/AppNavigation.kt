package com.codexdroid.officetoffice.presentation.ui.navigations

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.codexdroid.officetoffice.presentation.ui.screens.CheckInOutScreen
import com.codexdroid.officetoffice.presentation.ui.screens.NotificationScreen
import com.codexdroid.officetoffice.presentation.ui.screens.OfficeItemsScreen
import com.codexdroid.officetoffice.presentation.viewmodels.TaskViewModel

@Composable
fun AppNavigation(taskViewModel: TaskViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screens.CheckInOutScreen.route,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it / 6 }, animationSpec = tween(240)) +
                fadeIn(animationSpec = tween(220))
        },
        exitTransition = {
            slideOutHorizontally(targetOffsetX = { -it / 10 }, animationSpec = tween(220)) +
                fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            slideInHorizontally(initialOffsetX = { -it / 10 }, animationSpec = tween(240)) +
                fadeIn(animationSpec = tween(220))
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it / 6 }, animationSpec = tween(220)) +
                fadeOut(animationSpec = tween(180))
        }
    ) {
        composable(Screens.CheckInOutScreen.route) {
            CheckInOutScreen(
                taskViewModel = taskViewModel,
                navHostController = navController
            )
        }
        composable(Screens.NotificationScreen.route) {
            NotificationScreen(
                navHostController = navController,
                taskViewModel = taskViewModel
            )
        }
        composable(Screens.OfficeItemsScreen.route) {
            OfficeItemsScreen(
                navHostController = navController,
                taskViewModel = taskViewModel
            )
        }
    }
}

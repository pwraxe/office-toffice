package com.codexdroid.officetoffice.presentation.ui.navigations

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    val transitionDuration = 300

    NavHost(
        navController = navController,
        startDestination = Screens.CheckInOutScreen.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(transitionDuration))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing),
                targetOffset = { it / 4 }
            ) + fadeOut(animationSpec = tween(220))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing),
                initialOffset = { it / 4 }
            ) + fadeIn(animationSpec = tween(transitionDuration))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(220))
        }
    ) {
        composable(Screens.CheckInOutScreen.route) {
            CheckInOutScreen(
                taskViewModel = taskViewModel,
                navHostController = navController,
                modifier = Modifier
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
package com.starlight.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.starlight.computers.ComputerManagerService.ComputerManagerBinder
import com.starlight.models.MainViewModel
import com.starlight.nvstream.http.ComputerDetails
import com.starlight.ui.screens.GameDetailsScreen
import com.starlight.ui.screens.GameScreen
import com.starlight.utils.AppComputerObject

/**
 * Created by Kevin Andrews on 20/03/2026.
 */

@Composable
fun TvNavigation(
    app: AppComputerObject,
    computer: ComputerDetails,
    managerBinder: ComputerManagerBinder,
    resumedSession: Boolean,
    viewModel: MainViewModel
) {
    val navController = rememberNavController()
    viewModel.setNavController(navController)

    NavHost(
        navController = navController,
        enterTransition = { slideInHorizontally(initialOffsetX = { 500 }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -500 }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -500 }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { 500 }) + fadeOut() },
        sizeTransform = { SizeTransform { _, _ -> SnapSpec() } },
        startDestination = if (resumedSession) Screens.GameStreamingScreen.route else Screens.DetailsScreen.route
    ) {

        composable(Screens.DetailsScreen.route) {
            viewModel.setScreenState("DetailsScreen")

            GameDetailsScreen(
                app = app,
                computer = computer,
                binder = managerBinder,
                viewModel = viewModel
            )
        }

        composable(
            Screens.GameStreamingScreen.route,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
            sizeTransform = { SizeTransform { _, _ -> SnapSpec() } }) {

            viewModel.setScreenState("GameStreamingScreen")

            GameScreen(
                viewModel = viewModel,
                appId = viewModel.appId.value ?: "",
                appName = viewModel.appName.value ?: "",
                computer = viewModel.computer.value,
                binder = viewModel.managerBinder.value,
                uuid = viewModel.uuidString.value ?:"",
                isHdrSupported = viewModel.isHdrSupported.value ?: false,
                pcName = viewModel.pcName.value ?: "",
                uniqueIdString = viewModel.uniqueIdString.value ?: "",
                cert = viewModel.cert.value,
                app = viewModel.app.value!!
            )
        }

    }
}
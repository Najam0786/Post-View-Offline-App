package com.itb.postview_offline_app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.itb.postview_offline_app.ui.features.postdetail.PostDetailScreen
import com.itb.postview_offline_app.ui.features.postlist.PostListScreen

sealed class Screen(val route: String) {
    object PostList : Screen("post_list")


    object PostDetail : Screen("post_detail/{postId}") {

        fun createRoute(postId: Int) = "post_detail/$postId"
    }
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.PostList.route
    ) {

        composable(route = Screen.PostList.route) {
            PostListScreen(
                onPostClick = { postId ->

                    navController.navigate(Screen.PostDetail.createRoute(postId))
                }
            )
        }

        composable(
            route = Screen.PostDetail.route,
            arguments = listOf(

                navArgument("postId") {
                    type = NavType.StringType
                }
            )
        ) {
            PostDetailScreen(
                onNavigateBack = {

                    navController.popBackStack()
                }
            )
        }
    }
}
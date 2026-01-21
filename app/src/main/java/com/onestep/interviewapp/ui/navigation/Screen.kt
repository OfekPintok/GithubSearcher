package com.onestep.interviewapp.ui.navigation

sealed class Screen(val route: String) {
    data object Search : Screen("search")
    data object Details : Screen("details/{id}/{owner}/{repo}") {
        fun createRoute(id: Long, owner: String, repo: String) = "details/$id/$owner/$repo"
    }
}

package com.routiqo.app.navigation

/**
 * Navigation routes for the app.
 */
sealed class Screen(val route: String) {
    object WeeklySheet : Screen("weekly_sheet")
    object AddTask : Screen("add_task")
    object EditTask : Screen("edit_task/{taskId}") {
        fun createRoute(taskId: String) = "edit_task/$taskId"
    }
    object Settings : Screen("settings")
}

package com.project.campusissuereporter.ui.navigation

import com.project.campusissuereporter.R

/**
 * Admin Navigation Items (Updated to match Figma design)
 * Defines the navigation structure for admin users - 3 tabs
 */
sealed class AdminNavigationItem(val route: String, val iconRes: Int, val title: String) {
    data object Discover : AdminNavigationItem("admin_discover", R.drawable.ic_discover, "Discover")
    data object Manage : AdminNavigationItem("admin_manage", R.drawable.ic_admin_settings, "Manage")
    data object Profile : AdminNavigationItem("admin_profile", R.drawable.ic_profile, "Profile")
}

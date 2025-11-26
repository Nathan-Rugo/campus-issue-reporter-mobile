package com.project.campusissuereporter.ui.screens.admin

import androidx.activity.ComponentActivity
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import coil.compose.AsyncImage
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.project.campusissuereporter.data.local.AppDatabase
import com.project.campusissuereporter.data.repository.FirebaseAuthRepository
import com.project.campusissuereporter.data.repository.IssueRepositoryImpl
import com.project.campusissuereporter.ui.navigation.AdminNavigationItem
import com.project.campusissuereporter.ui.viewmodel.AdminViewModel

// Design colors from Figma
private val PrimaryBlue = androidx.compose.ui.graphics.Color(0xFF02338D)

/**
 * Admin Main Screen (Updated with ViewModel and Navigation)
 * Main container for admin navigation with 3 tabs
 */
@Composable
fun AdminMainScreen(
    activity: ComponentActivity,
    authRepository: FirebaseAuthRepository,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    
    // Create ViewModel with dependencies
    val database = AppDatabase.getDatabase(activity)
    val issueRepository = IssueRepositoryImpl(
        issueDao = database.issueDao(),
        firestore = FirebaseFirestore.getInstance(),
        auth = FirebaseAuth.getInstance()
    )
    
    val userRepository = com.project.campusissuereporter.data.repository.UserRepositoryImpl(
        userDao = database.userDao(),
        firestore = FirebaseFirestore.getInstance()
    )
    
    val viewModelFactory = AdminViewModelFactory(issueRepository, userRepository)
    val adminViewModel: AdminViewModel = ViewModelProvider(activity, viewModelFactory)[AdminViewModel::class.java]

    Scaffold(
        bottomBar = { AdminBottomNavigationBar(navController = navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        AdminNavHost(
            navController = navController,
            adminViewModel = adminViewModel,
            authRepository = authRepository,
            onLogout = onLogout,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

/**
 * Admin Bottom Navigation Bar (3 tabs matching Figma)
 */
@Composable
fun AdminBottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        AdminNavigationItem.Discover,
        AdminNavigationItem.Manage,
        AdminNavigationItem.Profile
    )
    
    // Load profile picture
    val profilePictureManager = remember { com.project.campusissuereporter.data.manager.ProfilePictureManager() }
    var profilePictureUrl by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(Unit) {
        profilePictureUrl = profilePictureManager.getProfilePictureUrl()
    }

    NavigationBar(
        modifier = Modifier.shadow(1.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        val currentRoute = currentRoute(navController)

        items.forEach { item ->
            NavigationBarItem(
                icon = {
                    if (item == AdminNavigationItem.Profile && profilePictureUrl != null) {
                        // Show profile picture for Profile tab
                        AsyncImage(
                            model = profilePictureUrl,
                            contentDescription = item.title,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.dp,
                                    color = if (currentRoute == item.route) PrimaryBlue else androidx.compose.ui.graphics.Color.Transparent,
                                    shape = CircleShape
                                ),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = item.iconRes),
                            contentDescription = item.title,
                            tint = if (currentRoute == item.route)
                                PrimaryBlue
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                label = { 
                    Text(
                        text = item.title,
                        color = if (currentRoute == item.route)
                            PrimaryBlue
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    ) 
                },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryBlue,
                    selectedTextColor = PrimaryBlue,
                    indicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

/**
 * Admin Navigation Host
 */
@Composable
fun AdminNavHost(
    navController: NavHostController,
    adminViewModel: AdminViewModel,
    authRepository: FirebaseAuthRepository,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AdminNavigationItem.Discover.route,
        modifier = modifier
    ) {
        composable(AdminNavigationItem.Discover.route) {
            AdminDashboardScreen(
                viewModel = adminViewModel,
                onIssueClick = { issueId ->
                    navController.navigate("issue_detail/$issueId")
                }
            )
        }

        composable(AdminNavigationItem.Manage.route) {
            AdminIssuesScreen(
                viewModel = adminViewModel,
                onIssueClick = { issueId ->
                    navController.navigate("issue_detail/$issueId")
                }
            )
        }

        composable(AdminNavigationItem.Profile.route) {
            AdminProfileScreen(
                onLogout = {
                    authRepository.signOut()
                    onLogout()
                }
            )
        }
        
        // Issue detail screen
        composable(
            route = "issue_detail/{issueId}",
            arguments = listOf(navArgument("issueId") { type = NavType.StringType })
        ) { backStackEntry ->
            val issueId = backStackEntry.arguments?.getString("issueId") ?: return@composable
            ManageIssueDetailScreen(
                issueId = issueId,
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun currentRoute(navController: NavHostController): String? {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}

/**
 * ViewModel Factory for AdminViewModel
 */
class AdminViewModelFactory(
    private val issueRepository: com.project.campusissuereporter.domain.repository.IssueRepository,
    private val userRepository: com.project.campusissuereporter.domain.repository.UserRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AdminViewModel(issueRepository, userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

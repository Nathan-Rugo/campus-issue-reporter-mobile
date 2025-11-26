@file:Suppress("FunctionName", "DEPRECATION")

package com.project.campusissuereporter

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.project.campusissuereporter.data.local.AppDatabase
import com.project.campusissuereporter.data.model.AuthResult
import com.project.campusissuereporter.data.repository.FirebaseAuthRepository
import com.project.campusissuereporter.data.repository.IssueRepositoryImpl
import com.project.campusissuereporter.data.repository.UserRepositoryImpl
import com.project.campusissuereporter.domain.repository.IssueRepository
import com.project.campusissuereporter.ui.screens.*
import com.project.campusissuereporter.ui.theme.CampusIssueReporterTheme
import com.project.campusissuereporter.ui.viewmodel.IssueViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var authRepository: FirebaseAuthRepository
    private lateinit var googleSignInClient: GoogleSignInClient
    private var onGoogleSignInResult: ((AuthResult) -> Unit)? = null

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            kotlinx.coroutines.MainScope().launch {
                val authResult = authRepository.signInWithGoogle(account)
                onGoogleSignInResult?.invoke(authResult)
            }
        } catch (e: ApiException) {
            onGoogleSignInResult?.invoke(AuthResult.Error("Google sign-in failed: ${e.message}"))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // Initialize Firebase Auth Repository
        authRepository = FirebaseAuthRepository()

        // Configure Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        setContent {
            CampusIssueReporterTheme {
                AuthNavigation(
                    authRepository = authRepository,
                    activity = this,
                    onGoogleSignInClick = { resultCallback ->
                        onGoogleSignInResult = resultCallback
                        googleSignInLauncher.launch(googleSignInClient.signInIntent)
                    }
                )
            }
        }
    }
}

@Composable
fun AuthNavigation(
    authRepository: FirebaseAuthRepository,
    activity: MainActivity,
    onGoogleSignInClick: ((AuthResult) -> Unit) -> Unit
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val database = AppDatabase.getDatabase(activity)
    val userRepository = UserRepositoryImpl(
        userDao = database.userDao(),
        firestore = FirebaseFirestore.getInstance()
    )

    // Check login status and admin status
    var startDestination by remember { mutableStateOf("login") }
    
    LaunchedEffect(Unit) {
        startDestination = when {
            !authRepository.isUserLoggedIn() -> "login"
            authRepository.isAdminUser() -> "admin_main"
            else -> "main"
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(
                onLoginClick = { email, password ->
                    scope.launch {
                        when (val result = authRepository.login(email, password)) {
                            is AuthResult.Success -> {
                                // Check if user is admin and route accordingly
                                val isAdmin = authRepository.isAdminUser()
                                val destination = if (isAdmin) "admin_main" else "main"
                                navController.navigate(destination) {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                            is AuthResult.Error -> {
                                Toast.makeText(activity, result.message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                onRegisterClick = { navController.navigate("signup") },
                onForgotPasswordClick = { navController.navigate("forgot_password") },
                onGoogleSignInClick = {
                    onGoogleSignInClick { result ->
                        scope.launch {
                            if (result is AuthResult.Success) {
                                // Check if user is admin and route accordingly
                                val isAdmin = authRepository.isAdminUser()
                                val destination = if (isAdmin) "admin_main" else "main"
                                navController.navigate(destination) {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        }
                    }
                }
            )
        }

        composable("signup") {
            SignupScreen(
                onSignupClick = { username, email, password ->
                    scope.launch {
                        when (val result = authRepository.signUp(username, email, password)) {
                            is AuthResult.Success -> {
                                val domainUser = com.project.campusissuereporter.domain.model.User(
                                    id = result.user.id,
                                    username = result.user.username,
                                    email = result.user.email,
                                    profileImageUrl = null,
                                    createdAt = result.user.createdAt
                                )
                                userRepository.saveUser(domainUser)
                                // Check if user is admin and route accordingly
                                val isAdmin = authRepository.isAdminUser()
                                val destination = if (isAdmin) "admin_main" else "main"
                                navController.navigate(destination) {
                                    popUpTo("signup") { inclusive = true }
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                            is AuthResult.Error -> {
                                Toast.makeText(activity, result.message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                onLoginClick = { navController.popBackStack() },
                onGoogleSignInClick = { /* Google Sign In Logic */ }
            )
        }

        composable("forgot_password") {
            ForgotPasswordScreen(
                onResetClick = { /* Reset Logic */ },
                onBackToLoginClick = { navController.popBackStack() }
            )
        }

        composable("main") {
            MainScreen(
                activity = activity,
                onLogout = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("admin_main") {
            com.project.campusissuereporter.ui.screens.admin.AdminMainScreen(
                activity = activity,
                authRepository = authRepository,
                onLogout = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

// 1. Navigation Items
sealed class NavigationItem(val route: String, val iconRes: Int, val title: String) {
    data object Discover : NavigationItem("discover", R.drawable.ic_discover, "Discover")
    data object Report : NavigationItem("report", R.drawable.ic_report, "Report")
    data object Profile : NavigationItem("profile", R.drawable.ic_profile, "Profile")
}

// 2. Main Screen
@Composable
fun MainScreen(
    activity: ComponentActivity,
    onLogout: () -> Unit = {}
) {
    // 1. Get Database
    val database = AppDatabase.getDatabase(activity)

    // 2. Initialize Repositories
    val issueRepository = IssueRepositoryImpl(
        issueDao = database.issueDao(),
        firestore = FirebaseFirestore.getInstance(),
        auth = FirebaseAuth.getInstance() // If your Impl needs auth
    )

    // INITIALIZE USER REPOSITORY
    val userRepository = UserRepositoryImpl(
        userDao = database.userDao(),
        firestore = FirebaseFirestore.getInstance()
    )

    // 3. Update Factory with BOTH repositories
    val viewModelFactory = IssueViewModelFactory(issueRepository, userRepository) // <--- Updated

    val issueViewModel: IssueViewModel = ViewModelProvider(activity, viewModelFactory)[IssueViewModel::class.java]

    val navController = rememberNavController()

    Scaffold(
        bottomBar = { AppBottomNavigationBar(navController = navController) }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            issueViewModel = issueViewModel,
            onLogout = onLogout,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

// 3. Bottom Bar
@Composable
fun AppBottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        NavigationItem.Discover,
        NavigationItem.Report,
        NavigationItem.Profile
    )
    
    // Load profile picture
    val profilePictureManager = remember { com.project.campusissuereporter.data.manager.ProfilePictureManager() }
    var profilePictureUrl by remember { mutableStateOf<String?>(null) }
    val currentRoute = currentRoute(navController)
    
    // Reload profile picture when navigating (to catch updates)
    LaunchedEffect(currentRoute) {
        profilePictureUrl = profilePictureManager.getProfilePictureUrl()
    }

    NavigationBar(
        modifier = Modifier.shadow(1.dp),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        val currentRoute = currentRoute(navController)

        items.forEach { item ->
            NavigationBarItem(
                icon = {
                    if (item == NavigationItem.Profile && profilePictureUrl != null) {
                        // Show profile picture for Profile tab
                        AsyncImage(
                            model = profilePictureUrl,
                            contentDescription = item.title,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.dp,
                                    color = if (currentRoute == item.route) androidx.compose.ui.graphics.Color(0xFF02338D) else androidx.compose.ui.graphics.Color.Transparent,
                                    shape = CircleShape
                                ),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = item.iconRes),
                            contentDescription = item.title,
                            tint = if (currentRoute == item.route) androidx.compose.ui.graphics.Color(0xFF02338D) else androidx.compose.ui.graphics.Color(0xFFB7B6B3)
                        )
                    }
                },
                label = { Text(text = item.title) },
                selected = currentRoute == item.route,
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = androidx.compose.ui.graphics.Color.Transparent
                ),
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

// 4. App Nav Host (Wiring Report Screen Correctly)
@Composable
fun AppNavHost(
    navController: NavHostController,
    issueViewModel: IssueViewModel,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val allIssues by issueViewModel.allIssues.collectAsState()
    val myIssues by issueViewModel.myIssues.collectAsState()
    var showMyIssues by remember { mutableStateOf(true) }

    val currentUser = FirebaseAuth.getInstance().currentUser
    var username by remember { mutableStateOf(currentUser?.displayName ?: "User") }
    val currentRoute = currentRoute(navController)

    // Reload username when navigating to catch profile updates
    LaunchedEffect(currentRoute) {
        FirebaseAuth.getInstance().currentUser?.reload()
        username = FirebaseAuth.getInstance().currentUser?.displayName ?: "User"
    }

    LaunchedEffect(Unit) {
        issueViewModel.loadAllIssues()
        currentUser?.uid?.let { issueViewModel.loadMyIssues(it) }
    }

    NavHost(
        navController = navController,
        startDestination = NavigationItem.Discover.route,
        modifier = modifier
    ) {
        composable(NavigationItem.Discover.route) {
            DiscoverScreen(
                issues = if (showMyIssues) myIssues else allIssues,
                showMyIssues = showMyIssues,
                onToggleView = { showMyIssues = it },
                username = username,
                onIssueClick = { issueId ->
                    navController.navigate("issue_detail/$issueId")
                }
            )
        }

        composable(NavigationItem.Report.route) {
            ReportScreen(
                viewModel = issueViewModel,
                onIssueSubmitted = {
                    navController.navigate(NavigationItem.Discover.route) {
                        popUpTo(NavigationItem.Discover.route) { inclusive = true }
                    }
                }
            )
        }

        composable(NavigationItem.Profile.route) {
            ProfileScreen(
                navController = navController,
                viewModel = issueViewModel,
                onLogout = onLogout
            )
        }
        composable(
            route = "issue_detail/{issueId}",
            arguments = listOf(androidx.navigation.navArgument("issueId") {
                type = androidx.navigation.NavType.StringType
            })
        ) { backStackEntry ->
            val issueId = backStackEntry.arguments?.getString("issueId") ?: ""
            IssueDetailScreen(
                navController = navController,
                issueId = issueId,
                viewModel = issueViewModel
            )
        }
    }
}

@Composable
private fun currentRoute(navController: NavHostController): String? {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}

// 5. ViewModel Factory (Boilerplate to create ViewModel with params)
class IssueViewModelFactory(
    private val issueRepository: IssueRepository,
    private val userRepository: com.project.campusissuereporter.domain.repository.UserRepository // <--- Add this param
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(IssueViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return IssueViewModel(issueRepository, userRepository) as T // <--- Pass it here
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
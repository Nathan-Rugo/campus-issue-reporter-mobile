@file:Suppress("FunctionName", "DEPRECATION")

package com.project.campusissuereporter

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import kotlinx.coroutines.launch
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.project.campusissuereporter.data.repository.FirebaseAuthRepository
import com.project.campusissuereporter.data.model.AuthResult
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.project.campusissuereporter.ui.screens.LoginScreen
import com.project.campusissuereporter.ui.screens.DiscoverScreen
import com.project.campusissuereporter.ui.screens.SignupScreen
import com.project.campusissuereporter.ui.screens.ForgotPasswordScreen
import com.project.campusissuereporter.ui.screens.ProfileScreen
import com.project.campusissuereporter.ui.screens.ReportScreen
import com.project.campusissuereporter.ui.theme.CampusIssueReporterTheme
import com.project.campusissuereporter.ui.viewmodel.IssueViewModel
import com.project.campusissuereporter.ui.viewmodel.IssueViewModelFactory
import com.project.campusissuereporter.data.repository.IssueRepositoryImpl
import com.project.campusissuereporter.data.repository.UserRepositoryImpl
import com.project.campusissuereporter.data.local.AppDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import androidx.lifecycle.ViewModelProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect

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
    
    // Initialize UserRepository for saving user data
    val database = AppDatabase.getDatabase(activity)
    val userRepository = UserRepositoryImpl(
        userDao = database.userDao(),
        firestore = FirebaseFirestore.getInstance()
    )
    
    // Check if user is already logged in
    val startDestination = if (authRepository.isUserLoggedIn()) "main" else "login"
    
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
                                // Save user to database
                                val domainUser = com.project.campusissuereporter.domain.model.User(
                                    id = result.user.id,
                                    username = result.user.username,
                                    email = result.user.email,
                                    profileImageUrl = null,
                                    createdAt = result.user.createdAt
                                )
                                userRepository.saveUser(domainUser)
                                
                                navController.navigate("main") {
                                    popUpTo("login") { inclusive = true }
                                }
                                Toast.makeText(
                                    activity,
                                    "Welcome back, ${result.user.username}!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            is AuthResult.Error -> {
                                Toast.makeText(
                                    activity,
                                    result.message,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                },
                onRegisterClick = {
                    navController.navigate("signup")
                },
                onForgotPasswordClick = {
                    navController.navigate("forgot_password")
                },
                onGoogleSignInClick = {
                    onGoogleSignInClick { result ->
                        scope.launch {
                            when (result) {
                                is AuthResult.Success -> {
                                    // Save user to database
                                    val domainUser = com.project.campusissuereporter.domain.model.User(
                                        id = result.user.id,
                                        username = result.user.username,
                                        email = result.user.email,
                                        profileImageUrl = null,
                                        createdAt = result.user.createdAt
                                    )
                                    userRepository.saveUser(domainUser)
                                    
                                    navController.navigate("main") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                    Toast.makeText(
                                        activity,
                                        "Welcome, ${result.user.username}!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                is AuthResult.Error -> {
                                    Toast.makeText(
                                        activity,
                                        result.message,
                                        Toast.LENGTH_LONG
                                    ).show()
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
                                // Save user to database
                                val domainUser = com.project.campusissuereporter.domain.model.User(
                                    id = result.user.id,
                                    username = result.user.username,
                                    email = result.user.email,
                                    profileImageUrl = null,
                                    createdAt = result.user.createdAt
                                )
                                userRepository.saveUser(domainUser)
                                
                                navController.navigate("main") {
                                    popUpTo("signup") { inclusive = true }
                                    popUpTo("login") { inclusive = true }
                                }
                                Toast.makeText(
                                    activity,
                                    "Welcome, ${result.user.username}!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            is AuthResult.Error -> {
                                Toast.makeText(
                                    activity,
                                    result.message,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                },
                onLoginClick = {
                    navController.popBackStack()
                },
                onGoogleSignInClick = {
                    onGoogleSignInClick { result ->
                        scope.launch {
                            when (result) {
                                is AuthResult.Success -> {
                                    // Save user to database
                                    val domainUser = com.project.campusissuereporter.domain.model.User(
                                        id = result.user.id,
                                        username = result.user.username,
                                        email = result.user.email,
                                        profileImageUrl = null,
                                        createdAt = result.user.createdAt
                                    )
                                    userRepository.saveUser(domainUser)
                                    
                                    navController.navigate("main") {
                                        popUpTo("signup") { inclusive = true }
                                        popUpTo("login") { inclusive = true }
                                    }
                                    Toast.makeText(
                                        activity,
                                        "Welcome, ${result.user.username}!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                is AuthResult.Error -> {
                                    Toast.makeText(
                                        activity,
                                        result.message,
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                }
            )
        }
        
        composable("forgot_password") {
            ForgotPasswordScreen(
                onResetClick = { email ->
                    scope.launch {
                        when (val result = authRepository.sendPasswordResetEmail(email)) {
                            is AuthResult.Success -> {
                                Toast.makeText(
                                    activity,
                                    "Password reset email sent to ${result.user.email}",
                                    Toast.LENGTH_LONG
                                ).show()
                                navController.popBackStack()
                            }
                            is AuthResult.Error -> {
                                Toast.makeText(
                                    activity,
                                    result.message,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                },
                onBackToLoginClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("main") {
            MainScreen(activity = activity)
        }
    }
}

// 1. Define the Navigation Items (The "Model" for your screens)
sealed class NavigationItem(val route: String, val iconRes: Int, val title: String) {
    data object Discover : NavigationItem("discover", R.drawable.ic_discover, "Discover")
    data object Report : NavigationItem("report", R.drawable.ic_report, "Report")
    data object Profile : NavigationItem("profile", R.drawable.ic_profile, "Profile")
}


// 2. The Main Screen Composable with the Scaffold
@Composable
fun MainScreen(activity: ComponentActivity) {
    // Initialize repositories and ViewModel
    val database = AppDatabase.getDatabase(activity)
    val issueRepository = IssueRepositoryImpl(
        issueDao = database.issueDao(),
        firestore = FirebaseFirestore.getInstance(),
        auth = FirebaseAuth.getInstance()
    )
    val viewModelFactory = IssueViewModelFactory(issueRepository)
    val issueViewModel: IssueViewModel = ViewModelProvider(activity, viewModelFactory)[IssueViewModel::class.java]
    
    // This controller is the brain of the navigation. It keeps track of the back stack.
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { AppBottomNavigationBar(navController = navController) }
    ) { innerPadding ->
        // The NavHost is the main content area where your screens will be displayed.
        // The padding is applied to prevent content from being hidden by the bottom bar.
        AppNavHost(
            navController = navController,
            issueViewModel = issueViewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}


// 3. The Bottom Navigation Bar UI Component
@Composable
fun AppBottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        NavigationItem.Discover,
        NavigationItem.Report,
        NavigationItem.Profile
    )

    NavigationBar(
        modifier = Modifier.shadow(
            elevation = 1.dp,
            spotColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.25f)
        ),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        // Get the current navigation route to determine which item is selected
        val currentRoute = currentRoute(navController)

        items.forEach { item ->
            NavigationBarItem(
                icon = { 
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.title,
                        tint = if (currentRoute == item.route) 
                            androidx.compose.ui.graphics.Color(0xFF02338D) 
                        else 
                            androidx.compose.ui.graphics.Color(0xFFB7B6B3)
                    )
                },
                label = { Text(text = item.title) },
                selected = currentRoute == item.route,
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.background
                ),
                onClick = {
                    // Navigate to the screen when the item is clicked
                    navController.navigate(item.route) {
                        // Pop up to the start destination of the graph to
                        // avoid building up a large stack of destinations
                        // on the back stack as users select items
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        // Avoid multiple copies of the same destination when
                        // reselecting the same item
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
                        restoreState = true
                    }
                }
            )
        }
    }
}

// 4. The Navigation Host (The content that changes)
@Composable
fun AppNavHost(
    navController: NavHostController,
    issueViewModel: IssueViewModel,
    modifier: Modifier = Modifier
) {
    // Collect state from ViewModel
    val allIssues by issueViewModel.allIssues.collectAsState()
    val myIssues by issueViewModel.myIssues.collectAsState()
    var showMyIssues by remember { mutableStateOf(true) }
    
    // Get current user's display name
    val currentUser = FirebaseAuth.getInstance().currentUser
    val username = currentUser?.displayName ?: "User"
    
    // Load issues when composable launches
    LaunchedEffect(Unit) {
        issueViewModel.loadAllIssues()
        currentUser?.uid?.let { userId ->
            issueViewModel.loadMyIssues(userId)
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = NavigationItem.Discover.route, // The first screen to show
        modifier = modifier
    ) {
        composable(NavigationItem.Discover.route) {
            DiscoverScreen(
                issues = if (showMyIssues) myIssues else allIssues,
                showMyIssues = showMyIssues,
                onToggleView = { showMyIssues = it },
                username = username
            )
        }
        composable(NavigationItem.Report.route) {
            ReportScreen()
        }
        composable(NavigationItem.Profile.route) {
            ProfileScreen()
        }
    }
}


// 5. Helper function to get the current route from the NavController
@Composable
private fun currentRoute(navController: NavHostController): String? {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}

// --- Preview ---
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    CampusIssueReporterTheme {
        // Preview not available for MainScreen as it requires ComponentActivity
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Main Screen Preview", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.project.campusissuereporter.ui.theme.CampusIssueReporterTheme // Replace with your actual theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CampusIssueReporterTheme { // Use your app's theme
                MainScreen()
            }
        }
    }
}

// 1. Define the Navigation Items (The "Model" for your screens)
sealed class NavigationItem(val route: String, val icon: ImageVector, val title: String) {
    object Discover : NavigationItem("discover", Icons.Filled.Search, "Discover")
    object Report : NavigationItem("report", Icons.Filled.Warning, "Report")
    object Profile : NavigationItem("profile", Icons.Filled.AccountCircle, "Profile")
}


// 2. The Main Screen Composable with the Scaffold
@Composable
fun MainScreen() {
    // This controller is the brain of the navigation. It keeps track of the back stack.
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { AppBottomNavigationBar(navController = navController) }
    ) { innerPadding ->
        // The NavHost is the main content area where your screens will be displayed.
        // The padding is applied to prevent content from being hidden by the bottom bar.
        AppNavHost(navController = navController, modifier = Modifier.padding(innerPadding))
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

    NavigationBar {
        // Get the current navigation route to determine which item is selected
        val currentRoute = currentRoute(navController)

        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(imageVector = item.icon, contentDescription = item.title) },
                label = { Text(text = item.title) },
                selected = currentRoute == item.route,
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
fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = NavigationItem.Discover.route, // The first screen to show
        modifier = modifier
    ) {
        composable(NavigationItem.Discover.route) {
            DiscoverScreen()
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


// --- Placeholder Screens ---

@Composable
fun DiscoverScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Discover Screen", fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ReportScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Report Screen", fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ProfileScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Profile Screen", fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}


// --- Preview ---
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    CampusIssueReporterTheme {
        MainScreen()
    }
}
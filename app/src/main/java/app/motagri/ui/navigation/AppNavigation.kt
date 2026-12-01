package app.motagri.ui.navigation
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.motagri.ui.auth.LoginScreen
import app.motagri.ui.home.HomeScreen
import app.motagri.ui.pos.SaleScreen

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "home") {
        composable("home") { HomeScreen(nav) }
        composable("sale") { SaleScreen() }
        composable("login") { LoginScreen(onDone = { nav.popBackStack() },
            onSkip = { nav.popBackStack() }) }
    }
}
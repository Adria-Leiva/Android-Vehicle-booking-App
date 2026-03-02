package cat.copernic.mobile.main.screens

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import cat.copernic.mobile.core.components.BottomNavigationBar
import cat.copernic.mobile.core.navigation.BottomNavGraph

// ----------------- HOME SCREEN (with Bottom Navigation) -----------------
@Composable
fun HomeScreen(
    navController: NavHostController,
    onLogout: () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                navController = navController,
                currentRoute = currentRoute
            )
        }
    ) { paddingValues ->
        BottomNavGraph(
            navController = navController,
            paddingValues = paddingValues,
            onLogout = onLogout
        )
    }
}
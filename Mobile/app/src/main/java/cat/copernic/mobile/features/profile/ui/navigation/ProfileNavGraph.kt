package cat.copernic.mobile.features.profile.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import cat.copernic.mobile.features.profile.ui.LogoutScreen

// ----------------- PROFILE ROUTES -----------------
object ProfileRoutes {
    const val EDIT = "profile_edit"
    const val LOGOUT = "profile_logout"
}

@Composable
fun ProfileNavGraph(
    navController: NavHostController,
    onLogout: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = ProfileRoutes.EDIT
    ) {
        // ----------------- EDIT PROFILE -----------------
        composable(ProfileRoutes.EDIT) {
            EditProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = { navController.navigate(ProfileRoutes.LOGOUT) }
            )
        }

        // ----------------- LOGOUT -----------------
        composable(ProfileRoutes.LOGOUT) {
            val viewModel: LoginViewModel = viewModel()
            LogoutScreen(
                viewModel = viewModel,
                onConfirm = {
                    viewModel.logout()
                    onLogout()
                },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}
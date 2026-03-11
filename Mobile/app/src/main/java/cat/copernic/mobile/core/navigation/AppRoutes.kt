package cat.copernic.mobile.core.navigation

/**
 * ------------------- APP ROUTES -------------------
 * Centralized route definitions for the entire application.
 * Contains all navigation destinations as constants to avoid hardcoded strings.
 */
object AppRoutes {
    // ------------------- AUTH ROUTES -------------------
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot"

    const val RESET_PASSWORD = "reset_password"

    // ------------------- HOME ROUTES -------------------
    const val HOME = "home"

    // ------------------- VEHICLES ROUTES -------------------
    const val VEHICLE_LIST = "vehicles"
    const val VEHICLE_DETAIL = "vehicle/{id}"
    fun vehicleDetail(id: String) = "vehicle/$id" // Function to create a vehicle detail with a specific ID

    // ------------------- RESERVATIONS ROUTES -------------------
    const val RESERVATIONS = "reservations"
    const val RESERVATION_DETAIL = "reservation_detail" // Ruta per anar al detall de la reserva

    // ------------------- PROFILE ROUTES -------------------
    const val EDIT_PROFILE = "edit_profile"

    //-------------------- LOG OUT ROUTES ------------------
    const val LOGOUT = "logout"
}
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

    // ------------------- VEHICLES ROUTES -------------------
    const val VEHICLE_LIST = "vehicles"
    // Aquesta ruta va bé (previ a implementar fer reserva)
    // const val VEHICLE_DETAIL = "vehicle/{id}"

    //Ruta modificada per passar les dates per fer la reserva
    const val VEHICLE_DETAIL = "vehicle/{id}/{start}/{end}"

    //Helper function to create a vehicle detail route with a specific ID.
    fun vehicleDetail(id: String) = "vehicle/$id"

    // ------------------- RESERVATIONS ROUTES -------------------
    const val RESERVATIONS = "reservations"
    const val RESERVATION_DETAIL = "reservation_detail" // Ruta per anar al detall de la reserva

    // ------------------- PROFILE ROUTES -------------------
    const val EDIT_PROFILE = "edit_profile"

    //-------------------- LOG OUT ROUTES ------------------
    const val LOGOUT = "logout"
}
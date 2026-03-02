package cat.copernic.mobile.core.navigation

object AppRoutes {
    // Auth
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot"

    // Home
    const val HOME = "home"

    // Vehicles
    const val VEHICLE_LIST = "vehicles"
    const val VEHICLE_DETAIL = "vehicle/{id}"
    fun vehicleDetail(id: String) = "vehicle/$id"

    const val RESERVATIONS = "reservations"

    // Profile
    const val EDIT_PROFILE = "edit_profile"
    const val PROFILE = "profile"
}
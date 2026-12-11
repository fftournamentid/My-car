package com.example.navigation

object Routes {
    // Launch & Role Selection
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val ROLE_SELECTION = "role_selection"

    // Customer Auth
    const val CUSTOMER_LOGIN = "customer_login"
    const val CUSTOMER_REGISTER = "customer_register"
    const val FORGOT_PASSWORD = "forgot_password"

    // Driver Auth & Shell (Part 2)
    const val DRIVER_LOGIN = "driver_login"
    const val DRIVER_REGISTER = "driver_register"
    const val DRIVER_SHELL = "driver_shell"
    const val DRIVER_TAB_HOME = "driver_home"
    const val DRIVER_TAB_BOOKINGS = "driver_bookings"
    const val DRIVER_TAB_SUBSCRIPTION = "driver_subscription"
    const val DRIVER_TAB_EARNINGS = "driver_earnings"
    const val DRIVER_TAB_PROFILE = "driver_profile"
    const val DRIVER_VEHICLE_REG = "driver_vehicle_registration"
    const val DRIVER_BOOKING_DETAIL = "driver_booking_detail/{bookingId}"
    const val DRIVER_CHAT_LIST = "driver_chat_list"
    const val DRIVER_CHAT_THREAD = "driver_chat_thread/{bookingId}"
    const val DRIVER_NOTIFICATIONS = "driver_notifications"

    // Admin Panel Shell & Sections (Part 3 — Hidden Auth Entry Only)
    const val ADMIN_SHELL = "admin_shell"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_CUSTOMERS = "admin_customers"
    const val ADMIN_DRIVERS = "admin_drivers"
    const val ADMIN_VEHICLES = "admin_vehicles"
    const val ADMIN_BOOKINGS = "admin_bookings"
    const val ADMIN_SUBSCRIPTIONS = "admin_subscriptions"
    const val ADMIN_PAYMENTS = "admin_payments"
    const val ADMIN_WHATSAPP = "admin_whatsapp"
    const val ADMIN_SUPPORT = "admin_support"
    const val ADMIN_NOTIFICATIONS = "admin_notifications"
    const val ADMIN_REPORTS = "admin_reports"
    const val ADMIN_SETTINGS = "admin_settings"

    // Customer Shell & Bottom Navigation Tabs (Part 1 — preserved)
    const val CUSTOMER_SHELL = "customer_shell"
    const val TAB_HOME = "customer_home"
    const val TAB_BOOKINGS = "customer_bookings"
    const val TAB_CHAT = "customer_chat"
    const val TAB_NOTIFICATIONS = "customer_notifications"
    const val TAB_PROFILE = "customer_profile"

    // Customer Feature Flows (Part 1 — preserved)
    const val VEHICLE_SEARCH = "vehicle_search"
    const val VEHICLE_DETAIL = "vehicle_detail/{vehicleId}"
    const val BOOKING_CONFIRM = "booking_confirm/{vehicleId}"
    const val BOOKING_PROGRESS = "booking_progress/{bookingId}"
    const val BOOKING_DETAIL = "booking_detail/{bookingId}"
    const val CHAT_THREAD = "chat_thread/{bookingId}"
    const val EDIT_PROFILE = "edit_profile"
    const val SETTINGS = "settings"
    const val HELP_SUPPORT = "help_support"

    fun vehicleDetail(vehicleId: String) = "vehicle_detail/$vehicleId"
    fun bookingConfirm(vehicleId: String) = "booking_confirm/$vehicleId"
    fun bookingProgress(bookingId: String) = "booking_progress/$bookingId"
    fun bookingDetail(bookingId: String) = "booking_detail/$bookingId"
    fun chatThread(bookingId: String) = "chat_thread/$bookingId"
    fun driverBookingDetail(bookingId: String) = "driver_booking_detail/$bookingId"
    fun driverChatThread(bookingId: String) = "driver_chat_thread/$bookingId"
}

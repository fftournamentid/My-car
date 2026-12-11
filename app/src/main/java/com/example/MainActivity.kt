package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.RedRouteDatabase
import com.example.data.model.InquiryStatus
import com.example.data.model.TicketStatus
import com.example.data.model.UserRole
import com.example.data.repository.RideRepository
import com.example.navigation.Routes
import com.example.ui.screens.admin.AdminBookingsScreen
import com.example.ui.screens.admin.AdminCustomersScreen
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.admin.AdminDriversScreen
import com.example.ui.screens.admin.AdminMainShell
import com.example.ui.screens.admin.AdminNotificationsScreen
import com.example.ui.screens.admin.AdminPaymentsScreen
import com.example.ui.screens.admin.AdminReportsScreen
import com.example.ui.screens.admin.AdminSettingsScreen
import com.example.ui.screens.admin.AdminSubscriptionsScreen
import com.example.ui.screens.admin.AdminSupportTicketsScreen
import com.example.ui.screens.admin.AdminVehiclesScreen
import com.example.ui.screens.admin.AdminWhatsAppInquiriesScreen
import com.example.ui.screens.auth.CustomerLoginScreen
import com.example.ui.screens.auth.CustomerRegisterScreen
import com.example.ui.screens.auth.ForgotPasswordScreen
import com.example.ui.screens.customer.BookingConfirmScreen
import com.example.ui.screens.customer.BookingDetailScreen
import com.example.ui.screens.customer.BookingProgressScreen
import com.example.ui.screens.customer.ChatListScreen
import com.example.ui.screens.customer.ChatThreadScreen
import com.example.ui.screens.customer.CustomerHomeScreen
import com.example.ui.screens.customer.CustomerMainShell
import com.example.ui.screens.customer.EditProfileScreen
import com.example.ui.screens.customer.HelpSupportScreen
import com.example.ui.screens.customer.MyBookingsScreen
import com.example.ui.screens.customer.NotificationsScreen
import com.example.ui.screens.customer.ProfileScreen
import com.example.ui.screens.customer.SettingsScreen
import com.example.ui.screens.customer.VehicleDetailScreen
import com.example.ui.screens.customer.VehicleSearchScreen
import com.example.ui.screens.driver.DriverBookingDetailScreen
import com.example.ui.screens.driver.DriverBookingsScreen
import com.example.ui.screens.driver.DriverChatListScreen
import com.example.ui.screens.driver.DriverChatThreadScreen
import com.example.ui.screens.driver.DriverEarningsScreen
import com.example.ui.screens.driver.DriverHomeScreen
import com.example.ui.screens.driver.DriverLoginScreen
import com.example.ui.screens.driver.DriverMainShell
import com.example.ui.screens.driver.DriverNotificationsScreen
import com.example.ui.screens.driver.DriverProfileScreen
import com.example.ui.screens.driver.DriverRegisterScreen
import com.example.ui.screens.driver.DriverSubscriptionScreen
import com.example.ui.screens.driver.DriverVehicleRegistrationScreen
import com.example.ui.screens.onboarding.RoleSelectionScreen
import com.example.ui.screens.onboarding.SplashScreen
import com.example.ui.screens.onboarding.WelcomeScreen
import com.example.ui.theme.RedRouteTheme
import com.example.ui.viewmodel.RedRouteViewModel
import com.example.ui.viewmodel.RedRouteViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = RedRouteDatabase.getInstance(applicationContext)
        val repository = RideRepository(database.redRouteDao())

        setContent {
            RedRouteTheme {
                val appViewModel: RedRouteViewModel = viewModel(
                    factory = RedRouteViewModelFactory(repository)
                )
                RedRouteApp(viewModel = appViewModel)
            }
        }
    }
}

@Composable
fun RedRouteApp(viewModel: RedRouteViewModel) {
    val navController = rememberNavController()

    val authState by viewModel.authUiState.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val adminSettings by viewModel.adminSettings.collectAsStateWithLifecycle()

    // Customer Mode State (Part 1 — preserved)
    val activeCustomer by viewModel.activeCustomer.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val eligibleVehicles by viewModel.eligibleVehicles.collectAsStateWithLifecycle()
    val allEligibleVehicles by viewModel.allEligibleVehiclesUnfiltered.collectAsStateWithLifecycle()
    val bookings by viewModel.customerBookings.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val tickets by viewModel.supportTickets.collectAsStateWithLifecycle()

    // Driver Mode State (Part 2 — preserved)
    val activeDriver by viewModel.activeDriver.collectAsStateWithLifecycle()
    val activeDriverVehicle by viewModel.activeDriverVehicle.collectAsStateWithLifecycle()
    val driverSubscriptions by viewModel.driverSubscriptions.collectAsStateWithLifecycle()
    val driverVisibility by viewModel.driverVisibilityStatus.collectAsStateWithLifecycle()
    val driverBookings by viewModel.driverBookings.collectAsStateWithLifecycle()
    val driverEarnings by viewModel.driverEarningsSummary.collectAsStateWithLifecycle()
    val driverPayments by viewModel.driverPayments.collectAsStateWithLifecycle()
    val driverConversations by viewModel.driverConversations.collectAsStateWithLifecycle()
    val driverFeedback by viewModel.driverFeedbackMessage.collectAsStateWithLifecycle()

    // Admin Mode State (Part 3 — RBAC scoped)
    val adminStats by viewModel.adminDashboardStats.collectAsStateWithLifecycle()
    val adminCustomers by viewModel.adminCustomers.collectAsStateWithLifecycle()
    val adminDrivers by viewModel.adminDrivers.collectAsStateWithLifecycle()
    val adminVehicles by viewModel.adminVehicles.collectAsStateWithLifecycle()
    val adminBookings by viewModel.adminBookings.collectAsStateWithLifecycle()
    val adminSubscriptions by viewModel.adminSubscriptions.collectAsStateWithLifecycle()
    val adminPayments by viewModel.adminPayments.collectAsStateWithLifecycle()
    val adminInquiries by viewModel.adminWhatsAppInquiries.collectAsStateWithLifecycle()
    val adminTickets by viewModel.adminSupportTickets.collectAsStateWithLifecycle()
    val adminNotifLogs by viewModel.adminNotificationLogs.collectAsStateWithLifecycle()
    val adminReports by viewModel.adminReportsSummary.collectAsStateWithLifecycle()
    val adminTargetUsers by viewModel.adminTargetUsers.collectAsStateWithLifecycle()
    val adminFeedback by viewModel.adminFeedbackMessage.collectAsStateWithLifecycle()

    var selectedCustomerTab by rememberSaveable { mutableStateOf(Routes.TAB_HOME) }
    var selectedDriverTab by rememberSaveable { mutableStateOf(Routes.DRIVER_TAB_HOME) }
    var selectedAdminSection by rememberSaveable { mutableStateOf(Routes.ADMIN_DASHBOARD) }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                isSeeded = authState.isSeeded,
                session = session,
                appDisplayName = adminSettings.appName,
                onNavigateToWelcome = {
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToRoleSelection = {
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToCustomerHome = {
                    selectedCustomerTab = Routes.TAB_HOME
                    navController.navigate(Routes.CUSTOMER_SHELL) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToDriverHome = {
                    selectedDriverTab = Routes.DRIVER_TAB_HOME
                    navController.navigate(Routes.DRIVER_SHELL) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToAdminDashboard = {
                    selectedAdminSection = Routes.ADMIN_DASHBOARD
                    navController.navigate(Routes.ADMIN_SHELL) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.WELCOME) {
            WelcomeScreen(
                onGetStarted = {
                    viewModel.markWelcomeSeen()
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }

        // Initial Login / Role Selection shows ONLY Customer and Driver (NO visible Admin option)
        composable(Routes.ROLE_SELECTION) {
            RoleSelectionScreen(
                onContinueCustomer = { navController.navigate(Routes.CUSTOMER_LOGIN) },
                onContinueDriver = { navController.navigate(Routes.DRIVER_LOGIN) }
            )
        }

        // ==================== CUSTOMER AUTH & SHELL (PART 1 — PRESERVED + HIDDEN ADMIN HOOK) ====================

        composable(Routes.CUSTOMER_LOGIN) {
            CustomerLoginScreen(
                authState = authState,
                onLogin = { email, password ->
                    viewModel.loginCustomer(email, password) { role ->
                        if (role == UserRole.ADMIN) {
                            selectedAdminSection = Routes.ADMIN_DASHBOARD
                            navController.navigate(Routes.ADMIN_SHELL) {
                                popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                            }
                        } else {
                            selectedCustomerTab = Routes.TAB_HOME
                            navController.navigate(Routes.CUSTOMER_SHELL) {
                                popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                            }
                        }
                    }
                },
                onCreateAccount = { navController.navigate(Routes.CUSTOMER_REGISTER) },
                onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onBack = { navController.popBackStack() },
                onClearMessages = { viewModel.clearAuthMessages() }
            )
        }

        composable(Routes.CUSTOMER_REGISTER) {
            CustomerRegisterScreen(
                authState = authState,
                onRegister = { name, email, phone, password ->
                    viewModel.registerCustomer(name, email, phone, password) {
                        selectedCustomerTab = Routes.TAB_HOME
                        navController.navigate(Routes.CUSTOMER_SHELL) {
                            popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                        }
                    }
                },
                onBackToLogin = { navController.popBackStack() },
                onClearMessages = { viewModel.clearAuthMessages() }
            )
        }

        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                authState = authState,
                onSendReset = { email -> viewModel.simulateForgotPassword(email) },
                onBack = { navController.popBackStack() },
                onClearMessages = { viewModel.clearAuthMessages() }
            )
        }

        composable(Routes.CUSTOMER_SHELL) {
            if (session.activeRole != UserRole.CUSTOMER || session.activeUserId == null) {
                LaunchedEffect(session.activeRole, session.activeUserId) {
                    val destination = when (session.activeRole) {
                        UserRole.ADMIN -> Routes.ADMIN_SHELL
                        UserRole.DRIVER -> Routes.DRIVER_SHELL
                        else -> Routes.ROLE_SELECTION
                    }
                    navController.navigate(destination) {
                        popUpTo(0) { inclusive = true }
                    }
                }
                return@composable
            }

            if (selectedCustomerTab != Routes.TAB_HOME) {
                BackHandler { selectedCustomerTab = Routes.TAB_HOME }
            }
            val unreadChats = conversations.sumOf { it.unreadCount }
            val unreadAlerts = notifications.count { !it.isRead }

            CustomerMainShell(
                selectedTabRoute = selectedCustomerTab,
                unreadMessagesCount = unreadChats,
                unreadNotificationsCount = unreadAlerts,
                onSelectTab = { selectedCustomerTab = it }
            ) {
                when (selectedCustomerTab) {
                    Routes.TAB_HOME -> CustomerHomeScreen(
                        customer = activeCustomer,
                        searchState = searchState,
                        bookings = bookings,
                        onPickupChange = { viewModel.updatePickup(it) },
                        onDestinationChange = { viewModel.updateDestination(it) },
                        onSwapLocations = { viewModel.swapLocations() },
                        onSearchVehicles = { category ->
                            viewModel.selectCategory(category)
                            navController.navigate(Routes.VEHICLE_SEARCH)
                        },
                        onOpenProfile = { selectedCustomerTab = Routes.TAB_PROFILE },
                        onOpenBookings = { selectedCustomerTab = Routes.TAB_BOOKINGS },
                        onOpenBookingDetail = { id -> navController.navigate(Routes.bookingDetail(id)) },
                        onOpenBookingProgress = { id -> navController.navigate(Routes.bookingProgress(id)) },
                        onOpenHelpSupport = { navController.navigate(Routes.HELP_SUPPORT) }
                    )

                    Routes.TAB_BOOKINGS -> MyBookingsScreen(
                        bookings = bookings,
                        onOpenProgress = { id -> navController.navigate(Routes.bookingProgress(id)) },
                        onOpenDetails = { id -> navController.navigate(Routes.bookingDetail(id)) },
                        onOpenChat = { id -> navController.navigate(Routes.chatThread(id)) },
                        onBookNewRide = {
                            viewModel.selectCategory(null)
                            navController.navigate(Routes.VEHICLE_SEARCH)
                        }
                    )

                    Routes.TAB_CHAT -> ChatListScreen(
                        conversations = conversations,
                        onOpenThread = { bookingId -> navController.navigate(Routes.chatThread(bookingId)) }
                    )

                    Routes.TAB_NOTIFICATIONS -> NotificationsScreen(
                        notifications = notifications,
                        onNotificationClick = { notif ->
                            viewModel.markNotificationRead(notif.id)
                            notif.relatedBookingId?.let { id ->
                                navController.navigate(Routes.bookingDetail(id))
                            }
                        },
                        onMarkAllRead = { viewModel.markAllNotificationsRead() }
                    )

                    Routes.TAB_PROFILE -> ProfileScreen(
                        customer = activeCustomer,
                        bookings = bookings,
                        onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenHelpSupport = { navController.navigate(Routes.HELP_SUPPORT) },
                        onLogout = {
                            viewModel.logout {
                                navController.navigate(Routes.ROLE_SELECTION) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }
        }

        composable(Routes.VEHICLE_SEARCH) {
            VehicleSearchScreen(
                searchState = searchState,
                vehicles = eligibleVehicles,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                onCategorySelected = { viewModel.selectCategory(it) },
                onToggleAcOnly = { viewModel.toggleAcOnly() },
                onSortSelected = { viewModel.updateSortOption(it) },
                onVehicleClick = { id -> navController.navigate(Routes.vehicleDetail(id)) },
                onQuickBook = { id -> navController.navigate(Routes.bookingConfirm(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.VEHICLE_DETAIL,
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId").orEmpty()
            val item = allEligibleVehicles.find { it.vehicle.id == vehicleId }
            VehicleDetailScreen(
                item = item,
                pickup = searchState.pickup,
                destination = searchState.destination,
                onContinueToBook = { navController.navigate(Routes.bookingConfirm(vehicleId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.BOOKING_CONFIRM,
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId").orEmpty()
            val item = allEligibleVehicles.find { it.vehicle.id == vehicleId }
            BookingConfirmScreen(
                item = item,
                pickup = searchState.pickup,
                destination = searchState.destination,
                onPickupChange = { viewModel.updatePickup(it) },
                onDestinationChange = { viewModel.updateDestination(it) },
                onConfirmBooking = { paymentMethod, promoCode ->
                    if (item != null) {
                        viewModel.createBooking(item, paymentMethod, promoCode) { bookingId ->
                            navController.navigate(Routes.bookingProgress(bookingId)) {
                                popUpTo(Routes.CUSTOMER_SHELL) { inclusive = false }
                            }
                        }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.BOOKING_PROGRESS,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getString("bookingId").orEmpty()
            val bundle by viewModel.observeBookingBundle(bookingId)
                .collectAsStateWithLifecycle(initialValue = null)
            BookingProgressScreen(
                bundle = bundle,
                onAdvanceStep = { viewModel.advanceBookingStepManually(bookingId) },
                onCancelBooking = { reason -> viewModel.cancelBooking(bookingId, reason) },
                onChatDriver = { id -> navController.navigate(Routes.chatThread(id)) },
                onSubmitRating = { stars, review -> viewModel.submitRatingAndReview(bookingId, stars, review) },
                onBackToHome = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.BOOKING_DETAIL,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getString("bookingId").orEmpty()
            val bundle by viewModel.observeBookingBundle(bookingId)
                .collectAsStateWithLifecycle(initialValue = null)
            BookingDetailScreen(
                bundle = bundle,
                onOpenLiveProgress = { id -> navController.navigate(Routes.bookingProgress(id)) },
                onOpenChat = { id -> navController.navigate(Routes.chatThread(id)) },
                onCancelBooking = { reason -> viewModel.cancelBooking(bookingId, reason) },
                onSubmitRating = { stars, review -> viewModel.submitRatingAndReview(bookingId, stars, review) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.CHAT_THREAD,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getString("bookingId").orEmpty()
            val bundle by viewModel.observeBookingBundle(bookingId)
                .collectAsStateWithLifecycle(initialValue = null)
            val messages by viewModel.observeMessages(bookingId)
                .collectAsStateWithLifecycle(initialValue = emptyList())
            ChatThreadScreen(
                bundle = bundle,
                messages = messages,
                onSendMessage = { text ->
                    bundle?.driver?.let { driver ->
                        viewModel.sendChatMessage(bookingId, driver, text)
                    }
                },
                onMarkRead = { viewModel.markConversationRead(bookingId) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(
                customer = activeCustomer,
                onSave = { name, phone, home, work ->
                    viewModel.updateCustomerProfile(name, phone, home, work) {
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                session = session,
                onUpdateSettings = { push, promo, autoAdvance ->
                    viewModel.updateSettings(push, promo, autoAdvance)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HELP_SUPPORT) {
            HelpSupportScreen(
                tickets = tickets,
                onSubmitTicket = { bookingRef, subject, desc ->
                    viewModel.submitSupportTicket(bookingRef, subject, desc) {}
                },
                onBack = { navController.popBackStack() }
            )
        }

        // ==================== DRIVER AUTH & SHELL (PART 2) ====================

        composable(Routes.DRIVER_LOGIN) {
            DriverLoginScreen(
                authState = authState,
                onLogin = { email, password ->
                    viewModel.loginDriver(email, password) { role ->
                        if (role == UserRole.ADMIN) {
                            selectedAdminSection = Routes.ADMIN_DASHBOARD
                            navController.navigate(Routes.ADMIN_SHELL) {
                                popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                            }
                        } else {
                            selectedDriverTab = Routes.DRIVER_TAB_HOME
                            navController.navigate(Routes.DRIVER_SHELL) {
                                popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                            }
                        }
                    }
                },
                onRegisterDriver = { navController.navigate(Routes.DRIVER_REGISTER) },
                onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onBack = { navController.popBackStack() },
                onClearMessages = { viewModel.clearAuthMessages() }
            )
        }

        composable(Routes.DRIVER_REGISTER) {
            DriverRegisterScreen(
                authState = authState,
                onRegister = { fullName, email, password, phone, address, photoTag ->
                    viewModel.registerDriver(fullName, email, password, phone, address, photoTag) {
                        selectedDriverTab = Routes.DRIVER_TAB_HOME
                        navController.navigate(Routes.DRIVER_SHELL) {
                            popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                        }
                    }
                },
                onBack = { navController.popBackStack() },
                onClearMessages = { viewModel.clearAuthMessages() }
            )
        }

        composable(Routes.DRIVER_SHELL) {
            if (session.activeRole != UserRole.DRIVER || session.activeUserId == null) {
                LaunchedEffect(session.activeRole, session.activeUserId) {
                    val destination = when (session.activeRole) {
                        UserRole.ADMIN -> Routes.ADMIN_SHELL
                        UserRole.CUSTOMER -> Routes.CUSTOMER_SHELL
                        else -> Routes.ROLE_SELECTION
                    }
                    navController.navigate(destination) {
                        popUpTo(0) { inclusive = true }
                    }
                }
                return@composable
            }

            if (selectedDriverTab != Routes.DRIVER_TAB_HOME) {
                BackHandler { selectedDriverTab = Routes.DRIVER_TAB_HOME }
            }
            val unreadDriverChats = driverConversations.sumOf { it.unreadCount }
            val unreadDriverAlerts = notifications.count { !it.isRead }
            val activeSub = driverSubscriptions.firstOrNull { it.isCurrentlyValid() }

            DriverMainShell(
                selectedTabRoute = selectedDriverTab,
                pendingRequestsCount = driverEarnings.pendingRequestsCount,
                feedbackMessage = driverFeedback,
                onClearFeedback = { viewModel.clearDriverFeedback() },
                onSelectTab = { selectedDriverTab = it }
            ) {
                when (selectedDriverTab) {
                    Routes.DRIVER_TAB_HOME -> DriverHomeScreen(
                        driver = activeDriver,
                        vehicle = activeDriverVehicle,
                        activeSubscription = activeSub,
                        visibilityStatus = driverVisibility,
                        earningsSummary = driverEarnings,
                        bookings = driverBookings,
                        unreadChatsCount = unreadDriverChats,
                        unreadNotificationsCount = unreadDriverAlerts,
                        onToggleOnline = { online -> viewModel.toggleDriverOnline(online) },
                        onAcceptBooking = { id -> viewModel.driverAcceptBooking(id) },
                        onRejectBooking = { id -> viewModel.driverRejectBooking(id) },
                        onOpenBookingDetail = { id -> navController.navigate(Routes.driverBookingDetail(id)) },
                        onOpenBookingsTab = { selectedDriverTab = Routes.DRIVER_TAB_BOOKINGS },
                        onOpenSubscriptionTab = { selectedDriverTab = Routes.DRIVER_TAB_SUBSCRIPTION },
                        onOpenVehicleReg = { navController.navigate(Routes.DRIVER_VEHICLE_REG) },
                        onOpenChatList = { navController.navigate(Routes.DRIVER_CHAT_LIST) },
                        onOpenNotifications = { navController.navigate(Routes.DRIVER_NOTIFICATIONS) }
                    )

                    Routes.DRIVER_TAB_BOOKINGS -> DriverBookingsScreen(
                        bookings = driverBookings,
                        onAccept = { id -> viewModel.driverAcceptBooking(id) },
                        onReject = { id -> viewModel.driverRejectBooking(id) },
                        onMarkArriving = { id -> viewModel.driverMarkArriving(id) },
                        onStartTrip = { id -> viewModel.driverStartTrip(id) },
                        onCompleteTrip = { id -> viewModel.driverCompleteTrip(id) },
                        onCancelTrip = { id, reason -> viewModel.driverCancelTrip(id, reason) },
                        onOpenDetail = { id -> navController.navigate(Routes.driverBookingDetail(id)) },
                        onOpenChat = { id -> navController.navigate(Routes.driverChatThread(id)) }
                    )

                    Routes.DRIVER_TAB_SUBSCRIPTION -> DriverSubscriptionScreen(
                        subscriptions = driverSubscriptions,
                        visibilityStatus = driverVisibility,
                        monthlyPrice = adminSettings.monthlySubscriptionPrice,
                        quarterlyPrice = adminSettings.quarterlySubscriptionPrice,
                        onPurchasePlan = { plan, method, onDone ->
                            viewModel.purchaseDriverSubscription(plan, method, onDone)
                        },
                        onSimulateExpiry = { viewModel.simulateDriverSubscriptionExpiry() }
                    )

                    Routes.DRIVER_TAB_EARNINGS -> DriverEarningsScreen(
                        summary = driverEarnings,
                        bookings = driverBookings,
                        payments = driverPayments,
                        onOpenBookingDetail = { id -> navController.navigate(Routes.driverBookingDetail(id)) }
                    )

                    Routes.DRIVER_TAB_PROFILE -> DriverProfileScreen(
                        driver = activeDriver,
                        vehicle = activeDriverVehicle,
                        onOpenVehicleReg = { navController.navigate(Routes.DRIVER_VEHICLE_REG) },
                        onOpenSubscription = { selectedDriverTab = Routes.DRIVER_TAB_SUBSCRIPTION },
                        onOpenChatList = { navController.navigate(Routes.DRIVER_CHAT_LIST) },
                        onOpenNotifications = { navController.navigate(Routes.DRIVER_NOTIFICATIONS) },
                        onLogout = {
                            viewModel.logout {
                                navController.navigate(Routes.ROLE_SELECTION) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }
        }

        composable(Routes.DRIVER_VEHICLE_REG) {
            DriverVehicleRegistrationScreen(
                driver = activeDriver,
                vehicle = activeDriverVehicle,
                onSave = { name, phone, addr, cat, model, num, color, photoTag, dl, rc, ins, dlDoc, rcDoc, insDoc ->
                    viewModel.updateDriverProfileAndVehicle(
                        name, phone, addr, cat, model, num, color, photoTag, dl, rc, ins, dlDoc, rcDoc, insDoc
                    ) {
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DRIVER_BOOKING_DETAIL,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getString("bookingId").orEmpty()
            val bundle by viewModel.observeBookingBundle(bookingId)
                .collectAsStateWithLifecycle(initialValue = null)
            DriverBookingDetailScreen(
                bundle = bundle,
                onAccept = { viewModel.driverAcceptBooking(bookingId) },
                onReject = { viewModel.driverRejectBooking(bookingId) },
                onMarkArriving = { viewModel.driverMarkArriving(bookingId) },
                onStartTrip = { viewModel.driverStartTrip(bookingId) },
                onCompleteTrip = { viewModel.driverCompleteTrip(bookingId) },
                onCancelTrip = { reason -> viewModel.driverCancelTrip(bookingId, reason) },
                onChatCustomer = { navController.navigate(Routes.driverChatThread(bookingId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DRIVER_CHAT_LIST) {
            DriverChatListScreen(
                conversations = driverConversations,
                onOpenThread = { bookingId -> navController.navigate(Routes.driverChatThread(bookingId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DRIVER_CHAT_THREAD,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getString("bookingId").orEmpty()
            val bundle by viewModel.observeBookingBundle(bookingId)
                .collectAsStateWithLifecycle(initialValue = null)
            val messages by viewModel.observeMessages(bookingId)
                .collectAsStateWithLifecycle(initialValue = emptyList())
            DriverChatThreadScreen(
                bundle = bundle,
                messages = messages,
                onSendMessage = { text ->
                    bundle?.customer?.let { customer ->
                        viewModel.sendDriverChatMessage(bookingId, customer, text)
                    }
                },
                onMarkRead = { viewModel.markConversationRead(bookingId) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DRIVER_NOTIFICATIONS) {
            DriverNotificationsScreen(
                notifications = notifications,
                onNotificationClick = { notif ->
                    viewModel.markNotificationRead(notif.id)
                    notif.relatedBookingId?.let { id ->
                        navController.navigate(Routes.driverBookingDetail(id))
                    }
                },
                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                onBack = { navController.popBackStack() }
            )
        }

        // ==================== ADMIN PANEL SHELL (PART 3 — HIDDEN & RBAC PROTECTED) ====================

        composable(Routes.ADMIN_SHELL) {
            if (session.activeRole != UserRole.ADMIN || session.activeUserId == null) {
                LaunchedEffect(session.activeRole, session.activeUserId) {
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(0) { inclusive = true }
                    }
                }
                return@composable
            }

            if (selectedAdminSection != Routes.ADMIN_DASHBOARD) {
                BackHandler { selectedAdminSection = Routes.ADMIN_DASHBOARD }
            }

            val pendingInquiriesCount = adminInquiries.count { it.status == InquiryStatus.PENDING }
            val openTicketsCount = adminTickets.count { it.status != TicketStatus.RESOLVED }

            val handleAdminLogout: () -> Unit = {
                viewModel.logout {
                    selectedAdminSection = Routes.ADMIN_DASHBOARD
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }

            AdminMainShell(
                appName = adminSettings.appName,
                selectedSectionRoute = selectedAdminSection,
                pendingDriversCount = adminStats.pendingDriverApprovals,
                pendingInquiriesCount = pendingInquiriesCount,
                openTicketsCount = openTicketsCount,
                feedbackMessage = adminFeedback,
                onClearFeedback = { viewModel.clearAdminFeedback() },
                onSelectSection = { selectedAdminSection = it },
                onLogout = handleAdminLogout
            ) {
                when (selectedAdminSection) {
                    Routes.ADMIN_DASHBOARD -> AdminDashboardScreen(
                        stats = adminStats,
                        pendingInquiriesCount = pendingInquiriesCount,
                        openTicketsCount = openTicketsCount,
                        onNavigateSection = { selectedAdminSection = it }
                    )

                    Routes.ADMIN_CUSTOMERS -> AdminCustomersScreen(
                        customers = adminCustomers,
                        onToggleCustomerActive = { userId, active ->
                            viewModel.adminToggleCustomerActive(userId, active)
                        }
                    )

                    Routes.ADMIN_DRIVERS -> AdminDriversScreen(
                        drivers = adminDrivers,
                        onApproveDriver = { driverId -> viewModel.adminApproveDriver(driverId) },
                        onRejectDriver = { driverId, reason -> viewModel.adminRejectDriver(driverId, reason) },
                        onSetDriverActive = { driverId, active -> viewModel.adminSetDriverActive(driverId, active) }
                    )

                    Routes.ADMIN_VEHICLES -> AdminVehiclesScreen(
                        vehicles = adminVehicles,
                        onSetVerification = { vehicleId, status ->
                            viewModel.adminSetVehicleVerification(vehicleId, status)
                        },
                        onToggleListing = { vehicleId, available ->
                            viewModel.adminToggleVehicleListing(vehicleId, available)
                        },
                        onEditVehicle = { id, category, make, model, color, regNo, rcNo, insNo, ac ->
                            viewModel.adminEditVehicle(id, category, make, model, color, regNo, rcNo, insNo, ac)
                        }
                    )

                    Routes.ADMIN_BOOKINGS -> AdminBookingsScreen(
                        bookings = adminBookings,
                        onUpdateBookingStatus = { bookingId, status, reason ->
                            viewModel.adminUpdateBookingStatus(bookingId, status, reason)
                        }
                    )

                    Routes.ADMIN_SUBSCRIPTIONS -> AdminSubscriptionsScreen(
                        subscriptions = adminSubscriptions,
                        drivers = adminDrivers,
                        settings = adminSettings,
                        onActivatePlan = { driverId, plan ->
                            viewModel.adminActivateSubscription(driverId, plan)
                        },
                        onDeactivateSubscription = { subId ->
                            viewModel.adminDeactivateSubscription(subId)
                        },
                        onExtendSubscription = { subId, days ->
                            viewModel.adminExtendSubscription(subId, days)
                        }
                    )

                    Routes.ADMIN_PAYMENTS -> AdminPaymentsScreen(
                        payments = adminPayments
                    )

                    Routes.ADMIN_WHATSAPP -> AdminWhatsAppInquiriesScreen(
                        inquiries = adminInquiries,
                        whatsappBusinessNumber = adminSettings.whatsappSupportNumber,
                        onUpdateInquiry = { id, status, note ->
                            viewModel.adminUpdateInquiry(id, status, note)
                        }
                    )

                    Routes.ADMIN_SUPPORT -> AdminSupportTicketsScreen(
                        tickets = adminTickets,
                        onUpdateTicket = { ticketId, status, response ->
                            viewModel.adminUpdateTicket(ticketId, status, response)
                        }
                    )

                    Routes.ADMIN_NOTIFICATIONS -> AdminNotificationsScreen(
                        users = adminTargetUsers,
                        logs = adminNotifLogs,
                        onSendNotification = { audienceMode, userId, title, msg ->
                            viewModel.adminSendNotification(audienceMode, userId, title, msg)
                        }
                    )

                    Routes.ADMIN_REPORTS -> AdminReportsScreen(
                        reports = adminReports
                    )

                    Routes.ADMIN_SETTINGS -> AdminSettingsScreen(
                        settings = adminSettings,
                        onSaveSettings = { updated -> viewModel.adminSaveSettings(updated) },
                        onLogout = handleAdminLogout
                    )
                }
            }
        }
    }
}

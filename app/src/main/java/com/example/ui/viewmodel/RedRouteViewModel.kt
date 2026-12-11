package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DemoSeedData
import com.example.data.model.AdminDashboardStats
import com.example.data.model.AdminNotificationLog
import com.example.data.model.AdminReportsSummary
import com.example.data.model.AdminSettings
import com.example.data.model.AppNotification
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.BookingStatus
import com.example.data.model.ChatConversationSummary
import com.example.data.model.Customer
import com.example.data.model.CustomerAdminBundle
import com.example.data.model.Driver
import com.example.data.model.DriverAdminBundle
import com.example.data.model.DriverEarningsSummary
import com.example.data.model.InquiryStatus
import com.example.data.model.Message
import com.example.data.model.Payment
import com.example.data.model.PaymentAdminBundle
import com.example.data.model.Subscription
import com.example.data.model.SubscriptionAdminBundle
import com.example.data.model.SubscriptionPlan
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.model.Vehicle
import com.example.data.model.VehicleAdminBundle
import com.example.data.model.VehicleCategory
import com.example.data.model.VehicleWithDriver
import com.example.data.model.VerificationStatus
import com.example.data.model.WhatsAppInquiry
import com.example.data.repository.AuthResult
import com.example.data.repository.RideRepository
import com.example.data.repository.VisibilityAccessStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VehicleSortOption(val label: String) {
    RECOMMENDED("Recommended"),
    LOWEST_FARE("Lowest Fare"),
    FASTEST_ETA("Fastest ETA"),
    TOP_RATED("Top Rated")
}

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSeeded: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

data class SearchFilterState(
    val pickup: String = DemoSeedData.pickupSuggestions.first(),
    val destination: String = DemoSeedData.popularDestinations.first().name,
    val selectedCategory: VehicleCategory? = null,
    val query: String = "",
    val acOnly: Boolean = false,
    val sortOption: VehicleSortOption = VehicleSortOption.RECOMMENDED
)

@OptIn(ExperimentalCoroutinesApi::class)
class RedRouteViewModel(
    private val repository: RideRepository
) : ViewModel() {

    private val _authUiState = MutableStateFlow(AuthUiState())
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    private val _driverFeedbackMessage = MutableStateFlow<String?>(null)
    val driverFeedbackMessage: StateFlow<String?> = _driverFeedbackMessage.asStateFlow()

    private val _adminFeedbackMessage = MutableStateFlow<String?>(null)
    val adminFeedbackMessage: StateFlow<String?> = _adminFeedbackMessage.asStateFlow()

    val session: StateFlow<UserSession> = repository.session.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSession()
    )

    val adminSettings: StateFlow<AdminSettings> = repository.admin.adminSettings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DemoSeedData.defaultAdminSettings
    )

    // ==================== CUSTOMER STATE (PART 1 — PRESERVED) ====================

    val activeCustomer: StateFlow<Customer?> = session
        .flatMapLatest { s ->
            val uid = s.activeUserId
            if (uid != null && s.activeRole == UserRole.CUSTOMER) repository.observeCustomerForUser(uid) else flowOf(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _searchState = MutableStateFlow(SearchFilterState())
    val searchState: StateFlow<SearchFilterState> = _searchState.asStateFlow()

    val eligibleVehicles: StateFlow<List<VehicleWithDriver>> = _searchState
        .flatMapLatest { filter ->
            repository.observeEligibleVehicles(filter.pickup, filter.destination)
                .combine(_searchState) { list, state ->
                    val filtered = list.filter { item ->
                        val catMatch = state.selectedCategory == null || item.vehicle.category == state.selectedCategory
                        val acMatch = !state.acOnly || item.vehicle.acAvailable
                        val q = state.query.trim()
                        val queryMatch = q.isEmpty() ||
                            item.driver.fullName.contains(q, ignoreCase = true) ||
                            item.vehicle.make.contains(q, ignoreCase = true) ||
                            item.vehicle.model.contains(q, ignoreCase = true) ||
                            item.vehicle.registrationNumber.contains(q, ignoreCase = true) ||
                            item.vehicle.category.displayName.contains(q, ignoreCase = true)
                        catMatch && acMatch && queryMatch
                    }
                    when (state.sortOption) {
                        VehicleSortOption.RECOMMENDED -> filtered.sortedWith(
                            compareBy<VehicleWithDriver> { it.vehicle.etaMinutes }
                                .thenByDescending { it.driver.rating }
                        )
                        VehicleSortOption.LOWEST_FARE -> filtered.sortedBy { it.estimatedFare }
                        VehicleSortOption.FASTEST_ETA -> filtered.sortedBy { it.vehicle.etaMinutes }
                        VehicleSortOption.TOP_RATED -> filtered.sortedByDescending { it.driver.rating }
                    }
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allEligibleVehiclesUnfiltered: StateFlow<List<VehicleWithDriver>> = _searchState
        .flatMapLatest { filter ->
            repository.observeEligibleVehicles(filter.pickup, filter.destination)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val customerBookings: StateFlow<List<BookingDetailsBundle>> = activeCustomer
        .flatMapLatest { customer ->
            if (customer != null) repository.observeBookingsForCustomer(customer.id) else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val conversations: StateFlow<List<ChatConversationSummary>> = activeCustomer
        .flatMapLatest { customer ->
            if (customer != null) {
                repository.observeConversationsForCustomer(customer.id, customer.userId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val notifications: StateFlow<List<AppNotification>> = session
        .flatMapLatest { s ->
            val uid = s.activeUserId
            if (uid != null) repository.observeNotifications(uid) else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val supportTickets: StateFlow<List<SupportTicket>> = session
        .flatMapLatest { s ->
            val uid = s.activeUserId
            if (uid != null) repository.observeSupportTickets(uid) else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ==================== DRIVER STATE (PART 2) ====================

    val activeDriver: StateFlow<Driver?> = session
        .flatMapLatest { s ->
            val uid = s.activeUserId
            if (uid != null && s.activeRole == UserRole.DRIVER) repository.observeDriverForUser(uid) else flowOf(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val activeDriverVehicle: StateFlow<Vehicle?> = activeDriver
        .flatMapLatest { drv ->
            if (drv != null) repository.observeVehicleForDriver(drv.id) else flowOf(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val driverSubscriptions: StateFlow<List<Subscription>> = activeDriver
        .flatMapLatest { drv ->
            if (drv != null) repository.observeSubscriptionsForDriver(drv.id) else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val driverVisibilityStatus: StateFlow<VisibilityAccessStatus> = combine(
        activeDriver,
        activeDriverVehicle,
        driverSubscriptions
    ) { drv, veh, subs ->
        repository.evaluateDriverVisibility(drv, veh, subs)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VisibilityAccessStatus()
    )

    val driverBookings: StateFlow<List<BookingDetailsBundle>> = activeDriver
        .flatMapLatest { drv ->
            if (drv != null) repository.observeBookingsForDriver(drv.id) else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val driverEarningsSummary: StateFlow<DriverEarningsSummary> = activeDriver
        .flatMapLatest { drv ->
            if (drv != null) repository.observeDriverEarningsSummary(drv.id) else flowOf(DriverEarningsSummary())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DriverEarningsSummary()
        )

    val driverPayments: StateFlow<List<Payment>> = activeDriver
        .flatMapLatest { drv ->
            if (drv != null) repository.observePaymentsForDriver(drv.id) else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val driverConversations: StateFlow<List<ChatConversationSummary>> = activeDriver
        .flatMapLatest { drv ->
            if (drv != null) repository.observeConversationsForDriver(drv.id) else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ==================== ADMIN STATE (PART 3 — RBAC SCOPED) ====================

    val adminDashboardStats: StateFlow<AdminDashboardStats> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.observeDashboardStats() else flowOf(AdminDashboardStats())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminDashboardStats())

    val adminCustomers: StateFlow<List<CustomerAdminBundle>> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.observeCustomerBundles() else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminDrivers: StateFlow<List<DriverAdminBundle>> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.observeDriverBundles() else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminVehicles: StateFlow<List<VehicleAdminBundle>> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.observeVehicleBundles() else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminBookings: StateFlow<List<BookingDetailsBundle>> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.observeAllBookingBundles() else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminSubscriptions: StateFlow<List<SubscriptionAdminBundle>> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.observeSubscriptionBundles() else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminPayments: StateFlow<List<PaymentAdminBundle>> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.observePaymentBundles() else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminWhatsAppInquiries: StateFlow<List<WhatsAppInquiry>> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.whatsAppInquiries else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminSupportTickets: StateFlow<List<SupportTicket>> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.allSupportTickets else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminNotificationLogs: StateFlow<List<AdminNotificationLog>> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.notificationLogs else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminReportsSummary: StateFlow<AdminReportsSummary> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) repository.admin.observeReportsSummary() else flowOf(AdminReportsSummary())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminReportsSummary())

    val adminTargetUsers: StateFlow<List<User>> = session
        .flatMapLatest { s ->
            if (s.activeRole == UserRole.ADMIN) {
                repository.users.combine(session) { list, _ ->
                    list.filter { it.role != UserRole.ADMIN }.sortedBy { it.fullName }
                }
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var simulationJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _authUiState.update { it.copy(isSeeded = true) }
        }
    }

    fun clearAuthMessages() {
        _authUiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    fun clearDriverFeedback() {
        _driverFeedbackMessage.value = null
    }

    fun clearAdminFeedback() {
        _adminFeedbackMessage.value = null
    }

    fun markWelcomeSeen() {
        viewModelScope.launch { repository.markWelcomeSeen() }
    }

    // ==================== AUTH ACTIONS ====================

    fun loginCustomer(email: String, password: String, onSuccess: (UserRole) -> Unit) {
        viewModelScope.launch {
            _authUiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            delay(250)
            when (val result = repository.loginCustomer(email, password)) {
                is AuthResult.Success -> {
                    session.first { it.activeUserId == result.user.id && it.activeRole == result.user.role }
                    _authUiState.update { it.copy(isLoading = false) }
                    onSuccess(result.user.role)
                }
                is AuthResult.Error -> {
                    _authUiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _authUiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            delay(250)
            when (val result = repository.registerCustomer(fullName, email, phone, password)) {
                is AuthResult.Success -> {
                    session.first { it.activeUserId == result.user.id && it.activeRole == result.user.role }
                    _authUiState.update { it.copy(isLoading = false) }
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _authUiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun loginDriver(email: String, password: String, onSuccess: (UserRole) -> Unit) {
        viewModelScope.launch {
            _authUiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            delay(250)
            when (val result = repository.loginDriver(email, password)) {
                is AuthResult.Success -> {
                    session.first { it.activeUserId == result.user.id && it.activeRole == result.user.role }
                    _authUiState.update { it.copy(isLoading = false) }
                    onSuccess(result.user.role)
                }
                is AuthResult.Error -> {
                    _authUiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun registerDriver(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        address: String,
        profilePhotoTag: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _authUiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            delay(250)
            when (val result = repository.registerDriver(fullName, email, password, phone, address, profilePhotoTag)) {
                is AuthResult.Success -> {
                    session.first { it.activeUserId == result.user.id && it.activeRole == result.user.role }
                    _authUiState.update { it.copy(isLoading = false) }
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _authUiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun simulateForgotPassword(email: String) {
        viewModelScope.launch {
            _authUiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            delay(280)
            when (val result = repository.simulateForgotPassword(email)) {
                is AuthResult.Success -> {
                    _authUiState.update {
                        it.copy(
                            isLoading = false,
                            infoMessage = "Simulated reset link sent to ${result.user.email}. Demo password remains \"${result.user.password}\"."
                        )
                    }
                }
                is AuthResult.Error -> {
                    _authUiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        simulationJob?.cancel()
        viewModelScope.launch {
            repository.logout()
            session.first { it.activeUserId == null && it.activeRole == null }
            onLoggedOut()
        }
    }

    // ==================== CUSTOMER SEARCH & BOOKING ACTIONS ====================

    fun updatePickup(value: String) {
        _searchState.update { it.copy(pickup = value) }
    }

    fun updateDestination(value: String) {
        _searchState.update { it.copy(destination = value) }
    }

    fun swapLocations() {
        _searchState.update { it.copy(pickup = it.destination, destination = it.pickup) }
    }

    fun selectCategory(category: VehicleCategory?) {
        _searchState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _searchState.update { it.copy(query = query) }
    }

    fun toggleAcOnly() {
        _searchState.update { it.copy(acOnly = !it.acOnly) }
    }

    fun updateSortOption(option: VehicleSortOption) {
        _searchState.update { it.copy(sortOption = option) }
    }

    fun observeBookingBundle(bookingId: String): Flow<BookingDetailsBundle?> =
        repository.observeBookingBundle(bookingId)

    fun createBooking(
        vehicleWithDriver: VehicleWithDriver,
        paymentMethod: String,
        promoCode: String,
        onCreated: (String) -> Unit
    ) {
        val customer = activeCustomer.value ?: return
        val search = _searchState.value
        val pickup = search.pickup.ifBlank { customer.homeAddress }
        val destination = search.destination.ifBlank { DemoSeedData.popularDestinations.first().name }
        viewModelScope.launch {
            val booking = repository.createBooking(
                customer = customer,
                vehicleWithDriver = vehicleWithDriver,
                pickupAddress = pickup,
                destinationAddress = destination,
                paymentMethod = paymentMethod,
                promoCode = promoCode
            )
            onCreated(booking.id)
            if (session.value.autoAdvanceDemoBooking) {
                startBookingSimulation(booking.id)
            }
        }
    }

    fun startBookingSimulation(bookingId: String) {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            val stepDelays = listOf(2200L, 2400L, 2800L, 3200L, 3800L)
            for (waitMs in stepDelays) {
                delay(waitMs)
                val next = repository.advanceBookingStatus(bookingId)
                if (next == null || !next.isActive()) break
            }
        }
    }

    fun advanceBookingStepManually(bookingId: String) {
        viewModelScope.launch {
            repository.advanceBookingStatus(bookingId)
        }
    }

    fun cancelBooking(bookingId: String, reason: String) {
        simulationJob?.cancel()
        viewModelScope.launch {
            repository.cancelBooking(bookingId, reason)
        }
    }

    fun submitRatingAndReview(bookingId: String, rating: Int, review: String) {
        viewModelScope.launch {
            repository.submitRatingAndReview(bookingId, rating, review)
        }
    }

    // ==================== DRIVER MODE ACTIONS (PART 2) ====================

    fun toggleDriverOnline(online: Boolean) {
        val driver = activeDriver.value ?: return
        viewModelScope.launch {
            val blockedReason = repository.toggleDriverOnline(driver.id, online)
            _driverFeedbackMessage.value = blockedReason
                ?: if (online) "You are now Online and visible to Customers." else "You are now Offline and hidden from Customer search."
        }
    }

    fun updateDriverProfileAndVehicle(
        fullName: String,
        phone: String,
        address: String,
        category: VehicleCategory,
        modelText: String,
        vehicleNumber: String,
        vehicleColor: String,
        vehiclePhotoTag: String,
        licenseNumber: String,
        rcNumber: String,
        insuranceNumber: String,
        dlDoc: String,
        rcDoc: String,
        insuranceDoc: String,
        onSaved: () -> Unit
    ) {
        val driver = activeDriver.value ?: return
        val vehicle = activeDriverVehicle.value
        viewModelScope.launch {
            repository.updateDriverProfileAndVehicle(
                driver = driver,
                vehicle = vehicle,
                fullName = fullName,
                phone = phone,
                address = address,
                category = category,
                modelText = modelText,
                vehicleNumber = vehicleNumber,
                vehicleColor = vehicleColor,
                vehiclePhotoTag = vehiclePhotoTag,
                licenseNumber = licenseNumber,
                rcNumber = rcNumber,
                insuranceNumber = insuranceNumber,
                dlDoc = dlDoc,
                rcDoc = rcDoc,
                insuranceDoc = insuranceDoc
            )
            _driverFeedbackMessage.value = "Driver & vehicle registration details saved locally."
            onSaved()
        }
    }

    fun driverAcceptBooking(bookingId: String) {
        viewModelScope.launch {
            repository.driverAcceptBooking(bookingId)
            _driverFeedbackMessage.value = "Booking accepted! Customer status updated automatically."
        }
    }

    fun driverRejectBooking(bookingId: String) {
        viewModelScope.launch {
            repository.driverRejectBooking(bookingId)
            _driverFeedbackMessage.value = "Booking request declined."
        }
    }

    fun driverMarkArriving(bookingId: String) {
        viewModelScope.launch {
            repository.driverMarkArriving(bookingId)
            _driverFeedbackMessage.value = "Marked as Arriving — customer notified."
        }
    }

    fun driverStartTrip(bookingId: String) {
        viewModelScope.launch {
            repository.driverStartTrip(bookingId)
            _driverFeedbackMessage.value = "Trip started! Live status synced with Customer Mode."
        }
    }

    fun driverCompleteTrip(bookingId: String) {
        viewModelScope.launch {
            repository.driverCompleteTrip(bookingId)
            _driverFeedbackMessage.value = "Trip completed! Simulated earnings added."
        }
    }

    fun driverCancelTrip(bookingId: String, reason: String) {
        viewModelScope.launch {
            repository.driverCancelTrip(bookingId, reason)
            _driverFeedbackMessage.value = "Trip cancelled."
        }
    }

    fun purchaseDriverSubscription(
        plan: SubscriptionPlan,
        paymentMethod: String,
        onActivated: (Subscription) -> Unit
    ) {
        val driver = activeDriver.value ?: return
        viewModelScope.launch {
            delay(500)
            val sub = repository.activateDriverSubscription(driver.id, plan, paymentMethod)
            if (sub != null) {
                _driverFeedbackMessage.value = "${plan.title} activated for ${plan.durationDays} days!"
                onActivated(sub)
            }
        }
    }

    fun simulateDriverSubscriptionExpiry() {
        val driver = activeDriver.value ?: return
        viewModelScope.launch {
            repository.simulateExpireDriverSubscription(driver.id)
            _driverFeedbackMessage.value = "Subscription marked Expired. Vehicle hidden from Customer search."
        }
    }

    // ==================== SHARED CHAT & NOTIFICATIONS ====================

    fun observeMessages(bookingId: String): Flow<List<Message>> =
        repository.observeMessagesForBooking(bookingId)

    fun markConversationRead(bookingId: String) {
        val uid = session.value.activeUserId ?: return
        viewModelScope.launch {
            repository.markConversationRead(bookingId, uid)
            activeDriver.value?.let { drv ->
                repository.markConversationRead(bookingId, drv.id)
            }
        }
    }

    fun sendChatMessage(bookingId: String, driver: Driver, text: String) {
        val customer = activeCustomer.value ?: return
        viewModelScope.launch {
            repository.sendCustomerMessage(bookingId, customer, driver, text)
            delay(950)
            repository.sendSimulatedDriverReply(bookingId, customer.userId, driver, text)
        }
    }

    fun sendDriverChatMessage(bookingId: String, customer: Customer, text: String) {
        val driver = activeDriver.value ?: return
        viewModelScope.launch {
            repository.sendDriverMessage(bookingId, driver, customer, text)
            delay(950)
            repository.sendSimulatedCustomerReply(bookingId, driver.id, customer, text)
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        val uid = session.value.activeUserId ?: return
        viewModelScope.launch { repository.markAllNotificationsRead(uid) }
    }

    // ==================== CUSTOMER PROFILE, SETTINGS, SUPPORT ====================

    fun updateCustomerProfile(
        newName: String,
        newPhone: String,
        newHome: String,
        newWork: String,
        onSaved: () -> Unit
    ) {
        val customer = activeCustomer.value ?: return
        viewModelScope.launch {
            repository.updateCustomerProfile(customer, newName, newPhone, newHome, newWork)
            onSaved()
        }
    }

    fun updateSettings(push: Boolean, promo: Boolean, autoAdvance: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(push, promo, autoAdvance)
        }
    }

    fun submitSupportTicket(bookingId: String?, subject: String, description: String, onSubmitted: () -> Unit) {
        val uid = session.value.activeUserId ?: return
        viewModelScope.launch {
            repository.createSupportTicket(uid, bookingId, subject, description)
            onSubmitted()
        }
    }

    // ==================== ADMIN ACTIONS (PART 3 — RBAC PROTECTED) ====================

    fun adminToggleCustomerActive(userId: String, active: Boolean) {
        viewModelScope.launch {
            if (repository.admin.setCustomerActive(userId, active)) {
                _adminFeedbackMessage.value = if (active) "Customer account activated." else "Customer account deactivated."
            }
        }
    }

    fun adminApproveDriver(driverId: String) {
        viewModelScope.launch {
            if (repository.admin.approveDriver(driverId)) {
                _adminFeedbackMessage.value = "Driver approved! Status synced immediately to Driver Mode."
            }
        }
    }

    fun adminRejectDriver(driverId: String, reason: String) {
        viewModelScope.launch {
            if (repository.admin.rejectDriver(driverId, reason)) {
                _adminFeedbackMessage.value = "Driver verification rejected and partner notified."
            }
        }
    }

    fun adminSetDriverActive(driverId: String, active: Boolean) {
        viewModelScope.launch {
            if (repository.admin.setDriverSuspended(driverId, active)) {
                _adminFeedbackMessage.value = if (active) "Driver partner activated." else "Driver suspended and hidden from Customer search."
            }
        }
    }

    fun adminSetVehicleVerification(vehicleId: String, status: VerificationStatus) {
        viewModelScope.launch {
            if (repository.admin.setVehicleVerification(vehicleId, status)) {
                _adminFeedbackMessage.value = "Vehicle verification updated to ${status.label}."
            }
        }
    }

    fun adminToggleVehicleListing(vehicleId: String, available: Boolean) {
        viewModelScope.launch {
            if (repository.admin.setVehicleListingActive(vehicleId, available)) {
                _adminFeedbackMessage.value = if (available) "Vehicle listing activated." else "Vehicle deactivated and hidden from Customer search."
            }
        }
    }

    fun adminEditVehicle(
        vehicleId: String,
        category: VehicleCategory,
        make: String,
        model: String,
        color: String,
        registrationNumber: String,
        rcNumber: String,
        insuranceNumber: String,
        acAvailable: Boolean
    ) {
        viewModelScope.launch {
            if (repository.admin.updateVehicleDetails(
                    vehicleId, category, make, model, color, registrationNumber, rcNumber, insuranceNumber, acAvailable
                )
            ) {
                _adminFeedbackMessage.value = "Vehicle details updated in shared fleet catalog."
            }
        }
    }

    fun adminUpdateBookingStatus(bookingId: String, newStatus: BookingStatus, reason: String? = null) {
        viewModelScope.launch {
            if (repository.admin.updateBookingStatus(bookingId, newStatus, reason)) {
                _adminFeedbackMessage.value = "Booking status updated to ${newStatus.label} across Customer & Driver modes."
            }
        }
    }

    fun adminActivateSubscription(driverId: String, plan: SubscriptionPlan) {
        viewModelScope.launch {
            if (repository.admin.activateSubscriptionForDriver(driverId, plan)) {
                _adminFeedbackMessage.value = "${plan.title} activated for driver!"
            }
        }
    }

    fun adminDeactivateSubscription(subscriptionId: String) {
        viewModelScope.launch {
            if (repository.admin.deactivateSubscription(subscriptionId)) {
                _adminFeedbackMessage.value = "Subscription deactivated. Driver listing hidden from Customer search."
            }
        }
    }

    fun adminExtendSubscription(subscriptionId: String, extraDays: Int) {
        viewModelScope.launch {
            if (repository.admin.extendSubscription(subscriptionId, extraDays)) {
                _adminFeedbackMessage.value = "Subscription extended by +$extraDays days!"
            }
        }
    }

    fun adminUpdateInquiry(inquiryId: String, status: InquiryStatus, note: String?) {
        viewModelScope.launch {
            if (repository.admin.updateWhatsAppInquiry(inquiryId, status, note)) {
                _adminFeedbackMessage.value = "WhatsApp inquiry marked ${status.label}."
            }
        }
    }

    fun adminUpdateTicket(ticketId: String, status: TicketStatus, response: String) {
        viewModelScope.launch {
            if (repository.admin.updateSupportTicket(ticketId, status, response)) {
                _adminFeedbackMessage.value = "Support ticket updated to ${status.label} and user notified."
            }
        }
    }

    fun adminSendNotification(audienceMode: String, selectedUserId: String?, title: String, message: String) {
        viewModelScope.launch {
            val count = repository.admin.sendBroadcastNotification(audienceMode, selectedUserId, title, message)
            _adminFeedbackMessage.value = if (count > 0) {
                "Demo notification delivered to $count user(s)!"
            } else {
                "Please enter a title, message, and valid recipient."
            }
        }
    }

    fun adminSaveSettings(settings: AdminSettings) {
        viewModelScope.launch {
            if (repository.admin.saveAdminSettings(settings)) {
                _adminFeedbackMessage.value = "Admin settings saved locally."
            }
        }
    }
}

class RedRouteViewModelFactory(
    private val repository: RideRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RedRouteViewModel::class.java)) {
            return RedRouteViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

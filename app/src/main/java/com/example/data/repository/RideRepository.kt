package com.example.data.repository

import com.example.data.local.DemoSeedData
import com.example.data.local.RedRouteDao
import com.example.data.local.SessionEntity
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.BookingStatus
import com.example.data.model.ChatConversationSummary
import com.example.data.model.Customer
import com.example.data.model.Driver
import com.example.data.model.DriverEarningsSummary
import com.example.data.model.Message
import com.example.data.model.NotificationType
import com.example.data.model.Payment
import com.example.data.model.PaymentStatus
import com.example.data.model.Subscription
import com.example.data.model.SubscriptionPlan
import com.example.data.model.SubscriptionStatus
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.model.Vehicle
import com.example.data.model.VehicleCategory
import com.example.data.model.VehicleWithDriver
import com.example.data.model.VerificationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

data class VisibilityAccessStatus(
    val driverApproved: Boolean = false,
    val vehicleApproved: Boolean = false,
    val subscriptionActive: Boolean = false,
    val driverOnline: Boolean = false
) {
    val isVisibleToCustomers: Boolean
        get() = driverApproved && vehicleApproved && subscriptionActive && driverOnline

    val missingRequirements: List<String>
        get() = buildList {
            if (!driverApproved) add("Driver profile must be Approved by Admin")
            if (!vehicleApproved) add("Vehicle & DEMO documents must be Approved")
            if (!subscriptionActive) add("Active Driver Subscription required")
            if (!driverOnline) add("Switch Driver status to Online")
        }
}

class RideRepository(internal val dao: RedRouteDao) {

    val admin: AdminRepositoryModule = AdminRepositoryModule(dao = dao, coreRepository = this)

    private val _liveSession = MutableStateFlow<UserSession?>(null)

    val session: Flow<UserSession> = combine(
        dao.observeSession().map { it?.toDomain() }.onStart { emit(null) },
        _liveSession
    ) { dbSession, live ->
        live ?: dbSession ?: UserSession()
    }
    val users: Flow<List<User>> = dao.observeUsers().map { list -> list.map { it.toDomain() } }
    val customers: Flow<List<Customer>> = dao.observeCustomers().map { list -> list.map { it.toDomain() } }
    val drivers: Flow<List<Driver>> = dao.observeDrivers().map { list -> list.map { it.toDomain() } }
    val vehicles: Flow<List<Vehicle>> = dao.observeVehicles().map { list -> list.map { it.toDomain() } }
    val allBookings: Flow<List<Booking>> = dao.observeAllBookings().map { list -> list.map { it.toDomain() } }
    val subscriptions: Flow<List<Subscription>> = dao.observeSubscriptions().map { list -> list.map { it.toDomain() } }
    val payments: Flow<List<Payment>> = dao.observePayments().map { list -> list.map { it.toDomain() } }
    val allMessages: Flow<List<Message>> = dao.observeAllMessages().map { list -> list.map { it.toDomain() } }

    private suspend fun persistSession(updated: UserSession) {
        dao.saveSession(updated.toEntity())
        _liveSession.value = updated
    }

    suspend fun ensureSeeded() {
        if (dao.getUserCount() == 0) {
            dao.insertUsers(DemoSeedData.demoUsers.map { it.toEntity() })
            dao.insertCustomers(DemoSeedData.demoCustomers.map { it.toEntity() })
            dao.insertDrivers(DemoSeedData.demoDrivers.map { it.toEntity() })
            dao.insertVehicles(DemoSeedData.demoVehicles.map { it.toEntity() })
            dao.insertSubscriptions(DemoSeedData.demoSubscriptions.map { it.toEntity() })
            dao.insertBookings(DemoSeedData.demoBookings.map { it.toEntity() })
            dao.insertPayments(DemoSeedData.demoPayments.map { it.toEntity() })
            dao.insertMessages(DemoSeedData.demoMessages.map { it.toEntity() })
            dao.insertNotifications(DemoSeedData.demoNotifications.map { it.toEntity() })
            dao.insertTickets(DemoSeedData.demoTickets.map { it.toEntity() })
            dao.insertWhatsAppInquiries(DemoSeedData.demoWhatsAppInquiries.map { it.toEntity() })
            dao.saveAdminSettings(DemoSeedData.defaultAdminSettings.toEntity())
            dao.insertAdminNotificationLogs(DemoSeedData.demoAdminNotificationLogs.map { it.toEntity() })
            persistSession(
                UserSession(
                    activeUserId = null,
                    activeRole = null,
                    hasSeenWelcome = false,
                    pushNotificationsEnabled = true,
                    promoAlertsEnabled = true,
                    autoAdvanceDemoBooking = true
                )
            )
        } else {
            if (dao.getAdminSettingsOnce() == null) {
                dao.saveAdminSettings(DemoSeedData.defaultAdminSettings.toEntity())
            }
            if (_liveSession.value == null) {
                _liveSession.value = dao.getSessionOnce()?.toDomain() ?: UserSession()
            }
        }
        // Admin must NEVER exist inside the Customer database or Customer/Driver user records
        dao.deleteCustomerByEmail(HIDDEN_ADMIN_EMAIL)
        dao.deleteUserByEmail(HIDDEN_ADMIN_EMAIL)
        enforceAllExpiredSubscriptions()
    }

    /**
     * Reusable Subscription Access Control Service (shared across Customer, Driver, and Part 3 Admin).
     * Automatically marks expired subscriptions as EXPIRED, disables driver listing, hides vehicle,
     * and creates a Renewal notification.
     */
    suspend fun enforceAllExpiredSubscriptions(nowMs: Long = System.currentTimeMillis()) {
        val allDrivers = drivers.first()
        for (driver in allDrivers) {
            val driverSubs = dao.getSubscriptionsForDriverOnce(driver.id).map { it.toDomain() }
            var newlyExpired = false
            for (sub in driverSubs) {
                if (sub.status == SubscriptionStatus.ACTIVE && sub.endDate <= nowMs) {
                    dao.updateSubscription(sub.copy(status = SubscriptionStatus.EXPIRED).toEntity())
                    newlyExpired = true
                }
            }
            val hasValidActive = driverSubs.any {
                it.status == SubscriptionStatus.ACTIVE && it.endDate > nowMs
            }
            if (!hasValidActive && (driver.isSubscribed || newlyExpired)) {
                dao.updateDriver(
                    driver.copy(
                        isSubscribed = false,
                        isActive = false,
                        isOnline = false,
                        isAvailable = false
                    ).toEntity()
                )
                val veh = dao.getVehicleByDriverId(driver.id)?.toDomain()
                if (veh != null && veh.isAvailable) {
                    dao.updateVehicle(veh.copy(isAvailable = false).toEntity())
                }
                if (newlyExpired) {
                    dao.insertNotification(
                        AppNotification(
                            id = "notif_sub_exp_${driver.id}_$nowMs",
                            userId = driver.userId,
                            title = "Subscription Expired — Renew Now",
                            body = "Your RedRoute partner plan has expired. Your vehicle is now hidden from Customer search until you renew.",
                            type = NotificationType.SUBSCRIPTION,
                            relatedBookingId = null,
                            timestamp = nowMs,
                            isRead = false
                        ).toEntity()
                    )
                }
            }
        }
    }

    fun evaluateDriverVisibility(
        driver: Driver?,
        vehicle: Vehicle?,
        driverSubscriptions: List<Subscription>,
        nowMs: Long = System.currentTimeMillis()
    ): VisibilityAccessStatus {
        if (driver == null || vehicle == null) return VisibilityAccessStatus()
        val driverApproved = driver.verificationStatus == VerificationStatus.APPROVED && driver.isApproved && driver.isActive
        val vehicleApproved = vehicle.verificationStatus == VerificationStatus.APPROVED
        val subscriptionActive = driver.isSubscribed && driverSubscriptions.any { it.isCurrentlyValid(nowMs) }
        val driverOnline = driver.isOnline && driver.isAvailable && vehicle.isAvailable
        return VisibilityAccessStatus(
            driverApproved = driverApproved,
            vehicleApproved = vehicleApproved,
            subscriptionActive = subscriptionActive,
            driverOnline = driverOnline
        )
    }

    suspend fun markWelcomeSeen() {
        val current = _liveSession.value ?: dao.getSessionOnce()?.toDomain() ?: UserSession()
        persistSession(current.copy(hasSeenWelcome = true))
    }

    suspend fun updateSettings(
        pushEnabled: Boolean,
        promoEnabled: Boolean,
        autoAdvanceDemo: Boolean
    ) {
        val current = _liveSession.value ?: dao.getSessionOnce()?.toDomain() ?: UserSession()
        persistSession(
            current.copy(
                pushNotificationsEnabled = pushEnabled,
                promoAlertsEnabled = promoEnabled,
                autoAdvanceDemoBooking = autoAdvanceDemo
            )
        )
    }

    // ==================== MODULAR HIDDEN ADMIN AUTHENTICATION (PART 3) ====================

    /**
     * Checks FIRST whether the entered email is exactly admin@gmail.com.
     * Validates directly against the seeded local mock Admin credential (never runs Customer/Driver auth,
     * never requires Admin registration, and never reads/writes the Customer database).
     * Modular boundary so Supabase Auth can replace this cleanly later.
     */
    private suspend fun authenticateHiddenAdminIfMatched(email: String, password: String): AuthResult? {
        val cleanEmail = email.trim()
        if (!cleanEmail.equals(HIDDEN_ADMIN_EMAIL, ignoreCase = true)) {
            return null
        }
        val demoAdmin = DemoSeedData.demoAdminAccount
        if (password != demoAdmin.password) {
            return AuthResult.Error("Invalid Admin Credentials")
        }
        // Guarantee admin@gmail.com is never left behind in Customer tables from any legacy state
        dao.deleteCustomerByEmail(HIDDEN_ADMIN_EMAIL)
        dao.deleteUserByEmail(HIDDEN_ADMIN_EMAIL)

        val current = _liveSession.value ?: dao.getSessionOnce()?.toDomain() ?: UserSession()
        persistSession(
            current.copy(
                activeUserId = demoAdmin.id,
                activeRole = UserRole.ADMIN,
                hasSeenWelcome = true
            )
        )
        enforceAllExpiredSubscriptions()
        return AuthResult.Success(demoAdmin)
    }

    // ==================== CUSTOMER AUTH (PART 1 + HIDDEN ADMIN HOOK) ====================

    suspend fun loginCustomer(email: String, password: String): AuthResult {
        // 1. Check exact Admin email FIRST — never run Customer auth for admin@gmail.com
        authenticateHiddenAdminIfMatched(email, password)?.let { return it }

        val cleanEmail = email.trim()
        val user = dao.findUserByEmail(cleanEmail)?.toDomain()
            ?: return AuthResult.Error("No demo account found for $cleanEmail. Try customer@demo.com / 123456.")
        if (user.role != UserRole.CUSTOMER) {
            return AuthResult.Error("This account belongs to ${user.role.name.lowercase()} mode. Please use a Customer account.")
        }
        if (user.password != password) {
            return AuthResult.Error("Incorrect password. Demo password is 123456.")
        }
        if (!user.isActive) {
            return AuthResult.Error("This customer account has been deactivated by Administration.")
        }
        val current = _liveSession.value ?: dao.getSessionOnce()?.toDomain() ?: UserSession()
        persistSession(
            current.copy(
                activeUserId = user.id,
                activeRole = UserRole.CUSTOMER,
                hasSeenWelcome = true
            )
        )
        return AuthResult.Success(user)
    }

    suspend fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): AuthResult {
        val cleanEmail = email.trim()
        if (cleanEmail.equals(HIDDEN_ADMIN_EMAIL, ignoreCase = true)) {
            return AuthResult.Error("This email cannot be used to register a customer account. Please sign in directly.")
        }
        val existing = dao.findUserByEmail(cleanEmail)
        if (existing != null) {
            return AuthResult.Error("A demo account with this email already exists. Please sign in.")
        }
        val now = System.currentTimeMillis()
        val suffix = Random.nextInt(1000, 9999)
        val userId = "usr_cust_$suffix"
        val customerId = "cust_$suffix"
        val newUser = User(
            id = userId,
            email = cleanEmail,
            password = password,
            fullName = fullName.trim(),
            phone = phone.trim(),
            role = UserRole.CUSTOMER,
            profilePhotoTag = "customer_custom",
            isActive = true,
            createdAt = now
        )
        val newCustomer = Customer(
            id = customerId,
            userId = userId,
            fullName = fullName.trim(),
            email = cleanEmail,
            phone = phone.trim(),
            homeAddress = "14 Rose Garden Avenue, Koregaon Park",
            workAddress = "RedRoute Tech Plaza, Baner High Street",
            rating = 5.0,
            totalRides = 0,
            totalSpent = 0.0,
            avatarColorHex = 0xFFE23744,
            createdAt = now
        )
        dao.insertUser(newUser.toEntity())
        dao.insertCustomer(newCustomer.toEntity())
        dao.insertNotification(
            AppNotification(
                id = "notif_welcome_$suffix",
                userId = userId,
                title = "Welcome to RedRoute, ${fullName.trim().substringBefore(" ")}!",
                body = "Your demo customer account is active. Use code RED50 for ₹50 off your first ride.",
                type = NotificationType.SYSTEM,
                relatedBookingId = null,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
        val current = _liveSession.value ?: dao.getSessionOnce()?.toDomain() ?: UserSession()
        persistSession(
            current.copy(
                activeUserId = userId,
                activeRole = UserRole.CUSTOMER,
                hasSeenWelcome = true
            )
        )
        return AuthResult.Success(newUser)
    }

    // ==================== DRIVER AUTH & REGISTRATION (PART 2 + HIDDEN ADMIN HOOK) ====================

    suspend fun loginDriver(email: String, password: String): AuthResult {
        // 1. Check exact Admin email FIRST — never run Driver auth for admin@gmail.com
        authenticateHiddenAdminIfMatched(email, password)?.let { return it }

        val cleanEmail = email.trim()
        val user = dao.findUserByEmail(cleanEmail)?.toDomain()
            ?: return AuthResult.Error("No driver account found for $cleanEmail. Try driver@demo.com / 123456.")
        if (user.role != UserRole.DRIVER) {
            return AuthResult.Error("This account belongs to ${user.role.name.lowercase()} mode. Please use a Driver account.")
        }
        if (user.password != password) {
            return AuthResult.Error("Incorrect password. Demo driver password is 123456.")
        }
        if (!user.isActive) {
            return AuthResult.Error("This driver account is currently suspended. Contact support for help.")
        }
        val current = _liveSession.value ?: dao.getSessionOnce()?.toDomain() ?: UserSession()
        persistSession(
            current.copy(
                activeUserId = user.id,
                activeRole = UserRole.DRIVER,
                hasSeenWelcome = true
            )
        )
        enforceAllExpiredSubscriptions()
        return AuthResult.Success(user)
    }

    suspend fun registerDriver(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        address: String,
        profilePhotoTag: String
    ): AuthResult {
        val cleanEmail = email.trim()
        if (cleanEmail.equals(HIDDEN_ADMIN_EMAIL, ignoreCase = true)) {
            return AuthResult.Error("This email cannot be used to register a driver account. Please sign in directly.")
        }
        val existing = dao.findUserByEmail(cleanEmail)
        if (existing != null) {
            return AuthResult.Error("An account with $cleanEmail already exists. Please sign in instead.")
        }
        val now = System.currentTimeMillis()
        val suffix = Random.nextInt(2000, 9999)
        val userId = "usr_drv_$suffix"
        val driverId = "drv_$suffix"
        val vehicleId = "veh_$suffix"

        val newUser = User(
            id = userId,
            email = cleanEmail,
            password = password,
            fullName = fullName.trim(),
            phone = phone.trim(),
            role = UserRole.DRIVER,
            profilePhotoTag = profilePhotoTag,
            isActive = true,
            createdAt = now
        )
        // New drivers remain Pending until approved through the Admin Panel in Part 3
        val newDriver = Driver(
            id = driverId,
            userId = userId,
            fullName = fullName.trim(),
            email = cleanEmail,
            phone = phone.trim(),
            address = address.trim(),
            profilePhotoTag = profilePhotoTag,
            licenseNumber = "DL-DEMO-$suffix",
            rating = 5.0,
            totalTrips = 0,
            yearsExperience = 1,
            city = "Metro Central",
            isApproved = false,
            isActive = false,
            isSubscribed = false,
            isAvailable = false,
            isOnline = false,
            verificationStatus = VerificationStatus.PENDING,
            drivingLicenceDoc = "DEMO_DL_PENDING.pdf",
            rcDoc = "DEMO_RC_PENDING.pdf",
            insuranceDoc = "DEMO_INS_PENDING.pdf",
            vehicleId = vehicleId,
            avatarColorHex = 0xFFE23744,
            bio = "New RedRoute partner awaiting demo verification.",
            createdAt = now
        )
        val placeholderVehicle = Vehicle(
            id = vehicleId,
            driverId = driverId,
            category = VehicleCategory.SEDAN,
            make = "Honda",
            model = "Amaze Demo",
            year = 2024,
            color = "Pearl White",
            registrationNumber = "MH-12-DM-$suffix",
            seats = 4,
            baseFare = VehicleCategory.SEDAN.baseFare,
            perKmRate = VehicleCategory.SEDAN.perKmRate,
            etaMinutes = 5,
            distanceKm = 1.5,
            isAvailable = false,
            acAvailable = true,
            features = listOf("AC", "Demo Listing"),
            verificationStatus = VerificationStatus.PENDING,
            vehiclePhotoTag = "sedan_crimson",
            rcNumber = "RC-DEMO-$suffix",
            insuranceNumber = "INS-DEMO-$suffix"
        )
        dao.insertUser(newUser.toEntity())
        dao.insertDriver(newDriver.toEntity())
        dao.insertVehicle(placeholderVehicle.toEntity())
        dao.insertNotification(
            AppNotification(
                id = "notif_drv_reg_$suffix",
                userId = userId,
                title = "Driver Application Pending Approval",
                body = "Complete your vehicle registration & DEMO documents. Your listing will go live once approved in the Admin Panel and subscribed.",
                type = NotificationType.APPROVAL,
                relatedBookingId = null,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
        val current = _liveSession.value ?: dao.getSessionOnce()?.toDomain() ?: UserSession()
        persistSession(
            current.copy(
                activeUserId = userId,
                activeRole = UserRole.DRIVER,
                hasSeenWelcome = true
            )
        )
        return AuthResult.Success(newUser)
    }

    suspend fun simulateForgotPassword(email: String): AuthResult {
        val cleanEmail = email.trim()
        if (cleanEmail.equals(HIDDEN_ADMIN_EMAIL, ignoreCase = true)) {
            return AuthResult.Error("No demo account registered with $cleanEmail.")
        }
        val user = dao.findUserByEmail(cleanEmail)?.toDomain()
        if (user == null || user.role == UserRole.ADMIN) {
            return AuthResult.Error("No demo account registered with $cleanEmail.")
        }
        return AuthResult.Success(user)
    }

    suspend fun logout() {
        val current = _liveSession.value ?: dao.getSessionOnce()?.toDomain() ?: UserSession()
        persistSession(current.copy(activeUserId = null, activeRole = null))
    }

    // ==================== CUSTOMER PROFILE & VEHICLE SEARCH (PART 1 + PART 2 ACCESS CONTROL) ====================

    fun observeCustomerForUser(userId: String): Flow<Customer?> =
        dao.observeCustomerByUserId(userId).map { it?.toDomain() }

    suspend fun updateCustomerProfile(
        customer: Customer,
        newName: String,
        newPhone: String,
        newHome: String,
        newWork: String
    ) {
        val updatedCustomer = customer.copy(
            fullName = newName.trim(),
            phone = newPhone.trim(),
            homeAddress = newHome.trim(),
            workAddress = newWork.trim()
        )
        dao.updateCustomer(updatedCustomer.toEntity())
        val user = dao.findUserById(customer.userId)?.toDomain()
        if (user != null) {
            dao.updateUser(user.copy(fullName = newName.trim(), phone = newPhone.trim()).toEntity())
        }
    }

    /**
     * Strict customer vehicle visibility rule:
     * Driver Approved AND Vehicle Approved AND Subscription Active (unexpired) AND Driver Online.
     */
    fun observeEligibleVehicles(
        pickup: String,
        destination: String
    ): Flow<List<VehicleWithDriver>> {
        val routeKm = estimateRouteDistanceKm(pickup, destination)
        return combine(vehicles, drivers, subscriptions) { vehicleList, driverList, subList ->
            val nowMs = System.currentTimeMillis()
            val driverById = driverList.associateBy { it.id }
            val subsByDriver = subList.groupBy { it.driverId }
            vehicleList.mapNotNull { vehicle ->
                val driver = driverById[vehicle.driverId] ?: return@mapNotNull null
                val access = evaluateDriverVisibility(
                    driver = driver,
                    vehicle = vehicle,
                    driverSubscriptions = subsByDriver[driver.id].orEmpty(),
                    nowMs = nowMs
                )
                if (!access.isVisibleToCustomers) {
                    return@mapNotNull null
                }
                val estimatedFare = calculateFare(vehicle, routeKm)
                VehicleWithDriver(
                    vehicle = vehicle,
                    driver = driver,
                    estimatedFare = estimatedFare,
                    tripDistanceKm = routeKm
                )
            }
        }
    }

    // ==================== DRIVER PROFILE, VEHICLE & SUBSCRIPTION (PART 2) ====================

    fun observeDriverForUser(userId: String): Flow<Driver?> =
        dao.observeDriverByUserId(userId).map { it?.toDomain() }

    fun observeVehicleForDriver(driverId: String): Flow<Vehicle?> =
        dao.observeVehicleByDriverId(driverId).map { it?.toDomain() }

    fun observeSubscriptionsForDriver(driverId: String): Flow<List<Subscription>> =
        dao.observeSubscriptionsForDriver(driverId).map { list -> list.map { it.toDomain() } }

    fun observePaymentsForDriver(driverId: String): Flow<List<Payment>> =
        dao.observePaymentsForDriver(driverId).map { list -> list.map { it.toDomain() } }

    suspend fun updateDriverProfileAndVehicle(
        driver: Driver,
        vehicle: Vehicle?,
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
        insuranceDoc: String
    ) {
        val cleanModel = modelText.trim().ifBlank { "City Model" }
        val parts = cleanModel.split(" ", limit = 2)
        val make = parts.firstOrNull().orEmpty().ifBlank { "RedRoute" }
        val model = parts.getOrNull(1).orEmpty().ifBlank { cleanModel }

        val updatedVerification = if (driver.verificationStatus == VerificationStatus.REJECTED) {
            VerificationStatus.PENDING
        } else {
            driver.verificationStatus
        }

        val updatedDriver = driver.copy(
            fullName = fullName.trim().ifBlank { driver.fullName },
            phone = phone.trim().ifBlank { driver.phone },
            address = address.trim().ifBlank { driver.address },
            licenseNumber = licenseNumber.trim().ifBlank { driver.licenseNumber },
            drivingLicenceDoc = dlDoc,
            rcDoc = rcDoc,
            insuranceDoc = insuranceDoc,
            verificationStatus = updatedVerification,
            rejectionNote = if (updatedVerification == VerificationStatus.PENDING) null else driver.rejectionNote
        )
        dao.updateDriver(updatedDriver.toEntity())

        val user = dao.findUserById(driver.userId)?.toDomain()
        if (user != null) {
            dao.updateUser(user.copy(fullName = updatedDriver.fullName, phone = updatedDriver.phone).toEntity())
        }

        val targetVehicle = (vehicle ?: Vehicle(
            id = driver.vehicleId,
            driverId = driver.id,
            category = category,
            make = make,
            model = model,
            year = 2024,
            color = vehicleColor.trim().ifBlank { "Red" },
            registrationNumber = vehicleNumber.trim().uppercase(),
            seats = category.seats,
            baseFare = category.baseFare,
            perKmRate = category.perKmRate,
            etaMinutes = 4,
            distanceKm = 1.2,
            isAvailable = updatedDriver.isOnline,
            acAvailable = category != VehicleCategory.BIKE && category != VehicleCategory.AUTO,
            features = listOf("Verified Demo", if (category == VehicleCategory.BIKE) "Spare Helmet" else "Comfort Ride"),
            verificationStatus = updatedVerification,
            vehiclePhotoTag = vehiclePhotoTag,
            rcNumber = rcNumber.trim(),
            insuranceNumber = insuranceNumber.trim()
        )).copy(
            category = category,
            make = make,
            model = model,
            color = vehicleColor.trim().ifBlank { "Red" },
            registrationNumber = vehicleNumber.trim().uppercase(),
            seats = category.seats,
            baseFare = category.baseFare,
            perKmRate = category.perKmRate,
            acAvailable = category != VehicleCategory.BIKE && category != VehicleCategory.AUTO,
            vehiclePhotoTag = vehiclePhotoTag,
            rcNumber = rcNumber.trim(),
            insuranceNumber = insuranceNumber.trim(),
            verificationStatus = if (vehicle?.verificationStatus == VerificationStatus.REJECTED) {
                VerificationStatus.PENDING
            } else {
                vehicle?.verificationStatus ?: updatedVerification
            }
        )
        dao.insertVehicle(targetVehicle.toEntity())
    }

    suspend fun toggleDriverOnline(driverId: String, online: Boolean): String? {
        val driver = dao.getDriverById(driverId)?.toDomain() ?: return "Driver not found."
        val vehicle = dao.getVehicleByDriverId(driverId)?.toDomain() ?: return "Register a vehicle first."
        val driverSubs = dao.getSubscriptionsForDriverOnce(driverId).map { it.toDomain() }
        val nowMs = System.currentTimeMillis()
        val hasValidSub = driver.isSubscribed && driverSubs.any { it.isCurrentlyValid(nowMs) }

        if (online) {
            if (driver.verificationStatus != VerificationStatus.APPROVED || !driver.isApproved) {
                return "Your driver profile is ${driver.verificationStatus.label}. Admin approval is required before going online."
            }
            if (vehicle.verificationStatus != VerificationStatus.APPROVED) {
                return "Your vehicle registration is ${vehicle.verificationStatus.label}. Wait for approval before going online."
            }
            if (!hasValidSub) {
                return "An active subscription is required to go online and appear in Customer search."
            }
        }

        dao.updateDriver(
            driver.copy(
                isOnline = online,
                isAvailable = online,
                isActive = if (online) true else driver.isActive
            ).toEntity()
        )
        dao.updateVehicle(vehicle.copy(isAvailable = online).toEntity())
        return null
    }

    suspend fun activateDriverSubscription(
        driverId: String,
        plan: SubscriptionPlan,
        paymentMethod: String
    ): Subscription? {
        val driver = dao.getDriverById(driverId)?.toDomain() ?: return null
        val settings = dao.getAdminSettingsOnce()?.toDomain() ?: DemoSeedData.defaultAdminSettings
        val configuredPrice = when (plan) {
            SubscriptionPlan.MONTHLY -> settings.monthlySubscriptionPrice
            SubscriptionPlan.QUARTERLY -> settings.quarterlySubscriptionPrice
        }
        val now = System.currentTimeMillis()
        val existingSubs = dao.getSubscriptionsForDriverOnce(driverId).map { it.toDomain() }
        // Close any prior active subscriptions cleanly
        existingSubs.filter { it.status == SubscriptionStatus.ACTIVE }.forEach { prev ->
            dao.updateSubscription(prev.copy(status = SubscriptionStatus.EXPIRED, endDate = now).toEntity())
        }

        val num = Random.nextInt(10000, 99999)
        val refCode = "DEMO-SUB-$num"
        val endDate = now + plan.durationDays * 86_400_000L
        val newSub = Subscription(
            id = "sub_${driverId}_$num",
            driverId = driverId,
            planCode = plan.code,
            planName = plan.title,
            monthlyFee = configuredPrice,
            durationDays = plan.durationDays,
            status = SubscriptionStatus.ACTIVE,
            startDate = now,
            endDate = endDate,
            paymentReference = refCode
        )
        dao.insertSubscription(newSub.toEntity())

        dao.insertPayment(
            Payment(
                id = "pay_sub_$num",
                bookingId = newSub.id,
                customerId = "driver_sub",
                driverId = driverId,
                amount = configuredPrice,
                method = "$paymentMethod (Subscription Demo)",
                status = PaymentStatus.COMPLETED,
                referenceCode = refCode,
                createdAt = now
            ).toEntity()
        )

        val canGoActive = driver.verificationStatus == VerificationStatus.APPROVED && driver.isApproved
        dao.updateDriver(
            driver.copy(
                isSubscribed = true,
                isActive = canGoActive,
                isOnline = canGoActive,
                isAvailable = canGoActive
            ).toEntity()
        )
        val veh = dao.getVehicleByDriverId(driverId)?.toDomain()
        if (veh != null && canGoActive && veh.verificationStatus == VerificationStatus.APPROVED) {
            dao.updateVehicle(veh.copy(isAvailable = true).toEntity())
        }

        dao.insertNotification(
            AppNotification(
                id = "notif_sub_act_$num",
                userId = driver.userId,
                title = "Subscription Activated!",
                body = "${plan.title} (₹${configuredPrice.roundToInt()} / ${plan.durationDays} Days) is now active. Ref: $refCode.",
                type = NotificationType.SUBSCRIPTION,
                relatedBookingId = null,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
        return newSub
    }

    /**
     * Reusable expiry handler (can be triggered by Driver demo test OR Part 3 Admin).
     */
    suspend fun simulateExpireDriverSubscription(driverId: String) {
        val driver = dao.getDriverById(driverId)?.toDomain() ?: return
        val now = System.currentTimeMillis()
        val subs = dao.getSubscriptionsForDriverOnce(driverId).map { it.toDomain() }
        subs.filter { it.status == SubscriptionStatus.ACTIVE }.forEach { sub ->
            dao.updateSubscription(
                sub.copy(status = SubscriptionStatus.EXPIRED, endDate = now - 60_000L).toEntity()
            )
        }
        dao.updateDriver(
            driver.copy(
                isSubscribed = false,
                isActive = false,
                isOnline = false,
                isAvailable = false
            ).toEntity()
        )
        val veh = dao.getVehicleByDriverId(driverId)?.toDomain()
        if (veh != null) {
            dao.updateVehicle(veh.copy(isAvailable = false).toEntity())
        }
        dao.insertNotification(
            AppNotification(
                id = "notif_sub_expired_$now",
                userId = driver.userId,
                title = "Subscription Expired — Renew Now",
                body = "Your partner plan has expired. Your vehicle is now hidden from Customer search until you renew.",
                type = NotificationType.SUBSCRIPTION,
                relatedBookingId = null,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
    }

    // ==================== SHARED BOOKINGS (CUSTOMER + DRIVER) ====================

    fun observeBookingsForCustomer(customerId: String): Flow<List<BookingDetailsBundle>> {
        return combine(
            dao.observeBookingsForCustomer(customerId).map { it.map { b -> b.toDomain() } },
            drivers,
            vehicles,
            payments,
            customers
        ) { bookingList, driverList, vehicleList, paymentList, customerList ->
            val driverMap = driverList.associateBy { it.id }
            val vehicleMap = vehicleList.associateBy { it.id }
            val paymentByBooking = paymentList.associateBy { it.bookingId }
            val customerMap = customerList.associateBy { it.id }
            bookingList.map { booking ->
                BookingDetailsBundle(
                    booking = booking,
                    driver = driverMap[booking.driverId],
                    vehicle = vehicleMap[booking.vehicleId],
                    payment = paymentByBooking[booking.id],
                    customer = customerMap[booking.customerId]
                )
            }
        }
    }

    fun observeBookingsForDriver(driverId: String): Flow<List<BookingDetailsBundle>> {
        return combine(
            dao.observeBookingsForDriver(driverId).map { it.map { b -> b.toDomain() } },
            drivers,
            vehicles,
            payments,
            customers
        ) { bookingList, driverList, vehicleList, paymentList, customerList ->
            val driverMap = driverList.associateBy { it.id }
            val vehicleMap = vehicleList.associateBy { it.id }
            val paymentByBooking = paymentList.associateBy { it.bookingId }
            val customerMap = customerList.associateBy { it.id }
            bookingList.map { booking ->
                BookingDetailsBundle(
                    booking = booking,
                    driver = driverMap[booking.driverId],
                    vehicle = vehicleMap[booking.vehicleId],
                    payment = paymentByBooking[booking.id],
                    customer = customerMap[booking.customerId]
                )
            }
        }
    }

    fun observeDriverEarningsSummary(driverId: String): Flow<DriverEarningsSummary> {
        return dao.observeBookingsForDriver(driverId).map { entities ->
            val bookings = entities.map { it.toDomain() }
            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L
            val completed = bookings.filter { it.status == BookingStatus.COMPLETED }
            val daily = completed.filter { now - it.updatedAt <= dayMs }.sumOf { it.fareAmount }
            val weekly = completed.filter { now - it.updatedAt <= 7 * dayMs }.sumOf { it.fareAmount }
            val monthly = completed.filter { now - it.updatedAt <= 30 * dayMs }.sumOf { it.fareAmount }
            val todayCount = bookings.count { now - it.createdAt <= dayMs }
            val pendingReq = bookings.count {
                it.status == BookingStatus.SEARCHING || it.status == BookingStatus.DRIVER_ASSIGNED
            }
            DriverEarningsSummary(
                dailyEarnings = daily,
                weeklyEarnings = weekly,
                monthlyEarnings = monthly,
                todayBookingsCount = todayCount,
                totalBookingsCount = bookings.size,
                completedTripsCount = completed.size,
                pendingRequestsCount = pendingReq
            )
        }
    }

    fun observeBookingBundle(bookingId: String): Flow<BookingDetailsBundle?> {
        return combine(
            dao.observeBookingById(bookingId).map { it?.toDomain() },
            drivers,
            vehicles,
            payments,
            customers
        ) { booking, driverList, vehicleList, paymentList, customerList ->
            booking?.let { b ->
                BookingDetailsBundle(
                    booking = b,
                    driver = driverList.find { it.id == b.driverId },
                    vehicle = vehicleList.find { it.id == b.vehicleId },
                    payment = paymentList.find { it.bookingId == b.id },
                    customer = customerList.find { it.id == b.customerId }
                )
            }
        }
    }

    suspend fun createBooking(
        customer: Customer,
        vehicleWithDriver: VehicleWithDriver,
        pickupAddress: String,
        destinationAddress: String,
        paymentMethod: String,
        promoCode: String
    ): Booking {
        val now = System.currentTimeMillis()
        val uniqueNum = Random.nextInt(10000, 99999)
        val bookingId = "bkg_$uniqueNum"
        val bookingCode = "RR-$uniqueNum"
        val discount = when (promoCode.trim().uppercase()) {
            "RED50" -> 50.0
            "QUICK20" -> 20.0
            "FLY40" -> 40.0
            else -> 0.0
        }.coerceAtMost(vehicleWithDriver.estimatedFare * 0.4)
        val finalFare = (vehicleWithDriver.estimatedFare - discount).coerceAtLeast(25.0).roundToInt().toDouble()
        val estimatedMins = ((vehicleWithDriver.tripDistanceKm * 2.6) + vehicleWithDriver.vehicle.etaMinutes)
            .roundToInt()
            .coerceIn(8, 55)

        val booking = Booking(
            id = bookingId,
            bookingCode = bookingCode,
            customerId = customer.id,
            driverId = vehicleWithDriver.driver.id,
            vehicleId = vehicleWithDriver.vehicle.id,
            vehicleCategory = vehicleWithDriver.vehicle.category,
            pickupAddress = pickupAddress.trim(),
            destinationAddress = destinationAddress.trim(),
            distanceKm = vehicleWithDriver.tripDistanceKm,
            estimatedMinutes = estimatedMins,
            fareAmount = finalFare,
            discountAmount = discount,
            status = BookingStatus.SEARCHING,
            paymentMethod = paymentMethod,
            createdAt = now,
            updatedAt = now
        )
        dao.insertBooking(booking.toEntity())

        val payment = Payment(
            id = "pay_$uniqueNum",
            bookingId = bookingId,
            customerId = customer.id,
            driverId = vehicleWithDriver.driver.id,
            amount = finalFare,
            method = paymentMethod,
            status = PaymentStatus.PENDING,
            referenceCode = "DEMO-PAY-$uniqueNum",
            createdAt = now
        )
        dao.insertPayment(payment.toEntity())

        dao.insertNotification(
            AppNotification(
                id = "notif_bkg_${uniqueNum}_start",
                userId = customer.userId,
                title = "Booking $bookingCode Confirmed",
                body = "Searching for ${vehicleWithDriver.driver.fullName} (${vehicleWithDriver.vehicle.make} ${vehicleWithDriver.vehicle.model}).",
                type = NotificationType.BOOKING,
                relatedBookingId = bookingId,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
        // Notify Driver immediately in the shared notifications table!
        dao.insertNotification(
            AppNotification(
                id = "notif_drv_req_$uniqueNum",
                userId = vehicleWithDriver.driver.userId,
                title = "New Booking Request • $bookingCode",
                body = "${customer.fullName} requested a ride from ${booking.pickupAddress} to ${booking.destinationAddress} (₹${finalFare.roundToInt()}).",
                type = NotificationType.BOOKING,
                relatedBookingId = bookingId,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
        return booking
    }

    suspend fun advanceBookingStatus(bookingId: String): BookingStatus? {
        val current = dao.getBookingById(bookingId)?.toDomain() ?: return null
        val nextStatus = when (current.status) {
            BookingStatus.SEARCHING -> BookingStatus.DRIVER_ASSIGNED
            BookingStatus.DRIVER_ASSIGNED -> BookingStatus.ACCEPTED
            BookingStatus.ACCEPTED -> BookingStatus.DRIVER_ARRIVING
            BookingStatus.DRIVER_ARRIVING -> BookingStatus.TRIP_STARTED
            BookingStatus.TRIP_STARTED -> BookingStatus.COMPLETED
            BookingStatus.COMPLETED, BookingStatus.CANCELLED -> return current.status
        }
        return updateBookingStatusShared(current, nextStatus, null)
    }

    // Driver Booking Actions (all mutate the exact same shared booking records)
    suspend fun driverAcceptBooking(bookingId: String) {
        val current = dao.getBookingById(bookingId)?.toDomain() ?: return
        if (current.status == BookingStatus.SEARCHING || current.status == BookingStatus.DRIVER_ASSIGNED) {
            updateBookingStatusShared(current, BookingStatus.ACCEPTED, null)
        }
    }

    suspend fun driverRejectBooking(bookingId: String, reason: String = "Rejected by driver partner") {
        val current = dao.getBookingById(bookingId)?.toDomain() ?: return
        if (current.status.isActive()) {
            updateBookingStatusShared(current, BookingStatus.CANCELLED, reason)
        }
    }

    suspend fun driverMarkArriving(bookingId: String) {
        val current = dao.getBookingById(bookingId)?.toDomain() ?: return
        if (current.status == BookingStatus.ACCEPTED) {
            updateBookingStatusShared(current, BookingStatus.DRIVER_ARRIVING, null)
        }
    }

    suspend fun driverStartTrip(bookingId: String) {
        val current = dao.getBookingById(bookingId)?.toDomain() ?: return
        if (current.status == BookingStatus.ACCEPTED || current.status == BookingStatus.DRIVER_ARRIVING) {
            updateBookingStatusShared(current, BookingStatus.TRIP_STARTED, null)
        }
    }

    suspend fun driverCompleteTrip(bookingId: String) {
        val current = dao.getBookingById(bookingId)?.toDomain() ?: return
        if (current.status == BookingStatus.TRIP_STARTED || current.status == BookingStatus.DRIVER_ARRIVING) {
            updateBookingStatusShared(current, BookingStatus.COMPLETED, null)
        }
    }

    suspend fun driverCancelTrip(bookingId: String, reason: String) {
        val current = dao.getBookingById(bookingId)?.toDomain() ?: return
        if (current.status.isActive()) {
            updateBookingStatusShared(current, BookingStatus.CANCELLED, reason.ifBlank { "Cancelled by driver" })
        }
    }

    internal suspend fun updateBookingStatusShared(
        current: Booking,
        nextStatus: BookingStatus,
        cancellationReason: String?
    ): BookingStatus {
        val now = System.currentTimeMillis()
        dao.updateBooking(
            current.copy(
                status = nextStatus,
                cancellationReason = cancellationReason ?: current.cancellationReason,
                updatedAt = now
            ).toEntity()
        )
        val driver = dao.getDriverById(current.driverId)?.toDomain()
        val customer = dao.getCustomerById(current.customerId)?.toDomain()
        val customerUserId = customer?.userId ?: "usr_cust_01"

        when (nextStatus) {
            BookingStatus.ACCEPTED -> {
                if (driver != null) {
                    dao.insertMessage(
                        Message(
                            id = "msg_auto_${now}_${Random.nextInt(10, 99)}",
                            bookingId = current.id,
                            senderId = driver.id,
                            receiverId = customerUserId,
                            senderName = driver.fullName,
                            senderRole = UserRole.DRIVER,
                            text = "Hi! I accepted booking ${current.bookingCode}. Heading to ${current.pickupAddress} now.",
                            timestamp = now,
                            isRead = false
                        ).toEntity()
                    )
                    dao.insertNotification(
                        AppNotification(
                            id = "notif_drv_acc_$now",
                            userId = driver.userId,
                            title = "Booking Accepted • ${current.bookingCode}",
                            body = "Head to ${current.pickupAddress} to pick up ${customer?.fullName ?: "Customer"}.",
                            type = NotificationType.BOOKING,
                            relatedBookingId = current.id,
                            timestamp = now,
                            isRead = false
                        ).toEntity()
                    )
                }
                dao.insertNotification(
                    AppNotification(
                        id = "notif_cust_acc_$now",
                        userId = customerUserId,
                        title = "${driver?.fullName ?: "Driver"} Accepted Your Ride",
                        body = "Booking ${current.bookingCode} is confirmed and driver is on the way.",
                        type = NotificationType.BOOKING,
                        relatedBookingId = current.id,
                        timestamp = now,
                        isRead = false
                    ).toEntity()
                )
            }
            BookingStatus.DRIVER_ARRIVING -> {
                dao.insertNotification(
                    AppNotification(
                        id = "notif_arr_$now",
                        userId = customerUserId,
                        title = "${driver?.fullName ?: "Your driver"} is arriving!",
                        body = "Almost at your pickup point for ${current.bookingCode}.",
                        type = NotificationType.BOOKING,
                        relatedBookingId = current.id,
                        timestamp = now,
                        isRead = false
                    ).toEntity()
                )
            }
            BookingStatus.TRIP_STARTED -> {
                dao.insertNotification(
                    AppNotification(
                        id = "notif_start_c_$now",
                        userId = customerUserId,
                        title = "Trip ${current.bookingCode} Started",
                        body = "On the way to ${current.destinationAddress}. Have a safe ride!",
                        type = NotificationType.BOOKING,
                        relatedBookingId = current.id,
                        timestamp = now,
                        isRead = false
                    ).toEntity()
                )
                if (driver != null) {
                    dao.insertNotification(
                        AppNotification(
                            id = "notif_start_d_$now",
                            userId = driver.userId,
                            title = "Trip Started • ${current.bookingCode}",
                            body = "Navigating to ${current.destinationAddress}.",
                            type = NotificationType.BOOKING,
                            relatedBookingId = current.id,
                            timestamp = now,
                            isRead = false
                        ).toEntity()
                    )
                }
            }
            BookingStatus.COMPLETED -> {
                if (customer != null) {
                    dao.updateCustomer(
                        customer.copy(
                            totalRides = customer.totalRides + 1,
                            totalSpent = customer.totalSpent + current.fareAmount
                        ).toEntity()
                    )
                }
                if (driver != null) {
                    dao.updateDriver(driver.copy(totalTrips = driver.totalTrips + 1).toEntity())
                    dao.insertNotification(
                        AppNotification(
                            id = "notif_done_d_$now",
                            userId = driver.userId,
                            title = "Trip Completed • ${current.bookingCode}",
                            body = "₹${current.fareAmount.roundToInt()} simulated earnings credited to your history.",
                            type = NotificationType.BOOKING,
                            relatedBookingId = current.id,
                            timestamp = now,
                            isRead = false
                        ).toEntity()
                    )
                }
                dao.insertPayment(
                    Payment(
                        id = "pay_done_${current.id}",
                        bookingId = current.id,
                        customerId = current.customerId,
                        driverId = current.driverId,
                        amount = current.fareAmount,
                        method = current.paymentMethod,
                        status = PaymentStatus.COMPLETED,
                        referenceCode = "DEMO-${current.bookingCode}",
                        createdAt = now
                    ).toEntity()
                )
                dao.insertNotification(
                    AppNotification(
                        id = "notif_done_c_$now",
                        userId = customerUserId,
                        title = "Trip ${current.bookingCode} Completed",
                        body = "Total demo fare ₹${current.fareAmount.roundToInt()}. Don't forget to rate your ride!",
                        type = NotificationType.BOOKING,
                        relatedBookingId = current.id,
                        timestamp = now,
                        isRead = false
                    ).toEntity()
                )
            }
            BookingStatus.CANCELLED -> {
                dao.insertNotification(
                    AppNotification(
                        id = "notif_cancel_c_$now",
                        userId = customerUserId,
                        title = "Booking ${current.bookingCode} Cancelled",
                        body = "Reason: ${cancellationReason ?: "Cancelled"}. No demo charge applied.",
                        type = NotificationType.BOOKING,
                        relatedBookingId = current.id,
                        timestamp = now,
                        isRead = false
                    ).toEntity()
                )
                if (driver != null) {
                    dao.insertNotification(
                        AppNotification(
                            id = "notif_cancel_d_$now",
                            userId = driver.userId,
                            title = "Booking ${current.bookingCode} Cancelled",
                            body = "Reason: ${cancellationReason ?: "Cancelled"}.",
                            type = NotificationType.BOOKING,
                            relatedBookingId = current.id,
                            timestamp = now,
                            isRead = false
                        ).toEntity()
                    )
                }
            }
            else -> Unit
        }
        return nextStatus
    }

    suspend fun cancelBooking(bookingId: String, reason: String) {
        val current = dao.getBookingById(bookingId)?.toDomain() ?: return
        if (!current.status.isActive()) return
        updateBookingStatusShared(current, BookingStatus.CANCELLED, reason.ifBlank { "Cancelled by customer" })
    }

    suspend fun submitRatingAndReview(bookingId: String, rating: Int, review: String) {
        val current = dao.getBookingById(bookingId)?.toDomain() ?: return
        dao.updateBooking(
            current.copy(
                customerRating = rating.coerceIn(1, 5),
                customerReview = review.trim().ifBlank { null },
                updatedAt = System.currentTimeMillis()
            ).toEntity()
        )
    }

    // ==================== SHARED CHAT (CUSTOMER + DRIVER) ====================

    fun observeMessagesForBooking(bookingId: String): Flow<List<Message>> =
        dao.observeMessagesForBooking(bookingId).map { list -> list.map { it.toDomain() } }

    fun observeConversationsForCustomer(customerId: String, userId: String): Flow<List<ChatConversationSummary>> {
        return combine(
            dao.observeBookingsForCustomer(customerId).map { it.map { b -> b.toDomain() } },
            drivers,
            vehicles,
            allMessages
        ) { bookings, driverList, vehicleList, messages ->
            val driverMap = driverList.associateBy { it.id }
            val vehicleMap = vehicleList.associateBy { it.id }
            val messagesByBooking = messages.groupBy { it.bookingId }

            bookings.mapNotNull { booking ->
                val driver = driverMap[booking.driverId] ?: return@mapNotNull null
                val vehicle = vehicleMap[booking.vehicleId]
                val thread = messagesByBooking[booking.id].orEmpty()
                val last = thread.lastOrNull()
                if (last == null && !booking.status.isActive()) return@mapNotNull null
                ChatConversationSummary(
                    bookingId = booking.id,
                    bookingCode = booking.bookingCode,
                    driver = driver,
                    vehicleLabel = vehicle?.let { "${it.make} ${it.model} • ${it.registrationNumber}" }
                        ?: booking.vehicleCategory.displayName,
                    lastMessage = last?.text ?: "Tap to message ${driver.fullName} about your trip",
                    lastTimestamp = last?.timestamp ?: booking.updatedAt,
                    unreadCount = thread.count { !it.isRead && it.receiverId == userId },
                    counterpartName = driver.fullName
                )
            }.sortedByDescending { it.lastTimestamp }
        }
    }

    fun observeConversationsForDriver(driverId: String): Flow<List<ChatConversationSummary>> {
        return combine(
            dao.observeBookingsForDriver(driverId).map { it.map { b -> b.toDomain() } },
            drivers,
            customers,
            vehicles,
            allMessages
        ) { bookings, driverList, customerList, vehicleList, messages ->
            val driver = driverList.find { it.id == driverId } ?: return@combine emptyList()
            val customerMap = customerList.associateBy { it.id }
            val vehicleMap = vehicleList.associateBy { it.id }
            val messagesByBooking = messages.groupBy { it.bookingId }

            bookings.mapNotNull { booking ->
                val customer = customerMap[booking.customerId] ?: return@mapNotNull null
                val vehicle = vehicleMap[booking.vehicleId]
                val thread = messagesByBooking[booking.id].orEmpty()
                val last = thread.lastOrNull()
                if (last == null && !booking.status.isActive()) return@mapNotNull null
                ChatConversationSummary(
                    bookingId = booking.id,
                    bookingCode = booking.bookingCode,
                    driver = driver,
                    vehicleLabel = "${booking.pickupAddress.substringBefore(",")} → ${booking.destinationAddress.substringBefore(",")}",
                    lastMessage = last?.text ?: "Tap to chat with ${customer.fullName}",
                    lastTimestamp = last?.timestamp ?: booking.updatedAt,
                    unreadCount = thread.count { !it.isRead && (it.receiverId == driverId || it.receiverId == driver.userId) },
                    counterpartName = customer.fullName
                )
            }.sortedByDescending { it.lastTimestamp }
        }
    }

    suspend fun sendCustomerMessage(
        bookingId: String,
        customer: Customer,
        driver: Driver,
        text: String
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val now = System.currentTimeMillis()
        dao.insertMessage(
            Message(
                id = "msg_${now}_${Random.nextInt(100, 999)}",
                bookingId = bookingId,
                senderId = customer.userId,
                receiverId = driver.id,
                senderName = customer.fullName,
                senderRole = UserRole.CUSTOMER,
                text = trimmed,
                timestamp = now,
                isRead = true
            ).toEntity()
        )
    }

    suspend fun sendDriverMessage(
        bookingId: String,
        driver: Driver,
        customer: Customer,
        text: String
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val now = System.currentTimeMillis()
        dao.insertMessage(
            Message(
                id = "msg_drv_${now}_${Random.nextInt(100, 999)}",
                bookingId = bookingId,
                senderId = driver.id,
                receiverId = customer.userId,
                senderName = driver.fullName,
                senderRole = UserRole.DRIVER,
                text = trimmed,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
    }

    suspend fun sendSimulatedDriverReply(
        bookingId: String,
        customerUserId: String,
        driver: Driver,
        customerMessage: String
    ) {
        val reply = when {
            customerMessage.contains("where", ignoreCase = true) ||
                customerMessage.contains("far", ignoreCase = true) ->
                "I'm about 2 minutes away from your pickup pin! Look out for my vehicle."
            customerMessage.contains("gate", ignoreCase = true) ||
                customerMessage.contains("wait", ignoreCase = true) ->
                "Got it! I'll wait right by the main gate with hazard lights on."
            customerMessage.contains("call", ignoreCase = true) ->
                "Sure thing, you can tap the simulated call button anytime if needed."
            customerMessage.contains("thank", ignoreCase = true) ->
                "My pleasure! Always happy to drive with RedRoute."
            else ->
                "Thanks for the update! On my way smoothly — see you shortly."
        }
        val now = System.currentTimeMillis()
        dao.insertMessage(
            Message(
                id = "msg_reply_${now}_${Random.nextInt(100, 999)}",
                bookingId = bookingId,
                senderId = driver.id,
                receiverId = customerUserId,
                senderName = driver.fullName,
                senderRole = UserRole.DRIVER,
                text = reply,
                timestamp = now,
                isRead = true
            ).toEntity()
        )
    }

    suspend fun sendSimulatedCustomerReply(
        bookingId: String,
        driverId: String,
        customer: Customer,
        driverMessage: String
    ) {
        val reply = when {
            driverMessage.contains("arrived", ignoreCase = true) ||
                driverMessage.contains("outside", ignoreCase = true) ->
                "Great, walking out to the pickup point right now!"
            driverMessage.contains("min", ignoreCase = true) ||
                driverMessage.contains("way", ignoreCase = true) ->
                "Awesome, thank you! I'll be ready near the entrance."
            else ->
                "Got it, thanks for letting me know!"
        }
        val now = System.currentTimeMillis()
        dao.insertMessage(
            Message(
                id = "msg_cust_reply_${now}_${Random.nextInt(100, 999)}",
                bookingId = bookingId,
                senderId = customer.userId,
                receiverId = driverId,
                senderName = customer.fullName,
                senderRole = UserRole.CUSTOMER,
                text = reply,
                timestamp = now,
                isRead = true
            ).toEntity()
        )
    }

    suspend fun markConversationRead(bookingId: String, receiverId: String) {
        dao.markBookingMessagesRead(bookingId, receiverId)
    }

    // Notifications
    fun observeNotifications(userId: String): Flow<List<AppNotification>> =
        dao.observeNotificationsForUser(userId).map { list -> list.map { it.toDomain() } }

    suspend fun markNotificationRead(notificationId: String) =
        dao.markNotificationRead(notificationId)

    suspend fun markAllNotificationsRead(userId: String) =
        dao.markAllNotificationsRead(userId)

    // Support Tickets
    fun observeSupportTickets(userId: String): Flow<List<SupportTicket>> =
        dao.observeTicketsForUser(userId).map { list -> list.map { it.toDomain() } }

    suspend fun createSupportTicket(
        userId: String,
        bookingId: String?,
        subject: String,
        description: String
    ) {
        val now = System.currentTimeMillis()
        val submitter = dao.findUserById(userId)?.toDomain()
        val ticket = SupportTicket(
            id = "TKT-${Random.nextInt(1000, 9999)}",
            userId = userId,
            userRole = submitter?.role ?: UserRole.CUSTOMER,
            userName = submitter?.fullName ?: "Demo User",
            bookingId = bookingId?.ifBlank { null },
            subject = subject.trim(),
            description = description.trim(),
            status = TicketStatus.OPEN,
            adminResponse = null,
            createdAt = now,
            updatedAt = now
        )
        dao.insertTicket(ticket.toEntity())
        dao.insertNotification(
            AppNotification(
                id = "notif_tkt_$now",
                userId = userId,
                title = "Support Ticket Submitted",
                body = "We logged \"${ticket.subject}\" (${ticket.id}). Our demo support team will assist shortly.",
                type = NotificationType.SYSTEM,
                relatedBookingId = bookingId,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
    }

    companion object {
        const val HIDDEN_ADMIN_EMAIL = "admin@gmail.com"

        fun estimateRouteDistanceKm(pickup: String, destination: String): Double {
            if (pickup.isBlank() || destination.isBlank()) return 6.4
            val knownDest = DemoSeedData.popularDestinations.find {
                destination.contains(it.name, ignoreCase = true)
            }
            if (knownDest != null) return knownDest.distanceHintKm
            val hash = abs((pickup.trim() + "->" + destination.trim()).hashCode())
            val km = 2.8 + (hash % 115) / 10.0
            return (km * 10.0).roundToInt() / 10.0
        }

        fun calculateFare(vehicle: Vehicle, tripDistanceKm: Double): Double {
            val raw = vehicle.baseFare + (vehicle.perKmRate * tripDistanceKm)
            return raw.roundToInt().toDouble()
        }
    }
}

package com.example.data.repository

import com.example.data.local.DemoSeedData
import com.example.data.local.RedRouteDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.AdminDashboardStats
import com.example.data.model.AdminNotificationLog
import com.example.data.model.AdminReportsSummary
import com.example.data.model.AdminSettings
import com.example.data.model.AppNotification
import com.example.data.model.BookingDetailsBundle
import com.example.data.model.BookingStatus
import com.example.data.model.CustomerAdminBundle
import com.example.data.model.DriverAdminBundle
import com.example.data.model.InquiryStatus
import com.example.data.model.NotificationType
import com.example.data.model.PaymentAdminBundle
import com.example.data.model.PaymentStatus
import com.example.data.model.SubscriptionAdminBundle
import com.example.data.model.SubscriptionPlan
import com.example.data.model.SubscriptionStatus
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.UserRole
import com.example.data.model.VehicleAdminBundle
import com.example.data.model.VehicleCategory
import com.example.data.model.VerificationStatus
import com.example.data.model.WhatsAppInquiry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.random.Random

/**
 * Modular Admin operations backed by the exact same Room DAO & RideRepository used by Customer & Driver modes.
 * Every mutation verifies active Admin role-based access control before modifying shared tables.
 */
class AdminRepositoryModule(
    private val dao: RedRouteDao,
    private val coreRepository: RideRepository
) {
    private suspend fun isAdminAuthorized(): Boolean {
        val session = dao.getSessionOnce()?.toDomain() ?: return false
        return session.activeRole == UserRole.ADMIN && !session.activeUserId.isNullOrBlank()
    }

    // ==================== OBSERVABLE STREAMS ====================

    val adminSettings: Flow<AdminSettings> = dao.observeAdminSettings().map {
        it?.toDomain() ?: DemoSeedData.defaultAdminSettings
    }

    val whatsAppInquiries: Flow<List<WhatsAppInquiry>> = dao.observeWhatsAppInquiries().map { list ->
        list.map { it.toDomain() }
    }

    val allSupportTickets: Flow<List<SupportTicket>> = dao.observeAllTickets().map { list ->
        list.map { it.toDomain() }
    }

    val notificationLogs: Flow<List<AdminNotificationLog>> = dao.observeAdminNotificationLogs().map { list ->
        list.map { it.toDomain() }
    }

    fun observeDashboardStats(): Flow<AdminDashboardStats> {
        val coreCounts = combine(
            coreRepository.customers,
            coreRepository.drivers,
            coreRepository.vehicles,
            coreRepository.allBookings,
            coreRepository.subscriptions
        ) { customers, drivers, vehicles, bookings, subs ->
            val now = System.currentTimeMillis()
            val verifiedDrivers = drivers.count { it.verificationStatus == VerificationStatus.APPROVED && it.isApproved }
            val pendingDrivers = drivers.count { it.verificationStatus == VerificationStatus.PENDING }
            val activeBookings = bookings.count { it.status.isActive() }
            val completedBookings = bookings.count { it.status == BookingStatus.COMPLETED }
            val cancelledBookings = bookings.count { it.status == BookingStatus.CANCELLED }
            val activeSubs = subs.count { it.isCurrentlyValid(now) }
            val expiredSubs = subs.count { it.status == SubscriptionStatus.EXPIRED || (it.status == SubscriptionStatus.ACTIVE && it.endDate <= now) }
            val validCustomers = customers.filterNot { it.email.equals(RideRepository.HIDDEN_ADMIN_EMAIL, ignoreCase = true) }
            AdminDashboardStats(
                totalCustomers = validCustomers.size,
                totalDrivers = drivers.size,
                verifiedDrivers = verifiedDrivers,
                pendingDriverApprovals = pendingDrivers,
                totalVehicles = vehicles.size,
                activeBookings = activeBookings,
                completedBookings = completedBookings,
                cancelledBookings = cancelledBookings,
                activeSubscriptions = activeSubs,
                expiredSubscriptions = expiredSubs
            )
        }

        return combine(coreCounts, coreRepository.payments, coreRepository.subscriptions) { stats, payments, subs ->
            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L
            val completedPayments = payments.filter { it.status == PaymentStatus.COMPLETED }
            val ridePaymentsTotal = completedPayments.filter { it.customerId != "driver_sub" }.sumOf { it.amount }
            val subPaymentsTotal = subs.filter { it.status != SubscriptionStatus.PENDING }.sumOf { it.monthlyFee }
            val monthlyRev = completedPayments
                .filter { it.customerId != "driver_sub" && now - it.createdAt <= 30 * dayMs }
                .sumOf { it.amount } +
                subs.filter { it.planCode == SubscriptionPlan.MONTHLY.code && it.status != SubscriptionStatus.PENDING }
                    .sumOf { it.monthlyFee }
            val quarterlyRev = completedPayments
                .filter { it.customerId != "driver_sub" && now - it.createdAt <= 90 * dayMs }
                .sumOf { it.amount } +
                subs.filter { it.planCode == SubscriptionPlan.QUARTERLY.code && it.status != SubscriptionStatus.PENDING }
                    .sumOf { it.monthlyFee }
            stats.copy(
                monthlyRevenue = monthlyRev,
                quarterlyRevenue = quarterlyRev,
                totalRevenue = ridePaymentsTotal + subPaymentsTotal
            )
        }
    }

    fun observeCustomerBundles(): Flow<List<CustomerAdminBundle>> {
        return combine(
            coreRepository.customers,
            coreRepository.users,
            coreRepository.allBookings
        ) { customers, users, bookings ->
            val userMap = users.associateBy { it.id }
            val bookingsByCustomer = bookings.groupBy { it.customerId }
            customers
                .filterNot { it.email.equals(RideRepository.HIDDEN_ADMIN_EMAIL, ignoreCase = true) }
                .map { cust ->
                val list = bookingsByCustomer[cust.id].orEmpty()
                CustomerAdminBundle(
                    customer = cust,
                    isAccountActive = userMap[cust.userId]?.isActive ?: true,
                    totalBookings = list.size,
                    completedBookings = list.count { it.status == BookingStatus.COMPLETED },
                    cancelledBookings = list.count { it.status == BookingStatus.CANCELLED },
                    bookings = list
                )
            }.sortedByDescending { it.customer.createdAt }
        }
    }

    fun observeDriverBundles(): Flow<List<DriverAdminBundle>> {
        return combine(
            coreRepository.drivers,
            coreRepository.users,
            coreRepository.vehicles,
            coreRepository.subscriptions,
            coreRepository.allBookings
        ) { drivers, users, vehicles, subs, bookings ->
            val now = System.currentTimeMillis()
            val userMap = users.associateBy { it.id }
            val vehicleByDriver = vehicles.associateBy { it.driverId }
            val subsByDriver = subs.groupBy { it.driverId }
            val bookingsByDriver = bookings.groupBy { it.driverId }
            drivers.map { drv ->
                val drvSubs = subsByDriver[drv.id].orEmpty().sortedByDescending { it.startDate }
                val drvBookings = bookingsByDriver[drv.id].orEmpty()
                DriverAdminBundle(
                    driver = drv,
                    isUserAccountActive = userMap[drv.userId]?.isActive ?: drv.isActive,
                    vehicle = vehicleByDriver[drv.id],
                    subscriptions = drvSubs,
                    activeSubscription = drvSubs.firstOrNull { it.isCurrentlyValid(now) },
                    bookings = drvBookings,
                    reviews = drvBookings.filter { it.customerRating != null }
                )
            }.sortedWith(
                compareBy<DriverAdminBundle> {
                    when (it.driver.verificationStatus) {
                        VerificationStatus.PENDING -> 0
                        VerificationStatus.REJECTED -> 1
                        VerificationStatus.APPROVED -> 2
                    }
                }.thenByDescending { it.driver.createdAt }
            )
        }
    }

    fun observeVehicleBundles(): Flow<List<VehicleAdminBundle>> {
        return combine(coreRepository.vehicles, coreRepository.drivers) { vehicles, drivers ->
            val driverMap = drivers.associateBy { it.id }
            vehicles.map { veh ->
                VehicleAdminBundle(
                    vehicle = veh,
                    driver = driverMap[veh.driverId]
                )
            }.sortedWith(
                compareBy<VehicleAdminBundle> {
                    when (it.vehicle.verificationStatus) {
                        VerificationStatus.PENDING -> 0
                        VerificationStatus.REJECTED -> 1
                        VerificationStatus.APPROVED -> 2
                    }
                }.thenBy { it.vehicle.registrationNumber }
            )
        }
    }

    fun observeAllBookingBundles(): Flow<List<BookingDetailsBundle>> {
        return combine(
            coreRepository.allBookings,
            coreRepository.drivers,
            coreRepository.vehicles,
            coreRepository.payments,
            coreRepository.customers
        ) { bookings, drivers, vehicles, payments, customers ->
            val driverMap = drivers.associateBy { it.id }
            val vehicleMap = vehicles.associateBy { it.id }
            val paymentByBooking = payments.associateBy { it.bookingId }
            val customerMap = customers.associateBy { it.id }
            bookings.map { b ->
                BookingDetailsBundle(
                    booking = b,
                    driver = driverMap[b.driverId],
                    vehicle = vehicleMap[b.vehicleId],
                    payment = paymentByBooking[b.id],
                    customer = customerMap[b.customerId]
                )
            }
        }
    }

    fun observeSubscriptionBundles(): Flow<List<SubscriptionAdminBundle>> {
        return combine(coreRepository.subscriptions, coreRepository.drivers) { subs, drivers ->
            val driverMap = drivers.associateBy { it.id }
            subs.map { sub ->
                SubscriptionAdminBundle(
                    subscription = sub,
                    driver = driverMap[sub.driverId]
                )
            }.sortedByDescending { it.subscription.startDate }
        }
    }

    fun observePaymentBundles(): Flow<List<PaymentAdminBundle>> {
        return combine(
            coreRepository.payments,
            coreRepository.customers,
            coreRepository.drivers
        ) { payments, customers, drivers ->
            val custMap = customers.associateBy { it.id }
            val drvMap = drivers.associateBy { it.id }
            payments.map { p ->
                val isSub = p.customerId == "driver_sub" || p.bookingId.startsWith("sub_")
                val drv = drvMap[p.driverId]
                val payer = if (isSub) {
                    drv?.fullName ?: "Driver Partner"
                } else {
                    custMap[p.customerId]?.fullName ?: "Demo Customer"
                }
                PaymentAdminBundle(
                    payment = p,
                    payerName = payer,
                    driverName = drv?.fullName,
                    isSubscriptionPayment = isSub
                )
            }
        }
    }

    fun observeReportsSummary(): Flow<AdminReportsSummary> {
        val firstPart = combine(
            coreRepository.allBookings,
            coreRepository.customers,
            coreRepository.drivers,
            coreRepository.subscriptions,
            coreRepository.payments
        ) { bookings, customers, drivers, subs, payments ->
            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L
            val completedPayments = payments.filter { it.status == PaymentStatus.COMPLETED }
            val rideRev = completedPayments.filter { it.customerId != "driver_sub" }.sumOf { it.amount }
            val subRev = subs.filter { it.status != SubscriptionStatus.PENDING }.sumOf { it.monthlyFee }
            AdminReportsSummary(
                totalBookings = bookings.size,
                dailyBookings = bookings.count { now - it.createdAt <= dayMs },
                weeklyBookings = bookings.count { now - it.createdAt <= 7 * dayMs },
                monthlyBookings = bookings.count { now - it.createdAt <= 30 * dayMs },
                completedBookings = bookings.count { it.status == BookingStatus.COMPLETED },
                cancelledBookings = bookings.count { it.status == BookingStatus.CANCELLED },
                totalCustomers = customers.size,
                newCustomersLast30d = customers.count { now - it.createdAt <= 30 * dayMs },
                totalDrivers = drivers.size,
                approvedDrivers = drivers.count { it.verificationStatus == VerificationStatus.APPROVED },
                pendingDrivers = drivers.count { it.verificationStatus == VerificationStatus.PENDING },
                rejectedDrivers = drivers.count { it.verificationStatus == VerificationStatus.REJECTED },
                activeSubscriptions = subs.count { it.isCurrentlyValid(now) },
                expiredSubscriptions = subs.count { it.status == SubscriptionStatus.EXPIRED || (it.status == SubscriptionStatus.ACTIVE && it.endDate <= now) },
                monthlyPlansCount = subs.count { it.planCode == SubscriptionPlan.MONTHLY.code },
                quarterlyPlansCount = subs.count { it.planCode == SubscriptionPlan.QUARTERLY.code },
                rideRevenue = rideRev,
                subscriptionRevenue = subRev,
                totalRevenue = rideRev + subRev,
                bookingsByCategory = VehicleCategory.entries.associateWith { cat ->
                    bookings.count { it.vehicleCategory == cat }
                }
            )
        }
        return firstPart
    }

    // ==================== ADMIN MUTATIONS (RBAC PROTECTED) ====================

    suspend fun setCustomerActive(userId: String, active: Boolean): Boolean {
        if (!isAdminAuthorized()) return false
        val user = dao.findUserById(userId)?.toDomain() ?: return false
        if (user.role != UserRole.CUSTOMER) return false
        dao.updateUser(user.copy(isActive = active).toEntity())
        dao.insertNotification(
            AppNotification(
                id = "notif_adm_cust_${System.currentTimeMillis()}",
                userId = userId,
                title = if (active) "Account Activated" else "Account Deactivated",
                body = if (active) "Your RedRoute customer account is active." else "Your account was deactivated by Administration.",
                type = NotificationType.SYSTEM,
                relatedBookingId = null,
                timestamp = System.currentTimeMillis(),
                isRead = false
            ).toEntity()
        )
        return true
    }

    suspend fun approveDriver(driverId: String): Boolean {
        if (!isAdminAuthorized()) return false
        val driver = dao.getDriverById(driverId)?.toDomain() ?: return false
        val now = System.currentTimeMillis()
        val subs = dao.getSubscriptionsForDriverOnce(driverId).map { it.toDomain() }
        val hasValidSub = subs.any { it.isCurrentlyValid(now) }
        val updatedDriver = driver.copy(
            verificationStatus = VerificationStatus.APPROVED,
            isApproved = true,
            isActive = true,
            isSubscribed = hasValidSub,
            isOnline = hasValidSub,
            isAvailable = hasValidSub,
            rejectionNote = null
        )
        dao.updateDriver(updatedDriver.toEntity())
        dao.findUserById(driver.userId)?.toDomain()?.let { u ->
            dao.updateUser(u.copy(isActive = true).toEntity())
        }
        dao.getVehicleByDriverId(driverId)?.toDomain()?.let { veh ->
            val vehApproved = veh.verificationStatus == VerificationStatus.APPROVED
            dao.updateVehicle(
                veh.copy(
                    verificationStatus = VerificationStatus.APPROVED,
                    isAvailable = hasValidSub && (vehApproved || true)
                ).toEntity()
            )
        }
        dao.insertNotification(
            AppNotification(
                id = "notif_adm_drv_app_$now",
                userId = driver.userId,
                title = "Driver Profile Approved!",
                body = "Your driver registration and DEMO documents have been approved by Admin. Activate a subscription and go Online to receive rides.",
                type = NotificationType.APPROVAL,
                relatedBookingId = null,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
        return true
    }

    suspend fun rejectDriver(driverId: String, reason: String): Boolean {
        if (!isAdminAuthorized()) return false
        val driver = dao.getDriverById(driverId)?.toDomain() ?: return false
        val now = System.currentTimeMillis()
        val cleanReason = reason.trim().ifBlank { "DEMO verification documents require clearer upload." }
        dao.updateDriver(
            driver.copy(
                verificationStatus = VerificationStatus.REJECTED,
                isApproved = false,
                isActive = false,
                isOnline = false,
                isAvailable = false,
                rejectionNote = cleanReason
            ).toEntity()
        )
        dao.getVehicleByDriverId(driverId)?.toDomain()?.let { veh ->
            dao.updateVehicle(veh.copy(isAvailable = false).toEntity())
        }
        dao.insertNotification(
            AppNotification(
                id = "notif_adm_drv_rej_$now",
                userId = driver.userId,
                title = "Driver Verification Rejected",
                body = "Reason: $cleanReason. Please update your DEMO documents in Vehicle Registration.",
                type = NotificationType.APPROVAL,
                relatedBookingId = null,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
        return true
    }

    suspend fun setDriverSuspended(driverId: String, active: Boolean): Boolean {
        if (!isAdminAuthorized()) return false
        val driver = dao.getDriverById(driverId)?.toDomain() ?: return false
        val now = System.currentTimeMillis()
        val subs = dao.getSubscriptionsForDriverOnce(driverId).map { it.toDomain() }
        val hasValidSub = subs.any { it.isCurrentlyValid(now) }
        dao.updateDriver(
            driver.copy(
                isActive = active,
                isOnline = if (active) driver.isOnline && hasValidSub else false,
                isAvailable = if (active) driver.isAvailable && hasValidSub else false
            ).toEntity()
        )
        dao.findUserById(driver.userId)?.toDomain()?.let { u ->
            dao.updateUser(u.copy(isActive = active).toEntity())
        }
        dao.getVehicleByDriverId(driverId)?.toDomain()?.let { veh ->
            if (!active) {
                dao.updateVehicle(veh.copy(isAvailable = false).toEntity())
            }
        }
        dao.insertNotification(
            AppNotification(
                id = "notif_adm_drv_stat_$now",
                userId = driver.userId,
                title = if (active) "Driver Account Reactivated" else "Driver Account Suspended",
                body = if (active) "Your RedRoute partner account has been reactivated." else "Your partner account has been suspended by Admin and hidden from Customer search.",
                type = NotificationType.APPROVAL,
                relatedBookingId = null,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
        return true
    }

    suspend fun setVehicleVerification(vehicleId: String, status: VerificationStatus): Boolean {
        if (!isAdminAuthorized()) return false
        val vehicle = dao.getVehicleById(vehicleId)?.toDomain() ?: return false
        val driver = dao.getDriverById(vehicle.driverId)?.toDomain()
        val now = System.currentTimeMillis()
        val canBeAvailable = status == VerificationStatus.APPROVED &&
            driver != null &&
            driver.isApproved &&
            driver.isActive &&
            driver.isSubscribed &&
            driver.isOnline
        dao.updateVehicle(
            vehicle.copy(
                verificationStatus = status,
                isAvailable = if (status == VerificationStatus.APPROVED) canBeAvailable else false
            ).toEntity()
        )
        if (driver != null) {
            dao.insertNotification(
                AppNotification(
                    id = "notif_adm_veh_$now",
                    userId = driver.userId,
                    title = "Vehicle ${status.label} • ${vehicle.registrationNumber}",
                    body = "Admin marked your ${vehicle.make} ${vehicle.model} as ${status.label}.",
                    type = NotificationType.APPROVAL,
                    relatedBookingId = null,
                    timestamp = now,
                    isRead = false
                ).toEntity()
            )
        }
        return true
    }

    suspend fun setVehicleListingActive(vehicleId: String, available: Boolean): Boolean {
        if (!isAdminAuthorized()) return false
        val vehicle = dao.getVehicleById(vehicleId)?.toDomain() ?: return false
        val driver = dao.getDriverById(vehicle.driverId)?.toDomain()
        dao.updateVehicle(vehicle.copy(isAvailable = available).toEntity())
        if (driver != null && !available) {
            dao.updateDriver(driver.copy(isAvailable = false, isOnline = false).toEntity())
        } else if (driver != null && available && driver.isApproved && driver.isSubscribed) {
            dao.updateDriver(driver.copy(isActive = true, isAvailable = true, isOnline = true).toEntity())
        }
        return true
    }

    suspend fun updateVehicleDetails(
        vehicleId: String,
        category: VehicleCategory,
        make: String,
        model: String,
        color: String,
        registrationNumber: String,
        rcNumber: String,
        insuranceNumber: String,
        acAvailable: Boolean
    ): Boolean {
        if (!isAdminAuthorized()) return false
        val vehicle = dao.getVehicleById(vehicleId)?.toDomain() ?: return false
        dao.updateVehicle(
            vehicle.copy(
                category = category,
                make = make.trim().ifBlank { vehicle.make },
                model = model.trim().ifBlank { vehicle.model },
                color = color.trim().ifBlank { vehicle.color },
                registrationNumber = registrationNumber.trim().uppercase().ifBlank { vehicle.registrationNumber },
                seats = category.seats,
                baseFare = category.baseFare,
                perKmRate = category.perKmRate,
                acAvailable = acAvailable,
                rcNumber = rcNumber.trim().ifBlank { vehicle.rcNumber },
                insuranceNumber = insuranceNumber.trim().ifBlank { vehicle.insuranceNumber }
            ).toEntity()
        )
        return true
    }

    suspend fun updateBookingStatus(
        bookingId: String,
        newStatus: BookingStatus,
        cancellationReason: String? = null
    ): Boolean {
        if (!isAdminAuthorized()) return false
        val current = dao.getBookingById(bookingId)?.toDomain() ?: return false
        coreRepository.updateBookingStatusShared(
            current = current,
            nextStatus = newStatus,
            cancellationReason = if (newStatus == BookingStatus.CANCELLED) {
                cancellationReason?.ifBlank { "Cancelled by Admin" } ?: "Cancelled by Admin"
            } else {
                null
            }
        )
        return true
    }

    suspend fun activateSubscriptionForDriver(driverId: String, plan: SubscriptionPlan): Boolean {
        if (!isAdminAuthorized()) return false
        return coreRepository.activateDriverSubscription(driverId, plan, "Admin Manual Activation") != null
    }

    suspend fun deactivateSubscription(subscriptionId: String): Boolean {
        if (!isAdminAuthorized()) return false
        val sub = dao.getSubscriptionById(subscriptionId)?.toDomain() ?: return false
        val now = System.currentTimeMillis()
        dao.updateSubscription(sub.copy(status = SubscriptionStatus.EXPIRED, endDate = now - 60_000L).toEntity())
        val driver = dao.getDriverById(sub.driverId)?.toDomain()
        if (driver != null) {
            val remainingValid = dao.getSubscriptionsForDriverOnce(driver.id)
                .map { it.toDomain() }
                .any { it.id != sub.id && it.isCurrentlyValid(now) }
            if (!remainingValid) {
                dao.updateDriver(
                    driver.copy(
                        isSubscribed = false,
                        isActive = false,
                        isOnline = false,
                        isAvailable = false
                    ).toEntity()
                )
                dao.getVehicleByDriverId(driver.id)?.toDomain()?.let { veh ->
                    dao.updateVehicle(veh.copy(isAvailable = false).toEntity())
                }
                dao.insertNotification(
                    AppNotification(
                        id = "notif_adm_sub_deact_$now",
                        userId = driver.userId,
                        title = "Subscription Deactivated",
                        body = "Admin marked your subscription (${sub.planName}) as Expired. Renew to restore Customer search visibility.",
                        type = NotificationType.SUBSCRIPTION,
                        relatedBookingId = null,
                        timestamp = now,
                        isRead = false
                    ).toEntity()
                )
            }
        }
        return true
    }

    suspend fun extendSubscription(subscriptionId: String, extraDays: Int): Boolean {
        if (!isAdminAuthorized() || extraDays <= 0) return false
        val sub = dao.getSubscriptionById(subscriptionId)?.toDomain() ?: return false
        val now = System.currentTimeMillis()
        val baseEnd = maxOf(sub.endDate, now)
        val newEnd = baseEnd + extraDays * 86_400_000L
        dao.updateSubscription(
            sub.copy(
                status = SubscriptionStatus.ACTIVE,
                endDate = newEnd,
                durationDays = sub.durationDays + extraDays
            ).toEntity()
        )
        val driver = dao.getDriverById(sub.driverId)?.toDomain()
        if (driver != null) {
            val canGoLive = driver.verificationStatus == VerificationStatus.APPROVED && driver.isApproved
            dao.updateDriver(
                driver.copy(
                    isSubscribed = true,
                    isActive = canGoLive || driver.isActive,
                    isOnline = if (canGoLive) true else driver.isOnline,
                    isAvailable = if (canGoLive) true else driver.isAvailable
                ).toEntity()
            )
            dao.getVehicleByDriverId(driver.id)?.toDomain()?.let { veh ->
                if (canGoLive && veh.verificationStatus == VerificationStatus.APPROVED) {
                    dao.updateVehicle(veh.copy(isAvailable = true).toEntity())
                }
            }
            dao.insertNotification(
                AppNotification(
                    id = "notif_adm_sub_ext_$now",
                    userId = driver.userId,
                    title = "Subscription Extended (+$extraDays Days)",
                    body = "Admin extended your ${sub.planName} by $extraDays days.",
                    type = NotificationType.SUBSCRIPTION,
                    relatedBookingId = null,
                    timestamp = now,
                    isRead = false
                ).toEntity()
            )
        }
        return true
    }

    suspend fun updateWhatsAppInquiry(
        inquiryId: String,
        status: InquiryStatus,
        adminNote: String?
    ): Boolean {
        if (!isAdminAuthorized()) return false
        val current = dao.getWhatsAppInquiryById(inquiryId)?.toDomain() ?: return false
        dao.updateWhatsAppInquiry(
            current.copy(
                status = status,
                adminNote = adminNote?.trim()?.ifBlank { current.adminNote } ?: current.adminNote,
                updatedAt = System.currentTimeMillis()
            ).toEntity()
        )
        return true
    }

    suspend fun updateSupportTicket(
        ticketId: String,
        status: TicketStatus,
        adminResponse: String
    ): Boolean {
        if (!isAdminAuthorized()) return false
        val current = dao.getTicketById(ticketId)?.toDomain() ?: return false
        val now = System.currentTimeMillis()
        val trimmedReply = adminResponse.trim().ifBlank { current.adminResponse }
        dao.updateTicket(
            current.copy(
                status = status,
                adminResponse = trimmedReply,
                updatedAt = now
            ).toEntity()
        )
        dao.insertNotification(
            AppNotification(
                id = "notif_tkt_upd_$now",
                userId = current.userId,
                title = "Support Ticket ${current.id} • ${status.label}",
                body = trimmedReply ?: "Your support ticket status was updated to ${status.label}.",
                type = NotificationType.SYSTEM,
                relatedBookingId = current.bookingId,
                timestamp = now,
                isRead = false
            ).toEntity()
        )
        return true
    }

    suspend fun sendBroadcastNotification(
        audienceMode: String, // "ALL_CUSTOMERS", "ALL_DRIVERS", "SINGLE_USER"
        selectedUserId: String?,
        title: String,
        message: String
    ): Int {
        if (!isAdminAuthorized()) return 0
        val cleanTitle = title.trim()
        val cleanMsg = message.trim()
        if (cleanTitle.isEmpty() || cleanMsg.isEmpty()) return 0

        val now = System.currentTimeMillis()
        val allUsers = coreRepository.users.first()
        val (targets, label) = when (audienceMode) {
            "ALL_CUSTOMERS" -> allUsers.filter { it.role == UserRole.CUSTOMER } to "All Customers"
            "ALL_DRIVERS" -> allUsers.filter { it.role == UserRole.DRIVER } to "All Drivers"
            else -> {
                val chosen = allUsers.firstOrNull { it.id == selectedUserId && it.role != UserRole.ADMIN }
                if (chosen != null) listOf(chosen) to "User: ${chosen.fullName}" else emptyList<com.example.data.model.User>() to "None"
            }
        }
        if (targets.isEmpty()) return 0

        val notifications = targets.mapIndexed { idx, user ->
            AppNotification(
                id = "notif_adm_${now}_${idx}_${Random.nextInt(10, 99)}",
                userId = user.id,
                title = cleanTitle,
                body = cleanMsg,
                type = NotificationType.SYSTEM,
                relatedBookingId = null,
                timestamp = now,
                isRead = false
            ).toEntity()
        }
        dao.insertNotifications(notifications)
        dao.insertAdminNotificationLog(
            AdminNotificationLog(
                id = "anl_${now}_${Random.nextInt(100, 999)}",
                title = cleanTitle,
                message = cleanMsg,
                audienceLabel = label,
                targetCount = targets.size,
                createdAt = now
            ).toEntity()
        )
        return targets.size
    }

    suspend fun saveAdminSettings(settings: AdminSettings): Boolean {
        if (!isAdminAuthorized()) return false
        dao.saveAdminSettings(
            settings.copy(
                appName = settings.appName.trim().ifBlank { "RedRoute" },
                monthlySubscriptionPrice = settings.monthlySubscriptionPrice.coerceAtLeast(1.0),
                quarterlySubscriptionPrice = settings.quarterlySubscriptionPrice.coerceAtLeast(1.0),
                bookingCommissionPercent = settings.bookingCommissionPercent.coerceIn(0.0, 50.0),
                updatedAt = System.currentTimeMillis()
            ).toEntity()
        )
        return true
    }
}

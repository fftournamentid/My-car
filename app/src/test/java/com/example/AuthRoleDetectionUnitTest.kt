package com.example

import com.example.data.local.AdminNotificationLogEntity
import com.example.data.local.AdminSettingsEntity
import com.example.data.local.BookingEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.DriverEntity
import com.example.data.local.MessageEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.RedRouteDao
import com.example.data.local.SessionEntity
import com.example.data.local.SubscriptionEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.data.local.WhatsAppInquiryEntity
import com.example.data.model.UserRole
import com.example.data.repository.AuthResult
import com.example.data.repository.RideRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pure JVM unit tests verifying hidden Admin authentication, role detection,
 * Customer/Driver login flows, registration blocking, and RBAC isolation.
 */
class AuthRoleDetectionUnitTest {

    private lateinit var dao: InMemoryRedRouteDao
    private lateinit var repository: RideRepository

    @Before
    fun setup() = runBlocking {
        dao = InMemoryRedRouteDao()
        repository = RideRepository(dao)
        repository.ensureSeeded()
    }

    @Test
    fun adminCredentials_onCustomerLogin_authenticateAsAdminAndNeverTouchCustomerDb() = runBlocking {
        val result = repository.loginCustomer("admin@gmail.com", "123456")
        assertTrue(result is AuthResult.Success)
        val user = (result as AuthResult.Success).user
        assertEquals(UserRole.ADMIN, user.role)
        assertEquals("admin@gmail.com", user.email)

        val currentSession = repository.session.first()
        assertEquals(UserRole.ADMIN, currentSession.activeRole)
        assertEquals(user.id, currentSession.activeUserId)

        // Admin must NOT be stored inside the Customer database
        val allCustomers = repository.customers.first()
        assertFalse(allCustomers.any { it.email.equals("admin@gmail.com", ignoreCase = true) })
        assertNull(dao.findUserByEmail("admin@gmail.com"))
    }

    @Test
    fun adminCredentials_onDriverLogin_authenticateAsAdmin() = runBlocking {
        val result = repository.loginDriver("admin@gmail.com", "123456")
        assertTrue(result is AuthResult.Success)
        assertEquals(UserRole.ADMIN, (result as AuthResult.Success).user.role)
        assertEquals(UserRole.ADMIN, repository.session.first().activeRole)
    }

    @Test
    fun adminEmail_withWrongPassword_returnsInvalidAdminCredentialsAndBlocksLogin() = runBlocking {
        val resultCustomerForm = repository.loginCustomer("admin@gmail.com", "wrongpass")
        assertTrue(resultCustomerForm is AuthResult.Error)
        assertEquals("Invalid Admin Credentials", (resultCustomerForm as AuthResult.Error).message)
        assertNull(repository.session.first().activeRole)

        val resultDriverForm = repository.loginDriver("admin@gmail.com", "123")
        assertTrue(resultDriverForm is AuthResult.Error)
        assertEquals("Invalid Admin Credentials", (resultDriverForm as AuthResult.Error).message)
        assertNull(repository.session.first().activeRole)
    }

    @Test
    fun adminEmail_cannotBeRegisteredAsCustomerOrDriver() = runBlocking {
        val custReg = repository.registerCustomer("Fake Admin", "admin@gmail.com", "+91 99999 00000", "123456")
        assertTrue(custReg is AuthResult.Error)
        assertFalse(repository.customers.first().any { it.email.equals("admin@gmail.com", ignoreCase = true) })

        val drvReg = repository.registerDriver("Fake Driver", "admin@gmail.com", "123456", "+91 99999 00000", "Addr", "tag")
        assertTrue(drvReg is AuthResult.Error)
        assertFalse(repository.drivers.first().any { it.email.equals("admin@gmail.com", ignoreCase = true) })
    }

    @Test
    fun legacyCustomerWithAdminEmail_isPurgedAndStillAuthenticatesAsAdmin() = runBlocking {
        // Simulate a legacy bug where admin@gmail.com was mistakenly inserted as a Customer
        dao.insertUser(
            UserEntity(
                id = "usr_legacy_cust",
                email = "admin@gmail.com",
                password = "123456",
                fullName = "Legacy Customer",
                phone = "+91 90000 00000",
                role = "CUSTOMER",
                profilePhotoTag = "customer_default",
                isActive = true,
                createdAt = 1L
            )
        )
        dao.insertCustomer(
            CustomerEntity(
                id = "cust_legacy",
                userId = "usr_legacy_cust",
                fullName = "Legacy Customer",
                email = "admin@gmail.com",
                phone = "+91 90000 00000",
                homeAddress = "Home",
                workAddress = "Work",
                rating = 5.0,
                totalRides = 0,
                totalSpent = 0.0,
                avatarColorHex = 0L,
                createdAt = 1L
            )
        )

        val result = repository.loginCustomer("admin@gmail.com", "123456")
        assertTrue(result is AuthResult.Success)
        assertEquals(UserRole.ADMIN, (result as AuthResult.Success).user.role)
        assertEquals(UserRole.ADMIN, repository.session.first().activeRole)
        assertFalse(repository.customers.first().any { it.email.equals("admin@gmail.com", ignoreCase = true) })
    }

    @Test
    fun customerAndDriverCredentials_authenticateWithCorrectRolesAndCannotRunAdminActions() = runBlocking {
        // 1. Customer login
        val customerRes = repository.loginCustomer("customer@demo.com", "123456")
        assertTrue(customerRes is AuthResult.Success)
        assertEquals(UserRole.CUSTOMER, (customerRes as AuthResult.Success).user.role)
        assertEquals(UserRole.CUSTOMER, repository.session.first().activeRole)
        // Customer must NOT execute Admin mutations
        assertFalse(repository.admin.approveDriver("drv_11"))

        repository.logout()
        assertNull(repository.session.first().activeRole)

        // 2. Driver login
        val driverRes = repository.loginDriver("driver@demo.com", "123456")
        assertTrue(driverRes is AuthResult.Success)
        assertEquals(UserRole.DRIVER, (driverRes as AuthResult.Success).user.role)
        assertEquals(UserRole.DRIVER, repository.session.first().activeRole)
        // Driver must NOT execute Admin mutations
        assertFalse(repository.admin.approveDriver("drv_11"))

        repository.logout()

        // 3. Admin login CAN execute Admin mutations
        val adminRes = repository.loginCustomer("admin@gmail.com", "123456")
        assertTrue(adminRes is AuthResult.Success)
        assertEquals(UserRole.ADMIN, (adminRes as AuthResult.Success).user.role)
        assertTrue(repository.admin.approveDriver("drv_11"))
    }
}

private class InMemoryRedRouteDao : RedRouteDao {
    private val sessionFlow = MutableStateFlow<SessionEntity?>(null)
    private val usersFlow = MutableStateFlow<List<UserEntity>>(emptyList())
    private val customersFlow = MutableStateFlow<List<CustomerEntity>>(emptyList())
    private val driversFlow = MutableStateFlow<List<DriverEntity>>(emptyList())
    private val vehiclesFlow = MutableStateFlow<List<VehicleEntity>>(emptyList())
    private val bookingsFlow = MutableStateFlow<List<BookingEntity>>(emptyList())
    private val subscriptionsFlow = MutableStateFlow<List<SubscriptionEntity>>(emptyList())
    private val paymentsFlow = MutableStateFlow<List<PaymentEntity>>(emptyList())
    private val messagesFlow = MutableStateFlow<List<MessageEntity>>(emptyList())
    private val notificationsFlow = MutableStateFlow<List<NotificationEntity>>(emptyList())
    private val ticketsFlow = MutableStateFlow<List<SupportTicketEntity>>(emptyList())
    private val inquiriesFlow = MutableStateFlow<List<WhatsAppInquiryEntity>>(emptyList())
    private val adminSettingsFlow = MutableStateFlow<AdminSettingsEntity?>(null)
    private val adminNotifLogsFlow = MutableStateFlow<List<AdminNotificationLogEntity>>(emptyList())

    override fun observeSession(): Flow<SessionEntity?> = sessionFlow
    override suspend fun getSessionOnce(): SessionEntity? = sessionFlow.value
    override suspend fun saveSession(session: SessionEntity) { sessionFlow.value = session }

    override suspend fun getUserCount(): Int = usersFlow.value.size
    override fun observeUsers(): Flow<List<UserEntity>> = usersFlow
    override suspend fun findUserByEmail(email: String): UserEntity? =
        usersFlow.value.firstOrNull { it.email.equals(email, ignoreCase = true) }
    override suspend fun findUserById(userId: String): UserEntity? =
        usersFlow.value.firstOrNull { it.id == userId }
    override suspend fun insertUsers(users: List<UserEntity>) {
        val map = usersFlow.value.associateBy { it.id }.toMutableMap()
        users.forEach { map[it.id] = it }
        usersFlow.value = map.values.toList()
    }
    override suspend fun insertUser(user: UserEntity) = insertUsers(listOf(user))
    override suspend fun updateUser(user: UserEntity) = insertUser(user)
    override suspend fun deleteUserByEmail(email: String) {
        usersFlow.value = usersFlow.value.filterNot { it.email.equals(email, ignoreCase = true) }
    }

    override fun observeCustomers(): Flow<List<CustomerEntity>> = customersFlow
    override fun observeCustomerByUserId(userId: String): Flow<CustomerEntity?> =
        customersFlow.map { list -> list.firstOrNull { it.userId == userId } }
    override suspend fun getCustomerByUserId(userId: String): CustomerEntity? =
        customersFlow.value.firstOrNull { it.userId == userId }
    override suspend fun getCustomerById(customerId: String): CustomerEntity? =
        customersFlow.value.firstOrNull { it.id == customerId }
    override suspend fun insertCustomers(customers: List<CustomerEntity>) {
        val map = customersFlow.value.associateBy { it.id }.toMutableMap()
        customers.forEach { map[it.id] = it }
        customersFlow.value = map.values.toList()
    }
    override suspend fun insertCustomer(customer: CustomerEntity) = insertCustomers(listOf(customer))
    override suspend fun updateCustomer(customer: CustomerEntity) = insertCustomer(customer)
    override suspend fun deleteCustomerByEmail(email: String) {
        customersFlow.value = customersFlow.value.filterNot { it.email.equals(email, ignoreCase = true) }
    }

    override fun observeDrivers(): Flow<List<DriverEntity>> = driversFlow
    override fun observeDriverByUserId(userId: String): Flow<DriverEntity?> =
        driversFlow.map { list -> list.firstOrNull { it.userId == userId } }
    override suspend fun getDriverByUserId(userId: String): DriverEntity? =
        driversFlow.value.firstOrNull { it.userId == userId }
    override suspend fun getDriverById(driverId: String): DriverEntity? =
        driversFlow.value.firstOrNull { it.id == driverId }
    override suspend fun insertDrivers(drivers: List<DriverEntity>) {
        val map = driversFlow.value.associateBy { it.id }.toMutableMap()
        drivers.forEach { map[it.id] = it }
        driversFlow.value = map.values.toList()
    }
    override suspend fun insertDriver(driver: DriverEntity) = insertDrivers(listOf(driver))
    override suspend fun updateDriver(driver: DriverEntity) = insertDriver(driver)

    override fun observeVehicles(): Flow<List<VehicleEntity>> = vehiclesFlow
    override fun observeVehicleByDriverId(driverId: String): Flow<VehicleEntity?> =
        vehiclesFlow.map { list -> list.firstOrNull { it.driverId == driverId } }
    override suspend fun getVehicleById(vehicleId: String): VehicleEntity? =
        vehiclesFlow.value.firstOrNull { it.id == vehicleId }
    override suspend fun getVehicleByDriverId(driverId: String): VehicleEntity? =
        vehiclesFlow.value.firstOrNull { it.driverId == driverId }
    override suspend fun insertVehicles(vehicles: List<VehicleEntity>) {
        val map = vehiclesFlow.value.associateBy { it.id }.toMutableMap()
        vehicles.forEach { map[it.id] = it }
        vehiclesFlow.value = map.values.toList()
    }
    override suspend fun insertVehicle(vehicle: VehicleEntity) = insertVehicles(listOf(vehicle))
    override suspend fun updateVehicle(vehicle: VehicleEntity) = insertVehicle(vehicle)

    override fun observeAllBookings(): Flow<List<BookingEntity>> = bookingsFlow
    override fun observeBookingsForCustomer(customerId: String): Flow<List<BookingEntity>> =
        bookingsFlow.map { list -> list.filter { it.customerId == customerId } }
    override fun observeBookingsForDriver(driverId: String): Flow<List<BookingEntity>> =
        bookingsFlow.map { list -> list.filter { it.driverId == driverId } }
    override fun observeBookingById(bookingId: String): Flow<BookingEntity?> =
        bookingsFlow.map { list -> list.firstOrNull { it.id == bookingId } }
    override suspend fun getBookingById(bookingId: String): BookingEntity? =
        bookingsFlow.value.firstOrNull { it.id == bookingId }
    override suspend fun insertBookings(bookings: List<BookingEntity>) {
        val map = bookingsFlow.value.associateBy { it.id }.toMutableMap()
        bookings.forEach { map[it.id] = it }
        bookingsFlow.value = map.values.toList()
    }
    override suspend fun insertBooking(booking: BookingEntity) = insertBookings(listOf(booking))
    override suspend fun updateBooking(booking: BookingEntity) = insertBooking(booking)

    override fun observeSubscriptions(): Flow<List<SubscriptionEntity>> = subscriptionsFlow
    override fun observeSubscriptionsForDriver(driverId: String): Flow<List<SubscriptionEntity>> =
        subscriptionsFlow.map { list -> list.filter { it.driverId == driverId } }
    override suspend fun getSubscriptionsForDriverOnce(driverId: String): List<SubscriptionEntity> =
        subscriptionsFlow.value.filter { it.driverId == driverId }
    override suspend fun getSubscriptionById(subscriptionId: String): SubscriptionEntity? =
        subscriptionsFlow.value.firstOrNull { it.id == subscriptionId }
    override suspend fun insertSubscriptions(subscriptions: List<SubscriptionEntity>) {
        val map = subscriptionsFlow.value.associateBy { it.id }.toMutableMap()
        subscriptions.forEach { map[it.id] = it }
        subscriptionsFlow.value = map.values.toList()
    }
    override suspend fun insertSubscription(subscription: SubscriptionEntity) = insertSubscriptions(listOf(subscription))
    override suspend fun updateSubscription(subscription: SubscriptionEntity) = insertSubscription(subscription)

    override fun observePayments(): Flow<List<PaymentEntity>> = paymentsFlow
    override fun observePaymentsForDriver(driverId: String): Flow<List<PaymentEntity>> =
        paymentsFlow.map { list -> list.filter { it.driverId == driverId } }
    override suspend fun insertPayments(payments: List<PaymentEntity>) {
        val map = paymentsFlow.value.associateBy { it.id }.toMutableMap()
        payments.forEach { map[it.id] = it }
        paymentsFlow.value = map.values.toList()
    }
    override suspend fun insertPayment(payment: PaymentEntity) = insertPayments(listOf(payment))

    override fun observeAllMessages(): Flow<List<MessageEntity>> = messagesFlow
    override fun observeMessagesForBooking(bookingId: String): Flow<List<MessageEntity>> =
        messagesFlow.map { list -> list.filter { it.bookingId == bookingId } }
    override suspend fun insertMessages(messages: List<MessageEntity>) {
        val map = messagesFlow.value.associateBy { it.id }.toMutableMap()
        messages.forEach { map[it.id] = it }
        messagesFlow.value = map.values.toList()
    }
    override suspend fun insertMessage(message: MessageEntity) = insertMessages(listOf(message))
    override suspend fun markBookingMessagesRead(bookingId: String, receiverId: String) {
        messagesFlow.value = messagesFlow.value.map {
            if (it.bookingId == bookingId && it.receiverId == receiverId) it.copy(isRead = true) else it
        }
    }

    override fun observeNotificationsForUser(userId: String): Flow<List<NotificationEntity>> =
        notificationsFlow.map { list -> list.filter { it.userId == userId } }
    override suspend fun insertNotifications(notifications: List<NotificationEntity>) {
        val map = notificationsFlow.value.associateBy { it.id }.toMutableMap()
        notifications.forEach { map[it.id] = it }
        notificationsFlow.value = map.values.toList()
    }
    override suspend fun insertNotification(notification: NotificationEntity) = insertNotifications(listOf(notification))
    override suspend fun markNotificationRead(notificationId: String) {
        notificationsFlow.value = notificationsFlow.value.map {
            if (it.id == notificationId) it.copy(isRead = true) else it
        }
    }
    override suspend fun markAllNotificationsRead(userId: String) {
        notificationsFlow.value = notificationsFlow.value.map {
            if (it.userId == userId) it.copy(isRead = true) else it
        }
    }

    override fun observeAllTickets(): Flow<List<SupportTicketEntity>> = ticketsFlow
    override fun observeTicketsForUser(userId: String): Flow<List<SupportTicketEntity>> =
        ticketsFlow.map { list -> list.filter { it.userId == userId } }
    override suspend fun getTicketById(ticketId: String): SupportTicketEntity? =
        ticketsFlow.value.firstOrNull { it.id == ticketId }
    override suspend fun insertTickets(tickets: List<SupportTicketEntity>) {
        val map = ticketsFlow.value.associateBy { it.id }.toMutableMap()
        tickets.forEach { map[it.id] = it }
        ticketsFlow.value = map.values.toList()
    }
    override suspend fun insertTicket(ticket: SupportTicketEntity) = insertTickets(listOf(ticket))
    override suspend fun updateTicket(ticket: SupportTicketEntity) = insertTicket(ticket)

    override fun observeWhatsAppInquiries(): Flow<List<WhatsAppInquiryEntity>> = inquiriesFlow
    override suspend fun getWhatsAppInquiryById(inquiryId: String): WhatsAppInquiryEntity? =
        inquiriesFlow.value.firstOrNull { it.id == inquiryId }
    override suspend fun insertWhatsAppInquiries(inquiries: List<WhatsAppInquiryEntity>) {
        val map = inquiriesFlow.value.associateBy { it.id }.toMutableMap()
        inquiries.forEach { map[it.id] = it }
        inquiriesFlow.value = map.values.toList()
    }
    override suspend fun updateWhatsAppInquiry(inquiry: WhatsAppInquiryEntity) = insertWhatsAppInquiries(listOf(inquiry))

    override fun observeAdminSettings(): Flow<AdminSettingsEntity?> = adminSettingsFlow
    override suspend fun getAdminSettingsOnce(): AdminSettingsEntity? = adminSettingsFlow.value
    override suspend fun saveAdminSettings(settings: AdminSettingsEntity) { adminSettingsFlow.value = settings }

    override fun observeAdminNotificationLogs(): Flow<List<AdminNotificationLogEntity>> = adminNotifLogsFlow
    override suspend fun insertAdminNotificationLogs(logs: List<AdminNotificationLogEntity>) {
        val map = adminNotifLogsFlow.value.associateBy { it.id }.toMutableMap()
        logs.forEach { map[it.id] = it }
        adminNotifLogsFlow.value = map.values.toList()
    }
    override suspend fun insertAdminNotificationLog(log: AdminNotificationLogEntity) = insertAdminNotificationLogs(listOf(log))
}

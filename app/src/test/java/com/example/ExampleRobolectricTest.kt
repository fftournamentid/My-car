package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.RedRouteDatabase
import com.example.data.model.BookingStatus
import com.example.data.model.SubscriptionPlan
import com.example.data.repository.AuthResult
import com.example.data.repository.RideRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: RedRouteDatabase
    private lateinit var repository: RideRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, RedRouteDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RideRepository(database.redRouteDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `app name matches RedRoute`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("RedRoute", appName)
    }

    @Test
    fun `demo login, eligible vehicle filtering, and booking progression work end to end`() = runTest {
        repository.ensureSeeded()

        val login = repository.loginCustomer("customer@demo.com", "123456")
        assertTrue(login is AuthResult.Success)

        val eligible = repository.observeEligibleVehicles("Rose Garden", "Airport").first()
        assertEquals(12, eligible.size)
        assertTrue(eligible.all { it.driver.isEligibleForCustomerBooking() && it.vehicle.isAvailable })

        val customer = repository.observeCustomerForUser("usr_cust_01").first()!!
        val booking = repository.createBooking(
            customer = customer,
            vehicleWithDriver = eligible.first(),
            pickupAddress = "14 Rose Garden Avenue",
            destinationAddress = "Central International Airport",
            paymentMethod = "RedRoute Wallet (Demo)",
            promoCode = "RED50"
        )
        assertTrue(booking.bookingCode.startsWith("RR-"))
        assertEquals(BookingStatus.SEARCHING, booking.status)

        assertEquals(BookingStatus.DRIVER_ASSIGNED, repository.advanceBookingStatus(booking.id))
        assertEquals(BookingStatus.ACCEPTED, repository.advanceBookingStatus(booking.id))
        assertEquals(BookingStatus.DRIVER_ARRIVING, repository.advanceBookingStatus(booking.id))
        assertEquals(BookingStatus.TRIP_STARTED, repository.advanceBookingStatus(booking.id))
        assertEquals(BookingStatus.COMPLETED, repository.advanceBookingStatus(booking.id))
    }

    @Test
    fun `driver login, shared booking sync, and subscription access control work end to end`() = runTest {
        repository.ensureSeeded()

        val driverLogin = repository.loginDriver("driver@demo.com", "123456")
        assertTrue(driverLogin is AuthResult.Success)

        // Marcus Vance (drv_07) starts eligible and visible to customers
        val initialEligible = repository.observeEligibleVehicles("Rose Garden", "Airport").first()
        assertTrue(initialEligible.any { it.driver.id == "drv_07" })

        // Expiring subscription hides vehicle from Customer search
        repository.simulateExpireDriverSubscription("drv_07")
        val afterExpiry = repository.observeEligibleVehicles("Rose Garden", "Airport").first()
        assertFalse(afterExpiry.any { it.driver.id == "drv_07" })

        // Renewing Quarterly Plan restores visibility
        val renewed = repository.activateDriverSubscription("drv_07", SubscriptionPlan.QUARTERLY, "UPI Demo")
        assertTrue(renewed != null)
        val afterRenewal = repository.observeEligibleVehicles("Rose Garden", "Airport").first()
        assertTrue(afterRenewal.any { it.driver.id == "drv_07" })
    }

    @Test
    fun `hidden admin auth, RBAC protection, and cross-module updates work end to end`() = runTest {
        repository.ensureSeeded()

        // Wrong password for hidden admin email is rejected
        val badAdmin = repository.loginCustomer("admin@gmail.com", "wrongpass")
        assertTrue(badAdmin is AuthResult.Error)

        // Customer cannot execute Admin mutations (RBAC)
        repository.loginCustomer("customer@demo.com", "123456")
        assertFalse(repository.admin.approveDriver("drv_11"))

        // Hidden Admin login succeeds via standard login flow
        val adminLogin = repository.loginCustomer("admin@gmail.com", "123456")
        assertTrue(adminLogin is AuthResult.Success)
        assertEquals(com.example.data.model.UserRole.ADMIN, (adminLogin as AuthResult.Success).user.role)

        // Admin approves pending driver drv_11 and broadcasts notification to customers
        assertTrue(repository.admin.approveDriver("drv_11"))
        val delivered = repository.admin.sendBroadcastNotification(
            audienceMode = "ALL_CUSTOMERS",
            selectedUserId = null,
            title = "Admin Test Alert",
            message = "Synced to customer notifications"
        )
        assertTrue(delivered >= 3)
        val customerNotifs = repository.observeNotifications("usr_cust_01").first()
        assertTrue(customerNotifs.any { it.title == "Admin Test Alert" })
    }
}

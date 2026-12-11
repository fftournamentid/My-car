package com.example.data.model

enum class UserRole {
    CUSTOMER,
    DRIVER,
    ADMIN
}

enum class VerificationStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

enum class VehicleCategory(
    val displayName: String,
    val subtitle: String,
    val baseFare: Double,
    val perKmRate: Double,
    val seats: Int
) {
    BIKE("Bike", "Fastest solo commute", 25.0, 7.5, 1),
    AUTO("Auto", "Breezy local rides", 35.0, 11.0, 3),
    HATCHBACK("Hatchback", "Everyday compact AC", 55.0, 14.0, 4),
    SEDAN("Sedan", "Spacious city comfort", 75.0, 17.5, 4),
    SUV("SUV", "Extra legroom & group rides", 105.0, 22.0, 6)
}

enum class BookingStatus(val label: String, val stepIndex: Int) {
    SEARCHING("Searching", 0),
    DRIVER_ASSIGNED("Driver Assigned", 1),
    ACCEPTED("Accepted", 2),
    DRIVER_ARRIVING("Driver Arriving", 3),
    TRIP_STARTED("Trip Started", 4),
    COMPLETED("Completed", 5),
    CANCELLED("Cancelled", -1);

    fun isActive(): Boolean = this != COMPLETED && this != CANCELLED
}

enum class SubscriptionStatus(val label: String) {
    ACTIVE("Active"),
    EXPIRED("Expired"),
    PENDING("Pending")
}

enum class SubscriptionPlan(
    val code: String,
    val title: String,
    val price: Double,
    val durationDays: Int,
    val tagline: String,
    val perks: List<String>
) {
    MONTHLY(
        code = "MONTHLY_299",
        title = "Monthly Partner Plan",
        price = 299.0,
        durationDays = 30,
        tagline = "Flexible 30-day active listing",
        perks = listOf(
            "Visible in Customer vehicle search",
            "Unlimited demo ride requests",
            "0% simulated booking commission",
            "Instant renewal anytime"
        )
    ),
    QUARTERLY(
        code = "QUARTERLY_799",
        title = "Quarterly Pro Plan",
        price = 799.0,
        durationDays = 90,
        tagline = "Save ₹98 over 3 months • Best Value",
        perks = listOf(
            "90 days uninterrupted customer visibility",
            "Priority demo ride matching",
            "0% simulated booking commission",
            "Extended expiry reminder alerts"
        )
    )
}

enum class PaymentStatus(val label: String) {
    PENDING("Pending"),
    COMPLETED("Completed"),
    REFUNDED("Refunded")
}

enum class NotificationType {
    BOOKING,
    PROMO,
    SYSTEM,
    MESSAGE,
    SUBSCRIPTION,
    APPROVAL
}

enum class TicketStatus(val label: String) {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved")
}

data class User(
    val id: String,
    val email: String,
    val password: String,
    val fullName: String,
    val phone: String,
    val role: UserRole,
    val profilePhotoTag: String = "default",
    val isActive: Boolean = true,
    val createdAt: Long
)

data class Customer(
    val id: String,
    val userId: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val homeAddress: String,
    val workAddress: String,
    val rating: Double,
    val totalRides: Int,
    val totalSpent: Double,
    val avatarColorHex: Long,
    val createdAt: Long
)

data class Driver(
    val id: String,
    val userId: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val address: String = "Metro Central, Sector 4",
    val profilePhotoTag: String = "driver_portrait",
    val licenseNumber: String,
    val rating: Double,
    val totalTrips: Int,
    val yearsExperience: Int,
    val city: String,
    val isApproved: Boolean,
    val isActive: Boolean,
    val isSubscribed: Boolean,
    val isAvailable: Boolean,
    val isOnline: Boolean = isAvailable,
    val verificationStatus: VerificationStatus = if (isApproved) VerificationStatus.APPROVED else VerificationStatus.PENDING,
    val drivingLicenceDoc: String = "DEMO_DL_VERIFIED.pdf",
    val rcDoc: String = "DEMO_RC_VERIFIED.pdf",
    val insuranceDoc: String = "DEMO_INSURANCE_VERIFIED.pdf",
    val rejectionNote: String? = null,
    val vehicleId: String,
    val avatarColorHex: Long,
    val bio: String,
    val createdAt: Long
) {
    fun isEligibleForCustomerBooking(): Boolean =
        verificationStatus == VerificationStatus.APPROVED &&
            isApproved &&
            isActive &&
            isSubscribed &&
            isOnline &&
            isAvailable
}

data class Vehicle(
    val id: String,
    val driverId: String,
    val category: VehicleCategory,
    val make: String,
    val model: String,
    val year: Int,
    val color: String,
    val registrationNumber: String,
    val seats: Int,
    val baseFare: Double,
    val perKmRate: Double,
    val etaMinutes: Int,
    val distanceKm: Double,
    val isAvailable: Boolean,
    val acAvailable: Boolean,
    val features: List<String>,
    val verificationStatus: VerificationStatus = VerificationStatus.APPROVED,
    val vehiclePhotoTag: String = "sedan_crimson",
    val rcNumber: String = "RC-MH12-DEMO-901",
    val insuranceNumber: String = "INS-RR-DEMO-2026"
) {
    fun isVehicleEligible(): Boolean =
        verificationStatus == VerificationStatus.APPROVED && isAvailable
}

data class Booking(
    val id: String,
    val bookingCode: String,
    val customerId: String,
    val driverId: String,
    val vehicleId: String,
    val vehicleCategory: VehicleCategory,
    val pickupAddress: String,
    val destinationAddress: String,
    val distanceKm: Double,
    val estimatedMinutes: Int,
    val fareAmount: Double,
    val discountAmount: Double = 0.0,
    val status: BookingStatus,
    val paymentMethod: String,
    val createdAt: Long,
    val updatedAt: Long,
    val cancellationReason: String? = null,
    val customerRating: Int? = null,
    val customerReview: String? = null
)

data class Subscription(
    val id: String,
    val driverId: String,
    val planCode: String = SubscriptionPlan.MONTHLY.code,
    val planName: String,
    val monthlyFee: Double,
    val durationDays: Int = 30,
    val status: SubscriptionStatus,
    val startDate: Long,
    val endDate: Long,
    val paymentReference: String = "DEMO-SUB-REF"
) {
    fun remainingDays(nowMs: Long = System.currentTimeMillis()): Int {
        if (status != SubscriptionStatus.ACTIVE) return 0
        val diff = endDate - nowMs
        if (diff <= 0L) return 0
        return ((diff + 86_399_999L) / 86_400_000L).toInt()
    }

    fun isCurrentlyValid(nowMs: Long = System.currentTimeMillis()): Boolean =
        status == SubscriptionStatus.ACTIVE && endDate > nowMs
}

data class Payment(
    val id: String,
    val bookingId: String,
    val customerId: String,
    val driverId: String,
    val amount: Double,
    val method: String,
    val status: PaymentStatus,
    val referenceCode: String,
    val createdAt: Long
)

data class Message(
    val id: String,
    val bookingId: String,
    val senderId: String,
    val receiverId: String,
    val senderName: String,
    val senderRole: UserRole,
    val text: String,
    val timestamp: Long,
    val isRead: Boolean
)

data class AppNotification(
    val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val type: NotificationType,
    val relatedBookingId: String? = null,
    val timestamp: Long,
    val isRead: Boolean
)

data class SupportTicket(
    val id: String,
    val userId: String,
    val userRole: UserRole = UserRole.CUSTOMER,
    val userName: String = "Demo User",
    val bookingId: String?,
    val subject: String,
    val description: String,
    val status: TicketStatus,
    val adminResponse: String? = null,
    val createdAt: Long,
    val updatedAt: Long = createdAt
)

enum class InquiryStatus(val label: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved")
}

data class WhatsAppInquiry(
    val id: String,
    val customerName: String,
    val phone: String,
    val message: String,
    val status: InquiryStatus,
    val adminNote: String? = null,
    val createdAt: Long,
    val updatedAt: Long = createdAt
)

data class AdminSettings(
    val appName: String = "RedRoute",
    val monthlySubscriptionPrice: Double = 299.0,
    val quarterlySubscriptionPrice: Double = 799.0,
    val bookingCommissionPercent: Double = 10.0,
    val supportEmail: String = "support@redroute.demo",
    val supportPhone: String = "+91 1800-555-0199",
    val whatsappSupportNumber: String = "+91 98200 00199",
    val maintenanceMode: Boolean = false,
    val autoApproveNewVehicles: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

data class AdminNotificationLog(
    val id: String,
    val title: String,
    val message: String,
    val audienceLabel: String,
    val targetCount: Int,
    val createdAt: Long
)

data class AdminDashboardStats(
    val totalCustomers: Int = 0,
    val totalDrivers: Int = 0,
    val verifiedDrivers: Int = 0,
    val pendingDriverApprovals: Int = 0,
    val totalVehicles: Int = 0,
    val activeBookings: Int = 0,
    val completedBookings: Int = 0,
    val cancelledBookings: Int = 0,
    val activeSubscriptions: Int = 0,
    val expiredSubscriptions: Int = 0,
    val monthlyRevenue: Double = 0.0,
    val quarterlyRevenue: Double = 0.0,
    val totalRevenue: Double = 0.0
)

data class CustomerAdminBundle(
    val customer: Customer,
    val isAccountActive: Boolean,
    val totalBookings: Int,
    val completedBookings: Int,
    val cancelledBookings: Int,
    val bookings: List<Booking>
)

data class DriverAdminBundle(
    val driver: Driver,
    val isUserAccountActive: Boolean,
    val vehicle: Vehicle?,
    val subscriptions: List<Subscription>,
    val activeSubscription: Subscription?,
    val bookings: List<Booking>,
    val reviews: List<Booking>
)

data class VehicleAdminBundle(
    val vehicle: Vehicle,
    val driver: Driver?
)

data class SubscriptionAdminBundle(
    val subscription: Subscription,
    val driver: Driver?
)

data class PaymentAdminBundle(
    val payment: Payment,
    val payerName: String,
    val driverName: String?,
    val isSubscriptionPayment: Boolean
)

data class AdminReportsSummary(
    val totalBookings: Int = 0,
    val dailyBookings: Int = 0,
    val weeklyBookings: Int = 0,
    val monthlyBookings: Int = 0,
    val completedBookings: Int = 0,
    val cancelledBookings: Int = 0,
    val totalCustomers: Int = 0,
    val newCustomersLast30d: Int = 0,
    val totalDrivers: Int = 0,
    val approvedDrivers: Int = 0,
    val pendingDrivers: Int = 0,
    val rejectedDrivers: Int = 0,
    val activeSubscriptions: Int = 0,
    val expiredSubscriptions: Int = 0,
    val monthlyPlansCount: Int = 0,
    val quarterlyPlansCount: Int = 0,
    val rideRevenue: Double = 0.0,
    val subscriptionRevenue: Double = 0.0,
    val totalRevenue: Double = 0.0,
    val bookingsByCategory: Map<VehicleCategory, Int> = emptyMap()
)

data class VehicleWithDriver(
    val vehicle: Vehicle,
    val driver: Driver,
    val estimatedFare: Double,
    val tripDistanceKm: Double
)

data class BookingDetailsBundle(
    val booking: Booking,
    val driver: Driver?,
    val vehicle: Vehicle?,
    val payment: Payment?,
    val customer: Customer? = null
)

data class ChatConversationSummary(
    val bookingId: String,
    val bookingCode: String,
    val driver: Driver,
    val vehicleLabel: String,
    val lastMessage: String,
    val lastTimestamp: Long,
    val unreadCount: Int,
    val counterpartName: String = driver.fullName
)

data class DriverEarningsSummary(
    val dailyEarnings: Double = 0.0,
    val weeklyEarnings: Double = 0.0,
    val monthlyEarnings: Double = 0.0,
    val todayBookingsCount: Int = 0,
    val totalBookingsCount: Int = 0,
    val completedTripsCount: Int = 0,
    val pendingRequestsCount: Int = 0
)

data class PopularDestination(
    val id: String,
    val name: String,
    val area: String,
    val distanceHintKm: Double,
    val tag: String
)

data class PromoBanner(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val code: String,
    val discountFlat: Double
)

data class UserSession(
    val activeUserId: String? = null,
    val activeRole: UserRole? = null,
    val hasSeenWelcome: Boolean = false,
    val pushNotificationsEnabled: Boolean = true,
    val promoAlertsEnabled: Boolean = true,
    val autoAdvanceDemoBooking: Boolean = true
)

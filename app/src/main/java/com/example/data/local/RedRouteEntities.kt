package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AdminNotificationLog
import com.example.data.model.AdminSettings
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.Customer
import com.example.data.model.Driver
import com.example.data.model.InquiryStatus
import com.example.data.model.Message
import com.example.data.model.NotificationType
import com.example.data.model.Payment
import com.example.data.model.PaymentStatus
import com.example.data.model.Subscription
import com.example.data.model.SubscriptionStatus
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.model.Vehicle
import com.example.data.model.VehicleCategory
import com.example.data.model.VerificationStatus
import com.example.data.model.WhatsAppInquiry

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val password: String,
    val fullName: String,
    val phone: String,
    val role: String,
    val profilePhotoTag: String,
    val isActive: Boolean,
    val createdAt: Long
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String,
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

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val address: String,
    val profilePhotoTag: String,
    val licenseNumber: String,
    val rating: Double,
    val totalTrips: Int,
    val yearsExperience: Int,
    val city: String,
    val isApproved: Boolean,
    val isActive: Boolean,
    val isSubscribed: Boolean,
    val isAvailable: Boolean,
    val isOnline: Boolean,
    val verificationStatus: String,
    val drivingLicenceDoc: String,
    val rcDoc: String,
    val insuranceDoc: String,
    val rejectionNote: String?,
    val vehicleId: String,
    val avatarColorHex: Long,
    val bio: String,
    val createdAt: Long
)

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey val id: String,
    val driverId: String,
    val category: String,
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
    val featuresCsv: String,
    val verificationStatus: String,
    val vehiclePhotoTag: String,
    val rcNumber: String,
    val insuranceNumber: String
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val bookingCode: String,
    val customerId: String,
    val driverId: String,
    val vehicleId: String,
    val vehicleCategory: String,
    val pickupAddress: String,
    val destinationAddress: String,
    val distanceKm: Double,
    val estimatedMinutes: Int,
    val fareAmount: Double,
    val discountAmount: Double,
    val status: String,
    val paymentMethod: String,
    val createdAt: Long,
    val updatedAt: Long,
    val cancellationReason: String?,
    val customerRating: Int?,
    val customerReview: String?
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val id: String,
    val driverId: String,
    val planCode: String,
    val planName: String,
    val monthlyFee: Double,
    val durationDays: Int,
    val status: String,
    val startDate: Long,
    val endDate: Long,
    val paymentReference: String
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val bookingId: String,
    val customerId: String,
    val driverId: String,
    val amount: Double,
    val method: String,
    val status: String,
    val referenceCode: String,
    val createdAt: Long
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val bookingId: String,
    val senderId: String,
    val receiverId: String,
    val senderName: String,
    val senderRole: String,
    val text: String,
    val timestamp: Long,
    val isRead: Boolean
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val type: String,
    val relatedBookingId: String?,
    val timestamp: Long,
    val isRead: Boolean
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userRole: String,
    val userName: String,
    val bookingId: String?,
    val subject: String,
    val description: String,
    val status: String,
    val adminResponse: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "whatsapp_inquiries")
data class WhatsAppInquiryEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val phone: String,
    val message: String,
    val status: String,
    val adminNote: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "admin_settings")
data class AdminSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val appName: String,
    val monthlySubscriptionPrice: Double,
    val quarterlySubscriptionPrice: Double,
    val bookingCommissionPercent: Double,
    val supportEmail: String,
    val supportPhone: String,
    val whatsappSupportNumber: String,
    val maintenanceMode: Boolean,
    val autoApproveNewVehicles: Boolean,
    val updatedAt: Long
)

@Entity(tableName = "admin_notification_logs")
data class AdminNotificationLogEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val audienceLabel: String,
    val targetCount: Int,
    val createdAt: Long
)

@Entity(tableName = "app_session")
data class SessionEntity(
    @PrimaryKey val id: Int = 1,
    val activeUserId: String?,
    val activeRole: String?,
    val hasSeenWelcome: Boolean,
    val pushNotificationsEnabled: Boolean,
    val promoAlertsEnabled: Boolean,
    val autoAdvanceDemoBooking: Boolean
)

// Mappers
fun UserEntity.toDomain() = User(
    id = id,
    email = email,
    password = password,
    fullName = fullName,
    phone = phone,
    role = UserRole.valueOf(role),
    profilePhotoTag = profilePhotoTag,
    isActive = isActive,
    createdAt = createdAt
)

fun User.toEntity() = UserEntity(
    id = id,
    email = email,
    password = password,
    fullName = fullName,
    phone = phone,
    role = role.name,
    profilePhotoTag = profilePhotoTag,
    isActive = isActive,
    createdAt = createdAt
)

fun CustomerEntity.toDomain() = Customer(
    id = id,
    userId = userId,
    fullName = fullName,
    email = email,
    phone = phone,
    homeAddress = homeAddress,
    workAddress = workAddress,
    rating = rating,
    totalRides = totalRides,
    totalSpent = totalSpent,
    avatarColorHex = avatarColorHex,
    createdAt = createdAt
)

fun Customer.toEntity() = CustomerEntity(
    id = id,
    userId = userId,
    fullName = fullName,
    email = email,
    phone = phone,
    homeAddress = homeAddress,
    workAddress = workAddress,
    rating = rating,
    totalRides = totalRides,
    totalSpent = totalSpent,
    avatarColorHex = avatarColorHex,
    createdAt = createdAt
)

fun DriverEntity.toDomain() = Driver(
    id = id,
    userId = userId,
    fullName = fullName,
    email = email,
    phone = phone,
    address = address,
    profilePhotoTag = profilePhotoTag,
    licenseNumber = licenseNumber,
    rating = rating,
    totalTrips = totalTrips,
    yearsExperience = yearsExperience,
    city = city,
    isApproved = isApproved,
    isActive = isActive,
    isSubscribed = isSubscribed,
    isAvailable = isAvailable,
    isOnline = isOnline,
    verificationStatus = VerificationStatus.valueOf(verificationStatus),
    drivingLicenceDoc = drivingLicenceDoc,
    rcDoc = rcDoc,
    insuranceDoc = insuranceDoc,
    rejectionNote = rejectionNote,
    vehicleId = vehicleId,
    avatarColorHex = avatarColorHex,
    bio = bio,
    createdAt = createdAt
)

fun Driver.toEntity() = DriverEntity(
    id = id,
    userId = userId,
    fullName = fullName,
    email = email,
    phone = phone,
    address = address,
    profilePhotoTag = profilePhotoTag,
    licenseNumber = licenseNumber,
    rating = rating,
    totalTrips = totalTrips,
    yearsExperience = yearsExperience,
    city = city,
    isApproved = isApproved,
    isActive = isActive,
    isSubscribed = isSubscribed,
    isAvailable = isAvailable,
    isOnline = isOnline,
    verificationStatus = verificationStatus.name,
    drivingLicenceDoc = drivingLicenceDoc,
    rcDoc = rcDoc,
    insuranceDoc = insuranceDoc,
    rejectionNote = rejectionNote,
    vehicleId = vehicleId,
    avatarColorHex = avatarColorHex,
    bio = bio,
    createdAt = createdAt
)

fun VehicleEntity.toDomain() = Vehicle(
    id = id,
    driverId = driverId,
    category = VehicleCategory.valueOf(category),
    make = make,
    model = model,
    year = year,
    color = color,
    registrationNumber = registrationNumber,
    seats = seats,
    baseFare = baseFare,
    perKmRate = perKmRate,
    etaMinutes = etaMinutes,
    distanceKm = distanceKm,
    isAvailable = isAvailable,
    acAvailable = acAvailable,
    features = if (featuresCsv.isBlank()) emptyList() else featuresCsv.split("|"),
    verificationStatus = VerificationStatus.valueOf(verificationStatus),
    vehiclePhotoTag = vehiclePhotoTag,
    rcNumber = rcNumber,
    insuranceNumber = insuranceNumber
)

fun Vehicle.toEntity() = VehicleEntity(
    id = id,
    driverId = driverId,
    category = category.name,
    make = make,
    model = model,
    year = year,
    color = color,
    registrationNumber = registrationNumber,
    seats = seats,
    baseFare = baseFare,
    perKmRate = perKmRate,
    etaMinutes = etaMinutes,
    distanceKm = distanceKm,
    isAvailable = isAvailable,
    acAvailable = acAvailable,
    featuresCsv = features.joinToString("|"),
    verificationStatus = verificationStatus.name,
    vehiclePhotoTag = vehiclePhotoTag,
    rcNumber = rcNumber,
    insuranceNumber = insuranceNumber
)

fun BookingEntity.toDomain() = Booking(
    id = id,
    bookingCode = bookingCode,
    customerId = customerId,
    driverId = driverId,
    vehicleId = vehicleId,
    vehicleCategory = VehicleCategory.valueOf(vehicleCategory),
    pickupAddress = pickupAddress,
    destinationAddress = destinationAddress,
    distanceKm = distanceKm,
    estimatedMinutes = estimatedMinutes,
    fareAmount = fareAmount,
    discountAmount = discountAmount,
    status = BookingStatus.valueOf(status),
    paymentMethod = paymentMethod,
    createdAt = createdAt,
    updatedAt = updatedAt,
    cancellationReason = cancellationReason,
    customerRating = customerRating,
    customerReview = customerReview
)

fun Booking.toEntity() = BookingEntity(
    id = id,
    bookingCode = bookingCode,
    customerId = customerId,
    driverId = driverId,
    vehicleId = vehicleId,
    vehicleCategory = vehicleCategory.name,
    pickupAddress = pickupAddress,
    destinationAddress = destinationAddress,
    distanceKm = distanceKm,
    estimatedMinutes = estimatedMinutes,
    fareAmount = fareAmount,
    discountAmount = discountAmount,
    status = status.name,
    paymentMethod = paymentMethod,
    createdAt = createdAt,
    updatedAt = updatedAt,
    cancellationReason = cancellationReason,
    customerRating = customerRating,
    customerReview = customerReview
)

fun SubscriptionEntity.toDomain() = Subscription(
    id = id,
    driverId = driverId,
    planCode = planCode,
    planName = planName,
    monthlyFee = monthlyFee,
    durationDays = durationDays,
    status = SubscriptionStatus.valueOf(status),
    startDate = startDate,
    endDate = endDate,
    paymentReference = paymentReference
)

fun Subscription.toEntity() = SubscriptionEntity(
    id = id,
    driverId = driverId,
    planCode = planCode,
    planName = planName,
    monthlyFee = monthlyFee,
    durationDays = durationDays,
    status = status.name,
    startDate = startDate,
    endDate = endDate,
    paymentReference = paymentReference
)

fun PaymentEntity.toDomain() = Payment(
    id = id,
    bookingId = bookingId,
    customerId = customerId,
    driverId = driverId,
    amount = amount,
    method = method,
    status = PaymentStatus.valueOf(status),
    referenceCode = referenceCode,
    createdAt = createdAt
)

fun Payment.toEntity() = PaymentEntity(
    id = id,
    bookingId = bookingId,
    customerId = customerId,
    driverId = driverId,
    amount = amount,
    method = method,
    status = status.name,
    referenceCode = referenceCode,
    createdAt = createdAt
)

fun MessageEntity.toDomain() = Message(
    id = id,
    bookingId = bookingId,
    senderId = senderId,
    receiverId = receiverId,
    senderName = senderName,
    senderRole = UserRole.valueOf(senderRole),
    text = text,
    timestamp = timestamp,
    isRead = isRead
)

fun Message.toEntity() = MessageEntity(
    id = id,
    bookingId = bookingId,
    senderId = senderId,
    receiverId = receiverId,
    senderName = senderName,
    senderRole = senderRole.name,
    text = text,
    timestamp = timestamp,
    isRead = isRead
)

fun NotificationEntity.toDomain() = AppNotification(
    id = id,
    userId = userId,
    title = title,
    body = body,
    type = NotificationType.valueOf(type),
    relatedBookingId = relatedBookingId,
    timestamp = timestamp,
    isRead = isRead
)

fun AppNotification.toEntity() = NotificationEntity(
    id = id,
    userId = userId,
    title = title,
    body = body,
    type = type.name,
    relatedBookingId = relatedBookingId,
    timestamp = timestamp,
    isRead = isRead
)

fun SupportTicketEntity.toDomain() = SupportTicket(
    id = id,
    userId = userId,
    userRole = UserRole.valueOf(userRole),
    userName = userName,
    bookingId = bookingId,
    subject = subject,
    description = description,
    status = TicketStatus.valueOf(status),
    adminResponse = adminResponse,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun SupportTicket.toEntity() = SupportTicketEntity(
    id = id,
    userId = userId,
    userRole = userRole.name,
    userName = userName,
    bookingId = bookingId,
    subject = subject,
    description = description,
    status = status.name,
    adminResponse = adminResponse,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun WhatsAppInquiryEntity.toDomain() = WhatsAppInquiry(
    id = id,
    customerName = customerName,
    phone = phone,
    message = message,
    status = InquiryStatus.valueOf(status),
    adminNote = adminNote,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun WhatsAppInquiry.toEntity() = WhatsAppInquiryEntity(
    id = id,
    customerName = customerName,
    phone = phone,
    message = message,
    status = status.name,
    adminNote = adminNote,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun AdminSettingsEntity.toDomain() = AdminSettings(
    appName = appName,
    monthlySubscriptionPrice = monthlySubscriptionPrice,
    quarterlySubscriptionPrice = quarterlySubscriptionPrice,
    bookingCommissionPercent = bookingCommissionPercent,
    supportEmail = supportEmail,
    supportPhone = supportPhone,
    whatsappSupportNumber = whatsappSupportNumber,
    maintenanceMode = maintenanceMode,
    autoApproveNewVehicles = autoApproveNewVehicles,
    updatedAt = updatedAt
)

fun AdminSettings.toEntity() = AdminSettingsEntity(
    id = 1,
    appName = appName,
    monthlySubscriptionPrice = monthlySubscriptionPrice,
    quarterlySubscriptionPrice = quarterlySubscriptionPrice,
    bookingCommissionPercent = bookingCommissionPercent,
    supportEmail = supportEmail,
    supportPhone = supportPhone,
    whatsappSupportNumber = whatsappSupportNumber,
    maintenanceMode = maintenanceMode,
    autoApproveNewVehicles = autoApproveNewVehicles,
    updatedAt = updatedAt
)

fun AdminNotificationLogEntity.toDomain() = AdminNotificationLog(
    id = id,
    title = title,
    message = message,
    audienceLabel = audienceLabel,
    targetCount = targetCount,
    createdAt = createdAt
)

fun AdminNotificationLog.toEntity() = AdminNotificationLogEntity(
    id = id,
    title = title,
    message = message,
    audienceLabel = audienceLabel,
    targetCount = targetCount,
    createdAt = createdAt
)

fun SessionEntity.toDomain() = UserSession(
    activeUserId = activeUserId,
    activeRole = activeRole?.let { UserRole.valueOf(it) },
    hasSeenWelcome = hasSeenWelcome,
    pushNotificationsEnabled = pushNotificationsEnabled,
    promoAlertsEnabled = promoAlertsEnabled,
    autoAdvanceDemoBooking = autoAdvanceDemoBooking
)

fun UserSession.toEntity() = SessionEntity(
    id = 1,
    activeUserId = activeUserId,
    activeRole = activeRole?.name,
    hasSeenWelcome = hasSeenWelcome,
    pushNotificationsEnabled = pushNotificationsEnabled,
    promoAlertsEnabled = promoAlertsEnabled,
    autoAdvanceDemoBooking = autoAdvanceDemoBooking
)

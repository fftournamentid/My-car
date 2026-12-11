package com.example.data.local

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
import com.example.data.model.PopularDestination
import com.example.data.model.PromoBanner
import com.example.data.model.Subscription
import com.example.data.model.SubscriptionPlan
import com.example.data.model.SubscriptionStatus
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.Vehicle
import com.example.data.model.VehicleCategory
import com.example.data.model.VerificationStatus
import com.example.data.model.WhatsAppInquiry

object DemoSeedData {
    private val now = System.currentTimeMillis()
    private const val DAY_MS = 86_400_000L
    private const val HOUR_MS = 3_600_000L

    /**
     * Seeded local mock Admin account (kept strictly out of Customer/Driver DB tables).
     * Never requires registration and is never displayed on the login screen.
     */
    val demoAdminAccount = User(
        id = "usr_admin_01",
        email = "admin@gmail.com",
        password = "123456",
        fullName = "RedRoute Admin",
        phone = "+91 1800-555-0199",
        role = UserRole.ADMIN,
        profilePhotoTag = "admin_shield",
        isActive = true,
        createdAt = now - 180 * DAY_MS
    )

    val demoUsers = listOf(
        User(
            id = "usr_cust_01",
            email = "customer@demo.com",
            password = "123456",
            fullName = "Riya Kapoor",
            phone = "+91 98201 44210",
            role = UserRole.CUSTOMER,
            profilePhotoTag = "customer_default",
            isActive = true,
            createdAt = now - 60 * DAY_MS
        ),
        User(
            id = "usr_cust_02",
            email = "arjun.rider@demo.com",
            password = "123456",
            fullName = "Arjun Deshpande",
            phone = "+91 98201 55102",
            role = UserRole.CUSTOMER,
            profilePhotoTag = "customer_custom",
            isActive = true,
            createdAt = now - 45 * DAY_MS
        ),
        User(
            id = "usr_cust_03",
            email = "meera.rider@demo.com",
            password = "123456",
            fullName = "Meera Joshi",
            phone = "+91 98201 66304",
            role = UserRole.CUSTOMER,
            profilePhotoTag = "customer_custom",
            isActive = true,
            createdAt = now - 30 * DAY_MS
        ),
        // Primary Demo Driver account: driver@demo.com / 123456
        User(
            id = "usr_drv_07",
            email = "driver@demo.com",
            password = "123456",
            fullName = "Marcus Vance",
            phone = "+91 98204 77031",
            role = UserRole.DRIVER,
            profilePhotoTag = "driver_portrait",
            isActive = true,
            createdAt = now - 90 * DAY_MS
        ),
        // Additional driver accounts (usable for testing Pending / Expired / Admin in Part 3)
        User(
            id = "usr_drv_01",
            email = "aarav.driver@demo.com",
            password = "123456",
            fullName = "Aarav Mehta",
            phone = "+91 98111 20101",
            role = UserRole.DRIVER,
            profilePhotoTag = "driver_portrait",
            isActive = true,
            createdAt = now - 140 * DAY_MS
        ),
        User(
            id = "usr_drv_11",
            email = "dev.driver@demo.com",
            password = "123456",
            fullName = "Dev Patel",
            phone = "+91 98111 20111",
            role = UserRole.DRIVER,
            profilePhotoTag = "driver_badge",
            isActive = true,
            createdAt = now - 15 * DAY_MS
        ),
        User(
            id = "usr_drv_12",
            email = "farhan.driver@demo.com",
            password = "123456",
            fullName = "Farhan Shaikh",
            phone = "+91 98111 20112",
            role = UserRole.DRIVER,
            profilePhotoTag = "driver_badge",
            isActive = true,
            createdAt = now - 95 * DAY_MS
        ),
        // Reserved Admin account for Part 3
        User(
            id = "usr_admin_01",
            email = "admin@demo.com",
            password = "123456",
            fullName = "RedRoute Operations Admin",
            phone = "+91 90000 10001",
            role = UserRole.ADMIN,
            profilePhotoTag = "admin",
            isActive = true,
            createdAt = now - 120 * DAY_MS
        )
    )

    val demoCustomers = listOf(
        Customer(
            id = "cust_01",
            userId = "usr_cust_01",
            fullName = "Riya Kapoor",
            email = "customer@demo.com",
            phone = "+91 98201 44210",
            homeAddress = "14 Rose Garden Avenue, Koregaon Park",
            workAddress = "RedRoute Tech Plaza, Baner High Street",
            rating = 4.92,
            totalRides = 18,
            totalSpent = 3420.0,
            avatarColorHex = 0xFFE23744,
            createdAt = now - 60 * DAY_MS
        ),
        Customer(
            id = "cust_02",
            userId = "usr_cust_02",
            fullName = "Arjun Deshpande",
            email = "arjun.rider@demo.com",
            phone = "+91 98201 55102",
            homeAddress = "22 Maple Crest, Aundh",
            workAddress = "Cyber Park Tower 3, Hinjewadi",
            rating = 4.88,
            totalRides = 11,
            totalSpent = 1980.0,
            avatarColorHex = 0xFF2563EB,
            createdAt = now - 45 * DAY_MS
        ),
        Customer(
            id = "cust_03",
            userId = "usr_cust_03",
            fullName = "Meera Joshi",
            email = "meera.rider@demo.com",
            phone = "+91 98201 66304",
            homeAddress = "8 Orchid Lane, Kalyani Nagar",
            workAddress = "Metro Business Center, Shivajinagar",
            rating = 4.95,
            totalRides = 9,
            totalSpent = 1540.0,
            avatarColorHex = 0xFF249B62,
            createdAt = now - 30 * DAY_MS
        )
    )

    // 15 fictional drivers: 12 eligible (approved, active, subscribed, online) + 3 non-eligible (pending, expired, rejected)
    val demoDrivers = listOf(
        Driver(
            id = "drv_01", userId = "usr_drv_01", fullName = "Aarav Mehta",
            email = "aarav.driver@demo.com", phone = "+91 98111 20101",
            address = "11 Sunrise Apartments, Wakad",
            licenseNumber = "DL-MH12-88401", rating = 4.92, totalTrips = 642,
            yearsExperience = 4, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_01", avatarColorHex = 0xFFE23744,
            bio = "Quick city bike navigator with spare ISI helmet always ready.",
            createdAt = now - 140 * DAY_MS
        ),
        Driver(
            id = "drv_02", userId = "usr_drv_02", fullName = "Priya Nair",
            email = "priya.driver@demo.com", phone = "+91 98111 20102",
            address = "42 Palm Residency, Baner",
            licenseNumber = "DL-MH12-88402", rating = 4.86, totalTrips = 418,
            yearsExperience = 3, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_02", avatarColorHex = 0xFFCB202D,
            bio = "Punctual commuter specialist covering tech parks and metro hubs.",
            createdAt = now - 110 * DAY_MS
        ),
        Driver(
            id = "drv_03", userId = "usr_drv_03", fullName = "Rajesh Kulkarni",
            email = "rajesh.driver@demo.com", phone = "+91 98111 20103",
            address = "7 Station Road, Camp",
            licenseNumber = "DL-MH12-88403", rating = 4.78, totalTrips = 1280,
            yearsExperience = 8, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_03", avatarColorHex = 0xFFD97706,
            bio = "Knows every shortcut around Old Market and Station Road.",
            createdAt = now - 200 * DAY_MS
        ),
        Driver(
            id = "drv_04", userId = "usr_drv_04", fullName = "Suresh Yadav",
            email = "suresh.driver@demo.com", phone = "+91 98111 20104",
            address = "19 Lakeview Chawl, Kothrud",
            licenseNumber = "DL-MH12-88404", rating = 4.84, totalTrips = 930,
            yearsExperience = 6, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_04", avatarColorHex = 0xFF249B62,
            bio = "Clean, smooth CNG auto with digital fare meter & rain curtains.",
            createdAt = now - 180 * DAY_MS
        ),
        Driver(
            id = "drv_05", userId = "usr_drv_05", fullName = "Vikram Deshmukh",
            email = "vikram.driver@demo.com", phone = "+91 98111 20105",
            address = "304 Silver Oak, Viman Nagar",
            licenseNumber = "DL-MH12-88405", rating = 4.91, totalTrips = 815,
            yearsExperience = 5, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_05", avatarColorHex = 0xFF2563EB,
            bio = "Chilled AC hatchback with phone charger and soothing playlists.",
            createdAt = now - 150 * DAY_MS
        ),
        Driver(
            id = "drv_06", userId = "usr_drv_06", fullName = "Neha Sharma",
            email = "neha.driver@demo.com", phone = "+91 98111 20106",
            address = "88 Park Street, Kalyani Nagar",
            licenseNumber = "DL-MH12-88406", rating = 4.88, totalTrips = 524,
            yearsExperience = 4, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_06", avatarColorHex = 0xFF9333EA,
            bio = "Top-rated safe city driver, spotless interiors and quiet rides.",
            createdAt = now - 125 * DAY_MS
        ),
        Driver(
            id = "drv_07", userId = "usr_drv_07", fullName = "Marcus Vance",
            email = "driver@demo.com", phone = "+91 98204 77031",
            address = "502 Crimson Heights, Koregaon Park",
            licenseNumber = "DL-MH12-88407", rating = 4.96, totalTrips = 1540,
            yearsExperience = 7, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            drivingLicenceDoc = "DEMO_DL_MARCUS_88407.pdf",
            rcDoc = "DEMO_RC_MH12RR7703.pdf",
            insuranceDoc = "DEMO_INS_2026_7703.pdf",
            vehicleId = "veh_07", avatarColorHex = 0xFFE23744,
            bio = "Executive sedan partner offering airport transfers and calm city trips.",
            createdAt = now - 210 * DAY_MS
        ),
        Driver(
            id = "drv_08", userId = "usr_drv_08", fullName = "Ananya Iyer",
            email = "ananya.driver@demo.com", phone = "+91 98111 20108",
            address = "16 Lotus Enclave, Aundh",
            licenseNumber = "DL-MH12-88408", rating = 4.93, totalTrips = 702,
            yearsExperience = 5, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_08", avatarColorHex = 0xFF0F766E,
            bio = "Business-class sedan with bottled water, Wi-Fi hotspot & smooth ride.",
            createdAt = now - 135 * DAY_MS
        ),
        Driver(
            id = "drv_09", userId = "usr_drv_09", fullName = "Kabir Malhotra",
            email = "kabir.driver@demo.com", phone = "+91 98111 20109",
            address = "91 Highland Villas, Kharadi",
            licenseNumber = "DL-MH12-88409", rating = 4.94, totalTrips = 1120,
            yearsExperience = 9, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_09", avatarColorHex = 0xFF1D4ED8,
            bio = "Spacious 6-seater SUV ideal for families, luggage, and airport runs.",
            createdAt = now - 220 * DAY_MS
        ),
        Driver(
            id = "drv_10", userId = "usr_drv_10", fullName = "Rohan Verma",
            email = "rohan.driver@demo.com", phone = "+91 98111 20110",
            address = "12 Cedar Avenue, Magarpatta",
            licenseNumber = "DL-MH12-88410", rating = 4.87, totalTrips = 610,
            yearsExperience = 6, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_10", avatarColorHex = 0xFFB91C1C,
            bio = "Premium SUV with panoramic comfort and extra luggage carrier.",
            createdAt = now - 105 * DAY_MS
        ),
        // Non-eligible #1: Pending Admin Approval
        Driver(
            id = "drv_11", userId = "usr_drv_11", fullName = "Dev Patel",
            email = "dev.driver@demo.com", phone = "+91 98111 20111",
            address = "25 Riverfront Towers, Hadapsar",
            licenseNumber = "DL-MH12-88411", rating = 4.65, totalTrips = 94,
            yearsExperience = 2, city = "Metro Central",
            isApproved = false, isActive = true, isSubscribed = true, isAvailable = false, isOnline = false,
            verificationStatus = VerificationStatus.PENDING,
            vehicleId = "veh_11", avatarColorHex = 0xFF6B7280,
            bio = "Pending verification for sedan fleet.",
            createdAt = now - 15 * DAY_MS
        ),
        // Non-eligible #2: Subscription Expired
        Driver(
            id = "drv_12", userId = "usr_drv_12", fullName = "Farhan Shaikh",
            email = "farhan.driver@demo.com", phone = "+91 98111 20112",
            address = "64 Garden View, Kondhwa",
            licenseNumber = "DL-MH12-88412", rating = 4.72, totalTrips = 310,
            yearsExperience = 4, city = "Metro Central",
            isApproved = true, isActive = false, isSubscribed = false, isAvailable = false, isOnline = false,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_12", avatarColorHex = 0xFF6B7280,
            bio = "Subscription renewal pending.",
            createdAt = now - 95 * DAY_MS
        ),
        // Additional Part 2 Drivers (total 15)
        Driver(
            id = "drv_13", userId = "usr_drv_13", fullName = "Siddharth Rao",
            email = "siddharth.driver@demo.com", phone = "+91 98111 20113",
            address = "31 Crestline Park, Pashan",
            licenseNumber = "DL-MH12-88413", rating = 4.89, totalTrips = 470,
            yearsExperience = 5, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_13", avatarColorHex = 0xFFEA580C,
            bio = "Eco-friendly electric sedan specialist with quiet cabin.",
            createdAt = now - 80 * DAY_MS
        ),
        Driver(
            id = "drv_14", userId = "usr_drv_14", fullName = "Kavita Joshi",
            email = "kavita.driver@demo.com", phone = "+91 98111 20114",
            address = "105 Meadow Woods, Bavdhan",
            licenseNumber = "DL-MH12-88414", rating = 4.91, totalTrips = 390,
            yearsExperience = 4, city = "Metro Central",
            isApproved = true, isActive = true, isSubscribed = true, isAvailable = true, isOnline = true,
            verificationStatus = VerificationStatus.APPROVED,
            vehicleId = "veh_14", avatarColorHex = 0xFF7C3AED,
            bio = "Safe, reliable daily hatchback commute partner.",
            createdAt = now - 72 * DAY_MS
        ),
        // Non-eligible #3: Rejected Documents (for Admin review / re-upload in Part 3)
        Driver(
            id = "drv_15", userId = "usr_drv_15", fullName = "Imran Khan",
            email = "imran.driver@demo.com", phone = "+91 98111 20115",
            address = "9 Hilltop Residency, Wanowrie",
            licenseNumber = "DL-MH12-88415", rating = 4.55, totalTrips = 42,
            yearsExperience = 2, city = "Metro Central",
            isApproved = false, isActive = false, isSubscribed = false, isAvailable = false, isOnline = false,
            verificationStatus = VerificationStatus.REJECTED,
            rejectionNote = "Demo insurance copy expired — please re-upload valid sample document.",
            vehicleId = "veh_15", avatarColorHex = 0xFF4B5563,
            bio = "Re-submitting updated demo insurance papers.",
            createdAt = now - 20 * DAY_MS
        )
    )

    // 15 fictional vehicles matching the 15 drivers
    val demoVehicles = listOf(
        Vehicle(
            id = "veh_01", driverId = "drv_01", category = VehicleCategory.BIKE,
            make = "Honda", model = "CB Shine 125", year = 2024, color = "Crimson Red",
            registrationNumber = "MH-12-RR-4021", seats = 1, baseFare = 25.0, perKmRate = 7.5,
            etaMinutes = 3, distanceKm = 0.8, isAvailable = true, acAvailable = false,
            features = listOf("Spare Helmet", "Traffic Beater", "Sanitized"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_02", driverId = "drv_02", category = VehicleCategory.BIKE,
            make = "TVS", model = "Apache RTR 160", year = 2024, color = "Pearl White",
            registrationNumber = "MH-12-RR-4188", seats = 1, baseFare = 28.0, perKmRate = 8.0,
            etaMinutes = 4, distanceKm = 1.2, isAvailable = true, acAvailable = false,
            features = listOf("Spare Helmet", "Express Pickup"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_03", driverId = "drv_03", category = VehicleCategory.AUTO,
            make = "Bajaj", model = "RE Compact CNG", year = 2023, color = "Yellow & Black",
            registrationNumber = "MH-12-RR-5209", seats = 3, baseFare = 35.0, perKmRate = 11.0,
            etaMinutes = 2, distanceKm = 0.6, isAvailable = true, acAvailable = false,
            features = listOf("Zero Surge", "Open Air", "Quick Boarding"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_04", driverId = "drv_04", category = VehicleCategory.AUTO,
            make = "Piaggio", model = "Ape City Plus", year = 2024, color = "Classic Green",
            registrationNumber = "MH-12-RR-5374", seats = 3, baseFare = 38.0, perKmRate = 11.5,
            etaMinutes = 5, distanceKm = 1.4, isAvailable = true, acAvailable = false,
            features = listOf("Extra Legroom", "Rain Curtains"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_05", driverId = "drv_05", category = VehicleCategory.HATCHBACK,
            make = "Suzuki", model = "Swift ZXi", year = 2024, color = "Solid Fire Red",
            registrationNumber = "MH-12-RR-6412", seats = 4, baseFare = 55.0, perKmRate = 14.0,
            etaMinutes = 4, distanceKm = 1.1, isAvailable = true, acAvailable = true,
            features = listOf("AC", "USB Charging", "Music System"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_06", driverId = "drv_06", category = VehicleCategory.HATCHBACK,
            make = "Hyundai", model = "i20 Sportz", year = 2024, color = "Atlas White",
            registrationNumber = "MH-12-RR-6590", seats = 4, baseFare = 60.0, perKmRate = 14.5,
            etaMinutes = 6, distanceKm = 1.9, isAvailable = true, acAvailable = true,
            features = listOf("AC", "Spacious Boot", "Top Rated"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_07", driverId = "drv_07", category = VehicleCategory.SEDAN,
            make = "Honda", model = "City ZX", year = 2025, color = "Radiant Red",
            registrationNumber = "MH-12-RR-7703", seats = 4, baseFare = 75.0, perKmRate = 17.5,
            etaMinutes = 3, distanceKm = 0.9, isAvailable = true, acAvailable = true,
            features = listOf("Dual-Zone AC", "Plush Leather", "Fast Charger", "Quiet Cabin"),
            verificationStatus = VerificationStatus.APPROVED,
            rcNumber = "RC-MH12-RR-7703",
            insuranceNumber = "INS-RR-2026-7703"
        ),
        Vehicle(
            id = "veh_08", driverId = "drv_08", category = VehicleCategory.SEDAN,
            make = "Hyundai", model = "Verna SX Turbo", year = 2025, color = "Pearl White",
            registrationNumber = "MH-12-RR-7841", seats = 4, baseFare = 80.0, perKmRate = 18.0,
            etaMinutes = 5, distanceKm = 1.6, isAvailable = true, acAvailable = true,
            features = listOf("AC", "Wi-Fi Demo", "Bottled Water"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_09", driverId = "drv_09", category = VehicleCategory.SUV,
            make = "Toyota", model = "Innova Hycross", year = 2025, color = "Super White",
            registrationNumber = "MH-12-RR-8920", seats = 6, baseFare = 105.0, perKmRate = 22.0,
            etaMinutes = 6, distanceKm = 2.1, isAvailable = true, acAvailable = true,
            features = listOf("Rear AC Vents", "Captain Seats", "3 Large Bags"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_10", driverId = "drv_10", category = VehicleCategory.SUV,
            make = "Mahindra", model = "XUV700 AX7", year = 2024, color = "Everest Red",
            registrationNumber = "MH-12-RR-9045", seats = 6, baseFare = 110.0, perKmRate = 23.0,
            etaMinutes = 7, distanceKm = 2.5, isAvailable = true, acAvailable = true,
            features = listOf("AC", "Panoramic Roof", "Group Comfort"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_11", driverId = "drv_11", category = VehicleCategory.SEDAN,
            make = "Tata", model = "Tigor XZ", year = 2023, color = "Silver",
            registrationNumber = "MH-12-RR-9111", seats = 4, baseFare = 70.0, perKmRate = 16.5,
            etaMinutes = 5, distanceKm = 1.5, isAvailable = false, acAvailable = true,
            features = listOf("AC"),
            verificationStatus = VerificationStatus.PENDING
        ),
        Vehicle(
            id = "veh_12", driverId = "drv_12", category = VehicleCategory.HATCHBACK,
            make = "Maruti", model = "Baleno Delta", year = 2023, color = "Blue",
            registrationNumber = "MH-12-RR-9222", seats = 4, baseFare = 52.0, perKmRate = 13.5,
            etaMinutes = 6, distanceKm = 1.8, isAvailable = false, acAvailable = true,
            features = listOf("AC"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_13", driverId = "drv_13", category = VehicleCategory.SEDAN,
            make = "Tata", model = "Tigor EV XZ+", year = 2025, color = "Teal White",
            registrationNumber = "MH-12-RR-9333", seats = 4, baseFare = 72.0, perKmRate = 16.0,
            etaMinutes = 4, distanceKm = 1.3, isAvailable = true, acAvailable = true,
            features = listOf("Electric Silent", "AC", "Fast USB-C"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_14", driverId = "drv_14", category = VehicleCategory.HATCHBACK,
            make = "Tata", model = "Altroz XZ", year = 2024, color = "Downtown Red",
            registrationNumber = "MH-12-RR-9444", seats = 4, baseFare = 58.0, perKmRate = 14.0,
            etaMinutes = 5, distanceKm = 1.5, isAvailable = true, acAvailable = true,
            features = listOf("5-Star Safety", "AC", "Spacious Cabin"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        Vehicle(
            id = "veh_15", driverId = "drv_15", category = VehicleCategory.SUV,
            make = "Kia", model = "Carens Prestige", year = 2023, color = "Gravity Grey",
            registrationNumber = "MH-12-RR-9555", seats = 6, baseFare = 100.0, perKmRate = 21.0,
            etaMinutes = 8, distanceKm = 2.9, isAvailable = false, acAvailable = true,
            features = listOf("AC", "6 Seats"),
            verificationStatus = VerificationStatus.REJECTED
        )
    )

    // 16 subscription records (>= 10 required), using ₹299/30d and ₹799/90d
    val demoSubscriptions = listOf(
        Subscription("sub_01", "drv_01", SubscriptionPlan.MONTHLY.code, SubscriptionPlan.MONTHLY.title, 299.0, 30, SubscriptionStatus.ACTIVE, now - 10 * DAY_MS, now + 20 * DAY_MS, "DEMO-SUB-1001"),
        Subscription("sub_02", "drv_02", SubscriptionPlan.QUARTERLY.code, SubscriptionPlan.QUARTERLY.title, 799.0, 90, SubscriptionStatus.ACTIVE, now - 25 * DAY_MS, now + 65 * DAY_MS, "DEMO-SUB-1002"),
        Subscription("sub_03", "drv_03", SubscriptionPlan.MONTHLY.code, SubscriptionPlan.MONTHLY.title, 299.0, 30, SubscriptionStatus.ACTIVE, now - 18 * DAY_MS, now + 12 * DAY_MS, "DEMO-SUB-1003"),
        Subscription("sub_04", "drv_04", SubscriptionPlan.MONTHLY.code, SubscriptionPlan.MONTHLY.title, 299.0, 30, SubscriptionStatus.ACTIVE, now - 5 * DAY_MS, now + 25 * DAY_MS, "DEMO-SUB-1004"),
        Subscription("sub_05", "drv_05", SubscriptionPlan.QUARTERLY.code, SubscriptionPlan.QUARTERLY.title, 799.0, 90, SubscriptionStatus.ACTIVE, now - 40 * DAY_MS, now + 50 * DAY_MS, "DEMO-SUB-1005"),
        Subscription("sub_06", "drv_06", SubscriptionPlan.MONTHLY.code, SubscriptionPlan.MONTHLY.title, 299.0, 30, SubscriptionStatus.ACTIVE, now - 14 * DAY_MS, now + 16 * DAY_MS, "DEMO-SUB-1006"),
        // Marcus Vance (driver@demo.com) — 1 active Quarterly + 2 past history records
        Subscription("sub_07", "drv_07", SubscriptionPlan.QUARTERLY.code, SubscriptionPlan.QUARTERLY.title, 799.0, 90, SubscriptionStatus.ACTIVE, now - 18 * DAY_MS, now + 72 * DAY_MS, "DEMO-SUB-7703"),
        Subscription("sub_07_old1", "drv_07", SubscriptionPlan.MONTHLY.code, SubscriptionPlan.MONTHLY.title, 299.0, 30, SubscriptionStatus.EXPIRED, now - 49 * DAY_MS, now - 19 * DAY_MS, "DEMO-SUB-7702"),
        Subscription("sub_07_old2", "drv_07", SubscriptionPlan.MONTHLY.code, SubscriptionPlan.MONTHLY.title, 299.0, 30, SubscriptionStatus.EXPIRED, now - 80 * DAY_MS, now - 50 * DAY_MS, "DEMO-SUB-7701"),
        Subscription("sub_08", "drv_08", SubscriptionPlan.QUARTERLY.code, SubscriptionPlan.QUARTERLY.title, 799.0, 90, SubscriptionStatus.ACTIVE, now - 30 * DAY_MS, now + 60 * DAY_MS, "DEMO-SUB-1008"),
        Subscription("sub_09", "drv_09", SubscriptionPlan.MONTHLY.code, SubscriptionPlan.MONTHLY.title, 299.0, 30, SubscriptionStatus.ACTIVE, now - 27 * DAY_MS, now + 3 * DAY_MS, "DEMO-SUB-1009"),
        Subscription("sub_10", "drv_10", SubscriptionPlan.QUARTERLY.code, SubscriptionPlan.QUARTERLY.title, 799.0, 90, SubscriptionStatus.ACTIVE, now - 12 * DAY_MS, now + 78 * DAY_MS, "DEMO-SUB-1010"),
        Subscription("sub_11", "drv_11", SubscriptionPlan.MONTHLY.code, SubscriptionPlan.MONTHLY.title, 299.0, 30, SubscriptionStatus.PENDING, now - 2 * DAY_MS, now + 28 * DAY_MS, "DEMO-SUB-1011"),
        Subscription("sub_12", "drv_12", SubscriptionPlan.MONTHLY.code, SubscriptionPlan.MONTHLY.title, 299.0, 30, SubscriptionStatus.EXPIRED, now - 34 * DAY_MS, now - 4 * DAY_MS, "DEMO-SUB-1012"),
        Subscription("sub_13", "drv_13", SubscriptionPlan.MONTHLY.code, SubscriptionPlan.MONTHLY.title, 299.0, 30, SubscriptionStatus.ACTIVE, now - 8 * DAY_MS, now + 22 * DAY_MS, "DEMO-SUB-1013"),
        Subscription("sub_14", "drv_14", SubscriptionPlan.QUARTERLY.code, SubscriptionPlan.QUARTERLY.title, 799.0, 90, SubscriptionStatus.ACTIVE, now - 16 * DAY_MS, now + 74 * DAY_MS, "DEMO-SUB-1014")
    )

    // 20 booking records (preserving bkg_1001..bkg_1003 + rich incoming requests & earnings history for driver@demo.com and fleet)
    val demoBookings = listOf(
        Booking("bkg_1001", "RR-84219", "cust_01", "drv_07", "veh_07", VehicleCategory.SEDAN, "14 Rose Garden Avenue, Koregaon Park", "Central International Airport, Terminal 2", 11.4, 26, 274.0, 50.0, BookingStatus.COMPLETED, "RedRoute Wallet (Demo)", now - 2 * DAY_MS, now - 2 * DAY_MS + 35 * 60_000L, null, 5, "Spotless Honda City and super smooth airport drop!"),
        Booking("bkg_1002", "RR-83905", "cust_01", "drv_03", "veh_03", VehicleCategory.AUTO, "RedRoute Tech Plaza, Baner High Street", "Phoenix Galleria Mall, East Wing", 5.2, 14, 92.0, 0.0, BookingStatus.COMPLETED, "UPI Demo", now - 5 * DAY_MS, now - 5 * DAY_MS + 20 * 60_000L, null, 5, "Arrived in 2 minutes flat. Great driver!"),
        Booking("bkg_1003", "RR-83112", "cust_01", "drv_01", "veh_01", VehicleCategory.BIKE, "Metro Station Gate 3, Civic Center", "14 Rose Garden Avenue, Koregaon Park", 4.6, 11, 60.0, 0.0, BookingStatus.CANCELLED, "Cash (Demo)", now - 8 * DAY_MS, now - 8 * DAY_MS + 4 * 60_000L, "Plans changed before pickup"),

        // Incoming booking requests for Marcus Vance (drv_07)
        Booking("bkg_1004", "RR-90142", "cust_02", "drv_07", "veh_07", VehicleCategory.SEDAN, "22 Maple Crest, Aundh", "Central International Airport, Terminal 2", 13.8, 30, 316.0, 0.0, BookingStatus.DRIVER_ASSIGNED, "UPI Demo", now - 12 * 60_000L, now - 10 * 60_000L),
        Booking("bkg_1005", "RR-90158", "cust_03", "drv_07", "veh_07", VehicleCategory.SEDAN, "8 Orchid Lane, Kalyani Nagar", "RedRoute Tech Plaza, Baner High Street", 9.6, 22, 243.0, 0.0, BookingStatus.SEARCHING, "RedRoute Wallet (Demo)", now - 4 * 60_000L, now - 3 * 60_000L),

        // Today's completed trips for drv_07 (daily earnings)
        Booking("bkg_1006", "RR-89901", "cust_02", "drv_07", "veh_07", VehicleCategory.SEDAN, "Cyber Park Tower 3, Hinjewadi", "Metro Junction Station, Platform 1", 8.4, 21, 222.0, 0.0, BookingStatus.COMPLETED, "UPI Demo", now - 3 * HOUR_MS, now - 2 * HOUR_MS, null, 5, "Very punctual and polite."),
        Booking("bkg_1007", "RR-89944", "cust_03", "drv_07", "veh_07", VehicleCategory.SEDAN, "Grand Riverside Hospital, Main Gate", "8 Orchid Lane, Kalyani Nagar", 6.2, 16, 184.0, 0.0, BookingStatus.COMPLETED, "Cash (Demo)", now - 5 * HOUR_MS, now - 4 * HOUR_MS, null, 5, "Comfortable ride."),

        // This week's completed trips for drv_07
        Booking("bkg_1008", "RR-89410", "cust_01", "drv_07", "veh_07", VehicleCategory.SEDAN, "RedRoute Tech Plaza, Baner High Street", "City Botanical Gardens, South Lake", 7.5, 19, 206.0, 0.0, BookingStatus.COMPLETED, "RedRoute Wallet (Demo)", now - 3 * DAY_MS, now - 3 * DAY_MS + 25 * 60_000L, null, 5, "Great cabin AC."),
        Booking("bkg_1009", "RR-89102", "cust_02", "drv_07", "veh_07", VehicleCategory.SEDAN, "22 Maple Crest, Aundh", "Phoenix Galleria Mall, East Wing", 9.2, 24, 236.0, 0.0, BookingStatus.COMPLETED, "Demo Card •••• 4242", now - 4 * DAY_MS, now - 4 * DAY_MS + 28 * 60_000L, null, 4, "Smooth city driving."),
        Booking("bkg_1010", "RR-88831", "cust_03", "drv_07", "veh_07", VehicleCategory.SEDAN, "Metro Business Center, Shivajinagar", "Central International Airport, Terminal 2", 12.1, 29, 287.0, 0.0, BookingStatus.COMPLETED, "UPI Demo", now - 6 * DAY_MS, now - 6 * DAY_MS + 34 * 60_000L, null, 5, "Best airport sedan!"),

        // Earlier this month completed trips for drv_07
        Booking("bkg_1011", "RR-87519", "cust_01", "drv_07", "veh_07", VehicleCategory.SEDAN, "14 Rose Garden Avenue, Koregaon Park", "RedRoute Tech Plaza, Baner High Street", 10.5, 25, 259.0, 0.0, BookingStatus.COMPLETED, "UPI Demo", now - 11 * DAY_MS, now - 11 * DAY_MS + 30 * 60_000L, null, 5, "Always reliable."),
        Booking("bkg_1012", "RR-87104", "cust_02", "drv_07", "veh_07", VehicleCategory.SEDAN, "Cyber Park Tower 3, Hinjewadi", "22 Maple Crest, Aundh", 8.9, 22, 231.0, 0.0, BookingStatus.COMPLETED, "RedRoute Wallet (Demo)", now - 15 * DAY_MS, now - 15 * DAY_MS + 26 * 60_000L, null, 5, "Super clean interior."),
        Booking("bkg_1013", "RR-86880", "cust_03", "drv_07", "veh_07", VehicleCategory.SEDAN, "8 Orchid Lane, Kalyani Nagar", "Phoenix Galleria Mall, East Wing", 5.4, 15, 170.0, 0.0, BookingStatus.COMPLETED, "Cash (Demo)", now - 20 * DAY_MS, now - 20 * DAY_MS + 18 * 60_000L, null, 4, "Nice experience."),

        // Fleet bookings across other drivers (total 20 bookings)
        Booking("bkg_1014", "RR-86512", "cust_02", "drv_01", "veh_01", VehicleCategory.BIKE, "Metro Station Gate 3", "Cyber Park Tower 3", 6.0, 14, 70.0, 0.0, BookingStatus.COMPLETED, "UPI Demo", now - 1 * DAY_MS, now - 1 * DAY_MS + 16 * 60_000L, null, 5, "Super fast."),
        Booking("bkg_1015", "RR-86401", "cust_03", "drv_05", "veh_05", VehicleCategory.HATCHBACK, "8 Orchid Lane, Kalyani Nagar", "Metro Junction Station", 5.8, 17, 136.0, 0.0, BookingStatus.COMPLETED, "UPI Demo", now - 3 * DAY_MS, now - 3 * DAY_MS + 21 * 60_000L, null, 5, "Cool AC."),
        Booking("bkg_1016", "RR-86190", "cust_02", "drv_09", "veh_09", VehicleCategory.SUV, "22 Maple Crest, Aundh", "Central International Airport, Terminal 2", 14.2, 33, 417.0, 40.0, BookingStatus.COMPLETED, "Demo Card •••• 4242", now - 4 * DAY_MS, now - 4 * DAY_MS + 38 * 60_000L, null, 5, "Great for family luggage."),
        Booking("bkg_1017", "RR-85922", "cust_03", "drv_08", "veh_08", VehicleCategory.SEDAN, "Metro Business Center", "City Botanical Gardens", 6.4, 18, 195.0, 0.0, BookingStatus.COMPLETED, "RedRoute Wallet (Demo)", now - 7 * DAY_MS, now - 7 * DAY_MS + 22 * 60_000L, null, 5, "Very courteous."),
        Booking("bkg_1018", "RR-85411", "cust_02", "drv_04", "veh_04", VehicleCategory.AUTO, "Grand Riverside Hospital", "22 Maple Crest, Aundh", 4.5, 13, 90.0, 0.0, BookingStatus.COMPLETED, "Cash (Demo)", now - 9 * DAY_MS, now - 9 * DAY_MS + 16 * 60_000L, null, 4, "Quick pickup."),
        Booking("bkg_1019", "RR-85109", "cust_03", "drv_13", "veh_13", VehicleCategory.SEDAN, "8 Orchid Lane, Kalyani Nagar", "RedRoute Tech Plaza", 9.1, 23, 218.0, 0.0, BookingStatus.COMPLETED, "UPI Demo", now - 12 * DAY_MS, now - 12 * DAY_MS + 27 * 60_000L, null, 5, "Quiet EV sedan!"),
        Booking("bkg_1020", "RR-84995", "cust_02", "drv_10", "veh_10", VehicleCategory.SUV, "Cyber Park Tower 3", "Central International Airport, Terminal 2", 16.5, 36, 489.0, 50.0, BookingStatus.COMPLETED, "Demo Card •••• 4242", now - 14 * DAY_MS, now - 14 * DAY_MS + 40 * 60_000L, null, 5, "Luxurious SUV ride.")
    )

    // 20 simulated payment records matching bookings & subscription renewals
    val demoPayments = listOf(
        Payment("pay_1001", "bkg_1001", "cust_01", "drv_07", 274.0, "RedRoute Wallet (Demo)", PaymentStatus.COMPLETED, "DEMO-PAY-84219", now - 2 * DAY_MS + 35 * 60_000L),
        Payment("pay_1002", "bkg_1002", "cust_01", "drv_03", 92.0, "UPI Demo", PaymentStatus.COMPLETED, "DEMO-PAY-83905", now - 5 * DAY_MS + 20 * 60_000L),
        Payment("pay_1003", "bkg_1004", "cust_02", "drv_07", 316.0, "UPI Demo", PaymentStatus.PENDING, "DEMO-PAY-90142", now - 12 * 60_000L),
        Payment("pay_1004", "bkg_1005", "cust_03", "drv_07", 243.0, "RedRoute Wallet (Demo)", PaymentStatus.PENDING, "DEMO-PAY-90158", now - 4 * 60_000L),
        Payment("pay_1005", "bkg_1006", "cust_02", "drv_07", 222.0, "UPI Demo", PaymentStatus.COMPLETED, "DEMO-PAY-89901", now - 2 * HOUR_MS),
        Payment("pay_1006", "bkg_1007", "cust_03", "drv_07", 184.0, "Cash (Demo)", PaymentStatus.COMPLETED, "DEMO-PAY-89944", now - 4 * HOUR_MS),
        Payment("pay_1007", "bkg_1008", "cust_01", "drv_07", 206.0, "RedRoute Wallet (Demo)", PaymentStatus.COMPLETED, "DEMO-PAY-89410", now - 3 * DAY_MS + 25 * 60_000L),
        Payment("pay_1008", "bkg_1009", "cust_02", "drv_07", 236.0, "Demo Card •••• 4242", PaymentStatus.COMPLETED, "DEMO-PAY-89102", now - 4 * DAY_MS + 28 * 60_000L),
        Payment("pay_1009", "bkg_1010", "cust_03", "drv_07", 287.0, "UPI Demo", PaymentStatus.COMPLETED, "DEMO-PAY-88831", now - 6 * DAY_MS + 34 * 60_000L),
        Payment("pay_1010", "bkg_1011", "cust_01", "drv_07", 259.0, "UPI Demo", PaymentStatus.COMPLETED, "DEMO-PAY-87519", now - 11 * DAY_MS + 30 * 60_000L),
        Payment("pay_1011", "bkg_1012", "cust_02", "drv_07", 231.0, "RedRoute Wallet (Demo)", PaymentStatus.COMPLETED, "DEMO-PAY-87104", now - 15 * DAY_MS + 26 * 60_000L),
        Payment("pay_1012", "bkg_1013", "cust_03", "drv_07", 170.0, "Cash (Demo)", PaymentStatus.COMPLETED, "DEMO-PAY-86880", now - 20 * DAY_MS + 18 * 60_000L),
        Payment("pay_1013", "bkg_1014", "cust_02", "drv_01", 70.0, "UPI Demo", PaymentStatus.COMPLETED, "DEMO-PAY-86512", now - 1 * DAY_MS + 16 * 60_000L),
        Payment("pay_1014", "bkg_1015", "cust_03", "drv_05", 136.0, "UPI Demo", PaymentStatus.COMPLETED, "DEMO-PAY-86401", now - 3 * DAY_MS + 21 * 60_000L),
        Payment("pay_1015", "bkg_1016", "cust_02", "drv_09", 417.0, "Demo Card •••• 4242", PaymentStatus.COMPLETED, "DEMO-PAY-86190", now - 4 * DAY_MS + 38 * 60_000L),
        Payment("pay_1016", "bkg_1017", "cust_03", "drv_08", 195.0, "RedRoute Wallet (Demo)", PaymentStatus.COMPLETED, "DEMO-PAY-85922", now - 7 * DAY_MS + 22 * 60_000L),
        Payment("pay_1017", "bkg_1018", "cust_02", "drv_04", 90.0, "Cash (Demo)", PaymentStatus.COMPLETED, "DEMO-PAY-85411", now - 9 * DAY_MS + 16 * 60_000L),
        Payment("pay_1018", "bkg_1019", "cust_03", "drv_13", 218.0, "UPI Demo", PaymentStatus.COMPLETED, "DEMO-PAY-85109", now - 12 * DAY_MS + 27 * 60_000L),
        Payment("pay_1019", "bkg_1020", "cust_02", "drv_10", 489.0, "Demo Card •••• 4242", PaymentStatus.COMPLETED, "DEMO-PAY-84995", now - 14 * DAY_MS + 40 * 60_000L),
        Payment("pay_1020", "sub_07", "driver_sub", "drv_07", 799.0, "Quarterly Subscription (Demo)", PaymentStatus.COMPLETED, "DEMO-SUB-7703", now - 18 * DAY_MS)
    )

    val demoMessages = listOf(
        Message(
            id = "msg_01",
            bookingId = "bkg_1001",
            senderId = "drv_07",
            receiverId = "usr_cust_01",
            senderName = "Marcus Vance",
            senderRole = UserRole.DRIVER,
            text = "Hi Riya! I've arrived near the Rose Garden Avenue north gate in the red Honda City.",
            timestamp = now - 2 * DAY_MS + 2 * 60_000L,
            isRead = true
        ),
        Message(
            id = "msg_02",
            bookingId = "bkg_1001",
            senderId = "usr_cust_01",
            receiverId = "drv_07",
            senderName = "Riya Kapoor",
            senderRole = UserRole.CUSTOMER,
            text = "Coming down in 1 minute, thank you!",
            timestamp = now - 2 * DAY_MS + 3 * 60_000L,
            isRead = true
        ),
        Message(
            id = "msg_03",
            bookingId = "bkg_1001",
            senderId = "drv_07",
            receiverId = "usr_cust_01",
            senderName = "Marcus Vance",
            senderRole = UserRole.DRIVER,
            text = "Thank you for riding with RedRoute! Have a wonderful flight.",
            timestamp = now - 2 * DAY_MS + 36 * 60_000L,
            isRead = true
        ),
        Message(
            id = "msg_04",
            bookingId = "bkg_1004",
            senderId = "usr_cust_02",
            receiverId = "drv_07",
            senderName = "Arjun Deshpande",
            senderRole = UserRole.CUSTOMER,
            text = "Hi Marcus, I have two cabin suitcases for the airport drop. Is boot space okay?",
            timestamp = now - 9 * 60_000L,
            isRead = false
        ),
        Message(
            id = "msg_05",
            bookingId = "bkg_1006",
            senderId = "usr_cust_02",
            receiverId = "drv_07",
            senderName = "Arjun Deshpande",
            senderRole = UserRole.CUSTOMER,
            text = "Thanks for the super smooth morning drop at the station!",
            timestamp = now - 2 * HOUR_MS,
            isRead = true
        )
    )

    val demoNotifications = listOf(
        // Customer notifications
        AppNotification("notif_01", "usr_cust_01", "Flat ₹50 Off Your Next Sedan", "Apply demo code RED50 on Sedan or SUV rides across the city today.", NotificationType.PROMO, null, now - 3 * HOUR_MS, false),
        AppNotification("notif_02", "usr_cust_01", "Trip RR-84219 Completed", "Thanks for rating Marcus Vance 5 stars! Your simulated receipt is saved in My Bookings.", NotificationType.BOOKING, "bkg_1001", now - 2 * DAY_MS, true),
        AppNotification("notif_03", "usr_cust_01", "Welcome to RedRoute Demo", "Explore verified demo vehicles across Bike, Auto, Hatchback, Sedan, and SUV.", NotificationType.SYSTEM, null, now - 5 * DAY_MS, true),

        // Driver notifications for Marcus Vance (usr_drv_07)
        AppNotification("notif_drv_01", "usr_drv_07", "New Booking Request • RR-90158", "Meera Joshi requested a Sedan from Kalyani Nagar to Baner Tech Plaza (₹243).", NotificationType.BOOKING, "bkg_1005", now - 4 * 60_000L, false),
        AppNotification("notif_drv_02", "usr_drv_07", "New Booking Request • RR-90142", "Arjun Deshpande requested an Airport Sedan pickup from Aundh (₹316).", NotificationType.BOOKING, "bkg_1004", now - 12 * 60_000L, false),
        AppNotification("notif_drv_03", "usr_drv_07", "Trip Completed • RR-89901", "₹222 simulated earnings credited for Arjun's ride to Metro Junction Station.", NotificationType.BOOKING, "bkg_1006", now - 2 * HOUR_MS, true),
        AppNotification("notif_drv_04", "usr_drv_07", "Subscription Activated", "Quarterly Pro Plan (₹799 / 90 Days) is active. Your Honda City ZX is live in Customer search.", NotificationType.SUBSCRIPTION, null, now - 18 * DAY_MS, true),
        AppNotification("notif_drv_05", "usr_drv_07", "Admin Approval Confirmed", "Your driver profile and DEMO vehicle documents (DL, RC, Insurance) are Approved.", NotificationType.APPROVAL, null, now - 25 * DAY_MS, true),

        // Driver notifications for pending/expired drivers (for completeness)
        AppNotification("notif_drv_12", "usr_drv_12", "Subscription Expired", "Your monthly plan expired 4 days ago. Renew to make your hatchback visible again.", NotificationType.SUBSCRIPTION, null, now - 4 * DAY_MS, false)
    )

    val demoTickets = listOf(
        SupportTicket(
            id = "TKT-1001",
            userId = "usr_cust_01",
            userRole = UserRole.CUSTOMER,
            userName = "Riya Kapoor",
            bookingId = "RR-84219",
            subject = "Invoice copy for airport ride",
            description = "Requested a summary breakdown for demo trip RR-84219.",
            status = TicketStatus.RESOLVED,
            adminResponse = "Demo invoice summary shared in your My Bookings receipt section.",
            createdAt = now - DAY_MS,
            updatedAt = now - 18 * HOUR_MS
        ),
        SupportTicket(
            id = "TKT-1002",
            userId = "usr_cust_02",
            userRole = UserRole.CUSTOMER,
            userName = "Arjun Deshpande",
            bookingId = "RR-89901",
            subject = "Promo code discount check",
            description = "Applied RED50 on my morning sedan ride and want to confirm cashback credit.",
            status = TicketStatus.OPEN,
            adminResponse = null,
            createdAt = now - 6 * HOUR_MS,
            updatedAt = now - 6 * HOUR_MS
        ),
        SupportTicket(
            id = "TKT-1003",
            userId = "usr_drv_07",
            userRole = UserRole.DRIVER,
            userName = "Marcus Vance",
            bookingId = "RR-89102",
            subject = "Weekly payout summary inquiry",
            description = "Checking whether demo card payments from this week reflect in monthly settlement.",
            status = TicketStatus.IN_PROGRESS,
            adminResponse = "Reviewed your demo ledger — all 9 completed trips are included.",
            createdAt = now - 2 * DAY_MS,
            updatedAt = now - 12 * HOUR_MS
        ),
        SupportTicket(
            id = "TKT-1004",
            userId = "usr_drv_11",
            userRole = UserRole.DRIVER,
            userName = "Dev Patel",
            bookingId = null,
            subject = "Pending driver document review",
            description = "Uploaded DEMO DL, RC, and Insurance files 2 days ago. Requesting approval.",
            status = TicketStatus.OPEN,
            adminResponse = null,
            createdAt = now - 14 * HOUR_MS,
            updatedAt = now - 14 * HOUR_MS
        ),
        SupportTicket(
            id = "TKT-1005",
            userId = "usr_cust_03",
            userRole = UserRole.CUSTOMER,
            userName = "Meera Joshi",
            bookingId = "RR-85922",
            subject = "Left umbrella in back seat",
            description = "Left a folding umbrella in the sedan after drop at Botanical Gardens.",
            status = TicketStatus.OPEN,
            adminResponse = null,
            createdAt = now - 3 * HOUR_MS,
            updatedAt = now - 3 * HOUR_MS
        )
    )

    val demoWhatsAppInquiries = listOf(
        WhatsAppInquiry(
            id = "WA-3001",
            customerName = "Riya Kapoor",
            phone = "+91 98201 44210",
            message = "Hi RedRoute team, can I schedule an early 4:30 AM Sedan pickup to Terminal 2 tomorrow?",
            status = InquiryStatus.PENDING,
            adminNote = null,
            createdAt = now - 25 * 60_000L,
            updatedAt = now - 25 * 60_000L
        ),
        WhatsAppInquiry(
            id = "WA-3002",
            customerName = "Arjun Deshpande",
            phone = "+91 98201 55102",
            message = "Do your SUVs support 6 passengers plus 4 airport suitcases for a corporate transfer?",
            status = InquiryStatus.IN_PROGRESS,
            adminNote = "Confirmed Innova & XL6 availability via demo WhatsApp channel.",
            createdAt = now - 2 * HOUR_MS,
            updatedAt = now - HOUR_MS
        ),
        WhatsAppInquiry(
            id = "WA-3003",
            customerName = "Meera Joshi",
            phone = "+91 98201 66304",
            message = "How do I apply the FLY40 promo code for my upcoming airport ride?",
            status = InquiryStatus.RESOLVED,
            adminNote = "Shared promo steps — customer confirmed code worked.",
            createdAt = now - 8 * HOUR_MS,
            updatedAt = now - 5 * HOUR_MS
        ),
        WhatsAppInquiry(
            id = "WA-3004",
            customerName = "Siddharth Nair",
            phone = "+91 98209 31450",
            message = "Interested in registering 2 Sedans under your Quarterly partner subscription plan.",
            status = InquiryStatus.PENDING,
            adminNote = null,
            createdAt = now - 4 * HOUR_MS,
            updatedAt = now - 4 * HOUR_MS
        ),
        WhatsAppInquiry(
            id = "WA-3005",
            customerName = "Neha Kulkarni",
            phone = "+91 98208 77412",
            message = "Need bulk ride vouchers for an upcoming tech summit at Baner High Street.",
            status = InquiryStatus.IN_PROGRESS,
            adminNote = "Sent demo corporate fare sheet.",
            createdAt = now - 1 * DAY_MS,
            updatedAt = now - 16 * HOUR_MS
        )
    )

    val defaultAdminSettings = AdminSettings(
        appName = "RedRoute",
        monthlySubscriptionPrice = 299.0,
        quarterlySubscriptionPrice = 799.0,
        bookingCommissionPercent = 10.0,
        supportEmail = "support@redroute.demo",
        supportPhone = "+91 1800-555-0199",
        whatsappSupportNumber = "+91 98200 00199",
        maintenanceMode = false,
        autoApproveNewVehicles = false,
        updatedAt = now
    )

    val demoAdminNotificationLogs = listOf(
        AdminNotificationLog(
            id = "anl_01",
            title = "Flat ₹50 Off Your Next Sedan",
            message = "Apply demo code RED50 on Sedan or SUV rides across the city today.",
            audienceLabel = "All Customers",
            targetCount = 3,
            createdAt = now - 3 * HOUR_MS
        ),
        AdminNotificationLog(
            id = "anl_02",
            title = "Quarterly Plan Bonus Days",
            message = "Upgrade to the 90-day Quarterly Pro Plan for uninterrupted Customer search visibility.",
            audienceLabel = "All Drivers",
            targetCount = 15,
            createdAt = now - 2 * DAY_MS
        ),
        AdminNotificationLog(
            id = "anl_03",
            title = "Admin Approval Confirmed",
            message = "Your driver profile and DEMO vehicle documents (DL, RC, Insurance) are Approved.",
            audienceLabel = "User: Marcus Vance",
            targetCount = 1,
            createdAt = now - 25 * DAY_MS
        )
    )

    val popularDestinations = listOf(
        PopularDestination("dest_1", "Central International Airport", "Terminal 2 • Departures", 11.4, "Airport"),
        PopularDestination("dest_2", "Phoenix Galleria Mall", "East Wing Entrance", 5.8, "Shopping"),
        PopularDestination("dest_3", "Metro Junction Station", "Platform 1 Express Gate", 4.2, "Transit"),
        PopularDestination("dest_4", "RedRoute Tech Plaza", "Baner High Street", 7.6, "Work Hub"),
        PopularDestination("dest_5", "City Botanical Gardens", "South Lake Promenade", 6.1, "Leisure"),
        PopularDestination("dest_6", "Grand Riverside Hospital", "Main Emergency Gate", 3.9, "Medical")
    )

    val pickupSuggestions = listOf(
        "14 Rose Garden Avenue, Koregaon Park",
        "RedRoute Tech Plaza, Baner High Street",
        "Metro Station Gate 3, Civic Center",
        "Skyline Residency Tower B, Viman Nagar",
        "Central Library Square, MG Road",
        "Greenwood Park Apartments, Kalyani Nagar"
    )

    val promoBanners = listOf(
        PromoBanner(
            id = "promo_1",
            badge = "LIMITED DEMO OFFER",
            title = "Flat ₹50 Off City Rides",
            subtitle = "Use code RED50 on Sedan & SUV bookings",
            code = "RED50",
            discountFlat = 50.0
        ),
        PromoBanner(
            id = "promo_2",
            badge = "DAILY COMMUTE",
            title = "Quick Bike Rides from ₹25",
            subtitle = "Skip peak traffic with 3-min demo pickups",
            code = "QUICK20",
            discountFlat = 20.0
        ),
        PromoBanner(
            id = "promo_3",
            badge = "AIRPORT EXPRESS",
            title = "Zero Surge Airport Drops",
            subtitle = "Upfront demo fares & verified drivers",
            code = "FLY40",
            discountFlat = 40.0
        )
    )
}

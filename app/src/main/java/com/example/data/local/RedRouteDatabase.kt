package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        CustomerEntity::class,
        DriverEntity::class,
        VehicleEntity::class,
        BookingEntity::class,
        SubscriptionEntity::class,
        PaymentEntity::class,
        MessageEntity::class,
        NotificationEntity::class,
        SupportTicketEntity::class,
        WhatsAppInquiryEntity::class,
        AdminSettingsEntity::class,
        AdminNotificationLogEntity::class,
        SessionEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class RedRouteDatabase : RoomDatabase() {
    abstract fun redRouteDao(): RedRouteDao

    companion object {
        @Volatile
        private var INSTANCE: RedRouteDatabase? = null

        fun getInstance(context: Context): RedRouteDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RedRouteDatabase::class.java,
                    "redroute_demo.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

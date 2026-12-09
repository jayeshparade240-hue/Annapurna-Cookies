package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val date: String,
    val itemsSummary: String,
    val subtotal: Double,
    val gstAmount: Double,
    val deliveryFee: Double,
    val totalAmount: Double,
    val clinicName: String,
    val doctorName: String,
    val address: String,
    val pincode: String,
    val contactPhone: String,
    val gstin: String,
    val paymentMethod: String,
    val status: String,
    val promoCode: String = "",
    val discountAmount: Double = 0.0,
    val trackingNote: String = "",
    val estimatedArrival: String = "",
    val deliveryPartnerName: String = "",
    val deliveryPartnerPhone: String = "",
    val originLabel: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val statusUpdatedAtMillis: Long = timestamp
)

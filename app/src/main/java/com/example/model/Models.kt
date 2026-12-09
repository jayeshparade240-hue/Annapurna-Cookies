package com.example.model

import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Immutable
data class BulkTier(
    val minQty: Int = 1,
    val maxQty: Int? = null,
    val unitPrice: Double = 0.0,
    val discountPercent: Int = 0
)

@Immutable
data class ProductOffer(
    val title: String = "",
    val subtitle: String = "",
    val promoCode: String = "",
    val minOrderAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val discountPercent: Int = 0
)

@Immutable
data class ProductCoupon(
    val code: String = "",
    val title: String = "",
    val description: String = "",
    val minOrderAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val discountPercent: Int = 0
)

@Immutable
data class PromoDeal(
    val code: String,
    val title: String,
    val subtitle: String = "",
    val minOrderAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val discountPercent: Int = 0
)

@Immutable
data class ProductReview(
    val reviewerName: String = "",
    val rating: Double = 0.0,
    val comment: String = "",
    val date: String = ""
)

@Immutable
data class ProductFaq(
    val question: String = "",
    val answer: String = ""
)

@IgnoreExtraProperties
data class ProductEntity(
    @DocumentId val productId: String = "",
    val name: String = "",
    val description: String = "",
    val overview: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val imageUrls: List<String> = emptyList(),
    val stock: Long = 0L,
    val isAvailable: Boolean = true,
    val sku: String = "",
    val packSize: String = "",
    val strength: String = "",
    val mrp: Double = 0.0,
    val isSterile: Boolean = true,
    val sterilizationMethod: String = "",
    val certification: String = "",
    val gstPercent: Double = 12.0,
    val isPrescriptionRequired: Boolean = false,
    val specifications: Map<String, String> = emptyMap(),
    val features: List<String> = emptyList(),
    val composition: String = "",
    val brandName: String = "",
    val manufacturer: String = "",
    val usesAndBenefits: String = "",
    val howToUse: String = "",
    val dosageInfo: String = "",
    val sideEffects: String = "",
    val safetyInfo: String = "",
    val storageInstructions: String = "",
    val recentBuyCount: Int = 0,
    val expiryDate: String = "",
    val returnPolicy: String = "",
    val deliveryEta: String = "",
    val estimatedDeliveryDate: String = "",
    val writtenBy: String = "",
    val reviewedBy: String = "",
    val lastUpdated: String = "",
    val supportPhone: String = "",
    val rating: Double = 0.0,
    val ratingCount: Int = 0,
    val offers: List<ProductOffer> = emptyList(),
    val coupons: List<ProductCoupon> = emptyList(),
    val reviews: List<ProductReview> = emptyList(),
    val faqs: List<ProductFaq> = emptyList(),
    val relatedProductIds: List<String> = emptyList(),
    val alternativeProductIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
data class Product(
    val id: String = "",
    val name: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val sku: String = "",
    val description: String = "",
    val overview: String = "",
    val packSize: String = "",
    val strength: String = "",
    val unitPrice: Double = 0.0,
    val mrp: Double = 0.0,
    val bulkTiers: List<BulkTier> = emptyList(),
    val isSterile: Boolean = true,
    val sterilizationMethod: String = "",
    val certification: String = "",
    val gstPercent: Double = 12.0,
    val inStock: Boolean = true,
    val stockCount: Int = 0,
    val isPrescriptionRequired: Boolean = false,
    val specifications: Map<String, String> = emptyMap(),
    val features: List<String> = emptyList(),
    val imageUrl: String = "",
    val imageUrls: List<String> = emptyList(),
    val composition: String = "",
    val brandName: String = "",
    val manufacturer: String = "",
    val usesAndBenefits: String = "",
    val howToUse: String = "",
    val dosageInfo: String = "",
    val sideEffects: String = "",
    val safetyInfo: String = "",
    val storageInstructions: String = "",
    val recentBuyCount: Int = 0,
    val expiryDate: String = "",
    val returnPolicy: String = "",
    val deliveryEta: String = "",
    val estimatedDeliveryDate: String = "",
    val writtenBy: String = "",
    val reviewedBy: String = "",
    val lastUpdated: String = "",
    val supportPhone: String = "",
    val rating: Double = 0.0,
    val ratingCount: Int = 0,
    val offers: List<ProductOffer> = emptyList(),
    val coupons: List<ProductCoupon> = emptyList(),
    val reviews: List<ProductReview> = emptyList(),
    val faqs: List<ProductFaq> = emptyList(),
    val relatedProductIds: List<String> = emptyList(),
    val alternativeProductIds: List<String> = emptyList()
) {
    val primaryImageUrl: String
        get() = imageUrl.ifBlank { imageUrls.firstOrNull().orEmpty() }

    val allImageUrls: List<String>
        get() = buildList {
            if (imageUrl.isNotBlank()) add(imageUrl)
            imageUrls.forEach { url ->
                if (url.isNotBlank() && url !in this) add(url)
            }
        }

    fun getTierPriceForQuantity(quantity: Int): Double {
        val applicableTier = bulkTiers.lastOrNull { quantity >= it.minQty }
        return applicableTier?.unitPrice ?: unitPrice
    }
}

@Immutable
@IgnoreExtraProperties
data class CategoryEntity(
    @DocumentId val categoryId: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val isActive: Boolean = true,
    val shortDesc: String = ""
)

@IgnoreExtraProperties
data class UserProfileEntity(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "customer",
    val clinicName: String = "",
    val gstin: String = "",
    val address: String = "",
    val city: String = "Indore",
    val pincode: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class AddressEntity(
    @DocumentId val addressId: String = "",
    val customerId: String = "",
    val fullName: String = "",
    val phone: String = "",
    val address: String = "",
    val city: String = "Indore",
    val pincode: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Immutable
@IgnoreExtraProperties
data class OrderItemRecord(
    val productId: String = "",
    val name: String = "",
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val subtotal: Double = 0.0,
    val packSize: String = ""
)

@IgnoreExtraProperties
data class FirestoreOrderEntity(
    @DocumentId val orderId: String = "",
    val customerId: String = "",
    val products: List<Map<String, Any>> = emptyList(),
    val deliveryAddress: String = "",
    val subtotal: Double = 0.0,
    val deliveryCharge: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paymentMethod: String = "",
    val paymentStatus: String = "PENDING",
    val orderStatus: String = "PENDING",
    val clinicName: String = "",
    val doctorName: String = "",
    val phone: String = "",
    val pincode: String = "",
    val gstin: String = "",
    val promoCode: String = "",
    val discountAmount: Double = 0.0,
    val dateDisplay: String = "",
    val trackingNote: String = "",
    val estimatedArrival: String = "",
    val deliveryPartnerName: String = "",
    val deliveryPartnerPhone: String = "",
    val originLabel: String = "",
    val riderLatitude: Double? = null,
    val riderLongitude: Double? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
data class CartItem(
    val product: Product,
    val quantity: Int,
    val unitPriceApplied: Double
) {
    val subtotal: Double
        get() = unitPriceApplied * quantity
}

enum class OrderStatus(val label: String) {
    PENDING("Order Received"),
    PROCESSING("Processing"),
    DISPATCHED("Dispatched (Indore Hub)"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled")
}

@Immutable
data class Order(
    val id: String,
    val date: String,
    val items: List<CartItem>,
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
    val status: OrderStatus,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val itemsSummary: String = "",
    val lineItems: List<OrderItemRecord> = emptyList(),
    val prescriptionReference: String = "",
    val promoCode: String = "",
    val discountAmount: Double = 0.0,
    val trackingNote: String = "",
    val estimatedArrival: String = "",
    val deliveryPartnerName: String = "",
    val deliveryPartnerPhone: String = "",
    val originLabel: String = "",
    val riderLatitude: Double? = null,
    val riderLongitude: Double? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val statusUpdatedAtMillis: Long = createdAtMillis
)

@Immutable
data class CustomerProfile(
    val uid: String = "",
    val clinicName: String = "",
    val doctorName: String = "",
    val email: String = "",
    val phone: String = "",
    val gstin: String = "",
    val address: String = "",
    val city: String = "Indore",
    val pincode: String = "",
    val role: String = "customer",
    val latitude: Double? = null,
    val longitude: Double? = null
)

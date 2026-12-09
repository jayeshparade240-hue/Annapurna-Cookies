package com.example.data

import com.example.data.firebase.FirebaseAuthManager
import com.example.data.firebase.FirebaseFirestoreManager
import com.example.data.local.CarePointDatabase
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderEntity
import com.example.model.AddressEntity
import com.example.model.CartItem
import com.example.model.CategoryEntity
import com.example.model.CustomerProfile
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.model.UserProfileEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class CarePointRepository(
    private val database: CarePointDatabase,
    val firestoreManager: FirebaseFirestoreManager,
    val authManager: FirebaseAuthManager
) {
    private val cartDao = database.cartDao()
    private val orderDao = database.orderDao()

    private fun requireUserId(): String {
        return authManager.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeAvailableProducts(): Flow<List<Product>> {
        if (authManager.currentUser == null) return flowOf(emptyList())
        return firestoreManager.observeAvailableProducts()
            .catch { emit(emptyList()) }
    }

    fun observeActiveCategories(): Flow<List<CategoryEntity>> {
        if (authManager.currentUser == null) return flowOf(emptyList())
        return firestoreManager.observeCategories()
            .catch { emit(emptyList()) }
    }

    fun observeCartItems(liveProducts: Flow<List<Product>>): Flow<List<CartItem>> {
        return combine(cartDao.getAllCartItems(), liveProducts) { entities, products ->
            entities.mapNotNull { entity ->
                val product = products.find { it.id == entity.productId } ?: return@mapNotNull null
                val tierPrice = product.getTierPriceForQuantity(entity.quantity)
                CartItem(
                    product = product,
                    quantity = entity.quantity,
                    unitPriceApplied = tierPrice
                )
            }
        }
    }

    val localOrders: Flow<List<Order>> = orderDao.getAllOrders().map { entities ->
        entities.map { entity ->
            val statusEnum = when (entity.status) {
                OrderStatus.DELIVERED.name -> OrderStatus.DELIVERED
                OrderStatus.DISPATCHED.name -> OrderStatus.DISPATCHED
                OrderStatus.CANCELLED.name -> OrderStatus.CANCELLED
                OrderStatus.PROCESSING.name -> OrderStatus.PROCESSING
                else -> OrderStatus.PENDING
            }
            Order(
                id = entity.orderId,
                date = entity.date,
                items = emptyList(),
                subtotal = entity.subtotal,
                gstAmount = entity.gstAmount,
                deliveryFee = entity.deliveryFee,
                totalAmount = entity.totalAmount,
                clinicName = entity.clinicName,
                doctorName = entity.doctorName,
                address = entity.address,
                pincode = entity.pincode,
                contactPhone = entity.contactPhone,
                gstin = entity.gstin,
                paymentMethod = entity.paymentMethod,
                status = statusEnum,
                itemsSummary = entity.itemsSummary,
                promoCode = entity.promoCode,
                discountAmount = entity.discountAmount,
                trackingNote = entity.trackingNote,
                estimatedArrival = entity.estimatedArrival,
                deliveryPartnerName = entity.deliveryPartnerName,
                deliveryPartnerPhone = entity.deliveryPartnerPhone,
                originLabel = entity.originLabel,
                createdAtMillis = entity.timestamp,
                statusUpdatedAtMillis = entity.statusUpdatedAtMillis
            )
        }
    }

    fun observeOrdersForUser(userId: String): Flow<List<Order>> {
        val currentUid = authManager.currentUser?.uid
        if (currentUid.isNullOrBlank() || userId.isBlank() || currentUid != userId) {
            return flowOf(emptyList())
        }
        return combine(
            firestoreManager.observeCustomerOrders(currentUid).catch { emit(emptyList()) },
            localOrders
        ) { cloudOrders, roomOrders ->
            if (cloudOrders.isNotEmpty()) {
                val cloudIds = cloudOrders.map { it.id }.toSet()
                val localOnly = roomOrders.filter { it.id !in cloudIds }
                (cloudOrders + localOnly).sortedByDescending { it.createdAtMillis }
            } else {
                roomOrders.sortedByDescending { it.createdAtMillis }
            }
        }
    }

    fun observeAddressesForUser(userId: String): Flow<List<AddressEntity>> {
        val currentUid = authManager.currentUser?.uid
        if (currentUid.isNullOrBlank() || userId.isBlank() || currentUid != userId) {
            return flowOf(emptyList())
        }
        return firestoreManager.observeAddresses(currentUid).catch { emit(emptyList()) }
    }

    suspend fun addToCart(productId: String, quantityDelta: Int = 1) {
        val currentEntities = cartDao.getAllCartItems().firstOrNull() ?: emptyList()
        val current = currentEntities.find { it.productId == productId }
        val newQuantity = (current?.quantity ?: 0) + quantityDelta
        if (newQuantity > 0) {
            cartDao.insertOrUpdate(CartItemEntity(productId = productId, quantity = newQuantity))
        } else {
            cartDao.deleteByProductId(productId)
        }
    }

    suspend fun setQuantity(productId: String, quantity: Int) {
        if (quantity > 0) {
            cartDao.insertOrUpdate(CartItemEntity(productId = productId, quantity = quantity))
        } else {
            cartDao.deleteByProductId(productId)
        }
    }

    suspend fun removeFromCart(productId: String) {
        cartDao.deleteByProductId(productId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    suspend fun placeOrder(order: Order): Result<String> {
        return try {
            val uid = requireUserId()
            val cloudResult = firestoreManager.createOrder(order, uid)
            if (cloudResult.isFailure) {
                return cloudResult
            }

            // Persist locally in Room database for offline display & clear cart
            runCatching {
                val summary = order.items.joinToString(", ") { "${it.product.name} (x${it.quantity})" }
                val entity = OrderEntity(
                    orderId = order.id,
                    date = order.date,
                    itemsSummary = summary,
                    subtotal = order.subtotal,
                    gstAmount = order.gstAmount,
                    deliveryFee = order.deliveryFee,
                    totalAmount = order.totalAmount,
                    clinicName = order.clinicName,
                    doctorName = order.doctorName,
                    address = order.address,
                    pincode = order.pincode,
                    contactPhone = order.contactPhone,
                    gstin = order.gstin,
                    paymentMethod = order.paymentMethod,
                    status = order.status.name,
                    promoCode = order.promoCode,
                    discountAmount = order.discountAmount,
                    trackingNote = order.trackingNote,
                    estimatedArrival = order.estimatedArrival,
                    deliveryPartnerName = order.deliveryPartnerName,
                    deliveryPartnerPhone = order.deliveryPartnerPhone,
                    originLabel = order.originLabel,
                    timestamp = order.createdAtMillis,
                    statusUpdatedAtMillis = order.statusUpdatedAtMillis
                )
                orderDao.insertOrder(entity)
                clearCart()
            }
            cloudResult
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncUserProfile(profile: CustomerProfile) {
        val uid = requireUserId()
        val entity = UserProfileEntity(
            uid = uid,
            name = profile.doctorName,
            email = profile.email,
            phone = profile.phone,
            role = "customer",
            clinicName = profile.clinicName,
            gstin = profile.gstin,
            address = profile.address,
            city = profile.city,
            pincode = profile.pincode,
            latitude = profile.latitude,
            longitude = profile.longitude
        )
        firestoreManager.saveUserProfile(entity)

        if (profile.address.isNotBlank() && profile.pincode.isNotBlank()) {
            firestoreManager.saveAddress(
                AddressEntity(
                    addressId = "primary_$uid",
                    customerId = uid,
                    fullName = profile.doctorName.ifBlank { profile.clinicName },
                    phone = profile.phone,
                    address = profile.address,
                    city = profile.city.ifBlank { "Indore" },
                    pincode = profile.pincode,
                    latitude = profile.latitude,
                    longitude = profile.longitude
                )
            )
        }
    }

    suspend fun saveDeliveryAddress(address: AddressEntity): Result<Unit> {
        return try {
            val uid = requireUserId()
            firestoreManager.saveAddress(address.copy(customerId = uid))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(orderId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val result = firestoreManager.cancelOrder(orderId, uid)
            if (result.isSuccess) {
                runCatching {
                    orderDao.updateOrderStatus(orderId, OrderStatus.CANCELLED.name)
                }
            }
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cleanupLegacyDummyData() {
        orderDao.deleteOrderById("CP-IND-4821")
    }

    suspend fun clearLocalUserData() {
        runCatching {
            cartDao.clearCart()
            orderDao.clearAllOrders()
        }
    }
}

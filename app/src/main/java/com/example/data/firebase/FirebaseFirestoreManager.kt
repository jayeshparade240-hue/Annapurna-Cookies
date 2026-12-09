package com.example.data.firebase

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.AddressEntity
import com.example.model.BulkTier
import com.example.model.CategoryEntity
import com.example.model.Order
import com.example.model.OrderItemRecord
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.model.ProductCoupon
import com.example.model.ProductEntity
import com.example.model.ProductFaq
import com.example.model.ProductOffer
import com.example.model.ProductReview
import com.example.model.UserProfileEntity
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = Firebase.auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

class FirebaseFirestoreManager(context: Context) {

    private val appContext: Context = context.applicationContext.also { ctx ->
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
    }

    private val databaseId: String = appContext.getString(R.string.firestore_database_id)
    val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    // ==========================================
    // USERS COLLECTION
    // ==========================================

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        val docRef = db.collection("users").document(profile.uid)
        val safeName = profile.name.ifBlank {
            profile.clinicName.ifBlank {
                profile.email.substringBefore("@").ifBlank { "CrumbCraft Customer" }
            }
        }
        val data = hashMapOf(
            "uid" to profile.uid,
            "name" to safeName,
            "email" to profile.email,
            "phone" to profile.phone,
            "role" to "customer",
            "clinicName" to profile.clinicName,
            "gstin" to profile.gstin,
            "address" to profile.address,
            "city" to profile.city.ifBlank { "Indore" },
            "pincode" to profile.pincode,
            "createdAt" to FieldValue.serverTimestamp()
        ).apply {
            if (profile.latitude != null) put("latitude", profile.latitude)
            if (profile.longitude != null) put("longitude", profile.longitude)
        }
        try {
            docRef.set(data, SetOptions.merge()).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }

    suspend fun getUserProfile(uid: String): UserProfileEntity? {
        val docRef = db.collection("users").document(uid)
        return try {
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                UserProfileEntity(
                    uid = snapshot.getString("uid") ?: uid,
                    name = snapshot.getString("name") ?: "",
                    email = snapshot.getString("email") ?: "",
                    phone = snapshot.getString("phone") ?: "",
                    role = snapshot.getString("role") ?: "customer",
                    clinicName = snapshot.getString("clinicName") ?: "",
                    gstin = snapshot.getString("gstin") ?: "",
                    address = snapshot.getString("address") ?: "",
                    city = snapshot.getString("city") ?: "Indore",
                    pincode = snapshot.getString("pincode") ?: "",
                    latitude = snapshot.getDouble("latitude"),
                    longitude = snapshot.getDouble("longitude")
                )
            } else null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            null
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfileEntity?> = callbackFlow {
        if (uid.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val docRef = db.collection("users").document(uid)
        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, docRef.path)
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                val profile = UserProfileEntity(
                    uid = snapshot.getString("uid") ?: uid,
                    name = snapshot.getString("name") ?: "",
                    email = snapshot.getString("email") ?: "",
                    phone = snapshot.getString("phone") ?: "",
                    role = snapshot.getString("role") ?: "customer",
                    clinicName = snapshot.getString("clinicName") ?: "",
                    gstin = snapshot.getString("gstin") ?: "",
                    address = snapshot.getString("address") ?: "",
                    city = snapshot.getString("city") ?: "Indore",
                    pincode = snapshot.getString("pincode") ?: "",
                    latitude = snapshot.getDouble("latitude"),
                    longitude = snapshot.getDouble("longitude")
                )
                trySend(profile)
            } else {
                trySend(null)
            }
        }
        awaitClose { listener.remove() }
    }

    // ==========================================
    // PRODUCTS COLLECTION
    // ==========================================

    fun observeAvailableProducts(): Flow<List<Product>> = callbackFlow {
        val path = "products"
        val listener = db.collection(path)
            .whereEqualTo("isAvailable", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.documents)
                }
            }
        awaitClose { listener.remove() }
    }.map { docs ->
        docs.mapNotNull { doc -> parseProductDocument(doc) }
    }.flowOn(Dispatchers.Default)

    private fun parseProductDocument(doc: DocumentSnapshot): Product? {
        return try {
            val name = doc.getString("name").orEmpty()
            if (name.isBlank()) return null
            val basePrice = (doc.get("price") as? Number)?.toDouble() ?: 0.0
            val rawMrp = (doc.get("mrp") as? Number)?.toDouble() ?: 0.0
            val computedMrp = if (rawMrp > 0) rawMrp else basePrice
            val stockLong = (doc.get("stock") as? Number)?.toLong() ?: 0L
            val isAvailable = doc.getBoolean("isAvailable") ?: true
            val categoryId = doc.getString("categoryId").orEmpty()
            val categoryName = doc.getString("categoryName").orEmpty().ifBlank { categoryId }
            val sku = doc.getString("sku").orEmpty().trim()
            val description = doc.getString("description").orEmpty()
            val packSize = doc.getString("packSize").orEmpty().trim()
            val isSterile = doc.getBoolean("isSterile") ?: false
            val sterilizationMethod = doc.getString("sterilizationMethod").orEmpty().trim()
            val certification = doc.getString("certification").orEmpty().trim()
            val isRx = doc.getBoolean("isPrescriptionRequired") ?: false
            val rawImageUrl = doc.getString("imageUrl").orEmpty().trim()
            val rawImageUrls = (doc.get("imageUrls") as? List<*>)
                ?.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotBlank) }
                .orEmpty()
            val resolvedImageUrls = if (rawImageUrls.isNotEmpty()) {
                if (rawImageUrl.isNotBlank() && rawImageUrl !in rawImageUrls) {
                    listOf(rawImageUrl) + rawImageUrls
                } else {
                    rawImageUrls
                }
            } else if (rawImageUrl.isNotBlank()) {
                listOf(rawImageUrl)
            } else {
                emptyList()
            }
            val resolvedImageUrl = rawImageUrl.ifBlank { resolvedImageUrls.firstOrNull().orEmpty() }

            val specsRaw = doc.get("specifications") as? Map<*, *>
            val specifications = specsRaw?.entries
                ?.mapNotNull { (k, v) ->
                    val key = k?.toString() ?: return@mapNotNull null
                    val value = v?.toString() ?: return@mapNotNull null
                    key to value
                }?.toMap().orEmpty()

            val featuresRaw = doc.get("features") as? List<*>
            val features = featuresRaw?.mapNotNull { it?.toString() }.orEmpty()

            val overview = (doc.getString("overview") ?: doc.getString("productOverview")).orEmpty().trim()
            val strength = (doc.getString("strength") ?: doc.getString("dosageStrength")).orEmpty().trim()
            val composition = (doc.getString("composition")
                ?: doc.getString("ingredients")
                ?: doc.getString("saltComposition")).orEmpty().trim()
            val brandName = (doc.getString("brandName") ?: doc.getString("brand")).orEmpty().trim()
            val manufacturer = (doc.getString("manufacturer")
                ?: doc.getString("manufacturerName")
                ?: "").trim()
            val usesAndBenefits = readStringOrList(doc, "usesAndBenefits", "uses", "benefits")
            val howToUse = readStringOrList(doc, "howToUse", "directions", "usageInstructions")
            val dosageInfo = readStringOrList(doc, "dosageInfo", "dosage", "dosageInformation")
            val sideEffects = readStringOrList(doc, "sideEffects", "adverseEffects")
            val safetyInfo = readStringOrList(doc, "safetyInfo", "safetyAdvice", "warnings")
            val storageInstructions = readStringOrList(doc, "storageInstructions", "storage")
            val recentBuyCount = ((doc.get("recentBuyCount") as? Number)?.toInt()
                ?: (doc.get("buyersCount") as? Number)?.toInt()
                ?: 0).coerceAtLeast(0)
            val expiryDate = (doc.getString("expiryDate") ?: doc.getString("expiry")).orEmpty().trim()
            val returnPolicy = doc.getString("returnPolicy").orEmpty().trim()
            val deliveryEta = doc.getString("deliveryEta").orEmpty().trim()
            val estimatedDeliveryDate = (doc.getString("estimatedDeliveryDate")
                ?: doc.getString("deliveryDate")).orEmpty().trim()
            val writtenBy = doc.getString("writtenBy").orEmpty().trim()
            val reviewedBy = doc.getString("reviewedBy").orEmpty().trim()
            val lastUpdated = doc.getString("lastUpdated").orEmpty().trim()
            val supportPhone = doc.getString("supportPhone").orEmpty().trim()
            val rating = ((doc.get("rating") as? Number)?.toDouble()
                ?: (doc.get("averageRating") as? Number)?.toDouble()
                ?: 0.0).coerceIn(0.0, 5.0)
            val ratingCount = ((doc.get("ratingCount") as? Number)?.toInt()
                ?: (doc.get("reviewCount") as? Number)?.toInt()
                ?: 0).coerceAtLeast(0)

            val offersRaw = doc.get("offers") as? List<*>
            val offers = offersRaw?.mapNotNull { entry ->
                val map = entry as? Map<*, *> ?: return@mapNotNull null
                val title = map["title"]?.toString()?.trim().orEmpty()
                val subtitle = map["subtitle"]?.toString()?.trim().orEmpty()
                if (title.isBlank() && subtitle.isBlank()) return@mapNotNull null
                ProductOffer(
                    title = title,
                    subtitle = subtitle,
                    promoCode = map["promoCode"]?.toString()?.trim().orEmpty(),
                    minOrderAmount = (map["minOrderAmount"] as? Number)?.toDouble() ?: 0.0,
                    discountAmount = (map["discountAmount"] as? Number)?.toDouble() ?: 0.0,
                    discountPercent = (map["discountPercent"] as? Number)?.toInt()?.coerceIn(0, 100) ?: 0
                )
            }.orEmpty()

            val couponsRaw = doc.get("coupons") as? List<*>
            val coupons = couponsRaw?.mapNotNull { entry ->
                when (entry) {
                    is String -> entry.trim().takeIf { it.isNotBlank() }?.let { ProductCoupon(code = it) }
                    is Map<*, *> -> {
                        val code = (entry["code"] ?: entry["promoCode"])?.toString()?.trim().orEmpty()
                        val title = entry["title"]?.toString()?.trim().orEmpty()
                        val desc = (entry["description"] ?: entry["subtitle"])?.toString()?.trim().orEmpty()
                        if (code.isBlank() && title.isBlank()) null
                        else ProductCoupon(
                            code = code,
                            title = title,
                            description = desc,
                            minOrderAmount = (entry["minOrderAmount"] as? Number)?.toDouble() ?: 0.0,
                            discountAmount = (entry["discountAmount"] as? Number)?.toDouble() ?: 0.0,
                            discountPercent = (entry["discountPercent"] as? Number)?.toInt()?.coerceIn(0, 100) ?: 0
                        )
                    }
                    else -> null
                }
            }.orEmpty()

            val reviewsRaw = doc.get("reviews") as? List<*>
            val reviews = reviewsRaw?.mapNotNull { entry ->
                val map = entry as? Map<*, *> ?: return@mapNotNull null
                val comment = (map["comment"] ?: map["review"] ?: map["text"])?.toString()?.trim().orEmpty()
                val reviewer = (map["reviewerName"] ?: map["author"] ?: map["userName"])?.toString()?.trim().orEmpty()
                val reviewRating = (map["rating"] as? Number)?.toDouble()?.coerceIn(0.0, 5.0) ?: 0.0
                if (comment.isBlank() && reviewer.isBlank() && reviewRating <= 0.0) return@mapNotNull null
                ProductReview(
                    reviewerName = reviewer.ifBlank { "Customer" },
                    rating = reviewRating,
                    comment = comment,
                    date = map["date"]?.toString()?.trim().orEmpty()
                )
            }.orEmpty()

            val faqsRaw = doc.get("faqs") as? List<*>
            val faqs = faqsRaw?.mapNotNull { entry ->
                val map = entry as? Map<*, *> ?: return@mapNotNull null
                val question = (map["question"] ?: map["q"])?.toString()?.trim().orEmpty()
                val answer = (map["answer"] ?: map["a"])?.toString()?.trim().orEmpty()
                if (question.isBlank() || answer.isBlank()) return@mapNotNull null
                ProductFaq(question = question, answer = answer)
            }.orEmpty()

            val relatedProductIds = (doc.get("relatedProductIds") as? List<*>)
                ?.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotBlank) }
                .orEmpty()
            val alternativeProductIds = (doc.get("alternativeProductIds") as? List<*>)
                ?.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotBlank) }
                .orEmpty()

            val gstPercent = (doc.get("gstPercent") as? Number)?.toDouble()?.coerceIn(0.0, 28.0) ?: 12.0
            val rawBulkTiers = doc.get("bulkTiers") as? List<*>
            val parsedBulkTiers = rawBulkTiers?.mapNotNull { entry ->
                val map = entry as? Map<*, *> ?: return@mapNotNull null
                val minQty = (map["minQty"] as? Number)?.toInt()?.coerceAtLeast(1) ?: return@mapNotNull null
                val maxQty = (map["maxQty"] as? Number)?.toInt()
                val tierPrice = (map["unitPrice"] as? Number)?.toDouble() ?: return@mapNotNull null
                val discountPct = (map["discountPercent"] as? Number)?.toInt()?.coerceIn(0, 95) ?: 0
                BulkTier(minQty = minQty, maxQty = maxQty, unitPrice = tierPrice, discountPercent = discountPct)
            }?.sortedBy { it.minQty }
            val bulkTiers = parsedBulkTiers.orEmpty()

            Product(
                id = doc.id,
                name = name,
                categoryId = categoryId,
                categoryName = categoryName,
                sku = sku,
                description = description,
                overview = overview,
                packSize = packSize,
                strength = strength,
                unitPrice = basePrice,
                mrp = computedMrp,
                bulkTiers = bulkTiers,
                isSterile = isSterile,
                sterilizationMethod = sterilizationMethod,
                certification = certification,
                gstPercent = gstPercent,
                inStock = stockLong > 0 && isAvailable,
                stockCount = stockLong.toInt(),
                isPrescriptionRequired = isRx,
                specifications = specifications,
                features = features,
                imageUrl = resolvedImageUrl,
                imageUrls = resolvedImageUrls,
                composition = composition,
                brandName = brandName,
                manufacturer = manufacturer,
                usesAndBenefits = usesAndBenefits,
                howToUse = howToUse,
                dosageInfo = dosageInfo,
                sideEffects = sideEffects,
                safetyInfo = safetyInfo,
                storageInstructions = storageInstructions,
                recentBuyCount = recentBuyCount,
                expiryDate = expiryDate,
                returnPolicy = returnPolicy,
                deliveryEta = deliveryEta,
                estimatedDeliveryDate = estimatedDeliveryDate,
                writtenBy = writtenBy,
                reviewedBy = reviewedBy,
                lastUpdated = lastUpdated,
                supportPhone = supportPhone,
                rating = rating,
                ratingCount = ratingCount,
                offers = offers,
                coupons = coupons,
                reviews = reviews,
                faqs = faqs,
                relatedProductIds = relatedProductIds,
                alternativeProductIds = alternativeProductIds
            )
        } catch (e: Exception) {
            Log.w("FirestoreManager", "Error parsing product ${doc.id}", e)
            null
        }
    }

    private fun readStringOrList(doc: DocumentSnapshot, vararg keys: String): String {
        for (key in keys) {
            val raw = doc.get(key) ?: continue
            when (raw) {
                is String -> {
                    val trimmed = raw.trim()
                    if (trimmed.isNotEmpty()) return trimmed
                }
                is List<*> -> {
                    val joined = raw.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotBlank) }
                        .joinToString("\n• ", prefix = "• ")
                    if (joined.length > 2) return joined
                }
            }
        }
        return ""
    }

    // ==========================================
    // CATEGORIES COLLECTION
    // ==========================================

    fun observeCategories(): Flow<List<CategoryEntity>> = callbackFlow {
        val path = "categories"
        val listener = db.collection(path)
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.documents)
                }
            }
        awaitClose { listener.remove() }
    }.map { docs ->
        docs.mapNotNull { doc ->
            try {
                val name = doc.getString("name").orEmpty()
                val catId = doc.getString("categoryId").orEmpty().ifBlank { doc.id }
                if (name.isBlank() && catId.isBlank()) return@mapNotNull null
                CategoryEntity(
                    categoryId = catId,
                    name = name.ifBlank { catId },
                    imageUrl = doc.getString("imageUrl").orEmpty().trim(),
                    isActive = doc.getBoolean("isActive") ?: true,
                    shortDesc = doc.getString("shortDesc").orEmpty()
                )
            } catch (e: Exception) {
                Log.w("FirestoreManager", "Error parsing category ${doc.id}", e)
                null
            }
        }
    }.flowOn(Dispatchers.Default)

    // ==========================================
    // ORDERS COLLECTION
    // ==========================================

    fun observeCustomerOrders(customerId: String): Flow<List<Order>> = callbackFlow {
        if (customerId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val path = "orders"
        val listener = db.collection(path)
            .whereEqualTo("customerId", customerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.documents)
                }
            }
        awaitClose { listener.remove() }
    }.map { docs ->
        docs.mapNotNull { doc ->
            try {
                val orderId = doc.id
                val statusStr = (doc.getString("orderStatus") ?: "PENDING").trim().uppercase()
                val statusEnum = when (statusStr) {
                    "DELIVERED", "COMPLETED" -> OrderStatus.DELIVERED
                    "DISPATCHED", "OUT_FOR_DELIVERY", "IN_TRANSIT", "SHIPPED" -> OrderStatus.DISPATCHED
                    "CANCELLED", "CANCELED" -> OrderStatus.CANCELLED
                    "PROCESSING", "PACKED", "CONFIRMED", "PACKING" -> OrderStatus.PROCESSING
                    else -> OrderStatus.PENDING
                }
                val subtotal = (doc.get("subtotal") as? Number)?.toDouble() ?: 0.0
                val delivery = (doc.get("deliveryCharge") as? Number)?.toDouble() ?: 0.0
                val total = (doc.get("totalAmount") as? Number)?.toDouble() ?: (subtotal + delivery)
                val gst = (doc.get("gstAmount") as? Number)?.toDouble() ?: (subtotal * 0.12)
                val clinic = doc.getString("clinicName") ?: ""
                val doctor = doc.getString("doctorName") ?: ""
                val address = doc.getString("deliveryAddress") ?: ""
                val phone = doc.getString("phone") ?: ""
                val pincode = doc.getString("pincode") ?: ""
                val gstin = doc.getString("gstin") ?: ""
                val paymentMethod = doc.getString("paymentMethod") ?: ""
                val dateDisplay = doc.getString("dateDisplay") ?: ""
                val createdAtMillis = doc.getTimestamp("createdAt")?.toDate()?.time
                    ?: (doc.get("createdAtMillis") as? Number)?.toLong()
                    ?: 0L
                val rawProducts = doc.get("products") as? List<*>
                val lineItems = rawProducts?.mapNotNull { entry ->
                    val map = entry as? Map<*, *> ?: return@mapNotNull null
                    val itemName = map["name"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val qty = (map["quantity"] as? Number)?.toInt() ?: 1
                    OrderItemRecord(
                        productId = map["productId"]?.toString().orEmpty(),
                        name = itemName,
                        quantity = qty,
                        unitPrice = (map["unitPrice"] as? Number)?.toDouble() ?: 0.0,
                        subtotal = (map["subtotal"] as? Number)?.toDouble() ?: 0.0,
                        packSize = map["packSize"]?.toString().orEmpty()
                    )
                }.orEmpty()
                val summary = lineItems.joinToString(", ") { "${it.name} (x${it.quantity})" }

                val statusUpdatedAtMillis = doc.getTimestamp("statusUpdatedAt")?.toDate()?.time
                    ?: doc.getTimestamp("updatedAt")?.toDate()?.time
                    ?: (doc.get("statusUpdatedAtMillis") as? Number)?.toLong()
                    ?: createdAtMillis
                val trackingNote = doc.getString("trackingNote").orEmpty().trim()
                val estimatedArrival = (doc.getString("estimatedArrival") ?: doc.getString("eta")).orEmpty().trim()
                val deliveryPartnerName = (doc.getString("deliveryPartnerName") ?: doc.getString("riderName")).orEmpty().trim()
                val deliveryPartnerPhone = (doc.getString("deliveryPartnerPhone") ?: doc.getString("riderPhone")).orEmpty().trim()
                val originLabel = (doc.getString("originLabel") ?: doc.getString("dispatchedFrom")).orEmpty().trim()
                val riderLatitude = (doc.get("riderLatitude") as? Number)?.toDouble()
                val riderLongitude = (doc.get("riderLongitude") as? Number)?.toDouble()

                Order(
                    id = orderId,
                    date = dateDisplay,
                    items = emptyList(),
                    subtotal = subtotal,
                    gstAmount = gst,
                    deliveryFee = delivery,
                    totalAmount = total,
                    clinicName = clinic,
                    doctorName = doctor,
                    address = address,
                    pincode = pincode,
                    contactPhone = phone,
                    gstin = gstin,
                    paymentMethod = paymentMethod,
                    status = statusEnum,
                    latitude = doc.getDouble("latitude"),
                    longitude = doc.getDouble("longitude"),
                    itemsSummary = summary,
                    lineItems = lineItems,
                    prescriptionReference = doc.getString("prescriptionReference").orEmpty(),
                    promoCode = doc.getString("promoCode").orEmpty(),
                    discountAmount = (doc.get("discountAmount") as? Number)?.toDouble() ?: 0.0,
                    trackingNote = trackingNote,
                    estimatedArrival = estimatedArrival,
                    deliveryPartnerName = deliveryPartnerName,
                    deliveryPartnerPhone = deliveryPartnerPhone,
                    originLabel = originLabel,
                    riderLatitude = riderLatitude,
                    riderLongitude = riderLongitude,
                    createdAtMillis = createdAtMillis,
                    statusUpdatedAtMillis = statusUpdatedAtMillis
                )
            } catch (e: Exception) {
                Log.w("FirestoreManager", "Error parsing order ${doc.id}", e)
                null
            }
        }.sortedByDescending { it.createdAtMillis }
    }.flowOn(Dispatchers.Default)

    suspend fun createOrder(order: Order, customerId: String): Result<String> {
        val docRef = db.collection("orders").document(order.id)
        return try {
            // Re-verify live server stock & availability immediately before placing order
            for (item in order.items) {
                val productSnap = db.collection("products").document(item.product.id).get().await()
                if (!productSnap.exists()) {
                    return Result.failure(IllegalStateException("${item.product.name} is no longer listed."))
                }
                val isAvail = productSnap.getBoolean("isAvailable") ?: true
                val liveStock = (productSnap.get("stock") as? Number)?.toLong() ?: 0L
                if (!isAvail || liveStock < item.quantity) {
                    return Result.failure(
                        IllegalStateException("Insufficient live stock for ${item.product.name} ($liveStock remaining).")
                    )
                }
            }

            val productSummaries = order.items.map { item ->
                mapOf(
                    "productId" to item.product.id,
                    "name" to item.product.name,
                    "packSize" to item.product.packSize,
                    "quantity" to item.quantity,
                    "unitPrice" to item.unitPriceApplied,
                    "subtotal" to item.subtotal
                )
            }
            val data = hashMapOf(
                "orderId" to order.id,
                "customerId" to customerId,
                "products" to productSummaries,
                "deliveryAddress" to order.address,
                "clinicName" to order.clinicName,
                "doctorName" to order.doctorName,
                "phone" to order.contactPhone,
                "pincode" to order.pincode,
                "gstin" to order.gstin,
                "subtotal" to order.subtotal,
                "gstAmount" to order.gstAmount,
                "deliveryCharge" to order.deliveryFee,
                "totalAmount" to order.totalAmount,
                "paymentMethod" to order.paymentMethod,
                "paymentStatus" to "PENDING",
                "orderStatus" to "PENDING",
                "dateDisplay" to order.date,
                "createdAtMillis" to order.createdAtMillis,
                "statusUpdatedAtMillis" to order.statusUpdatedAtMillis,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).apply {
                if (order.latitude != null) put("latitude", order.latitude)
                if (order.longitude != null) put("longitude", order.longitude)
                if (order.prescriptionReference.isNotBlank()) {
                    put("prescriptionReference", order.prescriptionReference)
                }
                if (order.promoCode.isNotBlank()) {
                    put("promoCode", order.promoCode)
                }
                if (order.discountAmount > 0.0) {
                    put("discountAmount", order.discountAmount)
                }
            }
            docRef.set(data).await()
            Result.success(order.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(orderId: String, customerId: String): Result<Unit> {
        val docRef = db.collection("orders").document(orderId)
        return try {
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("Order not found in cloud records."))
            }
            if (snap.getString("customerId") != customerId) {
                return Result.failure(IllegalStateException("Unauthorized to cancel this order."))
            }
            val status = snap.getString("orderStatus") ?: "PENDING"
            if (status != "PENDING") {
                return Result.failure(IllegalStateException("Only pending orders can be cancelled (current: $status)."))
            }
            docRef.update("orderStatus", "CANCELLED").await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // ==========================================
    // ADDRESSES COLLECTION
    // ==========================================

    fun observeAddresses(customerId: String): Flow<List<AddressEntity>> = callbackFlow {
        if (customerId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val path = "addresses"
        val listener = db.collection(path)
            .whereEqualTo("customerId", customerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val addresses = snapshot.documents.mapNotNull { doc ->
                        try {
                            AddressEntity(
                                addressId = doc.getString("addressId").orEmpty().ifBlank { doc.id },
                                customerId = doc.getString("customerId").orEmpty(),
                                fullName = doc.getString("fullName").orEmpty(),
                                phone = doc.getString("phone").orEmpty(),
                                address = doc.getString("address").orEmpty(),
                                city = doc.getString("city").orEmpty().ifBlank { "Indore" },
                                pincode = doc.getString("pincode").orEmpty(),
                                latitude = (doc.get("latitude") as? Number)?.toDouble(),
                                longitude = (doc.get("longitude") as? Number)?.toDouble()
                            )
                        } catch (e: Exception) {
                            Log.w("FirestoreManager", "Error parsing address ${doc.id}", e)
                            null
                        }
                    }
                    trySend(addresses)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveAddress(address: AddressEntity) {
        val docRef = if (address.addressId.isNotBlank()) {
            db.collection("addresses").document(address.addressId)
        } else {
            db.collection("addresses").document()
        }
        val data = hashMapOf(
            "customerId" to address.customerId,
            "fullName" to address.fullName,
            "phone" to address.phone,
            "address" to address.address,
            "city" to address.city.ifBlank { "Indore" },
            "pincode" to address.pincode,
            "createdAt" to FieldValue.serverTimestamp()
        ).apply {
            if (address.latitude != null) put("latitude", address.latitude)
            if (address.longitude != null) put("longitude", address.longitude)
        }
        try {
            docRef.set(data, SetOptions.merge()).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }
}

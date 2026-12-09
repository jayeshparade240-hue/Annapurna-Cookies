package com.example.ui

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CarePointRepository
import com.example.data.PromoCodeEngine
import com.example.data.PromoValidationResult
import com.example.data.location.FetchedLocationAddress
import com.example.data.location.LocationAddressHelper
import com.example.model.AddressEntity
import com.example.model.CartItem
import com.example.model.CategoryEntity
import com.example.model.CustomerProfile
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.model.PromoDeal
import com.example.navigation.Screen
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Stack

@OptIn(ExperimentalCoroutinesApi::class)
class CarePointViewModel(private val repository: CarePointRepository) : ViewModel() {

    private val navStack = Stack<Screen>()

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    private val _selectedProductId = MutableStateFlow<String?>(null)
    private val _selectedProductBackup = MutableStateFlow<Product?>(null)

    // Auth State
    private val _currentUser = MutableStateFlow<FirebaseUser?>(repository.authManager.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _customerProfile = MutableStateFlow(CustomerProfile())
    val customerProfile: StateFlow<CustomerProfile> = _customerProfile.asStateFlow()

    private val _wishlistProductIds = MutableStateFlow<Set<String>>(emptySet())
    val wishlistProductIds: StateFlow<Set<String>> = _wishlistProductIds.asStateFlow()

    private val _isCatalogLoading = MutableStateFlow(false)
    val isCatalogLoading: StateFlow<Boolean> = _isCatalogLoading.asStateFlow()

    // Auth-gated real-time products stream from Cloud Firestore
    val products: StateFlow<List<Product>> = _currentUser.flatMapLatest { user ->
        if (user != null) {
            _isCatalogLoading.value = true
            repository.observeAvailableProducts().onEach {
                _isCatalogLoading.value = false
            }
        } else {
            _isCatalogLoading.value = false
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Auth-gated real-time categories stream from Cloud Firestore (empty until owner adds categories/products)
    private val firestoreCategories: StateFlow<List<CategoryEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) {
            repository.observeActiveCategories()
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val categories: StateFlow<List<CategoryEntity>> = combine(firestoreCategories, products) { remoteCategories, prods ->
        val knownIds = remoteCategories.map { it.categoryId }.toSet()
        val derivedFromProducts = prods
            .filter { it.categoryId.isNotBlank() && it.categoryId !in knownIds }
            .distinctBy { it.categoryId }
            .map { prod ->
                CategoryEntity(
                    categoryId = prod.categoryId,
                    name = prod.categoryName.ifBlank { prod.categoryId },
                    imageUrl = prod.primaryImageUrl,
                    isActive = true
                )
            }
        remoteCategories + derivedFromProducts
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Filtered products list
    val displayedProducts: StateFlow<List<Product>> = combine(products, _searchQuery, _selectedCategoryId) { prods, query, catId ->
        val trimmedQuery = query.trim()
        prods.filter { product ->
            val matchesCategory = catId == null || product.categoryId.equals(catId, ignoreCase = true)
            val matchesQuery = trimmedQuery.isBlank() ||
                product.name.contains(trimmedQuery, ignoreCase = true) ||
                product.sku.contains(trimmedQuery, ignoreCase = true) ||
                product.description.contains(trimmedQuery, ignoreCase = true) ||
                product.categoryName.contains(trimmedQuery, ignoreCase = true) ||
                product.categoryId.contains(trimmedQuery, ignoreCase = true) ||
                product.composition.contains(trimmedQuery, ignoreCase = true) ||
                product.brandName.contains(trimmedQuery, ignoreCase = true) ||
                product.manufacturer.contains(trimmedQuery, ignoreCase = true) ||
                product.strength.contains(trimmedQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live selected product synced with latest Firestore stock and prices
    val selectedProduct: StateFlow<Product?> = combine(
        products,
        _selectedProductId,
        _selectedProductBackup
    ) { prods, id, backup ->
        if (id == null) null else prods.find { it.id == id } ?: backup
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Checkout form state (empty until filled by user or loaded from Firestore profile)
    val checkoutClinicName = MutableStateFlow("")
    val checkoutDoctorName = MutableStateFlow("")
    val checkoutAddress = MutableStateFlow("")
    val checkoutPincode = MutableStateFlow("")
    val checkoutPhone = MutableStateFlow("")
    val checkoutGstin = MutableStateFlow("")
    val checkoutPrescriptionRef = MutableStateFlow("")
    val checkoutLatitude = MutableStateFlow<Double?>(null)
    val checkoutLongitude = MutableStateFlow<Double?>(null)
    val isFetchingLocation = MutableStateFlow(false)
    val locationFetchError = MutableStateFlow<String?>(null)
    val checkoutFormError = MutableStateFlow<String?>(null)

    companion object {
        const val PAYMENT_METHOD_COD = "Cash on Delivery"
    }

    val selectedPaymentMethod = MutableStateFlow(PAYMENT_METHOD_COD)
    val lastPlacedOrder = MutableStateFlow<Order?>(null)
    val orderSubmitError = MutableStateFlow<String?>(null)
    val isSubmittingOrder = MutableStateFlow(false)

    val cartItems: StateFlow<List<CartItem>> = repository.observeCartItems(products).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Auth-gated Orders from Firestore and local cache
    val orders: StateFlow<List<Order>> = _currentUser.flatMapLatest { user ->
        if (user != null) {
            repository.observeOrdersForUser(user.uid)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Auth-gated saved delivery addresses from Firestore
    val savedAddresses: StateFlow<List<AddressEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) {
            repository.observeAddressesForUser(user.uid)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val cartQuantities: StateFlow<Map<String, Int>> = cartItems.map { items ->
        items.associate { it.product.id to it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val hasPrescriptionItems: StateFlow<Boolean> = cartItems.map { items ->
        items.any { it.product.isPrescriptionRequired }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val cartItemCount: StateFlow<Int> = cartItems.map { items ->
        items.sumOf { it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val cartSubtotal: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.subtotal }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val gstAmount: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.subtotal * (it.product.gstPercent / 100.0) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val deliveryFee: StateFlow<Double> = cartSubtotal.map { sub ->
        if (sub >= 1000.0 || sub == 0.0) 0.0 else 80.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val _promoInput = MutableStateFlow("")
    val promoInput: StateFlow<String> = _promoInput.asStateFlow()

    private val _appliedPromoCode = MutableStateFlow<String?>(null)
    val appliedPromoCode: StateFlow<String?> = _appliedPromoCode.asStateFlow()

    private val _promoError = MutableStateFlow<String?>(null)
    val promoError: StateFlow<String?> = _promoError.asStateFlow()

    val availableCartPromos: StateFlow<List<PromoDeal>> = cartItems.map { items ->
        PromoCodeEngine.extractPromosFromCart(items)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val promoDiscountAmount: StateFlow<Double> = combine(
        cartSubtotal,
        _appliedPromoCode,
        availableCartPromos
    ) { sub, appliedCode, promos ->
        PromoCodeEngine.calculateDiscount(sub, appliedCode, promos)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTotal: StateFlow<Double> = combine(
        cartSubtotal,
        promoDiscountAmount,
        gstAmount,
        deliveryFee
    ) { sub, discount, gst, fee ->
        (sub - discount).coerceAtLeast(0.0) + gst + fee
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        viewModelScope.launch {
            try {
                repository.cleanupLegacyDummyData()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }

        // Automatically clear applied promo code if cart becomes ineligible
        viewModelScope.launch {
            combine(cartItems, _appliedPromoCode) { items, code -> items to code }
                .collect { (items, code) ->
                    if (code != null) {
                        val sub = items.sumOf { it.subtotal }
                        val promos = PromoCodeEngine.extractPromosFromCart(items)
                        val deal = promos.find { it.code.equals(code, ignoreCase = true) }
                        if (items.isEmpty() || deal == null) {
                            _appliedPromoCode.value = null
                            _promoError.value = null
                        } else if (sub < deal.minOrderAmount) {
                            _appliedPromoCode.value = null
                            _promoError.value = "Promo ${deal.code} removed: requires minimum ₹${deal.minOrderAmount.toInt()} order."
                        }
                    }
                }
        }

        // Observe Firebase Auth state
        viewModelScope.launch {
            var lastUid: String? = repository.authManager.currentUser?.uid
            repository.authManager.observeAuthState().collect { user ->
                _currentUser.value = user
                if (user != null) {
                    val userChanged = lastUid != null && lastUid != user.uid
                    lastUid = user.uid
                    if (userChanged) {
                        repository.clearLocalUserData()
                        clearCheckoutFields()
                    }
                    val firestoreProfile = try {
                        repository.firestoreManager.getUserProfile(user.uid)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null
                    }
                    if (firestoreProfile != null) {
                        val prof = CustomerProfile(
                            uid = user.uid,
                            clinicName = firestoreProfile.clinicName,
                            doctorName = firestoreProfile.name,
                            email = firestoreProfile.email,
                            phone = firestoreProfile.phone,
                            gstin = firestoreProfile.gstin,
                            address = firestoreProfile.address,
                            city = firestoreProfile.city,
                            pincode = firestoreProfile.pincode,
                            role = firestoreProfile.role,
                            latitude = firestoreProfile.latitude,
                            longitude = firestoreProfile.longitude
                        )
                        _customerProfile.value = prof
                        syncCheckoutFromProfileIfBlank(prof)
                    } else {
                        _customerProfile.value = CustomerProfile(uid = user.uid)
                        if (userChanged) clearCheckoutFields()
                    }
                } else {
                    if (lastUid != null) {
                        repository.clearLocalUserData()
                    }
                    lastUid = null
                    _customerProfile.value = CustomerProfile()
                    clearCheckoutFields()
                    if (_currentScreen.value != Screen.Splash && _currentScreen.value != Screen.Login) {
                        navStack.clear()
                        _currentScreen.value = Screen.Login
                    }
                }
            }
        }
    }

    private fun syncCheckoutFromProfileIfBlank(prof: CustomerProfile) {
        if (checkoutClinicName.value.isBlank() && prof.clinicName.isNotBlank()) checkoutClinicName.value = prof.clinicName
        if (checkoutDoctorName.value.isBlank() && prof.doctorName.isNotBlank()) checkoutDoctorName.value = prof.doctorName
        if (checkoutAddress.value.isBlank() && prof.address.isNotBlank()) checkoutAddress.value = prof.address
        if (checkoutPincode.value.isBlank() && prof.pincode.isNotBlank()) checkoutPincode.value = prof.pincode
        if (checkoutPhone.value.isBlank() && prof.phone.isNotBlank()) checkoutPhone.value = prof.phone
        if (checkoutGstin.value.isBlank() && prof.gstin.isNotBlank()) checkoutGstin.value = prof.gstin
        if (checkoutLatitude.value == null && checkoutLongitude.value == null &&
            prof.latitude != null && prof.longitude != null
        ) {
            checkoutLatitude.value = prof.latitude
            checkoutLongitude.value = prof.longitude
        }
    }

    private fun syncCheckoutFromProfile(prof: CustomerProfile) {
        if (prof.clinicName.isNotBlank()) checkoutClinicName.value = prof.clinicName
        if (prof.doctorName.isNotBlank()) checkoutDoctorName.value = prof.doctorName
        if (prof.address.isNotBlank()) checkoutAddress.value = prof.address
        if (prof.pincode.isNotBlank()) checkoutPincode.value = prof.pincode
        if (prof.phone.isNotBlank()) checkoutPhone.value = prof.phone
        if (prof.gstin.isNotBlank()) checkoutGstin.value = prof.gstin
        if (prof.latitude != null && prof.longitude != null) {
            checkoutLatitude.value = prof.latitude
            checkoutLongitude.value = prof.longitude
        }
    }

    private fun clearCheckoutFields() {
        checkoutClinicName.value = ""
        checkoutDoctorName.value = ""
        checkoutAddress.value = ""
        checkoutPincode.value = ""
        checkoutPhone.value = ""
        checkoutGstin.value = ""
        checkoutPrescriptionRef.value = ""
        checkoutLatitude.value = null
        checkoutLongitude.value = null
        locationFetchError.value = null
        checkoutFormError.value = null
        _appliedPromoCode.value = null
        _promoInput.value = ""
        _promoError.value = null
    }

    fun onSplashContinue() {
        navStack.clear()
        _currentScreen.value = if (_currentUser.value != null) Screen.Home else Screen.Login
    }

    fun onLoginSuccess() {
        navStack.clear()
        _currentScreen.value = Screen.Home
    }

    fun selectBottomTab(tab: Screen) {
        if (_currentScreen.value == tab) return
        navStack.clear()
        if (tab != Screen.Home) {
            navStack.push(Screen.Home)
        }
        _currentScreen.value = tab
    }

    fun navigateTo(screen: Screen) {
        if (_currentScreen.value != screen) {
            navStack.push(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        return if (navStack.isNotEmpty()) {
            _currentScreen.value = navStack.pop()
            true
        } else {
            val fallback = if (_currentUser.value != null) Screen.Home else Screen.Login
            if (_currentScreen.value != fallback && _currentScreen.value != Screen.Splash) {
                _currentScreen.value = fallback
                true
            } else {
                false
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun viewProduct(product: Product) {
        _selectedProductId.value = product.id
        _selectedProductBackup.value = product
        navigateTo(Screen.ProductDetails)
    }

    fun toggleWishlist(productId: String) {
        if (productId.isBlank()) return
        val current = _wishlistProductIds.value
        _wishlistProductIds.value = if (productId in current) {
            current - productId
        } else {
            current + productId
        }
    }

    fun addToCart(
        productId: String,
        quantity: Int = 1,
        onResult: (added: Boolean, message: String?) -> Unit = { _, _ -> }
    ) {
        val product = products.value.find { it.id == productId }
        if (product != null && (!product.inStock || product.stockCount <= 0)) {
            onResult(false, "${product.name} is currently out of stock.")
            return
        }
        val existingQty = cartItems.value.find { it.product.id == productId }?.quantity ?: 0
        if (product != null && existingQty >= product.stockCount) {
            onResult(false, "Maximum available stock (${product.stockCount}) already in basket.")
            return
        }
        val clampedDelta = if (product != null) {
            quantity.coerceAtMost((product.stockCount - existingQty).coerceAtLeast(0))
        } else {
            quantity
        }
        if (clampedDelta <= 0) return

        viewModelScope.launch {
            repository.addToCart(productId, clampedDelta)
            onResult(true, null)
        }
    }

    fun updateCartQuantity(productId: String, quantity: Int) {
        val maxStock = products.value.find { it.id == productId }?.stockCount
        val safeQty = if (maxStock != null && maxStock > 0) quantity.coerceAtMost(maxStock) else quantity
        viewModelScope.launch {
            repository.setQuantity(productId, safeQty)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        _appliedPromoCode.value = null
        _promoInput.value = ""
        _promoError.value = null
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun setPromoInput(code: String) {
        _promoInput.value = code
        _promoError.value = null
    }

    fun applyPromoCode(rawCode: String = _promoInput.value): Boolean {
        return when (val result = PromoCodeEngine.validateAndCompute(rawCode, cartItems.value)) {
            is PromoValidationResult.Valid -> {
                _appliedPromoCode.value = result.deal.code
                _promoInput.value = result.deal.code
                _promoError.value = null
                true
            }
            is PromoValidationResult.Invalid -> {
                _promoError.value = result.message
                false
            }
        }
    }

    fun removePromoCode() {
        _appliedPromoCode.value = null
        _promoInput.value = ""
        _promoError.value = null
    }

    // ==========================================
    // GOOGLE SIGN-IN & CLINIC PROFILE
    // ==========================================

    fun attemptAutoSignIn(
        context: Context,
        credentialManager: CredentialManager?
    ) {
        if (_currentUser.value != null || credentialManager == null) return
        viewModelScope.launch {
            repository.authManager.attemptAutoSignIn(context, credentialManager)
        }
    }

    fun signInWithGoogle(
        context: Context,
        credentialManager: CredentialManager?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onCancelled: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.authManager.signInWithGoogle(context, credentialManager)
            result.onSuccess { authResult ->
                val user = authResult.user
                if (user != null) {
                    val existing = repository.firestoreManager.getUserProfile(user.uid)
                    if (existing == null) {
                        _customerProfile.value = CustomerProfile(uid = user.uid)
                        clearCheckoutFields()
                    }
                }
                onSuccess()
            }.onFailure { e ->
                if (e is GetCredentialCancellationException) {
                    onCancelled()
                } else {
                    onError(e.localizedMessage ?: "Google Sign-In failed. Please try again.")
                }
            }
        }
    }

    fun saveFacilityProfile(
        profile: CustomerProfile,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = _currentUser.value
        if (user == null) {
            onError("Please sign in with Google first.")
            return
        }
        viewModelScope.launch {
            try {
                val updated = profile.copy(
                    uid = user.uid,
                    email = profile.email.trim(),
                    role = "customer"
                )
                repository.syncUserProfile(updated)
                _customerProfile.value = updated
                syncCheckoutFromProfile(updated)
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Failed to save facility profile.")
            }
        }
    }

    fun signOut(credentialManager: CredentialManager? = null) {
        viewModelScope.launch {
            repository.authManager.signOut(credentialManager)
            repository.clearLocalUserData()
            _currentUser.value = null
            _customerProfile.value = CustomerProfile()
            _searchQuery.value = ""
            _selectedCategoryId.value = null
            _selectedProductId.value = null
            _selectedProductBackup.value = null
            lastPlacedOrder.value = null
            orderSubmitError.value = null
            clearCheckoutFields()
            navStack.clear()
            _currentScreen.value = Screen.Login
        }
    }

    // ==========================================
    // CHECKOUT & ORDER SUBMISSION
    // ==========================================

    fun setCheckoutClinicName(name: String) {
        checkoutClinicName.value = name
        checkoutFormError.value = null
    }

    fun setCheckoutDoctorName(name: String) {
        checkoutDoctorName.value = name
        checkoutFormError.value = null
    }

    fun setCheckoutAddress(addr: String) {
        checkoutAddress.value = addr
        checkoutFormError.value = null
    }

    fun setCheckoutPincode(pin: String) {
        checkoutPincode.value = pin
        checkoutFormError.value = null
    }

    fun setCheckoutPhone(ph: String) {
        checkoutPhone.value = ph
        checkoutFormError.value = null
    }

    fun setCheckoutGstin(gst: String) {
        checkoutGstin.value = gst
    }

    fun setCheckoutPrescriptionRef(ref: String) {
        checkoutPrescriptionRef.value = ref
        checkoutFormError.value = null
    }

    fun selectSavedAddress(addr: AddressEntity) {
        if (addr.address.isNotBlank()) checkoutAddress.value = addr.address
        if (addr.pincode.isNotBlank()) checkoutPincode.value = addr.pincode
        if (addr.phone.isNotBlank()) checkoutPhone.value = addr.phone
        if (checkoutDoctorName.value.isBlank() && addr.fullName.isNotBlank()) {
            checkoutDoctorName.value = addr.fullName
        }
        checkoutLatitude.value = addr.latitude
        checkoutLongitude.value = addr.longitude
        checkoutFormError.value = null
    }

    fun saveCurrentCheckoutAddress(onResult: (Boolean, String?) -> Unit = { _, _ -> }) {
        val addressText = checkoutAddress.value.trim()
        val pin = checkoutPincode.value.trim()
        if (addressText.isBlank() || pin.length < 6) {
            onResult(false, "Enter a valid delivery address and 6-digit pincode to save.")
            return
        }
        val uid = _currentUser.value?.uid
        if (uid.isNullOrBlank()) {
            onResult(false, "Please sign in with Google first.")
            return
        }
        viewModelScope.launch {
            val addressId = "addr_${System.currentTimeMillis()}"
            val entity = AddressEntity(
                addressId = addressId,
                customerId = uid,
                fullName = checkoutDoctorName.value.trim().ifBlank { checkoutClinicName.value.trim() },
                phone = checkoutPhone.value.trim(),
                address = addressText,
                city = "Indore",
                pincode = pin,
                latitude = checkoutLatitude.value,
                longitude = checkoutLongitude.value
            )
            val result = repository.saveDeliveryAddress(entity)
            result.onSuccess {
                onResult(true, "Delivery address saved to address book.")
            }.onFailure { err ->
                onResult(false, err.localizedMessage ?: "Failed to save delivery address.")
            }
        }
    }

    fun clearCheckoutCoordinates() {
        checkoutLatitude.value = null
        checkoutLongitude.value = null
    }

    fun fetchLiveLocationForCheckout(context: Context) {
        if (isFetchingLocation.value) return
        viewModelScope.launch {
            isFetchingLocation.value = true
            locationFetchError.value = null
            checkoutFormError.value = null
            try {
                val helper = LocationAddressHelper(context)
                val result = helper.fetchCurrentDeliveryAddress()
                result.onSuccess { fetched ->
                    checkoutAddress.value = fetched.addressLine
                    if (fetched.pincode.isNotBlank()) {
                        checkoutPincode.value = fetched.pincode
                    }
                    checkoutLatitude.value = fetched.latitude
                    checkoutLongitude.value = fetched.longitude
                }.onFailure { err ->
                    locationFetchError.value = err.localizedMessage
                        ?: "Could not fetch your live location. Please enter your address manually."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                locationFetchError.value = e.localizedMessage
                    ?: "Could not fetch your live location. Please enter your address manually."
            } finally {
                isFetchingLocation.value = false
            }
        }
    }

    fun fetchLiveLocationAddress(
        context: Context,
        onResult: (FetchedLocationAddress) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val helper = LocationAddressHelper(context)
                val result = helper.fetchCurrentDeliveryAddress()
                result.onSuccess(onResult).onFailure { err ->
                    onError(
                        err.localizedMessage
                            ?: "Could not fetch your live location. Please enter your address manually."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(
                    e.localizedMessage
                        ?: "Could not fetch your live location. Please enter your address manually."
                )
            }
        }
    }

    fun validateAndProceedToPayment(): Boolean {
        val currentCart = cartItems.value
        if (currentCart.isEmpty()) {
            checkoutFormError.value = "Your basket is empty"
            return false
        }
        val unavailableItem = currentCart.firstOrNull { !it.product.inStock || it.quantity > it.product.stockCount }
        if (unavailableItem != null) {
            checkoutFormError.value = "${unavailableItem.product.name} exceeds available stock (${unavailableItem.product.stockCount})"
            return false
        }
        if (checkoutDoctorName.value.isBlank()) {
            checkoutFormError.value = "Recipient Full Name is required"
            return false
        }
        if (checkoutAddress.value.isBlank()) {
            checkoutFormError.value = "Indore delivery address is required"
            return false
        }
        if (checkoutPincode.value.isBlank() || checkoutPincode.value.length < 6) {
            checkoutFormError.value = "Valid 6-digit Indore Pincode is required"
            return false
        }
        if (checkoutPhone.value.isBlank() || checkoutPhone.value.filter { it.isDigit() }.length < 10) {
            checkoutFormError.value = "Valid 10-digit mobile number is required"
            return false
        }
        if (currentCart.any { it.product.isPrescriptionRequired } && checkoutPrescriptionRef.value.isBlank()) {
            checkoutFormError.value = "Custom gift message or order note is required for personalized boxes"
            return false
        }
        checkoutFormError.value = null
        orderSubmitError.value = null
        navigateTo(Screen.Payment)
        return true
    }

    fun submitOrder() {
        if (isSubmittingOrder.value) return
        val currentItems = cartItems.value
        if (currentItems.isEmpty()) {
            orderSubmitError.value = "Your basket is empty or items are no longer available."
            return
        }
        val unavailableItem = currentItems.firstOrNull { !it.product.inStock || it.quantity > it.product.stockCount }
        if (unavailableItem != null) {
            orderSubmitError.value = "${unavailableItem.product.name} exceeds available stock (${unavailableItem.product.stockCount})."
            return
        }
        if (_currentUser.value == null) {
            orderSubmitError.value = "Please sign in with Google to place an order."
            return
        }

        val nowMillis = System.currentTimeMillis()
        val orderNumber = "CP-IND-${nowMillis.toString().takeLast(6)}${(10..99).random()}"
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val dateString = sdf.format(Date(nowMillis))
        val paymentMode = selectedPaymentMethod.value.ifBlank { PAYMENT_METHOD_COD }
        val summary = currentItems.joinToString(", ") { "${it.product.name} (x${it.quantity})" }

        val appliedPromo = _appliedPromoCode.value.orEmpty()
        val promos = PromoCodeEngine.extractPromosFromCart(currentItems)
        val computedSubtotal = currentItems.sumOf { it.subtotal }
        val computedGst = currentItems.sumOf { it.subtotal * (it.product.gstPercent / 100.0) }
        val computedFee = if (computedSubtotal >= 1000.0 || computedSubtotal == 0.0) 0.0 else 80.0
        val computedDiscount = PromoCodeEngine.calculateDiscount(computedSubtotal, appliedPromo.ifBlank { null }, promos)
        val computedTotal = (computedSubtotal - computedDiscount).coerceAtLeast(0.0) + computedGst + computedFee

        val newOrder = Order(
            id = orderNumber,
            date = dateString,
            items = currentItems,
            subtotal = computedSubtotal,
            gstAmount = computedGst,
            deliveryFee = computedFee,
            totalAmount = computedTotal,
            clinicName = checkoutClinicName.value.trim(),
            doctorName = checkoutDoctorName.value.trim(),
            address = checkoutAddress.value.trim(),
            pincode = checkoutPincode.value.trim(),
            contactPhone = checkoutPhone.value.trim(),
            gstin = checkoutGstin.value.trim(),
            paymentMethod = paymentMode,
            status = OrderStatus.PENDING,
            latitude = checkoutLatitude.value,
            longitude = checkoutLongitude.value,
            itemsSummary = summary,
            prescriptionReference = checkoutPrescriptionRef.value.trim(),
            promoCode = if (computedDiscount > 0.0) appliedPromo else "",
            discountAmount = computedDiscount,
            createdAtMillis = nowMillis,
            statusUpdatedAtMillis = nowMillis
        )

        viewModelScope.launch {
            isSubmittingOrder.value = true
            orderSubmitError.value = null
            try {
                val result = repository.placeOrder(newOrder)
                result.onSuccess {
                    lastPlacedOrder.value = newOrder
                    _appliedPromoCode.value = null
                    _promoInput.value = ""
                    _promoError.value = null
                    navStack.clear()
                    navStack.push(Screen.Home)
                    _currentScreen.value = Screen.OrderConfirmation
                }.onFailure { e ->
                    orderSubmitError.value = e.localizedMessage
                        ?: "Failed to place order. Please check your connection and try again."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                orderSubmitError.value = e.localizedMessage
                    ?: "Failed to place order. Please check your connection and try again."
            } finally {
                isSubmittingOrder.value = false
            }
        }
    }

    fun cancelOrder(
        orderId: String,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val result = repository.cancelOrder(orderId)
            result.onSuccess {
                onResult(true, "Order $orderId has been cancelled.")
            }.onFailure { err ->
                onResult(false, err.localizedMessage ?: "Unable to cancel this order.")
            }
        }
    }

    fun reorderOrder(
        order: Order,
        onResult: (addedCount: Int, skippedNames: List<String>) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val liveProducts = products.value
            val currentCartMap = cartItems.value.associate { it.product.id to it.quantity }
            var addedCount = 0
            val skippedNames = mutableListOf<String>()

            if (order.lineItems.isNotEmpty()) {
                order.lineItems.forEach { record ->
                    val liveProd = liveProducts.find { it.id == record.productId }
                    if (liveProd == null || !liveProd.inStock || liveProd.stockCount <= 0) {
                        skippedNames.add(record.name.ifBlank { record.productId })
                    } else {
                        val existing = currentCartMap[liveProd.id] ?: 0
                        val delta = record.quantity.coerceAtMost((liveProd.stockCount - existing).coerceAtLeast(0))
                        if (delta > 0) {
                            repository.addToCart(liveProd.id, delta)
                            addedCount += 1
                        } else {
                            skippedNames.add(liveProd.name)
                        }
                    }
                }
            } else if (order.items.isNotEmpty()) {
                order.items.forEach { item ->
                    val liveProd = liveProducts.find { it.id == item.product.id }
                    if (liveProd == null || !liveProd.inStock || liveProd.stockCount <= 0) {
                        skippedNames.add(item.product.name)
                    } else {
                        val existing = currentCartMap[liveProd.id] ?: 0
                        val delta = item.quantity.coerceAtMost((liveProd.stockCount - existing).coerceAtLeast(0))
                        if (delta > 0) {
                            repository.addToCart(liveProd.id, delta)
                            addedCount += 1
                        } else {
                            skippedNames.add(liveProd.name)
                        }
                    }
                }
            }
            onResult(addedCount, skippedNames)
        }
    }
}

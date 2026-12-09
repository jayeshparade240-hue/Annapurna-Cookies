package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.invoice.GstInvoicePdfGenerator
import com.example.navigation.Screen
import com.example.ui.CarePointViewModel
import com.example.ui.components.CarePointBottomBar
import com.example.ui.components.CarePointNavigationRail
import com.example.ui.components.CarePointTopBar
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.ProductDetailsScreen
import com.example.ui.screens.ProductListingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CarePointTheme
import com.example.ui.theme.Cream
import com.google.firebase.FirebaseApp

private val bottomBarScreens = setOf(
    Screen.Home,
    Screen.Categories,
    Screen.Cart,
    Screen.Orders,
    Screen.Profile
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (FirebaseApp.getApps(applicationContext).isEmpty()) {
            FirebaseApp.initializeApp(applicationContext)
        }

        val app = application as CarePointApplication
        val repository = app.repository

        setContent {
            CarePointTheme {
                val viewModel: CarePointViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return CarePointViewModel(repository) as T
                        }
                    }
                )
                CarePointApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun CarePointApp(viewModel: CarePointViewModel) {
    val context = LocalContext.current
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val saveableStateHolder = rememberSaveableStateHolder()

    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val customerProfile by viewModel.customerProfile.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val selectedProduct by viewModel.selectedProduct.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val cartItemCount by viewModel.cartItemCount.collectAsStateWithLifecycle()
    val cartQuantities by viewModel.cartQuantities.collectAsStateWithLifecycle()
    val wishlistProductIds by viewModel.wishlistProductIds.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.attemptAutoSignIn(context, credentialManager)
    }

    BackHandler(enabled = currentScreen != Screen.Home && currentScreen != Screen.Splash && currentScreen != Screen.Login) {
        viewModel.navigateBack()
    }

    val effectiveScreen = if (currentUser == null && currentScreen != Screen.Splash) {
        Screen.Login
    } else {
        currentScreen
    }

    val isFullBleedScreen = effectiveScreen == Screen.Splash ||
        effectiveScreen == Screen.Login ||
        effectiveScreen == Screen.Register ||
        effectiveScreen == Screen.ProductDetails
    val showBottomBar = effectiveScreen in bottomBarScreens
    val canNavigateBack = effectiveScreen !in listOf(Screen.Home, Screen.Splash, Screen.Login)

    val selectedCategoryName = remember(categories, selectedCategoryId) {
        categories.find { it.categoryId == selectedCategoryId }?.name
            ?: selectedCategoryId?.takeIf { it.isNotBlank() }
            ?: "All Cookies"
    }

    val topBarTitle = when (effectiveScreen) {
        Screen.Splash, Screen.Login, Screen.Register, Screen.ProductDetails -> ""
        Screen.Home -> "Annapurna Cookies"
        Screen.Categories -> "Explore"
        Screen.ProductListing -> selectedCategoryName
        Screen.Cart -> "My Cart"
        Screen.Checkout -> "Checkout"
        Screen.Payment -> "Order & Payment"
        Screen.OrderConfirmation -> "Order Confirmed"
        Screen.Orders -> "My Orders"
        Screen.Profile -> "Profile"
    }

    val subtitle = remember(customerProfile.address, customerProfile.city, currentUser?.email) {
        when {
            customerProfile.address.isNotBlank() ->
                listOf(customerProfile.address, customerProfile.city.ifBlank { "Indore" })
                    .joinToString(", ")
            else -> "Freshly Baked • Indore"
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp && showBottomBar
        Scaffold(
            containerColor = Cream,
            topBar = {
                if (!isFullBleedScreen) {
                    CarePointTopBar(
                        title = topBarTitle,
                        canNavigateBack = canNavigateBack,
                        onNavigateBack = { viewModel.navigateBack() },
                        onCartClick = { viewModel.navigateTo(Screen.Cart) },
                        cartItemCount = cartItemCount,
                        subtitle = subtitle,
                        onProfileClick = { viewModel.selectBottomTab(Screen.Profile) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Cream)
                    .padding(innerPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (useNavigationRail) {
                        CarePointNavigationRail(
                            currentScreen = effectiveScreen,
                            onTabSelected = viewModel::selectBottomTab,
                            cartItemCount = cartItemCount
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        AnimatedContent(
                            targetState = effectiveScreen,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = if (effectiveScreen == Screen.ProductDetails) 1080.dp else 720.dp),
                            label = "screen_transition",
                            transitionSpec = {
                                val isTabSwitch = initialState in bottomBarScreens && targetState in bottomBarScreens
                                if (isTabSwitch) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    fadeIn(animationSpec = tween(140)) togetherWith fadeOut(animationSpec = tween(110))
                                }
                            }
                        ) { targetScreen ->
                            saveableStateHolder.SaveableStateProvider(key = targetScreen.route) {
                                when (targetScreen) {
                                    Screen.Splash -> {
                                        SplashScreen(
                                            onContinue = viewModel::onSplashContinue
                                        )
                                    }

                                    Screen.Login -> {
                                        LoginScreen(
                                            onGoogleSignIn = { onSuccess, onError, onCancelled ->
                                                viewModel.signInWithGoogle(
                                                    context = context,
                                                    credentialManager = credentialManager,
                                                    onSuccess = {
                                                        onSuccess()
                                                        Toast.makeText(context, "Signed in with Google", Toast.LENGTH_SHORT).show()
                                                        viewModel.onLoginSuccess()
                                                    },
                                                    onError = onError,
                                                    onCancelled = onCancelled
                                                )
                                            }
                                        )
                                    }

                                    Screen.Register -> {
                                        RegisterScreen(
                                            existingProfile = customerProfile,
                                            onFetchLiveLocation = { onResult, onError ->
                                                viewModel.fetchLiveLocationAddress(
                                                    context = context,
                                                    onResult = onResult,
                                                    onError = onError
                                                )
                                            },
                                            onSaveFacilityProfile = { profile, onSuccess, onError ->
                                                viewModel.saveFacilityProfile(
                                                    profile = profile,
                                                    onSuccess = {
                                                        onSuccess()
                                                        Toast.makeText(context, "Profile Saved", Toast.LENGTH_SHORT).show()
                                                        viewModel.navigateBack()
                                                    },
                                                    onError = onError
                                                )
                                            },
                                            onCancel = { viewModel.navigateBack() }
                                        )
                                    }

                                    Screen.Home -> {
                                        val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                                        val displayedProducts by viewModel.displayedProducts.collectAsStateWithLifecycle()
                                        val isCatalogLoading by viewModel.isCatalogLoading.collectAsStateWithLifecycle()
                                        HomeScreen(
                                            products = displayedProducts,
                                            categories = categories,
                                            searchQuery = searchQuery,
                                            onSearchQueryChange = viewModel::setSearchQuery,
                                            selectedCategoryId = selectedCategoryId,
                                            onCategorySelect = viewModel::setCategory,
                                            onProductClick = viewModel::viewProduct,
                                            onAddToCart = { product ->
                                                viewModel.addToCart(product.id, 1) { added, message ->
                                                    val toastText = if (added) "Added ${product.name} to Basket" else (message ?: "Unavailable")
                                                    Toast.makeText(context, toastText, Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            cartQuantities = cartQuantities,
                                            onIncrementCart = { product ->
                                                viewModel.addToCart(product.id, 1) { added, message ->
                                                    if (!added && !message.isNullOrBlank()) {
                                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            onDecrementCart = { product ->
                                                val currentQty = cartQuantities[product.id] ?: 0
                                                viewModel.updateCartQuantity(product.id, currentQty - 1)
                                            },
                                            wishlistProductIds = wishlistProductIds,
                                            onToggleWishlist = viewModel::toggleWishlist,
                                            isLoading = isCatalogLoading,
                                            onExploreCategoriesClick = { viewModel.selectBottomTab(Screen.Categories) }
                                        )
                                    }

                                    Screen.Categories -> {
                                        val products by viewModel.products.collectAsStateWithLifecycle()
                                        CategoriesScreen(
                                            categories = categories,
                                            products = products,
                                            onCategoryClick = { category ->
                                                viewModel.setCategory(category.categoryId)
                                                viewModel.navigateTo(Screen.ProductListing)
                                            }
                                        )
                                    }

                                    Screen.ProductListing -> {
                                        val products by viewModel.products.collectAsStateWithLifecycle()
                                        val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                                        ProductListingScreen(
                                            categoryId = selectedCategoryId,
                                            categoryTitle = selectedCategoryName,
                                            products = products,
                                            searchQuery = searchQuery,
                                            onSearchQueryChange = viewModel::setSearchQuery,
                                            onProductClick = viewModel::viewProduct,
                                            onAddToCart = { product ->
                                                viewModel.addToCart(product.id, 1) { added, message ->
                                                    val toastText = if (added) "Added ${product.name} to Basket" else (message ?: "Unavailable")
                                                    Toast.makeText(context, toastText, Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            cartQuantities = cartQuantities,
                                            onIncrementCart = { product ->
                                                viewModel.addToCart(product.id, 1) { added, message ->
                                                    if (!added && !message.isNullOrBlank()) {
                                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            onDecrementCart = { product ->
                                                val currentQty = cartQuantities[product.id] ?: 0
                                                viewModel.updateCartQuantity(product.id, currentQty - 1)
                                            },
                                            wishlistProductIds = wishlistProductIds,
                                            onToggleWishlist = viewModel::toggleWishlist
                                        )
                                    }

                                    Screen.ProductDetails -> {
                                        val product = selectedProduct
                                        val allProducts by viewModel.products.collectAsStateWithLifecycle()
                                        val deliveryLocationLabel = remember(
                                            customerProfile.address,
                                            customerProfile.city,
                                            customerProfile.pincode
                                        ) {
                                            listOf(
                                                customerProfile.address.trim(),
                                                customerProfile.city.trim(),
                                                customerProfile.pincode.trim()
                                            ).filter { it.isNotBlank() }.joinToString(", ")
                                        }
                                        if (product != null) {
                                            ProductDetailsScreen(
                                                product = product,
                                                deliveryLocation = deliveryLocationLabel,
                                                allProducts = allProducts,
                                                onProductClick = viewModel::viewProduct,
                                                onAddToCart = { prod, qty ->
                                                    viewModel.addToCart(prod.id, qty) { added, message ->
                                                        if (added) {
                                                            Toast.makeText(context, "Added $qty x ${prod.name} to Basket", Toast.LENGTH_SHORT).show()
                                                            if (prod.id == product.id) {
                                                                viewModel.navigateTo(Screen.Cart)
                                                            }
                                                        } else {
                                                            Toast.makeText(context, message ?: "Unavailable", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                },
                                                onBuyNow = { prod, qty ->
                                                    viewModel.addToCart(prod.id, qty) { added, message ->
                                                        if (added) {
                                                            viewModel.navigateTo(Screen.Checkout)
                                                        } else {
                                                            Toast.makeText(context, message ?: "Unavailable", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                },
                                                onChangeLocationClick = {
                                                    viewModel.navigateTo(Screen.Register)
                                                },
                                                isWishlisted = product.id in wishlistProductIds,
                                                onToggleWishlist = { viewModel.toggleWishlist(product.id) },
                                                onNavigateBack = { viewModel.navigateBack() }
                                            )
                                        } else {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text("Cookie details are unavailable.")
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Button(onClick = { viewModel.selectBottomTab(Screen.Home) }) {
                                                    Text("Back to Cookie Menu")
                                                }
                                            }
                                        }
                                    }

                                    Screen.Cart -> {
                                        val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
                                        val cartSubtotal by viewModel.cartSubtotal.collectAsStateWithLifecycle()
                                        val gstAmount by viewModel.gstAmount.collectAsStateWithLifecycle()
                                        val deliveryFee by viewModel.deliveryFee.collectAsStateWithLifecycle()
                                        val cartTotal by viewModel.cartTotal.collectAsStateWithLifecycle()
                                        val availablePromos by viewModel.availableCartPromos.collectAsStateWithLifecycle()
                                        val promoInput by viewModel.promoInput.collectAsStateWithLifecycle()
                                        val appliedPromoCode by viewModel.appliedPromoCode.collectAsStateWithLifecycle()
                                        val promoDiscountAmount by viewModel.promoDiscountAmount.collectAsStateWithLifecycle()
                                        val promoError by viewModel.promoError.collectAsStateWithLifecycle()
                                        CartScreen(
                                            cartItems = cartItems,
                                            subtotal = cartSubtotal,
                                            gstAmount = gstAmount,
                                            deliveryFee = deliveryFee,
                                            total = cartTotal,
                                            onUpdateQuantity = viewModel::updateCartQuantity,
                                            onRemoveItem = viewModel::removeFromCart,
                                            onClearCart = viewModel::clearCart,
                                            onProceedToCheckout = { viewModel.navigateTo(Screen.Checkout) },
                                            onBrowseCatalog = { viewModel.selectBottomTab(Screen.Home) },
                                            availablePromos = availablePromos,
                                            promoInput = promoInput,
                                            onPromoInputChange = viewModel::setPromoInput,
                                            appliedPromoCode = appliedPromoCode,
                                            promoDiscountAmount = promoDiscountAmount,
                                            promoError = promoError,
                                            onApplyPromo = { code -> viewModel.applyPromoCode(code) },
                                            onRemovePromo = viewModel::removePromoCode,
                                            bottomBarOffset = if (showBottomBar && !useNavigationRail) 84.dp else 0.dp
                                        )
                                    }

                                    Screen.Checkout -> {
                                        val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
                                        val checkoutClinicName by viewModel.checkoutClinicName.collectAsStateWithLifecycle()
                                        val checkoutDoctorName by viewModel.checkoutDoctorName.collectAsStateWithLifecycle()
                                        val checkoutAddress by viewModel.checkoutAddress.collectAsStateWithLifecycle()
                                        val checkoutPincode by viewModel.checkoutPincode.collectAsStateWithLifecycle()
                                        val checkoutPhone by viewModel.checkoutPhone.collectAsStateWithLifecycle()
                                        val checkoutGstin by viewModel.checkoutGstin.collectAsStateWithLifecycle()
                                        val checkoutPrescriptionRef by viewModel.checkoutPrescriptionRef.collectAsStateWithLifecycle()
                                        val hasPrescriptionItems by viewModel.hasPrescriptionItems.collectAsStateWithLifecycle()
                                        val savedAddresses by viewModel.savedAddresses.collectAsStateWithLifecycle()
                                        val checkoutLatitude by viewModel.checkoutLatitude.collectAsStateWithLifecycle()
                                        val checkoutLongitude by viewModel.checkoutLongitude.collectAsStateWithLifecycle()
                                        val isFetchingLocation by viewModel.isFetchingLocation.collectAsStateWithLifecycle()
                                        val locationFetchError by viewModel.locationFetchError.collectAsStateWithLifecycle()
                                        val checkoutFormError by viewModel.checkoutFormError.collectAsStateWithLifecycle()
                                        val cartTotal by viewModel.cartTotal.collectAsStateWithLifecycle()
                                        CheckoutScreen(
                                            clinicName = checkoutClinicName,
                                            onClinicNameChange = { viewModel.setCheckoutClinicName(it) },
                                            doctorName = checkoutDoctorName,
                                            onDoctorNameChange = { viewModel.setCheckoutDoctorName(it) },
                                            address = checkoutAddress,
                                            onAddressChange = { viewModel.setCheckoutAddress(it) },
                                            pincode = checkoutPincode,
                                            onPincodeChange = { viewModel.setCheckoutPincode(it) },
                                            phone = checkoutPhone,
                                            onPhoneChange = { viewModel.setCheckoutPhone(it) },
                                            gstin = checkoutGstin,
                                            onGstinChange = { viewModel.setCheckoutGstin(it) },
                                            latitude = checkoutLatitude,
                                            longitude = checkoutLongitude,
                                            isFetchingLocation = isFetchingLocation,
                                            locationError = locationFetchError,
                                            onFetchLiveLocation = { viewModel.fetchLiveLocationForCheckout(context) },
                                            onClearCoordinates = { viewModel.clearCheckoutCoordinates() },
                                            errorMessage = checkoutFormError,
                                            itemCount = cartItemCount,
                                            totalAmount = cartTotal,
                                            onProceedToPayment = {
                                                viewModel.validateAndProceedToPayment()
                                            },
                                            savedAddresses = savedAddresses,
                                            onSelectAddress = viewModel::selectSavedAddress,
                                            onSaveAddressClick = {
                                                viewModel.saveCurrentCheckoutAddress { _, msg ->
                                                    if (!msg.isNullOrBlank()) {
                                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            requiresPrescriptionRef = hasPrescriptionItems,
                                            prescriptionRef = checkoutPrescriptionRef,
                                            onPrescriptionRefChange = viewModel::setCheckoutPrescriptionRef,
                                            cartItems = cartItems
                                        )
                                    }

                                    Screen.Payment -> {
                                        val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
                                        val selectedPaymentMethod by viewModel.selectedPaymentMethod.collectAsStateWithLifecycle()
                                        val cartSubtotal by viewModel.cartSubtotal.collectAsStateWithLifecycle()
                                        val gstAmount by viewModel.gstAmount.collectAsStateWithLifecycle()
                                        val deliveryFee by viewModel.deliveryFee.collectAsStateWithLifecycle()
                                        val cartTotal by viewModel.cartTotal.collectAsStateWithLifecycle()
                                        val appliedPromoCode by viewModel.appliedPromoCode.collectAsStateWithLifecycle()
                                        val promoDiscountAmount by viewModel.promoDiscountAmount.collectAsStateWithLifecycle()
                                        val checkoutClinicName by viewModel.checkoutClinicName.collectAsStateWithLifecycle()
                                        val isSubmittingOrder by viewModel.isSubmittingOrder.collectAsStateWithLifecycle()
                                        val orderSubmitError by viewModel.orderSubmitError.collectAsStateWithLifecycle()
                                        PaymentScreen(
                                            selectedPaymentMethod = selectedPaymentMethod,
                                            onPaymentMethodSelect = { viewModel.selectedPaymentMethod.value = it },
                                            subtotal = cartSubtotal,
                                            gstAmount = gstAmount,
                                            deliveryFee = deliveryFee,
                                            totalAmount = cartTotal,
                                            clinicName = checkoutClinicName,
                                            isSubmitting = isSubmittingOrder,
                                            errorMessage = orderSubmitError,
                                            onConfirmOrder = {
                                                viewModel.submitOrder()
                                            },
                                            promoCode = appliedPromoCode.orEmpty(),
                                            discountAmount = promoDiscountAmount,
                                            cartItems = cartItems
                                        )
                                    }

                                    Screen.OrderConfirmation -> {
                                        val lastPlacedOrder by viewModel.lastPlacedOrder.collectAsStateWithLifecycle()
                                        OrderConfirmationScreen(
                                            order = lastPlacedOrder,
                                            onViewOrders = { viewModel.selectBottomTab(Screen.Orders) },
                                            onContinueShopping = { viewModel.selectBottomTab(Screen.Home) },
                                            onDownloadInvoice = { order ->
                                                GstInvoicePdfGenerator.shareOrOpenInvoicePdf(context, order)
                                                    .onFailure { err ->
                                                        Toast.makeText(
                                                            context,
                                                            err.localizedMessage ?: "Unable to generate GST invoice PDF.",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                            }
                                        )
                                    }

                                    Screen.Orders -> {
                                        val orders by viewModel.orders.collectAsStateWithLifecycle()
                                        OrdersScreen(
                                            orders = orders,
                                            onBrowseCatalog = { viewModel.selectBottomTab(Screen.Home) },
                                            onReorder = { order ->
                                                viewModel.reorderOrder(order) { addedCount, skipped ->
                                                    val msg = when {
                                                        addedCount > 0 && skipped.isEmpty() -> "Added $addedCount item(s) to Basket"
                                                        addedCount > 0 -> "Added $addedCount item(s). Unavailable: ${skipped.joinToString(", ")}"
                                                        else -> "Items from this order are currently out of stock."
                                                    }
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    if (addedCount > 0) {
                                                        viewModel.navigateTo(Screen.Cart)
                                                    }
                                                }
                                            },
                                            onCancelOrder = { order ->
                                                viewModel.cancelOrder(order.id) { _, msg ->
                                                    if (!msg.isNullOrBlank()) {
                                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            onDownloadInvoice = { order ->
                                                GstInvoicePdfGenerator.shareOrOpenInvoicePdf(context, order)
                                                    .onFailure { err ->
                                                        Toast.makeText(
                                                            context,
                                                            err.localizedMessage ?: "Unable to generate GST invoice PDF.",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                            }
                                        )
                                    }

                                    Screen.Profile -> {
                                        val orders by viewModel.orders.collectAsStateWithLifecycle()
                                        val savedAddresses by viewModel.savedAddresses.collectAsStateWithLifecycle()
                                        ProfileScreen(
                                            profile = customerProfile,
                                            orders = orders,
                                            onEditProfile = { viewModel.navigateTo(Screen.Register) },
                                            onSignOut = {
                                                viewModel.signOut(credentialManager)
                                            },
                                            onViewOrders = { viewModel.selectBottomTab(Screen.Orders) },
                                            onBrowseCatalog = { viewModel.selectBottomTab(Screen.Home) },
                                            savedAddresses = savedAddresses
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Floating Pill Bottom Navigation Bar
                if (showBottomBar && !useNavigationRail) {
                    CarePointBottomBar(
                        currentScreen = effectiveScreen,
                        onTabSelected = viewModel::selectBottomTab,
                        cartItemCount = cartItemCount,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}

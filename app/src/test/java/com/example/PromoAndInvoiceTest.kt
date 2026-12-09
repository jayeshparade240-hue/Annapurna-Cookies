package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.example.data.PromoCodeEngine
import com.example.data.PromoValidationResult
import com.example.data.invoice.GstInvoicePdfGenerator
import com.example.model.CartItem
import com.example.model.CustomerProfile
import com.example.model.Order
import com.example.model.OrderItemRecord
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.model.ProductCoupon
import com.example.model.ProductOffer
import com.example.ui.CarePointViewModel
import com.example.ui.screens.CartScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.theme.CarePointTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements

@Implements(android.graphics.pdf.PdfDocument::class)
class TestShadowPdfDocument {
    @Implementation
    fun __constructor__() {}

    @Implementation
    fun startPage(pageInfo: android.graphics.pdf.PdfDocument.PageInfo): android.graphics.pdf.PdfDocument.Page {
        val page = org.robolectric.shadow.api.Shadow.newInstanceOf(android.graphics.pdf.PdfDocument.Page::class.java)
        val shadowPage = org.robolectric.shadow.api.Shadow.extract<TestShadowPdfPage>(page)
        val bitmap = android.graphics.Bitmap.createBitmap(
            pageInfo.pageWidth.coerceAtLeast(1),
            pageInfo.pageHeight.coerceAtLeast(1),
            android.graphics.Bitmap.Config.ARGB_8888
        )
        shadowPage.canvasInstance = android.graphics.Canvas(bitmap)
        shadowPage.infoInstance = pageInfo
        return page
    }

    @Implementation
    fun finishPage(page: android.graphics.pdf.PdfDocument.Page?) {}

    @Implementation
    fun writeTo(out: java.io.OutputStream) {
        out.write("%PDF-1.4\n%%EOF\n".toByteArray())
    }

    @Implementation
    fun close() {}
}

@Implements(android.graphics.pdf.PdfDocument.Page::class)
class TestShadowPdfPage {
    var canvasInstance: android.graphics.Canvas? = null
    var infoInstance: android.graphics.pdf.PdfDocument.PageInfo? = null

    @Implementation
    fun getCanvas(): android.graphics.Canvas {
        return canvasInstance ?: android.graphics.Canvas()
    }

    @Implementation
    fun getInfo(): android.graphics.pdf.PdfDocument.PageInfo? = infoInstance
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PromoAndInvoiceTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun sampleCartItems(): List<CartItem> {
        val sutureProduct = Product(
            id = "p-suture",
            name = "Vicryl Absorbable Suture 2-0",
            sku = "CP-SUT-02",
            packSize = "Box of 12",
            unitPrice = 600.0,
            gstPercent = 12.0,
            inStock = true,
            stockCount = 20,
            offers = listOf(
                ProductOffer(
                    title = "Clinic Bulk Offer",
                    subtitle = "Flat ₹150 off above ₹1000",
                    promoCode = "CLINIC150",
                    minOrderAmount = 1000.0,
                    discountAmount = 150.0
                )
            ),
            coupons = listOf(
                ProductCoupon(
                    code = "MED10",
                    title = "10% Clinic Savings",
                    description = "Save 10% on orders above ₹1500",
                    minOrderAmount = 1500.0,
                    discountPercent = 10
                )
            )
        )
        return listOf(
            CartItem(
                product = sutureProduct,
                quantity = 2,
                unitPriceApplied = 600.0
            )
        )
    }

    private fun sampleOrder(): Order = Order(
        id = "CP-IND-55501",
        date = "25 Nov 2026, 11:30 AM",
        items = emptyList(),
        subtotal = 1200.0,
        gstAmount = 144.0,
        deliveryFee = 0.0,
        totalAmount = 1194.0,
        clinicName = "Bombay Hospital Indore",
        doctorName = "Dr. Kulkarni",
        address = "Ring Road, Indore",
        pincode = "452010",
        contactPhone = "9826099999",
        gstin = "23AABCU9603R1ZM",
        paymentMethod = CarePointViewModel.PAYMENT_METHOD_COD,
        status = OrderStatus.DELIVERED,
        lineItems = listOf(
            OrderItemRecord(
                productId = "p-suture",
                name = "Vicryl Absorbable Suture 2-0",
                quantity = 2,
                unitPrice = 600.0,
                subtotal = 1200.0,
                packSize = "Box of 12"
            )
        ),
        prescriptionReference = "MP-RX-771",
        promoCode = "CLINIC150",
        discountAmount = 150.0
    )

    @Test
    fun promoCodeEngine_validatesFlatAndMinOrderThresholds() {
        val items = sampleCartItems() // subtotal = 1200.0

        val deals = PromoCodeEngine.extractPromosFromCart(items)
        assertEquals(2, deals.size)

        // Valid case-insensitive flat promo
        val flatRes = PromoCodeEngine.validateAndCompute("clinic150", items)
        assertTrue(flatRes is PromoValidationResult.Valid)
        flatRes as PromoValidationResult.Valid
        assertEquals("CLINIC150", flatRes.deal.code)
        assertEquals(150.0, flatRes.discountAmount, 0.001)

        // Below minimum order amount (1200 < 1500)
        val belowMin = PromoCodeEngine.validateAndCompute("MED10", items)
        assertTrue(belowMin is PromoValidationResult.Invalid)
        belowMin as PromoValidationResult.Invalid
        assertTrue(belowMin.message.contains("1500"))

        // Unknown promo code rejected
        val invalid = PromoCodeEngine.validateAndCompute("FAKE999", items)
        assertTrue(invalid is PromoValidationResult.Invalid)

        // Higher quantity satisfies percentage coupon (3 * 600 = 1800 -> 10% = 180)
        val threeQtyItems = listOf(items.first().copy(quantity = 3))
        val pctRes = PromoCodeEngine.validateAndCompute("MED10", threeQtyItems)
        assertTrue(pctRes is PromoValidationResult.Valid)
        pctRes as PromoValidationResult.Valid
        assertEquals(180.0, pctRes.discountAmount, 0.001)
    }

    @Test
    @Config(sdk = [36], shadows = [TestShadowPdfDocument::class, TestShadowPdfPage::class])
    fun gstInvoicePdfGenerator_createsCacheFileAndValidFileProviderUri() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val order = sampleOrder()

        val result = GstInvoicePdfGenerator.generateInvoicePdf(context, order)
        assertTrue("PDF failed: ${result.exceptionOrNull()?.stackTraceToString()}", result.isSuccess)
        val file = result.getOrThrow()
        assertTrue(file.exists())
        assertEquals("invoices", file.parentFile?.name)
        assertEquals("CP-IND-55501_GST_Invoice.pdf", file.name)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        assertEquals("content", uri.scheme)
        assertTrue(uri.toString().contains("invoices/CP-IND-55501_GST_Invoice.pdf"))
    }

    @Test
    fun cartScreen_appliesAndRemovesPromoCode_updatingTotals() {
        val items = sampleCartItems()
        val promos = PromoCodeEngine.extractPromosFromCart(items)
        var promoInput by mutableStateOf("")
        var appliedCode by mutableStateOf<String?>(null)
        var discount by mutableDoubleStateOf(0.0)
        var error by mutableStateOf<String?>(null)

        composeTestRule.setContent {
            CarePointTheme {
                val sub = 1200.0
                val gst = 144.0
                val fee = 0.0
                val total = (sub - discount) + gst + fee
                CartScreen(
                    cartItems = items,
                    subtotal = sub,
                    gstAmount = gst,
                    deliveryFee = fee,
                    total = total,
                    onUpdateQuantity = { _, _ -> },
                    onRemoveItem = {},
                    onClearCart = {},
                    onProceedToCheckout = {},
                    onBrowseCatalog = {},
                    availablePromos = promos,
                    promoInput = promoInput,
                    onPromoInputChange = {
                        promoInput = it
                        error = null
                    },
                    appliedPromoCode = appliedCode,
                    promoDiscountAmount = discount,
                    promoError = error,
                    onApplyPromo = { raw ->
                        when (val res = PromoCodeEngine.validateAndCompute(raw, items)) {
                            is PromoValidationResult.Valid -> {
                                appliedCode = res.deal.code
                                discount = res.discountAmount
                                promoInput = res.deal.code
                                error = null
                            }
                            is PromoValidationResult.Invalid -> {
                                error = res.message
                            }
                        }
                    },
                    onRemovePromo = {
                        appliedCode = null
                        discount = 0.0
                        promoInput = ""
                        error = null
                    }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cart_lazy_list").performScrollToNode(hasTestTag("cart_coupon_card"))
        composeTestRule.onNodeWithTag("cart_coupon_input").performTextInput("CLINIC150")
        composeTestRule.onNodeWithTag("cart_coupon_apply_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals("CLINIC150", appliedCode)
        assertEquals(150.0, discount, 0.001)
        composeTestRule.onNodeWithTag("cart_lazy_list").performScrollToNode(hasTestTag("cart_coupon_applied_banner"))
        composeTestRule.onNodeWithTag("cart_coupon_applied_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cart_lazy_list").performScrollToNode(hasTestTag("cart_summary_discount_row"))
        composeTestRule.onNodeWithTag("cart_summary_discount_row").assertIsDisplayed()
        composeTestRule.onNodeWithText("-₹150").assertIsDisplayed()

        // Remove promo
        composeTestRule.onNodeWithTag("cart_lazy_list").performScrollToNode(hasTestTag("cart_coupon_remove_button"))
        composeTestRule.onNodeWithTag("cart_coupon_remove_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(null, appliedCode)
        assertEquals(0.0, discount, 0.001)
    }

    @Test
    fun orderConfirmationScreen_triggersGstInvoiceCallback() {
        val order = sampleOrder()
        var exportedId: String? = null

        composeTestRule.setContent {
            CarePointTheme {
                OrderConfirmationScreen(
                    order = order,
                    onViewOrders = {},
                    onContinueShopping = {},
                    onDownloadInvoice = { exportedId = it.id }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirmation_invoice_button").performScrollTo().performClick()
        assertEquals("CP-IND-55501", exportedId)
    }

    @Test
    fun ordersScreen_displaysPromoDiscount_andTriggersGstInvoiceCallback() {
        val order = sampleOrder()
        var exportedId: String? = null

        composeTestRule.setContent {
            CarePointTheme {
                OrdersScreen(
                    orders = listOf(order),
                    onBrowseCatalog = {},
                    onDownloadInvoice = { exportedId = it.id }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Promo (CLINIC150): -₹150").assertIsDisplayed()
        composeTestRule.onNodeWithTag("order_invoice_CP-IND-55501").performScrollTo().performClick()
        assertEquals("CP-IND-55501", exportedId)
    }

    @Test
    fun paymentScreen_displaysPromoDiscount_andDynamicGstLabel() {
        composeTestRule.setContent {
            CarePointTheme {
                PaymentScreen(
                    selectedPaymentMethod = CarePointViewModel.PAYMENT_METHOD_COD,
                    onPaymentMethodSelect = {},
                    subtotal = 1200.0,
                    gstAmount = 144.0,
                    deliveryFee = 0.0,
                    totalAmount = 1194.0,
                    clinicName = "Bombay Hospital Indore",
                    onConfirmOrder = {},
                    promoCode = "CLINIC150",
                    discountAmount = 150.0
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("payment_promo_discount_row").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("GST (IGST / CGST)").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun registerScreen_allowsIndividualUserWithoutClinicNameOrGstin() {
        var savedProfile: CustomerProfile? = null

        composeTestRule.setContent {
            CarePointTheme {
                RegisterScreen(
                    existingProfile = CustomerProfile(uid = "user_1", email = "ananya@example.com"),
                    onFetchLiveLocation = { _, _ -> },
                    onSaveFacilityProfile = { profile, onSuccess, _ ->
                        savedProfile = profile
                        onSuccess()
                    },
                    onCancel = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("register_doctor_name").performScrollTo().performTextInput("Ananya Sharma")
        composeTestRule.onNodeWithTag("register_phone").performScrollTo().performTextInput("9826011223")
        composeTestRule.onNodeWithTag("register_address").performScrollTo().performTextInput("204 Saket Nagar, Indore")
        composeTestRule.onNodeWithTag("register_pincode").performScrollTo().performTextInput("452018")
        composeTestRule.onNodeWithTag("register_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("Ananya Sharma", savedProfile?.doctorName)
        assertEquals("", savedProfile?.clinicName)
        assertEquals("", savedProfile?.gstin)
        assertEquals("452018", savedProfile?.pincode)
    }

    @Test
    @Config(sdk = [36], shadows = [TestShadowPdfDocument::class, TestShadowPdfPage::class])
    fun gstInvoiceAndConfirmation_workForIndividualUserWithoutClinicName() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val consumerOrder = sampleOrder().copy(
            id = "CP-IND-77701",
            clinicName = "",
            doctorName = "Rohan Verma",
            gstin = ""
        )

        val pdfResult = GstInvoicePdfGenerator.generateInvoicePdf(context, consumerOrder)
        assertTrue("PDF failed: ${pdfResult.exceptionOrNull()?.stackTraceToString()}", pdfResult.isSuccess)
        assertTrue(pdfResult.getOrThrow().exists())

        composeTestRule.setContent {
            CarePointTheme {
                OrderConfirmationScreen(
                    order = consumerOrder,
                    onViewOrders = {},
                    onContinueShopping = {},
                    onDownloadInvoice = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Rohan Verma").performScrollTo().assertIsDisplayed()
    }
}

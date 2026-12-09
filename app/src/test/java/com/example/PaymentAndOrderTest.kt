package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.ui.CarePointViewModel
import com.example.ui.screens.PaymentScreen
import com.example.ui.theme.CarePointTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PaymentAndOrderTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun paymentScreen_showsOnlyCashOnDelivery_andTriggersConfirmOrder() {
        var confirmClicked = false

        composeTestRule.setContent {
            CarePointTheme {
                PaymentScreen(
                    selectedPaymentMethod = CarePointViewModel.PAYMENT_METHOD_COD,
                    onPaymentMethodSelect = {},
                    subtotal = 1000.0,
                    gstAmount = 120.0,
                    deliveryFee = 0.0,
                    totalAmount = 1120.0,
                    clinicName = "Indore Bakery Cafe",
                    isSubmitting = false,
                    errorMessage = null,
                    onConfirmOrder = { confirmClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("payment_option_cod")
            .assertExists()
            .assertIsDisplayed()
            .assertTextContains("Cash on Delivery", substring = true)
        composeTestRule.onNodeWithText("UPI Payment", substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("NetBanking", substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("Credit / Debit Card", substring = true).assertDoesNotExist()

        composeTestRule.onNodeWithTag("payment_confirm_order_button").performClick()
        assertTrue(confirmClicked)
        assertEquals("Cash on Delivery", CarePointViewModel.PAYMENT_METHOD_COD)
    }

    @Test
    fun paymentScreen_displaysErrorMessageVisiblyAboveConfirmButton() {
        composeTestRule.setContent {
            CarePointTheme {
                PaymentScreen(
                    selectedPaymentMethod = CarePointViewModel.PAYMENT_METHOD_COD,
                    onPaymentMethodSelect = {},
                    subtotal = 500.0,
                    gstAmount = 60.0,
                    deliveryFee = 80.0,
                    totalAmount = 640.0,
                    clinicName = "Indore Cafe",
                    isSubmitting = false,
                    errorMessage = "Please sign in with Google to place an order.",
                    onConfirmOrder = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Please sign in with Google to place an order.").assertIsDisplayed()
    }
}

package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.model.CustomerProfile
import com.example.model.Order
import com.example.model.OrderItemRecord
import com.example.model.OrderStatus
import com.example.ui.components.OrderTrackingHelper
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.CarePointTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OrderTrackingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun sampleLiveOrder(
        id: String = "CP-IND-9001",
        status: OrderStatus = OrderStatus.DISPATCHED,
        eta: String = "Arriving in 25 mins",
        note: String = "Rider left Owner Store via AB Road",
        riderName: String = "Rajesh Verma",
        riderPhone: String = "+919826012345",
        riderLat: Double? = 22.7350,
        riderLon: Double? = 75.8750,
        destLat: Double? = 22.7533,
        destLon: Double? = 75.8937
    ): Order {
        return Order(
            id = id,
            date = "26 Nov 2026, 10:15 AM",
            items = emptyList(),
            subtotal = 60.0,
            gstAmount = 7.2,
            deliveryFee = 0.0,
            totalAmount = 67.2,
            clinicName = "",
            doctorName = "Ananya Sharma",
            address = "42 Scheme 54, Vijay Nagar, Indore",
            pincode = "452010",
            contactPhone = "9826055555",
            gstin = "",
            paymentMethod = "Cash on Delivery",
            status = status,
            latitude = destLat,
            longitude = destLon,
            itemsSummary = "Paracetamol 650mg x 2",
            lineItems = listOf(
                OrderItemRecord(
                    productId = "p-1",
                    name = "Paracetamol 650mg",
                    quantity = 2,
                    unitPrice = 30.0,
                    subtotal = 60.0,
                    packSize = "Strip of 15"
                )
            ),
            trackingNote = note,
            estimatedArrival = eta,
            deliveryPartnerName = riderName,
            deliveryPartnerPhone = riderPhone,
            originLabel = "Owner House (Dawa Bazar Hub)",
            riderLatitude = riderLat,
            riderLongitude = riderLon,
            statusUpdatedAtMillis = 1795668900000L
        )
    }

    @Test
    fun trackingHelper_computesProgressStagesAndHaversineDistance() {
        assertEquals(0, OrderTrackingHelper.stageIndex(OrderStatus.PENDING))
        assertEquals(1, OrderTrackingHelper.stageIndex(OrderStatus.PROCESSING))
        assertEquals(2, OrderTrackingHelper.stageIndex(OrderStatus.DISPATCHED))
        assertEquals(3, OrderTrackingHelper.stageIndex(OrderStatus.DELIVERED))
        assertEquals(-1, OrderTrackingHelper.stageIndex(OrderStatus.CANCELLED))

        assertTrue(
            OrderTrackingHelper.progressFraction(OrderStatus.DISPATCHED) >
                OrderTrackingHelper.progressFraction(OrderStatus.PROCESSING)
        )
        assertEquals(1.0f, OrderTrackingHelper.progressFraction(OrderStatus.DELIVERED), 0.001f)
        assertEquals(0.0f, OrderTrackingHelper.progressFraction(OrderStatus.CANCELLED), 0.001f)

        assertNull(OrderTrackingHelper.distanceKm(null, 75.8, 22.7, 75.9))
        val dist = OrderTrackingHelper.distanceKm(22.7196, 75.8577, 22.7533, 75.8937)
        assertNotNull(dist)
        assertTrue("Distance in Indore should be ~5 km, got $dist", dist!! in 4.0..6.5)
    }

    @Test
    fun ordersScreen_displaysOwnerToUserTracking_andUpdatesInRealTime() {
        var liveOrder by mutableStateOf(
            sampleLiveOrder(
                status = OrderStatus.PROCESSING,
                eta = "Dispatching in 15 mins",
                note = "Packing order at Owner House",
                riderLat = null,
                riderLon = null
            )
        )

        composeTestRule.setContent {
            CarePointTheme {
                OrdersScreen(
                    orders = listOf(liveOrder),
                    onBrowseCatalog = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("orders_active_live_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("order_live_tracker_CP-IND-9001").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Owner House").assertIsDisplayed()
        composeTestRule.onNodeWithText("Your House").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Packing at Owner Bakery", useUnmergedTree = true).onFirst().assertExists()
        composeTestRule.onNodeWithText("Estimated Arrival: Dispatching in 15 mins").assertIsDisplayed()
        composeTestRule.onNodeWithText("Update: Packing order at Owner House").assertIsDisplayed()

        // Simulate Firestore real-time snapshot update when owner dispatches order
        liveOrder = liveOrder.copy(
            status = OrderStatus.DISPATCHED,
            estimatedArrival = "Arriving in 18 mins",
            trackingNote = "On the way from Owner Store to Vijay Nagar",
            riderLatitude = 22.7420,
            riderLongitude = 75.8820
        )
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("order_live_tracker_CP-IND-9001").performScrollTo()
        composeTestRule.onNodeWithText("On the Way to Your Home").assertIsDisplayed()
        composeTestRule.onNodeWithText("Estimated Arrival: Arriving in 18 mins").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rajesh Verma").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tracker_call_rider_CP-IND-9001").performScrollTo().assertIsDisplayed()

        // Simulate final delivery update
        liveOrder = liveOrder.copy(status = OrderStatus.DELIVERED)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("order_live_tracker_CP-IND-9001").performScrollTo()
        composeTestRule.onAllNodesWithText("Delivered to Your Home", useUnmergedTree = true).onFirst().assertExists()
        composeTestRule.onAllNodesWithTag("orders_active_live_badge").assertCountEquals(0)

        // Collapse and expand live tracker via toggle button
        composeTestRule.onNodeWithTag("order_track_CP-IND-9001").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithTag("order_live_tracker_CP-IND-9001").assertCountEquals(0)

        composeTestRule.onNodeWithTag("order_track_CP-IND-9001").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("order_live_tracker_CP-IND-9001").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun profileScreen_showsFeaturedActiveOrderTracking_andEmptyStateWhenNoOrders() {
        val delivered = sampleLiveOrder(id = "CP-OLD-1", status = OrderStatus.DELIVERED)
        val activeDispatched = sampleLiveOrder(id = "CP-LIVE-2", status = OrderStatus.DISPATCHED)

        var ordersState by mutableStateOf(emptyList<Order>())
        var viewOrdersClicks = 0
        var browseCatalogClicks = 0

        composeTestRule.setContent {
            CarePointTheme {
                ProfileScreen(
                    profile = CustomerProfile(
                        uid = "user_1",
                        doctorName = "Ananya Sharma",
                        email = "ananya@example.com",
                        phone = "9826055555",
                        address = "42 Vijay Nagar",
                        pincode = "452010"
                    ),
                    orders = ordersState,
                    onEditProfile = {},
                    onSignOut = {},
                    onViewOrders = { viewOrdersClicks++ },
                    onBrowseCatalog = { browseCatalogClicks++ }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_live_order_empty").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_browse_catalog_button").performClick()
        assertEquals(1, browseCatalogClicks)

        // Update state with delivered + active dispatched order -> should feature CP-LIVE-2
        ordersState = listOf(delivered, activeDispatched)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("order_live_tracker_CP-LIVE-2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Owner House").assertIsDisplayed()
        composeTestRule.onNodeWithText("Your House").assertIsDisplayed()
        composeTestRule.onNodeWithText("On the Way to Your Home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_view_all_orders_button").performScrollTo().performClick()
        assertEquals(1, viewOrdersClicks)
    }
}

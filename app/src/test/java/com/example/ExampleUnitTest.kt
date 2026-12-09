package com.example

import com.example.data.location.LocationAddressHelper
import com.example.model.AddressEntity
import com.example.model.BulkTier
import com.example.model.CartItem
import com.example.model.CategoryEntity
import com.example.model.CustomerProfile
import com.example.model.FirestoreOrderEntity
import com.example.model.Product
import com.example.model.ProductEntity
import com.example.model.UserProfileEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun product_bulkTierPricingAndCartSubtotalWork() {
        val product = Product(
            id = "p-1",
            name = "Test Cookie Box",
            categoryId = "cat-1",
            categoryName = "Artisan Cookies",
            unitPrice = 300.0,
            bulkTiers = listOf(
                BulkTier(1, 9, 300.0, 0),
                BulkTier(10, 49, 270.0, 10),
                BulkTier(50, null, 240.0, 20)
            ),
            inStock = true,
            stockCount = 100
        )

        assertEquals(300.0, product.getTierPriceForQuantity(1), 0.001)
        assertEquals(270.0, product.getTierPriceForQuantity(10), 0.001)
        assertEquals(240.0, product.getTierPriceForQuantity(50), 0.001)

        val cartItem = CartItem(
            product = product,
            quantity = 10,
            unitPriceApplied = product.getTierPriceForQuantity(10)
        )
        assertEquals(2700.0, cartItem.subtotal, 0.001)
    }

    @Test
    fun locationHelper_formatsCoordinatesDeterministically() {
        assertEquals("22.71957, 75.85773", LocationAddressHelper.formatCoordinates(22.719568, 75.857726))
    }

    @Test
    fun firestoreEntities_defaultConstructorsHaveCleanDefaults() {
        val user = UserProfileEntity()
        assertEquals("customer", user.role)
        assertEquals("", user.clinicName)
        assertEquals("", user.pincode)
        assertNull(user.latitude)
        assertNull(user.longitude)

        val customerProfile = CustomerProfile(uid = "test-uid")
        assertEquals("", customerProfile.clinicName)
        assertEquals("", customerProfile.doctorName)
        assertEquals("", customerProfile.email)
        assertEquals("", customerProfile.phone)
        assertEquals("", customerProfile.gstin)
        assertEquals("", customerProfile.address)
        assertEquals("", customerProfile.pincode)
        assertNull(customerProfile.latitude)
        assertNull(customerProfile.longitude)

        val product = ProductEntity()
        assertEquals(0.0, product.price, 0.001)
        assertTrue(product.isAvailable)

        val category = CategoryEntity()
        assertEquals("", category.categoryId)
        assertEquals("", category.name)
        assertTrue(category.isActive)

        val order = FirestoreOrderEntity()
        assertEquals("PENDING", order.orderStatus)
        assertNull(order.latitude)
        assertNull(order.longitude)

        val address = AddressEntity()
        assertEquals("Indore", address.city)
        assertEquals("", address.pincode)
        assertNull(address.latitude)
        assertNull(address.longitude)
    }
}

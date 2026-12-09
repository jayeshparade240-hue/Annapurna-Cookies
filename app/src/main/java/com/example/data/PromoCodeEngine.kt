package com.example.data

import com.example.model.CartItem
import com.example.model.PromoDeal
import java.util.Locale

sealed class PromoValidationResult {
    data class Valid(val deal: PromoDeal, val discountAmount: Double) : PromoValidationResult()
    data class Invalid(val message: String) : PromoValidationResult()
}

object PromoCodeEngine {

    fun extractPromosFromCart(items: List<CartItem>): List<PromoDeal> {
        val byCode = linkedMapOf<String, PromoDeal>()
        items.forEach { item ->
            item.product.offers.forEach { offer ->
                val code = offer.promoCode.trim()
                if (code.isNotBlank()) {
                    val (amt, pct) = resolveDiscountValues(
                        explicitAmount = offer.discountAmount,
                        explicitPercent = offer.discountPercent,
                        text = "${offer.title} ${offer.subtitle}"
                    )
                    byCode.putIfAbsent(
                        code.uppercase(Locale.US),
                        PromoDeal(
                            code = code,
                            title = offer.title.ifBlank { code },
                            subtitle = offer.subtitle,
                            minOrderAmount = offer.minOrderAmount,
                            discountAmount = amt,
                            discountPercent = pct
                        )
                    )
                }
            }
            item.product.coupons.forEach { coupon ->
                val code = coupon.code.trim()
                if (code.isNotBlank()) {
                    val (amt, pct) = resolveDiscountValues(
                        explicitAmount = coupon.discountAmount,
                        explicitPercent = coupon.discountPercent,
                        text = "${coupon.title} ${coupon.description}"
                    )
                    byCode.putIfAbsent(
                        code.uppercase(Locale.US),
                        PromoDeal(
                            code = code,
                            title = coupon.title.ifBlank { code },
                            subtitle = coupon.description,
                            minOrderAmount = coupon.minOrderAmount,
                            discountAmount = amt,
                            discountPercent = pct
                        )
                    )
                }
            }
        }
        return byCode.values.toList()
    }

    fun validateAndCompute(
        rawCode: String,
        items: List<CartItem>
    ): PromoValidationResult {
        val code = rawCode.trim()
        if (code.isBlank()) {
            return PromoValidationResult.Invalid("Enter a promo or coupon code.")
        }
        if (items.isEmpty()) {
            return PromoValidationResult.Invalid("Add items to your basket before applying a promo code.")
        }
        val promos = extractPromosFromCart(items)
        val deal = promos.find { it.code.equals(code, ignoreCase = true) }
            ?: return PromoValidationResult.Invalid(
                "Code \"$code\" is not valid for the items currently in your basket."
            )

        val subtotal = items.sumOf { it.subtotal }
        if (subtotal < deal.minOrderAmount) {
            return PromoValidationResult.Invalid(
                "Minimum order of ₹${deal.minOrderAmount.toInt()} required for ${deal.code}."
            )
        }

        val discount = calculateDiscount(subtotal, deal.code, promos)
        if (discount <= 0.0) {
            return PromoValidationResult.Invalid(
                "Promo code ${deal.code} has no discount configured by the seller."
            )
        }
        return PromoValidationResult.Valid(deal = deal, discountAmount = discount)
    }

    fun calculateDiscount(
        subtotal: Double,
        appliedCode: String?,
        promos: List<PromoDeal>
    ): Double {
        if (appliedCode.isNullOrBlank() || subtotal <= 0.0) return 0.0
        val deal = promos.find { it.code.equals(appliedCode, ignoreCase = true) } ?: return 0.0
        if (subtotal < deal.minOrderAmount) return 0.0
        val raw = when {
            deal.discountPercent > 0 -> subtotal * (deal.discountPercent / 100.0)
            deal.discountAmount > 0.0 -> deal.discountAmount
            else -> 0.0
        }
        return raw.coerceIn(0.0, subtotal)
    }

    fun resolveDiscountValues(
        explicitAmount: Double,
        explicitPercent: Int,
        text: String
    ): Pair<Double, Int> {
        if (explicitAmount > 0.0 || explicitPercent > 0) {
            return explicitAmount.coerceAtLeast(0.0) to explicitPercent.coerceIn(0, 100)
        }
        val pctMatch = Regex("""(\d{1,2})\s*%""").find(text)
        if (pctMatch != null) {
            val pct = pctMatch.groupValues[1].toIntOrNull()?.coerceIn(0, 100) ?: 0
            if (pct > 0) return 0.0 to pct
        }
        val amtMatch = Regex("""(?:₹|Rs\.?|INR)\s*(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE).find(text)
        if (amtMatch != null) {
            val amt = amtMatch.groupValues[1].toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            if (amt > 0.0) return amt to 0
        }
        return 0.0 to 0
    }
}

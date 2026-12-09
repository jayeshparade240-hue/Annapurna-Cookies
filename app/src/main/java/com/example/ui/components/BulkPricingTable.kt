package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BulkTier
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

@Composable
fun BulkPricingTable(
    tiers: List<BulkTier>,
    currentQuantity: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, SoftBeige, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Box & Party Pack Pricing",
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = DeepChocolate
            )
            Text(
                text = "Bundle Savings",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Caramel
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Cream, RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Order Quantity",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = WarmCocoa,
                modifier = Modifier.weight(1.2f)
            )
            Text(
                text = "Price per Box",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = WarmCocoa,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Savings",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = WarmCocoa,
                modifier = Modifier.weight(0.8f)
            )
        }

        tiers.forEach { tier ->
            val isCurrentTier = if (tier.maxQty != null) {
                currentQuantity in tier.minQty..tier.maxQty
            } else {
                currentQuantity >= tier.minQty
            }

            val rowBg = if (isCurrentTier) ButterYellow.copy(alpha = 0.55f) else Color.Transparent
            val textColor = DeepChocolate

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(rowBg, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val qtyLabel = if (tier.maxQty != null) "${tier.minQty} - ${tier.maxQty} boxes" else "${tier.minQty}+ boxes (Party)"
                Text(
                    text = qtyLabel,
                    fontSize = 12.sp,
                    fontWeight = if (isCurrentTier) FontWeight.Bold else FontWeight.Normal,
                    color = textColor,
                    modifier = Modifier.weight(1.2f)
                )
                Text(
                    text = "₹${tier.unitPrice.toInt()}",
                    fontSize = 12.sp,
                    fontWeight = if (isCurrentTier) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    modifier = Modifier.weight(1f)
                )
                val savingsLabel = if (tier.discountPercent > 0) "${tier.discountPercent}% OFF" else "Standard"
                Text(
                    text = savingsLabel,
                    fontSize = 11.sp,
                    fontWeight = if (tier.discountPercent > 0) FontWeight.Bold else FontWeight.Normal,
                    color = if (tier.discountPercent > 0) Caramel else WarmCocoa.copy(alpha = 0.7f),
                    modifier = Modifier.weight(0.8f)
                )
            }
        }
    }
}

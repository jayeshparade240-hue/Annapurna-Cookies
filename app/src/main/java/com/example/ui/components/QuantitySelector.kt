package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

@Composable
fun QuantitySelector(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minQuantity: Int = 1,
    maxQuantity: Int? = null
) {
    val canDecrement = quantity > minQuantity || (minQuantity == 0 && quantity > 0)
    val canIncrement = maxQuantity == null || quantity < maxQuantity
    val decInteraction = remember { MutableInteractionSource() }
    val incInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.dp, SoftBeige, RoundedCornerShape(14.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .pressScale(decInteraction, targetScale = 0.92f)
                .size(48.dp)
                .clickable(
                    interactionSource = decInteraction,
                    indication = ripple(bounded = true),
                    enabled = canDecrement
                ) {
                    if (quantity > minQuantity) {
                        onQuantityChange(quantity - 1)
                    } else if (minQuantity == 0 && quantity > 0) {
                        onQuantityChange(0)
                    }
                }
                .testTag("quantity_decrement_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Decrease Quantity",
                tint = if (canDecrement) DeepChocolate else WarmCocoa.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp)
            )
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(24.dp)
                .background(SoftBeige)
        )

        Box(
            modifier = Modifier
                .width(46.dp)
                .height(48.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = quantity,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "qty_number"
            ) { qty ->
                Text(
                    text = qty.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DeepChocolate
                )
            }
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(24.dp)
                .background(SoftBeige)
        )

        Box(
            modifier = Modifier
                .pressScale(incInteraction, targetScale = 0.92f)
                .size(48.dp)
                .clickable(
                    interactionSource = incInteraction,
                    indication = ripple(bounded = true),
                    enabled = canIncrement
                ) {
                    if (canIncrement) {
                        onQuantityChange(quantity + 1)
                    }
                }
                .testTag("quantity_increment_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase Quantity",
                tint = if (canIncrement) DeepChocolate else WarmCocoa.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

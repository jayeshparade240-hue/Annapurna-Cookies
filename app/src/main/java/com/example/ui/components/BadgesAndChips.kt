package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.CarePointSuccess
import com.example.ui.theme.CarePointSuccessContainer
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

@Composable
fun StockBadge(
    inStock: Boolean,
    stockCount: Int,
    modifier: Modifier = Modifier
) {
    val bgColor = if (inStock) CarePointSuccessContainer else Color(0xFFFEECEB)
    val borderColor = if (inStock) CarePointSuccess.copy(alpha = 0.25f) else Color(0xFFB42318).copy(alpha = 0.25f)
    val dotColor = if (inStock) CarePointSuccess else Color(0xFFB42318)
    val textColor = if (inStock) Color(0xFF165B36) else Color(0xFF991B1B)
    val text = if (inStock) "Fresh Batch ($stockCount left)" else "Sold Out Today"

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(9999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SterileBadge(
    isSterile: Boolean,
    sterilizationMethod: String,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSterile) ButterYellow.copy(alpha = 0.65f) else Color(0xFFF6EADF)
    val textColor = DeepChocolate
    val label = if (isSterile) {
        if (sterilizationMethod.isNotBlank()) "Eggless • $sterilizationMethod" else "100% Eggless"
    } else {
        "Classic Butter Bake"
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(bgColor)
            .border(1.dp, SoftBeige, RoundedCornerShape(9999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun PrescriptionBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(ButterYellow.copy(alpha = 0.7f))
            .border(1.dp, Caramel.copy(alpha = 0.65f), RoundedCornerShape(9999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = "Custom Gift / Note Required",
            color = DeepChocolate,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageUrl: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) DeepChocolate else Color.White,
        animationSpec = tween(180),
        label = "chip_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Cream else WarmCocoa,
        animationSpec = tween(180),
        label = "chip_fg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) DeepChocolate else SoftBeige,
        animationSpec = tween(180),
        label = "chip_border"
    )

    Row(
        modifier = modifier
            .pressScale(interactionSource, targetScale = 0.96f)
            .minimumInteractiveComponentSize()
            .height(42.dp)
            .clip(RoundedCornerShape(9999.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(9999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .padding(
                start = if (imageUrl.isNotBlank()) 8.dp else 16.dp,
                end = 16.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (imageUrl.isNotBlank()) {
            CarePointAsyncImage(
                imageUrl = imageUrl,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Cream)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

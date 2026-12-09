package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.CarePointError
import com.example.ui.theme.CarePointSuccess
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class TrackingMilestone(
    val title: String,
    val subtitle: String,
    val stageIndex: Int
)

object OrderTrackingHelper {
    val milestones: List<TrackingMilestone> = listOf(
        TrackingMilestone(
            title = "Order Placed",
            subtitle = "Received by Annapurna Cookies bakehouse",
            stageIndex = 0
        ),
        TrackingMilestone(
            title = "Order Confirmed",
            subtitle = "Oven schedule & artisan pack assigned",
            stageIndex = 0
        ),
        TrackingMilestone(
            title = "Preparing",
            subtitle = "Warm cookies freshly baked, cooled & sealed",
            stageIndex = 1
        ),
        TrackingMilestone(
            title = "Out for Delivery",
            subtitle = "Courier is en route from Owner House to Your House",
            stageIndex = 2
        ),
        TrackingMilestone(
            title = "Delivered",
            subtitle = "Cookie box delivered safely to your doorstep",
            stageIndex = 3
        )
    )

    fun stageIndex(status: OrderStatus): Int = when (status) {
        OrderStatus.PENDING -> 0
        OrderStatus.PROCESSING -> 1
        OrderStatus.DISPATCHED -> 2
        OrderStatus.DELIVERED -> 3
        OrderStatus.CANCELLED -> -1
    }

    fun progressFraction(status: OrderStatus): Float = when (status) {
        OrderStatus.PENDING -> 0.14f
        OrderStatus.PROCESSING -> 0.44f
        OrderStatus.DISPATCHED -> 0.76f
        OrderStatus.DELIVERED -> 1.0f
        OrderStatus.CANCELLED -> 0f
    }

    fun headlineFor(status: OrderStatus): String = when (status) {
        OrderStatus.PENDING -> "Waiting at Owner Bakery"
        OrderStatus.PROCESSING -> "Packing at Owner Bakery"
        OrderStatus.DISPATCHED -> "On the Way to Your Home"
        OrderStatus.DELIVERED -> "Delivered to Your Home"
        OrderStatus.CANCELLED -> "Order Cancelled"
    }

    fun distanceKm(
        lat1: Double?,
        lon1: Double?,
        lat2: Double?,
        lon2: Double?
    ): Double? {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) return null
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun formatUpdatedTimestamp(millis: Long): String {
        if (millis <= 0L) return ""
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return sdf.format(Date(millis))
    }
}

@Composable
fun OrderLiveTrackingCard(
    order: Order,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val context = LocalContext.current
    val stage = OrderTrackingHelper.stageIndex(order.status)
    val isActive = order.status != OrderStatus.DELIVERED && order.status != OrderStatus.CANCELLED
    val isCancelled = order.status == OrderStatus.CANCELLED

    val animatedProgress by animateFloatAsState(
        targetValue = OrderTrackingHelper.progressFraction(order.status),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "tracking_progress"
    )

    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val ownerOrigin = order.originLabel.ifBlank { "Owner Bakery" }
    val userDestinationTitle = order.clinicName.ifBlank { order.doctorName }.ifBlank { "Your Home" }
    val userDestinationSub = remember(order.address, order.pincode) {
        buildString {
            append(order.address.take(36))
            if (order.address.length > 36) append("…")
            if (order.pincode.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append(order.pincode)
            }
        }.ifBlank { "Indore" }
    }

    val liveDistanceKm = remember(
        order.riderLatitude,
        order.riderLongitude,
        order.latitude,
        order.longitude
    ) {
        OrderTrackingHelper.distanceKm(
            order.riderLatitude,
            order.riderLongitude,
            order.latitude,
            order.longitude
        )
    }

    val updatedText = remember(order.statusUpdatedAtMillis) {
        OrderTrackingHelper.formatUpdatedTimestamp(order.statusUpdatedAtMillis)
    }

    val headerGradient = remember(order.status) {
        when (order.status) {
            OrderStatus.DELIVERED -> Brush.horizontalGradient(listOf(Color(0xFFECFDF5), Color(0xFFF0FDF4)))
            OrderStatus.CANCELLED -> Brush.horizontalGradient(listOf(Color(0xFFFEF2F2), Color(0xFFFFF1F2)))
            else -> Brush.horizontalGradient(listOf(ButterYellow.copy(alpha = 0.55f), Cream))
        }
    }

    val accentColor = when (order.status) {
        OrderStatus.DELIVERED -> CarePointSuccess
        OrderStatus.CANCELLED -> CarePointError
        OrderStatus.DISPATCHED -> Caramel
        else -> DeepChocolate
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("order_live_tracker_${order.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Live Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerGradient)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .graphicsLayer {
                                    alpha = if (isActive) pulseAlpha else 1f
                                }
                                .background(accentColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isActive) "LIVE ORDER TRACKING" else order.status.label.uppercase(Locale.getDefault()),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            letterSpacing = 0.6.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = OrderTrackingHelper.headlineFor(order.status),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate
                    )
                    if (updatedText.isNotBlank()) {
                        Text(
                            text = "Updated $updatedText",
                            fontSize = 11.sp,
                            color = WarmCocoa
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, accentColor.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (order.status) {
                            OrderStatus.DELIVERED -> Icons.Default.CheckCircle
                            OrderStatus.CANCELLED -> Icons.Default.Cancel
                            OrderStatus.DISPATCHED -> Icons.Default.LocalShipping
                            else -> Icons.Default.Inventory2
                        },
                        contentDescription = order.status.label,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                // Visual Owner House -> Your House Transit Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Cream)
                        .border(1.dp, SoftBeige, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(68.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (!isCancelled) ButterYellow.copy(alpha = 0.65f) else Color(0xFFFEE2E2)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Storefront,
                                        contentDescription = "Owner Bakery",
                                        tint = if (!isCancelled) DeepChocolate else CarePointError,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Owner House",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = ownerOrigin,
                                    fontSize = 9.sp,
                                    color = WarmCocoa,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp)
                                ) {
                                    val y = size.height / 2f
                                    val startX = 6.dp.toPx()
                                    val endX = size.width - 6.dp.toPx()
                                    val span = (endX - startX).coerceAtLeast(1f)
                                    val activeX = startX + span * animatedProgress.coerceIn(0f, 1f)

                                    drawLine(
                                        color = SoftBeige,
                                        start = Offset(startX, y),
                                        end = Offset(endX, y),
                                        strokeWidth = 3.5.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                    )

                                    if (!isCancelled && animatedProgress > 0f) {
                                        drawLine(
                                            color = accentColor,
                                            start = Offset(startX, y),
                                            end = Offset(activeX, y),
                                            strokeWidth = 4.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }

                                    val nodeFractions = listOf(0f, 0.36f, 0.72f, 1f)
                                    nodeFractions.forEachIndexed { idx, frac ->
                                        val cx = startX + span * frac
                                        val reached = !isCancelled && stage >= idx
                                        drawCircle(
                                            color = Color.White,
                                            radius = 5.5.dp.toPx(),
                                            center = Offset(cx, y)
                                        )
                                        drawCircle(
                                            color = if (reached) accentColor else SoftBeige,
                                            radius = 3.8.dp.toPx(),
                                            center = Offset(cx, y)
                                        )
                                    }

                                    if (isActive) {
                                        drawCircle(
                                            color = accentColor.copy(alpha = 0.22f),
                                            radius = 11.dp.toPx(),
                                            center = Offset(activeX, y)
                                        )
                                        drawCircle(
                                            color = accentColor,
                                            radius = 6.dp.toPx(),
                                            center = Offset(activeX, y)
                                        )
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(68.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (order.status == OrderStatus.DELIVERED) Color(0xFFDCFCE7)
                                            else ButterYellow.copy(alpha = 0.65f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = "Your House",
                                        tint = if (order.status == OrderStatus.DELIVERED) CarePointSuccess else DeepChocolate,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Your House",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = userDestinationTitle,
                                    fontSize = 9.sp,
                                    color = WarmCocoa,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Delivering to: $userDestinationSub",
                            fontSize = 11.5.sp,
                            color = WarmCocoa,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val hasOwnerUpdates = order.estimatedArrival.isNotBlank() ||
                    order.trackingNote.isNotBlank() ||
                    liveDistanceKm != null ||
                    order.deliveryPartnerName.isNotBlank() ||
                    order.deliveryPartnerPhone.isNotBlank()

                if (hasOwnerUpdates) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF0FDF4))
                            .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (order.estimatedArrival.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = CarePointSuccess,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Estimated Arrival: ${order.estimatedArrival}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF166534)
                                )
                            }
                        }

                        if (liveDistanceKm != null && isActive) {
                            val formattedDist = if (liveDistanceKm < 1.0) {
                                "${(liveDistanceKm * 1000).roundToInt()} m away from your house"
                            } else {
                                String.format(Locale.getDefault(), "%.1f km from your house", liveDistanceKm)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.NearMe,
                                    contentDescription = null,
                                    tint = DeepChocolate,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = formattedDist,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepChocolate
                                )
                            }
                        }

                        if (order.trackingNote.isNotBlank()) {
                            Text(
                                text = "Update: ${order.trackingNote}",
                                fontSize = 12.sp,
                                color = DeepChocolate,
                                lineHeight = 17.sp
                            )
                        }

                        if (order.deliveryPartnerName.isNotBlank() || order.deliveryPartnerPhone.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Delivery Partner",
                                        fontSize = 10.sp,
                                        color = WarmCocoa
                                    )
                                    Text(
                                        text = order.deliveryPartnerName.ifBlank { "Delivery Contact" },
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepChocolate
                                    )
                                }
                                if (order.deliveryPartnerPhone.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            val dialIntent = Intent(
                                                Intent.ACTION_DIAL,
                                                Uri.parse("tel:${order.deliveryPartnerPhone}")
                                            )
                                            runCatching { context.startActivity(dialIntent) }
                                        },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("tracker_call_rider_${order.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, CarePointSuccess),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CarePointSuccess)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = "Call delivery partner",
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Call Rider", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                // 5-Step Vertical Order Progress Timeline
                if (!compact && !isCancelled) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = SoftBeige)
                    Spacer(modifier = Modifier.height(14.dp))

                    OrderTrackingHelper.milestones.forEachIndexed { idx, milestone ->
                        val isCompleted = when (idx) {
                            0 -> stage >= 0
                            1 -> stage >= 1 || order.status == OrderStatus.DELIVERED
                            2 -> stage >= 2 || order.status == OrderStatus.DELIVERED
                            3 -> stage >= 3 || order.status == OrderStatus.DELIVERED
                            4 -> order.status == OrderStatus.DELIVERED
                            else -> false
                        }
                        val isCurrent = when (idx) {
                            0 -> false
                            1 -> order.status == OrderStatus.PENDING
                            2 -> order.status == OrderStatus.PROCESSING
                            3 -> order.status == OrderStatus.DISPATCHED
                            4 -> false
                            else -> false
                        }
                        val timestampText = when (idx) {
                            0 -> order.date
                            2 -> if (order.status == OrderStatus.PROCESSING && updatedText.isNotBlank()) updatedText else ""
                            3 -> if (order.status == OrderStatus.DISPATCHED && updatedText.isNotBlank()) updatedText else ""
                            4 -> if (order.status == OrderStatus.DELIVERED && updatedText.isNotBlank()) updatedText else ""
                            else -> ""
                        }

                        val dotBg = when {
                            isCompleted -> CarePointSuccess
                            isCurrent -> Caramel
                            else -> SoftBeige
                        }
                        val lineColor = if (isCompleted) CarePointSuccess else SoftBeige

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(26.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(dotBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (isCurrent) Color.White else WarmCocoa.copy(alpha = 0.45f))
                                        )
                                    }
                                }
                                if (idx < OrderTrackingHelper.milestones.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .height(28.dp)
                                            .background(lineColor)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = if (idx < OrderTrackingHelper.milestones.lastIndex) 8.dp else 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = milestone.title,
                                        fontSize = 13.sp,
                                        fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            isCurrent -> Caramel
                                            isCompleted -> DeepChocolate
                                            else -> WarmCocoa.copy(alpha = 0.65f)
                                        }
                                    )
                                    if (timestampText.isNotBlank()) {
                                        Text(
                                            text = timestampText,
                                            fontSize = 10.5.sp,
                                            color = WarmCocoa.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Text(
                                    text = milestone.subtitle,
                                    fontSize = 11.5.sp,
                                    color = if (isCurrent || isCompleted) WarmCocoa else WarmCocoa.copy(alpha = 0.65f)
                                )
                            }
                        }
                    }
                } else if (isCancelled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "This order was cancelled before final delivery.",
                        fontSize = 12.sp,
                        color = CarePointError,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

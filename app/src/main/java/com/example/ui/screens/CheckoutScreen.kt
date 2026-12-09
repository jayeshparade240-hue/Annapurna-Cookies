package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.location.LocationAddressHelper
import com.example.model.AddressEntity
import com.example.model.CartItem
import com.example.ui.components.pressScale
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.CarePointError
import com.example.ui.theme.CarePointSuccess
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

@Composable
internal fun CheckoutStepperHeader(
    activeStep: Int,
    modifier: Modifier = Modifier
) {
    val steps = listOf(
        1 to "Delivery Address",
        2 to "Order Summary",
        3 to "Payment"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, SoftBeige, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEach { (stepNumber, title) ->
            val isActive = activeStep == stepNumber
            val isCompleted = activeStep > stepNumber
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCompleted -> CarePointSuccess
                                isActive -> DeepChocolate
                                else -> SoftBeige
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isCompleted) "✓" else stepNumber.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive || isCompleted) Color.White else WarmCocoa
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    color = if (isActive || isCompleted) DeepChocolate else WarmCocoa.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckoutScreen(
    clinicName: String,
    onClinicNameChange: (String) -> Unit,
    doctorName: String,
    onDoctorNameChange: (String) -> Unit,
    address: String,
    onAddressChange: (String) -> Unit,
    pincode: String,
    onPincodeChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    gstin: String,
    onGstinChange: (String) -> Unit,
    latitude: Double?,
    longitude: Double?,
    isFetchingLocation: Boolean,
    locationError: String?,
    onFetchLiveLocation: () -> Unit,
    onClearCoordinates: () -> Unit,
    errorMessage: String?,
    itemCount: Int,
    totalAmount: Double,
    onProceedToPayment: () -> Unit,
    modifier: Modifier = Modifier,
    savedAddresses: List<AddressEntity> = emptyList(),
    onSelectAddress: ((AddressEntity) -> Unit)? = null,
    onSaveAddressClick: (() -> Unit)? = null,
    requiresPrescriptionRef: Boolean = false,
    prescriptionRef: String = "",
    onPrescriptionRefChange: ((String) -> Unit)? = null,
    cartItems: List<CartItem> = emptyList()
) {
    val context = LocalContext.current
    var permissionDeniedMsg by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            permissionDeniedMsg = null
            onFetchLiveLocation()
        } else {
            permissionDeniedMsg = "Location permission denied. Please grant location access in settings or enter your address manually."
        }
    }

    val requestLiveLocation = {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            permissionDeniedMsg = null
            onFetchLiveLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = DeepChocolate,
        unfocusedBorderColor = SoftBeige,
        focusedContainerColor = Cream.copy(alpha = 0.35f),
        unfocusedContainerColor = Cream.copy(alpha = 0.35f)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            CheckoutStepperHeader(activeStep = 1)

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Step 1: Delivery Address",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = DeepChocolate
            )
            Text(
                text = "Where should we deliver your warm batch of cookies?",
                fontSize = 13.sp,
                color = WarmCocoa,
                modifier = Modifier.padding(top = 3.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Compact Basket Preview Pill
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ButterYellow.copy(alpha = 0.35f)),
                border = BorderStroke(1.dp, ButterYellow)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Cookie Basket",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WarmCocoa
                            )
                            Text(
                                text = "$itemCount Cookie ${if (itemCount == 1) "Box" else "Boxes"}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                        }
                        Text(
                            text = "₹${totalAmount.toInt()}",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                    }
                    if (cartItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = cartItems.joinToString(", ") { "${it.product.name} × ${it.quantity}" },
                            fontSize = 11.5.sp,
                            color = WarmCocoa,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Address Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBeige),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Recipient & Location",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate
                    )

                    if (savedAddresses.isNotEmpty() && onSelectAddress != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Saved Addresses",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WarmCocoa
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            savedAddresses.forEach { saved ->
                                val isSelected = saved.address.equals(address, ignoreCase = true) &&
                                    saved.pincode == pincode
                                val chipLabel = buildString {
                                    if (saved.fullName.isNotBlank()) append("${saved.fullName} • ")
                                    append(saved.address.take(24))
                                    if (saved.address.length > 24) append("…")
                                    if (saved.pincode.isNotBlank()) append(" (${saved.pincode})")
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectAddress(saved) },
                                    label = { Text(chipLabel, fontSize = 11.5.sp) },
                                    modifier = Modifier.testTag("saved_address_chip_${saved.addressId}"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepChocolate,
                                        selectedLabelColor = Cream,
                                        containerColor = Cream,
                                        labelColor = DeepChocolate
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = doctorName,
                        onValueChange = onDoctorNameChange,
                        label = { Text("Recipient Full Name *") },
                        placeholder = { Text("Enter full name") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Caramel)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_doctor_name"),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = clinicName,
                        onValueChange = onClinicNameChange,
                        label = { Text("Cafe / Office Name (Optional)") },
                        placeholder = { Text("Optional for home delivery") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Business, contentDescription = null, tint = Caramel)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_clinic_name"),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = { requestLiveLocation() },
                        enabled = !isFetchingLocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("checkout_fetch_live_location_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Caramel),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Cream,
                            contentColor = DeepChocolate
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        if (isFetchingLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = DeepChocolate,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Fetching exact GPS location...",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Fetch live GPS location",
                                tint = Caramel,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Use Live GPS Location",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    val activeLocationError = permissionDeniedMsg ?: locationError
                    if (activeLocationError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeLocationError,
                            color = CarePointError,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (latitude != null && longitude != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFECFDF5))
                                .border(1.dp, Color(0xFFA7F3D0), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GpsFixed,
                                    contentDescription = "GPS coordinates locked",
                                    tint = CarePointSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Exact GPS Coordinates Locked",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF065F46)
                                    )
                                    Text(
                                        text = LocationAddressHelper.formatCoordinates(latitude, longitude),
                                        fontSize = 11.sp,
                                        color = Color(0xFF047857)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onClearCoordinates,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear GPS coordinates",
                                    tint = Color(0xFF065F46),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = address,
                        onValueChange = onAddressChange,
                        label = { Text("House / Flat No., Street, Landmark *") },
                        placeholder = { Text("Enter street address and locality in Indore") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.PinDrop, contentDescription = null, tint = Caramel)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_address"),
                        shape = RoundedCornerShape(14.dp),
                        maxLines = 3,
                        colors = fieldColors
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = pincode,
                            onValueChange = { input ->
                                onPincodeChange(input.filter { it.isDigit() }.take(6))
                            },
                            label = { Text("Pincode *") },
                            placeholder = { Text("6 digits") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checkout_pincode"),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            )
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { input ->
                                onPhoneChange(input.filter { it.isDigit() || it == '+' || it == ' ' }.take(15))
                            },
                            label = { Text("Contact Phone *") },
                            placeholder = { Text("10-digit mobile") },
                            modifier = Modifier
                                .weight(1.35f)
                                .testTag("checkout_phone"),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = SoftBeige)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "GST Invoice Details (Optional)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepChocolate
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = gstin,
                        onValueChange = { input ->
                            onGstinChange(input.uppercase().filter { it.isLetterOrDigit() }.take(15))
                        },
                        label = { Text("GSTIN (Optional • 15 Digits)") },
                        placeholder = { Text("Optional for business/gift orders") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Receipt, contentDescription = null, tint = Caramel)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_gstin"),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = if (requiresPrescriptionRef) ImeAction.Next else ImeAction.Done
                        )
                    )

                    if (onSaveAddressClick != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = onSaveAddressClick,
                            modifier = Modifier.testTag("checkout_save_address_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkAdd,
                                contentDescription = null,
                                tint = Caramel,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Save to Address Book",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepChocolate
                            )
                        }
                    }

                    if (requiresPrescriptionRef && onPrescriptionRefChange != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = SoftBeige)
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ButterYellow.copy(alpha = 0.35f))
                                .border(1.dp, Caramel.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .padding(14.dp)
                                .testTag("checkout_rx_card")
                        ) {
                            Text(
                                text = "Gift / Customization Note Required *",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                            Text(
                                text = "Your basket includes custom-baked or gift-message boxes. Enter a Gift Note or Order Ref.",
                                fontSize = 11.5.sp,
                                color = WarmCocoa,
                                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                            )
                            OutlinedTextField(
                                value = prescriptionRef,
                                onValueChange = onPrescriptionRefChange,
                                label = { Text("Note Ref / Gift Message *") },
                                placeholder = { Text("Enter gift note or order reference") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.CardGiftcard,
                                        contentDescription = null,
                                        tint = Caramel
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_rx_input"),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = DeepChocolate,
                                    unfocusedBorderColor = Caramel,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Done
                                )
                            )
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = errorMessage,
                            color = CarePointError,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Sticky Bottom CTA Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = Color.White,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, SoftBeige)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Final Amount", fontSize = 11.5.sp, color = WarmCocoa)
                    Text(
                        text = "₹${totalAmount.toInt()}",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate
                    )
                }

                val continueInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onProceedToPayment,
                    interactionSource = continueInteraction,
                    modifier = Modifier
                        .height(52.dp)
                        .pressScale(continueInteraction, 0.96f)
                        .testTag("checkout_continue_payment_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepChocolate,
                        contentColor = Cream
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Continue to Summary",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

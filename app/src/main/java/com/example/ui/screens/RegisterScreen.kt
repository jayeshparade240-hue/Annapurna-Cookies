package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.location.FetchedLocationAddress
import com.example.data.location.LocationAddressHelper
import com.example.model.CustomerProfile
import com.example.ui.components.AnnapurnaBrandMark
import com.example.ui.theme.Caramel
import com.example.ui.theme.CarePointError
import com.example.ui.theme.CarePointSuccess
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

@Composable
fun RegisterScreen(
    existingProfile: CustomerProfile,
    onFetchLiveLocation: (onResult: (FetchedLocationAddress) -> Unit, onError: (String) -> Unit) -> Unit,
    onSaveFacilityProfile: (profile: CustomerProfile, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var clinicName by remember(existingProfile) { mutableStateOf(existingProfile.clinicName) }
    var doctorName by remember(existingProfile) { mutableStateOf(existingProfile.doctorName) }
    var email by remember(existingProfile) { mutableStateOf(existingProfile.email) }
    var phone by remember(existingProfile) { mutableStateOf(existingProfile.phone) }
    var gstin by remember(existingProfile) { mutableStateOf(existingProfile.gstin) }
    var address by remember(existingProfile) { mutableStateOf(existingProfile.address) }
    var pincode by remember(existingProfile) { mutableStateOf(existingProfile.pincode) }
    var latitude by remember(existingProfile) { mutableStateOf(existingProfile.latitude) }
    var longitude by remember(existingProfile) { mutableStateOf(existingProfile.longitude) }

    var isFetchingLocation by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val triggerFetchLocation = {
        isFetchingLocation = true
        locationError = null
        onFetchLiveLocation(
            { fetched ->
                isFetchingLocation = false
                address = fetched.addressLine
                if (fetched.pincode.isNotBlank()) {
                    pincode = fetched.pincode
                }
                latitude = fetched.latitude
                longitude = fetched.longitude
                errorMessage = null
            },
            { err ->
                isFetchingLocation = false
                locationError = err
            }
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            triggerFetchLocation()
        } else {
            locationError = "Location permission denied. Please enter your delivery address manually."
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
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(22.dp))

        AnnapurnaBrandMark(size = 64.dp, cornerRadius = 18.dp)

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Delivery Profile",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = DeepChocolate
        )

        Text(
            text = "Save your name, delivery destination, and optional GSTIN for faster Annapurna Cookies checkout.",
            fontSize = 12.5.sp,
            color = WarmCocoa,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .border(1.dp, SoftBeige, RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            OutlinedTextField(
                value = doctorName,
                onValueChange = { doctorName = it; errorMessage = null },
                label = { Text("Full Name *") },
                placeholder = { Text("Enter your full name") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Caramel)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_doctor_name"),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = clinicName,
                onValueChange = { clinicName = it; errorMessage = null },
                label = { Text("Cafe / Company Name (Optional)") },
                placeholder = { Text("Optional for home orders") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Business, contentDescription = null, tint = Caramel)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_clinic_name"),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMessage = null },
                label = { Text("Contact Email") },
                placeholder = { Text("Enter email address") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = Caramel)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_email"),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    phone = input.filter { it.isDigit() || it == '+' || it == ' ' }.take(15)
                    errorMessage = null
                },
                label = { Text("Contact Phone *") },
                placeholder = { Text("10-digit mobile number") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = Caramel)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_phone"),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = gstin,
                onValueChange = { input ->
                    gstin = input.uppercase().filter { it.isLetterOrDigit() }.take(15)
                },
                label = { Text("GSTIN (Optional)") },
                placeholder = { Text("15-character GSTIN") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Receipt, contentDescription = null, tint = Caramel)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_gstin"),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = {
                    val hasFine = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        triggerFetchLocation()
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                enabled = !isFetchingLocation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("register_fetch_live_location_button"),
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
                    Text("Fetching exact GPS location...", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                } else {
                    Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, tint = Caramel, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Use Live GPS Location", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (locationError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = locationError!!,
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
                        Text(
                            text = "GPS: ${LocationAddressHelper.formatCoordinates(latitude!!, longitude!!)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF065F46)
                        )
                    }
                    IconButton(
                        onClick = {
                            latitude = null
                            longitude = null
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear GPS coordinates",
                            tint = Color(0xFF065F46),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = address,
                onValueChange = { address = it; errorMessage = null },
                label = { Text("Delivery Address in Indore *") },
                placeholder = { Text("Building, street, locality") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.PinDrop, contentDescription = null, tint = Caramel)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_address"),
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = pincode,
                onValueChange = { input ->
                    pincode = input.filter { it.isDigit() }.take(6)
                    errorMessage = null
                },
                label = { Text("Indore Pincode *") },
                placeholder = { Text("6-digit pincode") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_pincode"),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                singleLine = true
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage!!,
                    color = CarePointError,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    if (doctorName.isBlank() || phone.isBlank() || address.isBlank()) {
                        errorMessage = "Please fill in all required profile details"
                        return@Button
                    }
                    if (pincode.trim().length < 6) {
                        errorMessage = "Please enter a valid 6-digit Indore pincode"
                        return@Button
                    }
                    if (phone.filter { it.isDigit() }.length < 10) {
                        errorMessage = "Please enter a valid 10-digit contact number"
                        return@Button
                    }

                    isLoading = true
                    errorMessage = null

                    val profile = existingProfile.copy(
                        clinicName = clinicName.trim(),
                        doctorName = doctorName.trim(),
                        email = email.trim(),
                        phone = phone.trim(),
                        gstin = gstin.trim(),
                        address = address.trim(),
                        city = "Indore",
                        pincode = pincode.trim(),
                        role = "customer",
                        latitude = latitude,
                        longitude = longitude
                    )

                    onSaveFacilityProfile(
                        profile,
                        { isLoading = false },
                        { err ->
                            isLoading = false
                            errorMessage = err
                        }
                    )
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("register_submit_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepChocolate,
                    contentColor = Cream
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Cream, strokeWidth = 2.dp)
                } else {
                    Text("Save Profile", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("register_cancel_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SoftBeige),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepChocolate)
            ) {
                Text("Cancel", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

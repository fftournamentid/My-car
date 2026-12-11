package com.example.ui.screens.driver

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RedPrimaryButton
import com.example.ui.components.RedRouteBrandMark
import com.example.ui.components.RedRouteTopBar
import com.example.ui.theme.BorderGray
import com.example.ui.theme.LightBlushBackground
import com.example.ui.theme.MainText
import com.example.ui.theme.PrimaryRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryRed
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftRoseSurface
import com.example.ui.viewmodel.AuthUiState

@Composable
fun DriverLoginScreen(
    authState: AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegisterDriver: () -> Unit,
    onForgotPassword: () -> Unit,
    onBack: () -> Unit,
    onClearMessages: () -> Unit
) {
    var email by remember { mutableStateOf("driver@demo.com") }
    var password by remember { mutableStateOf("123456") }
    var showPassword by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { onClearMessages() }

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Driver Partner Sign In", onBack = onBack) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                RedRouteBrandMark(size = 52.dp)
                Spacer(modifier = Modifier.height(12.dp))
                DemoPillBadge("DRIVER PARTNER PORTAL • DEMO")
                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, BorderGray),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalTaxi, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Drive with RedRoute",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MainText
                            )
                        }
                        Text(
                            text = "Manage incoming bookings, subscriptions, vehicle verification, and daily earnings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )

                        if (authState.errorMessage != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = SoftRoseSurface,
                                border = BorderStroke(1.dp, PrimaryRed.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = authState.errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryRed,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; emailError = null },
                            label = { Text("Driver Email ID") },
                            placeholder = { Text("driver@demo.com") },
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = PrimaryRed) },
                            isError = emailError != null,
                            supportingText = emailError?.let { { Text(it) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryRed,
                                focusedLabelColor = PrimaryRed
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("driver_login_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; passwordError = null },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = PrimaryRed) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showPassword = !showPassword },
                                    modifier = Modifier.testTag("driver_toggle_password")
                                ) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showPassword) "Hide password" else "Show password",
                                        tint = SecondaryText
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            isError = passwordError != null,
                            supportingText = passwordError?.let { { Text(it) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryRed,
                                focusedLabelColor = PrimaryRed
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("driver_login_password_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    email = "driver@demo.com"
                                    password = "123456"
                                    emailError = null
                                    passwordError = null
                                },
                                modifier = Modifier.testTag("driver_fill_demo_creds")
                            ) {
                                Text("Fill Demo Driver", color = SecondaryText)
                            }
                            TextButton(onClick = onForgotPassword) {
                                Text("Forgot Password?", color = PrimaryRed, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (authState.isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = PrimaryRed, modifier = Modifier.size(28.dp))
                            }
                        } else {
                            RedPrimaryButton(
                                text = "Sign In as Driver",
                                onClick = {
                                    val validEmail = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                                    val validPassword = password.length >= 6
                                    if (!validEmail) emailError = "Enter a valid email address"
                                    if (!validPassword) passwordError = "Password must be at least 6 characters"
                                    if (validEmail && validPassword) {
                                        onLogin(email.trim(), password)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "driver_login_submit_button"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Want to partner with RedRoute?", style = MaterialTheme.typography.bodyMedium, color = SecondaryText)
                    TextButton(
                        onClick = onRegisterDriver,
                        modifier = Modifier.testTag("go_to_driver_register_button")
                    ) {
                        Text("Register as Driver", color = PrimaryRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DriverRegisterScreen(
    authState: AuthUiState,
    onRegister: (
        fullName: String,
        email: String,
        password: String,
        phone: String,
        address: String,
        profilePhotoTag: String
    ) -> Unit,
    onBack: () -> Unit,
    onClearMessages: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+91 98204 ") }
    var address by remember { mutableStateOf("") }
    var selectedPhotoTag by remember { mutableStateOf("driver_portrait") }
    var showPassword by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val photoOptions = listOf(
        "driver_portrait" to "Demo Portrait",
        "driver_badge_red" to "Crimson Badge",
        "driver_badge_dark" to "Classic Badge"
    )

    LaunchedEffect(Unit) { onClearMessages() }

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Driver Registration", onBack = onBack) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DemoPillBadge("DEMO DRIVER ONBOARDING • PENDING APPROVAL")
                        Text(
                            text = "Become a RedRoute Partner",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = "New driver accounts start in Pending status until partner verification is completed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )

                        (formError ?: authState.errorMessage)?.let { err ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = SoftRoseSurface
                            ) {
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryRed,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        // Demo Profile Photo Selector
                        Text(
                            text = "Select Demo Profile Photo",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            photoOptions.forEach { (tag, label) ->
                                val selected = selectedPhotoTag == tag
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) SoftRoseSurface else LightBlushBackground,
                                    border = BorderStroke(
                                        width = if (selected) 1.8.dp else 1.dp,
                                        color = if (selected) PrimaryRed else BorderGray
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedPhotoTag = tag }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        if (tag == "driver_portrait") {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_driver_portrait_1796922265333),
                                                contentDescription = label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .border(1.5.dp, PrimaryRed, CircleShape)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(if (tag == "driver_badge_red") PrimaryRed else MainText),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Filled.Badge, contentDescription = null, tint = PureWhite)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = MainText
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; formError = null },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = PrimaryRed) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                            modifier = Modifier.fillMaxWidth().testTag("driver_reg_name_input")
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; formError = null },
                            label = { Text("Email ID") },
                            placeholder = { Text("partner@demo.com") },
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = PrimaryRed) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                            modifier = Modifier.fillMaxWidth().testTag("driver_reg_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; formError = null },
                            label = { Text("Password (min 6 chars)") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = PrimaryRed) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = "Toggle password"
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                            modifier = Modifier.fillMaxWidth().testTag("driver_reg_password_input")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it; formError = null },
                            label = { Text("Dummy Mobile Number") },
                            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = PrimaryRed) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                            modifier = Modifier.fillMaxWidth().testTag("driver_reg_phone_input")
                        )

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it; formError = null },
                            label = { Text("Residential Address (Demo)") },
                            placeholder = { Text("12 Park Avenue, Metro Central") },
                            leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null, tint = PrimaryRed) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                            modifier = Modifier.fillMaxWidth().testTag("driver_reg_address_input")
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        if (authState.isLoading) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = PrimaryRed, modifier = Modifier.size(28.dp))
                            }
                        } else {
                            RedPrimaryButton(
                                text = "Register as Demo Driver",
                                onClick = {
                                    when {
                                        fullName.trim().length < 2 -> formError = "Enter your full name."
                                        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> formError = "Enter a valid demo email."
                                        password.length < 6 -> formError = "Password must be at least 6 characters."
                                        phone.trim().length < 8 -> formError = "Enter a valid dummy mobile number."
                                        address.trim().length < 4 -> formError = "Enter a demo residential address."
                                        else -> onRegister(
                                            fullName.trim(),
                                            email.trim(),
                                            password,
                                            phone.trim(),
                                            address.trim(),
                                            selectedPhotoTag
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "driver_reg_submit_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

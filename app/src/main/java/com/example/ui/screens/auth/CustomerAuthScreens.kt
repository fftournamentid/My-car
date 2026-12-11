package com.example.ui.screens.auth

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RedOutlinedButton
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
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenLight
import com.example.ui.viewmodel.AuthUiState

@Composable
fun CustomerLoginScreen(
    authState: AuthUiState,
    onLogin: (String, String) -> Unit,
    onCreateAccount: () -> Unit,
    onForgotPassword: () -> Unit,
    onBack: () -> Unit,
    onClearMessages: () -> Unit
) {
    var email by remember { mutableStateOf("customer@demo.com") }
    var password by remember { mutableStateOf("123456") }
    var showPassword by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { onClearMessages() }

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Customer Sign In", onBack = onBack) }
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
                Spacer(modifier = Modifier.height(14.dp))
                DemoPillBadge("DEMO LOGIN • NO REAL CREDENTIALS")
                Spacer(modifier = Modifier.height(22.dp))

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
                        Text(
                            text = "Welcome back",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = "Sign in to book rides, view history, and chat with drivers.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )

                        if (authState.errorMessage != null) {
                            AuthBanner(message = authState.errorMessage, isError = true)
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                emailError = null
                            },
                            label = { Text("Email ID") },
                            placeholder = { Text("customer@demo.com") },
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
                                .testTag("login_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                passwordError = null
                            },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = PrimaryRed) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showPassword = !showPassword },
                                    modifier = Modifier.testTag("toggle_password_visibility")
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
                                .testTag("login_password_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    email = "customer@demo.com"
                                    password = "123456"
                                    emailError = null
                                    passwordError = null
                                },
                                modifier = Modifier.testTag("fill_demo_creds_button")
                            ) {
                                Text("Fill Demo Creds", color = SecondaryText)
                            }
                            TextButton(
                                onClick = onForgotPassword,
                                modifier = Modifier.testTag("forgot_password_button")
                            ) {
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
                                text = "Sign In as Customer",
                                onClick = {
                                    val validEmail = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                                    val validPassword = password.length >= 6
                                    if (!validEmail) emailError = "Please enter a valid email address"
                                    if (!validPassword) passwordError = "Password must be at least 6 characters"
                                    if (validEmail && validPassword) {
                                        onLogin(email.trim(), password)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "login_submit_button"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "New to RedRoute?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText
                    )
                    TextButton(
                        onClick = onCreateAccount,
                        modifier = Modifier.testTag("go_to_register_button")
                    ) {
                        Text("Create Account", color = PrimaryRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerRegisterScreen(
    authState: AuthUiState,
    onRegister: (String, String, String, String) -> Unit,
    onBackToLogin: () -> Unit,
    onClearMessages: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+91 98200 ") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { onClearMessages() }

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Create Demo Account", onBack = onBackToLogin) }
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
                    border = BorderStroke(1.dp, BorderGray),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DemoPillBadge("LOCAL FICTIONAL REGISTRATION")
                        Text(
                            text = "Join RedRoute",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = "Create a fictional demo customer profile saved locally on your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )

                        (formError ?: authState.errorMessage)?.let {
                            AuthBanner(message = it, isError = true)
                        }

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; formError = null },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = PrimaryRed) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryRed,
                                focusedLabelColor = PrimaryRed
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_name_input")
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; formError = null },
                            label = { Text("Demo Email ID") },
                            placeholder = { Text("alex@demo.com") },
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = PrimaryRed) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryRed,
                                focusedLabelColor = PrimaryRed
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_email_input")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it; formError = null },
                            label = { Text("Demo Phone Number") },
                            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = PrimaryRed) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryRed,
                                focusedLabelColor = PrimaryRed
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_phone_input")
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
                                        contentDescription = "Toggle password",
                                        tint = SecondaryText
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryRed,
                                focusedLabelColor = PrimaryRed
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_password_input")
                        )

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; formError = null },
                            label = { Text("Confirm Password") },
                            leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null, tint = PrimaryRed) },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryRed,
                                focusedLabelColor = PrimaryRed
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_confirm_password_input")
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
                                text = "Create Customer Account",
                                onClick = {
                                    when {
                                        fullName.trim().length < 2 -> formError = "Please enter your full name."
                                        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> formError = "Enter a valid demo email address."
                                        phone.trim().length < 8 -> formError = "Enter a valid demo phone number."
                                        password.length < 6 -> formError = "Password must be at least 6 characters."
                                        password != confirmPassword -> formError = "Passwords do not match."
                                        else -> onRegister(fullName.trim(), email.trim(), phone.trim(), password)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "register_submit_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    authState: AuthUiState,
    onSendReset: (String) -> Unit,
    onBack: () -> Unit,
    onClearMessages: () -> Unit
) {
    var email by remember { mutableStateOf("customer@demo.com") }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { onClearMessages() }

    Scaffold(
        containerColor = LightBlushBackground,
        topBar = { RedRouteTopBar(title = "Forgot Password", onBack = onBack) }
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DemoPillBadge("SIMULATED RECOVERY")
                        Text(
                            text = "Reset Demo Password",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Text(
                            text = "Enter your demo account email to simulate password recovery.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )

                        (localError ?: authState.errorMessage)?.let {
                            AuthBanner(message = it, isError = true)
                        }
                        authState.infoMessage?.let {
                            AuthBanner(message = it, isError = false)
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; localError = null },
                            label = { Text("Registered Demo Email") },
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = PrimaryRed) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryRed,
                                focusedLabelColor = PrimaryRed
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_email_input")
                        )

                        RedPrimaryButton(
                            text = "Send Simulated Reset Link",
                            onClick = {
                                if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                                    localError = "Enter a valid email address."
                                } else {
                                    onSendReset(email.trim())
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "forgot_submit_button"
                        )

                        RedOutlinedButton(
                            text = "Back to Login",
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthBanner(
    message: String,
    isError: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isError) SoftRoseSurface else SuccessGreenLight,
        border = BorderStroke(
            1.dp,
            if (isError) PrimaryRed.copy(alpha = 0.35f) else SuccessGreen.copy(alpha = 0.35f)
        )
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = if (isError) SecondaryRed else SuccessGreen,
            modifier = Modifier.padding(12.dp)
        )
    }
}

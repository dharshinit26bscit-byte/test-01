package com.polliva.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polliva.app.model.AuthStep
import com.polliva.app.model.PollivaUiState
import com.polliva.app.ui.theme.CoralAlert
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.EmeraldSuccess
import com.polliva.app.ui.theme.IceBlue
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.LuminousViolet
import com.polliva.app.ui.theme.PollivaGradients
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.SoftAlabaster
import com.polliva.app.ui.theme.VioletMist
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    uiState: PollivaUiState,
    onLoginWithEmail: (String, String) -> Unit,
    onLoginWithGoogle: () -> Unit,
    onStartOtpLogin: (String) -> Unit,
    onRegister: (name: String, email: String, phone: String, password: String, confirm: String) -> Unit,
    onVerifyOtp: (String) -> Unit,
    onResendOtp: () -> Unit,
    onSwitchStep: (AuthStep) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftAlabaster)
            .verticalScroll(rememberScrollState())
    ) {
        // Branded Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(PollivaGradients.brandHero)
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PureWhite.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "Polliva",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Text(
                    text = when (uiState.authStep) {
                        AuthStep.LOGIN -> "Welcome back"
                        AuthStep.REGISTER -> "Create your account"
                        AuthStep.OTP_VERIFICATION -> "Verify your identity"
                    },
                    style = MaterialTheme.typography.displaySmall,
                    color = PureWhite
                )

                Text(
                    text = when (uiState.authStep) {
                        AuthStep.LOGIN -> "Sign in with any email, OTP, or Google to join the live pulse."
                        AuthStep.REGISTER -> "Secured with encrypted credentials & 6-digit OTP verification."
                        AuthStep.OTP_VERIFICATION -> "Enter the 6-digit verification code sent to ${uiState.pendingAuthEmail}."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite.copy(alpha = 0.88f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Main Auth Card
        AnimatedContent(
            targetState = uiState.authStep,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "auth_step_transition"
        ) { step ->
            when (step) {
                AuthStep.LOGIN -> LoginCard(
                    error = uiState.authError,
                    onLoginWithEmail = onLoginWithEmail,
                    onLoginWithGoogle = onLoginWithGoogle,
                    onStartOtpLogin = onStartOtpLogin,
                    onGoToRegister = { onSwitchStep(AuthStep.REGISTER) },
                    onClearError = onClearError
                )

                AuthStep.REGISTER -> RegisterCard(
                    error = uiState.authError,
                    onRegister = onRegister,
                    onLoginWithGoogle = onLoginWithGoogle,
                    onGoToLogin = { onSwitchStep(AuthStep.LOGIN) },
                    onClearError = onClearError
                )

                AuthStep.OTP_VERIFICATION -> OtpVerificationCard(
                    generatedOtp = uiState.generatedOtp,
                    error = uiState.authError,
                    onVerifyOtp = onVerifyOtp,
                    onResendOtp = onResendOtp,
                    onBack = { onSwitchStep(AuthStep.LOGIN) },
                    onClearError = onClearError
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun LoginCard(
    error: String?,
    onLoginWithEmail: (String, String) -> Unit,
    onLoginWithGoogle: () -> Unit,
    onStartOtpLogin: (String) -> Unit,
    onGoToRegister: () -> Unit,
    onClearError: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, LavenderBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AuthErrorBanner(error = error)

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    onClearError()
                },
                label = { Text("Email address") },
                placeholder = { Text("you@example.com") },
                leadingIcon = {
                    Icon(Icons.Filled.Email, contentDescription = null, tint = RoyalPurple)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(16.dp),
                colors = authFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    onClearError()
                },
                label = { Text("Password") },
                placeholder = { Text("Enter your password") },
                leadingIcon = {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = RoyalPurple)
                },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = "Toggle password",
                            tint = SlateViolet
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(16.dp),
                colors = authFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Login with OTP instead",
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricBlue,
                    modifier = Modifier.clickable { onStartOtpLogin(email) }
                )
            }

            GradientAuthButton(
                text = "Sign In",
                onClick = { onLoginWithEmail(email, password) }
            )

            OrDivider()

            GoogleSignInButton(
                text = "Continue with Google",
                onClick = onLoginWithGoogle
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "New to Polliva? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateViolet
                )
                Text(
                    text = "Create an account",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = RoyalPurple,
                    modifier = Modifier.clickable(onClick = onGoToRegister)
                )
            }
        }
    }
}

@Composable
private fun RegisterCard(
    error: String?,
    onRegister: (String, String, String, String, String) -> Unit,
    onLoginWithGoogle: () -> Unit,
    onGoToLogin: () -> Unit,
    onClearError: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val strength = when {
        password.length >= 10 && password.any { it.isDigit() } -> "Strong" to EmeraldSuccess
        password.length >= 6 -> "Good" to ElectricBlue
        password.isNotEmpty() -> "Weak" to CoralAlert
        else -> null
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, LavenderBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AuthErrorBanner(error = error)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; onClearError() },
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = RoyalPurple) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = authFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; onClearError() },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = RoyalPurple) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(16.dp),
                colors = authFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; onClearError() },
                label = { Text("Phone Number") },
                placeholder = { Text("+1 555 019 2834") },
                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = RoyalPurple) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(16.dp),
                colors = authFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; onClearError() },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = RoyalPurple) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = "Toggle password",
                            tint = SlateViolet
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(16.dp),
                colors = authFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            if (strength != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Password strength",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateViolet
                    )
                    Text(
                        text = strength.first,
                        style = MaterialTheme.typography.labelLarge,
                        color = strength.second
                    )
                }
            }

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it; onClearError() },
                label = { Text("Confirm Password") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = RoyalPurple) },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(16.dp),
                colors = authFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(2.dp))

            GradientAuthButton(
                text = "Register & Send OTP",
                onClick = { onRegister(name, email, phone, password, confirmPassword) }
            )

            OrDivider()

            GoogleSignInButton(
                text = "Sign up with Google",
                onClick = onLoginWithGoogle
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Already have an account? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateViolet
                )
                Text(
                    text = "Sign In",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = RoyalPurple,
                    modifier = Modifier.clickable(onClick = onGoToLogin)
                )
            }
        }
    }
}

@Composable
private fun OtpVerificationCard(
    generatedOtp: String,
    error: String?,
    onVerifyOtp: (String) -> Unit,
    onResendOtp: () -> Unit,
    onBack: () -> Unit,
    onClearError: () -> Unit
) {
    var otpCode by remember { mutableStateOf("") }
    var secondsLeft by remember(generatedOtp) { mutableIntStateOf(30) }

    LaunchedEffect(generatedOtp) {
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, LavenderBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = IndigoInk
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "2-Step OTP Verification",
                    style = MaterialTheme.typography.titleLarge,
                    color = IndigoInk
                )
            }

            // Helpful verification code banner for testing
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = IceBlue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = ElectricBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Your Polliva verification code is $generatedOtp",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricBlue
                    )
                }
            }

            AuthErrorBanner(error = error)

            // 6-Digit OTP Input Boxes
            BasicTextField(
                value = otpCode,
                onValueChange = { value ->
                    val digits = value.filter { it.isDigit() }.take(6)
                    otpCode = digits
                    onClearError()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                decorationBox = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repeat(6) { index ->
                            val char = otpCode.getOrNull(index)?.toString() ?: ""
                            val isFocused = otpCode.length == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (char.isNotEmpty()) VioletMist else PureWhite)
                                    .border(
                                        width = if (isFocused) 1.8.dp else 1.dp,
                                        color = if (isFocused) RoyalPurple else LavenderBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = char,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = IndigoInk,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            )

            GradientAuthButton(
                text = "Verify & Continue",
                onClick = { onVerifyOtp(otpCode) }
            )

            if (secondsLeft > 0) {
                Text(
                    text = "Resend code in ${secondsLeft}s",
                    style = MaterialTheme.typography.labelLarge,
                    color = SlateViolet
                )
            } else {
                Text(
                    text = "Resend OTP",
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        otpCode = ""
                        onResendOtp()
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthErrorBanner(error: String?) {
    if (error != null) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CoralAlert.copy(alpha = 0.1f),
            border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = error,
                style = MaterialTheme.typography.labelLarge,
                color = CoralAlert,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
            )
        }
    }
}

@Composable
private fun GradientAuthButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PollivaGradients.primaryButton)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun GoogleSignInButton(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.2.dp, LavenderBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(IceBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "G",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ElectricBlue
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = IndigoInk
            )
        }
    }
}

@Composable
private fun OrDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = LavenderBorder)
        Text(
            text = "OR",
            style = MaterialTheme.typography.labelSmall,
            color = SlateViolet
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = LavenderBorder)
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RoyalPurple,
    unfocusedBorderColor = LavenderBorder,
    focusedLabelColor = RoyalPurple,
    focusedContainerColor = PureWhite,
    unfocusedContainerColor = PureWhite
)

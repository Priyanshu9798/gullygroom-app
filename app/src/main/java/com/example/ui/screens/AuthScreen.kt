package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserRole
import com.example.ui.components.BrandLogoMark
import com.example.ui.theme.GgTheme
import com.example.viewmodel.AuthResult

private enum class AuthMode { SIGN_IN, REGISTER, VERIFY_OTP }

@Composable
fun AuthScreen(
    isLoading: Boolean,
    isBackendConnected: Boolean,
    onBack: () -> Unit,
    onSignIn: (email: String, password: String, onResult: (AuthResult) -> Unit) -> Unit,
    onRegister: (fullName: String, email: String, password: String, mobile: String, role: UserRole, onResult: (AuthResult) -> Unit) -> Unit,
    onVerifyOtp: (email: String, otp: String, onResult: (String?) -> Unit) -> Unit,
    onResendOtp: (email: String) -> Unit,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by remember { mutableStateOf(AuthMode.SIGN_IN) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.CUSTOMER) }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = GgTheme.extras.espresso,
                )
            }
            Text(
                text = when (mode) {
                    AuthMode.SIGN_IN -> "Sign in"
                    AuthMode.REGISTER -> "Create account"
                    AuthMode.VERIFY_OTP -> "Verify email"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 8.dp),
        ) {
            BrandLogoMark(size = 54.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = when (mode) {
                    AuthMode.SIGN_IN -> "Welcome back to GullyGroom."
                    AuthMode.REGISTER -> "Join GullyGroom."
                    AuthMode.VERIFY_OTP -> "Check your inbox."
                },
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (!isBackendConnected) {
                    "Backend server is currently unreachable. Configure your HTTPS API URL in Profile → Server Connection before signing in."
                } else {
                    when (mode) {
                        AuthMode.SIGN_IN -> "Sign in with your verified account to book salons, save favourites, and manage appointments."
                        AuthMode.REGISTER -> "Register as a customer or salon owner with your email address."
                        AuthMode.VERIFY_OTP -> "Enter the 6-digit verification code sent to $email."
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (!isBackendConnected) MaterialTheme.colorScheme.error else GgTheme.extras.secondaryText,
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (mode != AuthMode.VERIFY_OTP) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = mode == AuthMode.SIGN_IN,
                        onClick = { mode = AuthMode.SIGN_IN; errorMessage = null; infoMessage = null },
                        label = { Text("Sign in") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("auth_mode_sign_in"),
                    )
                    FilterChip(
                        selected = mode == AuthMode.REGISTER,
                        onClick = { mode = AuthMode.REGISTER; errorMessage = null; infoMessage = null },
                        label = { Text("Create account") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("auth_mode_register"),
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (mode == AuthMode.REGISTER) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; errorMessage = null },
                    label = { Text("Full name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedRole == UserRole.CUSTOMER,
                        onClick = { selectedRole = UserRole.CUSTOMER },
                        label = { Text("Customer") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GgTheme.extras.espresso,
                            selectedLabelColor = Color.White,
                        ),
                    )
                    FilterChip(
                        selected = selectedRole == UserRole.OWNER,
                        onClick = { selectedRole = UserRole.OWNER },
                        label = { Text("Salon Owner") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GgTheme.extras.espresso,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMessage = null },
                label = { Text(if (mode == AuthMode.SIGN_IN) "Email or verified mobile" else "Email address") },
                placeholder = { Text("you@example.com") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
            )

            if (mode == AuthMode.REGISTER) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it; errorMessage = null },
                    label = { Text("Mobile (optional, +91…)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auth_mobile_input"),
                )
            }

            if (mode == AuthMode.VERIFY_OTP) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = otp,
                    onValueChange = { otp = it.filter(Char::isDigit).take(6); errorMessage = null },
                    label = { Text("6-digit verification code") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auth_otp_input"),
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = null },
                    label = { Text(if (mode == AuthMode.REGISTER) "Password (min 12 characters)" else "Password") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
                )
            }

            if (infoMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = infoMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = GgTheme.extras.success,
                )
            }
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                enabled = !isLoading && isBackendConnected,
                onClick = {
                    errorMessage = null
                    infoMessage = null
                    when (mode) {
                        AuthMode.SIGN_IN -> {
                            onSignIn(email, password) { result ->
                                when (result) {
                                    is AuthResult.Success -> onAuthSuccess()
                                    is AuthResult.Error -> errorMessage = result.message
                                    is AuthResult.VerificationRequired -> {
                                        infoMessage = result.message
                                        mode = AuthMode.VERIFY_OTP
                                    }
                                }
                            }
                        }
                        AuthMode.REGISTER -> {
                            onRegister(fullName, email, password, mobile, selectedRole) { result ->
                                when (result) {
                                    is AuthResult.VerificationRequired -> {
                                        email = result.email
                                        infoMessage = result.message
                                        mode = AuthMode.VERIFY_OTP
                                    }
                                    is AuthResult.Success -> onAuthSuccess()
                                    is AuthResult.Error -> errorMessage = result.message
                                }
                            }
                        }
                        AuthMode.VERIFY_OTP -> {
                            onVerifyOtp(email, otp) { err ->
                                if (err != null) {
                                    errorMessage = err
                                } else {
                                    infoMessage = "Email verified. Sign in to continue."
                                    mode = AuthMode.SIGN_IN
                                }
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("auth_submit_button"),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = when (mode) {
                        AuthMode.SIGN_IN -> "Sign in"
                        AuthMode.REGISTER -> "Create account"
                        AuthMode.VERIFY_OTP -> "Verify email"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }

            if (mode == AuthMode.VERIFY_OTP) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onResendOtp(email) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GgTheme.extras.border),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("Resend verification code", color = GgTheme.extras.espresso)
                }
                TextButton(
                    onClick = { mode = AuthMode.SIGN_IN; errorMessage = null },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text("Back to sign in")
                }
            }
        }
    }
}

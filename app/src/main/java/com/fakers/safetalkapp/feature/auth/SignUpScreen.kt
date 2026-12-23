package com.fakers.safetalkapp.feature.auth

import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.feature.auth.components.PasswordEyeIcon
import com.fakers.safetalkapp.feature.auth.components.SafeTalkAuthScreenContainer
import com.fakers.safetalkapp.feature.auth.components.SafeTalkPillTextField

@Composable
fun SignUpScreen(
    onSignInClick: () -> Unit,
    onSignUpClick: (email: String, password: String) -> Unit,
    isLoading: Boolean = false,
    serverErrorMessage: String? = null,
    onDismissError: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var email by remember { mutableStateOf(value = "") }
    var password by remember { mutableStateOf(value = "") }
    var confirmPassword by remember { mutableStateOf(value = "") }

    var passwordVisible by remember { mutableStateOf(value = false) }
    var confirmPasswordVisible by remember { mutableStateOf(value = false) }

    var isEmailError by remember { mutableStateOf(value = false) }
    var isPasswordError by remember { mutableStateOf(value = false) }
    var alertMessage by remember { mutableStateOf<String?>(value = null) }

    val activeError = alertMessage ?: serverErrorMessage

    Box(modifier = modifier.fillMaxSize()) {
        SafeTalkAuthScreenContainer(
            title = "Sign Up For Free",
        ) {
            SafeTalkPillTextField(
                label = "Email Address",
                value = email,
                onValueChange = {
                    email = it
                    if (isEmailError) isEmailError = false
                    alertMessage = null
                    if (serverErrorMessage != null) onDismissError()
                },
                placeholder = "Enter your email...",
                leadingIcon = Icons.Outlined.Email,
                isError = isEmailError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
            )

            Spacer(modifier = Modifier.height(16.dp))

            SafeTalkPillTextField(
                label = "Password",
                value = password,
                onValueChange = {
                    password = it
                    if (isPasswordError) isPasswordError = false
                    alertMessage = null
                    if (serverErrorMessage != null) onDismissError()
                },
                placeholder = "Enter your password...",
                leadingIcon = Icons.Outlined.Lock,
                isError = isPasswordError,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next,
                ),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        PasswordEyeIcon(
                            isVisible = passwordVisible,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(16.dp))

            SafeTalkPillTextField(
                label = "Password Confirmation",
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    if (isPasswordError) isPasswordError = false
                    alertMessage = null
                    if (serverErrorMessage != null) onDismissError()
                },
                placeholder = "Confirm your password...",
                leadingIcon = Icons.Outlined.Lock,
                isError = isPasswordError,
                visualTransformation = if (confirmPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        PasswordEyeIcon(
                            isVisible = confirmPasswordVisible,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    val validEmail = email.isNotBlank() &&
                            Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                    val validPasswords = password.isNotEmpty() && password == confirmPassword
                    val validLength = password.length >= 6

                    isEmailError = !validEmail
                    isPasswordError = !validPasswords || !validLength

                    alertMessage = when {
                        !validEmail -> "Invalid Email Address!!!"
                        password.isEmpty() -> "Please enter a password!"
                        !validLength -> "Password must be at least 6 characters!"
                        password != confirmPassword -> "Passwords do not match!"
                        else -> null
                    }

                    if (validEmail && validPasswords && validLength) {
                        onSignUpClick(email.trim(), password)
                    }
                },
                enabled = !isLoading,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(
                        text = "Sign Up",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Already have an account? ",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Sign In.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onSignInClick() },
                )
            }
        }

        // Floating Warning Pill
        AnimatedVisibility(
            visible = activeError != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 4.dp, shape = CircleShape)
                    .background(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = CircleShape,
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.tertiary,
                        shape = CircleShape,
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = "Warning",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = activeError.orEmpty(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    SafeTalkAppTheme {
        SignUpScreen(
            onSignInClick = {},
            onSignUpClick = { _, _ -> },
        )
    }
}

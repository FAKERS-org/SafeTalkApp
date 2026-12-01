package com.fakers.safetalkapp.feature.auth.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown100
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown80
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.feature.auth.components.AuthScreenContainer

@Composable
fun SignInScreen(
    onSignInSuccess: () -> Unit,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var email by remember { mutableStateOf(value = "") }
    var password by remember { mutableStateOf(value = "") }

    AuthScreenContainer(
        title = "Sign In To SafeTalk",
        subtitle = "Welcome back, please enter your details",
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            placeholder = { Text("User@gmail.com") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(size = 12.dp),
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(size = 12.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onSignInSuccess,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(size = 26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MindfulBrown100),
        ) {
            Text("Sign In  →", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Don't have an account? Sign Up.",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MindfulBrown80,
            modifier = Modifier.clickable { onSignUpClick() },
        )
    }
}

@Preview
@Composable
fun SignInScreenPreview() {
    SafeTalkAppTheme {
        SignInScreen(
            onSignInSuccess = {},
            onSignUpClick = {},
        )
    }
}

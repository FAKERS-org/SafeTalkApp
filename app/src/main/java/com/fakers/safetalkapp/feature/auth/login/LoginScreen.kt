package com.fakers.safetalkapp.feature.auth.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
fun LoginScreen(
    onLoginClick: () -> Unit,
    onCreateAccountClick: () -> Unit
) {
    var username by remember { mutableStateOf(value = "") }
    var password by remember { mutableStateOf(value = "") }

    // Background, Logo, Title, and Subtitle handled automatically
    AuthScreenContainer(
        title = "Welcome back.",
        subtitle = "Log in to your safe space."
    ) {
        // Pill Badge
        Text(
            text = "Your nickname. Your space.",
            fontSize = 12.sp,
            color = MindfulBrown80,
            modifier = Modifier
                .background(
                    color = Color.White.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(percent = 50)
                )
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // White Form Card
        Surface(
            shape = RoundedCornerShape(size = 24.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(all = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Username",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MindfulBrown100,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    placeholder = { Text("Enter your username") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Use the username you signed up with.",
                    fontSize = 11.sp,
                    color = MindfulBrown80,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Password",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MindfulBrown100,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Enter your password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { onLoginClick() },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MindfulBrown100),
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(48.dp)
                ) {
                    Text(
                        text = "Log in",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Footer Text
        Text(
            text = "Pick up the conversation, at your own pace.",
            fontSize = 12.sp,
            color = MindfulBrown80
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Text(
                text = "New to SafeTalk? ",
                fontSize = 13.sp,
                color = MindfulBrown80
            )
            Text(
                text = "Create an account",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown100,
                modifier = Modifier.clickable {
                    onCreateAccountClick()
                }
            )
        }
    }
}

@Preview
@Composable
fun LoginScreenPreview() {
    SafeTalkAppTheme {
        LoginScreen (
            onLoginClick = {},
            onCreateAccountClick = {},
        )
    }
}

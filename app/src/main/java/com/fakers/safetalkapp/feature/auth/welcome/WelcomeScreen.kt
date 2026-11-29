package com.fakers.safetalkapp.feature.auth.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown10
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown100
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown80
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.core.ui.theme.SerenityGreen50

@Composable
fun WelcomeScreen(
    onGetStartedClick: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MindfulBrown10)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Top Section: Title & Subtitle
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome to SafeTalk",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown100,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "A safe space to talk 💬",
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = MindfulBrown80,
                textAlign = TextAlign.Center
            )
        }

        // Center Illustration Graphic
        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .background(SerenityGreen50.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "💚",
                fontSize = 72.sp
            )
        }

        // Bottom Section: Get Started Button & Sign In Link
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onGetStartedClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MindfulBrown100
                )
            ) {
                Text(
                    text = "Get Started  →",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Already have an account? Sign In.",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MindfulBrown80,
                modifier = Modifier.clickable { onSignInClick() }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    SafeTalkAppTheme {
        WelcomeScreen(
            onGetStartedClick = {},
            onSignInClick = {}
        )
    }
}

package com.fakers.safetalkapp.feature.auth.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.R
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown10
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown100
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown80
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.core.ui.theme.SerenityGreen10
import com.fakers.safetalkapp.core.ui.theme.WelcomeColorFirst
import com.fakers.safetalkapp.core.ui.theme.WelcomeColorSecond
import com.fakers.safetalkapp.core.ui.theme.ZenYellow10

@Composable
fun WelcomeScreen(
    onGetStartedClick: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SerenityGreen10,
                        MindfulBrown10,
                        ZenYellow10
                    )
                )
            )
            .drawBehind {
                // Soft sage green radial glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            WelcomeColorSecond.copy(alpha = 0.9f),
                            Color.Transparent
                        ),
                        center = Offset(x = size.width * 0.25f, y = size.height * 0.45f),
                        radius = size.width * 1.2f
                    ),
                )
                // Warm golden-yellow radial glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            WelcomeColorFirst.copy(alpha = 0.9f),
                            Color.Transparent
                        ),
                        center = Offset(x = size.width * 0.9f, y = size.height * 0.9f),
                        radius = size.width * 1.0f
                    ),
                )
            }
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Section
        Column(
            modifier = Modifier.padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Brand Logo
            Image(
                painter = painterResource(id = R.drawable.ic_safetalk_logo_v1),
                contentDescription = "SafeTalk Logo",
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Welcome to SafeTalk",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown100,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "A safe space to talk 🌱",
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = MindfulBrown80,
                textAlign = TextAlign.Center
            )
        }

        // Center Section
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_welcome_mascot),
                contentDescription = "SafeTalk mascot surrounded by community icons",
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .aspectRatio(1f)
            )
        }

        // Bottom Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onGetStartedClick,
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MindfulBrown100
                )
            ) {
                Text(
                    text = "Get Started",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Already have an account? ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = MindfulBrown80
                )
                Text(
                    text = "Log In",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onSignInClick() }
                )
            }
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
package com.fakers.safetalkapp.feature.home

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.EmpathyOrange10
import com.fakers.safetalkapp.core.ui.theme.EmpathyOrange40
import com.fakers.safetalkapp.core.ui.theme.GentlePurple10
import com.fakers.safetalkapp.core.ui.theme.GentlePurple30
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown10
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown100
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown80
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.core.ui.theme.SerenityGreen10
import com.fakers.safetalkapp.core.ui.theme.SerenityGreen50
import com.fakers.safetalkapp.core.ui.theme.ZenYellow10
import com.fakers.safetalkapp.core.ui.theme.ZenYellow40

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = MindfulBrown10)
            .padding(all = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Greeting Header
        Text(
            text = "Hi, Tina! 👋",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MindfulBrown100
        )
        Text(
            text = "Welcome to your SafeTalk Dashboard",
            fontSize = 14.sp,
            color = MindfulBrown80
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Mindful Dashboard",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MindfulBrown100
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Feature Cards Grid
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardCard(
                    title = "Anonymous Sharing",
                    icon = "🔒",
                    backgroundColor = SerenityGreen10,
                    accentColor = SerenityGreen50,
                    modifier = Modifier.weight(1f)
                )
                DashboardCard(
                    title = "Active Listening",
                    icon = "🎧",
                    backgroundColor = EmpathyOrange10,
                    accentColor = EmpathyOrange40,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardCard(
                    title = "Support Groups",
                    icon = "👥",
                    backgroundColor = GentlePurple10,
                    accentColor = GentlePurple30,
                    modifier = Modifier.weight(1f)
                )
                DashboardCard(
                    title = "Resource Library",
                    icon = "📚",
                    backgroundColor = ZenYellow10,
                    accentColor = ZenYellow40,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DashboardCard(
    title: String,
    icon: String,
    backgroundColor: androidx.compose.ui.graphics.Color,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(accentColor.copy(alpha = 0.3f), shape = RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 18.sp)
            }

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown100
            )
        }
    }
}

@Preview
@Composable
fun HomeScreenPreview() {
    SafeTalkAppTheme {
        HomeScreen()
    }
}
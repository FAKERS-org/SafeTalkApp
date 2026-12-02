package com.fakers.safetalkapp.feature.auth.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.R
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown10
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown100
import com.fakers.safetalkapp.core.ui.theme.MindfulBrown80
import com.fakers.safetalkapp.core.ui.theme.WelcomeColorFirst
import com.fakers.safetalkapp.core.ui.theme.WelcomeColorSecond

// 1. Reusable Background Modifier
@Composable
fun Modifier.safeTalkAuthBackground(): Modifier = this
    .background(color = MaterialTheme.colorScheme.background)
//    .drawBehind {
//        // Green
//        drawRect(
//            brush = Brush.radialGradient(
//                colors = listOf(
//                    WelcomeColorSecond.copy(alpha = 0.9f),
//                    Color.Transparent,
//                ),
//                center = Offset(x = size.width * 0.2f, y = size.height * 0.5f),
//                radius = size.width * 1.0f,
//            ),
//        )
//
//
//        // Orange
//        drawRect(
//            brush = Brush.radialGradient(
//                colors = listOf(
//                    WelcomeColorFirst.copy(alpha = 0.9f),
//                    Color.Transparent,
//                ),
//                center = Offset(x = size.width * 0.9f, y = size.height * 0.9f),
//                radius = size.width * 1.0f,
//            ),
//        )
//    }
    .padding(horizontal = 10.dp, vertical = 80.dp)

// 2. Reusable Auth Screen Scaffold
@Composable
fun AuthScreenContainer(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val scrollModifier = if (scrollable) {
        Modifier.verticalScroll(state = rememberScrollState())
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeTalkAuthBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .then(other = scrollModifier)
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Shared Top Brand Logo
        Image(
            painter = painterResource(id = R.drawable.ic_safetalk_logo_v1),
            contentDescription = "SafeTalk Logo",
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Shared Title Style (uses onBackground -> MindfulBrown100)
        Text(
            text = title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Shared Subtitle Style (uses onSurfaceVariant -> MindfulBrown80)
        Text(
            text = subtitle,
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Unique Screen Content Slot
        content()
    }
}
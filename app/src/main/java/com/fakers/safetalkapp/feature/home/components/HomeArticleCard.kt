package com.fakers.safetalkapp.feature.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.feature.home.MindfulArticleItem


@Composable
fun HomeArticleCard(
    article: MindfulArticleItem,
    onClick: () -> Unit,
) {
    val greenPair = SafeTalkAppTheme.semanticColors.green
    val primaryBrown = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .width(210.dp)
            .shadow(elevation = 1.dp, shape = RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(16.dp),
    ) {
        // Circular Profile Silhouette Illustration matching mockup
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(greenPair.container),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(56.dp)) {
                val w = size.width
                val h = size.height
                // Neck / Collar
                drawRect(
                    color = primaryBrown,
                    topLeft = Offset(w * 0.42f, h * 0.72f),
                    size = androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.28f),
                )
                // Head silhouette facing left
                val headPath = Path().apply {
                    moveTo(w * 0.45f, h * 0.22f)
                    cubicTo(w * 0.72f, h * 0.22f, w * 0.80f, h * 0.48f, w * 0.74f, h * 0.72f)
                    lineTo(w * 0.34f, h * 0.72f)
                    lineTo(w * 0.34f, h * 0.56f)
                    lineTo(w * 0.24f, h * 0.52f)
                    lineTo(w * 0.34f, h * 0.40f)
                    cubicTo(w * 0.34f, h * 0.28f, w * 0.38f, h * 0.22f, w * 0.45f, h * 0.22f)
                    close()
                }
                drawPath(path = headPath, color = greenPair.main)
                drawCircle(
                    color = primaryBrown,
                    radius = 2.dp.toPx(),
                    center = Offset(w * 0.44f, h * 0.44f),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Category Pill Tag ("MENTAL HEALTH")
        Text(
            text = article.category,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.background,
                    shape = CircleShape,
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Article Title
        Text(
            text = article.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 19.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Stats Row (Likes + Views)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = article.likesCount,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = article.viewsCount,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
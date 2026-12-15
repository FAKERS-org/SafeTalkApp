package com.fakers.safetalkapp.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.core.ui.components.SafeTalkBottomNavBar

@Composable
fun ProfileScreen(
    uiState: UserProfileUiState = UserProfileUiState(),
    selectedNavTab: Int = 3,
    onNavTabSelected: (Int) -> Unit = {},
    onCenterAddClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onViewAllMomentsClick: () -> Unit = {},
    onMomentClick: (SavedMomentCollection) -> Unit = {},
    onSavedActivityClick: () -> Unit = {},
    onPrivacySafetyClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    val savedCollections = remember {
        listOf(
            SavedMomentCollection(
                id = "1",
                title = "Daily serotonin",
                savedCountText = "12 saved",
            ),
            SavedMomentCollection(
                id = "2",
                title = "Cat club",
                savedCountText = "8 saved",
            ),
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            SafeTalkBottomNavBar(
                selectedTabIndex = selectedNavTab,
                onTabSelected = onNavTabSelected,
                onCenterAddClick = onCenterAddClick,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                top = 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 18.dp,
                end = 18.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Header ("SAFETALK / YOU" + "My space" + Settings icon)
            item {
                ProfileHeader(onSettingsClick = onSettingsClick)
            }

            // 2. Soft Sage Profile Bio Card
            item {
                ProfileBioCard(
                    uiState = uiState,
                    onEditClick = onEditProfileClick,
                )
            }

            // 3. Posts / Followers / Following Stats Row
            item {
                ProfileStatsRow(
                    posts = uiState.postsCount,
                    followers = uiState.followersCount,
                    following = uiState.followingCount,
                )
            }

            // 4. Forest Green Weekly Analytics Card ("248 Profile views")
            item {
                WeeklyAnalyticsCard(
                    viewsCount = uiState.weeklyProfileViews,
                    growthNote = uiState.weeklyGrowthNote,
                    barValues = uiState.weeklyChartBars,
                )
            }

            // 5. "Saved moments" Section
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Saved moments",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "View all",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = semanticColors.forestGreen,
                            modifier = Modifier.clickable { onViewAllMomentsClick() },
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        savedCollections.forEach { collection ->
                            SavedMomentCard(
                                item = collection,
                                onClick = { onMomentClick(collection) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // 6. Settings Navigation Rows ("Saved & activity", "Privacy & safety")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileMenuRow(
                        icon = Icons.Outlined.BookmarkBorder,
                        title = "Saved & activity",
                        onClick = onSavedActivityClick,
                    )
                    ProfileMenuRow(
                        icon = Icons.Outlined.VerifiedUser,
                        title = "Privacy & safety",
                        onClick = onPrivacySafetyClick,
                    )
                }
            }

            // 7. "Make yourself at home (80%)" Profile Completion Card
            item {
                ProfileCompletionCard(
                    percent = uiState.completionPercent,
                    hintText = uiState.completionHint,
                )
            }
        }
    }
}

@Composable
private fun ProfileHeader(onSettingsClick: () -> Unit) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "SAFETALK / YOU",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = semanticColors.forestGreen,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "My space",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(semanticColors.green.container)
                .clickable { onSettingsClick() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Account Settings",
                tint = semanticColors.forestGreen,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ProfileBioCard(
    uiState: UserProfileUiState,
    onEditClick: () -> Unit,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    Surface(
        color = semanticColors.softSageBubble.copy(alpha = 0.65f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Avatar Placeholder (replace with Image / AsyncImage)
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = uiState.displayName.take(1).uppercase(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.displayName,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = uiState.handle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = semanticColors.forestGreen,
                    )
                }

                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit Profile",
                        tint = semanticColors.forestGreen,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = uiState.bio,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun ProfileStatsRow(
    posts: String,
    followers: String,
    following: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatColumn(value = posts, label = "Posts")
        StatColumn(value = followers, label = "Followers")
        StatColumn(value = following, label = "Following")
    }
}

@Composable
private fun StatColumn(
    value: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WeeklyAnalyticsCard(
    viewsCount: String,
    growthNote: String,
    barValues: List<Float>,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    Surface(
        color = semanticColors.forestGreen,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Your week, a little brighter",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.85f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = viewsCount,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = growthNote,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.78f),
                    )
                }

                // 7-bar ascending weekly chart
                Row(
                    modifier = Modifier.height(44.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    barValues.forEachIndexed { index, ratio ->
                        val isLatest = index == barValues.lastIndex
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .fillMaxHeight(ratio.coerceIn(0.15f, 1f))
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(
                                    if (isLatest) MaterialTheme.colorScheme.secondary
                                    else Color.White.copy(alpha = 0.35f)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedMomentCard(
    item: SavedMomentCollection,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(semanticColors.orange.container),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.title.take(1).uppercase(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.savedCountText,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = semanticColors.forestGreen,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ProfileCompletionCard(
    percent: Int,
    hintText: String,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    Surface(
        color = semanticColors.green.container,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Make yourself at home",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "$percent%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = semanticColors.forestGreen,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Custom rounded progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((percent / 100f).coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(semanticColors.forestGreen),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = hintText,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 880)
@Composable
fun ProfileScreenPreview() {
    SafeTalkAppTheme {
        ProfileScreen()
    }
}
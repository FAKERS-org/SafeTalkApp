package com.fakers.safetalkapp.feature.chat

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme

@Composable
fun ChatDetailScreen(
    friendName: String = "Erika",
    statusText: String = "Online now",
    onBackClick: () -> Unit = {},
    onCallClick: () -> Unit = {},
    onInfoClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors
    var messageDraft by remember { mutableStateOf("") }

    val messages = remember {
        mutableStateListOf(
            ChatMessageItem(
                id = "m1",
                text = "Hey! How's your little troublemaker doing?",
                timestamp = "9:32",
                isFromMe = false,
            ),
            ChatMessageItem(
                id = "m2",
                text = "Currently taking his fifth nap. A very busy morning. 😴",
                timestamp = "9:33",
                isFromMe = true,
                isRead = true,
            ),
            ChatMessageItem(
                id = "m3",
                text = "Same energy over here 😂",
                timestamp = "9:34",
                isFromMe = false,
                hasPhotoAttachment = true,
            ),
            ChatMessageItem(
                id = "m4",
                text = "That face! Sending this to the cat club immediately. 💚",
                timestamp = "9:35",
                isFromMe = true,
                isRead = true,
            ),
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ChatDetailTopBar(
                friendName = friendName,
                statusText = statusText,
                onBackClick = onBackClick,
                onCallClick = onCallClick,
                onInfoClick = onInfoClick,
            )
        },
        bottomBar = {
            ChatComposerBar(
                value = messageDraft,
                onValueChange = { messageDraft = it },
                placeholder = "Message $friendName..",
                onSendClick = {
                    val trimmed = messageDraft.trim()
                    if (trimmed.isNotEmpty()) {
                        messages.add(
                            ChatMessageItem(
                                id = "m_${messages.size + 1}",
                                text = trimmed,
                                timestamp = "Now",
                                isFromMe = true,
                                isRead = false,
                            )
                        )
                        messageDraft = ""
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Date Header & Safe Space Banner
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "TODAY · 9:32 AM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = semanticColors.forestGreen,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "A safe little space to catch up.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Chat Bubbles
            items(messages, key = { it.id }) { msg ->
                ChatBubbleItem(message = msg)
            }
        }
    }
}

@Composable
private fun ChatDetailTopBar(
    friendName: String,
    statusText: String,
    onBackClick: () -> Unit,
    onCallClick: () -> Unit,
    onInfoClick: () -> Unit,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp),
                )
            }

            // Friend Avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(semanticColors.orange.container),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = friendName.take(1).uppercase(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = friendName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = statusText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = semanticColors.forestGreen,
                )
            }

            IconButton(onClick = onCallClick) {
                Icon(
                    imageVector = Icons.Outlined.Call,
                    contentDescription = "Voice Call",
                    tint = semanticColors.forestGreen,
                    modifier = Modifier.size(20.dp),
                )
            }

            IconButton(onClick = onInfoClick) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Chat Info",
                    tint = semanticColors.forestGreen,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f),
        )
    }
}

@Composable
private fun ChatBubbleItem(message: ChatMessageItem) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    val alignment = if (message.isFromMe) Alignment.End else Alignment.Start
    val bubbleColor = if (message.isFromMe) {
        semanticColors.softSageBubble
    } else {
        MaterialTheme.colorScheme.surface
    }
    val bubbleShape = if (message.isFromMe) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment,
    ) {
        Surface(
            color = bubbleColor,
            shape = bubbleShape,
            modifier = Modifier.widthIn(max = 265.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (message.hasPhotoAttachment) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(semanticColors.green.container),
                    ) {
                        val primaryColor = MaterialTheme.colorScheme.primary
                        val accentColor = MaterialTheme.colorScheme.secondary
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val hill = Path().apply {
                                moveTo(0f, h * 0.7f)
                                quadraticTo(w * 0.5f, h * 0.45f, w, h * 0.68f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(hill, color = accentColor.copy(alpha = 0.35f))
                            drawCircle(
                                color = primaryColor.copy(alpha = 0.14f),
                                radius = w * 0.13f,
                                center = Offset(w * 0.72f, h * 0.3f),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = message.text,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (message.isFromMe && message.isRead) {
                "${message.timestamp} · Read"
            } else {
                message.timestamp
            },
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun ChatComposerBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSendClick: () -> Unit,
) {
    val semanticColors = SafeTalkAppTheme.semanticColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CircleShape,
                )
                .padding(start = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Attachment",
                tint = semanticColors.forestGreen,
                modifier = Modifier.size(20.dp),
            )

            Spacer(modifier = Modifier.width(10.dp))

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(semanticColors.forestGreen),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier.weight(1f),
            )

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(semanticColors.forestGreen)
                    .clickable { onSendClick() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send Message",
                    tint = Color.White,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 860)
@Composable
fun ChatDetailScreenPreview() {
    SafeTalkAppTheme {
        ChatDetailScreen()
    }
}
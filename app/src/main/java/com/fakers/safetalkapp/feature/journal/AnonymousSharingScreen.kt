package com.fakers.safetalkapp.feature.journal

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme

private const val MAX_JOURNAL_CHARS = 500

@Composable
fun AnonymousSharingScreen(
    uiState: AnonymousSharingViewModel.UiState = AnonymousSharingViewModel.UiState(),
    onTopicChange: (String) -> Unit = {},
    onEmotionSelect: (JournalEmotion) -> Unit = {},
    onContentChange: (String) -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onCreateJournalClick: () -> Unit,
    onViewHistoryClick: () -> Unit = {},
    onShareToggleClick: () -> Unit = {},
    onAddPhotoClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val emotionItems = remember(context) { EmotionRepository.getAll(context) }
    val selectedIndex = JournalEmotion.entries.indexOf(uiState.selectedEmotion).coerceAtLeast(0)
    val onBackground = MaterialTheme.colorScheme.onBackground

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background) // Warm cream
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        // Top Header Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .border(
                        border = BorderStroke(
                            width = 1.dp,
                            color = onBackground.copy(alpha = 0.6f),
                        ),
                        shape = CircleShape,
                    )
                    .clip(CircleShape)
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center,
            ) {
                // Curved back chevron matching mockup
                Canvas(modifier = Modifier.size(18.dp)) {
                    drawArc(
                        color = onBackground,
                        startAngle = 115f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = Offset(size.width * 0.28f, size.height * 0.1f),
                        size = Size(size.width * 0.6f, size.height * 0.8f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "Anonymous Sharing",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = onBackground,
                modifier = Modifier.weight(1f),
            )

            Text(
                text = "My Journals",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTalkAppTheme.semanticColors.forestGreen,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SafeTalkAppTheme.semanticColors.green.container)
                    .clickable { onViewHistoryClick() }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Topic Pill Input
        Text(
            text = "Your Journal",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .shadow(elevation = 2.dp, shape = CircleShape)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CircleShape,
                )
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )

            Spacer(modifier = Modifier.width(12.dp))

            BasicTextField(
                value = uiState.topic,
                onValueChange = onTopicChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.secondary),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (uiState.topic.isEmpty()) {
                            Text(
                                text = "Topic",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                                    .copy(alpha = 0.65f),
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier.weight(1f),
            )

            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Edit Topic",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Select Emotion
        Text(
            text = "Select Your Emotion",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            emotionItems.forEachIndexed { index, emotion ->
                val domainEmotion = JournalEmotion.entries.getOrElse(index) { JournalEmotion.VERY_SAD }
                EmotionFaceItem(
                    emotion = emotion,
                    isSelected = index == selectedIndex,
                    onClick = { onEmotionSelect(domainEmotion) },
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Multi-Line Card
        Text(
            text = "Write Here to make a new Journal!!",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
        )

        JournalEditorBox(
            text = uiState.content,
            onTextChange = { updated ->
                if (updated.length <= MAX_JOURNAL_CHARS) {
                    onContentChange(updated)
                }
            },
            onShareClick = onShareToggleClick,
            onAddPhotoClick = onAddPhotoClick,
        )

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(24.dp))

        // Pill Button
        Button(
            onClick = onCreateJournalClick,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Text(
                text = "Create Journal",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun EmotionFaceItem(
    emotion: EmotionItem,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val haloColor = if (isSelected) emotion.color.copy(alpha = 0.25f) else Color.Transparent

    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .background(haloColor)
            .clickable { onClick() }
            .semantics { contentDescription = emotion.label },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = emotion.drawableRes),
            contentDescription = emotion.label,
            modifier = Modifier.size(64.dp)
        )
    }
}

@Composable
private fun JournalEditorBox(
    text: String,
    onTextChange: (String) -> Unit,
    onShareClick: () -> Unit,
    onAddPhotoClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 3.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f),
                shape = RoundedCornerShape(26.dp),
            )
            .padding(3.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
                .clip(RoundedCornerShape(23.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(23.dp),
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Multi-line Journal Text Input
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 23.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.secondary),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (text.isEmpty()) {
                            Text(
                                text = "Write your thoughts here...",
                                fontSize = 16.sp,
                                lineHeight = 23.sp,
                                color = MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                                    .copy(alpha = 0.45f),
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Embedded Bottom Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onShareClick() }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FileUpload,
                        contentDescription = "Sharing Options",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "sharing",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onAddPhotoClick() }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = "Add Photo",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add Photo",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${text.length}/$MAX_JOURNAL_CHARS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AnonymousSharingScreenPreview() {
    SafeTalkAppTheme {
        AnonymousSharingScreen(
            onBackClick = {},
            onCreateJournalClick = {},
        )
    }
}
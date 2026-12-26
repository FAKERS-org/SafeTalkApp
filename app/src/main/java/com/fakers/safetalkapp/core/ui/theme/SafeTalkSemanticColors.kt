package com.fakers.safetalkapp.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SemanticColorPair(
    val main: Color,
    val container: Color,
)

@Immutable
data class SafeTalkSemanticColors(
    val green: SemanticColorPair,
    val purple: SemanticColorPair,
    val orange: SemanticColorPair,
    val yellow: SemanticColorPair,
    val forestGreen: Color,
    val softSageBubble: Color,
)

val LightSemanticColors = SafeTalkSemanticColors(
    green = SemanticColorPair(
        main = SerenityGreen50,
        container = SerenityGreen10,
    ),
    purple = SemanticColorPair(
        main = GentlePurple50,
        container = GentlePurple10,
    ),
    orange = SemanticColorPair(
        main = EmpathyOrange40,
        container = EmpathyOrange10,
    ),
    yellow = SemanticColorPair(
        main = ZenYellow50,
        container = ZenYellow10,
    ),
    forestGreen = ForestGreen,
    softSageBubble = SoftSageBubble,
)

val DarkSemanticColors = SafeTalkSemanticColors(
    green = SemanticColorPair(
        main = Color(0xFFB4C982),
        container = Color(0xFF2B3322),
    ),
    purple = SemanticColorPair(
        main = Color(0xFFB3A4F5),
        container = Color(0xFF2D2740),
    ),
    orange = SemanticColorPair(
        main = Color(0xFFFF9B6E),
        container = Color(0xFF3C261D),
    ),
    yellow = SemanticColorPair(
        main = Color(0xFFFFDA6B),
        container = Color(0xFF38301B),
    ),
    forestGreen = Color(0xFFA7C77A),
    softSageBubble = Color(0xFF2A3224),
)

val LocalSemanticColors = staticCompositionLocalOf {
    SafeTalkSemanticColors(
        green = SemanticColorPair(Color.Unspecified, Color.Unspecified),
        purple = SemanticColorPair(Color.Unspecified, Color.Unspecified),
        orange = SemanticColorPair(Color.Unspecified, Color.Unspecified),
        yellow = SemanticColorPair(Color.Unspecified, Color.Unspecified),
        forestGreen = Color.Unspecified,
        softSageBubble = Color.Unspecified,
    )
}
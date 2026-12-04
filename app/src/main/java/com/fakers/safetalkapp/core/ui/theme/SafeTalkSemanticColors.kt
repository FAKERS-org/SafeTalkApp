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
)

val LocalSemanticColors = staticCompositionLocalOf {
    SafeTalkSemanticColors(
        green = SemanticColorPair(Color.Unspecified, Color.Unspecified),
        purple = SemanticColorPair(Color.Unspecified, Color.Unspecified),
        orange = SemanticColorPair(Color.Unspecified, Color.Unspecified),
        yellow = SemanticColorPair(Color.Unspecified, Color.Unspecified),
    )
}
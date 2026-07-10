package ru.sitebill.pressurediary.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.sitebill.pressurediary.ui.theme.PdCardShape

/**
 * The single surface style every screen builds cards from: white rounded
 * container with a soft shadow. Keep new screens on this instead of ad-hoc
 * Card/Surface usage so the app reads as one system.
 */
@Composable
fun PdCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = PdCardShape,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var cardModifier = modifier
        .shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.06f),
            spotColor = Color.Black.copy(alpha = 0.06f),
        )
        .clip(shape)
        .background(MaterialTheme.colorScheme.surface)

    if (onClick != null) {
        cardModifier = cardModifier.clickable(onClick = onClick)
    }

    Column(
        modifier = cardModifier.padding(contentPadding),
        content = content,
    )
}

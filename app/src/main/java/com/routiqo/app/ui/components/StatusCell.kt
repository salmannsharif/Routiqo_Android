package com.routiqo.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.routiqo.app.data.model.CompletionStatus
import com.routiqo.app.ui.theme.CompletedGreen

/**
 * A tappable cell representing the status of a task for a specific day.
 * Shows green for COMPLETED, theme-appropriate color for PENDING/NOT_COMPLETED.
 */
@Composable
fun StatusCell(
    status: CompletionStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Use theme-aware colors
    val pendingColor = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outline
    
    val backgroundColor by animateColorAsState(
        targetValue = when (status) {
            CompletionStatus.COMPLETED -> CompletedGreen
            else -> pendingColor
        },
        animationSpec = tween(durationMillis = 200),
        label = "cellColor"
    )

    val cellBorderColor = if (status == CompletionStatus.COMPLETED) {
        CompletedGreen
    } else {
        borderColor
    }

    Box(
        modifier = modifier
            .size(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .border(
                width = 1.5.dp,
                color = cellBorderColor,
                shape = RoundedCornerShape(6.dp)
            )
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple(bounded = true, color = CompletedGreen),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (status == CompletionStatus.COMPLETED) {
            Text(
                text = "✓",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

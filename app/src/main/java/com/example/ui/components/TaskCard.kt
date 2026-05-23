package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Task

@Composable
fun TaskCard(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // 1. Dynamic states for interactive scaling and ambient lighting
    val scaleTarget = if (isPressed) 0.97f else 1.0f
    val animScale by animateFloatAsState(
        targetValue = scaleTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "press_scale"
    )

    // Complete opacity-40 styling from the design directions
    val cardAlpha = if (task.isCompleted) 0.45f else 1.0f

    // Standard frosted glass container styles
    // bg-white/5 for regular, bg-white/2 for completed, brighter bg-white/12 on interactive press
    val glassBgAlpha = if (task.isCompleted) {
        0.02f
    } else if (isPressed) {
        0.12f
    } else {
        0.06f
    }

    // Border highlights representing the "rim-lighting" found in frosted glass designs
    val borderBrush = Brush.linearGradient(
        colors = if (task.isCompleted) {
            listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.01f))
        } else {
            listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.04f))
        }
    )

    val taskShape = RoundedCornerShape(24.dp) // Soft modern curves matching the rounded-[28px] style

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("task_item_card_${task.id}")
            .graphicsLayer {
                scaleX = animScale
                scaleY = animScale
                alpha = cardAlpha
            }
            .background(
                color = Color.White.copy(alpha = glassBgAlpha),
                shape = taskShape
            )
            .border(
                border = BorderStroke(1.dp, borderBrush),
                shape = taskShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null, // Custom scale press feedback replaces the default native grey ripple
                onClick = onToggle
            )
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Frosted Glass custom checkbox
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            color = if (task.isCompleted) Color(0xFF6366F1) else Color.Transparent, // Indigo check bg
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (task.isCompleted) Color(0xFF6366F1) else Color(0xFF64748B) // Sleek slate boundary
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onToggle()
                        }
                        .testTag("task_checkbox_${task.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (task.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed checkmark",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Detail texts with custom modern Slate typography
                Column {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (task.isCompleted) Color(0xFF94A3B8) else Color(0xFFF1F5F9),
                            textDecoration = if (task.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                        )
                    )
                    if (task.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (task.isCompleted) Color(0xFF64748B) else Color(0xFF94A3B8),
                                textDecoration = if (task.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                            )
                        )
                    }
                }
            }

            // Custom Glass Delete Trigger
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("task_delete_btn_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete task",
                    tint = if (task.isCompleted) Color(0xFF475569) else Color(0xFFF43F5E).copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.ExperimentalFoundationApi
import com.example.data.Task
import com.example.ui.components.TaskCard
import com.example.ui.viewmodel.SyncStatus
import com.example.ui.viewmodel.TaskViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TodoListScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.tasksState.collectAsStateWithLifecycle()
    val rawAccountId by viewModel.accountId.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()

    var showSyncDrawer by remember { mutableStateOf(false) }
    var showAddTaskSheet by remember { mutableStateOf(false) }

    // Input States for New Task
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskDesc by remember { mutableStateOf("") }
    var accountIdInput by remember { mutableStateOf(rawAccountId) }

    val focusManager = LocalFocusManager.current

    // Sync drawer toggle rotation animation
    val arrowRotation by animateFloatAsState(
        targetValue = if (showSyncDrawer) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "arrow_rot"
    )

    // Spinning refresh animation for sync status
    val infiniteTransition = rememberInfiniteTransition(label = "sync_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent, // Drawn behind dynamically via glowing mesh canvas
        bottomBar = {
            // High-fidelity Floating Premium Navigation Dock (Matching Design HTML Footer)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .width(220.dp)
                        .background(Color(0xFF0F172A).copy(alpha = 0.88f), shape = RoundedCornerShape(32.dp))
                        .border(
                            BorderStroke(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.12f)
                            ),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Task Lists Status Button
                    IconButton(
                        onClick = { /* Task list viewing mode default */ }
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Standard Task View",
                            tint = Color(0xFF6366F1), // Bright Active Indigo Accent
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Floating Action Button
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0xFF6366F1), shape = CircleShape)
                            .clickable { showAddTaskSheet = true }
                            .testTag("add_task_fab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Expand Task Creation Form",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Cloud Sync Menu Toggle Drawer
                    IconButton(
                        onClick = {
                            showSyncDrawer = !showSyncDrawer
                            if (showSyncDrawer) {
                                accountIdInput = rawAccountId
                            }
                        },
                        modifier = Modifier.testTag("sync_panel_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Sync Panel Options Menu",
                            tint = if (rawAccountId.isNotBlank()) Color.White else Color(0xFF64748B),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        // Glass Mesh Background Glows Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // Solid dark background backdrop
                    drawRect(color = Color(0xFF0F172A))

                    // Upper Left Glowing Sphere (Indigo-600 with 30% opacity)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF4F46E5).copy(alpha = 0.28f), Color.Transparent),
                            center = androidx.compose.ui.geometry.Offset(-size.width * 0.1f, -size.height * 0.1f),
                            radius = size.width * 0.9f
                        )
                    )

                    // Bottom Right Glowing Sphere (Blue-500 with 20% opacity)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF3B82F6).copy(alpha = 0.20f), Color.Transparent),
                            center = androidx.compose.ui.geometry.Offset(size.width * 1.1f, size.height * 1.0f),
                            radius = size.width * 0.9f
                        )
                    )
                }
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header Block
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Tasks",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.8).sp,
                                color = Color.White
                            )
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            val dotColor = if (rawAccountId.isNotBlank()) Color(0xFF34D399) else Color(0xFF94A3B8)
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(dotColor, shape = CircleShape)
                            )
                            Text(
                                text = if (rawAccountId.isNotBlank()) "Synced across devices" else "Working locally (No account link)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }

                    // Fast Sync Status Indicator Icon
                    val headerIcon = when (syncStatus) {
                        is SyncStatus.Syncing -> Icons.Default.Refresh
                        is SyncStatus.Success -> Icons.Default.Check
                        is SyncStatus.Error -> Icons.Default.Warning
                        else -> Icons.Default.Refresh
                    }

                    val iconTint = when (syncStatus) {
                        is SyncStatus.Syncing -> Color(0xFF3B82F6)
                        is SyncStatus.Success -> Color(0xFF34D399)
                        is SyncStatus.Error -> Color(0xFFEF4444)
                        else -> if (rawAccountId.isNotBlank()) Color.White else Color(0xFF64748B)
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.White.copy(alpha = 0.08f), shape = CircleShape)
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), shape = CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (rawAccountId.isNotBlank()) {
                                    viewModel.triggerSync()
                                } else {
                                    showSyncDrawer = !showSyncDrawer
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = headerIcon,
                            contentDescription = "Sync profile status trigger",
                            tint = iconTint,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(if (syncStatus is SyncStatus.Syncing) spinAngle else 0f)
                        )
                    }
                }

                // Collapsible Transparent Sync Configuration Tray (Glass Panel)
                AnimatedVisibility(
                    visible = showSyncDrawer,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 16.dp)
                            .background(Color(0xFF1E293B).copy(alpha = 0.45f), shape = RoundedCornerShape(24.dp))
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), shape = RoundedCornerShape(24.dp))
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Cloud Sync Profile",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Link multiple devices instantly using any custom private workspace code.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8)),
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = accountIdInput,
                                onValueChange = { accountIdInput = it },
                                placeholder = { Text("e.g. personal-room", color = Color(0xFF64748B)) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF6366F1),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                    focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.1f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("account_id_input"),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = {
                                    viewModel.setAccountId(accountIdInput)
                                    focusManager.clearFocus()
                                })
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            // High-contrast indigo connect button
                            Box(
                                modifier = Modifier
                                    .height(52.dp)
                                    .background(
                                        Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF4F46E5))),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.setAccountId(accountIdInput)
                                        focusManager.clearFocus()
                                    }
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Connect",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val statusColor = when (syncStatus) {
                                is SyncStatus.Syncing -> Color(0xFF60A5FA)
                                is SyncStatus.Success -> Color(0xFF34D399)
                                is SyncStatus.Error -> Color(0xFFF87171)
                                else -> if (rawAccountId.isBlank()) Color(0xFF64748B) else Color(0xFF34D399)
                            }
                            val statusText = when (val status = syncStatus) {
                                is SyncStatus.Idle -> if (rawAccountId.isBlank()) "Offline - Local Only" else "Connected"
                                is SyncStatus.Syncing -> "Syncing data..."
                                is SyncStatus.Success -> "Database is up to date"
                                is SyncStatus.Error -> "Offline: ${status.message}"
                            }

                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(statusColor, shape = CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodySmall.copy(color = statusColor),
                                fontWeight = FontWeight.Medium
                            )

                            if (rawAccountId.isNotBlank()) {
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "Disconnect",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFF43F5E),
                                    modifier = Modifier
                                        .clickable {
                                            viewModel.setAccountId("")
                                            accountIdInput = ""
                                        }
                                        .testTag("disconnect_sync")
                                )
                            }
                        }
                    }
                }

                // Task Lists / Content Panel
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (tasks.isEmpty()) {
                        // Ambient Glass inspired Empty Workspace view
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 40.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .graphicsLayer { rotationZ = -4f }
                                    .background(Color.White.copy(alpha = 0.05f), shape = RoundedCornerShape(24.dp))
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), shape = RoundedCornerShape(24.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Standard Empty Checkmark Indicator",
                                    tint = Color(0xFF6366F1),
                                    modifier = Modifier.size(42.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "Cleared Glass Slate",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "All targets completed. Tap the glowing circle below to mold a new focused task.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF94A3B8)),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Responsive tasks feed, letting the canvas graphics render seamlessly behind
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("tasks_lazy_column"),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 120.dp)
                        ) {
                            items(
                                items = tasks,
                                key = { it.id }
                            ) { task ->
                                TaskCard(
                                    task = task,
                                    onToggle = { viewModel.toggleTaskCompletion(task) },
                                    onDelete = { viewModel.removeTask(task) },
                                    modifier = Modifier.animateItem() // Clean spring entry slide animations
                                )
                            }
                        }
                    }

                    // Frosted Glass overlays standard animated creation modal
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showAddTaskSheet,
                        enter = slideInVertically(
                            initialOffsetY = { height -> height },
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                        ) + fadeIn(),
                        exit = slideOutVertically(
                            targetOffsetY = { height -> height },
                            animationSpec = spring(stiffness = Spring.StiffnessMedium)
                        ) + fadeOut(),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0F172A).copy(alpha = 0.96f), shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                                .border(
                                    BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                                )
                                .padding(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Create Task Target",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                                IconButton(onClick = { showAddTaskSheet = false }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss input window",
                                        tint = Color.White.copy(alpha = 0.6f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Action Title text-field
                            OutlinedTextField(
                                value = newTaskTitle,
                                onValueChange = { newTaskTitle = it },
                                label = { Text("Task Heading") },
                                placeholder = { Text("Enter goal...", color = Color(0xFF64748B)) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("new_task_title_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF6366F1),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                    focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.1f),
                                    focusedLabelColor = Color(0xFF6366F1),
                                    unfocusedLabelColor = Color(0xFF94A3B8)
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Action optional description
                            OutlinedTextField(
                                value = newTaskDesc,
                                onValueChange = { newTaskDesc = it },
                                label = { Text("Details (Optional)") },
                                placeholder = { Text("Add specific coordinates details...", color = Color(0xFF64748B)) },
                                singleLine = false,
                                maxLines = 3,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("new_task_desc_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF6366F1),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                    focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.1f),
                                    focusedLabelColor = Color(0xFF6366F1),
                                    unfocusedLabelColor = Color(0xFF94A3B8)
                                )
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // High-contrast mold action button
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .background(
                                        Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF4F46E5))),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        if (newTaskTitle.isNotBlank()) {
                                            viewModel.addTask(newTaskTitle, newTaskDesc)
                                            newTaskTitle = ""
                                            newTaskDesc = ""
                                            showAddTaskSheet = false
                                            focusManager.clearFocus()
                                        }
                                    }
                                    .testTag("save_task_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Add Task to Workspace",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

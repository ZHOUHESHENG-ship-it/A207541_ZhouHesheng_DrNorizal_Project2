package com.example.a207541_zhouhesheng_drnorizal_project1

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 7 个页面的路由枚举（已新增 WellnessTip 与 SensorStep）
enum class HealthScreen(val title: String) {
    Dashboard("SDG 3 Health Dashboard"),
    LogActivity("Log New Activity"),
    Calculator("Wellness Calculator"),
    HistoryList("Activity History List"),
    RecordDetail("Record & Goal Details"),
    WellnessTip("Wellness Tip (API)"),
    SensorStep("Step Sensor")
}

// ================= SCREEN 1: HOME MENU (DASHBOARD) =================
@Composable
fun DashboardScreen(
    uiState: HealthUiState,
    onToggleExpand: () -> Unit,
    onNavigateToLog: () -> Unit,
    onNavigateToCalculator: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 顶部用户信息栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Hello, ${uiState.userName}!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Matric No: ${uiState.matricNo} | ${uiState.sdgTag}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
            )
        }

        // 可折叠步数卡片（保留 Lab 4 核心设计）
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily Step Goal",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${uiState.currentSteps} / ${uiState.stepGoal}",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onToggleExpand) {
                        Text(
                            text = if (uiState.isCardExpanded) "▲" else "▼",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 16.sp
                        )
                    }
                }

                Text(
                    text = "🔥 ${uiState.caloriesBurned} kcal burned | 💧 ${String.format("%.1f", uiState.waterIntake)} / ${uiState.targetWater} L",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                if (uiState.isCardExpanded) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Active Time: ${uiState.activeMinutes} mins\n• Distance: ${uiState.distanceKm} km\n• Logged Activities: ${uiState.activityLogs.size} items",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // 导航菜单按钮区
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Button(
            onClick = onNavigateToLog,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("1. Log Activity & Water (Form Input)")
        }

        Button(
            onClick = onNavigateToCalculator,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("2. Wellness Score Calculator")
        }

        OutlinedButton(
            onClick = onNavigateToHistory,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("3. View Shared Activity List (${uiState.activityLogs.size})")
        }
    }
}

// ================= SCREEN 2: FORM INPUT =================
@Composable
fun LogActivityScreen(
    onSaveRecord: (String, Float, Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activityInput by remember { mutableStateOf("") }
    var waterInput by remember { mutableStateOf("") }
    var stepsInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Add New Health Record",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Data entered here updates the shared ViewModel across all screens.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.secondary
        )

        OutlinedTextField(
            value = activityInput,
            onValueChange = { activityInput = it },
            label = { Text("Activity Name (e.g., Evening Run)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = waterInput,
            onValueChange = { waterInput = it },
            label = { Text("Water Intake Added in Liters (e.g., 0.5)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        OutlinedTextField(
            value = stepsInput,
            onValueChange = { stepsInput = it },
            label = { Text("Steps Added (e.g., 1500)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val water = waterInput.toFloatOrNull() ?: 0f
                val steps = stepsInput.toIntOrNull() ?: 0
                onSaveRecord(activityInput, water, steps)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit & View Wellness Calculation")
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}

// ================= SCREEN 3: CALCULATION / PROCESSING =================
@Composable
fun CalculatorScreen(
    uiState: HealthUiState,
    onUpdateGoal: (Int) -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var goalInput by remember { mutableStateOf(uiState.stepGoal.toString()) }

    // 实时计算逻辑
    val stepPercentage = ((uiState.currentSteps.toFloat() / uiState.stepGoal) * 100).toInt().coerceIn(0, 100)
    val waterPercentage = ((uiState.waterIntake / uiState.targetWater) * 100).toInt().coerceIn(0, 100)
    val overallWellnessScore = (stepPercentage + waterPercentage) / 2
    val wellnessStatus = when {
        overallWellnessScore >= 80 -> "🌟 Excellent (SDG 3 Goal Achieved!)"
        overallWellnessScore >= 50 -> "👍 Good Progress (Keep Moving!)"
        else -> "⚠️ Needs Attention (Drink Water & Walk More)"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Real-Time Health Processing",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Overall Wellness Score: $overallWellnessScore / 100",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = wellnessStatus, fontSize = 14.sp, fontWeight = FontWeight.Medium)

                HorizontalDivider()

                Text(text = "🏃 Steps Completion: $stepPercentage% (${uiState.currentSteps}/${uiState.stepGoal})")
                LinearProgressIndicator(
                    progress = { stepPercentage / 100f },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "💧 Hydration Completion: $waterPercentage% (${String.format("%.1f", uiState.waterIntake)}/${uiState.targetWater} L)")
                LinearProgressIndicator(
                    progress = { waterPercentage / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 允许动态调整步数目标并重新计算
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = goalInput,
                onValueChange = { goalInput = it },
                label = { Text("Adjust Daily Step Goal") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Button(onClick = {
                val parsed = goalInput.toIntOrNull() ?: uiState.stepGoal
                onUpdateGoal(parsed)
            }) {
                Text("Recalculate")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onNavigateToHistory,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Next: View Activity History List")
        }
    }
}

// ================= SCREEN 4: SUMMARY LIST =================
@Composable
fun HistoryListScreen(
    uiState: HealthUiState,
    onSelectLog: (HealthLog) -> Unit,
    onNavigateToLog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Shared Activity Logs (${uiState.activityLogs.size})",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Tap any item below to inspect full details.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.secondary
        )

        if (uiState.activityLogs.isEmpty()) {
            Text(
                text = "No records yet. Add an activity to see shared state updates!",
                modifier = Modifier.padding(vertical = 24.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.activityLogs) { log ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLog(log) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "#${log.id} ${log.activityName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "+${log.stepsAdded} steps | +${log.waterAdded} L water",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(text = "View >", fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        Button(
            onClick = onNavigateToLog,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Add Another Activity")
        }
    }
}

// ================= SCREEN 5: ITEM DETAIL / PROFILE =================
@Composable
fun RecordDetailScreen(
    uiState: HealthUiState,
    onResetData: () -> Unit,
    onBackToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selected = uiState.selectedLog

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Selected Item & SDG 3 Profile",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        // 展示在 Screen 4 点击的那一条记录的详情
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "📋 Activity Record Details", fontWeight = FontWeight.Bold)
                if (selected != null) {
                    Text(text = "• Record ID: #${selected.id}")
                    Text(text = "• Activity: ${selected.activityName}")
                    Text(text = "• Steps Logged: ${selected.stepsAdded} steps")
                    Text(text = "• Water Logged: ${selected.waterAdded} L")
                    Text(text = "• Estimated Burn: ${selected.caloriesBurned} kcal")
                } else {
                    Text(text = "No specific item selected.")
                }
            }
        }

        // 展示 SDG 3 个人目标配置（保留 Lab 4 设计）
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "🎯 Student SDG 3 Profile", fontWeight = FontWeight.Bold)
                Text(text = "• Student: ${uiState.userName} (${uiState.matricNo})")
                Text(text = "• Daily Step Target: ${uiState.stepGoal} steps")
                Text(text = "• Daily Water Target: ${uiState.targetWater} L")
                Text(text = "• Alignment: ${uiState.sdgTag} Good Health and Well-being")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            onClick = onResetData,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset Today's Logs")
        }

        Button(
            onClick = onBackToDashboard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Home Dashboard")
        }
    }
}
package com.example.a207541_zhouhesheng_drnorizal_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a207541_zhouhesheng_drnorizal_project1.ui.theme.A207541_ZHOUHESHENG_DrNorizal_Project1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A207541_ZHOUHESHENG_DrNorizal_Project1Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HealthApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthApp(
    viewModel: HealthViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = HealthScreen.valueOf(
        backStackEntry?.destination?.route ?: HealthScreen.Dashboard.name
    )
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentScreen.title) },
                navigationIcon = {
                    if (navController.previousBackStackEntry != null) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    // 顶栏直接提供第 6 页（API）和第 7 页（传感器）入口，无需改原有 Dashboard
                    if (currentScreen == HealthScreen.Dashboard) {
                        TextButton(onClick = { navController.navigate(HealthScreen.WellnessTip.name) }) {
                            Text("API Tip")
                        }
                        TextButton(onClick = { navController.navigate(HealthScreen.SensorStep.name) }) {
                            Text("Sensor")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HealthScreen.Dashboard.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Screen 1: Home Menu
            composable(route = HealthScreen.Dashboard.name) {
                DashboardScreen(
                    uiState = uiState,
                    onToggleExpand = { viewModel.toggleCardExpansion() },
                    onNavigateToLog = { navController.navigate(HealthScreen.LogActivity.name) },
                    onNavigateToCalculator = { navController.navigate(HealthScreen.Calculator.name) },
                    onNavigateToHistory = { navController.navigate(HealthScreen.HistoryList.name) }
                )
            }
            // Screen 2: Form Input
            composable(route = HealthScreen.LogActivity.name) {
                LogActivityScreen(
                    onSaveRecord = { name, water, steps ->
                        viewModel.addHealthRecord(name, water, steps)
                        navController.navigate(HealthScreen.Calculator.name)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            // Screen 3: Calculation / Processing
            composable(route = HealthScreen.Calculator.name) {
                CalculatorScreen(
                    uiState = uiState,
                    onUpdateGoal = { newGoal -> viewModel.updateStepGoal(newGoal) },
                    onNavigateToHistory = { navController.navigate(HealthScreen.HistoryList.name) }
                )
            }
            // Screen 4: Summary List
            composable(route = HealthScreen.HistoryList.name) {
                HistoryListScreen(
                    uiState = uiState,
                    onSelectLog = { log ->
                        viewModel.selectLog(log)
                        navController.navigate(HealthScreen.RecordDetail.name)
                    },
                    onNavigateToLog = { navController.navigate(HealthScreen.LogActivity.name) }
                )
            }
            // Screen 5: Item Detail / Profile
            composable(route = HealthScreen.RecordDetail.name) {
                RecordDetailScreen(
                    uiState = uiState,
                    onResetData = { viewModel.resetDailyData() },
                    onBackToDashboard = {
                        navController.popBackStack(HealthScreen.Dashboard.name, inclusive = false)
                    }
                )
            }
            // Screen 6: Web REST API (Retrofit)
            composable(route = HealthScreen.WellnessTip.name) {
                WellnessTipScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            // Screen 7: Hardware Sensor (Accelerometer)
            composable(route = HealthScreen.SensorStep.name) {
                SensorStepScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
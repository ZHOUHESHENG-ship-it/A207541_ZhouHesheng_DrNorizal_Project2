package com.example.a207541_zhouhesheng_drnorizal_project1

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HealthViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = HealthDatabase.getDatabase(application).healthDao()

    private val _uiState = MutableStateFlow(HealthUiState())
    val uiState: StateFlow<HealthUiState> = _uiState.asStateFlow()

    init {
        // App 启动时自动从 Room 本地数据库读取所有记录并汇总
        viewModelScope.launch {
            dao.getAllLogs().collect { entities ->
                val logs = entities.map { entity ->
                    HealthLog(
                        id = entity.id,
                        activityName = entity.activityName,
                        waterAdded = entity.waterAdded,
                        stepsAdded = entity.stepsAdded,
                        caloriesBurned = entity.caloriesBurned
                    )
                }
                val totalWater = logs.sumOf { it.waterAdded.toDouble() }.toFloat()
                val totalSteps = logs.sumOf { it.stepsAdded }
                val totalCalories = logs.sumOf { it.caloriesBurned }

                _uiState.update { currentState ->
                    currentState.copy(
                        waterIntake = totalWater,
                        currentSteps = totalSteps,
                        caloriesBurned = totalCalories,
                        activityLogs = logs,
                        selectedLog = logs.firstOrNull() ?: currentState.selectedLog
                    )
                }
            }
        }
    }

    // 在 Screen 2 表单提交时调用：同时写入 Room 本地数据库 + 同步到 Firebase Firestore 云端
    fun addHealthRecord(activityName: String, waterAmount: Float, stepsAmount: Int) {
        val calculatedCalories = (stepsAmount / 25)
        val safeName = activityName.ifBlank { "Daily Hydration & Walk" }

        // 1. 写入 Room 本地数据库（UI 会通过 Flow 自动刷新）
        viewModelScope.launch {
            dao.insertLog(
                HealthLogEntity(
                    activityName = safeName,
                    waterAdded = waterAmount,
                    stepsAdded = stepsAmount,
                    caloriesBurned = calculatedCalories
                )
            )
        }

        // 2. 同步到 Firebase Firestore 云端集合 "health_logs"
        try {
            val cloudData = hashMapOf(
                "activityName" to safeName,
                "waterAdded" to waterAmount,
                "stepsAdded" to stepsAmount,
                "caloriesBurned" to calculatedCalories,
                "timestamp" to System.currentTimeMillis()
            )
            FirebaseFirestore.getInstance()
                .collection("health_logs")
                .add(cloudData)
                .addOnSuccessListener { doc ->
                    Log.d("Firestore", "Uploaded record ID: ${doc.id}")
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Upload failed", e)
                }
        } catch (e: Exception) {
            Log.e("Firestore", "Firebase not initialized yet", e)
        }
    }

    // 在 Screen 4 点击某条记录时调用：保存选中项供 Screen 5 展示
    fun selectLog(log: HealthLog) {
        _uiState.update { currentState ->
            currentState.copy(selectedLog = log)
        }
    }

    fun toggleCardExpansion() {
        _uiState.update { currentState ->
            currentState.copy(isCardExpanded = !currentState.isCardExpanded)
        }
    }

    fun updateStepGoal(newGoal: Int) {
        if (newGoal > 0) {
            _uiState.update { currentState ->
                currentState.copy(stepGoal = newGoal)
            }
        }
    }

    fun resetDailyData() {
        viewModelScope.launch {
            dao.clearAllLogs()
        }
    }
}
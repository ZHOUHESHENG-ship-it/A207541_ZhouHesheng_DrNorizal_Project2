package com.example.a207541_zhouhesheng_drnorizal_project1

// 单条健康记录的数据模型（用于在 Screen 2 添加，Screen 4 列表显示，Screen 5 查看详情）
data class HealthLog(
    val id: Int,
    val activityName: String,
    val waterAdded: Float,
    val stepsAdded: Int,
    val caloriesBurned: Int
)

data class HealthUiState(
    val userName: String = "Alex", // 建议改成你自己的名字
    val matricNo: String = "A207541",
    val sdgTag: String = "SDG 3",
    val currentSteps: Int = 8450,
    val stepGoal: Int = 10000,
    val caloriesBurned: Int = 350,
    val activeMinutes: Int = 45,
    val distanceKm: Float = 5.8f,
    val pace: String = "8'20\"",
    val waterIntake: Float = 1.8f,
    val targetWater: Float = 2.5f,
    val isCardExpanded: Boolean = false,
    // 共享的活动记录列表（初始自带 1 条示例数据）
    val activityLogs: List<HealthLog> = listOf(
        HealthLog(
            id = 1,
            activityName = "Morning Campus Walk",
            waterAdded = 0.5f,
            stepsAdded = 2500,
            caloriesBurned = 100
        )
    ),
    // 当前在列表中被点击选中的记录（供 Screen 5 详情页展示）
    val selectedLog: HealthLog? = null
)
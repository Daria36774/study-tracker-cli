package model

data class StudyTask(
    val id: Int,
    val title: String,
    val subject: String,
    val estimatedMinutes: Int,
    val priority: Priority,
    var status: TaskStatus = TaskStatus.TODO
)
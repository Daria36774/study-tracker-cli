package service


import model.Priority
import model.StudyTask
import model.TaskStatus
import repository.TaskRepository

class TaskService(
    private val repository: TaskRepository
) {

    private var nextId =
        (repository.findAll().maxOfOrNull { task -> task.id } ?: 0) + 1

    fun createTask(
        title: String,
        subject: String,
        estimatedMinutes: Int,
        priority: Priority
    ): StudyTask {
        require(title.isNotBlank()) {
            "Title must not be blank."
        }

        require(subject.isNotBlank()) {
            "Subject must not be blank."
        }

        require(estimatedMinutes > 0) {
            "Estimated duration must be greater than zero."
        }

        val task = StudyTask(
            id = nextId++,
            title = title.trim(),
            subject = subject.trim(),
            estimatedMinutes = estimatedMinutes,
            priority = priority
        )

        repository.add(task)
        return task
    }

    fun getAllTasks(): List<StudyTask> {
        return repository.findAll()
    }

    fun completeTask(id: Int): Boolean {
        return repository.updateStatus(
            id = id,
            newStatus = TaskStatus.COMPLETED
        )
    }

    fun deleteTask(id: Int): Boolean {
        return repository.deleteById(id)
    }

    fun completionPercentage(): Double {
        val tasks = repository.findAll()

        if (tasks.isEmpty()) {
            return 0.0
        }

        val completedTasks = tasks.count {
            it.status == TaskStatus.COMPLETED
        }

        return completedTasks.toDouble() / tasks.size * 100
    }

    fun totalEstimatedMinutes(): Int {
        return repository.findAll().sumOf {
            it.estimatedMinutes
        }
    }

    fun getTasksByPriority(priority: Priority): List<StudyTask> {
        return repository.findAll()
            .filter { task -> task.priority == priority }
    }

    fun getTasksBySubject(subject: String): List<StudyTask> {
        return repository.findAll()
            .filter { task ->
                task.subject.equals(
                    other = subject.trim(),
                    ignoreCase = true
                )
            }
    }

    fun getTasksByStatus(status: TaskStatus): List<StudyTask> {
        return repository.findAll()
            .filter { task -> task.status == status }
    }
}


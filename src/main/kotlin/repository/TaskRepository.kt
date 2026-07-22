package repository

import model.StudyTask
import model.TaskStatus

class TaskRepository {

    private val tasks = mutableListOf<StudyTask>()

    fun add(task: StudyTask) {
        tasks.add(task)
    }

    fun findAll(): List<StudyTask> {
        return tasks.toList()
    }

    fun findById(id: Int): StudyTask? {
        return tasks.find { it.id == id }
    }

    fun deleteById(id: Int): Boolean {
        return tasks.removeIf { it.id == id }
    }

    fun updateStatus(id: Int, newStatus: TaskStatus): Boolean {
        val task = findById(id) ?: return false

        task.status = newStatus
        return true
    }

    fun addAll(newTasks: List<StudyTask>) {
        tasks.addAll(newTasks)
    }
}
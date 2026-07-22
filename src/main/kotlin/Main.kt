package studytracker

import model.Priority
import repository.TaskRepository
import service.TaskService

fun main() {
    val repository = TaskRepository()
    val service = TaskService(repository)

    while (true) {
        printMenu()

        when (readln().trim()) {
            "1" -> addTask(service)
            "2" -> listTasks(service)
            "3" -> completeTask(service)
            "4" -> deleteTask(service)
            "5" -> showStatistics(service)
            "0" -> {
                println("Goodbye!")
                return
            }

            else -> println("Invalid option.")
        }
    }
}

private fun printMenu() {
    println()
    println("=== Study Tracker ===")
    println("1. Add task")
    println("2. List tasks")
    println("3. Complete task")
    println("4. Delete task")
    println("5. Show statistics")
    println("0. Exit")
    print("Choose an option: ")
}

private fun addTask(service: TaskService) {
    try {
        print("Title: ")
        val title = readln()

        print("Subject: ")
        val subject = readln()

        print("Estimated minutes: ")
        val estimatedMinutes = readln().toInt()

        print("Priority (LOW, MEDIUM, HIGH): ")
        val priority = Priority.valueOf(
            readln().trim().uppercase()
        )

        val task = service.createTask(
            title = title,
            subject = subject,
            estimatedMinutes = estimatedMinutes,
            priority = priority
        )

        println("Task created with ID ${task.id}.")
    } catch (exception: NumberFormatException) {
        println("Minutes must be a valid integer.")
    } catch (exception: IllegalArgumentException) {
        println("Invalid data: ${exception.message}")
    }
}


private fun listTasks(service: TaskService) {
    val tasks = service.getAllTasks()

    if (tasks.isEmpty()) {
        println("No tasks available.")
        return
    }

    tasks.forEach { task ->
        println(
            "[${task.id}] ${task.title} | " +
                    "${task.subject} | " +
                    "${task.estimatedMinutes} min | " +
                    "${task.priority} | " +
                    task.status
        )
    }
}

private fun completeTask(service: TaskService) {
    print("Task ID: ")
    val id = readln().toIntOrNull()

    if (id == null) {
        println("Invalid ID.")
        return
    }

    val updated = service.completeTask(id)

    if (updated) {
        println("Task marked as completed.")
    } else {
        println("Task not found.")
    }
}

private fun deleteTask(service: TaskService) {
    print("Task ID: ")
    val id = readln().toIntOrNull()

    if (id == null) {
        println("Invalid ID.")
        return
    }

    val deleted = service.deleteTask(id)

    if (deleted) {
        println("Task deleted.")
    } else {
        println("Task not found.")
    }
}

private fun showStatistics(service: TaskService) {
    val percentage = service.completionPercentage()
    val totalMinutes = service.totalEstimatedMinutes()

    println("Completion: %.2f%%".format(percentage))
    println("Total estimated time: $totalMinutes minutes")
}
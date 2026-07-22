package studytracker

import model.Priority
import model.StudyTask
import model.TaskStatus
import repository.TaskRepository
import service.TaskService
import storage.TaskFileStorage

fun main() {
    val storage = TaskFileStorage()
    val repository = TaskRepository()

    val savedTasks = storage.load()
    repository.addAll(savedTasks)

    val service = TaskService(repository)

    println("Loaded ${savedTasks.size} saved tasks.")

    while (true) {
        printMenu()

        when (readln().trim()) {
            "1" -> {
                addTask(service)
                storage.save(service.getAllTasks())
            }

            "2" -> listTasks(service)

            "3" -> {
                completeTask(service)
                storage.save(service.getAllTasks())
            }

            "4" -> {
                deleteTask(service)
                storage.save(service.getAllTasks())
            }

            "5" -> showStatistics(service)

            "6" -> filterTasks(service)

            "0" -> {
                storage.save(service.getAllTasks())
                println("Tasks saved.")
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
    println("6. Filter tasks")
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


private fun filterTasks(service: TaskService) {
    println()
    println("=== Filter Tasks ===")
    println("1. Filter by priority")
    println("2. Filter by subject")
    println("3. Filter by status")
    print("Choose filter: ")

    when (readln().trim()) {
        "1" -> filterByPriority(service)
        "2" -> filterBySubject(service)
        "3" -> filterByStatus(service)
        else -> println("Invalid filter option.")
    }
}

private fun filterByPriority(service: TaskService) {
    print("Priority (LOW, MEDIUM, HIGH): ")

    val priority = try {
        Priority.valueOf(
            readln().trim().uppercase()
        )
    } catch (exception: IllegalArgumentException) {
        println("Invalid priority.")
        return
    }

    val filteredTasks = service.getTasksByPriority(priority)

    printTasks(filteredTasks)
}

private fun filterBySubject(service: TaskService) {
    print("Subject: ")
    val subject = readln().trim()

    if (subject.isBlank()) {
        println("Subject must not be blank.")
        return
    }

    val filteredTasks = service.getTasksBySubject(subject)

    printTasks(filteredTasks)
}

private fun filterByStatus(service: TaskService) {
    println("Available statuses:")
    println("TODO")
    println("IN_PROGRESS")
    println("COMPLETED")
    print("Status: ")

    val status = try {
        TaskStatus.valueOf(
            readln().trim().uppercase()
        )
    } catch (exception: IllegalArgumentException) {
        println("Invalid status.")
        return
    }

    val filteredTasks = service.getTasksByStatus(status)

    printTasks(filteredTasks)
}

private fun printTasks(tasks: List<StudyTask>) {
    if (tasks.isEmpty()) {
        println("No matching tasks found.")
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
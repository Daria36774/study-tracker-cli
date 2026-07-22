package storage

import java.io.File
import model.Priority
import model.StudyTask
import model.TaskStatus

class TaskFileStorage(
    fileName: String = "tasks.txt"
) {
    private val file = File(fileName)

    fun save(tasks: List<StudyTask>) {
        file.printWriter().use { writer ->
            tasks.forEach { task ->
                writer.println(taskToLine(task))
            }
        }
    }

    fun load(): List<StudyTask> {
        if (!file.exists()) {
            return emptyList()
        }

        return file.readLines()
            .mapNotNull { line -> lineToTask(line) }
    }

    private fun taskToLine(task: StudyTask): String {
        return listOf(
            task.id,
            sanitize(task.title),
            sanitize(task.subject),
            task.estimatedMinutes,
            task.priority,
            task.status
        ).joinToString("|")
    }

    private fun lineToTask(line: String): StudyTask? {
        val parts = line.split("|")

        if (parts.size != 6) {
            return null
        }

        val id = parts[0].toIntOrNull()
            ?: return null

        val estimatedMinutes = parts[3].toIntOrNull()
            ?: return null

        val priority = runCatching {
            Priority.valueOf(parts[4])
        }.getOrNull() ?: return null

        val status = runCatching {
            TaskStatus.valueOf(parts[5])
        }.getOrNull() ?: return null

        return StudyTask(
            id = id,
            title = parts[1],
            subject = parts[2],
            estimatedMinutes = estimatedMinutes,
            priority = priority,
            status = status
        )
    }

    private fun sanitize(value: String): String {
        return value.replace("|", " ")
    }
}

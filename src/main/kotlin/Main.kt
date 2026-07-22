
import model.Priority
import model.StudyTask

fun main() {
    val task = StudyTask(
        id = 1,
        title = "Learn Kotlin collections",
        subject = "Kotlin",
        estimatedMinutes = 60,
        priority = Priority.HIGH
    )

    println(task)
}
package com.pix6dwsx

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.request.*        // для call.receiveParameters()
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {

        get("/") {
            call.respondText("OK", ContentType.Text.Plain)
        }

        // Раздача формы: src/main/resources/task-ui/task-form.html
        staticResources("/task-ui", "task-ui")

        route("/tasks") {

            // GET /tasks — таблица всех задач
            get {
                val tasks = TaskRepository.allTasks()
                call.respondText(
                    text = tasks.tasksAsTable(),
                    contentType = ContentType.Text.Html
                )
            }

            // GET /tasks/byPriority/{priority?}
            get("/byPriority/{priority?}") {
                val p = call.parameters["priority"]
                    ?: return@get call.respond(HttpStatusCode.BadRequest)

                try {
                    val priority = Priority.valueOf(p)
                    val tasks = TaskRepository.tasksByPriority(priority)
                    if (tasks.isEmpty()) return@get call.respond(HttpStatusCode.NotFound)

                    call.respondText(
                        text = tasks.tasksAsTable(),
                        contentType = ContentType.Text.Html
                    )
                } catch (_: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest)
                }
            }

            // GET /tasks/byName/{taskName}
            get("/byName/{taskName}") {
                val name = call.parameters["taskName"]
                    ?: return@get call.respond(HttpStatusCode.BadRequest)

                val task = TaskRepository.taskByName(name)
                    ?: return@get call.respond(HttpStatusCode.NotFound)

                call.respondText(
                    text = listOf(task).tasksAsTable(),
                    contentType = ContentType.Text.Html
                )
            }

            // POST /tasks — приём формы application/x-www-form-urlencoded
            post {
                val form = call.receiveParameters()

                val name = form["name"].orEmpty()
                val desc = form["description"].orEmpty()
                val prio = form["priority"].orEmpty()

                if (name.isBlank()  || desc.isBlank()  || prio.isBlank()) {
                    return@post call.respond(HttpStatusCode.BadRequest)
                }

                try {
                    val priority = Priority.valueOf(prio)

                    TaskRepository.addTask(
                        Task(
                            name = name,
                            description = desc,
                            priority = priority
                        )
                    )

                    call.respond(HttpStatusCode.NoContent) // 204
                } catch (_: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest)
                } catch (_: IllegalStateException) {
                    call.respond(HttpStatusCode.BadRequest)
                }
            }
        }
    }
}
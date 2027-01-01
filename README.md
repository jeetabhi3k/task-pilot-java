# TaskPilot (Zero-Dependency Java 21 Web App Pilot)

A clean, runnable **Java 21** web application using the JDK's built-in `HttpServer` (no Maven or external libraries required). Exposes a REST JSON API for task tracking and serves a responsive web UI right from `http://localhost:8080`.

## API Endpoints

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/health` | Health check |
| `GET` | `/api/tasks?status=&priority=` | List / filter tasks |
| `POST` | `/api/tasks` | Create task (`{"title":"...","priority":"HIGH"}`) |
| `PATCH` | `/api/tasks/{id}` | Update title, priority, or status (`TODO` / `IN_PROGRESS` / `DONE`) |
| `DELETE` | `/api/tasks/{id}` | Delete a task |

## Run Locally (Only JDK 21 Required)
```bash
javac -d out $(find src -name '*.java')
java -cp out com.abhijeet.taskpilot.TaskPilotApp
```
Open `http://localhost:8080`.

## Next Learning Steps
- Persist tasks to JSON file or MySQL via JDBC
- Add basic unit tests for `TaskStore` and `JsonUtil`
- Rebuild the same API in Spring Boot to compare pure JDK vs. framework ergonomics

## License
MIT

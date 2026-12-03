# SuDu Notes Backend

The Spring Boot API stores text notes in MySQL. Flyway creates the schema when the API starts. [Companion Vue and Bootstrap frontend](https://github.com/LeeJTing/sudu-notes-frontend)

## Run with Docker Compose

Clone both repositories side by side, then start the stack.

```sh
git clone https://github.com/LeeJTing/sudu-notes-backend.git
git clone https://github.com/LeeJTing/sudu-notes-frontend.git
cd sudu-notes-backend
docker compose up --build -d
docker compose logs -f backend
```

Once the backend log shows that Spring Boot has started, open [the notes app](http://localhost:8080). The frontend proxies `/api` to the backend. Only the frontend is published to the host, bound to loopback.

`docker compose down` stops the services. The named MySQL volume keeps saved notes across restarts. Use a `.env` in this checkout to set `WEB_PORT` if port 8080 is occupied or `FRONTEND_DIR` if the frontend is elsewhere. Compose supplies local-only database passwords on the first startup. A hosted deployment supplies its own database credentials.

## API

Send JSON with `title` and `content` for create and update. The title is required and limited to 120 characters. Content is required and limited to 10,000 characters. Successful note responses include `id`, `title`, `content`, `createdAt`, and `updatedAt`.

| Method | Path | Success |
| --- | --- | --- |
| GET | `/api/notes` | 200 with notes ordered by most recent update |
| GET | `/api/notes/{id}` | 200 with one note |
| POST | `/api/notes` | 201 with the created note and its Location header |
| PUT | `/api/notes/{id}` | 200 with the updated note |
| DELETE | `/api/notes/{id}` | 204 |

Invalid input returns 400. A missing note returns 404.

## Run the API directly

Use Java 21 or later, Maven, and a running MySQL 8.0 or 8.4 server. Create an empty database and grant the application user permissions to migrate and write to that database. Set `DATABASE_URL` to the JDBC connection URL, `DATABASE_USER` to that user, and `DATABASE_PASSWORD` to its password. Run `mvn spring-boot:run`. The default API port is 8080.

## Deploy on Railway

Create a project with a MySQL service and two services sourced from the two GitHub repositories. Railway builds each service using its root Dockerfile. [Railway MySQL setup](https://docs.railway.com/databases/mysql)

1. Name the API service `backend` and set `PORT=8080`. Set `DATABASE_URL` to `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?allowPublicKeyRetrieval=true`. Reference `${{MySQL.MYSQLUSER}}` and `${{MySQL.MYSQLPASSWORD}}` for `DATABASE_USER` and `DATABASE_PASSWORD`.
2. Set `NOTES_API_UPSTREAM=backend.railway.internal:8080` and `PORT=8080` on the frontend. Keep both services in the same Railway environment.
3. Generate a public domain on the frontend service targeting port 8080. Open that domain and create, edit, and delete a note before sharing it.

The assessment app uses a shared notes list. Use sample notes when testing a publicly reachable deployment.

## Development Process

| Prompt | AI output | Changes or verification and why |
| --- | --- | --- |
| “Backend: Java Spring Boot” and “Database: MySQL” | A REST API with a JPA entity for notes. | Added input validation and a Flyway migration to keep the schema reproducible and reject blank notes. |
| “Add Dockerfile or docker compose” | Separate image builds and a three-service Compose stack. | Added a MySQL login health check and a named volume for reliable startup and data persistence. |

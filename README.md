# StudyFlow

StudyFlow is a Spring Boot student productivity platform for high school students. It includes authentication, private user data, homework tracking, schedule planning, notes, GPA calculation, study timer sessions, statistics charts, and an optional AI Tutor.

## Tech Stack

- Java 21
- Spring Boot 3
- Maven
- Thymeleaf
- Spring Security with BCrypt
- Spring Data JPA
- MySQL
- HTML, CSS, JavaScript
- Chart.js
- Optional OpenAI API integration

## Features

- Public landing page
- User registration and login with email/password
- Protected dashboard
- Homework add, update, delete, and completion tracking
- Schedule event add, update, and delete
- Notes add, update, and delete
- GPA calculator with credits and weighted courses
- Study timer and saved study sessions
- Statistics page with study time, subject breakdown, weekly study chart, completion rate, and GPA summary
- AI Tutor with saved chat history
- User profile/settings page
- Responsive dashboard UI

## Project Structure

```text
src/main/java/com/studyflow/
  StudyFlowApplication.java
  config/
  controller/
  dto/
  entity/
  repository/
  service/

src/main/resources/
  templates/
  static/css/
  static/js/
  application.properties
```

## MySQL Setup

1. Start MySQL.

2. Create the database:

```sql
CREATE DATABASE studyflow_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. Optional: create a dedicated user:

```sql
CREATE USER 'studyflow_user'@'localhost' IDENTIFIED BY 'studyflow_password';
GRANT ALL PRIVILEGES ON studyflow_db.* TO 'studyflow_user'@'localhost';
FLUSH PRIVILEGES;
```

4. Configure environment variables, or edit `src/main/resources/application.properties`.

macOS/Linux:

```bash
export DB_URL="jdbc:mysql://localhost:3306/studyflow_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
export DB_USERNAME="studyflow_user"
export DB_PASSWORD="studyflow_password"
```

Windows PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/studyflow_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
$env:DB_USERNAME="studyflow_user"
$env:DB_PASSWORD="studyflow_password"
```

Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`, so tables are created automatically when the app starts.

## Optional OpenAI AI Tutor

StudyFlow works without an API key. If `OPENAI_API_KEY` is empty, the AI Tutor returns a safe placeholder response and still stores the question/answer history.

To enable live tutoring responses:

```bash
export OPENAI_API_KEY="your_api_key_here"
export OPENAI_MODEL="gpt-4o-mini"
```

On Windows PowerShell:

```powershell
$env:OPENAI_API_KEY="your_api_key_here"
$env:OPENAI_MODEL="gpt-4o-mini"
```

## Run in VS Code

1. Open the `StudyFlow` folder in VS Code.
2. Install the Java Extension Pack if needed.
3. Make sure Java 21 is selected.
4. Configure the MySQL environment variables above.
5. Run the app:

```bash
mvn spring-boot:run
```

6. Open:

```text
http://localhost:8080
```

## Local Toolchain Installed By Codex

This workspace has user-local tools installed under `~/.local/tools`:

- Java 21: `~/.local/tools/jdk-21.0.11+10/Contents/Home`
- Maven 3.9.16: `~/.local/tools/apache-maven-3.9.16`
- MySQL 8.0.46: `~/.local/tools/mysql-8.0.46-macos15-arm64`

The shell profile `~/.zshrc` adds these tools to `PATH`.

Helper scripts are included:

```bash
./scripts/start-mysql.sh
./scripts/stop-mysql.sh
./scripts/start-app.sh
./scripts/stop-app.sh
```

The app log is written to `studyflow.log`. The local MySQL log is written to `~/.local/mysql-logs/mysql.log`.

## Maven Commands

Compile:

```bash
mvn compile
```

Package:

```bash
mvn clean package
```

Run:

```bash
mvn spring-boot:run
```

## Main Routes

- `GET /`
- `GET /register`
- `POST /register`
- `GET /login`
- `POST /logout`
- `GET /dashboard`
- `GET /homework`
- `POST /homework/add`
- `POST /homework/update`
- `POST /homework/delete`
- `GET /schedule`
- `POST /schedule/add`
- `POST /schedule/update`
- `POST /schedule/delete`
- `GET /notes`
- `POST /notes/add`
- `POST /notes/update`
- `POST /notes/delete`
- `GET /gpa`
- `POST /gpa/add`
- `POST /gpa/delete`
- `GET /timer`
- `POST /timer/save`
- `GET /statistics`
- `GET /ai`
- `POST /ai/ask`
- `GET /profile`

## Security Notes

- Passwords are encrypted using BCrypt.
- Login uses email and password.
- Public routes are `/`, `/login`, `/register`, `/css/**`, and `/js/**`.
- All app routes require authentication.
- Each service method loads or modifies records through the current authenticated `User`, so users only see their own data.

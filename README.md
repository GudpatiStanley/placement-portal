# College Placement Management System

## Getting started

1. Install Java 21.
2. Install MySQL and create a database named `placement_management`.
3. Update `src/main/resources/application.properties` with your MySQL username/password.
4. Run the project with Maven:
   - `mvn spring-boot:run`

## Features built so far

- Admin login
- Admin dashboard
- Admin entity and repository

## Default data

You can insert a simple admin user into MySQL manually after database creation:

```sql
INSERT INTO admins (username, password) VALUES ('admin', 'admin');
```

## Notes

- This starter app uses Spring Boot, Thymeleaf, JPA, and MySQL.
- If you want, I can scaffold Student and Company modules next.

## Running with Docker

You can package and run both the database and the Spring Boot application using Docker and Docker Compose.

### Prerequisites
* Install [Docker Desktop](https://www.docker.com/products/docker-desktop/) on your system and make sure it is running.

### How to Deploy
1. **Stop any local server or MySQL database** currently running on ports `8080` or `3306` (to avoid port conflicts).
2. Open your terminal in the project root directory.
3. Run the following command to build the image and start the containers:
   ```bash
   docker compose up --build -d
   ```
   * `-d` runs the containers in the background (detached mode).
   * `--build` forces Docker to build/re-build your Spring Boot application container with your latest local changes.
4. **Access the Application**:
   * Open `http://localhost:8080` in your web browser.
5. **View Logs**:
   * To see server output logs: `docker compose logs -f app`
6. **Shutting Down**:
   * To stop and remove the containers:
     ```bash
     docker compose down
     ```


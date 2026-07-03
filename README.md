# College Placement Management System

A comprehensive web application designed to streamline the placement process for students, companies, and college administrators. The project is built using **Spring Boot**, **JPA/Hibernate**, **Thymeleaf**, **Spring Security (with JWT/BCrypt)**, and **MySQL**.

---

## Table of Contents
1. [Key Features & Role-Based Portals](#key-features--role-based-portals)
2. [Interface Previews (Screenshots)](#interface-previews-screenshots)
3. [Prerequisites & Installation](#prerequisites--installation)
4. [Database Configuration (Manual Setup)](#database-configuration-manual-setup)
5. [Running the Application (Without Docker)](#running-the-application-without-docker)
6. [Running the Application (With Docker)](#running-the-application-with-docker)
7. [Default Access Credentials](#default-access-credentials)
8. [Troubleshooting & FAQ](#troubleshooting--faq)

---

## Key Features & Role-Based Portals

The application provides distinct interfaces and capabilities for three primary user roles:

*   **Administrators**: Complete dashboard to oversee operations, manage registered companies/students, monitor placement records, and initialize or clear job postings.
*   **Students**: Dashboard to browse open job descriptions, upload resume files (PDF), submit applications, and track application/interview states.
*   **Companies**: Dashboard to create new job listings, view applicants, download student resumes, and schedule interviews.

---

## Interface Previews (Screenshots)

Here is a visual walk-through of the main pages of the application:

### 1. Landing Page
*Welcome screen detailing portal features and giving quick access to login and registration.*
![Landing Page](screenshots/home_page.png)

### 2. Login Page
*Secure authentication page supporting role-based access for Admin, Student, and Company.*
![Login Page](screenshots/login_page.png)

### 3. Administrator Dashboard
*Overview of portal statistics, tables of registered students and companies, and configuration options.*
![Admin Dashboard](screenshots/admin_dashboard.png)

### 4. Student Dashboard
*Student portal showing profile details, resume upload status, job listings, and application history.*
![Student Dashboard](screenshots/student_dashboard.png)

### 5. Company Dashboard
*Company portal to post jobs, manage active listings, review applicants, and edit corporate descriptions.*
![Company Dashboard](screenshots/company_dashboard.png)

---

## Prerequisites & Installation

To run this project locally without Docker, you will need to install the following software on your machine:

### 1. Java Development Kit (JDK 21)
*   **Why**: The application code is compiled and executed using Java 21 features.
*   **Download**: Get it from [Oracle JDK 21](https://www.oracle.com/java/technologies/downloads/#java21) or [Eclipse Temurin JDK 21 (Open Source)](https://adoptium.net/temurin/releases/?version=21).
*   **Verify installation**:
    ```bash
    java -version
    ```

### 2. Apache Maven (Version 3.8+)
*   **Why**: Maven is the build automation tool used to manage dependencies and package the Spring Boot application.
*   **Download**: Get it from [Apache Maven Downloads](https://maven.apache.org/download.cgi).
*   **Verify installation**:
    ```bash
    mvn -version
    ```

### 3. MySQL Server (Version 8.0+)
*   **Why**: MySQL is the relational database storing user records, company data, job postings, applications, and logs.
*   **Download**: Get it from [MySQL Community Downloads](https://dev.mysql.com/downloads/installer/).
*   **Verify installation**: Make sure the MySQL Server service is running. (On Windows, you can check via the "Services" app or run `Get-Service MYSQL*` in PowerShell).

---

## Database Configuration (Manual Setup)

If you do not have Docker installed, follow these steps to set up MySQL manually for the application:

### Step 1: Open MySQL Shell/Command Line
Open your terminal or command prompt and run the following command to log into your MySQL server as the `root` user:
```sql
mysql -u root -p
```
*(Enter your MySQL root password when prompted)*

### Step 2: Run Database Setup Commands
Copy and run the following SQL commands to create the database, set up the placement user, and grant privileges:

```sql
-- 1. Create the database for the portal
CREATE DATABASE placement_management;

-- 2. Create the database user with a secure password (matching app config)
CREATE USER 'placement'@'localhost' IDENTIFIED BY 'myplacement';

-- 3. Grant all privileges on the new database to the user
GRANT ALL PRIVILEGES ON placement_management.* TO 'placement'@'localhost';

-- 4. Apply the privilege changes
FLUSH PRIVILEGES;
```

### Step 3: Verify Creation
To verify that the database and permissions were created successfully, run:
```sql
SHOW DATABASES;
```
You should see `placement_management` in the list of databases.

### Step 4: Configure Spring Boot Connection
The database credentials and configuration details are defined in the project's [application.properties](file:///c:/Users/Gannaram%20Madhavan/Documents/java%20stack%20proj/src/main/resources/application.properties) file.

By default, the application is pre-configured to connect using:
*   **URL**: `jdbc:mysql://localhost:3306/placement_management`
*   **Username**: `placement`
*   **Password**: `myplacement`

If your local MySQL uses different credentials (e.g. root user), open [application.properties](file:///c:/Users/Gannaram%20Madhavan/Documents/java%20stack%20proj/src/main/resources/application.properties) and update the corresponding fields:
```properties
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

---

## Running the Application (Without Docker)

Once your JDK, Maven, and MySQL are ready and configured, follow these instructions to launch the server:

1.  Open your terminal or command prompt and navigate to the project root directory.
2.  Build the project and run the Spring Boot application using Maven:
    ```bash
    mvn clean spring-boot:run
    ```
3.  Wait for the console to print the start message:
    ```text
    Tomcat started on port 8080 (http) with context path '/'
    Started PlacementManagementApplication in X seconds...
    ```
4.  Open your browser and navigate to:
    ```text
    http://localhost:8080
    ```

---

## Running the Application (With Docker)

If you have Docker Desktop installed, you can skip local MySQL, JDK, and Maven installations entirely. The application and database will be spun up automatically inside containers.

### Prerequisites
*   Install [Docker Desktop](https://www.docker.com/products/docker-desktop/) on your system and run the application.

### Deployment Steps
1.  **Stop local MySQL and Server** if they are running on ports `3306` or `8080` to prevent conflicts.
2.  Open your terminal in the project root directory.
3.  Run the docker-compose command:
    ```bash
    docker compose up --build -d
    ```
    *   `-d` runs containers in background (detached mode).
    *   `--build` forces rebuilding of the Spring Boot app container with latest changes.
4.  **Access App**: Navigate to `http://localhost:8080` in your web browser.
5.  **Stop Containers**:
    ```bash
    docker compose down
    ```

---

## Default Access Credentials

The application uses an automatic seeder (`DataInitializer`) that populates the database with default accounts upon startup. Use the following credentials to log in:

### 1. Administrator Account
*   **Username**: `admin`
*   **Password**: `admin123` *(Note: In some legacy databases, the fallback password might be `admin`)*
*   **Role**: Admin

### 2. Sample Student Accounts
*   **Username**: `john`
*   **Password**: `john123`
*   **Role**: Student

*   **Username**: `jane`
*   **Password**: `jane123`
*   **Role**: Student

### 3. Sample Company Accounts
*   **Username**: `google`
*   **Password**: `google123`
*   **Role**: Company

*   **Username**: `microsoft`
*   **Password**: `microsoft123`
*   **Role**: Company

*(For any other auto-seeded companies, the username and password are set to the lowercase name of the company in a clean alphanumeric format, e.g., username `dropbox` with password `dropbox`).*

---

## Troubleshooting & FAQ

*   **Error: `Access denied for user 'placement'@'localhost'`**
    *   *Solution*: Check your MySQL username and password. Make sure the MySQL commands in the [Database Configuration](#database-configuration-manual-setup) section were executed successfully.
*   **Error: `Database 'placement_management' not found`**
    *   *Solution*: Connect to MySQL Server manually and ensure you ran `CREATE DATABASE placement_management;`.
*   **Port Conflict on Port `8080` or `3306`**
    *   *Solution*: Make sure no other web application (like Tomcat, Jenkins, etc.) or another container is occupying port 8080, and that no other MySQL instance is occupying port 3306 if using Docker.

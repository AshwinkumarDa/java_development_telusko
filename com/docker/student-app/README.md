## Run below commands
### It will clean and compile the code and then create `jar` or `war` files. skipping the Unit Tests
- `mvn clean package -DskipTests`

### turn off docker
- `docker-compose down`
#### to remove all volumes at the time of turn off use below command -`docker-compose down -v`


### Run the application from docker - 
- `docker-compose up --build`

### Open RestClient app and hit below URLs-
- HTTP GET localhost:8080/getStudents
- HTTP POST localhost:8080/addStudent
  -  {
     "name": "Harsh",
     "age": 33
     }



# Student App — Docker & Docker Compose Guide

This repository contains a **Spring Boot** application (`student-app`) containerized with Docker and orchestrated alongside a **PostgreSQL** database using Docker Compose.

---

## 1. Core Concepts: `Dockerfile` vs. `docker-compose.yml`

* **`Dockerfile`:** A plain-text script containing step-by-step instructions to package your compiled Spring Boot `.jar` file, a Java Runtime Environment (JRE/JDK), and any necessary dependencies into a portable, isolated snapshot called a **Docker Image**.
* **`docker-compose.yml`:** A YAML configuration file used to orchestrate multi-container applications. Instead of manually running long `docker run` commands and linking networks between your Java app and external services (like PostgreSQL), Compose spins up, connects, and manages the entire stack with a single command (`docker compose up`).

| Feature | `Dockerfile` | `docker-compose.yml` |
| :--- | :--- | :--- |
| **Primary Purpose** | Builds a single custom image. | Runs and connects multiple containers. |
| **Scope** | Application-level (code + runtime). | System-level (app + database + cache). |
| **Core Command** | `docker build -t student-app .` | `docker compose up -d` |

---

## 2. Project Architecture Overview

| Component | File / Service | Role |
| :--- | :--- | :--- |
| **Application Image** | `Dockerfile` | Packages the compiled `student-app.jar` with an Eclipse Temurin Java 25 JDK runtime into a standalone container image. |
| **Multi-Container Stack** | `docker-compose.yml` | Builds the Spring Boot container, spins up a PostgreSQL database, connects them on a custom bridge network (`s-network`), and persists database data. |
| **Spring Boot Service** | `app` | Exposes the REST API on `http://localhost:8080` and connects to PostgreSQL using injected environment variables. |
| **Database Service** | `postgres` | Runs PostgreSQL (`db_telusko`) on port `5432` and stores data in the `postgres-s-data` named volume. |

---

## 3. Prerequisites

Before running the project, ensure you have the following installed:
* **Java 25** & **Maven** (to build the `.jar` file locally)
* **Docker** & **Docker Compose**

---

## 4. Project Configuration Files

### A. `Dockerfile` (Annotated)
Packages your pre-built Maven JAR file into a Java 25 container.

```dockerfile
# Use the official Eclipse Temurin Java 25 JDK image as the base runtime environment
FROM eclipse-temurin:25-jdk

# Copy the pre-built JAR file from your local target folder into the container's root directory
ADD target/student-app.jar student-app.jar

# Execute the JAR file when the container starts up
ENTRYPOINT ["java", "-jar", "/student-app.jar"]
```

**Line-by-Line Breakdown:**
* **`FROM eclipse-temurin:25-jdk`**: Sets the base image to Eclipse Temurin with Java 25 (full JDK). Because this is a single-stage build, it relies on running `mvn clean package` locally first.
* **`ADD target/student-app.jar student-app.jar`**: Copies the compiled JAR from your local `target/` folder into the root directory (`/`) inside the container.
* **`ENTRYPOINT ["java", "-jar", "/student-app.jar"]`**: Tells Docker the exact command to run as soon as the container starts, launching your Spring Boot application.

---

### B. `docker-compose.yml` (Annotated)
Defines and connects the Spring Boot application and PostgreSQL database containers.

```yaml
services:
  # Spring Boot Application Service
  app:
    # Build the Docker image using the Dockerfile in the current directory
    build: .
    # Map port 8080 on your host machine to port 8080 inside the container
    ports:
      - "8080:8080"
    # Inject environment variables into the container (values pulled from your .env file or host)
    environment:
      DOCKER_DB_PG_URL_TELUSKO: ${DOCKER_DB_PG_URL_TELUSKO}
      DB_PG_USER_TELUSKO: ${DB_PG_USER_TELUSKO}
      DB_PG_PASSWORD_TELUSKO: ${DB_PG_PASSWORD_TELUSKO}
    # Connect this service to the custom bridge network so it can reach the database by service name
    networks:
      - s-network

  # PostgreSQL Database Service
  postgres:
    # Pull and use the latest official PostgreSQL image from Docker Hub
    image: postgres:latest
    # Set up the initial database name, user, and password on first container startup
    environment:
      POSTGRES_DB: db_telusko
      POSTGRES_USER: ${DB_PG_USER_TELUSKO}
      POSTGRES_PASSWORD: ${DB_PG_PASSWORD_TELUSKO}
    # Expose PostgreSQL port 5432 to your host machine (useful for tools like pgAdmin/DBeaver)
    ports:
      - "5432:5432"
    # Attach the database to the same network as the Spring Boot app
    networks:
      - s-network
    # Persist database files on a named Docker volume so data survives container restarts
    volumes:
      - postgres-s-data:/var/lib/postgresql

# Define custom networks used by the services above
networks:
  s-network:
    # Standard single-host network driver allowing containers to communicate securely
    driver: bridge

# Declare named volumes managed by Docker for persistent data storage
volumes:
  postgres-s-data:
```

---

### C. Environment Variables (`.env`)
Create a `.env` file in the root directory (next to `docker-compose.yml`) so Docker Compose can resolve the `${...}` placeholders.

> **Important:** Because both containers run on `s-network`, use the Docker service name `postgres` as the hostname in your JDBC URL instead of `localhost`.

```env
DOCKER_DB_PG_URL_TELUSKO=jdbc:postgresql://postgres:5432/db_telusko
DB_PG_USER_TELUSKO=your_db_user
DB_PG_PASSWORD_TELUSKO=your_db_password
```

---

## 5. How to Build & Run

1. **Compile the Spring Boot JAR**
   Run Maven locally to generate `target/student-app.jar` (required before Docker can copy it):
   ```bash
   mvn clean package -DskipTests
   ```

2. **Build and Start the Containers**
   Run Docker Compose in detached mode (`-d`) to build the image and start both services:
   ```bash
   docker compose up --build -d
   ```

3. **Verify Running Containers**
   Check that both `app` and `postgres` containers are up:
   ```bash
   docker compose ps
   ```

4. **View Application Logs**
   ```bash
   docker compose logs -f app
   ```

5. **Stop the Containers**
   * Stop containers while **keeping** database data:
     ```bash
     docker compose down
     ```
   * Stop containers and **delete** database volumes (wipes all data):
     ```bash
     docker compose down -v
     ```

---

## 6. Recommended Production Improvements

1. **PostgreSQL Volume Path:** Depending on the PostgreSQL version pulled by `postgres:latest`, data is stored at `/var/lib/postgresql/data` (PostgreSQL 17 and earlier) or `/var/lib/postgresql/18/docker` (PostgreSQL 18+). Ensure the volume mount path matches your Postgres image version so data persists properly across container recreations.
2. **Startup Ordering (`depends_on` + `healthcheck`):** Adding a `healthcheck` to the `postgres` service and `depends_on: postgres: condition: service_healthy` to the `app` service prevents Spring Boot from crashing at startup if the database is still initializing.
3. **Multi-Stage `Dockerfile`:** Compiling the Maven project inside a first build stage (`maven:3.9-eclipse-temurin-25`) and copying the resulting JAR into a lightweight JRE-only runtime stage removes the need to run `mvn clean package` manually before every Docker build and reduces final image size.

```dockerfile
# Example Multi-Stage Dockerfile
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar student-app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "student-app.jar"]
```

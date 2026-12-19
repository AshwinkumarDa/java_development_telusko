# Course

## Steps to Deploy this code in AWS
1. Check and get below values from application.properties file
    ```
    
    server.port=8080
    
    spring.datasource.url=${AWS_ECS_DB_URL_TELUSKO}
    spring.datasource.username=${AWS_DB_USER_TELUSKO}
    spring.datasource.password=${AWS_DB_PASSWORD_TELUSKO}



# Deploying a Java JAR Application with MySQL on AWS (ECR + ECS Fargate)

This guide walks through containerizing a Java `.jar` application, setting up a managed MySQL database on Amazon RDS, pushing the image to Amazon ECR, and running it on Amazon ECS (Fargate).

---

## Prerequisites

1. **AWS Account** with permissions for VPC, RDS, ECR, ECS, IAM, and EC2 (Security Groups/Load Balancers).
2. **AWS CLI v2** installed and configured (`aws configure`).
3. **Docker** installed and running locally.
4. **Java Application** packaged as an executable `.jar` (e.g., `app.jar` built via Maven/Gradle).

---

## Phase 1: Configure the Java Application & Dockerfile

Ensure your application reads database credentials from **environment variables** rather than hardcoded values.

### 1. Spring Boot `application.properties` Example
```properties
spring.datasource.url=jdbc:mysql://\({DB_HOST}:3306/\){DB_NAME}?useSSL=true&requireSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=\${DB_USERNAME}
spring.datasource.password=\${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
server.port=8080
```

### 2. Create a `Dockerfile`
Place this in the root of your project alongside your `target/` or `build/libs/` directory:

```dockerfile
# Use a lightweight Java runtime (adjust version to match your project, e.g., 17 or 21)
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy the built JAR file into the container
COPY target/*.jar app.jar

# Expose the application port
EXPOSE 8080

# Run the JAR
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

> **Platform Warning (Apple Silicon / ARM Macs):** If you build on an M1/M2/M3 Mac, Docker builds an `arm64` image by default, while AWS Fargate defaults to `linux/amd64`. Always pass `--platform linux/amd64` during `docker build` to prevent `exec format error` crashes in ECS.

---

## Phase 2: Set Up Networking & Security Groups

Before launching RDS or ECS, create two **Security Groups** in the same VPC via the **AWS Console > EC2 > Security Groups**:

1. **`ecs-app-sg` (For your Java Container):**
   * **Inbound Rules:** Allow Custom TCP on port `8080` from `0.0.0.0/0` (or restrict to your Load Balancer's security group).
   * **Outbound Rules:** Allow All Traffic (`0.0.0.0/0`).

2. **`rds-mysql-sg` (For your MySQL Database):**
   * **Inbound Rules:** Allow **MYSQL/Aurora (Port 3306)** with Source set to **`ecs-app-sg`** (select the security group ID, not an IP).
   * **Outbound Rules:** Default (All Traffic).

---

## Phase 3: Create the MySQL Database (Amazon RDS)

1. Go to **AWS Console > RDS > Create database**.
2. Choose **Standard create** and select **MySQL**.
3. **Templates:** Select **Free tier** (for dev/test) or **Production**.
4. **Settings:**
   * **DB instance identifier:** `java-app-db`
   * **Master username:** `admin`
   * **Master password:** Set a strong password.
5. **Connectivity:**
   * **VPC:** Select the same VPC used in Phase 2.
   * **Public access:** Select **No** (your ECS tasks inside the VPC can still reach it securely).
   * **VPC security group:** Choose existing -> select **`rds-mysql-sg`**.
6. **Additional configuration:**
   * **Initial database name:** `appdb` (CRITICAL: If you leave this blank, RDS will not create a schema automatically, and your Java app will fail on startup).
7. Click **Create database**. Once the status becomes *Available*, copy the **Endpoint** (e.g., `https://amazonaws.com`).

---

## Phase 4: Build & Push Image to Amazon ECR

Replace `<AWS_REGION>`, `<AWS_ACCOUNT_ID>`, and `<REPO_NAME>` with your values.

### 1. Create the ECR Repository
```bash
aws ecr create-repository \
    --repository-name my-java-app \
    --region <AWS_REGION>
```

### 2. Authenticate Docker to ECR
```bash
aws ecr get-login-password --region <AWS_REGION> | \
docker login --username AWS --password-stdin <AWS_ACCOUNT_ID>.dkr.ecr.<AWS_REGION>.amazonaws.com
```

### 3. Build, Tag, and Push the Image
```bash
# Build for linux/amd64
docker build --platform linux/amd64 -t my-java-app .

# Tag the image
docker tag my-java-app:latest <AWS_ACCOUNT_ID>.dkr.ecr.<AWS_REGION>about:sanitized

# Push to ECR
docker push <AWS_ACCOUNT_ID>.dkr.ecr.<AWS_REGION>about:sanitized
```
*Copy the resulting Image URI (`<AWS_ACCOUNT_ID>.dkr.ecr.<AWS_REGION>about:sanitized`).*

---

## Phase 5: Deploy to Amazon ECS (Fargate)

### 1. Create an ECS Cluster
1. Go to **AWS Console > ECS > Clusters > Create cluster**.
2. **Cluster name:** `java-app-cluster`
3. **Infrastructure:** Ensure **AWS Fargate (serverless)** is checked.
4. Click **Create**.

### 2. Create a Task Definition
1. Go to **ECS > Task definitions > Create new task definition**.
2. **Task definition family:** `java-app-task`
3. **Infrastructure requirements:**
   * **Launch type:** AWS Fargate
   * **OS / Architecture:** `Linux/X86_64`
   * **CPU / Memory:** `0.5 vCPU` and `1 GB` (Spring Boot apps often crash with OOM errors below 1 GB).
   * **Task execution role:** Select `ecsTaskExecutionRole` (or let ECS create a new one so it can pull from ECR and write logs).
4. **Container - 1:**
   * **Name:** `java-container`
   * **Image URI:** Paste your ECR Image URI from Phase 4.
   * **Port mappings:** Container port `8080`, Protocol `TCP`.
   * **Environment variables:** Add the following key-value pairs:
     * `DB_HOST` = `<YOUR_RDS_ENDPOINT>`
     * `DB_NAME` = `appdb`
     * `DB_USERNAME` = `admin`
     * `DB_PASSWORD` = `<YOUR_RDS_PASSWORD>`
5. Leave **Log collection (CloudWatch)** enabled so you can debug startup logs.
6. Click **Create**.

### 3. Run the ECS Service
1. Open your `java-app-cluster` -> **Services** tab -> **Create**.
2. **Compute options:** Launch type -> **Fargate**.
3. **Deployment configuration:**
   * **Family:** `java-app-task`
   * **Service name:** `java-app-service`
   * **Desired tasks:** `1`
4. **Networking:**
   * **VPC:** Same VPC as RDS.
   * **Subnets:** Select at least 2 public subnets.
   * **Security group:** Select **`ecs-app-sg`**.
   * **Public IP:** **Turned ON** (Required if running in public subnets without a NAT Gateway, otherwise ECS cannot pull your image from ECR).
5. *(Optional - Recommended for Production)* **Load balancing:**
   * Select **Application Load Balancer**, create a new ALB listening on HTTP port `80`, and forward traffic to your target group on port `8080`.
6. Click **Create**.

---

## Phase 6: Verify & Troubleshoot

1. Go to **ECS > Clusters > `java-app-cluster` > Tasks** and wait for the task status to reach **RUNNING**.
2. Click the Task ID -> **Logs** tab to verify your Java application connected to MySQL and started on port `8080`.
3. Access your app via the **ALB DNS Name** (if configured) or the Task's **Public IP** at `http://<PUBLIC_IP>:8080`.

### Common Pitfalls & Fixes
* **`CannotPullContainerError`:** Your ECS task is in a private subnet without a NAT Gateway, or **Public IP** was turned off during service creation.
* **Task stops immediately (Exit Code 1 / 137):**
  * **Exit Code 137:** Out of Memory. Increase task memory to `1 GB` or `2 GB` in the Task Definition.
  * **Exit Code 1:** Check CloudWatch logs—usually caused by a missing initial database name in RDS or wrong `DB_HOST` credentials.
* **Connection Timeout to MySQL:** Double-check that `rds-mysql-sg` allows inbound port `3306` from `ecs-app-sg` and both resources are in the **exact same VPC**.

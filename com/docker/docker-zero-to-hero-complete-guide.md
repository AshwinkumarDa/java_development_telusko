# Docker: Complete Zero to Hero, Expert & Pro Guide

A comprehensive, end-to-end reference covering everything from basic container concepts and cross-platform installation (macOS, Windows, Linux) to advanced multi-stage builds, networking, storage, Docker Compose, security hardening, and production orchestration.

---

## Table of Contents

1. [Level 1: Zero — Foundations & Core Concepts](#level-1-zero--foundations--core-concepts)
   - [What is Docker?](#what-is-docker)
   - [Why Use Docker?](#why-use-docker)
   - [Containers vs. Virtual Machines](#containers-vs-virtual-machines)
   - [Docker Architecture & Components](#docker-architecture--components)
2. [Level 2: Beginner — Installation & Setup (Mac, Windows, Linux)](#level-2-beginner--installation--setup-mac-windows-linux)
   - [How Docker Works on Non-Linux Systems](#how-docker-works-on-non-linux-systems)
   - [Docker on macOS](#docker-on-macos)
   - [Docker on Windows](#docker-on-windows)
   - [Docker on Linux](#docker-on-linux)
3. [Level 3: Intermediate — The Complete Docker Command Reference](#level-3-intermediate--the-complete-docker-command-reference)
   - [Image Management Commands](#image-management-commands)
   - [Container Lifecycle Commands](#container-lifecycle-commands)
   - [Debugging, Logs & Inspection](#debugging-logs--inspection)
   - [Volumes & Persistent Storage Commands](#volumes--persistent-storage-commands)
   - [Networking Commands](#networking-commands)
   - [System Cleanup & Maintenance](#system-cleanup--maintenance)
   - [Registry & Hub Commands](#registry--hub-commands)
4. [Level 4: Practitioner — Writing Dockerfiles & Building Images](#level-4-practitioner--writing-dockerfiles--building-images)
   - [Dockerfile Instructions Reference](#dockerfile-instructions-reference)
   - [Image Layers & Build Caching](#image-layers--build-caching)
   - [Using `.dockerignore`](#using-dockerignore)
   - [Complete Example: Production Dockerfile](#complete-example-production-dockerfile)
5. [Level 5: Advanced — Storage, Networking & Docker Compose](#level-5-advanced--storage-networking--docker-compose)
   - [Persistent Data: Volumes vs. Bind Mounts vs. tmpfs](#persistent-data-volumes-vs-bind-mounts-vs-tmpfs)
   - [Docker Networking Drivers](#docker-networking-drivers)
   - [Multi-Container Apps with Docker Compose](#multi-container-apps-with-docker-compose)
6. [Level 6: Expert & Pro — Optimization, Security & Production](#level-6-expert--pro--optimization-security--production)
   - [Multi-Stage Builds & Minimal Base Images](#multi-stage-builds--minimal-base-images)
   - [Docker Security Best Practices](#docker-security-best-practices)
   - [Resource Limits & Healthchecks](#resource-limits--healthchecks)
   - [Multi-Platform Builds (`docker buildx`)](#multi-platform-builds-docker-buildx)
   - [CI/CD & Production Orchestration Overview](#cicd--production-orchestration-overview)

---

## Level 1: Zero — Foundations & Core Concepts

### What is Docker?
**Docker** is an open-source platform designed to automate the deployment, scaling, and management of applications inside lightweight, portable, self-sufficient **containers**.

Think of Docker like a **shipping container for software**:
* A physical shipping container holds goods safely regardless of whether it is transported by ship, train, or truck.
* Similarly, a Docker container packages your **application code, runtime, system tools, libraries, and settings** into a single standardized unit so your software runs identically on a developer's laptop, a staging server, or a cloud cluster.

### Why Use Docker?
* **Eliminates "It works on my machine":** Because the environment is packaged alongside the code, differences in operating systems, environment variables, or installed library versions no longer break the application.
* **Lightweight & Fast Startup:** Unlike Virtual Machines (VMs) that boot a full guest OS, containers share the host OS kernel. They start in milliseconds to seconds and consume minimal RAM and disk space.
* **Environment Isolation:** Multiple containers can run side-by-side on the same host without dependency conflicts (e.g., running Node.js 16 in one container and Node.js 22 in another, or multiple isolated PostgreSQL instances).
* **Immutability & Reproducibility:** Once built, an image does not change. Rolling back to a previous version is as simple as running the previous image tag.
* **Microservices & Cloud Scalability:** Cloud orchestrators (such as Kubernetes, AWS ECS, and Docker Swarm) can rapidly spin up or tear down identical containers in response to traffic spikes.

### Containers vs. Virtual Machines

| Feature | Docker Containers | Virtual Machines (VMs) |
| :--- | :--- | :--- |
| **OS Architecture** | Shares the host OS kernel; isolates processes in user space. | Runs a full guest OS on top of a Hypervisor (VMware, VirtualBox, Hyper-V). |
| **Size** | Megabytes (typically 5 MB – 500 MB). | Gigabytes (typically 5 GB – 50 GB+). |
| **Boot Time** | Milliseconds to a few seconds. | Minutes. |
| **Resource Overhead** | Near-native performance; low CPU and memory footprint. | High overhead due to running multiple full operating systems. |
| **Isolation Level** | Process-level isolation (Linux namespaces & cgroups). | Hardware-level isolation. |

### Docker Architecture & Components
Docker uses a **client-server architecture**:

1. **Docker Client (`docker` CLI):** The command-line tool users interact with. When you run a command like `docker run`, the client sends an API request to the Docker Daemon.
2. **Docker Daemon (`dockerd`):** The background service running on the host machine that listens for Docker API requests and manages images, containers, networks, and volumes.
3. **containerd & runc:** Under the hood, `dockerd` delegates container lifecycle management to `containerd`, which uses the low-level OCI runtime `runc` to interface with Linux kernel features (**Namespaces** for isolation and **Control Groups / cgroups** for resource limits).
4. **Docker Image:** A read-only, layered template containing instructions and files required to create a container.
5. **Docker Container:** A runnable, writable instance of a Docker image. You can create, start, stop, move, or delete containers.
6. **Dockerfile:** A plain-text script containing sequential instructions (`FROM`, `RUN`, `COPY`, `CMD`, etc.) used to build a Docker image.
7. **Docker Registry (e.g., Docker Hub):** A centralized repository for storing and distributing Docker images (publicly or privately).

---

## Level 2: Beginner — Installation & Setup (Mac, Windows, Linux)

### How Docker Works on Non-Linux Systems
Docker relies directly on Linux kernel primitives (`namespaces`, `cgroups`, `overlay2` filesystem). Because macOS (Darwin kernel) and Windows (NT kernel) do not natively have a Linux kernel, **Docker Desktop** transparently provisions and manages a lightweight, optimized **Linux Virtual Machine** behind the scenes to run your containers.

### Platform Comparison: Mac vs. Windows vs. Linux

| Aspect | macOS | Windows | Linux |
| :--- | :--- | :--- | :--- |
| **Primary Tool** | Docker Desktop for Mac | Docker Desktop for Windows | Docker Engine (`docker-ce`) |
| **Virtualization Layer** | Apple `Virtualization.framework` (recommended) or HyperKit | **WSL 2** (Windows Subsystem for Linux 2) or Hyper-V | None (runs natively on host kernel) |
| **File Sharing Driver** | VirtioFS (fast native file sharing) | WSL 2 Linux filesystem (best performance when code lives in WSL) | Native bind mounts |
| **Terminal Used** | Terminal.app, iTerm2, Zsh/Bash | PowerShell, Windows Terminal, or WSL Ubuntu Bash | Bash, Zsh, or any Linux shell |

### Docker on macOS
1. **Check Chip Architecture:** Click the Apple menu -> **About This Mac** to see if you have **Apple Silicon** (M1/M2/M3/M4) or an **Intel** processor.
2. **Install via Official Installer or Homebrew:**
   * **Homebrew:**
     ```bash
     brew install --cask docker
     ```
   * **Manual:** Download the matching `.dmg` from the official Docker website and drag Docker to your `Applications` folder.
3. **Launch & Verify:** Open **Docker** from Applications, accept the service agreement, and wait for the whale icon in the top menu bar to stabilize. Verify in Terminal:
   ```bash
   docker --version
   docker run hello-world
   ```
4. **Pro Tip for Mac Users:** In Docker Desktop **Settings -> General**, ensure **Use Virtualization framework** and **VirtioFS** are enabled for maximum file I/O speed.

### Docker on Windows
1. **Enable WSL 2 (Recommended Backend):** Open **PowerShell as Administrator** and run:
   ```powershell
   wsl --install
   ```
   Restart your computer if prompted.
2. **Install Docker Desktop:**
   * **Winget:**
     ```powershell
     winget install -e --id Docker.DockerDesktop
     ```
   * **Manual:** Download **Docker Desktop for Windows** and ensure **Use WSL 2 instead of Hyper-V** is checked during setup.
3. **Configure WSL Integration:** Open Docker Desktop -> **Settings -> Resources -> WSL Integration** and enable integration with your installed Linux distribution (e.g., Ubuntu).
4. **Verify:** Open PowerShell or your WSL terminal and run:
   ```bash
   docker --version
   docker run hello-world
   ```
5. **Pro Tip for Windows Users:** Store your project source code inside the WSL 2 Linux filesystem (e.g., `~/projects/myapp`) rather than `/mnt/c/Users/...` for drastically faster bind-mount performance.

### Docker on Linux
On Linux (e.g., Ubuntu/Debian), install **Docker Engine** directly without needing a VM:
```bash
# 1. Update packages and install prerequisites
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg

# 2. Add Docker's official GPG key and repository (Ubuntu example)
sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
sudo chmod a+r /etc/apt/keyrings/docker.gpg

echo   "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu   $(. /etc/os-release && echo "$VERSION_CODENAME") stable" |   sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# 3. Install Docker Engine, CLI, and Docker Compose plugin
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# 4. Run Docker without sudo (log out and back in after running)
sudo usermod -aG docker $USER
```

---

## Level 3: Intermediate — The Complete Docker Command Reference

### Image Management Commands

| Command | Description |
| :--- | :--- |
| `docker pull <image>:<tag>` | Download an image from a registry (defaults to `latest` tag if omitted). |
| `docker images` or `docker image ls` | List all locally stored images, tags, IDs, and sizes. |
| `docker build -t <name>:<tag> .` | Build an image from a `Dockerfile` in the current directory (`.`). |
| `docker build -f Dockerfile.prod -t myapp:1.0 .` | Build an image using a custom Dockerfile name. |
| `docker build --no-cache -t <name> .` | Build an image from scratch without using cached layers. |
| `docker tag <src_image> <target_repo>:<tag>` | Create an alias/tag pointing to an existing image. |
| `docker rmi <image_id_or_name>` | Remove one or more local images (`-f` forces removal). |
| `docker image prune` | Remove dangling (untagged) images. |
| `docker image prune -a` | Remove all images not currently used by any container. |
| `docker history <image>` | Show all layers and commands that built an image. |
| `docker save -o app.tar <image>` | Export an image to a `.tar` archive for offline transfer. |
| `docker load -i app.tar` | Load an image from a `.tar` archive. |

### Container Lifecycle Commands

| Command | Description |
| :--- | :--- |
| `docker run <image>` | Create and start a new container in the foreground. |
| `docker run -d <image>` | Run container in **detached** (background) mode. |
| `docker run -it <image> bash` | Run container with an **interactive** terminal (`-i` stdin + `-t` TTY). |
| `docker run --name <my_app> <image>` | Assign a custom human-readable name to the container. |
| `docker run -p 8080:80 <image>` | Map host port `8080` to container port `80` (`host:container`). |
| `docker run -e KEY=VALUE <image>` | Pass an environment variable into the container (`--env-file .env` for files). |
| `docker run --rm <image>` | Automatically delete the container immediately after it exits. |
| `docker run --restart unless-stopped <image>` | Automatically restart the container on crash or system reboot. |
| `docker ps` | List all **currently running** containers. |
| `docker ps -a` | List **all** containers (running, exited, created). |
| `docker ps -q` | Output only container IDs (useful for scripting). |
| `docker start <container>` | Start one or more stopped containers. |
| `docker stop <container>` | Gracefully stop a running container (sends `SIGTERM`, then `SIGKILL` after 10s). |
| `docker restart <container>` | Restart a running or stopped container. |
| `docker kill <container>` | Immediately force-stop a container (`SIGKILL`). |
| `docker pause <container>` / `docker unpause <container>` | Suspend/resume all processes inside a container. |
| `docker rm <container>` | Delete a stopped container (`docker rm -f` force-deletes a running one). |
| `docker rename <old_name> <new_name>` | Rename an existing container. |

### Debugging, Logs & Inspection

| Command | Description |
| :--- | :--- |
| `docker logs <container>` | Fetch stdout/stderr logs of a container. |
| `docker logs -f --tail 100 <container>` | Follow (`-f`) live logs showing the last 100 lines. |
| `docker exec -it <container> bash` | Execute an interactive shell inside a running container (`sh` on Alpine). |
| `docker exec -u root -it <container> sh` | Enter a running container specifically as the `root` user. |
| `docker inspect <container_or_image>` | Return detailed low-level JSON metadata (IP address, mounts, env, state). |
| `docker stats` | Display a live stream of CPU, memory, network, and disk I/O usage per container. |
| `docker top <container>` | Display the running processes inside a container. |
| `docker port <container>` | List port mappings for a container. |
| `docker diff <container>` | Inspect files added, changed, or deleted inside a container's filesystem. |
| `docker cp <container>:/path/file ./local` | Copy files between a container and your host machine (works both ways). |
| `docker events` | Stream real-time events from the Docker daemon. |

### Volumes & Persistent Storage Commands

| Command | Description |
| :--- | :--- |
| `docker volume create <vol_name>` | Create a named Docker-managed volume. |
| `docker volume ls` | List all Docker volumes. |
| `docker volume inspect <vol_name>` | View mountpoint path and metadata for a volume. |
| `docker volume rm <vol_name>` | Delete a specific unused volume. |
| `docker volume prune` | Remove all anonymous and unused volumes. |
| `docker run -v <vol_name>:/app/data <image>` | Mount a named volume into `/app/data` inside the container. |
| `docker run -v $(pwd):/app <image>` | Bind-mount the current host directory into `/app` inside the container. |

### Networking Commands

| Command | Description |
| :--- | :--- |
| `docker network ls` | List all Docker networks (`bridge`, `host`, `none`, and custom networks). |
| `docker network create <net_name>` | Create an isolated user-defined bridge network (enables DNS by container name). |
| `docker network inspect <net_name>` | Inspect connected containers, subnet, and gateway settings. |
| `docker network connect <net> <container>` | Attach a running container to a network. |
| `docker network disconnect <net> <container>` | Detach a container from a network. |
| `docker network rm <net_name>` | Remove a custom network. |
| `docker network prune` | Remove all unused networks. |

### System Cleanup & Maintenance

| Command | Description |
| :--- | :--- |
| `docker system df` | Show total disk space used by images, containers, volumes, and build cache. |
| `docker system prune` | Remove stopped containers, unused networks, dangling images, and build cache. |
| `docker system prune -a --volumes` | **Deep clean:** Remove all unused images, stopped containers, networks, and unused volumes. |
| `docker builder prune` | Clear the BuildKit build cache to reclaim disk space. |

### Registry & Hub Commands

| Command | Description |
| :--- | :--- |
| `docker login` | Log in to Docker Hub (or `docker login registry.example.com` for private registries). |
| `docker logout` | Log out from a Docker registry. |
| `docker search <term>` | Search Docker Hub for public images from the CLI. |
| `docker push <username>/<repo>:<tag>` | Upload a tagged local image to a registry. |

---

## Level 4: Practitioner — Writing Dockerfiles & Building Images

### Dockerfile Instructions Reference

| Instruction | Purpose & Behavior |
| :--- | :--- |
| `FROM <image>:<tag>` | Sets the base image for subsequent instructions. Every Dockerfile must begin with `FROM` (or `ARG`). |
| `WORKDIR /app` | Sets the working directory inside the container (creates it if missing). Prefer over `RUN cd ...`. |
| `COPY <src> <dest>` | Copies files/directories from your host build context into the image. |
| `ADD <src> <dest>` | Similar to `COPY`, but also auto-extracts local `.tar` archives and supports remote URLs (use `COPY` unless extraction is needed). |
| `RUN <command>` | Executes a shell command during **build time** and commits the result as a new image layer. |
| `ENV KEY=VALUE` | Sets persistent environment variables available during both build time and container runtime. |
| `ARG VAR_NAME=default` | Defines build-time variables passable via `--build-arg VAR_NAME=val` (not persisted in running container). |
| `EXPOSE <port>` | Documents which network port(s) the container listens on at runtime (does not publish ports automatically). |
| `VOLUME ["/data"]` | Creates a mount point for externally mounted volumes. |
| `USER <username_or_uid>` | Switches the user context for subsequent `RUN`, `CMD`, and `ENTRYPOINT` instructions. |
| `HEALTHCHECK CMD <cmd>` | Tells Docker how to test whether the application inside the container is still healthy. |
| `ENTRYPOINT ["exec", "param"]` | Configures the fixed main executable that runs when the container starts. |
| `CMD ["param1", "param2"]` | Provides default arguments to `ENTRYPOINT` (or the default command if no `ENTRYPOINT` is set). Easily overridden at `docker run`. |

### Image Layers & Build Caching
* Every instruction in a `Dockerfile` (`FROM`, `RUN`, `COPY`) creates an **immutable read-only layer**.
* When you rebuild an image, Docker checks if an instruction and its input files have changed. If nothing changed, Docker reuses the cached layer instantly.
* **Golden Rule of Layer Caching:** Order your Dockerfile from **least frequently changed** to **most frequently changed**. Copy dependency manifests (`package.json`, `requirements.txt`) and install dependencies *before* copying your application source code!

### Using `.dockerignore`
Create a `.dockerignore` file next to your `Dockerfile` to exclude unnecessary or sensitive files from being sent to the Docker daemon during `docker build`:
```text
.git
.gitignore
node_modules
__pycache__
*.pyc
.env
.venv
dist
build
*.log
Dockerfile
docker-compose.yml
```

### Complete Example: Production Dockerfile
```dockerfile
# 1. Use a specific, lightweight official base image
FROM python:3.12-slim

# 2. Prevent Python from writing .pyc files and enable unbuffered stdout/stderr logs
ENV PYTHONDONTWRITEBYTECODE=1     PYTHONUNBUFFERED=1

# 3. Set working directory
WORKDIR /app

# 4. Install dependencies first (leverages Docker layer caching)
COPY requirements.txt .
RUN pip install --no-cache-dir --upgrade pip &&     pip install --no-cache-dir -r requirements.txt

# 5. Create a non-root user for security
RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser

# 6. Copy application source code and set ownership
COPY --chown=appuser:appgroup . .

# 7. Switch to non-root user
USER appuser

# 8. Document port and define startup command
EXPOSE 8000
CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8000"]
```

---

## Level 5: Advanced — Storage, Networking & Docker Compose

### Persistent Data: Volumes vs. Bind Mounts vs. tmpfs
Containers are **ephemeral**—any data written inside a container's writable layer is destroyed when the container is removed (`docker rm`). Use mounts to persist data:

1. **Volumes (`-v my_vol:/var/lib/postgresql/data`):**
   * Managed entirely by Docker inside Docker's storage area.
   * **Best for:** Databases, stateful production data, and sharing data safely between containers. Works identically on Mac, Windows, and Linux.
2. **Bind Mounts (`-v $(pwd):/app`):**
   * Maps an exact file or directory path on your host machine directly into the container.
   * **Best for:** Local development workflows where code edits on your host immediately reflect inside the running container (hot-reloading).
3. **tmpfs Mounts (`--tmpfs /app/cache`):**
   * Stored purely in the host system's RAM (never written to disk).
   * **Best for:** Sensitive temporary secrets, session tokens, or high-speed scratch space (Linux only).

### Docker Networking Drivers

| Driver | How It Works | When to Use |
| :--- | :--- | :--- |
| **`bridge` (User-Defined)** | Creates an isolated virtual internal network on the host. Containers on the same custom bridge automatically resolve each other by **container/service name** via Docker's embedded DNS (`127.0.0.11`). | Default and recommended choice for multi-container apps on a single host. |
| **`host`** | Removes network isolation between the container and the host; the container shares the host's IP and network interfaces directly. | High-throughput network workloads where NAT port-mapping overhead is unacceptable (Linux native). |
| **`none`** | Disables all networking for the container (`lo` loopback interface only). | Offline batch jobs, security-sensitive data processing, or untrusted code execution. |
| **`overlay`** | Connects Docker daemons across multiple physical/cloud hosts into a unified mesh network. | Multi-host clusters using Docker Swarm. |

### Multi-Container Apps with Docker Compose
**Docker Compose** (`docker compose`) lets you define and run multi-container applications (e.g., frontend + backend API + PostgreSQL database + Redis cache) using a single declarative `docker-compose.yml` file.

#### Essential Docker Compose Commands
* `docker compose up -d` — Build images (if needed), create networks/volumes, and start all services in detached mode.
* `docker compose up --build -d` — Force rebuild of images before starting services.
* `docker compose down` — Stop and remove all containers and networks created by Compose (preserves named volumes).
* `docker compose down -v` — Stop and remove containers, networks, **and** named volumes (wipes database data).
* `docker compose ps` — Check the status and health of services in the stack.
* `docker compose logs -f <service_name>` — Stream logs for a specific service.
* `docker compose exec <service_name> sh` — Open a shell inside a running service container.

#### Complete `docker-compose.yml` Example
```yaml
services:
  api:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: my_backend_api
    ports:
      - "8000:8000"
    environment:
      DATABASE_URL: postgresql://postgres:secretpassword@db:5432/appdb
      REDIS_URL: redis://cache:6379/0
    depends_on:
      db:
        condition: service_healthy
      cache:
        condition: service_started
    volumes:
      - .:/app
    networks:
      - app_network
    restart: unless-stopped

  db:
    image: postgres:16-alpine
    container_name: my_postgres_db
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: secretpassword
      POSTGRES_DB: appdb
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres -d appdb"]
      interval: 5s
      timeout: 5s
      retries: 5
    networks:
      - app_network
    restart: unless-stopped

  cache:
    image: redis:7-alpine
    container_name: my_redis_cache
    networks:
      - app_network
    restart: unless-stopped

volumes:
  postgres_data:

networks:
  app_network:
    driver: bridge
```

---

## Level 6: Expert & Pro — Optimization, Security & Production

### Multi-Stage Builds & Minimal Base Images
In compiled languages (Go, Rust, Java, C++, TypeScript/React), build tools and compilers bloat final image sizes and increase the attack surface. **Multi-stage builds** use one stage to compile the artifact and a second minimal stage to run only the compiled binary.

#### Multi-Stage Build Example (Go Application: ~800 MB -> ~12 MB)
```dockerfile
# Stage 1: Build Stage
FROM golang:1.23-alpine AS builder
WORKDIR /src
COPY go.mod go.sum ./
RUN go mod download
COPY . .
RUN CGO_ENABLED=0 GOOS=linux go build -ldflags="-s -w" -o /app/server ./cmd/server

# Stage 2: Production Runtime Stage (Distroless / Scratch)
FROM gcr.io/distroless/static-debian12:nonroot
WORKDIR /
COPY --from=builder /app/server /server
USER nonroot:nonroot
EXPOSE 8080
ENTRYPOINT ["/server"]
```

**Base Image Hierarchy (Largest to Smallest Attack Surface):**
1. **Standard (`ubuntu:24.04`, `python:3.12`):** Full Debian/Ubuntu utilities (~300 MB – 900 MB). Easy to debug, large attack surface.
2. **Slim (`python:3.12-slim`, `node:22-slim`):** Strips documentation, compilers, and non-essential packages (~50 MB – 150 MB). Great balance of compatibility and size.
3. **Alpine (`alpine:3.20`, `node:22-alpine`):** Built on musl libc and BusyBox (~5 MB – 50 MB). Very small, though C-extensions occasionally require extra build flags.
4. **Distroless (`gcr.io/distroless/base`):** Contains *only* your application and its runtime dependencies—no shell (`sh`/`bash`), no package manager (`apt`/`apk`). Maximum security.
5. **Scratch (`FROM scratch`):** Completely empty 0-byte image for statically compiled binaries (Go, Rust).

### Docker Security Best Practices
1. **Never Run Containers as `root`:** Always create a dedicated user (`USER appuser`) in your `Dockerfile` or pass `--user 1000:1000` at runtime.
2. **Pin Image Versions & Digests:** Avoid mutable `:latest` tags in production. Pin exact versions (`nginx:1.27.3-alpine`) or immutable SHA256 digests (`nginx@sha256:...`).
3. **Never Bake Secrets into Images:** Do not put API keys, passwords, or SSH keys in `ENV`, `ARG`, or `COPY`. Layers can be inspected via `docker history`. Inject secrets at runtime via environment variables, Docker Secrets, or a vault manager.
4. **Read-Only Root Filesystem:** Run containers with `--read-only` and mount writable directories explicitly via `--tmpfs /tmp` or named volumes so attackers cannot modify application binaries.
5. **Drop Linux Capabilities:** Strip unnecessary root privileges using `--cap-drop=ALL` and add back only what is needed (e.g., `--cap-add=NET_BIND_SERVICE`).
6. **Scan Images for CVEs:** Regularly scan images for known vulnerabilities before deployment:
   ```bash
   docker scout cves my-image:1.0
   # or using Trivy:
   trivy image my-image:1.0
   ```

### Resource Limits & Healthchecks
Prevent a single runaway container (memory leak or infinite CPU loop) from crashing the entire host server:

```bash
docker run -d   --name production_api   --memory="512m"   --memory-swap="512m"   --cpus="1.5"   --pids-limit=100   --read-only   --tmpfs /tmp   --security-opt=no-new-privileges:true   --restart=always   myapp:1.0
```

Add an explicit `HEALTHCHECK` in your `Dockerfile` so orchestrators can automatically detect hung processes and replace unhealthy containers:
```dockerfile
HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3   CMD curl -f http://localhost:8000/health || exit 1
```

### Multi-Platform Builds (`docker buildx`)
If you develop on an **Apple Silicon Mac (`linux/arm64`)** and deploy to **AWS/GCP Linux servers (`linux/amd64`)**, building a standard local image can result in `exec format error` on the server. Use **Docker Buildx** to build and push multi-architecture images simultaneously:

```bash
# 1. Create and activate a multi-arch builder instance
docker buildx create --name multiarch --use
docker buildx inspect --bootstrap

# 2. Build for both Intel/AMD (amd64) and ARM (arm64) and push to registry
docker buildx build   --platform linux/amd64,linux/arm64   -t username/myapp:1.0   --push .
```

### CI/CD & Production Orchestration Overview
When moving beyond a single server into production:
* **Container Registries:** Store production images in private registries such as **Amazon ECR**, **Google Artifact Registry**, **Azure Container Registry (ACR)**, or **GitHub Container Registry (`ghcr.io`)**.
* **CI/CD Pipeline Flow:**
  1. Developer pushes code to Git.
  2. CI runner (GitHub Actions / GitLab CI) builds the Docker image using BuildKit layer caching.
  3. Automated vulnerability scanner (`Trivy` / `Docker Scout`) checks for critical CVEs.
  4. Image is tagged with the Git commit SHA (e.g., `myapp:a1b2c3d`) and pushed to the registry.
  5. Orchestrator pulls the new image and performs a **zero-downtime rolling update**.
* **Orchestrators:**
  * **Docker Compose:** Best for local development and single-host deployments.
  * **Kubernetes (K8s):** Industry standard for multi-node high-availability clusters, auto-scaling, self-healing, and service mesh routing.
  * **Managed Serverless Containers (AWS Fargate, Google Cloud Run):** Run Docker containers directly in the cloud without managing underlying virtual machines or cluster nodes.

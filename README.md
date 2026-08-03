<p align="center">
  <h1 align="center">🗺️ Code Atlas</h1>
  <p align="center">
    Understand Java codebases visually.
  </p>
</p>

<p align="center">
  <a href="https://d3ezvd60iyv7tk.cloudfront.net"><strong>🌐 Live Demo</strong></a>
</p>

Code Atlas is a full-stack code exploration tool that helps developers understand the structure of a Java/Spring Boot repository without manually reading every file.

Simply paste a public GitHub repository URL and Code Atlas will:

- Clone the repository
- Parse every Java source file
- Build structured metadata
- Visualize class dependencies
- Browse source code
- Search across the entire project

![Code Atlas Demo](docs/Demo.gif)

---

# Features

- 🚀 Import any public GitHub repository
- ⚡ Fast shallow cloning using JGit
- 📦 JavaParser-based source code analysis
- 📂 IDE-style file explorer
- 📝 Monaco code editor
- 🕸 Interactive class dependency graph
- 📊 Repository statistics
- 🔍 Search across classes, methods, and files
- 🛡 Per-file parse failure isolation

---

# Architecture

```text
                GitHub Repository
                        │
                        ▼
                 JGit Shallow Clone
                        │
                        ▼
                  Java File Indexer
                        │
                        ▼
                   JavaParser Engine
                        │
                        ▼
             Structured Repository Model
                        │
             ┌──────────┴──────────┐
             ▼                     ▼
      Spring Boot REST API    Dependency Graph
             │
             ▼
 React + Monaco + React Flow Frontend
```

---

# Tech Stack

## Backend

- Java 17
- Spring Boot
- JGit
- JavaParser
- Maven

## Frontend

- React
- Vite
- Monaco Editor
- React Flow

## Cloud

- AWS Elastic Beanstalk
- Amazon S3
- CloudFront
- AWS WAF

---

# Project Structure

```text
code-atlas/
├── backend/          Spring Boot API
├── frontend/         React + Vite application
├── docs/             Demo GIF and documentation
└── README.md
```

---

# Running Locally

## Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 18+ (20 LTS recommended)

---

## Backend

```bash
cd backend
mvn spring-boot:run
```

Runs on:

```
http://localhost:8080
```

---

## Frontend

```bash
cd frontend
npm install
npm run dev
```

Runs on:

```
http://localhost:5173
```

Open:

```
http://localhost:5173
```

Paste a public GitHub repository URL (for example, `https://github.com/spring-projects/spring-petclinic`) and click **Chart it**.

---

# REST API

| Method | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/repos/import` | Import repository |
| GET | `/api/repos/{repoId}` | Repository summary |
| GET | `/api/repos/{repoId}/classes` | Parsed classes |
| GET | `/api/repos/{repoId}/files?path=...` | File contents |
| GET | `/api/repos/{repoId}/stats` | Repository statistics |
| GET | `/api/repos/{repoId}/graph` | Dependency graph |
| GET | `/api/repos/{repoId}/search?q=...` | Search repository |

---

# Deployment

| Component | Technology |
|------------|------------|
| Backend | AWS Elastic Beanstalk |
| Frontend | Amazon S3 |
| CDN | CloudFront |
| Security | AWS WAF + Origin Access Control |
| Storage | In-memory (`ConcurrentHashMap`) |

### Infrastructure

- Spring Boot deployed as a single-instance Elastic Beanstalk application.
- Static frontend hosted on Amazon S3.
- Separate CloudFront distributions provide HTTPS for both frontend and backend.
- Backend CloudFront disables caching and forwards all HTTP methods.
- S3 bucket is private and accessible only through Origin Access Control (OAC).
- AWS WAF rate limiting protects both distributions.
- No database is used; imported repositories are stored in memory.

---

# Design Decisions

<details> <summary><strong>Import Pipeline</strong></summary>

Uses shallow cloning (depth=1) because only the latest repository snapshot is needed.
Ignores .git, target, build, and node_modules.
Uses an in-memory ConcurrentHashMap instead of a database.
Import runs synchronously to keep the architecture simple for v1.

</details>

<details> <summary><strong>Parsing</strong></summary>

Parses top-level classes, interfaces, and enums.
Individual parse failures are recorded without stopping the import.
Successfully validated on real Spring Boot repositories.

</details>

<details> <summary><strong>File Serving</strong></summary>

Normalizes requested paths before reading files.
Prevents path traversal outside the cloned repository.

</details>

<details> <summary><strong>Repository Statistics</strong></summary>

Controller, Service, and Repository counts are inferred using naming conventions rather than framework annotations.

</details>

<details> <summary><strong>Dependency Graph</strong></summary>

Uses heuristic type resolution rather than full symbol resolution.
Import statements disambiguate duplicate class names.
Nodes are grouped by package.
Highlighting is derived from state instead of rebuilding the graph.
Lock mode disables all graph interactions.

</details>

<details> <summary><strong>Search</strong></summary>

Search results are capped at 50 entries.
Duplicate class/file matches are automatically removed.

</details>

<details> <summary><strong>Frontend</strong></summary>

Recursive rendering mirrors the repository file tree.
Repository display name is derived from the GitHub URL.
Search executes instantly without debounce for current repository sizes.

</details>

---

# Milestones

- ✅ Repository cloning and indexing
- ✅ JavaParser integration
- ✅ Monaco code viewer
- ✅ Repository statistics
- ✅ Interactive dependency graph
- ✅ Repository search
- ✅ AWS deployment

---

# Future Improvements

Potential v1.5/v2 features:

- REST endpoint detection
- Call graph visualization
- Symbol resolution
- Code smell analysis
- Asynchronous imports
- Background job queue
- Persistent storage
- Multi-user repository history

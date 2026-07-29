# Code Atlas

**Code Atlas** is a full-stack code exploration tool that helps developers understand the structure of Java/Spring Boot repositories without manually reading every file.

Simply paste a public GitHub repository URL, and Code Atlas will:

- Clone the repository
- Index all Java source files
- Parse them into structured metadata
- Browse source code through an IDE-like interface
- Visualize class dependencies
- Search across the entire codebase

---

## Features

- Import any public GitHub Java repository
- Automatic shallow cloning using **JGit**
- Recursive Java source indexing
- AST parsing with **JavaParser**
- Monaco Editor for source code viewing
- Interactive dependency graph built with **React Flow**
- Fast search across classes, methods, and files
- Fault-tolerant parsing (one bad file never stops the import)

---

## Current Status

**Version:** v1 MVP ✅

All planned milestones have been completed.

### Import Pipeline

1. Paste a public GitHub repository URL
2. Backend performs a shallow clone using JGit
3. Repository is indexed and all `.java` files are discovered
4. Every Java file is parsed into structured metadata:
    - Classes
    - Interfaces
    - Enums
    - Fields
    - Methods
    - Imports
    - Inheritance relationships
5. Frontend displays:
    - Collapsible file explorer
    - Monaco code editor
6. Interactive dependency graph visualizes class relationships:
    - Click a class to highlight:
        - Classes it depends on
        - Classes depending on it
7. Search instantly jumps to matching:
    - Class names
    - Method names
    - File names

If a file cannot be parsed, the failure is recorded and skipped without interrupting the remaining import process.

---

# Project Structure

```text
code-atlas/
├── backend/    # Spring Boot API (Java 17, JGit, JavaParser)
└── frontend/   # React + Vite (Monaco, React Flow, Search UI)
```

---

# Tech Stack

### Backend

- Java 17
- Spring Boot
- Maven
- JGit
- JavaParser

### Frontend

- React
- Vite
- Monaco Editor
- React Flow

---

# Requirements

- Java 17+
- Maven 3.9+
- Node.js 18+ (20 LTS recommended)
- Internet access (GitHub, Maven Central, npm)

---

# Running the Project

The application consists of two servers.

## Backend

```bash
cd backend
mvn spring-boot:run
```

Runs at:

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

Runs at:

```
http://localhost:5173
```

Open:

```
http://localhost:5173
```

Paste a public GitHub repository URL (for example):

```
https://github.com/spring-projects/spring-petclinic
```

Click **Import** to begin analysis.

---

# REST API

| Method | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/repos/import` | Import a GitHub repository |
| GET | `/api/repos/{repoId}` | Repository summary and file tree |
| GET | `/api/repos/{repoId}/classes` | Parsed classes and parse failures |
| GET | `/api/repos/{repoId}/files?path=...` | Raw source file |
| GET | `/api/repos/{repoId}/stats` | Repository statistics |
| GET | `/api/repos/{repoId}/graph` | Dependency graph |
| GET | `/api/repos/{repoId}/search?q=...` | Search classes, methods, and files |

Example import request:

```json
POST /api/repos/import

{
  "githubUrl": "https://github.com/user/repository"
}
```

---

# Design Decisions

## Import Pipeline

### Shallow Clone

Repositories are cloned with `depth=1`.

Only the latest snapshot is needed, making imports significantly faster while avoiding unnecessary Git history.

---

### In-Memory Repository Registry

Repositories are stored in a `ConcurrentHashMap`.

For a single-instance demo application, an in-memory registry keeps the architecture simple. A database would only become necessary for persistence or multiple application instances.

---

### Synchronous Import

Clone → Index → Parse occurs within a single request.

This keeps the implementation straightforward for small and medium repositories. If import times become a bottleneck, the next evolution would be an asynchronous job with status polling.

---

### Ignored Directories

The indexer skips directories such as:

- `.git`
- `target`
- `build`
- `node_modules`

This ensures only source code is analyzed.

---

# Parsing

## Top-Level Types Only

Version 1 intentionally parses only:

- Classes
- Interfaces
- Enums

Nested classes, records, and annotation declarations are outside the current scope.

---

## Parse Failure Isolation

Each file is parsed independently.

If one file fails:

- The failure is recorded
- Import continues normally

During testing on **spring-petclinic**, one test file using newer Java pattern matching syntax failed under JavaParser's default language level, while the remaining 43 classes parsed successfully.

---

# File Serving

## Path Traversal Protection

Before reading a requested file:

1. The requested path is normalized.
2. It is verified to still reside inside the cloned repository.

Requests such as:

```text
../../../etc/passwd
```

are therefore rejected.

---

# Repository Statistics

Controller, Service, and Repository counts are determined using naming conventions:

- `*Controller`
- `*Service`
- `*Repository`

instead of framework annotations.

This approach is:

- Fast
- Framework-independent

Known limitation:

A class named `ClinicServiceTests` is **not** counted as a service because it ends with `ServiceTests`, not `Service`.

---

# Dependency Graph

## Heuristic Type Resolution

Dependency edges are created by matching parsed type names rather than performing full Java symbol resolution.

Only classes inside the imported repository become graph nodes.

For example:

```java
OwnerRepository implements JpaRepository
```

produces **no dependency edge** because `JpaRepository` belongs to Spring Data rather than the imported repository.

---

## Import-Based Disambiguation

When multiple classes share the same simple name, imports are used to determine the correct dependency before falling back to the first available match.

---

## Grid Layout

Nodes are arranged by package using a simple grid layout.

No external layout engine (such as Dagre) is used because the focus of the feature is dependency exploration rather than graph aesthetics.

---

## Instant Highlighting

Selecting a node does not rebuild the graph.

A derived React state recalculates node and edge styling, allowing instant highlighting without additional API requests.

---

# Search

Search supports:

- Class names
- Method names
- File names

### Result Limit

Search results are capped at **50** entries to avoid excessive responses for broad queries.

### Duplicate Elimination

If both:

```
Pet
```

and

```
Pet.java
```

match the same query, only the class result is returned.

---

# Frontend

## Recursive File Tree

The file explorer mirrors the JSON directory structure using recursive rendering.

Each folder independently manages its own expanded/collapsed state.

---

## Search Without Debouncing

Search executes on every keystroke.

Because the current dataset is relatively small and search is in-memory, debouncing was intentionally omitted.

A debounce (~300 ms) would become appropriate for significantly larger repositories.

---

# Completed Milestones

- ✅ Clone repository using JGit
- ✅ Recursive Java source indexing
- ✅ JavaParser integration
- ✅ Monaco Editor code browser
- ✅ Repository statistics endpoint
- ✅ Interactive dependency graph
- ✅ Search across classes, methods, and files

---

# Future Enhancements

Potential future work beyond the MVP includes:

- Public cloud deployment
- REST endpoint discovery
- Call graph generation
- Code smell detection
- Architecture visualization
- Symbol resolution using a complete Java classpath
- Support for records, annotations, and nested classes

These were intentionally excluded from Version 1 to keep the project focused, deliverable, and interview-friendly.

---
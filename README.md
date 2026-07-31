# Code Atlas

> A full-stack code exploration tool for understanding Java/Spring Boot repositories without reading every file manually.

<p align="center">
  <img src="docs/Demo.gif" alt="Code Atlas Demo" width="100%">
</p>

---

## Features

* Import any public GitHub Java repository
* Fast shallow cloning using JGit
* Parse Java source into structured metadata with JavaParser
* Browse source code through an IDE-like file explorer
* View files with the Monaco Editor
* Visualize class dependencies with an interactive graph
* Search across classes, methods, and files
* Gracefully recover from individual parsing failures

---

## How it works

1. Paste a public GitHub repository URL.
2. The backend performs a shallow clone using JGit.
3. The repository is indexed and every `.java` file is discovered.
4. JavaParser extracts classes, interfaces, enums, methods, fields, imports, and inheritance.
5. The frontend displays an IDE-style file explorer and source viewer.
6. A dependency graph visualizes relationships between classes.
7. Search lets you instantly jump to classes, methods, or files.

If a file fails to parse, the failure is recorded and skipped without interrupting the rest of the import.

---

## Architecture

```text
               GitHub Repository
                       │
                       ▼
                 JGit Clone
                       │
                       ▼
                Repository Indexer
                       │
                       ▼
                 JavaParser AST
                       │
        ┌──────────────┼──────────────┐
        ▼              ▼              ▼
 File Explorer     Search API   Dependency Graph
        │              │              │
        └──────────────┼──────────────┘
                       ▼
                 React Frontend
```

---

## Tech Stack

| Backend     | Frontend      |
| ----------- | ------------- |
| Java 17     | React         |
| Spring Boot | Vite          |
| Maven       | React Flow    |
| JGit        | Monaco Editor |
| JavaParser  | Axios         |

---

## Project Structure

```text
code-atlas/
├── backend/          Spring Boot API
├── frontend/         React + Vite application
└── docs/
    └── Demo.gif
```

---

## Requirements

* Java 17+
* Maven 3.9+
* Node.js 18+ (20 LTS recommended)
* Internet access for Maven, npm, and cloning public repositories

---

## Running Locally

### Backend

```bash
cd backend
mvn spring-boot:run
```

Runs at:

```
http://localhost:8080
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Runs at:

```
http://localhost:5173
```

Open the frontend and import any public Java repository, for example:

```
https://github.com/spring-projects/spring-petclinic
```

---

## REST API

| Method | Endpoint                             | Description                        |
| ------ | ------------------------------------ | ---------------------------------- |
| POST   | `/api/repos/import`                  | Import a repository                |
| GET    | `/api/repos/{repoId}`                | Repository summary and file tree   |
| GET    | `/api/repos/{repoId}/classes`        | Parsed classes and parse failures  |
| GET    | `/api/repos/{repoId}/files?path=...` | Raw source file                    |
| GET    | `/api/repos/{repoId}/stats`          | Repository statistics              |
| GET    | `/api/repos/{repoId}/graph`          | Dependency graph                   |
| GET    | `/api/repos/{repoId}/search?q=...`   | Search classes, methods, and files |

---

## Design Decisions

<details>
<summary><strong>Import Pipeline</strong></summary>

* Uses **shallow cloning (`depth=1`)** since only the latest repository snapshot is needed.
* Repository metadata is stored in an in-memory `ConcurrentHashMap`.
* Import runs synchronously, keeping the architecture simple for a single-instance application.
* Build artifacts and generated folders (`target`, `build`, `.git`, `node_modules`, etc.) are ignored during indexing.

</details>

<details>
<summary><strong>Parsing</strong></summary>

* Parses top-level classes, interfaces, and enums.
* Extracts fields, methods, inheritance, and imports.
* Parse failures are isolated per file so one malformed file never aborts an import.

</details>

<details>
<summary><strong>File Serving</strong></summary>

* All requested paths are normalized before reading files.
* Prevents directory traversal attacks such as `../../../etc/passwd`.

</details>

<details>
<summary><strong>Repository Statistics</strong></summary>

* Controller, service, and repository counts are inferred from naming conventions.
* Keeps statistics framework-agnostic without depending on annotations.

</details>

<details>
<summary><strong>Dependency Graph</strong></summary>

* Builds relationships using heuristic type resolution.
* Uses imports to disambiguate duplicate class names.
* Groups nodes by package using a lightweight grid layout.
* Selection highlighting is computed client-side for instant interaction.

</details>

<details>
<summary><strong>Search</strong></summary>

* Searches classes, methods, and file names.
* Results are capped at 50 entries.
* Duplicate class/file matches are automatically removed.

</details>

---

## Milestones

* ✅ Repository import and indexing
* ✅ JavaParser integration
* ✅ Monaco Editor source viewer
* ✅ Repository statistics
* ✅ Interactive dependency graph
* ✅ Full-text search

---

## Future Improvements

* Deploy to a live URL (backend + frontend hosting) — in progress
* REST endpoint detection, call graphs, code smell analysis — deliberately
  cut from v1 to keep scope tight and shippable; genuine v1.5/v2 ideas if
  this project continues past the initial portfolio goal

---

## Why I Built This

Reading an unfamiliar Java project file-by-file is slow. Existing tools either require importing the project into a heavyweight IDE or don't provide a high-level structural overview.

Code Atlas focuses on answering questions like:

* What classes exist?
* How are they connected?
* Where is a method defined?
* Which classes depend on this one?
* Where should I start reading?

The goal is to reduce onboarding time by turning an unfamiliar repository into an interactive map that can be explored visually.

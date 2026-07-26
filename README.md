# Code Atlas

Code Atlas analyzes public Java repositories from GitHub by cloning, indexing, and parsing their source code into structured metadata.

The long-term goal is to provide an interactive way to explore a codebase, inspect its structure, and visualize dependencies between classes.

## Current Status

**Milestone 2 complete — Clone, Index & Parse**

The backend import pipeline is fully functional:

1. Submit a public GitHub repository URL.
2. The repository is shallow-cloned using JGit.
3. The repository tree is indexed and `.java` files are identified.
4. Each Java file is parsed with JavaParser.
5. Structured metadata is extracted for top-level classes, interfaces, and enums, including:

    * Package and imports
    * Fields
    * Methods
    * Superclass
    * Implemented interfaces
6. Repository metadata, file structure, and parsed classes are exposed through REST endpoints.

Parse failures are isolated per file. If JavaParser cannot parse a particular file, the failure is recorded and the rest of the repository continues processing normally.

## Requirements

* Java 17+
* Maven 3.9+
* Internet access for Maven dependencies and cloning repositories

## Running the Backend

```bash
cd backend
mvn spring-boot:run
```

The server starts at `http://localhost:8080`.

## API Usage

### Import a Repository

```bash
curl -X POST http://localhost:8080/api/repos/import \
  -H "Content-Type: application/json" \
  -d '{"githubUrl": "https://github.com/spring-projects/spring-petclinic"}'
```

The response includes:

* `repoId`
* `status`
* `totalFiles`
* `javaFileCount`
* Nested `fileTree`

A successful import returns a status of `READY`.

### Get Repository Summary

```bash
curl http://localhost:8080/api/repos/{repoId}
```

Returns the indexed repository summary and file tree.

### Get Parsed Classes

```bash
curl http://localhost:8080/api/repos/{repoId}/classes
```

The response contains:

* `classes`

    * Name
    * Package
    * Kind
    * Superclass
    * Implemented interfaces
    * Fields
    * Methods
    * Imports
* `parseFailures`

    * Files JavaParser could not successfully parse

## Design Decisions

### Shallow Cloning

Repositories are cloned with `depth=1`.

Code Atlas currently analyzes only the latest repository snapshot, so downloading the full Git history would add storage and import time without providing useful functionality.

### In-Memory Repository Registry

Repository state is stored in a thread-safe `ConcurrentHashMap` through `RepoRegistry`.

For the current single-instance application, this keeps the architecture simple. Persistent storage can be introduced when requirements such as restart persistence or multiple application instances make it necessary.

### Synchronous Import Pipeline

Cloning, indexing, and parsing currently happen within the import request.

This is sufficient for small and medium repositories. If repository size begins causing unacceptable request times, the import process can move to an asynchronous job model with status polling.

### Source-Focused Indexing

Generated and dependency directories such as `.git`, `target`, `build`, and `node_modules` are excluded from indexing.

This keeps the resulting file tree focused on the repository's actual source code.

### Top-Level Types Only

The current parser extracts top-level:

* Classes
* Interfaces
* Enums

Nested classes, records, and annotation declarations are intentionally outside the initial scope.

The planned dependency graph only requires top-level types, so deeper parsing can be added later if a feature requires it.

### Parse Failure Isolation

Parsing failures are handled independently for each source file.

A malformed or unsupported Java file is logged and added to `parseFailures` without interrupting the rest of the import.

This behavior has been tested against `spring-petclinic`. One test file using modern `instanceof` pattern matching was unsupported by JavaParser's default language level, but the failure remained isolated while the other **43 classes were parsed successfully**.

## Roadmap

* [x] **Milestone 1 — Clone & Index**

    * Shallow cloning with JGit
    * Repository file-tree traversal
    * Java source detection

* [x] **Milestone 2 — JavaParser Integration**

    * Classes, interfaces, and enums
    * Fields and methods
    * Imports
    * Inheritance and implemented interfaces
    * Per-file parse failure isolation

* [ ] **Milestone 3 — Code Explorer**

    * Frontend file explorer
    * Monaco code viewer
    * Backend API integration

* [ ] **Milestone 4 — Repository Statistics**

    * Statistics derived from parsed repository metadata

* [ ] **Milestone 5 — Dependency Graph**

    * Interactive class dependency visualization using React Flow
    * Core visualization feature of Code Atlas

* [ ] **Milestone 6 — Search**

    * Search by class name
    * Search by method name
    * Search by file name

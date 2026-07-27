# Code Atlas

Paste a public GitHub repository URL, clone it, index its Java files, parse them into structured metadata, and browse the code — with class dependency visualization and search still to come.

## Status: Milestone 3 Complete — Clone, Index, Parse, and Browse

Milestones 1–3 are complete. Code Atlas now works end-to-end as a usable application:

1. Paste a public GitHub repository URL into the frontend.
2. The backend shallow-clones the repository using JGit.
3. The backend walks the repository's file tree and identifies `.java` files.
4. Every `.java` file is parsed using JavaParser into structured metadata:

    * Classes
    * Interfaces
    * Enums
    * Fields
    * Methods
    * Imports
    * Inheritance
5. The frontend displays a collapsible file explorer connected to a Monaco Editor code viewer with Java syntax highlighting.

A single file that fails to parse is recorded as a failure and skipped. It never aborts the rest of the repository import.

---

## Project Structure

```text
code-atlas/
├── backend/    Spring Boot API (Java 17, JGit, JavaParser)
└── frontend/   React + Vite app (File Explorer, Monaco Editor)
```

---

## Requirements

Make sure you have the following installed:

* Java 17+
* Maven 3.9+
* Node.js 18+ (Node.js 20 LTS recommended)
* Internet access for:

    * Maven Central
    * npm
    * Cloning target GitHub repositories

---

## Running the Application

Code Atlas consists of two applications, so run the backend and frontend in separate terminals.

### Backend

```bash
cd backend
mvn spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### Frontend

```bash
cd frontend

# First time only
npm install

npm run dev
```

The frontend runs on:

```text
http://localhost:5173
```

Open `http://localhost:5173` in your browser.

Paste a public GitHub repository URL, for example:

```text
https://github.com/spring-projects/spring-petclinic
```

Then click **Import**.

---

## API Endpoints

The backend endpoints can also be tested directly.

### Import Repository

```http
POST /api/repos/import
```

Request body:

```json
{
  "githubUrl": "https://github.com/spring-projects/spring-petclinic"
}
```

### Repository Summary and File Tree

```http
GET /api/repos/{repoId}
```

Returns repository information and its indexed file tree.

### Parsed Classes

```http
GET /api/repos/{repoId}/classes
```

Returns parsed Java classes and any recorded parse failures.

### File Content

```http
GET /api/repos/{repoId}/files?path=...
```

Returns the raw contents of a file from the imported repository.

---

## Design Decisions

### Shallow Clone (`depth=1`)

Code Atlas currently needs only the latest snapshot of a repository, not its complete Git history.

Using a shallow clone:

* Reduces download size
* Makes imports faster
* Avoids storing Git history that the application does not currently use

---

### In-Memory Repository Registry

`RepoRegistry` uses a `ConcurrentHashMap`.

For a single-instance demo application, this keeps the architecture simple without introducing a database unnecessarily.

A database becomes useful when Code Atlas needs features such as:

* Persistence across application restarts
* Multiple backend instances
* Long-term repository storage

Until then, an in-memory registry is sufficient.

---

### Synchronous Repository Import

Cloning, indexing, and parsing currently happen within the same request.

For small and medium-sized repositories, this keeps the implementation straightforward.

If repository imports eventually become slow enough to affect usability, the import process can be moved to an asynchronous job with a polling/status endpoint.

---

### Ignored Directories

Generated and dependency directories are excluded during repository indexing.

Examples include:

```text
.git/
target/
build/
node_modules/
```

This ensures that the file tree primarily represents source code rather than build output or downloaded dependencies.

---

### Top-Level Types Only

The current parser focuses on top-level:

* Classes
* Interfaces
* Enums

Nested classes, inner classes, records, and annotation declarations are intentionally outside the v1 scope.

The planned dependency graph primarily requires top-level types, so deeper parsing is deferred until there is a concrete need for it.

---

### Per-File Parse Failure Isolation

A malformed or unsupported Java file does not cause the entire repository import to fail.

Instead, the file is:

1. Caught during parsing
2. Logged
3. Added to `parseFailures`
4. Skipped while the remaining files continue processing

This behavior was validated using `spring-petclinic`.

One test file used modern `instanceof` pattern matching that JavaParser's default language level did not recognize. That failure was isolated to the individual file while the other **43 classes** were parsed successfully.

---

### Path-Traversal Protection

The file-serving endpoint:

```http
GET /api/repos/{repoId}/files?path=...
```

does not blindly trust the requested path.

The backend:

1. Resolves the requested path against the repository root.
2. Normalizes the resulting path.
3. Verifies that it still belongs inside the cloned repository directory.
4. Reads the file only after validation.

Without this check, a malicious path such as:

```text
../../../etc/passwd
```

could potentially escape the repository directory and attempt to access arbitrary files on the server.

---

### Recursive File Tree Rendering

The frontend's `FileTreeNode` component recursively renders itself for each child node.

This mirrors the recursive structure returned by the backend:

```text
src/
├── main/
│   ├── java/
│   │   └── Application.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/
        └── ApplicationTests.java
```

Each directory node maintains its own expanded/collapsed state.

---

## Milestones

* [x] **1. Clone + Index**

    * Shallow cloning with JGit
    * Repository file-tree traversal
    * `.java` file detection

* [x] **2. JavaParser Integration**

    * Classes
    * Fields
    * Methods
    * Imports
    * Inheritance
    * Per-file parse failure isolation

* [x] **3. File Explorer + Monaco Code Viewer**

    * Recursive file explorer
    * File selection
    * Backend file-content API
    * Monaco Editor integration
    * Java syntax highlighting

* [ ] **4. Repository Statistics**

    * Statistics derived from the metadata generated during Milestone 2

* [ ] **5. Class Dependency Graph**

    * Interactive visualization using React Flow
    * Planned centerpiece feature of Code Atlas

* [ ] **6. Search**

    * Search by class name
    * Search by method name
    * Search by file name

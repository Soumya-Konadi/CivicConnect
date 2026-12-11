# CivicConnect

CivicConnect is a full-stack civic issue reporting and resolution application. It connects citizens, municipal administrators, and field workers through a single complaint lifecycle, from reporting and assignment through resolution and feedback.

## Project objectives

- Make it straightforward for citizens to report local infrastructure and sanitation issues.
- Provide tracking IDs, status history, notifications, and clear progress updates.
- Give administrators tools to prioritize, search, assign, and analyze complaints.
- Help workers manage assigned work and document completed repairs.
- Keep authorization role-based and persist application data in MySQL.

## Technology stack

| Area | Technologies |
| --- | --- |
| Frontend | React, React Router, Vite, Axios, Recharts, Lucide |
| Backend | Java 21+, Spring Boot 3, Spring Security, Spring Data JPA, Bean Validation |
| Database | MySQL 8+ with Hibernate-managed tables |
| Authentication | JWT bearer tokens and BCrypt password hashing |
| Local evidence storage | Filesystem under `backend/uploads` |
| Testing | JUnit 5, Mockito, Spring Security Test, Oxlint |

## Features

### Citizen

- Register and sign in; new registrations receive the Citizen role.
- Submit complaints with a category, location, description, and optional image.
- Receive a complaint tracking ID and follow complaint history and status.
- View notifications and submit feedback after resolution.

### Administrator

- View current dashboard statistics and complaint analytics.
- Search and filter complaints, update priority, and assign complaints to workers.
- Manage users and complaint categories.
- Export complaint data as CSV.

### Worker

- View complaints assigned to their account.
- Update progress and status, add remarks, and attach resolution evidence.

## Screenshots

These screenshots show public application pages and contain no account or complaint-history data.

### Landing page

![CivicConnect landing page](docs/screenshots/landing.png)

### Sign-in page

![CivicConnect sign-in page](docs/screenshots/login.png)

## System architecture

```mermaid
flowchart LR
    Citizen[Citizen browser]
    Admin[Administrator browser]
    Worker[Worker browser]
    UI[React + Vite frontend<br/>localhost:5173]
    API[Spring Boot REST API<br/>localhost:8080]
    DB[(MySQL<br/>civicconnect_db)]
    Files[(Local upload directory<br/>backend/uploads)]

    Citizen --> UI
    Admin --> UI
    Worker --> UI
    UI -->|Axios /api + JWT| API
    API -->|Spring Data JPA| DB
    API -->|Complaint and resolution images| Files
```

In development, Vite proxies `/api` and `/uploads` to the Spring Boot server. The backend validates JWT bearer tokens and enforces role permissions. Complaint and user records are persisted to MySQL; uploaded images are stored locally for this local-first project.

## Database schema

Hibernate creates or updates the relational tables at startup (`spring.jpa.hibernate.ddl-auto=update`). `database/setup.sql` creates the database and seeds the standard complaint categories; it does not contain application users or complaint records.

```mermaid
erDiagram
    USERS ||--o{ COMPLAINTS : reports
    USERS o|--o{ COMPLAINTS : assigned_worker
    CATEGORIES ||--o{ COMPLAINTS : classifies
    COMPLAINTS ||--o{ COMPLAINT_STATUS_HISTORY : records
    USERS o|--o{ COMPLAINT_STATUS_HISTORY : changes
    USERS ||--o{ NOTIFICATIONS : receives
    COMPLAINTS ||--o| FEEDBACK : receives

    USERS {
        bigint id PK
        string name
        string email UK
        string password
        string phone
        string role
        boolean active
        datetime created_at
    }
    CATEGORIES {
        bigint id PK
        string name UK
        string description
        boolean active
    }
    COMPLAINTS {
        bigint id PK
        string tracking_id UK
        string title
        text description
        bigint category_id FK
        bigint citizen_id FK
        bigint worker_id FK
        string address
        double latitude
        double longitude
        string status
        string priority
        string image_url
        string resolution_image_url
        datetime created_at
        datetime resolved_at
    }
    COMPLAINT_STATUS_HISTORY {
        bigint id PK
        bigint complaint_id FK
        bigint changed_by_id FK
        string status
        string remarks
        datetime created_at
    }
    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
        bigint complaint_id
        string message
        boolean read_flag
        datetime created_at
    }
    FEEDBACK {
        bigint id PK
        bigint complaint_id FK_UK
        int rating
        text comment
        datetime created_at
    }
```

Complaint statuses are `SUBMITTED`, `UNDER_REVIEW`, `ASSIGNED`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`, and `REJECTED`. Priorities are `LOW`, `MEDIUM`, `HIGH`, and `URGENT`. User roles are `CITIZEN`, `ADMIN`, and `WORKER`.

## API endpoints

All paths are relative to `http://localhost:8080`. Protected endpoints require `Authorization: Bearer <JWT>` as returned by login/registration.

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Public | Backend health check |
| `POST` | `/api/auth/register` | Public | Register a citizen |
| `POST` | `/api/auth/login` | Public | Authenticate and receive a JWT |
| `GET` | `/api/auth/me` | Signed-in user | Get current user profile |
| `POST` | `/api/auth/logout` | Signed-in user | Logout response (remove the client token) |
| `GET` | `/api/categories` | Public | List categories |
| `POST` | `/api/categories` | Admin | Create a category |
| `PUT` | `/api/categories/{id}` | Admin | Update a category |
| `DELETE` | `/api/categories/{id}` | Admin | Delete a category |
| `POST` | `/api/complaints` | Citizen | Create a complaint (`multipart/form-data`: `complaint`, optional `image`) |
| `GET` | `/api/complaints/mine` | Citizen | List own complaints with pagination/sort |
| `GET` | `/api/complaints/{id}` | Signed-in user | Get an authorized complaint |
| `GET` | `/api/complaints` | Admin, Worker | Search/filter complaints |
| `PATCH` | `/api/complaints/{id}/status` | Admin, Worker | Update complaint status |
| `PATCH` | `/api/complaints/{id}/assign` | Admin | Assign a worker |
| `PATCH` | `/api/complaints/{id}/progress` | Worker | Update progress; optional `resolutionImage` upload and remarks |
| `GET` | `/api/complaints/assigned` | Worker | List complaints assigned to current worker |
| `POST` | `/api/complaints/{id}/feedback` | Citizen | Submit feedback |
| `GET` | `/api/notifications` | Signed-in user | List current user's notifications |
| `PATCH` | `/api/notifications/{id}/read` | Signed-in user | Mark own notification as read |
| `GET` | `/api/admin/stats` | Admin | Dashboard and analytics aggregates |
| `GET` | `/api/admin/users` | Admin | List users |
| `PATCH` | `/api/admin/users/{id}/active?active=true` | Admin | Activate/deactivate a user |
| `GET` | `/api/admin/export` | Admin | Export complaints as CSV |

## Local installation

### Prerequisites

- Windows 10/11
- Java 21 or newer
- Node.js and npm
- MySQL 8+ running locally

### 1. Get the project

```powershell
git clone https://github.com/Soumya-Konadi/CivicConnect.git
cd CivicConnect
```

### 2. Create the local database

Use the MySQL account already configured on your computer. Create the database/schema with:

```powershell
mysql -u <your-mysql-user> -p < database\setup.sql
```

Enter the password only at MySQL's prompt; do not put it in this command or commit it. The SQL script creates `civicconnect_db` and inserts default categories. Hibernate creates the remaining tables on first backend startup. Existing records are not deleted.

### 3. Configure environment variables

The backend reads environment variables; Spring Boot does **not** load `.env` files by itself. Configure the variables in Windows Environment Variables or the terminal/IDE launch environment. The startup script inherits them and does not contain credentials.

Provide the existing database values using either Spring's standard names or the local aliases:

- `SPRING_DATASOURCE_URL` or `DB_URL` (for example, `jdbc:mysql://127.0.0.1:3306/civicconnect_db`)
- `SPRING_DATASOURCE_USERNAME` or `DB_USERNAME`
- `SPRING_DATASOURCE_PASSWORD` or `DB_PASSWORD`
- `JWT_SECRET` (required; a random key of at least 32 bytes)

`JWT_SECRET` is not a database credential. If it is not configured, `START_PROJECT.bat` creates a cryptographically random key for that launch only; existing login tokens will need to be renewed after restarting. To keep tokens valid across restarts, configure a private persistent `JWT_SECRET` in your Windows user environment.

`frontend/.env.example` documents the frontend's local Vite proxy setting. Copy it to `frontend/.env.development.local` only if you want to override the default proxy. Local environment files are ignored by Git.

### 4. Install frontend packages

Run once after cloning (or after updating the package lockfile):

```powershell
cd frontend
npm ci
cd ..
```

The Maven wrapper is included; it downloads/uses the required Maven distribution on first run.

## Start the application

From the project root, double-click `START_PROJECT.bat`, or run:

```powershell
.\START_PROJECT.bat
```

It starts Spring Boot and waits for `/api/health` before starting Vite, inherits the configured database environment variables, and uses local image storage. It reuses healthy services rather than launching duplicates, and opens the frontend once only when it starts a new frontend server. It does not set or display database credentials.

To run the launcher from a terminal without opening a browser, set `CIVICCONNECT_OPEN_BROWSER=0` for that launch.

The local URLs are:

- Frontend: <http://localhost:5173>
- Backend health: <http://localhost:8080/api/health>
- API documentation: <http://localhost:8080/swagger-ui.html>

### Start services manually

Backend (from the repository root):

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Frontend (in another terminal):

```powershell
cd frontend
npm run dev
```

If `/api/categories` returns HTTP 500 with a `NoClassDefFoundError` for
`AnnotationCollector$TwoAnnotations`, stop the old backend process and restart it
with `START_PROJECT.bat`. If needed, rebuild first with
`cd backend; .\mvnw.cmd clean verify`. This refreshes the packaged backend and its
Jackson dependencies; do not run a stale JAR from `backend\target`.

## Build and test

Backend tests:

```powershell
cd backend
.\mvnw.cmd test
```

Frontend lint and production build:

```powershell
cd frontend
npm run lint
npm run build
```

## Security and local data

- Never commit real `.env` files, database credentials, JWT keys, database dumps, or personal complaint data.
- Passwords are stored as BCrypt hashes. JWT signing uses a locally configured/generated secret.
- Demo users are not seeded by default. Citizen accounts can self-register; optional bootstrap accounts must be explicitly configured outside source control.
- Local image uploads are ignored by Git and remain on the computer running the backend.

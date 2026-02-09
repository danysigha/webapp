# Reactive Web Service - Spring Boot REST API

A production-ready RESTful API built with Spring Boot WebFlux, featuring JWT authentication, user management, and health monitoring. This service uses reactive programming patterns with blocking JPA/PostgreSQL integration.

## Features

- 🔐 **JWT Authentication** - Secure token-based authentication
- 👤 **User Management** - Complete CRUD operations for user accounts
- 🏥 **Health Monitoring** - Database health check endpoint for load balancers
- 🔒 **Security** - BCrypt password hashing, input validation, SQL injection protection
- 📊 **Data Integrity** - Transaction management, JPA auditing, database constraints
- 🐳 **Containerized** - Full Docker support with Docker Compose
- ✅ **Production Ready** - Comprehensive error handling, timeouts, validation

## Tech Stack

- **Framework**: Spring Boot 4.0.2 (WebFlux)
- **Language**: Java 21
- **Database**: PostgreSQL 17
- **Authentication**: HTTP Basic Auth
- **Build Tool**: Gradle
- **Containerization**: Docker & Docker Compose

## Prerequisites

- Docker Desktop (or Docker Engine + Docker Compose)
- Docker Compose v2.x or higher
- Port 8080 and 5432 available on your machine

## Deployment Instructions (Local via Docker Compose)

### 1. Fork the Repository and clone it
```bash
git clone <repo-fork-url>
cd webapp
```

### 2. Configure Environment Variables

Copy the example Docker Compose file and update with your values:
```bash
cp docker-compose.example.yml docker-compose.yml
```

Edit `docker-compose.yml` and replace the following placeholders:

- `<database-name>` - Your PostgreSQL database name (e.g., `assignment1_db`)
- `<database-username>` - Your PostgreSQL username (e.g., `assignment1_user`)
- `<database-password>` - Your PostgreSQL password (e.g., `SecurePassword123!`)

**Example:**
```yaml
services:
  db:
    environment:
      POSTGRES_DB: assignment1_db
      POSTGRES_USER: assignment1_user
      POSTGRES_PASSWORD: SecurePassword123!
  
  app:
    environment:
      POSTGRES_DB: assignment1_db
      POSTGRES_USER: assignment1_user
      POSTGRES_PASSWORD: SecurePassword123!
```

### 3. Build and Run
```bash
# Build and start all services
docker compose up --build

# Or run in detached mode (background)
docker compose up --build -d
```

The application will be available at `http://localhost:8080`

### 4. Verify Installation

Check the health endpoint:
```bash
curl http://localhost:8080/healthz
```

Expected response: `HTTP 200 OK` (empty body)

### 5. Stop the Application

```bash
docker compose down --volumes
```

## API Endpoints

### Public Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/healthz` | Health check endpoint |
| POST | `/v1/user` | Create new user account |

### Protected Endpoints (Requires JWT)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/v1/user/self` | Get current user information |
| PUT | `/v1/user/self` | Update current user information |

## Usage Examples

### 1. Create a User
```bash
curl -X POST http://localhost:8080/v1/user \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "username": "john.doe@example.com",
    "password": "password123"
  }'
```

**Response (201 Created):**
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "username": "john.doe@example.com",
  "accountCreated": "2026-01-29T19:08:10.902756589Z",
  "accountUpdated": "2026-01-29T19:08:10.902756589Z"
}
```

### 2. Authenticate (Get JWT Token)
```bash
curl -X POST http://localhost:8080/api/auth/token \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe@example.com",
    "password": "password123"
  }'
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "john.doe@example.com",
  "expiresAt": 1769709573000
}
```

### 3. Get User Information
```bash
TOKEN="<your-jwt-token>"

curl -X GET http://localhost:8080/v1/user/self \
  -H "Authorization: Bearer $TOKEN"
```

**Response (200 OK):**
```json
{
  "id": 1,
  "first_name": "John",
  "last_name": "Doe",
  "username": "john.doe@example.com",
  "account_created": "2026-01-29T19:08:10.902756Z",
  "account_updated": "2026-01-29T19:08:10.902756Z"
}
```

### 4. Update User Information
```bash
TOKEN="<your-jwt-token>"

curl -X PUT http://localhost:8080/v1/user/self \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "password": "newpassword123"
  }'
```

**Response:** `HTTP 204 No Content`

### 5. Check Application Health
```bash
curl http://localhost:8080/healthz
```

**Response:** `HTTP 200 OK` (database healthy) or `HTTP 503 Service Unavailable` (database down)

## Validation Rules

### User Registration
- **First Name**: Required, 1-100 characters
- **Last Name**: Required, 1-100 characters
- **Username**: Required, valid email format, max 255 characters, unique
- **Password**: Required, 8-128 characters

### User Update
- All fields optional (must provide at least one)
- Same validation rules as registration
- Cannot update: `id`, `username`, `account_created`, `account_updated`

## Error Responses

All errors return a consistent JSON format:
```json
{
  "error": "Error Type",
  "message": "Detailed error message",
  "timestamp": "2026-01-29T19:08:10.902756589Z",
  "path": "/api/endpoint"
}
```

### Common Error Codes

| Code | Description |
|------|-------------|
| 400 | Bad Request - Validation error or malformed request |
| 401 | Unauthorized - Missing or invalid credentials |
| 404 | Not Found - Resource not found |
| 405 | Method Not Allowed - Invalid HTTP method |
| 409 | Conflict - Resource already exists (duplicate username) |
| 415 | Unsupported Media Type - Content-Type must be application/json |
| 503 | Service Unavailable - Database connection failed |

## Testing

Integrated API Tests are automated via the REST Assured library.

### Make the tests executable
```bash
chmod +x gradlew
```

### Build and run the tests
```bash
./gradlew test --no-daemon
```

## Database Management

### Access PostgreSQL
```bash
# Connect to database
docker compose exec db psql -U <your-username> -d <your-database>

# View all users
docker compose exec db psql -U <your-username> -d <your-database> -c "SELECT * FROM users;"

# View health check logs
docker compose exec db psql -U <your-username> -d <your-database> -c "SELECT * FROM health_checks ORDER BY check_datetime DESC LIMIT 10;"
```

### Reset Database
```bash
# Stop and remove volumes
docker compose down --volumes

# Restart (creates fresh database)
docker compose up --build
```

## Maintenance Commands

### View Logs
```bash
# All logs
docker compose logs

# Application logs only
docker compose logs app

# Database logs only
docker compose logs db

# Follow logs in real-time
docker compose logs -f app
```

### Stop Services
```bash
# Stop (keeps data)
docker compose down

# Stop and remove volumes (deletes all data)
docker compose down --volumes
```

### Rebuild Application
```bash
# Rebuild and restart
docker compose up --build

# Force rebuild without cache
docker compose build --no-cache
docker compose up
```

### JWT Token Security

- Tokens expire after 1 hour
- Tokens are signed with HMAC SHA-256
- Store tokens securely on the client (e.g., HttpOnly cookies)

## Architecture

### Technology Choices

- **Spring WebFlux**: Reactive, non-blocking web framework
- **JPA with Schedulers.boundedElastic()**: Handles blocking database calls in reactive context
- **PostgreSQL**: Reliable, feature-rich relational database
- **JWT**: Stateless authentication suitable for microservices

### Database Schema

**users table:**
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    account_created TIMESTAMP NOT NULL,
    account_updated TIMESTAMP NOT NULL
);
```

**health_checks table:**
```sql
CREATE TABLE health_checks (
    check_id BIGSERIAL PRIMARY KEY,
    check_datetime TIMESTAMP NOT NULL
);
```


## Project Structure
```
reactive-web-service/
├── src/
│   └── main/
│       ├── java/com/csye6225/reactive_web_service/
│       │   ├── configuration/      # Security, JWT, Router configs
│       │   ├── exception/          # Custom exceptions
│       │   ├── handler/            # Request handlers
│       │   ├── model/              # JPA entities
│       │   ├── repository/         # Data access layer
│       │   ├── Service/            # Business logic
│       │   └── types/              # DTOs and request/response types
│       └── resources/
│           └── application.yml     # Application configuration
├── Dockerfile
├── docker-compose.yml
├── docker-compose.example.yml
├── build.gradle
└── README.md
```


## Troubleshooting

### Port Already in Use
```bash
# Check what's using port 8080
lsof -i :8080

# Or for port 5432
lsof -i :5432

# Stop the conflicting service or change ports in docker-compose.yml
```

### Database Connection Failed
```bash
# Check if database is running
docker compose ps

# View database logs
docker compose logs db

# Verify environment variables match
docker compose config
```

### Application Won't Start
```bash
# Check application logs
docker compose logs app

# Rebuild without cache
docker compose build --no-cache
docker compose up
```

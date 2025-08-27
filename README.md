# Spring Boot CRUD API with Supabase PostgreSQL

This is a simple CRUD application built with Spring Boot and PostgreSQL (Supabase).

## Features

- ✅ Full CRUD operations for User entity
- ✅ Input validation
- ✅ Global exception handling
- ✅ CORS support
- ✅ PostgreSQL/Supabase integration
- ✅ Search functionality

## Setup Instructions

### 1. Supabase Configuration

1. Create a Supabase account at [supabase.com](https://supabase.com)
2. Create a new project
3. Go to Settings > Database
4. Copy your database credentials

### 2. Update application.properties

Replace the placeholders in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://[YOUR_SUPABASE_HOST]:5432/postgres
spring.datasource.username=[YOUR_SUPABASE_USERNAME]
spring.datasource.password=[YOUR_SUPABASE_PASSWORD]
```

Example:
```properties
spring.datasource.url=jdbc:postgresql://db.abcdefghijklmnop.supabase.co:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=your_password_here
```

### 3. Run the Application

```bash
./gradlew bootRun
```

## API Endpoints

### User CRUD Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| GET | `/api/users/email/{email}` | Get user by email |
| GET | `/api/users/search?name={name}` | Search users by name |
| POST | `/api/users` | Create new user |
| PUT | `/api/users/{id}` | Update user by ID |
| DELETE | `/api/users/{id}` | Delete user by ID |
| GET | `/api/users/health` | Health check |

### Sample User JSON

```json
{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "+1234567890"
}
```

## Testing the API

### 1. Create a User (POST)
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com",
    "phone": "+1234567890"
  }'
```

### 2. Get All Users (GET)
```bash
curl http://localhost:8080/api/users
```

### 3. Get User by ID (GET)
```bash
curl http://localhost:8080/api/users/1
```

### 4. Update User (PUT)
```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Smith",
    "email": "john.smith@example.com",
    "phone": "+1234567890"
  }'
```

### 5. Search Users (GET)
```bash
curl "http://localhost:8080/api/users/search?name=John"
```

### 6. Delete User (DELETE)
```bash
curl -X DELETE http://localhost:8080/api/users/1
```

## Database Schema

The application will automatically create the following table:

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(15),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

## Project Structure

```
src/
├── main/
│   ├── java/com/example/demo/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── entity/          # JPA entities
│   │   ├── exception/       # Exception handlers
│   │   ├── repository/      # Data repositories
│   │   ├── service/         # Business logic
│   │   └── DemoApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── resources/
        └── application-test.properties
```

## Validation Rules

- **Name**: Required, 2-50 characters
- **Email**: Required, valid email format, unique
- **Phone**: Optional, max 15 characters

## Error Handling

The API includes comprehensive error handling:
- Validation errors return detailed field-specific messages
- Duplicate email errors
- Not found errors
- Generic exception handling

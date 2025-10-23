# Habit Tracker Backend

A production-ready, scalable backend application for tracking habits with comprehensive features including authentication, streak tracking, and dashboard analytics.

## 🚀 Features

- **Authentication & Authorization**
  - Email/password registration and login
  - Google OAuth2 integration
  - JWT access and refresh tokens
  - Secure password hashing with BCrypt

- **Habit Management**
  - Create, read, update, and delete habits
  - Habit locking mechanism (prevents deletion except on 1st of month)
  - Unique habit titles per user (configurable)

- **Habit Tracking**
  - Daily habit completion tracking
  - Automatic streak calculations
  - Support for backdated entries
  - Duplicate prevention with database constraints

- **Dashboard & Analytics**
  - Summary statistics
  - Streak information (current and longest)
  - Missed days tracking
  - Date range filtering

- **Security**
  - JWT-based authentication
  - OAuth2 (Google) integration
  - CORS configuration
  - Input validation
  - Global exception handling

## 🏗️ Architecture

- **Layered Architecture**: Controller → Service → Repository
- **Domain-Driven Design**: Business logic encapsulated in services
- **SOLID Principles**: Single responsibility, dependency injection
- **RESTful API**: Standard HTTP methods and status codes
- **Database**: PostgreSQL with Flyway migrations
- **Testing**: Unit tests with JUnit 5 and Mockito

## 🛠️ Technology Stack

- **Java 21** - Latest LTS version
- **Spring Boot 3.2.0** - Application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data access layer
- **PostgreSQL** - Primary database
- **Flyway** - Database migrations
- **MapStruct** - DTO mapping
- **JWT** - Token-based authentication
- **Docker** - Containerization
- **Maven** - Build tool

## 📋 Prerequisites

- Java 21+
- Maven 3.9+
- Docker and Docker Compose
- PostgreSQL 15+ (if running locally)

## 🚀 Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd habit-tracker-backend
```

### 2. Environment Setup

Create a `.env` file in the project root:

```bash
# Database Configuration
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/habittracker
SPRING_DATASOURCE_USERNAME=habittracker
SPRING_DATASOURCE_PASSWORD=password

# JWT Configuration
JWT_SECRET=your-super-secret-jwt-key-change-this-in-production-minimum-256-bits

# OAuth2 Configuration (Google)
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret

# Application Configuration
APP_FRONTEND_URL=http://localhost:3000
```

### 3. Run with Docker Compose

```bash
# Start the application with PostgreSQL
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop the application
docker-compose down
```

### 4. Run Locally (Development)

```bash
# Start PostgreSQL
docker-compose up -d postgres

# Run database migrations
mvn flyway:migrate

# Run the application
mvn spring-boot:run
```

## 📚 API Documentation

Once the application is running, access the API documentation:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

## 🔐 Authentication Endpoints

### Sign Up
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "SecurePassword123!"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "SecurePassword123!"
  }'
```

### Refresh Token
```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "your-refresh-token"
  }'
```

### Google OAuth2
Access the Google OAuth2 flow at:
```
http://localhost:8080/api/auth/oauth2/authorize/google
```

## 📊 Habit Management Endpoints

### Create Habit
```bash
curl -X POST http://localhost:8080/api/habits \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-access-token" \
  -d '{
    "title": "Daily Exercise",
    "description": "30 minutes of cardio"
  }'
```

### Get User's Habits
```bash
curl -X GET "http://localhost:8080/api/habits?page=0&size=20" \
  -H "Authorization: Bearer your-access-token"
```

### Update Habit
```bash
curl -X PUT http://localhost:8080/api/habits/{habitId} \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-access-token" \
  -d '{
    "title": "Updated Exercise",
    "description": "45 minutes of cardio",
    "isActive": true
  }'
```

### Delete Habit
```bash
curl -X DELETE http://localhost:8080/api/habits/{habitId} \
  -H "Authorization: Bearer your-access-token"
```

## 📈 Habit Tracking Endpoints

### Track Habit Completion
```bash
curl -X POST http://localhost:8080/api/habits/{habitId}/track \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-access-token" \
  -d '{
    "date": "2023-12-01",
    "status": "COMPLETED"
  }'
```

### Get Tracking Records
```bash
curl -X GET "http://localhost:8080/api/habits/{habitId}/tracking?from=2023-11-01&to=2023-11-30" \
  -H "Authorization: Bearer your-access-token"
```

### Get Streak Information
```bash
curl -X GET http://localhost:8080/api/habits/{habitId}/streaks \
  -H "Authorization: Bearer your-access-token"
```

## 📊 Dashboard Endpoints

### Get Dashboard Summary
```bash
curl -X GET "http://localhost:8080/api/dashboard/summary?from=2023-11-01&to=2023-11-30" \
  -H "Authorization: Bearer your-access-token"
```

## 🧪 Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

### Run Tests with Coverage
```bash
mvn clean test jacoco:report
```

## 🚀 Production Deployment

### 1. Environment Variables

Set the following environment variables in your production environment:

```bash
# Required
JWT_SECRET=your-super-secret-jwt-key-minimum-256-bits
SPRING_DATASOURCE_URL=jdbc:postgresql://your-db-host:5432/habittracker
SPRING_DATASOURCE_USERNAME=your-db-username
SPRING_DATASOURCE_PASSWORD=your-db-password
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret

# Optional
APP_FRONTEND_URL=https://your-frontend-domain.com
SPRING_PROFILES_ACTIVE=prod
```

### 2. Docker Deployment

```bash
# Build the image
docker build -t habit-tracker-backend .

# Run with environment variables
docker run -d \
  -p 8080:8080 \
  -e JWT_SECRET=your-jwt-secret \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/db \
  -e SPRING_DATASOURCE_USERNAME=user \
  -e SPRING_DATASOURCE_PASSWORD=pass \
  habit-tracker-backend
```

### 3. Kubernetes Deployment

Create a Kubernetes secret:
```bash
kubectl create secret generic habit-tracker-secrets \
  --from-literal=jwt-secret=your-jwt-secret \
  --from-literal=db-password=your-db-password \
  --from-literal=google-client-secret=your-google-secret
```

## 🔧 Configuration

### Application Properties

Key configuration options in `application.yml`:

- `app.jwt.secret`: JWT signing key (REQUIRED)
- `app.jwt.access-token-expiration`: Access token lifetime (default: 15 minutes)
- `app.jwt.refresh-token-expiration`: Refresh token lifetime (default: 30 days)
- `app.habit.unique-title-per-user`: Enforce unique habit titles (default: true)
- `app.frontend.url`: Frontend URL for CORS configuration

### Database Configuration

The application uses Flyway for database migrations. Migration files are located in `src/main/resources/db/migration/`.

To add a new migration:
1. Create a new file: `V{version}__{description}.sql`
2. Place it in the migration directory
3. Flyway will automatically run the migration on startup

## 🔒 Security Features

### JWT Token Management
- Access tokens expire in 15 minutes
- Refresh tokens expire in 30 days
- Tokens can be revoked (in-memory implementation)
- For production, implement Redis or database-backed token revocation

### OAuth2 Integration
- Google OAuth2 login support
- Automatic account linking by email
- Fallback to email/password authentication

### Input Validation
- Jakarta validation annotations
- Custom validation rules
- Global exception handling

## 📝 API Response Format

### Success Response
```json
{
  "data": { ... },
  "timestamp": "2023-12-01T10:00:00Z"
}
```

### Error Response
```json
{
  "timestamp": "2023-12-01T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/habits",
  "details": {
    "title": "Title is required"
  }
}
```

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Issues**
   - Verify PostgreSQL is running
   - Check connection parameters
   - Ensure database exists

2. **JWT Token Issues**
   - Verify JWT_SECRET is set
   - Check token expiration
   - Ensure proper token format

3. **OAuth2 Issues**
   - Verify Google OAuth2 credentials
   - Check redirect URI configuration
   - Ensure proper CORS settings

### Logs

Application logs are available at:
- Docker: `docker-compose logs -f app`
- Local: Console output

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the API documentation
- Review the troubleshooting section

---

**Note**: This is a production-ready scaffold. Remember to:
- Change default passwords and secrets
- Configure proper logging
- Set up monitoring and alerting
- Implement proper backup strategies
- Configure SSL/TLS in production

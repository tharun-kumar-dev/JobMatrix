# JobMatrix - Job Portal Application

A full-stack job portal application built with Spring Boot (Java 21) backend and React frontend, featuring JWT authentication, role-based access control, and job matching functionality.

## Architecture

### Backend (Spring Boot 3.2.2, Java 21)
- **Security**: Spring Security 6.2 with JWT HS512 authentication
- **Database**: MySQL 8.0 with JPA/Hibernate
- **Dependencies**: Maven 3.9+

### Frontend (React 18.2.0)
- **Routing**: React Router v6.22.0
- **State Management**: React Hooks
- **Styling**: Tailwind CSS 3.4.19

## Project Structure

```
backend/
├── src/main/
│   ├── java/com/jobmatrix/
│   │   ├── config/           # Security, CORS, JWT configuration
│   │   ├── controller/       # REST API controllers
│   │   ├── dto/              # Data transfer objects
│   │   ├── model/            # JPA entities
│   │   ├── repository/       # JPA repositories
│   │   └── service/          # Business logic layer
│   └── resources/
│       ├── application.properties
│       └── application-prod.properties
├── src/test/
│   └── java/com/jobmatrix/service/
│       ├── AuthServiceTest.java
│       ├── MatchingServiceTest.java
│       ├── ProfileServiceTest.java
│       ├── RatingServiceTest.java
│       ├── ApplicationServiceTest.java
│       ├── UserServiceTest.java
│       ├── JobServiceTest.java
│       └── AdminServiceTest.java
└── pom.xml

frontend/
├── src/
│   ├── components/         # Reusable UI components
│   ├── pages/              # Route-protected pages
│   ├── services/           # API service layer
│   └── App.js              # Main application
└── package.json
```

## Roles

- **CANDIDATE**: Apply to jobs, upload resumes, view applications
- **EMPLOYER**: Post jobs, manage applications, view ratings
- **ADMIN**: Platform analytics, user management, content moderation

## Database Schema

| Table | Description |
|-------|-------------|
| users | User accounts with username, email, password |
| roles | Role definitions (ROLE_CANDIDATE, ROLE_EMPLOYER, ROLE_ADMIN) |
| user_roles | Many-to-many relationship between users and roles |
| candidate_profiles | Candidate-specific profile data |
| employer_profiles | Employer-specific profile data |
| job_postings | Job listings with skills, salary, location |
| job_applications | Applications with match scores |
| job_ratings | Candidate ratings for jobs |

## API Endpoints

### Authentication
- `POST /api/auth/signin` - User login
- `POST /api/auth/signup` - User registration
- `GET /api/auth/check-username?username=xxx` - Username availability
- `GET /api/auth/check-email?email=xxx` - Email availability

### Profiles
- `GET /api/profiles/candidate/{userId}` - Get candidate profile
- `PUT /api/profiles/candidate/{userId}` - Update candidate profile
- `GET /api/profiles/employer/{userId}` - Get employer profile
- `PUT /api/profiles/employer/{userId}` - Update employer profile
- `POST /api/profiles/candidate/{userId}/resume` - Upload resume

### Jobs
- `GET /api/jobs` - List all jobs
- `POST /api/jobs` - Create job (EMPLOYER)
- `GET /api/jobs/{id}` - Get job details
- `PUT /api/jobs/{id}` - Update job (EMPLOYER)
- `DELETE /api/jobs/{id}` - Delete job (EMPLOYER/ADMIN)

### Applications
- `POST /api/applications/{jobId}` - Apply to job
- `GET /api/applications/candidate/{userId}` - Candidate's applications
- `GET /api/applications/job/{jobId}` - Job's applicants
- `PUT /api/applications/{id}/status` - Update status (EMPLOYER)

### Ratings
- `POST /api/ratings` - Rate a job
- `GET /api/ratings/job/{jobId}` - Job ratings
- `GET /api/ratings/me` - User's own rating

### Admin
- `GET /api/admin/analytics` - Platform statistics
- `DELETE /api/admin/users/{id}` - Delete user
- `DELETE /api/admin/jobs/{id}` - Delete job
- `DELETE /api/admin/applications/{id}` - Delete application

## Configuration

### Environment Variables Required (Production)

```bash
# Database
DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD

# JWT
JWT_SECRET  # 256+ bit secret key
JWT_EXPIRATION_MS

# File Upload
FILE_UPLOAD_DIR

# Email
MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD

# CORS
CORS_ALLOWED_ORIGINS
```

### Development
Default values are provided in `application.properties` for development convenience.

## Running the Application

### Backend
```bash
cd backend
mvn spring-boot:run
```

### Frontend
```bash
cd frontend
npm install
npm start
```

### Production Build
```bash
cd frontend
npm run build
```

## Testing

### Run All Tests
```bash
cd backend
mvn test
```

### Test Coverage
- **Total Tests**: 147
- **Service Layer Tests**: 118
- **Controller Layer Tests**: 25
- **Coverage**: ~95% service layer

## Security Considerations

⚠️ **For production deployment, ensure:**
1. No hardcoded secrets in configuration
2. JWT_SECRET is at least 256 bits and securely generated
3. Database credentials are properly managed
4. CORS origins are restricted to your domains
5. HTTPS is enabled for all endpoints
6. Production profile (`SPRING_PROFILES_ACTIVE=prod`) is used

## File Upload Limits

- **Resume files**: Max 5MB
- **Allowed formats**: PDF, DOC, DOCX
- **Storage**: Configurable via `FILE_UPLOAD_DIR` environment variable

## Job Matching Algorithm

The matching service uses a keyword-based algorithm:
- Skills are split by comma and normalized to lowercase
- Match score = (matched skills / required skills) × 100
- Minimum score: 10%, Maximum: 100%
- Null/empty job skills returns default 50%

## Deployment

### Frontend
```bash
# Build and serve with a static server
npm run build
npx serve -s build
```

### Backend
```bash
# Run with production profile
java -jar target/jobmatrix-backend-1.0.0.jar --spring.profiles.active=prod
```

## License

This project is for educational and demonstration purposes.
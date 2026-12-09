# JobMatrix - API Integration Map

This document provides detailed mapping between frontend API calls and backend REST endpoints.

**Note**: All backend endpoints are prefixed with `/api`. The frontend axios configuration sets `baseURL` to `http://localhost:8083/api`, so frontend calls like `api.get('/auth/login')` resolve to `POST /api/auth/login`.

---

## Table of Contents

1. [Authentication Endpoints](#authentication-endpoints)
   - [POST /api/auth/register](#post-apiauthregister-register-a-new-user-account)
   - [POST /api/auth/login](#post-apiauthlogin-authenticate-user-and-receive-jwt)
2. [Job Endpoints](#job-endpoints)
   - [GET /api/jobs](#get-apijobs-get-all-jobs)
   - [GET /api/jobs/search](#get-apijobsssearch-search-jobs-with-optional-filters)
   - [GET /api/jobs/{id}](#get-apijobssfind-id-get-single-job-by-id-public-endpoint)
   - [POST /api/jobs](#post-apijobs-create-a-new-job-posting-employer-only)
   - [PUT /api/jobs/{id}](#put-apijobsid-update-job-employer-only)
   - [DELETE /api/jobs/{id}](#delete-apijobsid-delete-job-employer-only)
   - [GET /api/jobs/employer/{employerId}](#get-apijobsemployeremployerid-get-jobs-by-employer)
3. [Application Endpoints](#application-endpoints)
   - [POST /api/applications/apply](#post-apiapplicationsapply-apply-for-a-job)
   - [GET /api/applications/candidate/{candidateId}](#get-apiapplicationscandidatcandidatid-get-candidate-applications)
   - [GET /api/applications/job/{jobId}](#get-apiapplicationsjobjobid-get-job-applicants)
   - [GET /api/applications/job/{jobId}/candidates](#get-apiapplicationsjobjobidcandidates-get-job-applicants-with-details)
   - [PUT /api/applications/{id}/status](#put-apiapplicationsidstatus-update-application-status)
4. [Profile Endpoints](#profile-endpoints)
   - [GET /api/profiles/candidate/{userId}](#get-apiprofilescandidatusercandidateid-get-candidate-profile)
   - [PUT /api/profiles/candidate/{userId}](#put-apiprofilescandidatusercandidateid-update-candidate-profile)
   - [POST /api/profiles/candidate/{userId}/resume](#post-apiprofilescandidatusercandidateidresume-upload-resume)
   - [GET /api/profiles/candidate/{userId}/resume/download](#get-apiprofilescandidatusercandidateidresumedownload-download-resume)
   - [GET /api/profiles/employer/{userId}](#get-apiprofilesemployerusern-employer-profile)
   - [PUT /api/profiles/employer/{userId}](#put-apiprofilesemployerusern-employer-profile)
5. [Rating Endpoints](#rating-endpoints)
   - [POST /api/ratings](#post-apiratings-submit-a-rating-for-a-job)
   - [GET /api/ratings/job/{jobId}](#get-apiratingsjobjobid-get-ratings-for-a-job)
6. [Admin Endpoints](#admin-endpoints)
   - [GET /api/admin/analytics](#get-apiadminanalytics-get-platform-statistics)
   - [GET /api/admin/users](#get-apiadminusers-get-all-users)
   - [DELETE /api/admin/users/{id}](#delete-apiadminusersid-delete-user)
   - [GET /api/admin/jobs](#get-apiadminjobs-get-all-jobs)
   - [DELETE /api/admin/jobs/{id}](#delete-apiadminjobsid-delete-job)
   - [GET /api/admin/applications](#get-apiadminapplications-get-all-applications)
   - [DELETE /api/admin/applications/{id}](#delete-apiadminapplicationsid-delete-application)

---

## Authentication Endpoints

### POST /api/auth/register
**Purpose**: Register a new user account

**Request Body**:
```json
{
  "username": "string (min 3 chars)",
  "email": "string (valid email format)",
  "password": "string (min 8 chars, uppercase, number, special char)",
  "role": "ROLE_CANDIDATE | ROLE_EMPLOYER"
}
```

**Frontend Usage**:
- `Register.js` - Form submission
- Validates password strength before sending
- Auto-fetches JWT after successful registration
- Stores user in localStorage with `token`, `userId`, `username`, `email`, `roles`
- Response format: Returns plain string "User registered successfully"

**Response (Success)**:
```
"User registered successfully"
```
Or returns `AuthResponse` object on login after registration.

**Response (Error)**:
- 400: "Username is already taken" or "Email is already in use"
- 500: Server error message

---

### POST /api/auth/login
**Purpose**: Authenticate user and receive JWT

**Request Body**:
```json
{
  "username": "string",
  "password": "string"
}
```

**Frontend Usage**:
- `Login.js` - Form submission
- Demo credentials pre-filled for testing:
  - Candidate: `john_doe` / `password123`
  - Employer: `techcorp_recruiter` / `password123`
  - Admin: `admin_user` / `password123`
- Auto-navigates to home on success
- Stores JWT in localStorage

**Response (Success)**:
```json
{
  "token": "eyJhbGciOiJIUzUxIiJ9...",
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "roles": ["ROLE_CANDIDATE"]
}
```

**Response (Error)**:
- 401: "Invalid username or password"
- 500: "Cannot connect to server" (network error)

---

## Job Endpoints

### GET /api/jobs
**Purpose**: List all ACTIVE jobs (public endpoint - no authentication required)

**Frontend Usage**:
- `JobListings.js` - Page load
- Only ACTIVE jobs are returned so candidates don't see expired/closed listings

**Response (Success - 200)**:
```json
[
  {
    "id": 1,
    "title": "Software Engineer",
    "description": "Job description...",
    "requirements": "Requirements...",
    "skillsRequired": "JavaScript, React, Node.js, AWS",
    "location": "Remote",
    "jobType": "FULL_TIME",
    "salaryMin": 80000,
    "salaryMax": 120000,
    "applicationCount": 5,
    "averageRating": 4.5,
    "status": "ACTIVE"
  }
]
```

---

### GET /api/jobs/search
**Purpose**: Search jobs with optional filters

**Query Parameters**:
| Parameter | Type | Description |
|-----------|------|-------------|
| `title` | string | Search by job title or keywords |
| `location` | string | Search by location |
| `jobType` | string | FULL_TIME, PART_TIME, CONTRACT, REMOTE |
| `minSalary` | number | Minimum salary filter |

**Frontend Usage**:
- `JobListings.js` - Search form + page load
- Filters applied on search button click
- Falls back to `SAMPLE_JOBS` array on error (problem: hides backend issues)

**Response (Success - 200)**:
```json
[
  {
    "id": 1,
    "title": "Software Engineer",
    "skillsRequired": "JavaScript, React, Node.js, AWS",
    "location": "Remote",
    "jobType": "FULL_TIME",
    "salaryMin": 80000,
    "salaryMax": 120000,
    "applicationCount": 5,
    "averageRating": 4.5,
    "status": "ACTIVE"
  }
]
```

---

### GET /jobs/{id}
**Purpose**: Get detailed job posting by ID

**Path Parameters**:
- `id`: Job ID

**Frontend Usage**:
- `JobDetail.js` - Page load when viewing individual job
- Fetches job details and associated ratings

**Response (Success - 200)**:
```json
{
  "id": 1,
  "title": "Software Engineer",
  "description": "Job description...",
  "requirements": "Requirements...",
  "skillsRequired": "Skills...",
  "location": "Remote",
  "jobType": "FULL_TIME",
  "salaryMin": 80000,
  "salaryMax": 120000,
  "applicationCount": 5,
  "averageRating": 4.5,
  "matchScore": 85,
  "status": "ACTIVE"
}
```

**Response (Error - 404)**:
```json
{}
```

---

### POST /jobs (Employer Only)
**Purpose**: Create a new job posting

**Request Body**:
```json
{
  "title": "string (required)",
  "description": "string",
  "requirements": "string",
  "skillsRequired": "string (comma-separated)",
  "location": "string",
  "jobType": "FULL_TIME | PART_TIME | CONTRACT | REMOTE",
  "salaryMin": "number",
  "salaryMax": "number",
  "status": "ACTIVE | INACTIVE"
}
```

**Frontend Usage**:
- `PostJob.js` - Employer creates new job
- Requires ROLE_EMPLOYER authentication
- The `employerId` is taken from JWT, not from request body

**Response (Success - 200)**:
```json
{
  "id": 10,
  "title": "...",
  // ... job fields
}
```

---

### PUT /jobs/{id} (Employer)
**Purpose**: Update existing job posting (owner only)

**Request Body**:
```json
{
  "title": "string",
  "description": "string",
  "requirements": "string",
  "skillsRequired": "string",
  "location": "string",
  "jobType": "FULL_TIME | PART_TIME | CONTRACT | REMOTE",
  "salaryMin": "number",
  "salaryMax": "number",
  "status": "ACTIVE | INACTIVE"
}
```

**Frontend Usage**:
- Employer editing own job posting

**Authorization**: Returns 403 if trying to edit another employer's job

**Response (Success - 200)**:
```json
{
  "id": 1,
  "title": "Updated Title",
  // ... updated fields
}
```

---

### DELETE /jobs/{id} (Employer)
**Purpose**: Delete job posting (owner only)

**Frontend Usage**:
- Employer dashboard - delete job button

**Authorization**: Returns 403 if trying to delete another employer's job

**Response (Success - 200)**:
```json
{}
```

---

### GET /api/jobs/employer/{employerId}
**Purpose**: Get all jobs posted by a specific employer

**Frontend Usage**:
- `EmployerDashboard.js` - List employer's jobs
- Unlike `/api/jobs`, this returns ALL jobs (including INACTIVE)

**Response (Success - 200)**:
```json
[
  {
    "id": 1,
    "title": "Software Engineer",
    "skillsRequired": "JavaScript, React, Node.js",
    "location": "Remote",
    "jobType": "FULL_TIME",
    "salaryMin": 80000,
    "salaryMax": 120000,
    "applicationCount": 5,
    "averageRating": 4.5,
    "status": "ACTIVE",
    "createdAt": "2026-01-15T10:00:00"
  }
]
```

---

## Application Endpoints

### POST /api/applications/apply
**Purpose**: Candidate applies to a job

**Request Body**:
```json
{
  "jobId": 1
}
```

**Frontend Usage**:
- `JobDetail.js` - Apply button (candidate only)
- Returns match score from skill matching algorithm

**Backend Logic**:
1. Validates job exists and is ACTIVE
2. Validates candidate has profile
3. Checks if already applied (prevents duplicate)
4. Runs MatchingService to calculate match percentage
5. Creates application with status "APPLIED"
6. Increments job's applicationCount
7. Sends email notification

**Response (Success - 200)**:
```json
{
  "id": 1,
  "jobId": 1,
  "candidateId": 1,
  "matchScore": 85.0,
  "status": "APPLIED",
  "appliedAt": "2026-01-15T10:00:00"
}
```

**Response (Error)**:
- 400: "Job not found", "This job is no longer accepting applications", or "You have already applied for this job"
- 401: "Unable to determine authenticated user"

---

### GET /api/applications/candidate/{candidateId}
**Purpose**: Get all applications by authenticated candidate

**Frontend Usage**:
- Candidate views their applications

**Authorization**: Returns 403 if user doesn't match candidateId

**Response (Success - 200)**:
```json
[
  {
    "id": 1,
    "jobId": 1,
    "candidateId": 1,
    "status": "APPLIED",
    "appliedAt": "2026-01-15T10:00:00",
    "matchScore": 85.0
  }
]
```

---

### GET /api/applications/job/{jobId}
**Purpose**: Get all applications for a specific job (employer)

**Path Parameters**:
- `jobId`: Job ID

**Frontend Usage**:
- Employer views applicants for their job

**Authorization**: Requires ROLE_EMPLOYER

**Response (Success - 200)**:
```json
[
  {
    "id": 1,
    "jobId": 1,
    "candidateId": 1,
    "status": "APPLIED",
    "appliedAt": "2026-01-15T10:00:00",
    "matchScore": 85.0
  }
]
```

---

### GET /api/applications/job/{jobId}/candidates
**Purpose**: Get all applications for a job with full candidate details

**Path Parameters**:
- `jobId`: Job ID

**Frontend Usage**:
- Employer views applicant details including name, email, skills, resume path

**Response (Success - 200)**:
```json
[
  {
    "id": 1,
    "jobId": 1,
    "candidateId": 1,
    "candidateName": "John Doe",
    "candidateTitle": "Software Engineer",
    "candidatePhone": "555-123-4567",
    "candidateSkills": "JavaScript, React, Node.js",
    "candidateYearsExperience": 3,
    "resumePath": "uploads/resumes/1735689600000_resume.pdf",
    "candidateEmail": "john@example.com",
    "coverLetter": null,
    "status": "APPLIED",
    "matchScore": 85.0,
    "appliedAt": "2026-01-15T10:00:00"
  }
]
```

---

### PUT /api/applications/{id}/status
**Purpose**: Update application status

**Request**: URL parameter `?status=INTERVIEWING|OFFERED|HIRED|REJECTED`

**Frontend Usage**:
- Employer updates application status

**Backend Logic**:
1. Verifies employer owns the job
2. Updates status
3. Sends email notification to candidate

**Response (Success - 200)**:
```json
{
  "id": 1,
  "status": "INTERVIEWING",
  "matchScore": 85.0,
  "appliedAt": "2026-01-15T10:00:00",
  "jobId": 1,
  "candidateId": 1
}
```

---

## Profile Endpoints

### GET /api/profiles/candidate/{userId}
**Purpose**: Get candidate profile

**Frontend Usage**:
- `Profile.js` - Page load
- Also used in navbar to get user info

**Authorization**: Returns 403 if user doesn't match userId

**Response (Success - 200)**:
```json
{
  "id": 1,
  "userId": 1,
  "fullName": "John Doe",
  "title": "Software Engineer",
  "skills": "JavaScript, React, Node.js",
  "resumePath": "uploads/resumes/1735689600000_resume.pdf",
  "yearsExperience": 3,
  "phone": "555-123-4567",
  "bio": "Software engineer with 3 years experience..."
}
```

---

### PUT /api/profiles/candidate/{userId}
**Purpose**: Update candidate profile

**Request Body**:
```json
{
  "fullName": "John Doe",
  "title": "Software Engineer",
  "skills": "JavaScript, React, Node.js, AWS",
  "yearsExperience": 3,
  "phone": "555-123-4567",
  "bio": "Brief summary...",
  "resumePath": "uploads/resumes/..."  // Optional, set via upload
}
```

**Frontend Usage**:
- `Profile.js` - Profile edit form

**Response (Success - 200)**:
```json
{
  "id": 1,
  "userId": 1,
  "fullName": "John Doe Updated",
  "skills": "JavaScript, React, Node.js, TypeScript",
  "yearsExperience": 4,
  "phone": "555-123-4567",
  "title": "Senior Software Engineer",
  "bio": "Updated bio..."
}
```

---

### POST /api/profiles/candidate/{userId}/resume
**Purpose**: Upload resume file (multipart/form-data)

**Request**: multipart/form-data
| Field | Type | Description |
|-------|------|-------------|
| `file` | File | Resume PDF/DOC/DOCX (max 5MB) |

**Frontend Usage**:
- `Profile.js` - Resume upload form

**Backend Validation**:
- File type: PDF, DOC, DOCX only (extension check)
- Size: Maximum 5MB
- Default skills set: "Java, Spring Boot, React, JavaScript, SQL" if not provided

**Response (Success - 200)**:
```json
{
  "id": 1,
  "userId": 1,
  "fullName": "John Doe",
  "skills": "Java, Spring Boot, React, JavaScript, SQL",
  "resumePath": "uploads/resumes/1735689600000_resume.pdf",
  "title": null,
  "phone": null,
  "bio": null,
  "yearsExperience": 0
}
```

---

### GET /api/profiles/candidate/{userId}/resume/download
**Purpose**: Download current user's resume (returns binary)

**Frontend Usage**:
- `Profile.js` - Download resume button

**Response**: Binary stream with:
- `Content-Disposition: attachment; filename="resume.pdf"`
- `Content-Type: application/pdf` (or appropriate type)

**Authorization**: Returns 403 if user doesn't match userId

---

### GET /api/profiles/employer/{userId}
**Purpose**: Get employer profile

**Frontend Usage**:
- Employer dashboard

**Authorization**: Returns 403 if user doesn't match userId

**Response (Success - 200)**:
```json
{
  "id": 1,
  "userId": 1,
  "companyName": "Tech Corp",
  "industry": "Software Development",
  "location": "San Francisco, CA",
  "website": "https://techcorp.com",
  "description": "Leading software development company..."
}
```

---

### PUT /api/profiles/employer/{userId}
**Purpose**: Update employer profile

**Request Body**:
```json
{
  "companyName": "Tech Corp Updated",
  "industry": "Software Development",
  "location": "San Francisco, CA",
  "website": "https://techcorp.com",
  "description": "Updated company description..."
}
```

**Response (Success - 200)**:
```json
{
  "id": 1,
  "userId": 1,
  "companyName": "Tech Corp Updated",
  "industry": "Software Development",
  "location": "San Francisco, CA",
  "website": "https://techcorp.com",
  "description": "Updated company description..."
}
```

---

## Rating Endpoints

### POST /api/ratings
**Purpose**: Submit a rating for a job

**Request Body**:
```json
{
  "jobId": 1,
  "rating": 5,
  "comment": "Great opportunity, good company culture"
}
```

**Frontend Usage**:
- `JobDetail.js` - Rating form (candidate only)
- Only available if user has applied to the job

**Backend Validation**:
- User must be candidate
- User must have applied to the job
- One rating per candidate-job pair

**Response (Success - 200)**:
```json
{
  "id": 1,
  "jobId": 1,
  "userId": 1,
  "rating": 5,
  "comment": "Great opportunity...",
  "createdAt": "2026-01-16T10:00:00"
}
```

---

### GET /api/ratings/job/{jobId}
**Purpose**: Get all ratings for a job

**Path Parameters**:
- `jobId`: Job ID

**Frontend Usage**:
- `JobDetail.js` - Display ratings section

**Response (Success - 200)**:
```json
[
  {
    "id": 1,
    "jobId": 1,
    "userId": 1,
    "rating": 5,
    "comment": "Great opportunity",
    "createdAt": "2026-01-16T10:00:00"
  }
]
```

---

## Admin Endpoints

### GET /api/admin/analytics
**Purpose**: Get platform statistics

**Frontend Usage**:
- `AdminDashboard.js` - Overview cards

**Response (Success - 200)**:
```json
{
  "totalUsers": 50,
  "totalJobs": 100,
  "totalApplications": 200,
  "activeJobs": 75,
  "pendingApplications": 150,
  "averageMatchScore": 78.5
}
```

---

### GET /api/admin/users
**Purpose**: Get all users for administration

**Frontend Usage**:
- Admin dashboard - user management

**Response (Success - 200)**:
```json
[
  {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "roles": ["ROLE_CANDIDATE"],
    "createdAt": "2026-01-15T10:00:00"
  }
]
```

---

### DELETE /api/admin/users/{id}
**Purpose**: Delete user account (admin)

**Response (Success - 200)**:
```json
{}
```

---

### GET /api/admin/jobs
**Purpose**: Get all job postings (admin view - includes all statuses)

**Frontend Usage**:
- Admin dashboard - job management

**Response (Success - 200)**:
```json
[
  {
    "id": 1,
    "title": "Software Engineer",
    "location": "Remote",
    "jobType": "FULL_TIME",
    "salaryMin": 80000,
    "salaryMax": 120000,
    "employerId": 1,
    "applicationCount": 5,
    "averageRating": 4.5,
    "status": "ACTIVE"
  }
]
```

---

### DELETE /api/admin/jobs/{id}
**Purpose**: Delete any job posting (admin)

**Response (Success - 200)**:
```json
{}
```

---

### GET /api/admin/applications
**Purpose**: Get all applications (admin view) with enriched data

**Frontend Usage**:
- Admin dashboard - application overview

**Response (Success - 200)**:
```json
[
  {
    "id": 1,
    "jobId": 1,
    "candidateId": 1,
    "coverLetter": null,
    "status": "APPLIED",
    "matchScore": 85.0,
    "appliedAt": "2026-01-15T10:00:00",
    "job": {
      "id": 1,
      "title": "Software Engineer",
      "location": "Remote",
      "salaryMin": 80000,
      "salaryMax": 120000,
      "jobType": "FULL_TIME",
      "status": "ACTIVE",
      "description": "Job description...",
      "employer": {
        "id": 1,
        "username": "techcorp_recruiter",
        "email": "techcorp@example.com"
      }
    },
    "candidate": {
      "id": 1,
      "username": "john_doe",
      "email": "john@example.com"
    }
  }
]
```

---

### DELETE /api/admin/applications/{id}
**Purpose**: Delete application (admin)

**Response (Success - 200)**:
```json
{}
```

---

## Axios Interceptors (Frontend API Configuration)

### Request Interceptor
```javascript
// Adds JWT token to Authorization header
config.headers.Authorization = `Bearer ${user.token}`;
```

### Response Interceptor
```javascript
// Handles 401 errors by clearing user and redirecting to login
if (response.status === 401) {
  localStorage.removeItem('user');
  window.location.href = '/login';
}
```

---

## JWT Token Structure

### Header
```json
{
  "alg": "HS512",
  "typ": "JWT"
}
```

### Payload
```json
{
  "sub": "john_doe",
  "authorities": ["ROLE_CANDIDATE"],
  "iat": 1735689600,
  "exp": 1735776000
}
```

### Token Usage
- Stored in `localStorage.user.token`
- Automatically added to request headers via interceptor
- Validated by `JwtAuthenticationFilter` on each request

---

## Error Response Format

### Standard Error Structure
```json
{
  "timestamp": "2026-01-15T10:00:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Username is already taken",
  "path": "/auth/register"
}
```

---

## Frontend-Backend API Mapping

| Frontend File | Backend Controller | API Endpoints |
|---------------|-------------------|---------------|
| `Login.js` | `AuthController` | `POST /api/auth/login` |
| `Register.js` | `AuthController` | `POST /api/auth/register` |
| `JobListings.js` | `JobController` | `GET /api/jobs`, `GET /api/jobs/search` |
| `JobDetail.js` | `JobController`, `ApplicationController`, `RatingController` | `GET /api/jobs/{id}`, `GET /api/ratings/job/{id}` |
| `Profile.js` | `ProfileController` | `GET /api/profiles/candidate/{userId}`, `PUT /api/profiles/candidate/{userId}`, `POST /api/profiles/candidate/{userId}/resume`, `GET /api/profiles/candidate/{userId}/resume/download` |
| `EmployerDashboard.js` | `JobController`, `ApplicationController` | `GET /api/jobs/employer/{employerId}`, `GET /api/applications/job/{jobId}/candidates` |
| `Applications.js` | `ApplicationController` | `GET /api/applications/candidate/{candidateId}` |
| `AdminDashboard.js` | `AdminController` | `GET /api/admin/analytics`, `GET /api/admin/users`, `GET /api/admin/jobs`, `GET /api/admin/applications` |

---

## Known Issues

1. **Demo Credentials Hardcoded**: `Login.js` contains demo credentials with `password123` - security concern for production
2. **Frontend Fallback**: `JobListings.js` uses sample data on API failure, masking backend issues
3. **No Service Layer**: Controllers call repositories directly, violating separation of concerns
4. **Missing Status Parameter**: `DELETE /api/jobs/{id}` should use soft delete instead of hard delete
5. **Resume Authorization**: Resume download endpoint has limited authorization enforcement
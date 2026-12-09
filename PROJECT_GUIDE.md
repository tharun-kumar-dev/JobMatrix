# JobMatrix - Project Guide for Beginners

> **Welcome!** This guide explains the JobMatrix codebase in simple terms, perfect for junior developers or anyone new to full-stack development. Think of it as a "codebase tour" with a friendly guide.

---

## 🎬 What is JobMatrix?

Imagine **LinkedIn meets Indeed**, but simplified for learning. JobMatrix is a **job portal website** where three types of people interact:

| User Type | What They Do | Real-World Equivalent |
|-----------|--------------|----------------------|
| **Candidate** (Job Seeker) | Browse jobs, upload resume, apply, track applications | You looking for a job |
| **Employer** (Recruiter) | Post jobs, review applicants, accept/reject candidates | HR person hiring |
| **Admin** (Platform Owner) | See everything, delete bad content, view stats | Platform moderator |

---

## 🏗 How the Project is Organized

```
JobMatrix/
├── backend/      # The "Brain" - Java Spring Boot API
├── frontend/     # The "Face" - React Website
└── database/     # The "Memory" - MySQL (defined in backend)
```

### The Big Picture: How Data Flows

```
┌─────────────┐     HTTP Request      ┌─────────────┐     SQL Query     ┌─────────────┐
│  Your Web   │ ────────────────────► │  Backend    │ ───────────────►  │  Database   │
│  Browser    │                       │  (Java)     │                   │  (MySQL)    │
│  (React)    │ ◄──────────────────── │             │ ◄──────────────── │             │
└─────────────┘     JSON Response     └─────────────┘     Query Result   └─────────────┘
```

**Simple analogy:**
- **Frontend** = Restaurant dining area (what customers see)
- **Backend** = Kitchen (where food is prepared)
- **Database** = Pantry (where ingredients are stored)
- **API** = Waiters carrying orders between dining area and kitchen

---

## 🧠 Backend Deep Dive (The "Brain")

### Technology: **Spring Boot 3.2 + Java 21**

Spring Boot is like a **smart kitchen appliance** - it handles the boring stuff (plumbing, wiring) so you focus on cooking (business logic).

### Folder Structure Explained

```
backend/src/main/java/com/jobmatrix/
├── config/           # 🔧 "Settings & Setup"
│   ├── SecurityConfig.java      # Who can enter which doors
│   ├── JwtTokenProvider.java    # Creates/validates ID cards (tokens)
│   ├── JwtAuthenticationFilter  # Checks ID cards at every door
│   └── CorsConfig.java          # Allows frontend to talk to backend
├── controller/       # 🚪 "Front Door - Receives Requests"
│   ├── AuthController.java      # Login/Register
│   ├── JobController.java       # Job CRUD operations
│   ├── ApplicationController.java # Apply to jobs, manage apps
│   ├── ProfileController.java   # User profiles & resumes
│   ├── RatingController.java    # Company ratings
│   └── AdminController.java     # Admin-only powers
├── service/          # 🧠 "Business Logic - The Chef"
│   ├── CurrentUserService.java  # "Who am I right now?"
│   ├── MatchingService.java     # "How well does candidate match job?"
│   ├── NotificationService.java # "Send email notifications"
│   └── CustomUserDetailService  # Spring Security integration
├── repository/       # 💾 "Data Access - Talks to Database"
│   ├── UserRepository.java
│   ├── JobPostingRepository.java
│   ├── JobApplicationRepository.java
│   └── ... (one per database table)
├── model/            # 📋 "Data Shapes - Database Tables as Java Objects"
│   ├── User.java
│   ├── JobPosting.java
│   ├── JobApplication.java
│   ├── CandidateProfile.java
│   ├── EmployerProfile.java
│   ├── JobRating.java
│   └── Role.java
├── dto/              # 📦 "Data Packages - What travels over API"
│   ├── LoginRequest.java
│   ├── RegisterRequest.java
│   ├── AuthResponse.java
│   └── ApplicationWithCandidateDTO.java
├── exception/        # 🚨 "Error Handling"
│   └── GlobalExceptionHandler.java
└── JobMatrixApplication.java  # 🚀 "Main Entry Point"
```

### Key Concepts Explained Simply

#### 1. **Controllers = Restaurant Hosts**
They greet requests, check if you're allowed in, then delegate to the kitchen (service).

```java
// Simple analogy: "Table for 2? Let me check if you have a reservation."
@GetMapping("/jobs")
public List<Job> getAllJobs() {
    return jobRepository.findByStatus("ACTIVE"); // Ask kitchen for active jobs
}
```

#### 2. **Services = Chefs**
They contain the actual cooking logic - business rules, calculations, orchestration.

```java
// "Calculate how well this candidate matches the job requirements"
public double calculateMatchScore(String candidateSkills, String jobSkills) {
    // ... matching algorithm ...
}
```

#### 3. **Repositories = Pantry Access**
They know how to fetch/store ingredients (data) without you writing SQL.

```java
// "Find all jobs posted by employer #123"
List<JobPosting> findByEmployerId(Long employerId);
```

#### 4. **Entities = Ingredient Labels**
They define what each database table looks like.

```java
@Entity
@Table(name = "job_postings")
public class JobPosting {
    @Id @GeneratedValue
    private Long id;
    private String title;
    private String skillsRequired;
    // ... getters/setters
}
```

#### 5. **DTOs = Takeout Containers**
They package data safely for delivery over the network (API).

```java
// Only send what the frontend needs, not the whole User object
public class AuthResponse {
    private String token;
    private String username;
    private Set<String> roles; // Not the password!
}
```

---

## 🔐 Security: The Bouncer System

### How Authentication Works (Step by Step)

```
1. USER LOGS IN
   POST /api/auth/login {username, password}
   
   ▼
   
2. SERVER CHECKS CREDENTIALS
   - Finds user in database
   - Verifies password with BCrypt
   
   ▼
   
3. SERVER CREATES JWT TOKEN
   "Here's your VIP pass: eyJhbGciOiJIUzI1NiJ9..."
   Contains: username, roles (CANDIDATE/EMPLOYER/ADMIN), expiry
   
   ▼
   
4. BROWSER STORES TOKEN
   localStorage.setItem('user', {token, username, roles})
   
   ▼
   
5. EVERY FUTURE REQUEST
   Header: Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
   
   ▼
   
6. JWT FILTER CHECKS TOKEN
   - Valid signature?
   - Not expired?
   - Extract username
   
   ▼
   
7. SPRING SECURITY SAYS "OK"
   Sets up "Current User" for this request
   
   ▼
   
8. @PreAuthorize CHECKS ROLES
   @PreAuthorize("hasRole('EMPLOYER')")
   Only employers can POST /api/jobs
```

### Role Hierarchy

```
ADMIN (can do everything)
  │
  ├── Can delete ANY user/job/application
  ├── Sees all analytics
  └── Manages platform
  
EMPLOYER (can manage their own stuff)
  │
  ├── Post/Edit/Delete THEIR jobs
  ├── Review applications to THEIR jobs
  ├── Update application statuses
  └── Download candidate resumes
  
CANDIDATE (job seeker)
  │
  ├── Browse/Search jobs
  ├── Apply to jobs (once per job)
  ├── Upload/Download own resume
  ├── Track own applications
  └── Rate companies
```

---

## 🎨 Frontend Deep Dive (The "Face")

### Technology: **React 18 + Tailwind CSS + React Router**

React is like **Lego blocks** - you build UI from reusable pieces (components).

### Folder Structure Explained

```
frontend/src/
├── api/
│   └── axios.js          # 🌐 "API Client - Configured HTTP requests"
├── components/           # 🧱 "Reusable UI Blocks"
│   ├── Layout.js         # Page wrapper + Navbar
│   ├── Navbar.js         # Top navigation + User menu
│   ├── Footer.js         # Bottom of page
│   └── AuthLayout.js     # Pretty background for login/register
├── pages/                # 📄 "Full Page Components" (13 pages)
│   ├── JobListings.js    # Home page - job search
│   ├── JobDetail.js      # Single job view + apply/rate
│   ├── Login.js          # Sign in page
│   ├── Register.js       # Sign up page
│   ├── Profile.js        # My profile (candidate/employer)
│   ├── Applications.js   # My applications list
│   ├── CreateJob.js      # Post new job (employer)
│   ├── EmployerDashboard.js # Manage jobs + applicants
│   ├── Dashboard.js      # Admin analytics
│   ├── AdminUsers.js     # Admin user management
│   ├── AdminJobs.js      # Admin job management
│   ├── AdminApplications.js # Admin all applications
│   └── About.js          # Static about page
├── App.js                # 🗺 "Router - Which page for which URL"
├── index.js              # 🚀 "Entry Point - Renders App"
└── index.css             # 🎨 "Styles - Tailwind + Custom"
```

### How Routing Works (The Map)

```jsx
// App.js - The GPS for your app
<Routes>
  {/* Public pages */}
  <Route path="/" element={<JobListings />} />
  <Route path="/jobs/:id" element={<JobDetail />} />
  <Route path="/login" element={<Login />} />
  <Route path="/register" element={<Register />} />
  <Route path="/about" element={<About />} />
  
  {/* Protected pages - check done inside component */}
  <Route path="/profile" element={<Profile />} />
  <Route path="/applications" element={<Applications />} />
  <Route path="/post-job" element={<CreateJob />} />
  <Route path="/employer-dashboard" element={<EmployerDashboard />} />
  
  {/* Admin only */}
  <Route path="/dashboard" element={<Dashboard />} />
  <Route path="/admin/users" element={<AdminUsers />} />
  <Route path="/admin/jobs" element={<AdminJobs />} />
  <Route path="/admin/applications" element={<AdminApplications />} />
</Routes>
```

### State Management: The "Memory" Problem

**Current approach:** `localStorage` (browser memory)

```javascript
// On login - save user to browser memory
const user = { token, username, roles, userId };
localStorage.setItem('user', JSON.stringify(user));

// On any page - read user from browser memory
const user = JSON.parse(localStorage.getItem('user'));
if (!user) navigate('/login'); // Not logged in!
if (!user.roles.includes('ROLE_ADMIN')) navigate('/'); // Not admin!
```

**Why this works for learning:** Simple, no extra libraries needed.

**Why it's not production-ready:** No synchronization across tabs, no server-side rendering support, manual token refresh.

---

## 💾 Database: The "Filing Cabinet"

### Tables and Relationships

```
users (1) ─────< (M) user_roles >(M)───── (1) roles
  │
  ├───< (1) candidate_profiles (1)
  │
  ├───< (1) employer_profiles (1)
  │
  ├───< (M) job_applications (M) >─── jobs_posted_by_employer
  │         │
  │         └───< (M) job_postings (1)
  │                   │
  │                   └───< (M) job_ratings
  │
  └───< (M) job_ratings (as rater)
```

### Sample Data (Auto-loaded on Startup)

Run the app once, and you get:

```sql
-- 4 Users with different roles
john_doe (CANDIDATE) - Senior Software Engineer
jane_smith (CANDIDATE) - Frontend Developer
techcorp_recruiter (EMPLOYER) - TechCorp Solutions
admin_user (ADMIN) - Platform Admin

-- 3 Jobs posted by TechCorp
1. Senior React Developer ($120k-$160k)
2. Backend Engineer Node.js ($110k-$150k)
3. DevOps Engineer ($115k-$145k)
```

**Password for all:** `password123` (BCrypt hashed in database)

---

## 🔄 Key User Flows

### Flow 1: Candidate Applies to Job

```
1. Candidate visits / (JobListings)
2. Searches "React" + "Remote"
3. Clicks job → /jobs/123 (JobDetail)
4. Clicks "Apply Now"
5. Frontend calls POST /api/applications/apply {jobId: 123}
6. Backend:
   - Gets current user ID from JWT
   - Checks: Is user a CANDIDATE?
   - Checks: Job exists and is ACTIVE?
   - Checks: Not already applied?
   - Calculates match score (skills comparison)
   - Saves JobApplication
   - Increments job.applicationCount
   - Sends email (simulated)
7. Returns application with match score
8. Frontend shows success message
```

### Flow 2: Employer Reviews Applications

```
1. Employer visits /employer-dashboard
2. Backend fetches jobs WHERE employer_id = current user
3. Employer clicks "View Applications" on a job
4. Frontend calls GET /api/applications/job/123/candidates
5. Backend:
   - Verifies employer owns job #123
   - Joins: Applications + Users + CandidateProfiles
   - Returns enriched data (name, email, skills, resume)
6. Frontend shows table with candidate details
7. Employer changes dropdown: APPLIED → SHORTLISTED
8. Frontend calls PUT /api/applications/456/status?status=SHORTLISTED
9. Backend updates, sends notification email
```

### Flow 3: Admin Manages Platform

```
1. Admin visits /dashboard
2. Backend GET /api/admin/analytics → counts everything
3. Admin clicks "View All Users" → /admin/users
4. Backend GET /api/admin/users → list with roles
5. Admin clicks trash icon on spammer account
6. Frontend calls DELETE /api/admin/users/999
7. Backend deletes (cascades to profiles, apps, jobs)
8. UI refreshes
```

---

## 🛠 Common Development Tasks

### Adding a New API Endpoint

**1. Define the data shape (DTO)**
```java
// backend/dto/MyNewDTO.java
public class MyNewDTO {
    private String field1;
    private int field2;
    // getters/setters
}
```

**2. Add repository method (if needed)**
```java
// backend/repository/MyRepository.java
List<MyEntity> findBySomeField(String value);
```

**3. Create service logic (if complex)**
```java
// backend/service/MyService.java
public MyResult doComplexThing(Input input) {
    // business logic
}
```

**4. Add controller endpoint**
```java
// backend/controller/MyController.java
@PostMapping("/my-endpoint")
@PreAuthorize("hasRole('EMPLOYER')")
public ResponseEntity<?> myEndpoint(@Valid @RequestBody MyNewDTO dto) {
    // validation, service call, return result
}
```

**5. Call from frontend**
```javascript
// frontend/src/pages/MyPage.js
const response = await api.post('/my-endpoint', { field1: 'value', field2: 42 });
```

### Adding a New Frontend Page

**1. Create page component**
```jsx
// frontend/src/pages/MyNewPage.js
import React from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axios';

export default function MyNewPage() {
  const navigate = useNavigate();
  const [data, setData] = useState([]);
  
  useEffect(() => {
    // Check auth, fetch data
    const user = JSON.parse(localStorage.getItem('user'));
    if (!user?.roles?.includes('ROLE_EMPLOYER')) {
      navigate('/');
      return;
    }
    api.get('/my-endpoint').then(res => setData(res.data));
  }, [navigate]);
  
  return (
    <div className="min-h-screen bg-gray-50">
      <h1 className="text-3xl font-bold">My New Page</h1>
      {/* UI here */}
    </div>
  );
}
```

**2. Add route in App.js**
```jsx
// frontend/src/App.js
import MyNewPage from './pages/MyNewPage';

<Route path="/my-new-page" element={<MyNewPage />} />
```

**3. Add navigation link (Navbar.js)**
```jsx
// frontend/src/components/Navbar.js
const navigationLinks = [
  // ... existing links
  { name: 'My Feature', href: '/my-new-page', icon: Briefcase, roles: ['ROLE_EMPLOYER'] },
];
```

---

## 🐛 Debugging Tips

### Backend Issues

| Problem | Check |
|---------|-------|
| **Port 8083 in use** | `netstat -ano \| findstr 8083` then `taskkill /PID <pid> /F` |
| **Database connection failed** | Is MySQL running? Correct credentials in `.env`? Database exists? |
| **JWT token invalid** | Check `JWT_SECRET` matches in `.env`, token not expired |
| **CORS error** | Check `CORS_ALLOWED_ORIGINS` includes your frontend URL |
| **403 Forbidden** | Check user has correct role, `@PreAuthorize` matches |

### Frontend Issues

| Problem | Check |
|---------|-------|
| **API calls fail** | Check `REACT_APP_API_URL` in `.env`, backend running on 8083 |
| **Login redirects to /login** | Token expired or invalid → localStorage cleared by interceptor |
| **Page shows "Access Denied"** | Check user roles in localStorage match required role |
| **Styles broken** | Run `npm install`, check Tailwind config, restart dev server |
| **Component not updating** | Check `useEffect` dependencies, state setter usage |

### Database Issues

```sql
-- Check tables exist
SHOW TABLES;

-- Check sample data
SELECT * FROM users;
SELECT * FROM job_postings;
SELECT * FROM job_applications;

-- Reset everything (careful!)
DROP DATABASE jobmatrix_db;
CREATE DATABASE jobmatrix_db;
-- Restart backend - schema.sql & data.sql auto-run
```

---

## 📚 Learning Path: What to Study Next

### If You're New to Spring Boot
1. **Spring Boot Basics** - Controllers, Services, Repositories
2. **Spring Security** - Authentication, Authorization, JWT
3. **JPA/Hibernate** - Entities, Relationships, Queries
4. **Validation** - `@Valid`, Bean Validation annotations
5. **Testing** - `@SpringBootTest`, `@MockBean`, Testcontainers

### If You're New to React
1. **React Fundamentals** - Components, Props, State, Hooks
2. **React Router** - Routes, Links, useParams, useNavigate
3. **State Management** - useState, useEffect, Context API
4. **Forms** - Controlled components, validation
5. **API Integration** - Axios, interceptors, error handling

### Full-Stack Integration
1. **CORS & Security** - How frontend/backend communicate securely
2. **Environment Config** - `.env` files, different configs per environment
3. **Deployment** - Docker, CI/CD, production databases
4. **Monitoring** - Logs, metrics, error tracking

---

## 🎓 Key Takeaways for Your Career

### Patterns You've Seen Here (Used Everywhere)

| Pattern | Where You'll See It Again |
|---------|---------------------------|
| **Layered Architecture** | Every enterprise Java app |
| **DTO Pattern** | All REST APIs |
| **Repository Pattern** | Spring Data, Entity Framework, Django ORM |
| **JWT Auth** | Most modern web apps |
| **Role-Based Access** | Every SaaS product |
| **Component Composition** | React, Vue, Angular, Svelte |
| **Environment Config** | 12-Factor App methodology |

### Skills Demonstrated by This Project

✅ **Backend**: REST API design, Security, Database modeling, Validation  
✅ **Frontend**: Component architecture, Routing, State, API integration  
✅ **DevOps**: Environment config, Docker-ready, Database migrations  
✅ **Soft Skills**: Documentation, Code organization, Error handling  

---

## 🤝 How to Contribute / Extend

### Beginner-Friendly Extensions

1. **Add "Save Job" feature** - Candidates bookmark jobs
2. **Email notifications** - Configure real SMTP (SendGrid, Mailgun)
3. **Job categories/tags** - Filter by "Frontend", "Backend", "DevOps"
4. **Company profiles** - Employer public pages with all their jobs
5. **Search improvements** - Full-text search, ElasticSearch integration
6. **File upload to cloud** - AWS S3 instead of local filesystem
7. **Unit tests** - Start with `MatchingService` (pure logic, easy to test)

### Resume Bullet Points

> **Full-Stack Developer** — JobMatrix Job Portal
> - Built REST API with Spring Boot 3.2, Spring Security, JWT auth (RBAC: Candidate/Employer/Admin)
> - Developed React 18 frontend with Tailwind CSS, React Router, Axios interceptors
> - Designed MySQL schema with 7 tables, JPA relationships, database indexes
> - Implemented role-based access control on both backend (@PreAuthorize) and frontend (route guards)
> - Configured environment-driven configuration for dev/prod deployment
> - Created comprehensive documentation (README, Project Guide, API docs)

---

## 📞 Getting Help

### When Stuck, Try This Order:
1. **Read the error message** - It usually tells you exactly what's wrong
2. **Check the console/logs** - Browser DevTools (F12) → Console/Network tabs
3. **Search the codebase** - `grep -r "error message" .` or IDE search
4. **Check ISSUES_AND_IMPROVEMENTS.md** - Known issues documented there
5. **Simplify** - Comment out code until it works, then add back piece by piece
6. **Ask specific questions** - "X fails with Y error when I do Z" beats "it doesn't work"

### Useful Commands

```bash
# Backend
cd backend
mvn clean spring-boot:run          # Run
mvn test                           # Test
mvn dependency:tree                # See all dependencies

# Frontend
cd frontend
npm start                          # Dev server
npm run build                      # Production build
npm test                           # Test
npm audit                          # Security check

# Database
mysql -u root -p                   # Connect
mysql -u root -p jobmatrix_db < schema.sql  # Manual schema load
```

---

## 🎉 You Made It!

This guide covers the **entire JobMatrix codebase** in beginner-friendly terms. 

**Key insight:** Real-world applications are just **CRUD operations** (Create, Read, Update, Delete) with **business rules** and **permissions** layered on top. Everything you see here scales to enterprise systems - the patterns are the same, just more complex.

**Next step:** Pick one feature, trace it from frontend → controller → service → repository → database. Modify something small. Break it. Fix it. That's how you learn.

---

*Happy coding! 🚀*

*This guide was written to help developers understand a real full-stack codebase. If something is unclear, that's a sign to dig deeper - not that you're "not getting it."*
-- Sample data for testing - MySQL compatible
-- Passwords are BCrypt encoded (all passwords are "password123")

-- Roles
INSERT INTO roles (id, name) VALUES (1, 'ROLE_CANDIDATE'), (2, 'ROLE_EMPLOYER'), (3, 'ROLE_ADMIN')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Users (password: password123 for all)
-- BCrypt hash generated with strength 10 (default): $2a$10$oUcWSeh5xdKFwc8lxxMS6u4SQ73nqi6QVXNh9nQjNmLppq7l2OOeu
-- User IDs: 1001, 1002, 1003, 1004 (candidates, employer, admin)
INSERT INTO users (id, username, email, password) VALUES
  (1001, 'john_doe', 'john.doe@example.com', '$2a$10$oUcWSeh5xdKFwc8lxxMS6u4SQ73nqi6QVXNh9nQjNmLppq7l2OOeu'),
  (1002, 'jane_smith', 'jane.smith@example.com', '$2a$10$oUcWSeh5xdKFwc8lxxMS6u4SQ73nqi6QVXNh9nQjNmLppq7l2OOeu'),
  (1003, 'techcorp_recruiter', 'recruiter@techcorp.com', '$2a$10$oUcWSeh5xdKFwc8lxxMS6u4SQ73nqi6QVXNh9nQjNmLppq7l2OOeu'),
  (1004, 'admin_user', 'admin@jobmatrix.com', '$2a$10$oUcWSeh5xdKFwc8lxxMS6u4SQ73nqi6QVXNh9nQjNmLppq7l2OOeu')
ON DUPLICATE KEY UPDATE username = VALUES(username), email = VALUES(email), password = VALUES(password);

-- User Roles (user_id, role_id)
-- 1001 = CANDIDATE, 1002 = CANDIDATE, 1003 = EMPLOYER, 1004 = ADMIN
INSERT INTO user_roles (user_id, role_id) VALUES
  (1001, 1), (1002, 1), (1003, 2), (1004, 3)
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

-- Candidate Profiles (auto-generated IDs, linked to user_id)
INSERT INTO candidate_profiles (user_id, full_name, title, bio, phone, skills, years_experience) VALUES
  (1001, 'John Doe', 'Senior Software Engineer', 'Passionate full-stack developer with 5+ years experience in React, Node.js, and cloud technologies.', '+1-555-0101', 'React, Node.js, TypeScript, AWS, Docker, PostgreSQL', 5),
  (1002, 'Jane Smith', 'Frontend Developer', 'Creative frontend specialist focused on user experience and modern web technologies.', '+1-555-0102', 'React, Vue.js, CSS3, HTML5, Tailwind CSS, Figma', 3)
ON DUPLICATE KEY UPDATE user_id = VALUES(user_id), full_name = VALUES(full_name), title = VALUES(title), bio = VALUES(bio), phone = VALUES(phone), skills = VALUES(skills), years_experience = VALUES(years_experience);

-- Employer Profiles (auto-generated IDs, linked to user_id)
INSERT INTO employer_profiles (user_id, company_name, website, industry, description, location) VALUES
  (1003, 'TechCorp Solutions', 'https://techcorp.com', 'Technology', 'Leading technology solutions provider specializing in cloud computing and enterprise software.', 'San Francisco, CA'),
  (1004, 'JobMatrix Inc', 'https://jobmatrix.com', 'Human Resources', 'Innovative job portal connecting talent with opportunities worldwide.', 'New York, NY')
ON DUPLICATE KEY UPDATE user_id = VALUES(user_id), company_name = VALUES(company_name), website = VALUES(website), industry = VALUES(industry), description = VALUES(description), location = VALUES(location);

-- Job Postings (auto-generated IDs, linked to employer_id)
INSERT INTO job_postings (employer_id, title, description, requirements, skills_required, salary_min, salary_max, location, job_type, status, application_count, average_rating) VALUES
  (1003, 'Senior React Developer', 'We are looking for a Senior React Developer to join our growing team. You will be responsible for building and maintaining web applications using React and related technologies.', '5+ years of React experience, Strong TypeScript skills, Experience with state management (Redux/Zustand), Familiarity with testing frameworks', 'React, TypeScript, Redux, Jest, Tailwind CSS', 120000, 160000, 'San Francisco, CA (Hybrid)', 'FULL_TIME', 'ACTIVE', 0, NULL),
  (1003, 'Backend Engineer (Node.js)', 'Join our backend team to build scalable APIs and microservices. You will work with Node.js, PostgreSQL, and cloud infrastructure.', '3+ years of Node.js experience, Strong PostgreSQL skills, Experience with AWS/GCP, Knowledge of microservices architecture', 'Node.js, Express, PostgreSQL, AWS, Docker, Kubernetes', 110000, 150000, 'San Francisco, CA (Remote)', 'FULL_TIME', 'ACTIVE', 0, NULL),
  (1003, 'DevOps Engineer', 'We need a DevOps Engineer to improve our CI/CD pipelines and cloud infrastructure. You will automate deployments and monitor system health.', '3+ years of DevOps experience, Strong AWS knowledge, Experience with Kubernetes, Terraform experience preferred', 'AWS, Kubernetes, Terraform, CI/CD, Docker, Prometheus', 115000, 145000, 'San Francisco, CA (Hybrid)', 'FULL_TIME', 'ACTIVE', 0, NULL)
ON DUPLICATE KEY UPDATE employer_id = VALUES(employer_id), title = VALUES(title), description = VALUES(description), requirements = VALUES(requirements), skills_required = VALUES(skills_required), salary_min = VALUES(salary_min), salary_max = VALUES(salary_max), location = VALUES(location), job_type = VALUES(job_type), status = VALUES(status), application_count = VALUES(application_count), average_rating = VALUES(average_rating);
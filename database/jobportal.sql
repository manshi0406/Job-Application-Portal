-- JobPortal Database Schema and Sample Data

-- Create tables
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('SEEKER', 'EMPLOYER', 'ADMIN')),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE jobs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    employer_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    location TEXT,
    salary REAL,
    posted_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employer_id) REFERENCES users(id)
);

CREATE TABLE applications (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    job_id INTEGER NOT NULL,
    seeker_id INTEGER NOT NULL,
    resume_path TEXT,
    status TEXT DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
    applied_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (job_id) REFERENCES jobs(id),
    FOREIGN KEY (seeker_id) REFERENCES users(id)
);

-- Insert sample data
-- Passwords are BCrypt hashed
-- Admin password: Admin@2025 -> $2a$10$abcdefghijklmnopqrstuvwxABCDEFGHIJKL (placeholder, replace with actual hash)
INSERT INTO users (name, email, password_hash, role) VALUES
('Admin', 'admin@example.com', '$2a$10$abcdefghijklmnopqrstuvwxABCDEFGHIJKL', 'ADMIN'),
('Employer', 'employer@example.com', '$2a$10$abcdefghijklmnopqrstuvwxABCDEFGHIJKL', 'EMPLOYER'),
('Seeker', 'seeker@example.com', '$2a$10$abcdefghijklmnopqrstuvwxABCDEFGHIJKL', 'SEEKER');

INSERT INTO jobs (employer_id, title, description, location, salary) VALUES
(2, 'Software Engineer', 'Develop software applications', 'New York', 80000.0),
(2, 'Data Analyst', 'Analyze data and generate reports', 'San Francisco', 70000.0);

INSERT INTO applications (job_id, seeker_id, resume_path, status) VALUES
(1, 3, '/resumes/seeker_resume1.pdf', 'PENDING'),
(2, 3, '/resumes/seeker_resume2.pdf', 'ACCEPTED');

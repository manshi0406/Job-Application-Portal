package com.jobportal.database;

import java.sql.*;

public class DBUtil {
    private static final String DB_URL = "jdbc:sqlite:jobportal.db";
    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            initializeDatabase();
        }
        return connection;
    }

    private static void initializeDatabase() {
        try (Statement stmt = connection.createStatement()) {
            // Create tables
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    password_hash TEXT NOT NULL,
                    role TEXT NOT NULL CHECK (role IN ('SEEKER', 'EMPLOYER', 'ADMIN')),
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                )
                """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS jobs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    employer_id INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT,
                    location TEXT,
                    salary REAL,
                    posted_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (employer_id) REFERENCES users(id)
                )
                """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS applications (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    job_id INTEGER NOT NULL,
                    seeker_id INTEGER NOT NULL,
                    resume_path TEXT,
                    status TEXT DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
                    applied_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (job_id) REFERENCES jobs(id),
                    FOREIGN KEY (seeker_id) REFERENCES users(id)
                )
                """);

            // Insert sample data if users table is empty
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) == 0) {
                // BCrypt hashes (placeholders, replace with actual)
                stmt.executeUpdate("INSERT INTO users (name, email, password_hash, role) VALUES ('Admin', 'admin@example.com', '$2a$10$abcdefghijklmnopqrstuvwxABCDEFGHIJKL', 'ADMIN')");
                stmt.executeUpdate("INSERT INTO users (name, email, password_hash, role) VALUES ('Employer', 'employer@example.com', '$2a$10$abcdefghijklmnopqrstuvwxABCDEFGHIJKL', 'EMPLOYER')");
                stmt.executeUpdate("INSERT INTO users (name, email, password_hash, role) VALUES ('Seeker', 'seeker@example.com', '$2a$10$abcdefghijklmnopqrstuvwxABCDEFGHIJKL', 'SEEKER')");

                stmt.executeUpdate("INSERT INTO jobs (employer_id, title, description, location, salary) VALUES (2, 'Software Engineer', 'Develop software applications', 'New York', 80000.0)");
                stmt.executeUpdate("INSERT INTO jobs (employer_id, title, description, location, salary) VALUES (2, 'Data Analyst', 'Analyze data and generate reports', 'San Francisco', 70000.0)");

                stmt.executeUpdate("INSERT INTO applications (job_id, seeker_id, resume_path, status) VALUES (1, 3, '/resumes/seeker_resume1.pdf', 'PENDING')");
                stmt.executeUpdate("INSERT INTO applications (job_id, seeker_id, resume_path, status) VALUES (2, 3, '/resumes/seeker_resume2.pdf', 'ACCEPTED')");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Utility methods
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

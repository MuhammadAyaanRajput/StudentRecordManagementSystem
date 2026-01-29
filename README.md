# 📚 Student Management System (SMS)

The Student Management System (SMS) is a robust, enterprise-grade Java application designed to streamline the management of student records, courses, prerequisites, attendance, and course assignments. Built on a MySQL database backend, this system combines powerful programmatic APIs with efficient data structures like a Binary Search Tree (BST) for courses and provides advanced features like undo operations to ensure data integrity and flexibility.
The project is perfect for educational institutions, universities, and academic administrators looking for a reliable and scalable system to manage students, track academic progress, handle course prerequisites, and monitor attendance—all through a structured Java backend.

## 🏆 Features

### **Student Management**

* Add, update, delete students
* Retrieve all students
* Find students by University Student ID
* Assign courses to students
* View assigned courses for a student

### **Course Management**

* Add, delete, and retrieve courses
* Maintain course prerequisites
* Assign prerequisites to courses
* Search courses using a **Binary Search Tree** for efficient retrieval

### **Attendance Management**

* Mark student attendance per course
* Retrieve attendance for a course
* Track attendance by date and status (present/absent)

### **Undo Functionality**

* Undo last action (add, update, delete) using a stack-based undo mechanism

### **Database Integration**

* Built on **MySQL**
* All CRUD operations use **prepared statements** for security
* Handles connections via a singleton `DatabaseManager`

### **Utilities**

* UndoStack for reverting actions
* BST for fast course search
* Modular, object-oriented architecture

---

## 🏗️ Architecture Overview

```
com.sms
│
├── db
│   └── DatabaseManager.java       # Handles DB connection and all CRUD queries
│
├── manager
│   ├── StudentManager.java        # Handles student operations
│   ├── CourseManager.java         # Handles course operations
│   ├── CourseBST.java             # BST implementation for fast course search
│   └── AttendanceManager.java     # Handles attendance marking and retrieval
│
├── model
│   ├── Student.java               # Student entity
│   └── Course.java                # Course entity
│
└── util
    └── UndoStack.java             # Undo functionality
```

---

## 💻 Technologies Used

* **Java 17+**
* **MySQL 8+**
* JDBC for database connectivity
* Standard Java Collections (`List`, `Map`, `Stack`)
* Object-Oriented Programming & Modular Design

---

## ⚙️ Setup Instructions

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/student-management-system.git
cd student-management-system
```

### 2. MySQL Database Setup

```sql
CREATE DATABASE student_mgmt;

USE student_mgmt;

CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    dob DATE,
    gpa DOUBLE,
    major VARCHAR(50)
);

CREATE TABLE courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(100) NOT NULL,
    credit_hours INT
);

CREATE TABLE prerequisites (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20),
    prereq_code VARCHAR(20)
);

CREATE TABLE student_courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT,
    course_code VARCHAR(20)
);

CREATE TABLE attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20),
    course_code VARCHAR(20),
    date_marked DATE,
    status VARCHAR(10)
);

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    reg_id VARCHAR(50) UNIQUE,
    password VARCHAR(50)
);
```

* Update `DatabaseManager.java` with your database credentials:

```java
private static final String DATABASE_URL = "jdbc:mysql://localhost:3306/student_mgmt";
private static final String DATABASE_USER = "root";
private static final String DATABASE_PASSWORD = "admin123";
```

---

### 3. Build & Run

* Compile Java files:

```bash
javac -d bin src/com/sms/**/*.java
```

* Run your main class (create a driver class as needed):

```bash
java -cp bin com.sms.Main
```

---

## 📂 Folder Structure

```
src/
 ├─ com/sms/db
 ├─ com/sms/manager
 ├─ com/sms/model
 └─ com/sms/util

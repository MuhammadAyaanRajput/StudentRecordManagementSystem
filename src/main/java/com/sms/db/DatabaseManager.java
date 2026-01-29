package com.sms.db;

import com.sms.model.Course;
import com.sms.model.Student;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class DatabaseManager {

    private static final String DATABASE_URL = "jdbc:mysql://localhost:3306/student_mgmt";
    private static final String DATABASE_USER = "root";
    private static final String DATABASE_PASSWORD = "Ayaanrajput1247";

    private static DatabaseManager instance;
    private Connection databaseConnection;

    private DatabaseManager() throws SQLException {
        databaseConnection = DriverManager.getConnection(DATABASE_URL, DATABASE_USER, DATABASE_PASSWORD);
    }

    public static DatabaseManager getInstance() throws SQLException {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getDatabaseConnection() { return databaseConnection; }

    // ------------------ STUDENTS -------------------
    public boolean saveStudent(String universityStudentId, String studentFullName, LocalDate dob, double gpa, String major) throws SQLException {
        String sql = "INSERT INTO students(student_id, name, dob, gpa, major) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setString(1, universityStudentId);
            ps.setString(2, studentFullName);
            ps.setDate(3, dob == null ? null : Date.valueOf(dob));
            ps.setDouble(4, gpa);
            ps.setString(5, major);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean updateStudent(int studentIdDb, String sid, String name, LocalDate dob, double gpa, String major) throws SQLException {
        String sql = "UPDATE students SET student_id=?, name=?, dob=?, gpa=?, major=? WHERE id=?";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setString(1, sid);
            ps.setString(2, name);
            ps.setDate(3, dob == null ? null : Date.valueOf(dob));
            ps.setDouble(4, gpa);
            ps.setString(5, major);
            ps.setInt(6, studentIdDb);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean deleteStudent(int studentIdDb) throws SQLException {
        String sql = "DELETE FROM students WHERE id=?";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setInt(1, studentIdDb);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Map<String, Object>> getAllStudents() throws SQLException {
        String sql = "SELECT * FROM students";
        List<Map<String,Object>> list = new ArrayList<>();
        try (Statement st = databaseConnection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Map<String,Object> map = new HashMap<>();
                map.put("id", rs.getInt("id"));
                map.put("student_id", rs.getString("student_id"));
                map.put("name", rs.getString("name"));
                map.put("dob", rs.getDate("dob") == null ? null : rs.getDate("dob").toLocalDate());
                map.put("gpa", rs.getDouble("gpa"));
                map.put("major", rs.getString("major"));
                list.add(map);
            }
        }
        return list;
    }

    public Map<String,Object> getStudentByStudentId(String sid) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id=?";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setString(1, sid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("id", rs.getInt("id"));
                    map.put("student_id", rs.getString("student_id"));
                    map.put("name", rs.getString("name"));
                    map.put("dob", rs.getDate("dob") == null ? null : rs.getDate("dob").toLocalDate());
                    map.put("gpa", rs.getDouble("gpa"));
                    map.put("major", rs.getString("major"));
                    return map;
                }
                return null;
            }
        }
    }

    // ------------------ COURSES -------------------
    public boolean saveCourse(String code, String title, int credits) throws SQLException {
        String sql = "INSERT INTO courses(code, title, credit_hours) VALUES(?,?,?)";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, title);
            ps.setInt(3, credits);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean deleteCourse(String code) throws SQLException {
        String sql = "DELETE FROM courses WHERE code=?";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Map<String,Object>> getAllCourses() throws SQLException {
        List<Map<String,Object>> list = new ArrayList<>();
        String sql = "SELECT * FROM courses";
        try (Statement st = databaseConnection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Map<String,Object> map = new HashMap<>();
                map.put("id", rs.getInt("id"));
                map.put("code", rs.getString("code"));
                map.put("title", rs.getString("title"));
                map.put("credit_hours", rs.getInt("credit_hours"));
                list.add(map);
            }
        }
        return list;
    }

    public boolean addPrerequisite(String courseCode, String prereqCode) throws SQLException {
        String sql = "INSERT INTO prerequisites(course_code, prereq_code) VALUES(?,?)";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            ps.setString(2, prereqCode);
            return ps.executeUpdate() == 1;
        }
    }

    public List<String> getPrerequisites(String courseCode) throws SQLException {
        String sql = "SELECT prereq_code FROM prerequisites WHERE course_code=?";
        List<String> list = new ArrayList<>();
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(rs.getString("prereq_code"));
            }
        }
        return list;
    }

    // ------------------ ATTENDANCE -------------------
    public boolean markAttendance(String studentId, String courseCode, LocalDate date, String status) throws SQLException {
        String sql = "INSERT INTO attendance(student_id, course_code, date_marked, status) VALUES(?,?,?,?)";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, courseCode);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, status);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Map<String,Object>> getAttendanceForCourse(String courseCode) throws SQLException {
        List<Map<String,Object>> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE course_code=?";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> record = new HashMap<>();
                    record.put("student_id", rs.getString("student_id"));
                    record.put("date", rs.getDate("date_marked").toLocalDate());
                    record.put("status", rs.getString("status"));
                    list.add(record);
                }
            }
        }
        return list;
    }

    private boolean authenticate(String regId, String password) throws Exception {
        DatabaseManager db = DatabaseManager.getInstance();
        Connection conn = db.getDatabaseConnection();
        String sql = "SELECT * FROM users WHERE reg_id=? AND password=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, regId);
            stmt.setString(2, password); // in production, use hashed password
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
    // Add / Replace these methods in DatabaseManager.java

    // Assign course to student
    public boolean assignCourseToStudent(Student student, String courseCode) throws SQLException {
        if (student == null || courseCode == null || courseCode.isEmpty()) return false;

        int studentDbId = student.getId(); // DB numeric ID
        courseCode = courseCode.trim().toUpperCase();

        // Check if course exists
        String checkCourseSql = "SELECT * FROM courses WHERE code=?";
        try (PreparedStatement ps = databaseConnection.prepareStatement(checkCourseSql)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false; // course does not exist
            }
        }

        // Check if assignment already exists
        String checkAssignSql = "SELECT * FROM student_courses WHERE student_id=? AND course_code=?";
        try (PreparedStatement ps = databaseConnection.prepareStatement(checkAssignSql)) {
            ps.setInt(1, studentDbId);
            ps.setString(2, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return false; // already assigned
            }
        }

        // Insert assignment
        String insertSql = "INSERT INTO student_courses(student_id, course_code) VALUES(?, ?)";
        try (PreparedStatement ps = databaseConnection.prepareStatement(insertSql)) {
            ps.setInt(1, studentDbId);
            ps.setString(2, courseCode);
            return ps.executeUpdate() == 1;
        }
    }

    // Get assigned courses for a student
    public List<Course> getAssignedCourses(Student student) throws SQLException {
        List<Course> courses = new ArrayList<>();
        if (student == null) return courses;

        String sql = "SELECT c.code, c.title, c.credit_hours " +
                "FROM student_courses sc JOIN courses c ON sc.course_code = c.code " +
                "WHERE sc.student_id = ?";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setInt(1, student.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    courses.add(new Course(rs.getString("code"), rs.getString("title"), rs.getInt("credit_hours")));
                }
            }
        }
        return courses;
    }

    // Get all assigned courses for a student
    public List<String> getCoursesForStudent(int studentId) throws SQLException {
        List<String> courses = new ArrayList<>();
        String sql = "SELECT course_code FROM student_courses WHERE student_id=?";
        try (PreparedStatement ps = databaseConnection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) courses.add(rs.getString("course_code"));
            }
        }
        return courses;
    }

    public void closeDatabaseConnection() throws SQLException {
        if (databaseConnection != null && !databaseConnection.isClosed()) databaseConnection.close();
    }
}

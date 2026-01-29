package com.sms.manager;

import com.sms.db.DatabaseManager;
import com.sms.model.Student;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class AttendanceManager {
    private DatabaseManager db;

    public AttendanceManager() throws SQLException { db = DatabaseManager.getInstance(); }

    public boolean markAttendance(String studentId, String courseCode) throws SQLException {
        return db.markAttendance(studentId, courseCode, LocalDate.now(), "present");
    }

    public List<Map<String,Object>> getAttendanceByCourse(String courseCode) throws SQLException {
        return db.getAttendanceForCourse(courseCode);
    }
}

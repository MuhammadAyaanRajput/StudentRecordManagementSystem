package com.sms.manager;

import com.sms.db.DatabaseManager;
import com.sms.model.Course;
import com.sms.model.Student;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentManager
{
    private DatabaseManager db;

    public StudentManager()
            throws SQLException
    {
        db = DatabaseManager.getInstance();
    }

    public boolean addStudent(Student s) throws SQLException
    {
        return db.saveStudent(s.getStudentId(), s.getName(), s.getDob(), s.getGpa(), s.getMajor());
    }

    public boolean updateStudent(Student s) throws SQLException {
        return db.updateStudent(s.getId(), s.getStudentId(), s.getName(), s.getDob(), s.getGpa(), s.getMajor());
    }

    public boolean deleteStudent(int id) throws SQLException { return db.deleteStudent(id); }


    public List<Student> getAllStudents() throws SQLException {
        List<Map<String,Object>> rows = db.getAllStudents();
        List<Student> out = new ArrayList<>();
        for (Map<String,Object> r : rows) {
            Student s = new Student(
                    (int)r.get("id"),
                    (String)r.get("student_id"),
                    (String)r.get("name"),
                    (LocalDate)r.get("dob"),
                    (double)r.get("gpa"),
                    (String)r.get("major")
            );
            out.add(s);
        }
        return out;
    }

    public Student findByStudentId(String studentId) throws SQLException {
        Map<String,Object> r = db.getStudentByStudentId(studentId);
        if (r == null) return null;
        return new Student((int)r.get("id"), (String)r.get("student_id"), (String)r.get("name"), (LocalDate)r.get("dob"), (double)r.get("gpa"), (String)r.get("major"));
    }

    public boolean assignCourseToStudent(Student student, String courseCode) {
        try {
            return db.assignCourseToStudent(student, courseCode); // corrected
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // Overloaded to get assigned courses by Student object
    public List<Course> getAssignedCourses(Student student) throws SQLException {
        return db.getAssignedCourses(student);
    }


}

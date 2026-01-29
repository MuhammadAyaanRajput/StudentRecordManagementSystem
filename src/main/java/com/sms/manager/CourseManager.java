package com.sms.manager;

import com.sms.db.DatabaseManager;
import com.sms.model.Course;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class CourseManager {
    private DatabaseManager db;
    private CourseBST bst;

    public CourseManager() throws SQLException {
        db = DatabaseManager.getInstance();
        bst = new CourseBST();
        loadCoursesFromDB();
    }

    private void loadCoursesFromDB() throws SQLException {
        List<Map<String, Object>> rows = db.getAllCourses();
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> r = rows.get(i);
            bst.insert(new Course(
                    (int) r.get("id"),
                    (String) r.get("code"),
                    (String) r.get("title"),
                    (int) r.get("credit_hours")
            ));
        }
    }


    public boolean addCourse(Course c) throws SQLException {
        if (bst.search(c.getCode()) != null) return false;
        boolean saved = db.saveCourse(c.getCode(), c.getTitle(), c.getCreditHours());
        if (saved) bst.insert(c);
        return saved;
    }

    public boolean deleteCourse(String code) throws SQLException {
        boolean deleted = db.deleteCourse(code);
        if (deleted) bst.remove(code);
        return deleted;
    }

    public List<Course> getAllCourses() {
        return bst.inOrder();
    }

    public Course getCourseByCode(String code) {
        return bst.search(code);
    }

    public boolean addPrerequisite(String courseCode, String prereqCode) throws SQLException {
        return db.addPrerequisite(courseCode, prereqCode);
    }

    public List<String> getPrerequisites(String courseCode) throws SQLException {
        return db.getPrerequisites(courseCode);
    }


}

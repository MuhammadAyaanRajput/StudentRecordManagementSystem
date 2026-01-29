package com.sms.model;

import java.time.LocalDate;

public class Student {
    private int id;
    private String studentId;
    private String name;
    private LocalDate dob;
    private double gpa;
    private String major;

    public Student() {}

    public Student(int id, String studentId, String name, LocalDate dob, double gpa, String major) {
        this.id = id; this.studentId = studentId; this.name = name; this.dob = dob; this.gpa = gpa; this.major = major;
    }

    public Student(String studentId, String name, LocalDate dob, double gpa, String major) {
        this(0, studentId, name, dob, gpa, major);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }
    public double getGpa() { return gpa; }
    public void setGpa(double gpa) { this.gpa = gpa; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    @Override
    public String toString() {
        return String.format("%s - %s (GPA: %.2f)", studentId, name, gpa);
    }
}

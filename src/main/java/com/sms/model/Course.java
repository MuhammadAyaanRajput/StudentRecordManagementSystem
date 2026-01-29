package com.sms.model;

public class Course {
    private int id;
    private String code;
    private String title;
    private int creditHours;

    public Course() {}
    public Course(String code, String title, int creditHours) {
        this.code = code; this.title = title; this.creditHours = creditHours;
    }
    public Course(int id, String code, String title, int creditHours) {
        this(code, title, creditHours); this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getCreditHours() { return creditHours; }
    public void setCreditHours(int creditHours) { this.creditHours = creditHours; }

    @Override
    public String toString() { return code + " - " + title; }
}

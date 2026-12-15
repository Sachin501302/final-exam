package com.example.crs.model;

/**
 * In-memory enrollment record returned by the enrollment API.
 * courseTitle is "CODE - TITLE" so the enrollment table can show the course.
 */
public class Enrollment {
    private String studentId;
    private Long courseId;
    private String courseCode;
    private String title;
    private String courseTitle;

    public Enrollment() {
    }

    public Enrollment(String studentId, Course course) {
        this.studentId = studentId;
        this.courseId = course.getId();
        this.courseCode = course.getCode();
        this.title = course.getTitle();
        this.courseTitle = course.getCode() + " - " + course.getTitle();
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }
}

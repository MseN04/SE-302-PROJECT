package model;

import java.io.Serializable;
import java.util.List;

public class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    private String courseCode;
    private String courseName;
    private List<String> enrolledStudentIds;

    public Course(String courseCode, String courseName) {}
    public String getCourseCode() { return null; }
    public String getCourseName() { return null; }
    public void addStudent(String studentId) {}
    public List<String> getEnrolledStudentIds() { return null; }
    public int getEnrollmentCount() { return 0; }
}
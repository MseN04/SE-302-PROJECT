package model;

import java.io.Serializable;
import java.util.List;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    private String studentId;
    private String fullName;
    private List<String> registeredCourseCodes;

    public Student(String studentId, String fullName) {}
    public String getStudentId() { return null; }
    public String getFullName() { return null; }
    public void addCourse(String courseCode) {}
    public List<String> getRegisteredCourseCodes() { return null; }
}

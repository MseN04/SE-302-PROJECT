package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 - Represents an enrolled student taking one or more courses.
 - Author: Furkan Bayrak (SE 302 - Team #7)
 */
public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String studentId;
    private final String fullName;
    private final List<String> registeredCourseCodes;

    public Student(String studentId, String fullName) {
        this.studentId = studentId.trim();
        this.fullName = fullName.trim();
        this.registeredCourseCodes = new ArrayList<>();
    }

    public String getStudentId() {
        return studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void addCourse(String courseCode) {
        if (courseCode != null && !registeredCourseCodes.contains(courseCode)) {
            registeredCourseCodes.add(courseCode);
        }
    }

    public List<String> getRegisteredCourseCodes() {
        return Collections.unmodifiableList(registeredCourseCodes);
    }

    @Override
    public String toString() {
        return studentId + " - " + fullName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return Objects.equals(studentId, student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }
}


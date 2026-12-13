package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 - Represents a university course whose exam must be scheduled.
 - Author: Furkan Bayrak (SE 302 - Team #7)
 */
public class Course implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String courseCode;
    private final String courseName;
    private final List<String> enrolledStudentIds;

    public Course(String courseCode, String courseName) {
        this.courseCode = courseCode.trim();
        this.courseName = courseName.trim();
        this.enrolledStudentIds = new ArrayList<>();
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void addStudent(String studentId) {
        if (studentId != null && !enrolledStudentIds.contains(studentId)) {
            enrolledStudentIds.add(studentId);
        }
    }

    public List<String> getEnrolledStudentIds() {
        return Collections.unmodifiableList(enrolledStudentIds);
    }

    public int getEnrollmentCount() {
        return enrolledStudentIds.size();
    }

    @Override
    public String toString() {
        return courseCode + " - " + courseName + " (" + getEnrollmentCount() + " students)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course course = (Course) o;
        return Objects.equals(courseCode, course.courseCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseCode);
    }
}

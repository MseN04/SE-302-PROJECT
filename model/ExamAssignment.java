package model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class ExamAssignment implements Serializable {
    private static final long serialVersionUID = 1L;
    private Course course;
    private ExamSlot slot;
    private List<Classroom> assignedClassrooms;
    private Map<String, String> studentRoomMap;

    public ExamAssignment(Course course, ExamSlot slot, List<Classroom> classrooms) {}
    private void distributeStudentsToRooms() {}
    public Course getCourse() { return null; }
    public model.ExamSlot getSlot() { return null; }
    public List<Classroom> getAssignedClassrooms() { return null; }
    public String getClassroomNamesFormatted() { return null; }
    public String getRoomForStudent(String studentId) { return null; }
}
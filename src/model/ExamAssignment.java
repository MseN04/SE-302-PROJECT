package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExamAssignment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Course course;
    private final ExamSlot slot;
    private final List<Classroom> assignedClassrooms;
    private final Map<String, String> studentRoomMap;

    public ExamAssignment(Course course, ExamSlot slot, List<Classroom> classrooms) {
        this.course = course;
        this.slot = slot;
        this.assignedClassrooms = new ArrayList<>(classrooms);
        this.studentRoomMap = new LinkedHashMap<>();
        distributeStudentsToRooms();
    }

    private void distributeStudentsToRooms() {
        List<String> students = course.getEnrolledStudentIds();
        int idx = 0;
        for (Classroom room : assignedClassrooms) {
            int count = 0;
            while (idx < students.size() && count < room.getCapacity()) {
                studentRoomMap.put(students.get(idx), room.getRoomId());
                idx++;
                count++;
            }
        }
    }
    public int getStudentCountInRoom(String roomId) {
        int count = 0;
        for (String assignedRoom : studentRoomMap.values()) {
            if (assignedRoom.equals(roomId)) {
                count++;
            }
        }
        return count;
    }

    public Course getCourse() {
        return course;
    }

    public ExamSlot getSlot() {
        return slot;
    }

    public List<Classroom> getAssignedClassrooms() {
        return Collections.unmodifiableList(assignedClassrooms);
    }

    public String getClassroomNamesFormatted() {
        return assignedClassrooms.stream()
                .map(Classroom::getRoomId)
                .collect(Collectors.joining(", "));
    }

    public String getRoomForStudent(String studentId) {
        return studentRoomMap.getOrDefault(studentId, "Unassigned");
    }
}

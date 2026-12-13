package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 - Container for the complete generated exam schedule, supporting the 4 required views (FR 5-8)
 - and persistent serialization (FR 15).
 - Author: Furkan Bayrak (SE 302 - Team #7)
 */
public class ExamSchedule implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int totalDays;
    private final int slotsPerDay;
    private final List<ExamAssignment> assignments;
    private final boolean relaxedConstraintsUsed;
    private final String generationNote;

    public ExamSchedule(int totalDays, int slotsPerDay, List<ExamAssignment> assignments,
                        boolean relaxedConstraintsUsed, String generationNote) {
        this.totalDays = totalDays;
        this.slotsPerDay = slotsPerDay;
        this.assignments = new ArrayList<>(assignments);
        this.assignments.sort(Comparator.comparing(ExamAssignment::getSlot)
                .thenComparing(a -> a.getCourse().getCourseCode()));
        this.relaxedConstraintsUsed = relaxedConstraintsUsed;
        this.generationNote = generationNote;
    }

    public int getTotalDays() {
        return totalDays;
    }

    public int getSlotsPerDay() {
        return slotsPerDay;
    }

    public List<ExamAssignment> getAllAssignments() {
        return Collections.unmodifiableList(assignments);
    }

    public boolean isRelaxedConstraintsUsed() {
        return relaxedConstraintsUsed;
    }

    public String getGenerationNote() {
        return generationNote;
    }

    // FR 5: View assigned exams for a specific classroom
    public List<ExamAssignment> getAssignmentsByClassroom(String roomId) {
        return assignments.stream()
                .filter(a -> a.getAssignedClassrooms().stream()
                        .anyMatch(c -> c.getRoomId().equalsIgnoreCase(roomId)))
                .collect(Collectors.toList());
    }

    // FR 6: View personal exam schedule for a specific student
    public List<ExamAssignment> getAssignmentsByStudent(String studentId) {
        return assignments.stream()
                .filter(a -> a.getCourse().getEnrolledStudentIds().contains(studentId))
                .collect(Collectors.toList());
    }

    // FR 7: View assigned time slot and classroom(s) for a specific course
    public ExamAssignment getAssignmentByCourse(String courseCode) {
        return assignments.stream()
                .filter(a -> a.getCourse().getCourseCode().equalsIgnoreCase(courseCode))
                .findFirst()
                .orElse(null);
    }

    // FR 8: View all scheduled exams for each day, organized by time slots
    public List<ExamAssignment> getAssignmentsByDay(int dayIndex) {
        return assignments.stream()
                .filter(a -> a.getSlot().getDayIndex() == dayIndex)
                .collect(Collectors.toList());
    }

    public Map<Integer, List<ExamAssignment>> getGroupedByDay() {
        return assignments.stream()
                .collect(Collectors.groupingBy(a -> a.getSlot().getDayIndex()));
    }
}

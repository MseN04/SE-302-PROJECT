package model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class ExamSchedule implements Serializable {
    private static final long serialVersionUID = 1L;
    private int totalDays;
    private int slotsPerDay;
    private List<ExamAssignment> assignments;
    private boolean relaxedConstraintsUsed;
    private String generationNote;

    public ExamSchedule(int totalDays, int slotsPerDay, List<ExamAssignment> assignments,
                        boolean relaxedConstraintsUsed, String generationNote) {}
    public int getTotalDays() { return 0; }
    public int getSlotsPerDay() { return 0; }
    public List<ExamAssignment> getAllAssignments() { return null; }
    public boolean isRelaxedConstraintsUsed() { return false; }
    public String getGenerationNote() { return null; }
    public List<ExamAssignment> getAssignmentsByClassroom(String roomId) { return null; }
    public List<ExamAssignment> getAssignmentsByStudent(String studentId) { return null; }
    public ExamAssignment getAssignmentByCourse(String courseCode) { return null; }
    public List<ExamAssignment> getAssignmentsByDay(int dayIndex) { return null; }
    public Map<Integer, List<ExamAssignment>> getGroupedByDay() { return null; }
}

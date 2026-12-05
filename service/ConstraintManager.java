package service;

import model.Classroom;
import model.Course;
import model.ExamAssignment;
import model.ExamSlot;
import java.util.List;
import java.util.Set;

public class ConstraintManager {
    private boolean enforceNoConsecutiveSlots;
    private int maxExamsPerDayPerStudent;
    private Set<Integer> blockedDays;

    public void setEnforceNoConsecutiveSlots(boolean enforceNoConsecutiveSlots) {}
    public boolean isEnforceNoConsecutiveSlots() { return false; }
    public void setMaxExamsPerDayPerStudent(int maxExamsPerDayPerStudent) {}
    public int getMaxExamsPerDayPerStudent() { return 0; }
    public void setBlockedDays(Set<Integer> days) {}
    public boolean isSlotAllowed(ExamSlot slot) { return false; }
    public boolean canAssignCourseToSlot(Course course, ExamSlot candidateSlot,
                                         List<ExamAssignment> currentAssignments) { return false; }
    public List<Classroom> allocateClassrooms(Course course, ExamSlot slot,
                                              List<Classroom> allClassrooms,
                                              List<ExamAssignment> currentAssignments) { return null; }
}
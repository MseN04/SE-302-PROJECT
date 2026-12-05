package service;

import model.Classroom;
import model.Course;
import model.ExamAssignment;
import model.ExamSchedule;
import model.ExamSlot;
import java.util.List;

public class ScheduleGenerator {
    private static String[] DEFAULT_SLOT_TIMES;

    public ExamSchedule generate(List<Course> courses, List<Classroom> classrooms,
                                 int totalDays, int slotsPerDay,
                                 ConstraintManager constraintManager) { return null; }
    private List<ExamSlot> buildSlots(int totalDays, int slotsPerDay) { return null; }
    private boolean backtrack(int index, List<Course> courses, List<Classroom> classrooms,
                              List<ExamSlot> slots, ConstraintManager cm,
                              List<ExamAssignment> currentAssignments) { return false; }
}
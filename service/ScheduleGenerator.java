package service;

import model.Classroom;
import model.Course;
import model.ExamAssignment;
import model.ExamSchedule;
import model.ExamSlot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class ScheduleGenerator {

    private static final String[] DEFAULT_SLOT_TIMES = {
            "09:00 - 11:00",
            "11:30 - 13:30",
            "14:00 - 16:00",
            "16:30 - 18:30",
            "19:00 - 21:00"
    };

    public ExamSchedule generate(List<Course> courses, List<Classroom> classrooms,
                                 int totalDays, int slotsPerDay,
                                 ConstraintManager constraintManager) {
        List<ExamSlot> allSlots = buildSlots(totalDays, slotsPerDay);

        // Sort courses by descending student count (most constrained first)
        List<Course> orderedCourses = new ArrayList<>(courses);
        orderedCourses.sort(Comparator.comparingInt(Course::getEnrollmentCount).reversed());

        // Attempt 1: Strict constraints (FR 10, 11, 12, 13, 14)
        List<ExamAssignment> solution = new ArrayList<>();
        boolean success = backtrack(0, orderedCourses, classrooms, allSlots, constraintManager, solution);
        if (success) {
            return new ExamSchedule(totalDays, slotsPerDay, solution, false,
                    "Valid schedule generated with all mandatory constraints satisfied.");
        }

        // Attempt 2: Constraint relaxation fallback (relax consecutive-slot rule FR 11 while keeping FR 10, 12, 13, 14)
        boolean prevConsecutive = constraintManager.isEnforceNoConsecutiveSlots();
        constraintManager.setEnforceNoConsecutiveSlots(false);
        solution.clear();
        success = backtrack(0, orderedCourses, classrooms, allSlots, constraintManager, solution);
        constraintManager.setEnforceNoConsecutiveSlots(prevConsecutive);

        if (success) {
            return new ExamSchedule(totalDays, slotsPerDay, solution, true,
                    "Schedule generated using constraint relaxation (consecutive time slots permitted).");
        }

        throw new IllegalStateException(
                "No valid exam schedule could be generated within " + totalDays + " days and " + slotsPerDay + " daily slots.");
    }

    private List<ExamSlot> buildSlots(int totalDays, int slotsPerDay) {
        List<ExamSlot> slots = new ArrayList<>();
        for (int d = 1; d <= totalDays; d++) {
            for (int s = 1; s <= slotsPerDay; s++) {
                String label = (s - 1 < DEFAULT_SLOT_TIMES.length)
                        ? DEFAULT_SLOT_TIMES[s - 1]
                        : ("Slot " + s);
                slots.add(new ExamSlot(d, s, label));
            }
        }
        return slots;
    }

    private boolean backtrack(int index, List<Course> courses, List<Classroom> classrooms,
                              List<ExamSlot> slots, ConstraintManager cm,
                              List<ExamAssignment> currentAssignments) {
        if (index == courses.size()) {
            return true;
        }

        Course course = courses.get(index);
        for (ExamSlot slot : slots) {
            if (!cm.canAssignCourseToSlot(course, slot, currentAssignments)) {
                continue;
            }
            List<Classroom> rooms = cm.allocateClassrooms(course, slot, classrooms, currentAssignments);
            if (rooms.isEmpty()) {
                continue;
            }

            ExamAssignment assignment = new ExamAssignment(course, slot, rooms);
            currentAssignments.add(assignment);

            if (backtrack(index + 1, courses, classrooms, slots, cm, currentAssignments)) {
                return true;
            }

            currentAssignments.remove(currentAssignments.size() - 1);
        }
        return false;
    }
}

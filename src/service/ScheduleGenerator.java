package service;

import model.Classroom;
import model.Course;
import model.ExamAssignment;
import model.ExamSchedule;
import model.ExamSlot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ScheduleGenerator {

    private static final long PASS_TIMEOUT_MS = 2000L;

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
        int totalCampusCapacity = 0;
        for (Classroom room : classrooms) {
            totalCampusCapacity += room.getCapacity();
        }
        if (classrooms.isEmpty() || totalCampusCapacity <= 0) {
            throw new IllegalStateException(
                    "Insufficient classroom capacity: No valid classrooms are available.");
        }
        for (Course course : courses) {
            int enrolled = course.getEnrollmentCount();
            if (enrolled > totalCampusCapacity) {
                throw new IllegalStateException(
                        "Insufficient classroom capacity: Course " + course.getCourseCode()
                                + " has " + enrolled + " students, exceeding total campus capacity ("
                                + totalCampusCapacity + ").");
            }
        }
        List<ExamSlot> allowedSlots = buildAllowedSlots(totalDays, slotsPerDay, constraintManager);
        Set<Integer> activeDaysSet = new HashSet<>();
        for (ExamSlot slot : allowedSlots) {
            activeDaysSet.add(slot.getDayIndex());
        }
        int activeDays = activeDaysSet.size();

        List<Course> orderedCourses = new ArrayList<>(courses);
        orderedCourses.sort(Comparator.comparingInt(Course::getEnrollmentCount).reversed());

        int cliqueSize = computeGreedyCliqueSize(orderedCourses);
        int maxStudentExams = computeMaxExamsPerStudent(orderedCourses);

        // Attempt 1: Strict constraints (FR 10, 11, 12, 13, 14)
        List<ExamAssignment> solution = new ArrayList<>();
        if (isPotentiallyFeasible(cliqueSize, maxStudentExams, activeDays, slotsPerDay,
                allowedSlots.size(), constraintManager.isEnforceNoConsecutiveSlots(),
                constraintManager.getMaxExamsPerDayPerStudent())) {
            long strictDeadline = System.currentTimeMillis() + PASS_TIMEOUT_MS;
            boolean success = backtrack(0, orderedCourses, classrooms, allowedSlots, constraintManager,
                    solution, strictDeadline, new long[]{0}, new boolean[]{false});
            if (success) {
                return new ExamSchedule(totalDays, slotsPerDay, solution, false,
                        "Valid schedule generated with all mandatory constraints satisfied.");
            }
        }

        // Attempt 2: Relax consecutive-slot rule (FR 11) if it was enabled
        if (constraintManager.isEnforceNoConsecutiveSlots()) {
            constraintManager.setEnforceNoConsecutiveSlots(false);
            solution.clear();
            boolean success = false;
            if (isPotentiallyFeasible(cliqueSize, maxStudentExams, activeDays, slotsPerDay,
                    allowedSlots.size(), false, constraintManager.getMaxExamsPerDayPerStudent())) {
                long relaxedDeadline = System.currentTimeMillis() + PASS_TIMEOUT_MS;
                success = backtrack(0, orderedCourses, classrooms, allowedSlots, constraintManager,
                        solution, relaxedDeadline, new long[]{0}, new boolean[]{false});
            }
            constraintManager.setEnforceNoConsecutiveSlots(true);

            if (success) {
                return new ExamSchedule(totalDays, slotsPerDay, solution, true,
                        "Schedule generated using constraint relaxation (consecutive time slots permitted).");
            }
        }

        throw new IllegalStateException(
                "No valid exam schedule could be generated within " + totalDays + " days and " + slotsPerDay + " daily slots.");
    }

    private boolean isPotentiallyFeasible(int cliqueSize, int maxStudentExams, int activeDays,
                                          int slotsPerDay, int totalAllowedSlots,
                                          boolean noConsecutive, int maxPerDay) {
        if (activeDays <= 0 || cliqueSize > totalAllowedSlots) {
            return false;
        }
        int maxNonConsecPerDay = (slotsPerDay + 1) / 2;
        if (noConsecutive && cliqueSize > activeDays * maxNonConsecPerDay) {
            return false;
        }
        int effectiveMaxPerDay = noConsecutive
                ? Math.min(maxPerDay, maxNonConsecPerDay)
                : Math.min(maxPerDay, slotsPerDay);
        return maxStudentExams <= activeDays * effectiveMaxPerDay;
    }

    private int computeGreedyCliqueSize(List<Course> courses) {
        int n = courses.size();
        List<Set<String>> studentSets = new ArrayList<>(n);
        for (Course c : courses) {
            studentSets.add(new HashSet<>(c.getEnrolledStudentIds()));
        }

        boolean[][] conflict = new boolean[n][n];
        int[] degree = new int[n];
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (!Collections.disjoint(studentSets.get(i), studentSets.get(j))) {
                    conflict[i][j] = true;
                    conflict[j][i] = true;
                    degree[i]++;
                    degree[j]++;
                }
            }
        }

        List<Integer> order = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            order.add(i);
        }
        order.sort((a, b) -> Integer.compare(degree[b], degree[a]));

        List<Integer> clique = new ArrayList<>();
        for (int u : order) {
            boolean connectedToAll = true;
            for (int v : clique) {
                if (!conflict[u][v]) {
                    connectedToAll = false;
                    break;
                }
            }
            if (connectedToAll) {
                clique.add(u);
            }
        }
        return clique.size();
    }

    private int computeMaxExamsPerStudent(List<Course> courses) {
        Map<String, Integer> counts = new HashMap<>();
        int max = 0;
        for (Course c : courses) {
            for (String studentId : c.getEnrolledStudentIds()) {
                int val = counts.merge(studentId, 1, Integer::sum);
                if (val > max) {
                    max = val;
                }
            }
        }
        return max;
    }

    private List<ExamSlot> buildAllowedSlots(int totalDays, int slotsPerDay, ConstraintManager cm) {
        List<ExamSlot> slots = new ArrayList<>();
        for (int d = 1; d <= totalDays; d++) {
            for (int s = 1; s <= slotsPerDay; s++) {
                String label = (s - 1 < DEFAULT_SLOT_TIMES.length)
                        ? DEFAULT_SLOT_TIMES[s - 1]
                        : ("Slot " + s);
                ExamSlot slot = new ExamSlot(d, s, label);
                if (cm.isSlotAllowed(slot)) {
                    slots.add(slot);
                }
            }
        }
        return slots;
    }

    private boolean backtrack(int index, List<Course> courses, List<Classroom> classrooms,
                              List<ExamSlot> slots, ConstraintManager cm,
                              List<ExamAssignment> currentAssignments,
                              long deadline, long[] steps, boolean[] timedOut) {
        if (timedOut[0]) {
            return false;
        }
        if ((++steps[0] & 255) == 0 && System.currentTimeMillis() > deadline) {
            timedOut[0] = true;
            return false;
        }
        if (index == courses.size()) {
            return true;
        }

        Course course = courses.get(index);
        for (ExamSlot slot : slots) {
            if (timedOut[0]) {
                return false;
            }
            if (!cm.canAssignCourseToSlot(course, slot, currentAssignments)) {
                continue;
            }
            List<Classroom> rooms = cm.allocateClassrooms(course, slot, classrooms, currentAssignments);
            if (rooms.isEmpty()) {
                continue;
            }

            ExamAssignment assignment = new ExamAssignment(course, slot, rooms);
            currentAssignments.add(assignment);

            if (backtrack(index + 1, courses, classrooms, slots, cm, currentAssignments, deadline, steps, timedOut)) {
                return true;
            }

            currentAssignments.remove(currentAssignments.size() - 1);
        }
        return false;
    }
}
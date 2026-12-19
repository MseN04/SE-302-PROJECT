package service;
import model.Classroom;
import model.Course;
import model.ExamAssignment;
import model.ExamSlot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ConstraintManager {

    private boolean enforceNoConsecutiveSlots = true; // FR 11
    private int maxExamsPerDayPerStudent = 2;         // FR 12
    private final Set<Integer> blockedDays = new HashSet<>(); // FR 9

    public void setEnforceNoConsecutiveSlots(boolean enforceNoConsecutiveSlots) {
        this.enforceNoConsecutiveSlots = enforceNoConsecutiveSlots;
    }

    public boolean isEnforceNoConsecutiveSlots() {
        return enforceNoConsecutiveSlots;
    }

    public void setMaxExamsPerDayPerStudent(int maxExamsPerDayPerStudent) {
        this.maxExamsPerDayPerStudent = maxExamsPerDayPerStudent;
    }

    public int getMaxExamsPerDayPerStudent() {
        return maxExamsPerDayPerStudent;
    }

    public void setBlockedDays(Set<Integer> days) {
        blockedDays.clear();
        if (days != null) {
            blockedDays.addAll(days);
        }
    }

    public boolean isSlotAllowed(ExamSlot slot) {
        return !blockedDays.contains(slot.getDayIndex());
    }

    /**
     * Checks student-level rules (FR 10, FR 11, FR 12) by inspecting only same-day assignments.
     */
    public boolean canAssignCourseToSlot(Course course, ExamSlot candidateSlot,
                                         List<ExamAssignment> currentAssignments) {
        if (!isSlotAllowed(candidateSlot)) {
            return false;
        }

        int candidateDay = candidateSlot.getDayIndex();
        int candidateSlotIdx = candidateSlot.getSlotIndex();

        List<ExamAssignment> sameDayAssignments = new ArrayList<>();
        for (ExamAssignment existing : currentAssignments) {
            if (existing.getSlot().getDayIndex() == candidateDay) {
                sameDayAssignments.add(existing);
            }
        }
        if (sameDayAssignments.isEmpty()) {
            return true;
        }

        Set<String> courseStudents = new HashSet<>(course.getEnrolledStudentIds());
        Map<String, Integer> sameDayCounts = new HashMap<>();

        for (ExamAssignment existing : sameDayAssignments) {
            int existingSlotIdx = existing.getSlot().getSlotIndex();
            boolean sameSlot = (existingSlotIdx == candidateSlotIdx);
            boolean consecutive = enforceNoConsecutiveSlots && Math.abs(existingSlotIdx - candidateSlotIdx) == 1;

            for (String studentId : existing.getCourse().getEnrolledStudentIds()) {
                if (!courseStudents.contains(studentId)) {
                    continue;
                }
                if (sameSlot || consecutive) {
                    return false;
                }
                int count = sameDayCounts.merge(studentId, 1, Integer::sum);
                if (count >= maxExamsPerDayPerStudent) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Allocates available classroom(s) in 'slot' with capacity >= enrollment (FR 13, FR 14),
     * preferring the smallest sufficient room and balancing usage evenly across rooms.
     */
    public List<Classroom> allocateClassrooms(Course course, ExamSlot slot,
                                              List<Classroom> allClassrooms,
                                              List<ExamAssignment> currentAssignments) {
        Set<String> occupiedRooms = new HashSet<>();
        Map<String, Integer> usageCount = new HashMap<>();

        for (ExamAssignment existing : currentAssignments) {
            boolean sameSlot = existing.getSlot().equals(slot);
            for (Classroom c : existing.getAssignedClassrooms()) {
                usageCount.merge(c.getRoomId(), 1, Integer::sum);
                if (sameSlot) {
                    occupiedRooms.add(c.getRoomId());
                }
            }
        }

        List<Classroom> freeRooms = new ArrayList<>();
        for (Classroom c : allClassrooms) {
            if (!occupiedRooms.contains(c.getRoomId())) {
                freeRooms.add(c);
            }
        }

        // Single room: smallest sufficient capacity first, then least-used room
        freeRooms.sort(Comparator.comparingInt(Classroom::getCapacity)
                .thenComparingInt(c -> usageCount.getOrDefault(c.getRoomId(), 0)));
        for (Classroom single : freeRooms) {
            if (single.getCapacity() >= course.getEnrollmentCount()) {
                return Collections.singletonList(single);
            }
        }

        // Multi-classroom splitting: largest capacity first, then least-used room
        freeRooms.sort(Comparator.comparingInt(Classroom::getCapacity).reversed()
                .thenComparingInt(c -> usageCount.getOrDefault(c.getRoomId(), 0)));
        List<Classroom> chosen = new ArrayList<>();
        int accumulated = 0;
        int needed = course.getEnrollmentCount();

        for (Classroom room : freeRooms) {
            chosen.add(room);
            accumulated += room.getCapacity();
            if (accumulated >= needed) {
                return chosen;
            }
        }

        return Collections.emptyList();
    }
}
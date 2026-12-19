package service;

import model.Classroom;
import model.Course;
import model.ExamAssignment;
import model.ExamSlot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 - Validates all mandatory and custom scheduling constraints (FR 9, FR 10, FR 11, FR 12, FR 13, FR 14).
 - Author: Umut Berk Şanlı (SE 302 - Team #7)
 */
public class ConstraintManager {

    private boolean enforceNoConsecutiveSlots = true; // FR 11
    private int maxExamsPerDayPerStudent = 2;          // FR 12
    private final Set<Integer> blockedDays = new HashSet<>(); // FR 9 custom constraint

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
     - Checks whether assigning 'course' to 'candidateSlot' violates student-level rules (FR 10, FR 11, FR 12).
     */
    public boolean canAssignCourseToSlot(Course course, ExamSlot candidateSlot,
                                         List<ExamAssignment> currentAssignments) {
        if (!isSlotAllowed(candidateSlot)) {
            return false;
        }

        Set<String> courseStudents = new HashSet<>(course.getEnrolledStudentIds());

        for (String studentId : courseStudents) {
            int sameDayCount = 0;

            for (ExamAssignment existing : currentAssignments) {
                if (!existing.getCourse().getEnrolledStudentIds().contains(studentId)) {
                    continue;
                }
                ExamSlot existingSlot = existing.getSlot();

                // FR 10: No student assigned to two exams in the exact same time slot
                if (existingSlot.equals(candidateSlot)) {
                    return false;
                }

                if (existingSlot.getDayIndex() == candidateSlot.getDayIndex()) {
                    sameDayCount++;

                    // FR 11: No student assigned to two consecutive time slots on the same day
                    if (enforceNoConsecutiveSlots &&
                            Math.abs(existingSlot.getSlotIndex() - candidateSlot.getSlotIndex()) == 1) {
                        return false;
                    }
                }
            }

            // FR 12: Max 2 exams per day for any student
            if (sameDayCount >= maxExamsPerDayPerStudent) {
                return false;
            }
        }
        return true;
    }

    /**
     - Allocates one or more available classrooms in 'slot' so total capacity >= course enrollment,
     - preventing classroom collisions (FR 13, FR 14). Returns empty list if insufficient capacity.
     */
    public List<Classroom> allocateClassrooms(Course course, ExamSlot slot,
                                              List<Classroom> allClassrooms,
                                              List<ExamAssignment> currentAssignments) {
        Set<String> occupiedRooms = new HashSet<>();
        for (ExamAssignment existing : currentAssignments) {
            if (existing.getSlot().equals(slot)) {
                for (Classroom c : existing.getAssignedClassrooms()) {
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

        // Prefer single room that fits first; otherwise combine largest rooms to split course (FR 13)
        freeRooms.sort(Comparator.comparingInt(Classroom::getCapacity));
        for (Classroom single : freeRooms) {
            if (single.getCapacity() >= course.getEnrollmentCount()) {
                return Collections.singletonList(single);
            }
        }

        // Multi-classroom splitting
        freeRooms.sort(Comparator.comparingInt(Classroom::getCapacity).reversed());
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

        return Collections.emptyList(); // Not enough free seats in this slot
    }
}

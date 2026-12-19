package model;

import java.io.Serializable;
import java.util.Objects;

public class ExamSlot implements Serializable, Comparable<ExamSlot> {
    private static final long serialVersionUID = 1L;

    private final int dayIndex;
    private final int slotIndex;
    private final String timeLabel;

    public ExamSlot(int dayIndex, int slotIndex, String timeLabel) {
        this.dayIndex = dayIndex;
        this.slotIndex = slotIndex;
        this.timeLabel = timeLabel;
    }

    public int getDayIndex() {
        return dayIndex;
    }

    public int getSlotIndex() {
        return slotIndex;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    @Override
    public int compareTo(ExamSlot other) {
        if (this.dayIndex != other.dayIndex) {
            return Integer.compare(this.dayIndex, other.dayIndex);
        }
        return Integer.compare(this.slotIndex, other.slotIndex);
    }

    @Override
    public String toString() {
        return "Day " + dayIndex + " | Slot " + slotIndex + " (" + timeLabel + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExamSlot)) return false;
        ExamSlot examSlot = (ExamSlot) o;
        return dayIndex == examSlot.dayIndex && slotIndex == examSlot.slotIndex;
    }

    @Override
    public int hashCode() {
        return Objects.hash(dayIndex, slotIndex);
    }
}

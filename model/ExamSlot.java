package model;

import java.io.Serializable;

public class ExamSlot implements Serializable, Comparable<ExamSlot> {
    private static final long serialVersionUID = 1L;
    private int dayIndex;
    private int slotIndex;
    private String timeLabel;

    public ExamSlot(int dayIndex, int slotIndex, String timeLabel) {}
    public int getDayIndex() { return 0; }
    public int getSlotIndex() { return 0; }
    public String getTimeLabel() { return null; }
    @Override public int compareTo(ExamSlot other) { return 0; }
}
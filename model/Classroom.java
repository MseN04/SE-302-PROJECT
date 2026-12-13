package model;

import java.io.Serializable;
import java.util.Objects;

/**
 - Represents an exam classroom with a fixed seating capacity.
 - Author: Furkan Bayrak (SE 302 - Team #7)
 */
public class Classroom implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String roomId;
    private final int capacity;

    public Classroom(String roomId, int capacity) {
        this.roomId = roomId.trim();
        this.capacity = capacity;
    }

    public String getRoomId() {
        return roomId;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return roomId + " (Cap: " + capacity + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Classroom)) return false;
        Classroom that = (Classroom) o;
        return Objects.equals(roomId, that.roomId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomId);
    }
}


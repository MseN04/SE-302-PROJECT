package service;

import model.ExamSchedule;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 - Provides persistent saving and loading of generated ExamSchedule objects to/from disk (FR 15).
 - Author: Furkan Bayrak (SE 302 - Team #7)
 */
public class ScheduleStorage {

    public void saveSchedule(ExamSchedule schedule, File file) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(schedule);
        }
    }

    public ExamSchedule loadSchedule(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (!(obj instanceof ExamSchedule)) {
                throw new IOException("Selected file does not contain a valid ExamSchedule.");
            }
            return (ExamSchedule) obj;
        }
    }
}

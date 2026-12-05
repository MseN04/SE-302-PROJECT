package service;

import model.Classroom;
import model.Course;
import model.Student;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class CSVImporter {

    public static class ImportResult {
        public Map<String, Course> courses;
        public Map<String, Student> students;
        public Map<String, Classroom> classrooms;
        public List<String> warnings;

        public boolean hasErrorsOrWarnings() { return false; }
    }

    public ImportResult importAll(File coursesFile, File studentsFile,
                                  File classroomsFile, File attendanceFile) throws IOException { return null; }
    private void parseCourses(File file, ImportResult result) throws IOException {}
    private void parseStudents(File file, ImportResult result) throws IOException {}
    private void parseClassrooms(File file, ImportResult result) throws IOException {}
    private void parseAttendance(File file, ImportResult result) throws IOException {}
}
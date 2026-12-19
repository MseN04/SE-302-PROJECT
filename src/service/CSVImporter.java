package service;

import model.Classroom;
import model.Course;
import model.Student;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CSVImporter {

    public static class ImportResult {
        public Map<String, Course> courses = new LinkedHashMap<>();
        public Map<String, Student> students = new LinkedHashMap<>();
        public Map<String, Classroom> classrooms = new LinkedHashMap<>();
        public List<String> warnings = new ArrayList<>();

        public boolean hasErrorsOrWarnings() {
            return !warnings.isEmpty();
        }
    }

    public ImportResult importAll(File coursesFile, File studentsFile,
                                  File classroomsFile, File attendanceFile) throws IOException {
        ImportResult result = new ImportResult();

        parseCourses(coursesFile, result);
        parseStudents(studentsFile, result);
        parseClassrooms(classroomsFile, result);
        parseAttendance(attendanceFile, result);

        return result;
    }

    private void parseCourses(File file, ImportResult result) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || (lineNum == 1 && line.toLowerCase().startsWith("course"))) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 2 || parts[0].trim().isEmpty()) {
                    result.warnings.add("courses.csv line " + lineNum + ": Invalid format, skipped.");
                    continue;
                }
                String code = parts[0].trim();
                String name = parts[1].trim();
                result.courses.put(code, new Course(code, name));
            }
        }
    }

    private void parseStudents(File file, ImportResult result) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || (lineNum == 1 && line.toLowerCase().startsWith("student"))) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 2 || parts[0].trim().isEmpty()) {
                    result.warnings.add("students.csv line " + lineNum + ": Invalid format, skipped.");
                    continue;
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                result.students.put(id, new Student(id, name));
            }
        }
    }

    private void parseClassrooms(File file, ImportResult result) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || (lineNum == 1 && line.toLowerCase().contains("room"))) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 2 || parts[0].trim().isEmpty()) {
                    result.warnings.add("classrooms.csv line " + lineNum + ": Invalid format, skipped.");
                    continue;
                }
                String roomId = parts[0].trim();
                try {
                    int capacity = Integer.parseInt(parts[1].trim());
                    if (capacity <= 0) {
                        result.warnings.add("classrooms.csv line " + lineNum + ": Non-positive capacity for " + roomId);
                        continue;
                    }
                    result.classrooms.put(roomId, new Classroom(roomId, capacity));
                } catch (NumberFormatException e) {
                    result.warnings.add("classrooms.csv line " + lineNum + ": Invalid capacity number '" + parts[1].trim() + "'");
                }
            }
        }
    }

    private void parseAttendance(File file, ImportResult result) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || (lineNum == 1 && line.toLowerCase().startsWith("student"))) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 2) {
                    result.warnings.add("attendance.csv line " + lineNum + ": Missing columns, skipped.");
                    continue;
                }
                String studentId = parts[0].trim();
                String courseCode = parts[1].trim();

                Student student = result.students.get(studentId);
                Course course = result.courses.get(courseCode);

                if (student == null) {
                    result.warnings.add("attendance.csv line " + lineNum + ": Unknown student ID '" + studentId + "'.");
                    continue;
                }
                if (course == null) {
                    result.warnings.add("attendance.csv line " + lineNum + ": Unknown course code '" + courseCode + "'.");
                    continue;
                }

                student.addCourse(courseCode);
                course.addStudent(studentId);
            }
        }
    }
}
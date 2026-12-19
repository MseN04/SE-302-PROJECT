package service;

import model.Classroom;
import model.Course;
import model.Student;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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

    private List<String> readLines(File file) throws IOException {
        byte[] bytes = Files.readAllBytes(file.toPath());
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            text = new String(bytes, Charset.forName("windows-1254"));
        }
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        List<String> lines = new ArrayList<>();
        for (String l : text.split("\\r?\\n|\\r", -1)) {
            lines.add(l.trim());
        }
        return lines;
    }

    private boolean isHeader(String line, int lineNum) {
        if (lineNum != 1) return false;
        String up = line.toUpperCase(Locale.ROOT);
        if (up.startsWith("ALL OF")) return true;
        if (line.matches(".*\\d.*")) return false;
        return up.contains("COURSE") || up.contains("STUDENT")
                || up.contains("ROOM") || up.contains("CAPACITY")
                || up.contains("NAME") || up.contains("ID");
    }

    private void parseCourses(File file, ImportResult result) throws IOException {
        int lineNum = 0;
        for (String line : readLines(file)) {
            lineNum++;
            if (line.isEmpty() || isHeader(line, lineNum)) continue;
            String[] parts = line.split("[,;]");
            String code = parts[0].trim();
            if (code.isEmpty()) {
                result.warnings.add("courses.csv line " + lineNum + ": Invalid format, skipped.");
                continue;
            }
            String name = (parts.length >= 2 && !parts[1].trim().isEmpty()) ? parts[1].trim() : code;
            result.courses.put(code, new Course(code, name));
        }
    }

    private void parseStudents(File file, ImportResult result) throws IOException {
        int lineNum = 0;
        for (String line : readLines(file)) {
            lineNum++;
            if (line.isEmpty() || isHeader(line, lineNum)) continue;
            String[] parts = line.split("[,;]");
            String id = parts[0].trim();
            if (id.isEmpty()) {
                result.warnings.add("students.csv line " + lineNum + ": Invalid format, skipped.");
                continue;
            }
            String name = (parts.length >= 2 && !parts[1].trim().isEmpty()) ? parts[1].trim() : id;
            result.students.put(id, new Student(id, name));
        }
    }

    private void parseClassrooms(File file, ImportResult result) throws IOException {
        int lineNum = 0;
        for (String line : readLines(file)) {
            lineNum++;
            if (line.isEmpty() || isHeader(line, lineNum)) continue;
            String[] parts = line.split("[,;]");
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

    private void parseAttendance(File file, ImportResult result) throws IOException {
        int lineNum = 0;
        String currentCourseCode = null;

        for (String line : readLines(file)) {
            lineNum++;
            if (line.isEmpty() || isHeader(line, lineNum)) continue;

            if (line.startsWith("\"[") && line.endsWith("]\"")) {
                line = line.substring(1, line.length() - 1).trim();
            }

            if (line.startsWith("[") && line.endsWith("]")) {
                if (currentCourseCode == null) {
                    result.warnings.add("attendance.csv line " + lineNum + ": Student list found without a preceding course code.");
                    continue;
                }
                Course course = result.courses.get(currentCourseCode);
                if (course == null) {
                    result.warnings.add("attendance.csv line " + lineNum + ": Unknown course code '" + currentCourseCode + "'.");
                    continue;
                }
                String inner = line.substring(1, line.length() - 1).trim();
                if (inner.isEmpty()) continue;

                for (String rawId : inner.split(",")) {
                    String studentId = rawId.replace("'", "").replace("\"", "").trim();
                    if (studentId.isEmpty()) continue;
                    Student student = result.students.get(studentId);
                    if (student == null) {
                        result.warnings.add("attendance.csv line " + lineNum + ": Unknown student ID '" + studentId + "'.");
                        continue;
                    }
                    student.addCourse(currentCourseCode);
                    course.addStudent(studentId);
                }
                continue;
            }

            if (!line.contains(",") && !line.contains(";")) {
                currentCourseCode = line;
                continue;
            }

            String[] parts = line.split("[,;]");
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
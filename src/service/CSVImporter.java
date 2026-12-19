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
        if (line.matches(".\\d.")) return false;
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

  }
}
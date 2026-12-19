package ui;

import model.*;
import service.CSVImporter;
import service.ConstraintManager;
import service.ScheduleGenerator;
import service.ScheduleStorage;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import javax.swing.event.DocumentEvent;
import java.util.concurrent.ExecutionException;


import javax.swing.event.DocumentListener;
import java.util.*;
import java.util.List;
public class MainFrame extends JFrame {
    private final CSVImporter csvImporter = new CSVImporter();
    private final ConstraintManager constraintManager = new ConstraintManager();
    private final ScheduleGenerator scheduleGenerator = new ScheduleGenerator();
    private final ScheduleStorage scheduleStorage = new ScheduleStorage();
    private ExamSchedule currentSchedule;

    private CSVImporter.ImportResult currentData;
    private JButton importBtn;
    private JButton generateBtn;
    private JMenuItem importItem;
    private JMenuItem generateItem;


    private JSpinner daysSpinner;
    private JSpinner slotsPerDaySpinner;
    private JCheckBox noConsecutiveCheckBox;
    private JTextField blockedDaysField;
    private JLabel statusLabel;

    private JComboBox<String> classroomSelector;
    private DefaultTableModel classroomTableModel;
    private JComboBox<String> studentSelector;
    private JTextField studentSearchField;
    private final List<String> allStudentItems = new ArrayList<>();

    private DefaultTableModel studentTableModel;
    private JComboBox<String> courseSelector;
    private DefaultTableModel courseTableModel;
    private JComboBox<String> daySelector;
    private DefaultTableModel dayTableModel;

    public MainFrame() {
        super("Exam Scheduling System - SE 302 Team #7");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);

        initMenuBar();
        initLayout();
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
         importItem = new JMenuItem("Import / Re-import CSV Files...");
        importItem.addActionListener(e -> handleImportCsv());
        JMenuItem saveItem = new JMenuItem("Save Schedule...");
        saveItem.addActionListener(e -> handleSaveSchedule());
        JMenuItem loadItem = new JMenuItem("Load Schedule...");
        loadItem.addActionListener(e -> handleLoadSchedule());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(importItem);
        fileMenu.addSeparator();
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu scheduleMenu = new JMenu("Schedule");
       generateItem = new JMenuItem("Generate Exam Schedule");
        generateItem.addActionListener(e -> handleGenerateSchedule());
        scheduleMenu.add(generateItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem manualItem = new JMenuItem("User Manual");
        manualItem.addActionListener(e -> showUserManual());
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Exam Scheduling Desktop Application\nSE 302 - Team #7\nStand-alone Java Swing Edition",
                "About Exam Scheduling System", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(manualItem);
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(scheduleMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private void initLayout() {
        setLayout(new BorderLayout(8, 8));


        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topPanel.setBorder(BorderFactory.createTitledBorder("Exam Period & Constraints Configuration"));

        importBtn = new JButton("Import / Re-import CSVs");
        importBtn.addActionListener(e -> handleImportCsv());

        daysSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 30, 1));
        slotsPerDaySpinner = new JSpinner(new SpinnerNumberModel(4, 1, 8, 1));
        noConsecutiveCheckBox = new JCheckBox("No Consecutive Exams (FR 11)", true);
        blockedDaysField = new JTextField("", 6);
        blockedDaysField.setToolTipText("Optional comma-separated day numbers to exclude (e.g., 3)");

        generateBtn = new JButton("Generate Schedule");
        generateBtn.addActionListener(e -> handleGenerateSchedule());

        topPanel.add(importBtn);
        topPanel.add(new JLabel("Days:"));
        topPanel.add(daysSpinner);
        topPanel.add(new JLabel("Slots/Day:"));
        topPanel.add(slotsPerDaySpinner);
        topPanel.add(noConsecutiveCheckBox);
        topPanel.add(new JLabel("Blocked Days:"));
        topPanel.add(blockedDaysField);
        topPanel.add(generateBtn);

        add(topPanel, BorderLayout.NORTH);


        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Classroom View (FR 5)", createClassroomPanel());
        tabbedPane.addTab("Student View (FR 6)", createStudentPanel());
        tabbedPane.addTab("Course View (FR 7)", createCoursePanel());
        tabbedPane.addTab("Day / Slot View (FR 8)", createDayPanel());
        add(tabbedPane, BorderLayout.CENTER);


        statusLabel = new JLabel("Ready. Please import the 4 CSV files (courses, students, classrooms, attendance) to start.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel createClassroomPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        classroomSelector = new JComboBox<>();
        classroomSelector.addActionListener(e -> refreshClassroomTable());
        filter.add(new JLabel("Select Classroom:"));
        filter.add(classroomSelector);

        classroomTableModel = new DefaultTableModel(new String[]{"Day", "Time Slot", "Course Code", "Course Name", "Enrolled"}, 0);
        panel.add(filter, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(classroomTableModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));

        studentSearchField = new JTextField(15);
        studentSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterStudentSelector();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterStudentSelector();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterStudentSelector();
            }
        });

        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> studentSearchField.setText(""));

        studentSelector = new JComboBox<>();
        studentSelector.addActionListener(e -> refreshStudentTable());

        filter.add(new JLabel("Search Student (ID/Name):"));
        filter.add(studentSearchField);
        filter.add(clearBtn);
        filter.add(new JLabel("Select Student:"));
        filter.add(studentSelector);

        studentTableModel = new DefaultTableModel(new String[]{"Day", "Time Slot", "Course Code", "Course Name", "Assigned Room"}, 0);
        panel.add(filter, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(studentTableModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        courseSelector = new JComboBox<>();
        courseSelector.addActionListener(e -> refreshCourseTable());
        filter.add(new JLabel("Select Course:"));
        filter.add(courseSelector);

        courseTableModel = new DefaultTableModel(new String[]{"Course Code", "Course Name", "Day", "Time Slot", "Classroom(s)", "Students"}, 0);
        panel.add(filter, BorderLayout.NORTH);
        JTable courseTable = new JTable(courseTableModel);
        courseTable.getColumnModel().getColumn(0).setPreferredWidth(100); // Course Code
        courseTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Course Name
        courseTable.getColumnModel().getColumn(2).setPreferredWidth(65);  // Day
        courseTable.getColumnModel().getColumn(3).setPreferredWidth(105); // Time Slot
        courseTable.getColumnModel().getColumn(4).setPreferredWidth(380); // Classroom(s)
        courseTable.getColumnModel().getColumn(5).setPreferredWidth(70);  // Students
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDayPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        daySelector = new JComboBox<>();
        daySelector.addActionListener(e -> refreshDayTable());
        filter.add(new JLabel("Select Exam Day:"));
        filter.add(daySelector);

        dayTableModel = new DefaultTableModel(new String[]{"Time Slot", "Course Code", "Course Name", "Classroom(s)", "Enrolled"}, 0);
        panel.add(filter, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(dayTableModel)), BorderLayout.CENTER);
        return panel;
    }

    private void handleImportCsv() {
        JFileChooser chooser = new JFileChooser(".");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Select Folder Containing courses, students, classrooms, and attendance CSV files");

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File folder = chooser.getSelectedFile();
        File coursesFile = findCsvFile(folder, "courses.csv", "course");
        File studentsFile = findCsvFile(folder, "students.csv", "student");
        File classroomsFile = findCsvFile(folder, "classrooms.csv", "room");
        File attendanceFile = findCsvFile(folder, "attendance.csv", "attendance");

        if (coursesFile == null || studentsFile == null || classroomsFile == null || attendanceFile == null) {
            JOptionPane.showMessageDialog(this,
                    "Missing one or more required CSV files in selected folder:\n" +
                            "courses, students, classrooms, attendance (.csv)",
                    "CSV Import Error (FR 16)", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            currentData = csvImporter.importAll(coursesFile, studentsFile, classroomsFile, attendanceFile);
            currentSchedule = null;
            daySelector.removeAllItems();
            populateSelectorsFromData();
            refreshAllViews();

            if (currentData.hasErrorsOrWarnings()) {
                JTextArea textArea = new JTextArea(String.join("\n", currentData.warnings), 14, 52);
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                JOptionPane.showMessageDialog(this, new JScrollPane(textArea),
                        "CSV Validation Warnings (" + currentData.warnings.size() + ")",
                        JOptionPane.WARNING_MESSAGE);
            }


            statusLabel.setText("Loaded " + currentData.courses.size() + " courses, "
                    + currentData.students.size() + " students, "
                    + currentData.classrooms.size() + " classrooms.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to read CSV files: " + ex.getMessage(),
                    "Import Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void handleGenerateSchedule() {
        if (currentData == null || currentData.courses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please import CSV data first.",
                    "No Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int totalDays = (Integer) daysSpinner.getValue();
        int slotsPerDay = (Integer) slotsPerDaySpinner.getValue();
        constraintManager.setEnforceNoConsecutiveSlots(noConsecutiveCheckBox.isSelected());

        Set<Integer> blocked = new HashSet<>();
        String rawBlocked = blockedDaysField.getText().trim();
        if (!rawBlocked.isEmpty()) {
            for (String token : rawBlocked.split(",")) {
                String trimmed = token.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                try {
                    int day = Integer.parseInt(trimmed);
                    if (day < 1 || day > totalDays) {
                        JOptionPane.showMessageDialog(this,
                                "Blocked day '" + day + "' is out of range (must be between 1 and " + totalDays + ").",
                                "Invalid Blocked Days", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    blocked.add(day);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Invalid value '" + trimmed + "' in Blocked Days. Use comma-separated day numbers (e.g., 2, 4).",
                            "Invalid Blocked Days", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
        }

        if (blocked.size() >= totalDays) {
            JOptionPane.showMessageDialog(this,
                    "All exam days are blocked. Please remove at least one blocked day or increase Days.",
                    "Invalid Blocked Days", JOptionPane.WARNING_MESSAGE);
            return;
        }

        constraintManager.setBlockedDays(blocked);

        setBusy(true);
        statusLabel.setText("Generating schedule, please wait...");

        List<Course> coursesCopy = new ArrayList<>(currentData.courses.values());
        List<Classroom> classroomsCopy = new ArrayList<>(currentData.classrooms.values());
        long start = System.currentTimeMillis();

        SwingWorker<ExamSchedule, Void> worker = new SwingWorker<ExamSchedule, Void>() {
            @Override
            protected ExamSchedule doInBackground() throws Exception {
                return scheduleGenerator.generate(coursesCopy, classroomsCopy, totalDays, slotsPerDay, constraintManager);
            }

            @Override
            protected void done() {
                setBusy(false);
                long elapsed = System.currentTimeMillis() - start;
                try {
                    currentSchedule = get();
                    daySelector.removeAllItems();
                    for (int d = 1; d <= totalDays; d++) {
                        daySelector.addItem("Day " + d);
                    }
                    refreshAllViews();

                    statusLabel.setText(currentSchedule.getGenerationNote() + " (" + elapsed + " ms)");
                    if (currentSchedule.isRelaxedConstraintsUsed()) {
                        JOptionPane.showMessageDialog(MainFrame.this, currentSchedule.getGenerationNote(),
                                "Constraint Relaxation Applied", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    statusLabel.setText("Schedule generation failed (" + elapsed + " ms).");
                    String msg = (cause.getMessage() != null) ? cause.getMessage() : "Unable to generate schedule.";
                    if (msg.toLowerCase(java.util.Locale.ROOT).contains("capacity")) {
                        JOptionPane.showMessageDialog(
                                MainFrame.this,
                                msg,
                                "Schedule Generation Failed",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    if (totalDays < 30) {
                        int choice = JOptionPane.showConfirmDialog(MainFrame.this,
                                cause.getMessage() + "\n\nSuggestions: Increase Days, increase Slots/Day, or remove Blocked Days.\n"
                                        + "Would you like to increase Days to " + (totalDays + 1) + " and retry now?",
                                "Schedule Generation Failed",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.ERROR_MESSAGE);
                        if (choice == JOptionPane.YES_OPTION) {
                            daysSpinner.setValue(totalDays + 1);
                            handleGenerateSchedule();
                        }
                    } else {
                        JOptionPane.showMessageDialog(MainFrame.this,
                                cause.getMessage() + "\n\nPlease increase Slots/Day or adjust constraints.",
                                "Schedule Generation Failed", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    statusLabel.setText("Schedule generation was interrupted.");
                }
            }
        };
        worker.execute();
    }

    private void setBusy(boolean busy) {
        importBtn.setEnabled(!busy);
        generateBtn.setEnabled(!busy);
        importItem.setEnabled(!busy);
        generateItem.setEnabled(!busy);
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    private File findCsvFile(File folder, String exactName, String keyword) {
        File exact = new File(folder, exactName);
        if (exact.exists()) return exact;

        File[] files = folder.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".csv") && name.toLowerCase().contains(keyword));
        return (files != null && files.length > 0) ? files[0] : null;
    }

    private void handleSaveSchedule() {
        if (currentSchedule == null) {
            JOptionPane.showMessageDialog(this, "No generated schedule to save.",
                    "Save Schedule", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser(".");
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                scheduleStorage.saveSchedule(currentSchedule, chooser.getSelectedFile());
                statusLabel.setText("Schedule saved to " + chooser.getSelectedFile().getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving schedule: " + ex.getMessage(),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
        private void handleLoadSchedule() {
            JFileChooser chooser = new JFileChooser(".");
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    currentSchedule = scheduleStorage.loadSchedule(chooser.getSelectedFile());
                    populateSelectorsFromSchedule();
                    refreshAllViews();
                    statusLabel.setText("Schedule loaded from " + chooser.getSelectedFile().getName());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error loading schedule: " + ex.getMessage(),
                            "Load Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    private String formatStudentLabel(Student s) {
        if (s.getFullName() == null || s.getFullName().isEmpty() || s.getStudentId().equals(s.getFullName())) {
            return s.getStudentId();
        }
        return s.getStudentId() + " - " + s.getFullName();
    }

    private void populateSelectorsFromData() {
        classroomSelector.removeAllItems();
        for (Classroom c : currentData.classrooms.values()) {
            classroomSelector.addItem(c.getRoomId());
        }

        allStudentItems.clear();
        for (Student s : currentData.students.values()) {
            allStudentItems.add(formatStudentLabel(s));
        }
        studentSearchField.setText("");
        filterStudentSelector();

        courseSelector.removeAllItems();
        for (Course c : currentData.courses.values()) {
            courseSelector.addItem(c.getCourseCode());
        }
    }


    private void refreshAllViews() {
        refreshClassroomTable();
        refreshStudentTable();
        refreshCourseTable();
        refreshDayTable();
    }
    private void refreshClassroomTable() {
        classroomTableModel.setRowCount(0);
        if (currentSchedule == null || classroomSelector.getSelectedItem() == null) return;
        String roomId = classroomSelector.getSelectedItem().toString();
        for (ExamAssignment a : currentSchedule.getAssignmentsByClassroom(roomId)) {
            classroomTableModel.addRow(new Object[]{
                    "Day " + a.getSlot().getDayIndex(),
                    a.getSlot().getTimeLabel(),
                    a.getCourse().getCourseCode(),
                    a.getCourse().getCourseName(),
                    a.getStudentCountInRoom(roomId) + " / " + a.getCourse().getEnrollmentCount()
            });
        }
    }
    private void populateSelectorsFromSchedule() {
        Set<String> rooms = new TreeSet<>();
        Set<String> students = new TreeSet<>();
        Set<String> courses = new TreeSet<>();

        for (ExamAssignment a : currentSchedule.getAllAssignments()) {
            courses.add(a.getCourse().getCourseCode());
            for (Classroom c : a.getAssignedClassrooms()) {
                rooms.add(c.getRoomId());
            }
            for (String studentId : a.getCourse().getEnrolledStudentIds()) {
                if (currentData != null && currentData.students.containsKey(studentId)) {
                    Student s = currentData.students.get(studentId);
                    students.add(formatStudentLabel(s));
                } else {
                    students.add(studentId);
                }
            }
        }

        classroomSelector.removeAllItems();
        for (String r : rooms) classroomSelector.addItem(r);

        allStudentItems.clear();
        allStudentItems.addAll(students);
        studentSearchField.setText("");
        filterStudentSelector();

        courseSelector.removeAllItems();
        for (String c : courses) courseSelector.addItem(c);

        daySelector.removeAllItems();
        for (int d = 1; d <= currentSchedule.getTotalDays(); d++) {
            daySelector.addItem("Day " + d);
        }
    }
    private void filterStudentSelector() {
        String query = studentSearchField.getText().trim().toLowerCase();
        studentSelector.removeAllItems();
        for (String item : allStudentItems) {
            if (query.isEmpty() || item.toLowerCase().contains(query)) {
                studentSelector.addItem(item);
            }
        }
        refreshStudentTable();
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        if (currentSchedule == null || studentSelector.getSelectedItem() == null) return;
        String selected = studentSelector.getSelectedItem().toString();
        String studentId = selected.split(" - ")[0].trim();
        for (ExamAssignment a : currentSchedule.getAssignmentsByStudent(studentId)) {
            studentTableModel.addRow(new Object[]{
                    "Day " + a.getSlot().getDayIndex(),
                    a.getSlot().getTimeLabel(),
                    a.getCourse().getCourseCode(),
                    a.getCourse().getCourseName(),
                    a.getRoomForStudent(studentId)
            });
        }
    }
    private void refreshCourseTable() {
        courseTableModel.setRowCount(0);
        if (currentSchedule == null || courseSelector.getSelectedItem() == null) return;
        String courseCode = courseSelector.getSelectedItem().toString();
        ExamAssignment a = currentSchedule.getAssignmentByCourse(courseCode);
        if (a != null) {
            courseTableModel.addRow(new Object[]{
                    a.getCourse().getCourseCode(),
                    a.getCourse().getCourseName(),
                    "Day " + a.getSlot().getDayIndex(),
                    a.getSlot().getTimeLabel(),
                    a.getClassroomNamesFormatted(),
                    a.getCourse().getEnrollmentCount()
            });
        }
    }
    private void refreshDayTable() {
        dayTableModel.setRowCount(0);
        if (currentSchedule == null || daySelector.getSelectedItem() == null) return;
        int day = daySelector.getSelectedIndex() + 1;
        for (ExamAssignment a : currentSchedule.getAssignmentsByDay(day)) {
            dayTableModel.addRow(new Object[]{
                    a.getSlot().getTimeLabel(),
                    a.getCourse().getCourseCode(),
                    a.getCourse().getCourseName(),
                    a.getClassroomNamesFormatted(),
                    a.getCourse().getEnrollmentCount()
            });
        }
    }
    private void showUserManual() {
        String manual = "EXAM SCHEDULING SYSTEM - USER MANUAL (NFR 1)\n\n"
                + "1. Import CSV Data: Click 'Import / Re-import CSVs' and choose the directory containing\n"
                + "   courses.csv, students.csv, classrooms.csv, and attendance.csv.\n"
                + "2. Configure Period & Constraints: Set total exam days, daily slots, and optional blocked days.\n"
                + "3. Generate Schedule: Click 'Generate Schedule'. Mandatory rules ensure no student has\n"
                + "   overlapping exams, consecutive exams on the same day, or >2 exams per day.\n"
                + "4. View Perspectives: Inspect the schedule by Classroom, Student, Course, or Day/Slot.\n"
                + "5. Save & Load: Use File -> Save Schedule / Load Schedule to persist schedules on disk.";
        JOptionPane.showMessageDialog(this, manual, "User Manual", JOptionPane.INFORMATION_MESSAGE);
    }
    }

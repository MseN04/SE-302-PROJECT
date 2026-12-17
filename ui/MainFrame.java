package ui;

import model.ExamSchedule;
import service.CSVImporter;
import service.ConstraintManager;
import service.ScheduleGenerator;
import service.ScheduleStorage;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {
    private final CSVImporter csvImporter = new CSVImporter();
    private final ConstraintManager constraintManager = new ConstraintManager();
    private final ScheduleGenerator scheduleGenerator = new ScheduleGenerator();
    private final ScheduleStorage scheduleStorage = new ScheduleStorage();

    private CSVImporter.ImportResult currentData;
    private ExamSchedule currentSchedule;

    private JSpinner daysSpinner;
    private JSpinner slotsPerDaySpinner;
    private JCheckBox noConsecutiveCheckBox;
    private JTextField blockedDaysField;
    private JLabel statusLabel;

    private JComboBox<String> classroomSelector;
    private DefaultTableModel classroomTableModel;
    private JComboBox<String> studentSelector;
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
        JMenuItem importItem = new JMenuItem("Import / Re-import CSV Files...");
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
        JMenuItem generateItem = new JMenuItem("Generate Exam Schedule");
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

        JButton importBtn = new JButton("Import / Re-import CSVs");
        importBtn.addActionListener(e -> handleImportCsv());

        daysSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 30, 1));
        slotsPerDaySpinner = new JSpinner(new SpinnerNumberModel(4, 1, 8, 1));
        noConsecutiveCheckBox = new JCheckBox("No Consecutive Exams (FR 11)", true);
        blockedDaysField = new JTextField("", 6);
        blockedDaysField.setToolTipText("Optional comma-separated day numbers to exclude (e.g., 3)");

        JButton generateBtn = new JButton("Generate Schedule");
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
        studentSelector = new JComboBox<>();
        studentSelector.addActionListener(e -> refreshStudentTable());
        filter.add(new JLabel("Select Student:"));
        filter.add(studentSelector);

        studentTableModel = new DefaultTableModel(new String[]{"Day", "Time Slot", "Course Code", "Course Name", "Assigned Room"}, 0);
        panel.add(filter, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(studentTableModel)), BorderLayout.CENTER);
        return panel;
    }
    private JPanel createCoursePanel() {JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        courseSelector = new JComboBox<>();
        courseSelector.addActionListener(e -> refreshCourseTable());
        filter.add(new JLabel("Select Course:"));
        filter.add(courseSelector);

        courseTableModel = new DefaultTableModel(new String[]{"Course Code", "Course Name", "Day", "Time Slot", "Classroom(s)", "Students"}, 0);
        panel.add(filter, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(courseTableModel)), BorderLayout.CENTER);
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
    private void handleImportCsv() {}
    private void handleGenerateSchedule() {}
    private void handleSaveSchedule() {}
    private void handleLoadSchedule() {}
    private void populateSelectorsFromData() {}
    private void refreshAllViews() {}
    private void refreshClassroomTable() {}
    private void refreshStudentTable() {}
    private void refreshCourseTable() {}
    private void refreshDayTable() {}
    private void showUserManual() {}
}
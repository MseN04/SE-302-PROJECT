package ui;

import model.ExamSchedule;
import service.CSVImporter;
import service.ConstraintManager;
import service.ScheduleGenerator;
import service.ScheduleStorage;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private CSVImporter csvImporter;
    private ConstraintManager constraintManager;
    private ScheduleGenerator scheduleGenerator;
    private ScheduleStorage scheduleStorage;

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

    public MainFrame() {}
    private void initMenuBar() {}
    private void initLayout() {}
    private JPanel createClassroomPanel() { return null; }
    private JPanel createStudentPanel() { return null; }
    private JPanel createCoursePanel() { return null; }
    private JPanel createDayPanel() { return null; }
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
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package siakad.view;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import javax.swing.JComboBox;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import siakad.auth.Session;
import siakad.dao.SemesterDAO;
import siakad.dao.TaskDAO;
import siakad.model.Lecturers;
import siakad.model.Semesters;
import siakad.model.Tasks;

import siakad.model.viewrows.OpenScheduleRow;
import siakad.model.viewrows.StudentTaskRow;
import siakad.viewmodel.LecturerViewModel;

/**
 *
 * @author ACER
 */
public class LecturerView extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LecturerView.class.getName());
    private final LecturerViewModel lecturerViewModel;
    
    private DefaultTableModel scheduleTableModel;
    private DefaultTableModel TaskTableModel;
    private DefaultTableModel StudentGradeTableModel;
    private DefaultTableModel ClassGradeTableModel;
    
    private final SemesterDAO semesterDAO = new SemesterDAO();
    private final TaskDAO taskdao = new TaskDAO();
    
    private List<Semesters> semesterList = new ArrayList<>();
    private List<OpenScheduleRow> taskScheduleList = new ArrayList<>();
    private List<OpenScheduleRow> gradeScheduleList = new ArrayList<>();
    
    private final Lecturers currentUser = (Lecturers) Session.getCurrentUsers();
    
    private boolean scheduleLoaded = false;
    private boolean taskLoaded = false;
    private boolean gradeLoaded = false;
    
    private int selectedTaskId = -1;
    private int selectedTaskDetailId = -1;
    
    /**
     * Creates new form LecturerView
     */
    public LecturerView() {
        initComponents();

        lecturerViewModel = new LecturerViewModel(currentUser);

        // Initialize tables
        initScheduleTable();
        initTaskTable(tableTask);
        initClassGradeTable();
        initStudentGradeTable();

        // Load semester
        loadSemesterComboBox();

        // Initialize listeners
        initPeriodListener();
        initTaskTableListener(tableTask);
        initGradeTaskTableListener();
        initStudentGradeTableListener();

        initScheduleListener(comboClassTask, tableTask);
        initGradeScheduleListener();

        // Tab listener
        initTabListener();

        // Initial panel
        loadSchedulePanel();
        scheduleLoaded = true;
        
        if (currentUser != null && currentUser.getName() != null) {
            lblWelcome.setText("Welcome, " + currentUser.getName());
        }
    }
    
    private void loadTaskPanel() {
        try {
            lecturerViewModel.loadAllSchedules();

            taskScheduleList = new ArrayList<>(
                    lecturerViewModel.getSchedules()
            );

            loadScheduleComboBox(comboClassTask, taskScheduleList);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load Schedule: " + ex.getMessage());
        }
    }

    private void loadSchedulePanel() {
        try {
            int selectedIndex = comboPeriod.getSelectedIndex();

            if (selectedIndex < 0) {
                return;
            }

            Semesters selectedSemester = semesterList.get(selectedIndex);

            lecturerViewModel.loadSchedulesByPeriod(
                    selectedSemester.getId_semester()
            );

            displaySchedules();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load schedules: " + ex.getMessage()
            );
        }
    }

    private void loadGradePanel() {
        try {
            StudentGradeTableModel.setRowCount(0);
            ClassGradeTableModel.setRowCount(0);

            selectedTaskId = -1;
            selectedTaskDetailId = -1;
            txtScore.setText("");

            lecturerViewModel.loadAllSchedules();

            gradeScheduleList = new ArrayList<>(
                    lecturerViewModel.getSchedules()
            );

            loadScheduleComboBox(comboClassGrade, gradeScheduleList);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load grading panel: " + ex.getMessage());
        }
    }
    
    private void initGradeScheduleListener() {
        comboClassGrade.addActionListener(e -> {
            int selectedIndex = comboClassGrade.getSelectedIndex();

            if (selectedIndex >= 0
                    && selectedIndex < gradeScheduleList.size()) {

                OpenScheduleRow selectedSchedule
                        = gradeScheduleList.get(selectedIndex);

                try {
                    lecturerViewModel.loadTasksBySchedule(
                            selectedSchedule.getId_schedule()
                    );

                    displayGradeTasks();

                    StudentGradeTableModel.setRowCount(0);
                    selectedTaskId = -1;
                    selectedTaskDetailId = -1;

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Failed to load tasks: " + ex.getMessage());
                }
            }
        });
    }
    
    private void initTabListener() {
        tabLecturer.addChangeListener(e -> {
            int selectedTab = tabLecturer.getSelectedIndex();

            switch (selectedTab) {
                case 0:
                    if (!scheduleLoaded) {
                        loadSchedulePanel();
                        scheduleLoaded = true;
                    }
                    break;

                case 1:
                    if (!taskLoaded) {
                        loadTaskPanel();
                        taskLoaded = true;
                    }
                    break;

                case 2:
                    if (!gradeLoaded) {
                        loadGradePanel();
                        gradeLoaded = true;
                    }
                    break;
                    
            }
        });
    }
    
    private void initScheduleTable() {
        scheduleTableModel = new DefaultTableModel();
        scheduleTableModel.addColumn("Schedule Code");
        scheduleTableModel.addColumn("Subject Code");
        scheduleTableModel.addColumn("Subject");
        scheduleTableModel.addColumn("Credit");
        scheduleTableModel.addColumn("Day");
        scheduleTableModel.addColumn("Start Hour");
        scheduleTableModel.addColumn("End Hour");
        scheduleTableModel.addColumn("Room");
        tableLecturerSchedule.setModel(scheduleTableModel);
    }
    
    private void initPeriodListener() {

        comboPeriod.addActionListener(e -> {

            int selectedIndex = comboPeriod.getSelectedIndex();

            if (selectedIndex >= 0) {
                Semesters selected = semesterList.get(selectedIndex);

                loadSchedules(selected.getId_semester());
            }
        });
    }
    
        private void initTaskTable(JTable table) {
        TaskTableModel = new DefaultTableModel();
        TaskTableModel.addColumn("Task ID");
        TaskTableModel.addColumn("Task Code");
        TaskTableModel.addColumn("Task Name");
        table.setModel(TaskTableModel);
    }
    
    private void initTaskTableListener(JTable table) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {

                int selectedRow = table.getSelectedRow();

                if (selectedRow >= 0) {
                    selectedTaskId = (int) TaskTableModel.getValueAt(
                            selectedRow, 0
                    );

                    Tasks selectedTask = null;

                    for (Tasks task : lecturerViewModel.getTasks()) {
                        if (task.getId_task() == selectedTaskId) {
                            selectedTask = task;
                            break;
                        }
                    }

                    if (selectedTask != null) {
                        txtTaskCode.setText(selectedTask.getCode());
                        txtTaskName.setText(selectedTask.getName());
                        txtTaskDescription.setText(selectedTask.getDescription());

                        txtDeadline.setText(
                                selectedTask.getDeadline() != null
                                ? selectedTask.getDeadline().toString()
                                : ""
                        );

                        txtWeight.setText(
                                String.valueOf(selectedTask.getWeight())
                        );
                    }
                    
                    loadStudentTasks(selectedTaskId, tableStudentGrade);
                }
            }
        });
    }
    
    private void initStudentGradeTableListener() {
        tableStudentGrade.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tableStudentGrade.getSelectedRow();

                if (selectedRow >= 0) {
                    int modelRow = tableStudentGrade.convertRowIndexToModel(selectedRow);

                    StudentTaskRow selectedStudent
                            = lecturerViewModel.getStudentTaskRows().get(modelRow);

                    selectedTaskDetailId = selectedStudent.getId_task_detail();

                    txtScore.setText(
                            selectedStudent.getScore() == null
                            ? ""
                            : selectedStudent.getScore().toString()
                    );
                } else {
                    selectedTaskDetailId = -1;
                    txtScore.setText("");
                }
            }
        });
    }
    
    private void initGradeTaskTableListener() {
    tableClassGrade.getSelectionModel()
            .addListSelectionListener(e -> {

        if (!e.getValueIsAdjusting()) {
            int selectedRow = tableClassGrade.getSelectedRow();

            if (selectedRow >= 0) {
                int modelRow =
                        tableClassGrade.convertRowIndexToModel(selectedRow);

                selectedTaskId = (int) ClassGradeTableModel.getValueAt(
                        modelRow, 0
                );

                selectedTaskDetailId = -1;

                loadStudentTasks(
                        selectedTaskId,
                        tableStudentGrade
                );

            } else {
                selectedTaskId = -1;
                selectedTaskDetailId = -1;
                StudentGradeTableModel.setRowCount(0);
                txtScore.setText("");
            }
        }
    });
}
      
    private void initScheduleListener(
            JComboBox comboBox, JTable table) {

        comboBox.addActionListener(e -> {
            int selectedIndex = comboBox.getSelectedIndex();

            if (selectedIndex >= 0
                    && selectedIndex < taskScheduleList.size()) {

                OpenScheduleRow selectedSchedule
                        = taskScheduleList.get(selectedIndex);

                loadTasks(selectedSchedule.getId_schedule(), table);
            }
        });
    }
    
    private void displaySchedules() {

        scheduleTableModel.setRowCount(0);

        List<OpenScheduleRow> schedules = lecturerViewModel.getSchedules();

        for (OpenScheduleRow schedule : schedules) {

            scheduleTableModel.addRow(new Object[]{
                schedule.getSchedule_code(),
                schedule.getSubject_code(),
                schedule.getSubject_name(),
                schedule.getCredit(),
                schedule.getDay(),
                schedule.getStart_hour(),
                schedule.getEnd_hour(),
                schedule.getRoom_code()
            });
        }
    }
    
    private void loadSchedules(int idSemester) {

        try {
            lecturerViewModel.loadSchedulesByPeriod(idSemester);
            displaySchedules();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load schedules : " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private void loadSemesterComboBox() {
        try {
            semesterList = semesterDAO.load();

            comboPeriod.removeAllItems();

            for (Semesters semester : semesterList) {
                comboPeriod.addItem(semester.toString());
            }

            if (!semesterList.isEmpty()) {
                comboPeriod.setSelectedIndex(0);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load semesters: " + ex.getMessage()
            );
        }
    }
    
    private void loadScheduleComboBox(
            JComboBox combobox,
            List<OpenScheduleRow> schedules) {

        combobox.removeAllItems();

        for (OpenScheduleRow schedule : schedules) {
            combobox.addItem(
                    schedule.getSchedule_code() + " - "
                    + schedule.getSubject_name() + " ("
                    + schedule.getDay() + ", "
                    + schedule.getStart_hour() + ":00)"
            );
        }
    }
    
    private void displayTasks(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        model.setRowCount(0);

        List<Tasks> tasks = lecturerViewModel.getTasks();

        for (Tasks task : tasks) {
            model.addRow(new Object[]{
                task.getId_task(),
                task.getCode(),
                task.getName()
            });
        }
    }
    
   
    
    private void loadTasks(int idSchedule, JTable table) {
        try {
            lecturerViewModel.loadTasksBySchedule(idSchedule);
            displayTasks(table);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load tasks: " + ex.getMessage()
            );
        }
    }
    
    
    private Tasks buildTasks(){
        String taskcode = txtTaskCode.getText().trim();
        String taskname = txtTaskName.getText().trim();
        String description = txtTaskDescription.getText().trim();
        
        String deadline = txtDeadline.getText().trim();
        LocalDate taskdeadline = LocalDate.parse(deadline);
        
        String weight = txtWeight.getText().trim();
        double taskweight = Double.parseDouble(weight);
        int selectedIndex = comboClassTask.getSelectedIndex();

        if (selectedIndex < 0) {
            JOptionPane.showMessageDialog(this, "Please choose a class first!");
            return null;
        }

        try{
            int idschedule = taskScheduleList.get(selectedIndex).getId_schedule();
            
        if ( taskcode.isEmpty() || taskname.isEmpty() || description.isEmpty()
                || deadline.isEmpty() || weight.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All field must be filled!",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }
            return new Tasks(0, taskcode, taskname, description, taskdeadline, taskweight, idschedule);
            
        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Date format must be yyyy-MM-dd!");
            return null;

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "weight must be numbers!");
            return null;
        }
    }
    
    private void clearTaskFields() {
        txtTaskCode.setText("");
        txtTaskName.setText("");
        txtTaskDescription.setText("");
        txtDeadline.setText("");
        txtWeight.setText("");
    }
    
    private void displayStudentTasks(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (StudentTaskRow student : lecturerViewModel.getStudentTaskRows()) {
            model.addRow(new Object[]{
                student.getStudent_number(),
                student.getStudent_name(),
                student.getDeadline(),
                student.getSubmitted_at(),
                student.getScore()
            });
        }
    }
    
    private void loadStudentTasks(int idTask, JTable table) {
        try {
            lecturerViewModel.loadStudentsByTask(idTask);
            displayStudentTasks(table);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load student tasks: " + ex.getMessage()
            );
        }
    }

    private void initClassGradeTable() {
        ClassGradeTableModel = new DefaultTableModel();

        ClassGradeTableModel.addColumn("Task ID");
        ClassGradeTableModel.addColumn("Task Code");
        ClassGradeTableModel.addColumn("Task Name");

        tableClassGrade.setModel(ClassGradeTableModel);
    }
    
    private void initStudentGradeTable() {
        StudentGradeTableModel = new DefaultTableModel();
        StudentGradeTableModel.addColumn("Student Number");
        StudentGradeTableModel.addColumn("Student Name");
        StudentGradeTableModel.addColumn("Deadline");
        StudentGradeTableModel.addColumn("Submitted At");
        StudentGradeTableModel.addColumn("Score");

        tableStudentGrade.setModel(StudentGradeTableModel);
    }
    
    private void displayGradeTasks() {
        ClassGradeTableModel.setRowCount(0);

        List<Tasks> tasks = lecturerViewModel.getTasks();

        for (Tasks task : tasks) {
            ClassGradeTableModel.addRow(new Object[]{
                task.getId_task(),
                task.getCode(),
                task.getName()
            });
        }
    }
    
    private void initGradeScheduleListener(JComboBox combobox) {
        combobox.addActionListener(e -> {
            int selectedIndex = combobox.getSelectedIndex();

            if (selectedIndex >= 0) {
                OpenScheduleRow selectedSchedule = gradeScheduleList.get(selectedIndex);

                try {
                    lecturerViewModel.loadTasksBySchedule(
                            selectedSchedule.getId_schedule()
                    );

                    displayGradeTasks();

                    StudentGradeTableModel.setRowCount(0);
                    selectedTaskId = -1;

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Failed to load tasks: " + ex.getMessage());
                }
            }
        });
    }
    
    private void setTaskScore() {
        if (selectedTaskDetailId < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a student first!");
            return;
        }

        try {
            String scoreText = txtScore.getText().trim();

            if (scoreText.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a score!");
                return;
            }

            int score = Integer.parseInt(scoreText);

            if (score < 0 || score > 100) {
                JOptionPane.showMessageDialog(this,
                        "Score must be between 0 and 100!");
                return;
            }

            lecturerViewModel.updateTaskScore(selectedTaskDetailId, score);

            JOptionPane.showMessageDialog(this,
                    "Score updated successfully!");

            loadStudentTasks(selectedTaskId, tableStudentGrade);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Score must be a valid number!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to update score: " + ex.getMessage());
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        btnLogout = new javax.swing.JButton();
        tabLecturer = new javax.swing.JTabbedPane();
        Schedules = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableLecturerSchedule = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        comboPeriod = new javax.swing.JComboBox<>();
        panelTasks = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        comboClassTask = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableTask = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtTaskDescription = new javax.swing.JTextArea();
        txtTaskCode = new javax.swing.JTextField();
        txtTaskName = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtDeadline = new javax.swing.JTextField();
        btnAddTask = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDeleteTask = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        jLabel15 = new javax.swing.JLabel();
        txtWeight = new javax.swing.JTextField();
        btnRefresh = new javax.swing.JButton();
        panelGrading = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        comboClassGrade = new javax.swing.JComboBox<>();
        jLabel13 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tableClassGrade = new javax.swing.JTable();
        jLabel14 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tableStudentGrade = new javax.swing.JTable();
        btnSubmitGrade = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        lblStudentIDGrading = new javax.swing.JLabel();
        btnSetScore = new javax.swing.JButton();
        txtScore = new javax.swing.JTextField();
        btnRefreshGrade = new javax.swing.JButton();

        jLabel2.setText("jLabel2");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("SIAKAD - Lecturer Dashboard");

        lblWelcome.setText("Welcome,");

        btnLogout.setBackground(new java.awt.Color(204, 0, 0));
        btnLogout.setText("Log Out");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        tabLecturer.setTabPlacement(javax.swing.JTabbedPane.LEFT);

        tableLecturerSchedule.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tableLecturerSchedule);

        jLabel3.setText("Period: ");

        comboPeriod.addActionListener(this::comboPeriodActionPerformed);

        javax.swing.GroupLayout SchedulesLayout = new javax.swing.GroupLayout(Schedules);
        Schedules.setLayout(SchedulesLayout);
        SchedulesLayout.setHorizontalGroup(
            SchedulesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SchedulesLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(comboPeriod, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, SchedulesLayout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 730, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        SchedulesLayout.setVerticalGroup(
            SchedulesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SchedulesLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(SchedulesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(comboPeriod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(139, Short.MAX_VALUE))
        );

        tabLecturer.addTab("Schedules", Schedules);

        jLabel4.setText("Class: ");

        comboClassTask.addActionListener(this::comboClassTaskActionPerformed);

        tableTask.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tableTask);

        jLabel8.setText("Task Code  : ");

        jLabel9.setText("Task Name : ");

        jLabel10.setText("Description :");

        txtTaskDescription.setColumns(20);
        txtTaskDescription.setRows(5);
        jScrollPane3.setViewportView(txtTaskDescription);

        txtTaskCode.addActionListener(this::txtTaskCodeActionPerformed);

        txtTaskName.addActionListener(this::txtTaskNameActionPerformed);

        jLabel11.setText("Deadline :");

        txtDeadline.addActionListener(this::txtDeadlineActionPerformed);

        btnAddTask.setText("Add");
        btnAddTask.addActionListener(this::btnAddTaskActionPerformed);

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(this::btnUpdateActionPerformed);

        btnDeleteTask.setText("Delete");
        btnDeleteTask.addActionListener(this::btnDeleteTaskActionPerformed);

        btnClear.setText("Clear");
        btnClear.addActionListener(this::btnClearActionPerformed);

        jLabel15.setText("Weight   :");

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        javax.swing.GroupLayout panelTasksLayout = new javax.swing.GroupLayout(panelTasks);
        panelTasks.setLayout(panelTasksLayout);
        panelTasksLayout.setHorizontalGroup(
            panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTasksLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2)
                    .addGroup(panelTasksLayout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelTasksLayout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTaskCode))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelTasksLayout.createSequentialGroup()
                                .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel9)
                                    .addComponent(jLabel10)
                                    .addComponent(jLabel11)
                                    .addComponent(jLabel15))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtDeadline)
                                    .addComponent(jScrollPane3)
                                    .addComponent(txtTaskName)
                                    .addComponent(txtWeight, javax.swing.GroupLayout.PREFERRED_SIZE, 427, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 89, Short.MAX_VALUE)
                        .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(btnAddTask, javax.swing.GroupLayout.DEFAULT_SIZE, 143, Short.MAX_VALUE)
                                .addComponent(btnUpdate, javax.swing.GroupLayout.DEFAULT_SIZE, 143, Short.MAX_VALUE))
                            .addComponent(btnDeleteTask, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnClear, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap())
                    .addGroup(panelTasksLayout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(comboClassTask, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnRefresh))))
        );
        panelTasksLayout.setVerticalGroup(
            panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTasksLayout.createSequentialGroup()
                .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(comboClassTask, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(btnRefresh))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelTasksLayout.createSequentialGroup()
                        .addComponent(btnAddTask, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelTasksLayout.createSequentialGroup()
                                .addGap(4, 4, 4)
                                .addComponent(jLabel6))
                            .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDeleteTask, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelTasksLayout.createSequentialGroup()
                        .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtTaskCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(txtTaskName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel10)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(14, 14, 14)
                        .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel11)
                            .addComponent(txtDeadline, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelTasksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtWeight, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel15))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tabLecturer.addTab("Tasks", panelTasks);

        jLabel12.setText("Class : ");

        comboClassGrade.addActionListener(this::comboClassGradeActionPerformed);

        jLabel13.setText("Tasks");

        tableClassGrade.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane4.setViewportView(tableClassGrade);

        jLabel14.setText("Students Status");

        tableStudentGrade.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane5.setViewportView(tableStudentGrade);

        btnSubmitGrade.setText("Submit Grade");
        btnSubmitGrade.addActionListener(this::btnSubmitGradeActionPerformed);

        jLabel16.setText("Task Score:");

        lblStudentIDGrading.setText("Selected Student ID : -");

        btnSetScore.setText("Set Score");
        btnSetScore.addActionListener(this::btnSetScoreActionPerformed);

        btnRefreshGrade.setText("Refresh");
        btnRefreshGrade.addActionListener(this::btnRefreshGradeActionPerformed);

        javax.swing.GroupLayout panelGradingLayout = new javax.swing.GroupLayout(panelGrading);
        panelGrading.setLayout(panelGradingLayout);
        panelGradingLayout.setHorizontalGroup(
            panelGradingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelGradingLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(panelGradingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4)
                    .addGroup(panelGradingLayout.createSequentialGroup()
                        .addComponent(jLabel13)
                        .addContainerGap())
                    .addGroup(panelGradingLayout.createSequentialGroup()
                        .addGroup(panelGradingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelGradingLayout.createSequentialGroup()
                                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 603, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(panelGradingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(btnSubmitGrade, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel16)
                                    .addComponent(lblStudentIDGrading, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnSetScore, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtScore)))
                            .addComponent(jLabel14))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(panelGradingLayout.createSequentialGroup()
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(comboClassGrade, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnRefreshGrade))))
        );
        panelGradingLayout.setVerticalGroup(
            panelGradingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelGradingLayout.createSequentialGroup()
                .addGroup(panelGradingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(comboClassGrade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefreshGrade))
                .addGap(12, 12, 12)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(panelGradingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelGradingLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jLabel14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                    .addGroup(panelGradingLayout.createSequentialGroup()
                        .addGap(43, 43, 43)
                        .addComponent(lblStudentIDGrading)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel16)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtScore, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(7, 7, 7)
                        .addComponent(btnSetScore, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                        .addComponent(btnSubmitGrade, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );

        tabLecturer.addTab("Grading", panelGrading);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(tabLecturer)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblWelcome)
                        .addGap(12, 12, 12)
                        .addComponent(btnLogout))
                    .addComponent(jSeparator1, javax.swing.GroupLayout.Alignment.LEADING))
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(lblWelcome)
                    .addComponent(btnLogout))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabLecturer)
                .addGap(15, 15, 15))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        int ok = JOptionPane.showConfirmDialog(this,
                "Are you sure want to log out?", "Logout", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }

        Session.Logout();
        new LoginView().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void comboPeriodActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboPeriodActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_comboPeriodActionPerformed

    private void comboClassTaskActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboClassTaskActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_comboClassTaskActionPerformed

    private void txtTaskCodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTaskCodeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTaskCodeActionPerformed

    private void txtTaskNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTaskNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTaskNameActionPerformed

    private void txtDeadlineActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDeadlineActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDeadlineActionPerformed

    private void btnAddTaskActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddTaskActionPerformed
        // TODO add your handling code here:
        Tasks newTask = buildTasks();

        if (newTask == null) {
            return;
        }

        try {
            int generatedId = taskdao.add(newTask);

            JOptionPane.showMessageDialog(this,
                    "Task Added! ID: " + generatedId);

            int selectedIndex = comboClassTask.getSelectedIndex();

            if (selectedIndex >= 0) {
                loadTasks(taskScheduleList.get(selectedIndex).getId_schedule(), tableTask);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to add task: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnAddTaskActionPerformed

    private void btnDeleteTaskActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteTaskActionPerformed
        // TODO add your handling code here:
        if (selectedTaskId == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a task!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure want to delete this task??",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                taskdao.delete(selectedTaskId);

                JOptionPane.showMessageDialog(this, "Task deleted successfully!");

                selectedTaskId = -1;
                clearTaskFields();

                int index = comboClassTask.getSelectedIndex();
                if (index >= 0) {
                    loadTasks(taskScheduleList.get(index).getId_schedule(), tableTask);
                }

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Unable to delete task: " + ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnDeleteTaskActionPerformed

    private void btnSubmitGradeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitGradeActionPerformed
        // TODO add your handling code here:
        int selectedIndex = comboClassGrade.getSelectedIndex();

        if (selectedIndex < 0 || selectedIndex >= gradeScheduleList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a class first!");
            return;
        }

        int idSchedule
                = gradeScheduleList.get(selectedIndex).getId_schedule();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Submit end grades for all students in this class?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            lecturerViewModel.submitEndGrades(idSchedule);

            JOptionPane.showMessageDialog(
                    this,
                    "End grades submitted successfully!"
            );

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to submit end grades: " + ex.getMessage()
            );
        }
    }//GEN-LAST:event_btnSubmitGradeActionPerformed

    private void btnSetScoreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSetScoreActionPerformed
        // TODO add your handling code here:
        setTaskScore();
        
    }//GEN-LAST:event_btnSetScoreActionPerformed

    private void comboClassGradeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboClassGradeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_comboClassGradeActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        if (selectedTaskId == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a task!");
            return;
        }

        Tasks updatedTask = buildTasks();

        if (updatedTask == null) {
            return;
        }

        Tasks task = new Tasks(
                selectedTaskId,
                updatedTask.getCode(),
                updatedTask.getName(),
                updatedTask.getDescription(),
                updatedTask.getDeadline(),
                updatedTask.getWeight(),
                updatedTask.getId_schedule()
        );

        try {
            taskdao.update(task);

            JOptionPane.showMessageDialog(this, "Task updated successfully!");

            int index = comboClassTask.getSelectedIndex();
            if (index >= 0) {
                loadTasks(taskScheduleList.get(index).getId_schedule(), tableTask);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to update task: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
        clearTaskFields();
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        int selectedIndex = comboClassTask.getSelectedIndex();

        if (selectedIndex < 0 || selectedIndex >= taskScheduleList.size()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a class first!",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idSchedule = taskScheduleList.get(selectedIndex).getId_schedule();

        selectedTaskId = -1;
        clearTaskFields();

        loadTasks(idSchedule, tableTask);
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnRefreshGradeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshGradeActionPerformed
        // TODO add your handling code here:
        if (selectedTaskId < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a task first!");
            return;
        }

        loadStudentTasks(selectedTaskId, tableStudentGrade);
    }//GEN-LAST:event_btnRefreshGradeActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new LecturerView().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Schedules;
    private javax.swing.JButton btnAddTask;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDeleteTask;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRefreshGrade;
    private javax.swing.JButton btnSetScore;
    private javax.swing.JButton btnSubmitGrade;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> comboClassGrade;
    private javax.swing.JComboBox<String> comboClassTask;
    private javax.swing.JComboBox<String> comboPeriod;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblStudentIDGrading;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JPanel panelGrading;
    private javax.swing.JPanel panelTasks;
    private javax.swing.JTabbedPane tabLecturer;
    private javax.swing.JTable tableClassGrade;
    private javax.swing.JTable tableLecturerSchedule;
    private javax.swing.JTable tableStudentGrade;
    private javax.swing.JTable tableTask;
    private javax.swing.JTextField txtDeadline;
    private javax.swing.JTextField txtScore;
    private javax.swing.JTextField txtTaskCode;
    private javax.swing.JTextArea txtTaskDescription;
    private javax.swing.JTextField txtTaskName;
    private javax.swing.JTextField txtWeight;
    // End of variables declaration//GEN-END:variables
}

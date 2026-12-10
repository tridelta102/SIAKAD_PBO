/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package siakad.view;

import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Semesters;
import siakad.model.viewrows.StudentCardRow;
import siakad.viewmodel.StudentViewModel;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import siakad.auth.Session;
import siakad.dao.EnrollmentDAO;
import siakad.model.Students;
import siakad.model.Tasks;
import siakad.model.viewrows.OpenScheduleRow;
import siakad.model.viewrows.StudentEnrollmentRow;

/**
 *
 * @author ACER
 */
public class StudentView extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(StudentView.class.getName());
    private StudentViewModel studentViewModel = new StudentViewModel();
    private List<Semesters> studentSemesterOptions = new ArrayList<>();
    
    private final Students currentUser = (Students) Session.getCurrentUsers();
    private final int currentStudentId = currentUser.getId_student();

    private DefaultTableModel studentCardTableModel;
    private DefaultTableModel registrationTableModel;
    private DefaultTableModel studentTaskTableModel;
    
    private List<StudentEnrollmentRow> studentEnrollmentOptions;

    /**
     * Creates new form StudentsView
     */
    public StudentView() {
        initComponents();

        // Initialize ViewModel
        studentViewModel = new StudentViewModel();

        // Student Card
        initStudentCardTable();
        loadStudentPeriodCombo(currentStudentId);

        // Registration
        initRegistrationTable();
        loadRegistrationTable();

        // Assignment
        initStudentTaskTable();
        loadStudentClassCombo(currentStudentId);

        if (currentUser != null && currentUser.getName() != null) {
            lblWelcome.setText("Welcome, " + currentUser.getName());
        }
        
        // Event listeners
        comboPeriod.addActionListener(e
                -> loadStudentCardTable(currentStudentId));

        comboClass.addActionListener(e
                -> loadStudentTaskTable());

        tableTaskStudent.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int selectedRow = tableTaskStudent.getSelectedRow();

            if (selectedRow < 0) {
                return;
            }

            int taskId = (int) studentTaskTableModel.getValueAt(selectedRow, 0);

            for (Tasks task : studentViewModel.getStudentTasks()) {
                if (task.getId_task() == taskId) {
                    txtTaskTitle.setText(task.getName());
                    txtDeadline.setText(task.getDeadline().toString());
                    textAreaTask.setText(task.getDescription());
                    break;
                }
            }
        });

        btnSubmit.addActionListener(e -> submitStudentTask());
        lblNumber.setText("Student Number: " + currentUser.getIdentifier());
        lblGPA.setText("GPA: " + currentUser.getGpa());
    }
    
    private void refreshAll(){
        loadStudentPeriodCombo(currentStudentId);
        loadRegistrationTable();
        loadStudentClassCombo(currentStudentId);
        loadStudentTaskTable();
    }
    
    private void initStudentCardTable() {
        studentCardTableModel = new DefaultTableModel(
                new Object[]{
                    "Enrollment ID",
                    "Subject Code",
                    "Subject Name",
                    "Credit",
                    "Lecturer",
                    "Day",
                    "Start Hour",
                    "End Hour",
                    "Room",
                    "Grade",
                    "Academic Year",
                    "Academic Term"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableStudentCard.setModel(studentCardTableModel);
    }
    
    private void loadStudentPeriodCombo(int idStudent) {
        try {
            studentViewModel.loadStudentSemesters(idStudent);

            studentSemesterOptions
                    = studentViewModel.getStudentSemesters();

            comboPeriod.removeAllItems();

            for (Semesters semester : studentSemesterOptions) {
                comboPeriod.addItem(semester.toString());
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load semesters: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private void loadStudentCardTable(int idStudent) {
        int selectedIndex = comboPeriod.getSelectedIndex();

        studentCardTableModel.setRowCount(0);
        lblTotalCredits.setText("Total Credit: 0");
        lblSemesterGrade.setText("IPS: -");
        
        if (selectedIndex == -1) {
            studentCardTableModel.setRowCount(0);
            return;
        }

        Semesters selectedSemester
                = studentSemesterOptions.get(selectedIndex);

        studentCardTableModel.setRowCount(0);

        if (selectedSemester == null) {
            return;
        }

        try {
            studentViewModel.loadStudentCard(
                    idStudent,
                    selectedSemester.getId_semester()
            );

            for (StudentCardRow row : studentViewModel.getStudentCardRows()) {
                studentCardTableModel.addRow(new Object[]{
                    row.getId_enrollment(),
                    row.getSubject_code(),
                    row.getSubject_name(),
                    row.getCredit(),
                    row.getLecturer_name(),
                    row.getDay(),
                    row.getStart_hour(),
                    row.getEnd_hour(),
                    row.getRoom_code(),
                    row.getChar_grade() == null ? "-" : row.getChar_grade(),
                    row.getAcademic_year(),
                    row.getAcademic_term()
                });
            }
            
            lblTotalCredits.setText(
                    "Total Credit: " + studentViewModel.calculateTotalCredit()
            );

            double ips = studentViewModel.calculateIPS();

            lblSemesterGrade.setText(
                    ips < 0
                            ? "Semester Grade : -"
                            : String.format("Semester Grade : %.2f", ips)
            );

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load student card: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    //tab Regis
    private void initRegistrationTable() {
        registrationTableModel = new DefaultTableModel(
                new Object[]{
                    "Schedule ID",
                    "Schedule Code",
                    "Subject Code",
                    "Subject Name",
                    "Credit",
                    "Lecturer",
                    "Day",
                    "Start Hour",
                    "End Hour",
                    "Room",
                    "Seats Left"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableRegistration.setModel(registrationTableModel);
    }
    
    private void loadRegistrationTable() {
        registrationTableModel.setRowCount(0);

        try {
            studentViewModel.loadOpenSchedules();

            for (OpenScheduleRow row : studentViewModel.getOpenSchedules()) {
                registrationTableModel.addRow(new Object[]{
                    row.getId_schedule(),
                    row.getSchedule_code(),
                    row.getSubject_code(),
                    row.getSubject_name(),
                    row.getCredit(),
                    row.getLecturer_name(),
                    row.getDay(),
                    row.getStart_hour(),
                    row.getEnd_hour(),
                    row.getRoom_code(),
                    row.getSeatsLeft()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load open schedules: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    //tab Assignment
    private void initStudentTaskTable() {
        studentTaskTableModel = new DefaultTableModel(
            new Object[]{
                "Task ID",
                "Task Code",
                "Task Name",
                "Deadline"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableTaskStudent.setModel(studentTaskTableModel);
    }
    
    private void loadStudentClassCombo(int idStudent) {
        try {
            studentViewModel.loadStudentEnrollments(idStudent);

            studentEnrollmentOptions = studentViewModel.getStudentEnrollments();

            comboClass.removeAllItems();

            for (StudentEnrollmentRow enrollment : studentEnrollmentOptions) {
                comboClass.addItem(enrollment.toString());
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load classes: " + e.getMessage());
        }
    }
    
    private void loadStudentTaskTable() {
        studentTaskTableModel.setRowCount(0);

        txtTaskTitle.setText("");
        txtDeadline.setText("");
        textAreaTask.setText("");

        int selectedIndex = comboClass.getSelectedIndex();

        if (selectedIndex < 0) {
            return;
        }

        try {
            StudentEnrollmentRow enrollment =
                    studentEnrollmentOptions.get(selectedIndex);

            studentViewModel.loadStudentTasks(enrollment.getId_enrollment());

            for (Tasks task : studentViewModel.getStudentTasks()) {
                studentTaskTableModel.addRow(new Object[]{
                    task.getId_task(),
                    task.getCode(),
                    task.getName(),
                    task.getDeadline()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load tasks: " + e.getMessage());
        }
    }
    
    private void submitStudentTask() {
        int selectedRow = tableTaskStudent.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a task first.");
            return;
        }

        int selectedClass = comboClass.getSelectedIndex();

        if (selectedClass < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a class first.");
            return;
        }

        int taskId = (int) studentTaskTableModel.getValueAt(selectedRow, 0);

        StudentEnrollmentRow enrollment
                = studentEnrollmentOptions.get(selectedClass);

        int idEnrollment = enrollment.getId_enrollment();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to submit this task?",
                "Confirm Submission",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            studentViewModel.submitTask(idEnrollment, taskId);

            JOptionPane.showMessageDialog(this,
                    "Task submitted successfully!");

            loadStudentTaskTable();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to submit task: " + e.getMessage());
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

        jLabel1 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        btnLogout = new javax.swing.JButton();
        tabStudent = new javax.swing.JTabbedPane();
        panelRegistration = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableRegistration = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        btnStudentEnroll = new javax.swing.JButton();
        panelStudentCard = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableStudentCard = new javax.swing.JTable();
        lblPeriodSC = new javax.swing.JLabel();
        lblTotalCredits = new javax.swing.JLabel();
        comboPeriod = new javax.swing.JComboBox<>();
        lblSemesterGrade = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        btnCancelClass = new javax.swing.JButton();
        panelAssignment = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tableTaskStudent = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        comboClass = new javax.swing.JComboBox<>();
        btnSubmit = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        textAreaTask = new javax.swing.JTextArea();
        jLabel9 = new javax.swing.JLabel();
        txtTaskTitle = new javax.swing.JTextField();
        txtDeadline = new javax.swing.JTextField();
        btnRefreshAll = new javax.swing.JButton();
        lblNumber = new javax.swing.JLabel();
        lblGPA = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("SIAKAD - Student Dashboard");

        lblWelcome.setText("Welcome,");

        btnLogout.setBackground(new java.awt.Color(204, 0, 0));
        btnLogout.setText("Log Out");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        tabStudent.setTabPlacement(javax.swing.JTabbedPane.LEFT);

        jLabel3.setText("Currently Open Classes");

        tableRegistration.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tableRegistration);

        btnStudentEnroll.setText("Enroll");
        btnStudentEnroll.addActionListener(this::btnStudentEnrollActionPerformed);

        javax.swing.GroupLayout panelRegistrationLayout = new javax.swing.GroupLayout(panelRegistration);
        panelRegistration.setLayout(panelRegistrationLayout);
        panelRegistrationLayout.setHorizontalGroup(
            panelRegistrationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRegistrationLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelRegistrationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 843, Short.MAX_VALUE)
                    .addGroup(panelRegistrationLayout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStudentEnroll)))
                .addContainerGap())
        );
        panelRegistrationLayout.setVerticalGroup(
            panelRegistrationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRegistrationLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelRegistrationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel5)
                    .addComponent(btnStudentEnroll))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 408, Short.MAX_VALUE)
                .addGap(45, 45, 45))
        );

        tabStudent.addTab("Registrations", panelRegistration);

        tableStudentCard.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tableStudentCard);

        lblPeriodSC.setText("Period: ");

        lblTotalCredits.setText("Total Credits : -");

        lblSemesterGrade.setText("Semester Grade: -");

        jLabel4.setText("Student Card");

        btnCancelClass.setText("Cancel Class");
        btnCancelClass.addActionListener(this::btnCancelClassActionPerformed);

        javax.swing.GroupLayout panelStudentCardLayout = new javax.swing.GroupLayout(panelStudentCard);
        panelStudentCard.setLayout(panelStudentCardLayout);
        panelStudentCardLayout.setHorizontalGroup(
            panelStudentCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelStudentCardLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(panelStudentCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelStudentCardLayout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblPeriodSC)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(comboPeriod, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)
                        .addComponent(btnCancelClass))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 849, Short.MAX_VALUE)))
            .addGroup(panelStudentCardLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTotalCredits)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblSemesterGrade)
                .addContainerGap())
        );
        panelStudentCardLayout.setVerticalGroup(
            panelStudentCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelStudentCardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelStudentCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPeriodSC)
                    .addComponent(comboPeriod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(btnCancelClass))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 382, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelStudentCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalCredits)
                    .addComponent(lblSemesterGrade))
                .addContainerGap(49, Short.MAX_VALUE))
        );

        tabStudent.addTab("Student Card", panelStudentCard);

        tableTaskStudent.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane3.setViewportView(tableTaskStudent);

        jLabel6.setText("Select Class : ");

        comboClass.addActionListener(this::comboClassActionPerformed);

        btnSubmit.setText("Submit");
        btnSubmit.addActionListener(this::btnSubmitActionPerformed);

        jLabel7.setText("Task Title     : ");

        jLabel8.setText("Description :");

        textAreaTask.setEditable(false);
        textAreaTask.setColumns(20);
        textAreaTask.setRows(5);
        jScrollPane4.setViewportView(textAreaTask);

        jLabel9.setText("Deadline      : ");

        txtTaskTitle.setEditable(false);
        txtTaskTitle.addActionListener(this::txtTaskTitleActionPerformed);

        txtDeadline.setEditable(false);

        javax.swing.GroupLayout panelAssignmentLayout = new javax.swing.GroupLayout(panelAssignment);
        panelAssignment.setLayout(panelAssignmentLayout);
        panelAssignmentLayout.setHorizontalGroup(
            panelAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelAssignmentLayout.createSequentialGroup()
                .addGroup(panelAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(panelAssignmentLayout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnSubmit, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelAssignmentLayout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(panelAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 828, Short.MAX_VALUE)
                            .addGroup(panelAssignmentLayout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(comboClass, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(panelAssignmentLayout.createSequentialGroup()
                                .addGroup(panelAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(panelAssignmentLayout.createSequentialGroup()
                                        .addComponent(jLabel9)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtDeadline, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(panelAssignmentLayout.createSequentialGroup()
                                        .addComponent(jLabel7)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtTaskTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(panelAssignmentLayout.createSequentialGroup()
                                        .addComponent(jLabel8)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 738, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap())
        );
        panelAssignmentLayout.setVerticalGroup(
            panelAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAssignmentLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(comboClass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtTaskTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtDeadline, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9))
                .addGap(32, 32, 32)
                .addComponent(btnSubmit, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(73, Short.MAX_VALUE))
        );

        tabStudent.addTab("Assignments", panelAssignment);

        btnRefreshAll.setText("Refresh All");
        btnRefreshAll.addActionListener(this::btnRefreshAllActionPerformed);

        lblNumber.setText("Student Number : -");

        lblGPA.setText("GPA : -");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblGPA)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNumber)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(tabStudent)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblWelcome)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnRefreshAll)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnLogout))
                            .addComponent(jSeparator1, javax.swing.GroupLayout.Alignment.LEADING))
                        .addGap(24, 24, 24))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblWelcome)
                    .addComponent(btnLogout)
                    .addComponent(btnRefreshAll)
                    .addComponent(jLabel1))
                .addGap(12, 12, 12)
                .addComponent(lblNumber)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblGPA)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabStudent, javax.swing.GroupLayout.PREFERRED_SIZE, 492, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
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

    private void btnCancelClassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelClassActionPerformed
        // TODO add your handling code here:
        int selectedRow = tableStudentCard.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a class first.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to drop this class?",
                "Confirm Drop Class",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int modelRow = tableStudentCard.convertRowIndexToModel(selectedRow);

        int idEnrollment = (int) studentCardTableModel.getValueAt(modelRow, 0);

        try {
            boolean deleted = studentViewModel.dropClass(idEnrollment);

            if (deleted) {
                JOptionPane.showMessageDialog(
                        this,
                        "Class dropped successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadStudentCardTable(currentStudentId);
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "This class cannot be dropped because a grade has already been assigned.",
                        "Drop Class Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to drop class: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnCancelClassActionPerformed

    private void comboClassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboClassActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_comboClassActionPerformed

    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSubmitActionPerformed

    private void btnStudentEnrollActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentEnrollActionPerformed
        // TODO add your handling code here:
        int selectedRow = tableRegistration.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a class first.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to enroll in this class?",
                "Confirm Enrollment",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int modelRow = tableRegistration.convertRowIndexToModel(selectedRow);

        int idSchedule = (int) registrationTableModel.getValueAt(modelRow, 0);

        try {
            int result = studentViewModel.enrollStudent(
                    currentStudentId,
                    idSchedule
            );

            switch (result) {
                case EnrollmentDAO.ENROLL_SUCCESS:
                    JOptionPane.showMessageDialog(
                            this,
                            "Enrollment successful!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    // Muat ulang agar Seats Left langsung berkurang.
                    loadRegistrationTable();
                    break;

                case EnrollmentDAO.ENROLL_DUPLICATE:
                    JOptionPane.showMessageDialog(
                            this,
                            "You are already enrolled in this class.",
                            "Enrollment Failed",
                            JOptionPane.WARNING_MESSAGE
                    );
                    break;

                case EnrollmentDAO.ENROLL_FULL:
                    JOptionPane.showMessageDialog(
                            this,
                            "Sorry, this class is already full.",
                            "Enrollment Failed",
                            JOptionPane.WARNING_MESSAGE
                    );

                    loadRegistrationTable();
                    break;

                case EnrollmentDAO.ENROLL_CLOSED:
                    JOptionPane.showMessageDialog(
                            this,
                            "Registration for this class is closed.",
                            "Enrollment Failed",
                            JOptionPane.WARNING_MESSAGE
                    );

                    loadRegistrationTable();
                    break;

                case EnrollmentDAO.ENROLL_NOT_FOUND:
                    JOptionPane.showMessageDialog(
                            this,
                            "Schedule not found.",
                            "Enrollment Failed",
                            JOptionPane.WARNING_MESSAGE
                    );
                    break;
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enrollment failed: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
        
        
    }//GEN-LAST:event_btnStudentEnrollActionPerformed

    private void txtTaskTitleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTaskTitleActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTaskTitleActionPerformed

    private void btnRefreshAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshAllActionPerformed
        // TODO add your handling code here:
        refreshAll();
    }//GEN-LAST:event_btnRefreshAllActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new StudentView().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelClass;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnRefreshAll;
    private javax.swing.JButton btnStudentEnroll;
    private javax.swing.JButton btnSubmit;
    private javax.swing.JComboBox<String> comboClass;
    private javax.swing.JComboBox<String> comboPeriod;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblGPA;
    private javax.swing.JLabel lblNumber;
    private javax.swing.JLabel lblPeriodSC;
    private javax.swing.JLabel lblSemesterGrade;
    private javax.swing.JLabel lblTotalCredits;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JPanel panelAssignment;
    private javax.swing.JPanel panelRegistration;
    private javax.swing.JPanel panelStudentCard;
    private javax.swing.JTabbedPane tabStudent;
    private javax.swing.JTable tableRegistration;
    private javax.swing.JTable tableStudentCard;
    private javax.swing.JTable tableTaskStudent;
    private javax.swing.JTextArea textAreaTask;
    private javax.swing.JTextField txtDeadline;
    private javax.swing.JTextField txtTaskTitle;
    // End of variables declaration//GEN-END:variables
}

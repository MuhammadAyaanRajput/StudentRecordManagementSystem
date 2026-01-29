package com.sms.app;

import com.sms.manager.AttendanceManager;
import com.sms.manager.CourseManager;
import com.sms.manager.StudentManager;
import com.sms.model.Course;
import com.sms.model.Student;
import com.sms.util.UndoStack;
import com.sms.db.DatabaseManager;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainApp extends Application
{

    private BorderPane root = new BorderPane();
    private StudentManager studentManager;
    private CourseManager courseManager;
    private AttendanceManager attendanceManager;
    private UndoStack undoStack = new UndoStack();

    @Override
    public void start(Stage primaryStage) throws Exception {

        LoginPage login = new LoginPage(primaryStage);
        boolean success = login.show();
        if (!success) {
            System.out.println("Login failed or cancelled. Exiting.");
            return;
        }

        DatabaseManager.getInstance();
        studentManager = new StudentManager();
        courseManager = new CourseManager();
        attendanceManager = new AttendanceManager();

        MenuBar mb = buildMenuBar();
        root.setTop(mb);
        root.setCenter(buildWelcomePane());

        Scene scene = new Scene(root, 1000, 650, Color.BLACK);
        primaryStage.setTitle("Student Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }


    private MenuBar buildMenuBar() {
        MenuBar mb = new MenuBar();

        Menu mHome = new Menu("Home");
        MenuItem miHome = new MenuItem("Go to Home", createIcon("/images/home.png"));
        miHome.setOnAction(e -> root.setCenter(buildWelcomePane()));
        mHome.getItems().add(miHome);

        Menu mStudents = new Menu("Students");
        MenuItem miAddStudent = new MenuItem("Add Student", createIcon("/images/add.png"));
        MenuItem miListStudents = new MenuItem("List Students", createIcon("/images/list.png"));
        miAddStudent.setOnAction(e -> root.setCenter(buildAddStudentPane()));
        miListStudents.setOnAction(e -> root.setCenter(buildListStudentsPane()));
        mStudents.getItems().addAll(miAddStudent, miListStudents);

        Menu mCourses = new Menu("Courses");
        MenuItem miAddCourse = new MenuItem("Add Course", createIcon("/images/add.png"));
        MenuItem miListCourses = new MenuItem("List Courses", createIcon("/images/list.png"));
        MenuItem miGraph = new MenuItem("Course Graph (Topo)", createIcon("/images/graph.png"));
        MenuItem miAssignCourse = new MenuItem("Assign Course to Student", createIcon("/images/assign.png"));
        miAddCourse.setOnAction(e -> root.setCenter(buildAddCoursePane()));
        miListCourses.setOnAction(e -> root.setCenter(buildListCoursesPane()));
        miGraph.setOnAction(e -> root.setCenter(buildCourseGraphPane()));
        miAssignCourse.setOnAction(e -> root.setCenter(buildAssignCoursePane()));
        mCourses.getItems().addAll(miAddCourse, miListCourses, miGraph,miAssignCourse);

        Menu mAttendance = new Menu("Attendance");
        MenuItem miMark = new MenuItem("Mark Attendance", createIcon("/images/attendance.png"));
        MenuItem miView = new MenuItem("View Attendance", createIcon("/images/view.png"));
        miMark.setOnAction(e -> root.setCenter(buildAttendancePane()));
        miView.setOnAction(e -> root.setCenter(buildViewAttendancePane()));
        mAttendance.getItems().addAll(miMark, miView);

        Menu mReports = new Menu("Reports");
        MenuItem miGpa = new MenuItem("GPA Report", createIcon("/images/report.png"));
        miGpa.setOnAction(e -> root.setCenter(buildGpaReportPane()));
        mReports.getItems().addAll(miGpa);

        Menu mHelp = new Menu("Help");
        MenuItem miAbout = new MenuItem("About", createIcon("/images/about.png"));
        miAbout.setOnAction(e -> root.setCenter(buildAboutPane()));
        mHelp.getItems().addAll(miAbout);

        mb.getMenus().addAll(mHome, mStudents, mCourses, mAttendance, mReports, mHelp);
        return mb;
    }

    private Pane buildAssignCoursePane() {
        VBox v = new VBox(10);
        v.setPadding(new Insets(12));

        Label lblTitle = new Label("Assign Course to Student");
        lblTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // --- Step 1: Enter Student ID ---
        HBox studentBox = new HBox(8);
        TextField tfStudentId = new TextField();
        tfStudentId.setPromptText("Enter Student ID");
        Button btnLoad = new Button("Load Student");
        studentBox.getChildren().addAll(new Label("Student ID:"), tfStudentId, btnLoad);

        // --- Step 2: Dropdown of Courses to assign ---
        HBox courseBox = new HBox(8);
        ComboBox<Course> cbCourses = new ComboBox<>();
        cbCourses.setPromptText("Select Course");
        Button btnAssign = new Button("Assign Course");
        courseBox.getChildren().addAll(new Label("Course:"), cbCourses, btnAssign);

        Label lblAssignStatus = new Label();
        lblAssignStatus.setStyle("-fx-font-weight: bold;");

        // --- Step 3: Show Assigned Courses for a Student ---
        HBox viewBox = new HBox(8);
        ComboBox<Student> cbStudentView = new ComboBox<>();
        cbStudentView.setPromptText("Select Student");
        Button btnViewCourses = new Button("Show Assigned Courses");
        viewBox.getChildren().addAll(new Label("Student:"), cbStudentView, btnViewCourses);

        ListView<String> lvAssignedCourses = new ListView<>();
        lvAssignedCourses.setPrefHeight(150);

        // ===================== BUTTON ACTIONS =====================

        // Load student and populate assignable courses
        btnLoad.setOnAction(e -> {
            String sid = tfStudentId.getText().trim();
            if (sid.isEmpty()) {
                lblAssignStatus.setText("Enter Student ID");
                lblAssignStatus.setStyle("-fx-text-fill: red;");
                return;
            }
            try {
                Student student = studentManager.findByStudentId(sid);
                if (student == null) {
                    lblAssignStatus.setText("Student not found");
                    lblAssignStatus.setStyle("-fx-text-fill: red;");
                    return;
                }
                lblAssignStatus.setText("Student loaded: " + student.getName());
                lblAssignStatus.setStyle("-fx-text-fill: green;");

                // Populate assignable courses (all courses minus already assigned)
                List<Course> allCourses = courseManager.getAllCourses();
                List<Course> assigned = studentManager.getAssignedCourses(student); // <-- FIXED
                allCourses.removeAll(assigned);
                cbCourses.getItems().clear();
                cbCourses.getItems().addAll(allCourses);

                // Show already assigned courses
                lvAssignedCourses.getItems().clear();
                for (Course c : assigned) lvAssignedCourses.getItems().add(c.getCode() + " - " + c.getTitle());

            } catch (SQLException ex) {
                showError(ex);
            }
        });

        // Assign selected course
        btnAssign.setOnAction(e -> {
            String sid = tfStudentId.getText().trim();
            if (sid.isEmpty()) {
                lblAssignStatus.setText("Enter Student ID");
                lblAssignStatus.setStyle("-fx-text-fill: red;");
                return;
            }
            try {
                Student student = studentManager.findByStudentId(sid);
                if (student == null) {
                    lblAssignStatus.setText("Load a valid student first");
                    lblAssignStatus.setStyle("-fx-text-fill: red;");
                    return;
                }

                Course course = cbCourses.getValue();
                if (course == null) {
                    lblAssignStatus.setText("Select a course");
                    lblAssignStatus.setStyle("-fx-text-fill: red;");
                    return;
                }

                // Assign the course
                boolean assignedOk = studentManager.assignCourseToStudent(student, course.getCode());
                lblAssignStatus.setText(assignedOk ? "Course assigned!" : "Already assigned / Failed");
                lblAssignStatus.setStyle(assignedOk ? "-fx-text-fill: green;" : "-fx-text-fill: red;");

                // Refresh course dropdown & assigned ListView
                List<Course> allCourses = courseManager.getAllCourses();
                List<Course> assignedCourses = studentManager.getAssignedCourses(student); // <-- FIXED
                allCourses.removeAll(assignedCourses);
                cbCourses.getItems().clear();
                cbCourses.getItems().addAll(allCourses);

                lvAssignedCourses.getItems().clear();
                for (Course c : assignedCourses) lvAssignedCourses.getItems().add(c.getCode() + " - " + c.getTitle());

            } catch (SQLException ex) {
                showError(ex);
            }
        });

        // Populate student dropdown for viewing assigned courses
        try {
            cbStudentView.getItems().addAll(studentManager.getAllStudents());
        } catch (SQLException ex) {
            showError(ex);
        }

        btnViewCourses.setOnAction(e -> {
            Student student = cbStudentView.getValue();
            if (student == null) return;
            lvAssignedCourses.getItems().clear();
            try {
                List<Course> courses = studentManager.getAssignedCourses(student); // <-- FIXED
                for (Course c : courses) lvAssignedCourses.getItems().add(c.getCode() + " - " + c.getTitle());
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        v.getChildren().addAll(
                lblTitle,
                studentBox,
                courseBox,
                lblAssignStatus,
                new Separator(),
                new Label("View Assigned Courses"),
                viewBox,
                lvAssignedCourses
        );

        return v;
    }



    private ImageView createIcon(String path) {
        try {
            ImageView iv = new ImageView(new Image(getClass().getResourceAsStream(path)));
            iv.setFitWidth(16);
            iv.setFitHeight(16);
            return iv;
        } catch (Exception e) {
            return null;
        }
    }

    private void showError(Exception ex) {
        ex.printStackTrace();
        Alert a = new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK);
        a.showAndWait();
    }


    private Pane buildWelcomePane() {
        VBox v = new VBox(10);
        v.setPadding(new Insets(20));
        v.setStyle("-fx-alignment: center;");

        try {
            Image logo = new Image(getClass().getResourceAsStream("/images/logo.png"));
            ImageView iv = new ImageView(logo);
            iv.setFitWidth(100);
            iv.setPreserveRatio(true);
            v.getChildren().add(iv);
        } catch (Exception ignored) {
        }

        Label lbl1 = new Label("Welcome to Student Management System (DSA Edition)");
        lbl1.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label lbl2 = new Label("Use the menu to navigate — Students, Courses, Attendance, Reports.");
        lbl2.setStyle("-fx-font-size: 14px;");
        v.getChildren().addAll(lbl1, lbl2);

        return v;
    }

    // ==================== Students ====================
    private Pane buildAddStudentPane() {
        GridPane g = new GridPane();
        g.setPadding(new Insets(15));
        g.setHgap(10);
        g.setVgap(10);

        TextField tfId = new TextField();
        tfId.setPromptText("e.g. S2025001");
        TextField tfName = new TextField();
        DatePicker dpDob = new DatePicker();
        TextField tfGpa = new TextField();
        tfGpa.setPromptText("0.0 - 4.0");
        TextField tfMajor = new TextField();
        Button btnSave = new Button("Save Student", createIcon("/images/save.png"));
        Label lbl = new Label();

        g.addRow(0, new Label("Student ID:"), tfId);
        g.addRow(1, new Label("Name:"), tfName);
        g.addRow(2, new Label("DOB:"), dpDob);
        g.addRow(3, new Label("GPA:"), tfGpa);
        g.addRow(4, new Label("Major:"), tfMajor);
        g.add(btnSave, 1, 5);
        g.add(lbl, 1, 6);

        btnSave.setOnAction(e -> {
            String sid = tfId.getText().trim();
            String name = tfName.getText().trim();
            LocalDate dob = dpDob.getValue();
            double gpa = 0.0;
            try {
                gpa = Double.parseDouble(tfGpa.getText().trim());
            } catch (Exception ex) {
            }
            if (sid.isEmpty() || name.isEmpty()) {
                lbl.setText("Student ID and Name required");
                return;
            }
            if (gpa < 0.0 || gpa > 4.0) {
                lbl.setText("GPA out of range");
                return;
            }
            try {
                boolean ok = studentManager.addStudent(new Student(sid, name, dob, gpa, tfMajor.getText().trim()));
                if (ok) {
                    lbl.setText("Saved.");
                    tfId.clear();
                    tfName.clear();
                    dpDob.setValue(null);
                    tfGpa.clear();
                    tfMajor.clear();
                } else lbl.setText("Could not save student (duplicate?).");
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        return g;
    }

    private Pane buildListStudentsPane() {
        VBox v = new VBox(8);
        v.setPadding(new Insets(12));

        TableView<Student> table = new TableView<>();
        TableColumn<Student, String> c1 = new TableColumn<>("Student ID");
        c1.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        TableColumn<Student, String> c2 = new TableColumn<>("Name");
        c2.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Student, String> c3 = new TableColumn<>("GPA");
        c3.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", cell.getValue().getGpa())));
        TableColumn<Student, Void> c4 = new TableColumn<>("Action");
        c4.setCellFactory(col -> new TableCell<>() {
            private final Button btnDel = new Button("Delete", createIcon("/images/delete.png"));

            {
                btnDel.setOnAction(e -> {
                    Student s = getTableView().getItems().get(getIndex());
                    try {
                        studentManager.deleteStudent(s.getId());
                        table.getItems().remove(s);
                    } catch (SQLException ex) {
                        showError(ex);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnDel);
            }
        });
        table.getColumns().addAll(c1, c2, c3, c4);

        TextField tfSearch = new TextField();
        tfSearch.setPromptText("Search by Student ID");
        Button btnSearch = new Button("Search", createIcon("/images/search.png"));
        btnSearch.setOnAction(e -> {
            try {
                Student s = studentManager.findByStudentId(tfSearch.getText().trim());
                table.getItems().clear();
                if (s != null) table.getItems().add(s);
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        try {
            table.getItems().addAll(studentManager.getAllStudents());
        } catch (SQLException ex) {
            showError(ex);
        }
        HBox searchBox = new HBox(8, tfSearch, btnSearch);
        v.getChildren().addAll(new Label("Students"), searchBox, table);
        return v;
    }

    // ==================== Courses ====================
    private Pane buildAddCoursePane() {
        GridPane g = new GridPane();
        g.setPadding(new Insets(12));
        g.setHgap(8);
        g.setVgap(8);
        TextField tfCode = new TextField();
        TextField tfTitle = new TextField();
        TextField tfCredits = new TextField();
        Button btnSave = new Button("Save Course", createIcon("/images/save.png"));
        Label lbl = new Label();
        g.addRow(0, new Label("Code:"), tfCode);
        g.addRow(1, new Label("Title:"), tfTitle);
        g.addRow(2, new Label("Credits:"), tfCredits);
        g.add(btnSave, 1, 3);
        g.add(lbl, 1, 4);

        btnSave.setOnAction(e -> {
            try {
                int cr = Integer.parseInt(tfCredits.getText().trim());
                boolean ok = courseManager.addCourse(new Course(tfCode.getText().trim(), tfTitle.getText().trim(), cr));
                lbl.setText(ok ? "Saved" : "Failed (duplicate code/title)");
                if (ok) {
                    tfCode.clear();
                    tfTitle.clear();
                    tfCredits.clear();
                }
            } catch (Exception ex) {
                lbl.setText("Invalid credit or DB error");
            }
        });
        return g;
    }


    private Pane buildListCoursesPane() {
        VBox v = new VBox(8);
        v.setPadding(new Insets(12));

        TableView<Course> table = new TableView<>();
        TableColumn<Course, String> c1 = new TableColumn<>("Code");
        c1.setCellValueFactory(new PropertyValueFactory<>("code"));
        TableColumn<Course, String> c2 = new TableColumn<>("Title");
        c2.setCellValueFactory(new PropertyValueFactory<>("title"));
        TableColumn<Course, Integer> c3 = new TableColumn<>("Credits");
        c3.setCellValueFactory(new PropertyValueFactory<>("creditHours"));
        TableColumn<Course, Void> c4 = new TableColumn<>("Action");
        c4.setCellFactory(col -> new TableCell<>() {
            private final Button btnDel = new Button("Delete", createIcon("/images/delete.png"));

            {
                btnDel.setOnAction(e -> {
                    Course c = getTableView().getItems().get(getIndex());
                    try {
                        boolean ok = courseManager.deleteCourse(c.getCode());
                        if (ok) table.getItems().remove(c);
                        else showError(new Exception("Failed to delete course"));
                    } catch (SQLException ex) {
                        showError(ex);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnDel);
            }
        });
        table.getColumns().addAll(c1, c2, c3, c4);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getItems().addAll(courseManager.getAllCourses());
        v.getChildren().addAll(new Label("Courses"), table);
        return v;
    }

    // ==================== Course Graph ====================
    private Pane buildCourseGraphPane() {
        VBox v = new VBox(8);
        v.setPadding(new Insets(12));
        TextField tfCourse = new TextField();
        tfCourse.setPromptText("Course code");
        TextField tfPrereq = new TextField();
        tfPrereq.setPromptText("Prerequisite code");
        Button btnAdd = new Button("Add Prerequisite", createIcon("/images/add.png"));
        Label lbl = new Label();

        btnAdd.setOnAction(e -> {
            try {
                boolean ok = courseManager.addPrerequisite(tfCourse.getText().trim(), tfPrereq.getText().trim());
                lbl.setText(ok ? "Added" : "Failed");
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        TableView<CourseRow> table = new TableView<>();
        TableColumn<CourseRow, String> colCourse = new TableColumn<>("Course");
        colCourse.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().course));
        TableColumn<CourseRow, String> colPrereq = new TableColumn<>("Prerequisites");
        colPrereq.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().prerequisites));
        table.getColumns().addAll(colCourse, colPrereq);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(300);

        Button btnTopo = new Button("Show Topo / Graph", createIcon("/images/graph.png"));
        btnTopo.setOnAction(e -> {
            try {
                table.getItems().clear();
                List<Course> courses = courseManager.getAllCourses();
                for (Course c : courses) {
                    List<String> prereqs = courseManager.getPrerequisites(c.getCode());
                    StringBuilder sb = new StringBuilder();
                    for (String pCode : prereqs) {
                        Course pCourse = courses.stream().filter(x -> x.getCode().equals(pCode)).findFirst().orElse(null);
                        if (pCourse != null) {
                            if (sb.length() > 0) sb.append("\n");
                            sb.append(pCourse.getCode()).append(" - ").append(pCourse.getTitle());
                        }
                    }
                    table.getItems().add(new CourseRow(c.getCode() + " - " + c.getTitle(), sb.toString()));
                }
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        v.getChildren().addAll(new Label("Course Graph / Topological View"),
                new HBox(8, tfCourse, tfPrereq, btnAdd), btnTopo, table, lbl);
        return v;
    }

    // ==================== Attendance ====================
    private Pane buildAttendancePane() {
        GridPane g = new GridPane();
        g.setPadding(new Insets(12));
        g.setHgap(8);
        g.setVgap(8);
        TextField tfSid = new TextField();
        TextField tfCourse = new TextField();
        Button btnMark = new Button("Mark Attendance");
        Label lbl = new Label();
        g.addRow(0, new Label("Student ID"), tfSid);
        g.addRow(1, new Label("Course Code"), tfCourse);
        g.add(btnMark, 1, 2);
        g.add(lbl, 1, 3);

        btnMark.setOnAction(e -> {
            String sid = tfSid.getText().trim();
            String course = tfCourse.getText().trim();
            if (sid.isEmpty() || course.isEmpty()) {
                lbl.setText("Both Student ID and Course Code required!");
                return;
            }
            try {
                boolean ok = attendanceManager.markAttendance(sid, course);
                lbl.setText(ok ? "Attendance Marked!" : "Failed");
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        return g;
    }

    private Pane buildViewAttendancePane() {
        VBox v = new VBox(8);
        v.setPadding(new Insets(12));
        TextField tfCourse = new TextField();
        tfCourse.setPromptText("Course code");
        Button btnView = new Button("View Attendance", createIcon("/images/view.png"));

        TableView<Map<String, Object>> table = new TableView<>();
        TableColumn<Map<String, Object>, String> c1 = new TableColumn<>("Student ID");
        c1.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue().get("student_id")));
        TableColumn<Map<String, Object>, String> c2 = new TableColumn<>("Date");
        c2.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().get("date").toString()));
        TableColumn<Map<String, Object>, String> c3 = new TableColumn<>("Status");
        c3.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue().get("status")));
        table.getColumns().addAll(c1, c2, c3);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(300);

        btnView.setOnAction(e -> {
            try {
                table.getItems().clear();
                table.getItems().addAll(attendanceManager.getAttendanceByCourse(tfCourse.getText().trim()));
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        v.getChildren().addAll(new HBox(8, tfCourse, btnView), table);
        return v;
    }

    // ==================== GPA Report ====================
    private Pane buildGpaReportPane() {
        VBox rootV = new VBox(10);
        rootV.setPadding(new Insets(15));

        Label lblTitle = new Label("GPA Report (Past & Current Semesters)");
        lblTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        rootV.getChildren().add(lblTitle);

        TextField tfStudentId = new TextField();
        tfStudentId.setPromptText("Enter Student ID");
        Button btnLoad = new Button("Load GPA", createIcon("/images/search.png"));

        rootV.getChildren().add(new HBox(8, tfStudentId, btnLoad));

        VBox semestersBox = new VBox(10);
        rootV.getChildren().add(semestersBox);

        btnLoad.setOnAction(e -> {
            semestersBox.getChildren().clear();
            String sid = tfStudentId.getText().trim();
            if (sid.isEmpty()) {
                Alert a = new Alert(Alert.AlertType.WARNING, "Please enter Student ID", ButtonType.OK);
                a.showAndWait();
                return;
            }

            try {
                Student student = studentManager.findByStudentId(sid);
                if (student == null) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Student not found", ButtonType.OK);
                    a.showAndWait();
                    return;
                }

                // Predefined semesters and grades (no extra classes)
                Map<String, Map<Course, String>> semesterData = new LinkedHashMap<>();

                // Semester 1 - Fall 2025
                Map<Course, String> sem1 = new LinkedHashMap<>();
                sem1.put(new Course("CS101", "Intro to CS", 3), "A");
                sem1.put(new Course("MATH101", "Calculus I", 4), "B+");
                sem1.put(new Course("ENG101", "English I", 2), "A-");
                semesterData.put("Semester 1 - Fall 2025", sem1);

                // Semester 2 - Spring 2026
                Map<Course, String> sem2 = new LinkedHashMap<>();
                sem2.put(new Course("CS102", "Data Structures", 3), "A");
                sem2.put(new Course("MATH102", "Calculus II", 4), "B");
                sem2.put(new Course("PHY101", "Physics I", 3), "B-");
                semesterData.put("Semester 2 - Spring 2026", sem2);

                double totalPoints = 0;
                int totalCredits = 0;

                for (String semester : semesterData.keySet()) {
                    Label semLabel = new Label(semester);
                    semLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                    TableView<Course> table = new TableView<>();
                    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

                    TableColumn<Course, String> colCode = new TableColumn<>("Course Code");
                    colCode.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCode()));

                    TableColumn<Course, String> colTitle = new TableColumn<>("Title");
                    colTitle.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTitle()));

                    TableColumn<Course, Integer> colCredits = new TableColumn<>("Credits");
                    colCredits.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getCreditHours()).asObject());

                    TableColumn<Course, String> colGrade = new TableColumn<>("Grade");
                    colGrade.setCellValueFactory(data -> {
                        String grade = semesterData.get(semester).get(data.getValue());
                        return new javafx.beans.property.SimpleStringProperty(grade);
                    });

                    TableColumn<Course, Double> colPoints = new TableColumn<>("Grade Points");
                    colPoints.setCellValueFactory(data -> {
                        String grade = semesterData.get(semester).get(data.getValue());
                        return new javafx.beans.property.SimpleDoubleProperty(gradeToPoint(grade)).asObject();
                    });

                    table.getColumns().addAll(colCode, colTitle, colCredits, colGrade, colPoints);
                    table.getItems().addAll(semesterData.get(semester).keySet());

                    // Semester GPA calculation
                    double semPoints = 0;
                    int semCredits = 0;
                    for (Course c : semesterData.get(semester).keySet()) {
                        int cr = c.getCreditHours();
                        String g = semesterData.get(semester).get(c);
                        semPoints += gradeToPoint(g) * cr;
                        semCredits += cr;
                    }
                    double semGpa = semCredits > 0 ? semPoints / semCredits : 0;
                    totalPoints += semPoints;
                    totalCredits += semCredits;

                    Label semGpaLabel = new Label(String.format("Semester GPA: %.2f", semGpa));
                    semGpaLabel.setStyle("-fx-font-style: italic;");

                    semestersBox.getChildren().addAll(semLabel, table, semGpaLabel);
                }

                // Cumulative GPA
                double cumulativeGpa = totalCredits > 0 ? totalPoints / totalCredits : 0;
                Label cumLabel = new Label(String.format("Cumulative GPA: %.2f", cumulativeGpa));
                cumLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
                semestersBox.getChildren().add(cumLabel);

            } catch (SQLException ex) {
                showError(ex);
            }
        });

        return rootV;
    }

    private double gradeToPoint(String grade) {
        if (grade == null) return 0.0;
        switch (grade.toUpperCase()) {
            case "A+":
                return 4.0;
            case "A":
                return 4.0;
            case "A-":
                return 3.7;
            case "B+":
                return 3.3;
            case "B":
                return 3.0;
            case "B-":
                return 2.7;
            case "C+":
                return 2.3;
            case "C":
                return 2.0;
            case "C-":
                return 1.7;
            case "D+":
                return 1.3;
            case "D":
                return 1.0;
            case "D-":
                return 0.7;
            case "F":
                return 0.0;
            default:
                return 0.0;
        }
    }


    // ==================== About ====================
    private Pane buildAboutPane() {
        VBox v = new VBox(8); v.setPadding(new Insets(12));
        v.getChildren().addAll(new Label("Student Management System"), new Label("DSA-based Java + JavaFX + MySQL"));
        return v;
    }

    public static void main(String[] args) { launch(); }

    public static class CourseRow {
        String course; String prerequisites;
        public CourseRow(String course, String prerequisites) { this.course = course; this.prerequisites = prerequisites; }
    }
}

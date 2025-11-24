import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ==========================================
 * Project: V-Academia (Course Management System)
 * Subject: Programming in Java
 * Author: [Your Name]
 * ==========================================
 * * Concepts Applied:
 * 1. OOPs (Inheritance, Encapsulation, Polymorphism)
 * 2. Java Swing (GUI Design)
 * 3. Collection Framework (ArrayList, HashMap)
 * 4. Exception Handling
 * 5. File I/O (Data Persistence)
 * 6. Java Streams API
 */

// --- 1. Data Models (OOPs: Encapsulation & Inheritance) ---

abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String id;
    protected String username;
    protected String password; // In real app, hash this!

    public User(String id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public boolean validatePassword(String input) { return this.password.equals(input); }
    public abstract String getRole();
}

class Admin extends User {
    public Admin(String id, String username, String password) {
        super(id, username, password);
    }
    @Override
    public String getRole() { return "ADMIN"; }
}

class Student extends User {
    private String department;
    private double cgps;

    public Student(String id, String username, String password, String department, double cgps) {
        super(id, username, password);
        this.department = department;
        this.cgps = cgps;
    }
    @Override
    public String getRole() { return "STUDENT"; }
    
    public String getDepartment() { return department; }
    public double getCgps() { return cgps; }
}

class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    private String courseCode;
    private String courseName;
    private int credits;
    private String instructor;

    public Course(String courseCode, String courseName, int credits, String instructor) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.credits = credits;
        this.instructor = instructor;
    }

    // Getters
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public int getCredits() { return credits; }
    public String getInstructor() { return instructor; }
    
    @Override
    public String toString() { return courseCode + " - " + courseName; }
}

// --- 2. Data Management (File I/O & Collections) ---

class DataManager {
    private List<User> users = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private final String USER_FILE = "users.dat";
    private final String COURSE_FILE = "courses.dat";

    public DataManager() {
        loadData();
        // Seed default admin if empty
        if (users.isEmpty()) {
            users.add(new Admin("A001", "admin", "admin123"));
            saveUsers();
        }
    }

    // Module 1: User Management Methods
    public User authenticate(String username, String password) {
        return users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username) && u.validatePassword(password))
                .findFirst()
                .orElse(null);
    }

    public void addStudent(Student s) {
        users.add(s);
        saveUsers();
    }

    // Module 2: Course CRUD Operations
    public void addCourse(Course c) {
        courses.add(c);
        saveCourses();
    }

    public void deleteCourse(String code) {
        courses.removeIf(c -> c.getCourseCode().equals(code));
        saveCourses();
    }

    public List<Course> getAllCourses() { return courses; }
    public List<Student> getAllStudents() {
        return users.stream()
                .filter(u -> u instanceof Student)
                .map(u -> (Student) u)
                .collect(Collectors.toList());
    }

    // File Persistence (Exception Handling)
    @SuppressWarnings("unchecked")
    private void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USER_FILE))) {
            users = (List<User>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) { 
            System.out.println("No user data found, starting fresh."); 
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(COURSE_FILE))) {
            courses = (List<Course>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) { 
            System.out.println("No course data found, starting fresh."); 
        }
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void saveCourses() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(COURSE_FILE))) {
            oos.writeObject(courses);
        } catch (IOException e) { e.printStackTrace(); }
    }
}

// --- 3. GUI Components (Swing & Custom Graphics) ---

// Custom Panel for Analytics (Module 3: Visualization)
class AnalyticsPanel extends JPanel {
    private Map<String, Integer> data;

    public AnalyticsPanel(Map<String, Integer> data) {
        this.data = data;
        setPreferredSize(new Dimension(400, 200));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createTitledBorder("Course Credits Distribution"));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || data.isEmpty()) return;

        int x = 50;
        int barWidth = 40;
        int maxVal = data.values().stream().max(Integer::compare).orElse(1);
        int heightScale = 150 / maxVal;

        Graphics2D g2d = (Graphics2D) g;
        
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            int barHeight = entry.getValue() * heightScale;
            
            // Draw Bar
            g2d.setColor(new Color(100, 149, 237));
            g2d.fillRect(x, 180 - barHeight, barWidth, barHeight);
            
            // Draw Text
            g2d.setColor(Color.BLACK);
            g2d.drawString(entry.getKey(), x, 195);
            g2d.drawString(String.valueOf(entry.getValue()), x + 10, 175 - barHeight);
            
            x += 80;
        }
    }
}

public class CourseManagementSystem extends JFrame {
    private DataManager dataManager;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private User currentUser;

    // UI Components
    private JTextField userField;
    private JPasswordField passField;
    private JTable courseTable;
    private DefaultTableModel tableModel;

    public CourseManagementSystem() {
        dataManager = new DataManager();
        
        setTitle("V-Academia: Course Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        initLoginScreen();
        initDashboard();

        add(mainPanel);
    }

    private void initLoginScreen() {
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(45, 52, 54));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("V-ACADEMIA LOGIN");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        
        userField = new JTextField(15);
        passField = new JPasswordField(15);
        JButton loginBtn = new JButton("Login");
        
        loginBtn.setBackground(new Color(9, 132, 227));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);

        loginBtn.addActionListener(e -> handleLogin());

        // Layout
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        loginPanel.add(title, gbc);
        
        gbc.gridwidth = 1; gbc.gridy = 1;
        JLabel uLabel = new JLabel("Username:");
        uLabel.setForeground(Color.LIGHT_GRAY);
        loginPanel.add(uLabel, gbc);
        
        gbc.gridx = 1;
        loginPanel.add(userField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel pLabel = new JLabel("Password:");
        pLabel.setForeground(Color.LIGHT_GRAY);
        loginPanel.add(pLabel, gbc);
        
        gbc.gridx = 1;
        loginPanel.add(passField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        loginPanel.add(loginBtn, gbc);
        
        // Add Hint
        JLabel hint = new JLabel("(Default: admin / admin123)");
        hint.setForeground(Color.GRAY);
        gbc.gridy = 4;
        loginPanel.add(hint, gbc);

        mainPanel.add(loginPanel, "LOGIN");
    }

    private void initDashboard() {
        JPanel dashboard = new JPanel(new BorderLayout());
        
        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(223, 230, 233));
        header.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel brand = new JLabel("V-Academia Dashboard");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            currentUser = null;
            userField.setText("");
            passField.setText("");
            cardLayout.show(mainPanel, "LOGIN");
        });

        header.add(brand, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        // --- Tabs ---
        JTabbedPane tabs = new JTabbedPane();

        // Tab 1: Course Management
        JPanel coursePanel = createCoursePanel();
        tabs.addTab("Manage Courses", coursePanel);

        // Tab 2: Analytics
        JPanel analyticsTab = new JPanel(new BorderLayout());
        JButton refreshBtn = new JButton("Refresh Charts");
        JPanel chartContainer = new JPanel(new FlowLayout());
        
        refreshBtn.addActionListener(e -> {
            chartContainer.removeAll();
            // Data logic for chart: Count courses by Credits
            Map<String, Integer> data = new HashMap<>();
            for(Course c : dataManager.getAllCourses()) {
                String key = c.getCredits() + " Credits";
                data.put(key, data.getOrDefault(key, 0) + 1);
            }
            chartContainer.add(new AnalyticsPanel(data));
            chartContainer.revalidate();
            chartContainer.repaint();
        });
        
        analyticsTab.add(refreshBtn, BorderLayout.NORTH);
        analyticsTab.add(chartContainer, BorderLayout.CENTER);
        tabs.addTab("Analytics", analyticsTab);

        dashboard.add(header, BorderLayout.NORTH);
        dashboard.add(tabs, BorderLayout.CENTER);

        mainPanel.add(dashboard, "DASHBOARD");
    }

    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Form
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JTextField codeField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField creditField = new JTextField();
        JTextField instrField = new JTextField();
        
        formPanel.add(new JLabel("Course Code:")); formPanel.add(codeField);
        formPanel.add(new JLabel("Course Name:")); formPanel.add(nameField);
        formPanel.add(new JLabel("Credits:")); formPanel.add(creditField);
        formPanel.add(new JLabel("Instructor:")); formPanel.add(instrField);

        JButton addBtn = new JButton("Add Course");
        addBtn.addActionListener(e -> {
            try {
                String code = codeField.getText();
                String name = nameField.getText();
                int credits = Integer.parseInt(creditField.getText());
                String instr = instrField.getText();
                
                if(code.isEmpty() || name.isEmpty()) throw new IllegalArgumentException("Fields empty");

                dataManager.addCourse(new Course(code, name, credits, instr));
                refreshTable();
                JOptionPane.showMessageDialog(this, "Course Added Successfully!");
                
                // Clear fields
                codeField.setText(""); nameField.setText(""); creditField.setText(""); instrField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Credits must be a number", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Table
        String[] columns = {"Code", "Name", "Credits", "Instructor"};
        tableModel = new DefaultTableModel(columns, 0);
        courseTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(courseTable);

        // Delete Button
        JButton delBtn = new JButton("Delete Selected");
        delBtn.addActionListener(e -> {
            int row = courseTable.getSelectedRow();
            if (row != -1) {
                String code = (String) tableModel.getValueAt(row, 0);
                dataManager.deleteCourse(code);
                refreshTable();
            }
        });

        JPanel southPanel = new JPanel();
        southPanel.add(addBtn);
        southPanel.add(delBtn);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(southPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Course c : dataManager.getAllCourses()) {
            tableModel.addRow(new Object[]{c.getCourseCode(), c.getCourseName(), c.getCredits(), c.getInstructor()});
        }
    }

    private void handleLogin() {
        String u = userField.getText();
        String p = new String(passField.getPassword());
        
        User user = dataManager.authenticate(u, p);
        if (user != null) {
            currentUser = user;
            refreshTable();
            cardLayout.show(mainPanel, "DASHBOARD");
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Credentials", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Run on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new CourseManagementSystem().setVisible(true);
        });
    }
}
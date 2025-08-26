package gui;

import model.Employee;
import model.EmployeeManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;

/**
 * MainGUI provides the main graphical user interface for the Employee Management System
 * Implements comprehensive CRUD operations with intuitive user interaction
 * 
 * @author Saad
 * @version 1.0
 */
public class MainGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    
    // Core components
    private final EmployeeManager employeeManager;
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> tableSorter;
    
    // UI Components
    private JTextField searchField;
    private JComboBox<String> searchCriteriaCombo;
    private JComboBox<String> searchAlgorithmCombo;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    
    // Menu items
    private JMenuBar menuBar;
    private JMenu fileMenu, editMenu, viewMenu, toolsMenu, helpMenu;
    
    // Table columns
    private static final String[] COLUMN_NAMES = {
        "Employee ID", "First Name", "Last Name", "Department", "Position", 
        "Salary", "Performance", "Status"
    };
    
    /**
     * Constructor
     */
    public MainGUI() {
        this.employeeManager = new EmployeeManager();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadEmployeeData();
        setVisible(true);
    }
    
    /**
     * Constructor with existing EmployeeManager
     */
    public MainGUI(EmployeeManager employeeManager) {
        this.employeeManager = employeeManager;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadEmployeeData();
        setVisible(true);
    }
    
    /**
     * Initialize all GUI components
     */
    private void initializeComponents() {
        // Main window setup
        setTitle("Employee Management System - GUI Interface");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setIconImage(createApplicationIcon());
        
        // Create menu bar
        createMenuBar();
        
        // Create table model and table
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        employeeTable = new JTable(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.setRowHeight(25);
        employeeTable.getTableHeader().setReorderingAllowed(false);
        
        // Setup table sorter
        tableSorter = new TableRowSorter<>(tableModel);
        employeeTable.setRowSorter(tableSorter);
        
        // Customize table appearance
        employeeTable.setGridColor(Color.LIGHT_GRAY);
        employeeTable.setShowGrid(true);
        employeeTable.setSelectionBackground(new Color(184, 207, 229));
        
        // Search components
        searchField = new JTextField(20);
        searchCriteriaCombo = new JComboBox<>(new String[]{
            "All Fields", "Employee ID", "First Name", "Last Name", 
            "Department", "Position", "Email"
        });
        searchAlgorithmCombo = new JComboBox<>(new String[]{
            "Linear Search", "Hash Search", "Fuzzy Search", "Parallel Search"
        });
        
        // Status components
        statusLabel = new JLabel("Ready");
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
    }
    
    /**
     * Create application icon
     */
    private Image createApplicationIcon() {
        // Create a simple icon programmatically
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw a simple employee icon
        g2d.setColor(new Color(70, 130, 180));
        g2d.fillOval(8, 4, 16, 16);
        g2d.fillRoundRect(4, 18, 24, 12, 8, 8);
        
        g2d.dispose();
        return icon;
    }
    
    /**
     * Create menu bar
     */
    private void createMenuBar() {
        menuBar = new JMenuBar();
        
        // File Menu
        fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');
        
        JMenuItem newItem = new JMenuItem("New Employee");
        newItem.setMnemonic('N');
        newItem.setAccelerator(KeyStroke.getKeyStroke("ctrl N"));
        fileMenu.add(newItem);
        
        fileMenu.addSeparator();
        
        JMenuItem importItem = new JMenuItem("Import from CSV");
        JMenuItem exportItem = new JMenuItem("Export to CSV");
        JMenuItem reportItem = new JMenuItem("Generate Report");
        fileMenu.add(importItem);
        fileMenu.add(exportItem);
        fileMenu.add(reportItem);
        
        fileMenu.addSeparator();
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setMnemonic('x');
        exitItem.setAccelerator(KeyStroke.getKeyStroke("ctrl Q"));
        fileMenu.add(exitItem);
        
        // Edit Menu
        editMenu = new JMenu("Edit");
        editMenu.setMnemonic('E');
        
        JMenuItem editItem = new JMenuItem("Edit Employee");
        editItem.setMnemonic('E');
        editItem.setAccelerator(KeyStroke.getKeyStroke("ctrl E"));
        
        JMenuItem deleteItem = new JMenuItem("Delete Employee");
        deleteItem.setMnemonic('D');
        deleteItem.setAccelerator(KeyStroke.getKeyStroke("DELETE"));
        
        editMenu.add(editItem);
        editMenu.add(deleteItem);
        
        // View Menu
        viewMenu = new JMenu("View");
        viewMenu.setMnemonic('V');
        
        JMenuItem refreshItem = new JMenuItem("Refresh");
        refreshItem.setMnemonic('R');
        refreshItem.setAccelerator(KeyStroke.getKeyStroke("F5"));
        
        JMenuItem statsItem = new JMenuItem("Statistics");
        JMenuItem detailsItem = new JMenuItem("Employee Details");
        
        viewMenu.add(refreshItem);
        viewMenu.addSeparator();
        viewMenu.add(statsItem);
        viewMenu.add(detailsItem);
        
        // Tools Menu
        toolsMenu = new JMenu("Tools");
        toolsMenu.setMnemonic('T');
        
        JMenuItem sortItem = new JMenuItem("Advanced Sort");
        JMenuItem searchItem = new JMenuItem("Advanced Search");
        JMenuItem performanceItem = new JMenuItem("Performance Testing");
        
        toolsMenu.add(sortItem);
        toolsMenu.add(searchItem);
        toolsMenu.addSeparator();
        toolsMenu.add(performanceItem);
        
        // Help Menu
        helpMenu = new JMenu("Help");
        helpMenu.setMnemonic('H');
        
        JMenuItem aboutItem = new JMenuItem("About");
        JMenuItem helpItem = new JMenuItem("Help");
        
        helpMenu.add(helpItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);
        
        // Add menus to menu bar
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);
        menuBar.add(toolsMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    /**
     * Setup the layout of components
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Top panel - Search and filters
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Search & Filter"));
        
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(new JLabel("In:"));
        topPanel.add(searchCriteriaCombo);
        topPanel.add(new JLabel("Using:"));
        topPanel.add(searchAlgorithmCombo);
        
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        topPanel.add(searchButton);
        topPanel.add(clearButton);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Center panel - Employee table
        JScrollPane tableScrollPane = new JScrollPane(employeeTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Employees"));
        add(tableScrollPane, BorderLayout.CENTER);
        
        // Right panel - Action buttons
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Actions"));
        rightPanel.setPreferredSize(new Dimension(200, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JButton addButton = new JButton("Add Employee");
        JButton editButton = new JButton("Edit Employee");
        JButton deleteButton = new JButton("Delete Employee");
        JButton viewButton = new JButton("View Details");
        JButton refreshButton = new JButton("Refresh");
        JButton sortButton = new JButton("Sort");
        JButton statsButton = new JButton("Statistics");
        JButton exportButton = new JButton("Export");
        
        gbc.gridy = 0; rightPanel.add(addButton, gbc);
        gbc.gridy = 1; rightPanel.add(editButton, gbc);
        gbc.gridy = 2; rightPanel.add(deleteButton, gbc);
        gbc.gridy = 3; rightPanel.add(viewButton, gbc);
        gbc.gridy = 4; rightPanel.add(refreshButton, gbc);
        gbc.gridy = 5; rightPanel.add(sortButton, gbc);
        gbc.gridy = 6; rightPanel.add(statsButton, gbc);
        gbc.gridy = 7; rightPanel.add(exportButton, gbc);
        
        add(rightPanel, BorderLayout.EAST);
        
        // Bottom panel - Status bar
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEtchedBorder());
        
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        bottomPanel.add(progressBar, BorderLayout.CENTER);
        
        JLabel countLabel = new JLabel();
        updateEmployeeCountLabel(countLabel);
        bottomPanel.add(countLabel, BorderLayout.EAST);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Setup event handlers for all components
     */
    private void setupEventHandlers() {
        // Search functionality
        JButton searchButton = findButtonInPanel("Search");
        JButton clearButton = findButtonInPanel("Clear");
        
        if (searchButton != null) {
            searchButton.addActionListener(e -> performSearch());
        }
        
        if (clearButton != null) {
            clearButton.addActionListener(e -> clearSearch());
        }
        
        // Search on Enter key
        searchField.addActionListener(e -> performSearch());
        
        // Action buttons
        setupActionButtons();
        
        // Menu items
        setupMenuActions();
        
        // Table selection listener
        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonStates();
            }
        });
        
        // Window closing event
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                exitApplication();
            }
        });
    }
    
    /**
     * Setup action button handlers
     */
    private void setupActionButtons() {
        // Find buttons and add action listeners
        Component[] components = getAllComponents(this);
        
        for (Component comp : components) {
            if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                String text = button.getText();
                
                switch (text) {
                    case "Add Employee":
                        button.addActionListener(e -> showAddEmployeeDialog());
                        break;
                    case "Edit Employee":
                        button.addActionListener(e -> showEditEmployeeDialog());
                        break;
                    case "Delete Employee":
                        button.addActionListener(e -> deleteSelectedEmployee());
                        break;
                    case "View Details":
                        button.addActionListener(e -> showEmployeeDetails());
                        break;
                    case "Refresh":
                        button.addActionListener(e -> refreshTable());
                        break;
                    case "Sort":
                        button.addActionListener(e -> showSortDialog());
                        break;
                    case "Statistics":
                        button.addActionListener(e -> showStatisticsDialog());
                        break;
                    case "Export":
                        button.addActionListener(e -> showExportDialog());
                        break;
                }
            }
        }
    }
    
    /**
     * Setup menu action handlers
     */
    private void setupMenuActions() {
        // File menu actions
        for (int i = 0; i < fileMenu.getItemCount(); i++) {
            JMenuItem item = fileMenu.getItem(i);
            if (item != null) {
                switch (item.getText()) {
                    case "New Employee":
                        item.addActionListener(e -> showAddEmployeeDialog());
                        break;
                    case "Import from CSV":
                        item.addActionListener(e -> importFromCSV());
                        break;
                    case "Export to CSV":
                        item.addActionListener(e -> exportToCSV());
                        break;
                    case "Generate Report":
                        item.addActionListener(e -> generateReport());
                        break;
                    case "Exit":
                        item.addActionListener(e -> exitApplication());
                        break;
                }
            }
        }
        
        // Edit menu actions
        for (int i = 0; i < editMenu.getItemCount(); i++) {
            JMenuItem item = editMenu.getItem(i);
            if (item != null) {
                switch (item.getText()) {
                    case "Edit Employee":
                        item.addActionListener(e -> showEditEmployeeDialog());
                        break;
                    case "Delete Employee":
                        item.addActionListener(e -> deleteSelectedEmployee());
                        break;
                }
            }
        }
        
        // View menu actions
        for (int i = 0; i < viewMenu.getItemCount(); i++) {
            JMenuItem item = viewMenu.getItem(i);
            if (item != null) {
                switch (item.getText()) {
                    case "Refresh":
                        item.addActionListener(e -> refreshTable());
                        break;
                    case "Statistics":
                        item.addActionListener(e -> showStatisticsDialog());
                        break;
                    case "Employee Details":
                        item.addActionListener(e -> showEmployeeDetails());
                        break;
                }
            }
        }
        
        // Tools menu actions
        for (int i = 0; i < toolsMenu.getItemCount(); i++) {
            JMenuItem item = toolsMenu.getItem(i);
            if (item != null) {
                switch (item.getText()) {
                    case "Advanced Sort":
                        item.addActionListener(e -> showSortDialog());
                        break;
                    case "Advanced Search":
                        item.addActionListener(e -> showAdvancedSearchDialog());
                        break;
                    case "Performance Testing":
                        item.addActionListener(e -> showPerformanceTestDialog());
                        break;
                }
            }
        }
        
        // Help menu actions
        for (int i = 0; i < helpMenu.getItemCount(); i++) {
            JMenuItem item = helpMenu.getItem(i);
            if (item != null) {
                switch (item.getText()) {
                    case "Help":
                        item.addActionListener(e -> showHelpDialog());
                        break;
                    case "About":
                        item.addActionListener(e -> showAboutDialog());
                        break;
                }
            }
        }
    }
    
    // Additional GUI methods will be implemented in separate files due to length...
    
    /**
     * Load employee data into the table
     */
    private void loadEmployeeData() {
        SwingUtilities.invokeLater(() -> {
            updateStatus("Loading employee data...");
            
            // Clear existing data
            tableModel.setRowCount(0);
            
            // Load employees
            List<Employee> employees = employeeManager.getAllEmployees();
            
            for (Employee emp : employees) {
                Object[] rowData = {
                    emp.getEmployeeId(),
                    emp.getFirstName(),
                    emp.getLastName(),
                    emp.getDepartment(),
                    emp.getPosition(),
                    String.format("$%.2f", emp.getCurrentMonthlySalary()),
                    String.format("%.1f", emp.getCurrentMonthPerformance()),
                    emp.isActive() ? "Active" : "Inactive"
                };
                tableModel.addRow(rowData);
            }
            
            updateStatus("Loaded " + employees.size() + " employees");
            updateEmployeeCountLabel(null);
        });
    }
    
    /**
     * Update status message
     */
    private void updateStatus(String message) {
        statusLabel.setText(message);
    }
    
    /**
     * Update employee count label
     */
    private void updateEmployeeCountLabel(JLabel countLabel) {
        if (countLabel == null) {
            // Find the count label in the bottom panel
            Component[] components = getAllComponents(this);
            for (Component comp : components) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    if (label.getText().contains("Employees")) {
                        countLabel = label;
                        break;
                    }
                }
            }
        }
        
        if (countLabel != null) {
            int total = employeeManager.getEmployeeCount();
            long active = employeeManager.getActiveEmployees().size();
            countLabel.setText(String.format("Total: %d | Active: %d | Inactive: %d", 
                total, active, total - active));
        }
    }
    
    /**
     * Update button states based on selection
     */
    private void updateButtonStates() {
        boolean hasSelection = employeeTable.getSelectedRow() != -1;
        
        // Enable/disable buttons based on selection
        Component[] components = getAllComponents(this);
        for (Component comp : components) {
            if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                String text = button.getText();
                
                if (text.equals("Edit Employee") || text.equals("Delete Employee") || 
                    text.equals("View Details")) {
                    button.setEnabled(hasSelection);
                }
            }
        }
        
        // Update menu items as well
        for (int i = 0; i < editMenu.getItemCount(); i++) {
            JMenuItem item = editMenu.getItem(i);
            if (item != null && (item.getText().equals("Edit Employee") || 
                item.getText().equals("Delete Employee"))) {
                item.setEnabled(hasSelection);
            }
        }
    }
    
    /**
     * Utility method to find all components recursively
     */
    private Component[] getAllComponents(Container container) {
        Component[] components = container.getComponents();
        java.util.List<Component> allComponents = new java.util.ArrayList<>();
        
        for (Component comp : components) {
            allComponents.add(comp);
            if (comp instanceof Container) {
                Component[] subComponents = getAllComponents((Container) comp);
                allComponents.addAll(java.util.Arrays.asList(subComponents));
            }
        }
        
        return allComponents.toArray(new Component[0]);
    }
    
    /**
     * Find button by text in panel
     */
    private JButton findButtonInPanel(String text) {
        Component[] components = getAllComponents(this);
        for (Component comp : components) {
            if (comp instanceof JButton && ((JButton) comp).getText().equals(text)) {
                return (JButton) comp;
            }
        }
        return null;
    }
    
    // Implementation of all GUI button functionality
    
    /**
     * Show Add Employee Dialog
     */
    private void showAddEmployeeDialog() {
        JDialog dialog = new JDialog(this, "Add New Employee", true);
        dialog.setLayout(new BorderLayout());
        
        // Create form panel
        JPanel formPanel = new JPanel(new GridLayout(11, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Form fields
        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField departmentField = new JTextField();
        JTextField positionField = new JTextField();
        JTextField salaryField = new JTextField();
        JTextField performanceField = new JTextField();
        JCheckBox activeCheckBox = new JCheckBox();
        
        // Add components
        formPanel.add(new JLabel("First Name:"));
        formPanel.add(firstNameField);
        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(lastNameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Department:"));
        formPanel.add(departmentField);
        formPanel.add(new JLabel("Position:"));
        formPanel.add(positionField);
        formPanel.add(new JLabel("Base Salary:"));
        formPanel.add(salaryField);
        formPanel.add(new JLabel("Performance (1.0-5.0):"));
        formPanel.add(performanceField);
        formPanel.add(new JLabel("Active:"));
        formPanel.add(activeCheckBox);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            try {
                // Validate and create employee
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String address = addressField.getText().trim();
                String department = departmentField.getText().trim();
                String position = positionField.getText().trim();
                double salary = Double.parseDouble(salaryField.getText().trim());
                double performance = Double.parseDouble(performanceField.getText().trim());
                boolean active = activeCheckBox.isSelected();
                
                // Validation
                if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill in all required fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (salary <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Salary must be positive.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (performance < 1.0 || performance > 5.0) {
                    JOptionPane.showMessageDialog(dialog, "Performance must be between 1.0 and 5.0.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Create and add employee
                String newEmployeeId = employeeManager.generateNextEmployeeId();
                Employee newEmployee = new Employee(
                    newEmployeeId, firstName, lastName, email, phone, address,
                    java.time.LocalDate.now().minusYears(25), // Default birth date
                    department, position, salary
                );
                
                // Set additional properties
                newEmployee.setHireDate(java.time.LocalDate.now());
                newEmployee.setCurrentMonthPerformance(performance);
                newEmployee.setActive(active);
                
                if (employeeManager.addEmployee(newEmployee)) {
                    JOptionPane.showMessageDialog(dialog, "Employee added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshTable();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add employee.", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers for salary and performance.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(400, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    /**
     * Show Edit Employee Dialog
     */
    private void showEditEmployeeDialog() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String employeeId = (String) tableModel.getValueAt(selectedRow, 0);
        Employee employee = employeeManager.findEmployeeById(employeeId);
        
        if (employee == null) {
            JOptionPane.showMessageDialog(this, "Employee not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog(this, "Edit Employee", true);
        dialog.setLayout(new BorderLayout());
        
        // Create form panel (similar to add dialog but pre-filled)
        JPanel formPanel = new JPanel(new GridLayout(11, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Form fields pre-filled with existing data
        JTextField firstNameField = new JTextField(employee.getFirstName());
        JTextField lastNameField = new JTextField(employee.getLastName());
        JTextField emailField = new JTextField(employee.getEmail());
        JTextField phoneField = new JTextField(employee.getPhoneNumber());
        JTextField addressField = new JTextField(employee.getAddress());
        JTextField departmentField = new JTextField(employee.getDepartment());
        JTextField positionField = new JTextField(employee.getPosition());
        JTextField salaryField = new JTextField(String.valueOf(employee.getBaseSalary()));
        JTextField performanceField = new JTextField(String.valueOf(employee.getCurrentMonthPerformance()));
        JCheckBox activeCheckBox = new JCheckBox();
        activeCheckBox.setSelected(employee.isActive());
        
        // Add components
        formPanel.add(new JLabel("First Name:"));
        formPanel.add(firstNameField);
        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(lastNameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Department:"));
        formPanel.add(departmentField);
        formPanel.add(new JLabel("Position:"));
        formPanel.add(positionField);
        formPanel.add(new JLabel("Base Salary:"));
        formPanel.add(salaryField);
        formPanel.add(new JLabel("Performance (1.0-5.0):"));
        formPanel.add(performanceField);
        formPanel.add(new JLabel("Active:"));
        formPanel.add(activeCheckBox);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Save Changes");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            try {
                // Update employee with new values
                employee.setFirstName(firstNameField.getText().trim());
                employee.setLastName(lastNameField.getText().trim());
                employee.setEmail(emailField.getText().trim());
                employee.setPhoneNumber(phoneField.getText().trim());
                employee.setAddress(addressField.getText().trim());
                employee.setDepartment(departmentField.getText().trim());
                employee.setPosition(positionField.getText().trim());
                employee.setBaseSalary(Double.parseDouble(salaryField.getText().trim()));
                employee.setCurrentMonthPerformance(Double.parseDouble(performanceField.getText().trim()));
                employee.setActive(activeCheckBox.isSelected());
                
                if (employeeManager.updateEmployee(employee)) {
                    JOptionPane.showMessageDialog(dialog, "Employee updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshTable();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update employee.", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers for salary and performance.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(400, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    /**
     * Delete Selected Employee
     */
    private void deleteSelectedEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String employeeId = (String) tableModel.getValueAt(selectedRow, 0);
        String employeeName = tableModel.getValueAt(selectedRow, 1) + " " + tableModel.getValueAt(selectedRow, 2);
        
        int result = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete employee " + employeeName + " (" + employeeId + ")?",
            "Confirm Deletion", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            if (employeeManager.deleteEmployee(employeeId)) {
                JOptionPane.showMessageDialog(this, "Employee deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete employee.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Show Employee Details
     */
    private void showEmployeeDetails() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to view details.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String employeeId = (String) tableModel.getValueAt(selectedRow, 0);
        Employee employee = employeeManager.findEmployeeById(employeeId);
        
        if (employee == null) {
            JOptionPane.showMessageDialog(this, "Employee not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Create details dialog
        JDialog dialog = new JDialog(this, "Employee Details", true);
        dialog.setLayout(new BorderLayout());
        
        // Create details panel
        JPanel detailsPanel = new JPanel(new GridLayout(12, 2, 5, 5));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Add details
        detailsPanel.add(new JLabel("Employee ID:"));
        detailsPanel.add(new JLabel(employee.getEmployeeId()));
        detailsPanel.add(new JLabel("Name:"));
        detailsPanel.add(new JLabel(employee.getFirstName() + " " + employee.getLastName()));
        detailsPanel.add(new JLabel("Email:"));
        detailsPanel.add(new JLabel(employee.getEmail()));
        detailsPanel.add(new JLabel("Phone:"));
        detailsPanel.add(new JLabel(employee.getPhoneNumber()));
        detailsPanel.add(new JLabel("Address:"));
        detailsPanel.add(new JLabel(employee.getAddress()));
        detailsPanel.add(new JLabel("Department:"));
        detailsPanel.add(new JLabel(employee.getDepartment()));
        detailsPanel.add(new JLabel("Position:"));
        detailsPanel.add(new JLabel(employee.getPosition()));
        detailsPanel.add(new JLabel("Hire Date:"));
        detailsPanel.add(new JLabel(employee.getHireDate().toString()));
        detailsPanel.add(new JLabel("Base Salary:"));
        detailsPanel.add(new JLabel(String.format("$%.2f", employee.getBaseSalary())));
        detailsPanel.add(new JLabel("Current Salary:"));
        detailsPanel.add(new JLabel(String.format("$%.2f", employee.getCurrentMonthlySalary())));
        detailsPanel.add(new JLabel("Performance:"));
        detailsPanel.add(new JLabel(String.format("%.1f/5.0 (%s)", employee.getCurrentMonthPerformance(), employee.getPerformanceRating())));
        detailsPanel.add(new JLabel("Status:"));
        detailsPanel.add(new JLabel(employee.isActive() ? "Active" : "Inactive"));
        
        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);
        
        dialog.add(detailsPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    /**
     * Refresh Table Data
     */
    private void refreshTable() { 
        loadEmployeeData(); 
        updateStatus("Employee data refreshed");
    }
    
    /**
     * Show Sort Dialog
     */
    private void showSortDialog() {
        String[] criteria = {"Employee ID", "First Name", "Last Name", "Department", "Position", "Salary", "Performance"};
        String[] algorithms = {"QuickSort", "MergeSort", "HeapSort", "BubbleSort", "TimSort"};
        
        JDialog dialog = new JDialog(this, "Sort Employees", true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JComboBox<String> criteriaCombo = new JComboBox<>(criteria);
        JComboBox<String> algorithmCombo = new JComboBox<>(algorithms);
        JCheckBox ascendingCheck = new JCheckBox("Ascending", true);
        
        formPanel.add(new JLabel("Sort by:"));
        formPanel.add(criteriaCombo);
        formPanel.add(new JLabel("Algorithm:"));
        formPanel.add(algorithmCombo);
        formPanel.add(new JLabel("Order:"));
        formPanel.add(ascendingCheck);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton sortButton = new JButton("Sort");
        JButton cancelButton = new JButton("Cancel");
        
        sortButton.addActionListener(e -> {
            try {
                String selectedCriteria = (String) criteriaCombo.getSelectedItem();
                String selectedAlgorithm = (String) algorithmCombo.getSelectedItem();
                boolean ascending = ascendingCheck.isSelected();
                
                // Convert GUI criteria to SortCriteria enum
                utils.SortingAlgorithms.SortCriteria sortCriteria;
                switch (selectedCriteria) {
                    case "Employee ID": sortCriteria = utils.SortingAlgorithms.SortCriteria.EMPLOYEE_ID; break;
                    case "First Name": sortCriteria = utils.SortingAlgorithms.SortCriteria.FIRST_NAME; break;
                    case "Last Name": sortCriteria = utils.SortingAlgorithms.SortCriteria.LAST_NAME; break;
                    case "Department": sortCriteria = utils.SortingAlgorithms.SortCriteria.DEPARTMENT; break;
                    case "Position": sortCriteria = utils.SortingAlgorithms.SortCriteria.POSITION; break;
                    case "Salary": sortCriteria = utils.SortingAlgorithms.SortCriteria.SALARY; break;
                    case "Performance": sortCriteria = utils.SortingAlgorithms.SortCriteria.PERFORMANCE; break;
                    default: sortCriteria = utils.SortingAlgorithms.SortCriteria.EMPLOYEE_ID;
                }
                
                employeeManager.sortEmployees(sortCriteria, ascending, selectedAlgorithm.toLowerCase());
                refreshTable();
                updateStatus("Employees sorted by " + selectedCriteria + " using " + selectedAlgorithm);
                dialog.dispose();
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error sorting: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(sortButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    /**
     * Show Statistics Dialog
     */
    private void showStatisticsDialog() {
        java.util.Map<String, Object> stats = employeeManager.getStatistics();
        
        JDialog dialog = new JDialog(this, "Employee Statistics", true);
        dialog.setLayout(new BorderLayout());
        
        // Create statistics text
        StringBuilder statsText = new StringBuilder();
        statsText.append("EMPLOYEE STATISTICS\n");
        statsText.append("===================\n\n");
        
        for (java.util.Map.Entry<String, Object> entry : stats.entrySet()) {
            if (entry.getValue() instanceof Double) {
                statsText.append(String.format("%s: %.2f\n", entry.getKey(), (Double) entry.getValue()));
            } else {
                statsText.append(String.format("%s: %s\n", entry.getKey(), entry.getValue()));
            }
        }
        
        JTextArea textArea = new JTextArea(statsText.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);
        
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    /**
     * Show Export Dialog
     */
    private void showExportDialog() {
        String[] options = {"Export to CSV", "Generate Report"};
        int choice = JOptionPane.showOptionDialog(this,
            "Choose export format:",
            "Export Data",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]);
        
        if (choice == 0) {
            exportToCSV();
        } else if (choice == 1) {
            generateReport();
        }
    }
    
    /**
     * Search functionality implementation
     */
    private void performSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            refreshTable();
            return;
        }
        
        String selectedSearchField = (String) searchCriteriaCombo.getSelectedItem();
        String algorithm = (String) searchAlgorithmCombo.getSelectedItem();
        
        // Convert GUI field names to internal field names
        String internalField;
        switch (selectedSearchField) {
            case "All Fields": 
                internalField = "all"; 
                break;
            case "Employee ID": 
                internalField = "employeeid"; 
                break;
            case "First Name": 
                internalField = "firstname"; 
                break;
            case "Last Name": 
                internalField = "lastname"; 
                break;
            case "Department": 
                internalField = "department"; 
                break;
            case "Position": 
                internalField = "position"; 
                break;
            case "Email": 
                internalField = "email"; 
                break;
            default: 
                internalField = "all";
        }
        
        try {
            java.util.List<Employee> results;
            
            // Handle "All Fields" search by searching across multiple fields
            if ("all".equals(internalField)) {
                results = performAllFieldsSearch(searchTerm, algorithm);
            } else {
                // Handle hash search limitation (only works with employee ID)
                if (algorithm.toLowerCase().contains("hash") && !"employeeid".equals(internalField)) {
                    updateStatus("Hash search only supports Employee ID. Using Linear search instead.");
                    algorithm = "Linear Search";
                }
                
                String algorithmCode = algorithm.toLowerCase().replace(" search", "").replace(" ", "");
                results = employeeManager.searchEmployees(searchTerm, internalField, algorithmCode);
            }
            
            // Update table with search results
            tableModel.setRowCount(0);
            for (Employee emp : results) {
                Object[] rowData = {
                    emp.getEmployeeId(),
                    emp.getFirstName(),
                    emp.getLastName(),
                    emp.getDepartment(),
                    emp.getPosition(),
                    String.format("$%.2f", emp.getCurrentMonthlySalary()),
                    String.format("%.1f", emp.getCurrentMonthPerformance()),
                    emp.isActive() ? "Active" : "Inactive"
                };
                tableModel.addRow(rowData);
            }
            
            // Update status with meaningful message
            if (results.isEmpty()) {
                updateStatus("No employees found matching '" + searchTerm + "' in " + selectedSearchField);
                JOptionPane.showMessageDialog(this, 
                    "No employees found matching '" + searchTerm + "' in " + selectedSearchField + ".\n\n" +
                    "Search Tips:\n" +
                    "• Check spelling and try different search terms\n" +
                    "• Use partial matches (e.g., 'John' instead of 'Jonathan')\n" +
                    "• Try 'All Fields' for broader search\n" +
                    "• Use 'Fuzzy Search' for approximate matches", 
                    "No Results Found", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                updateStatus("Found " + results.size() + " employee(s) matching '" + searchTerm + "' in " + selectedSearchField);
            }
            
        } catch (Exception ex) {
            updateStatus("Search failed: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Search error: " + ex.getMessage() + "\n\nPlease try a different search term or field.", 
                "Search Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Perform search across all fields
     */
    private java.util.List<Employee> performAllFieldsSearch(String searchTerm, String algorithm) {
        String[] searchFields = {"employeeid", "firstname", "lastname", "email", "department", "position"};
        Set<Employee> allResults = new HashSet<>();
        
        String algorithmCode = algorithm.toLowerCase().replace(" search", "").replace(" ", "");
        
        // Search in each field and combine results
        for (String field : searchFields) {
            try {
                // Skip hash search for non-employee ID fields
                if ("hash".equals(algorithmCode) && !"employeeid".equals(field)) {
                    continue;
                }
                
                java.util.List<Employee> fieldResults = employeeManager.searchEmployees(searchTerm, field, algorithmCode);
                allResults.addAll(fieldResults);
            } catch (Exception e) {
                // Continue with other fields if one fails
                System.err.println("Search failed for field " + field + ": " + e.getMessage());
            }
        }
        
        return new ArrayList<>(allResults);
    }
    
    /**
     * Clear Search
     */
    private void clearSearch() {
        searchField.setText("");
        refreshTable();
    }
    
    /**
     * Import from CSV
     */
    private void importFromCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                int imported = employeeManager.importFromCSV(filePath, false);
                JOptionPane.showMessageDialog(this, "Successfully imported " + imported + " employees.", "Import Complete", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Import error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Export to CSV
     */
    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setSelectedFile(new java.io.File("employees_export.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (employeeManager.exportToCSV(filePath)) {
                    JOptionPane.showMessageDialog(this, "Successfully exported to " + filePath, "Export Complete", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to export data.", "Export Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Generate Report
     */
    private void generateReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text Files", "txt"));
        fileChooser.setSelectedFile(new java.io.File("employee_report.txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (employeeManager.exportReport(filePath)) {
                    JOptionPane.showMessageDialog(this, "Successfully generated report: " + filePath, "Report Complete", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to generate report.", "Report Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Report error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Additional dialog methods
     */
    private void showAdvancedSearchDialog() {
        JOptionPane.showMessageDialog(this, "Advanced Search functionality will be implemented in future versions.", "Feature Coming Soon", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showPerformanceTestDialog() {
        JOptionPane.showMessageDialog(this, "Performance Testing functionality will be implemented in future versions.", "Feature Coming Soon", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showHelpDialog() {
        String helpText = "Employee Management System Help\n\n" +
                         "1. Add Employee: Click 'Add Employee' to create new records\n" +
                         "2. Edit Employee: Select a row and click 'Edit Employee'\n" +
                         "3. Delete Employee: Select a row and click 'Delete Employee'\n" +
                         "4. Search: Use the search field to find employees\n" +
                         "5. Sort: Click 'Sort' to organize data\n" +
                         "6. Statistics: View employee statistics\n" +
                         "7. Export: Export data to CSV or generate reports";
        
        JOptionPane.showMessageDialog(this, helpText, "Help", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAboutDialog() {
        String aboutText = "Employee Management System\n\n" +
                          "Version: 1.0\n" +
                          "Developer: Saad\n" +
                          "Course: ICT711 Programming and Algorithms\n" +
                          "Assessment: Individual Assignment 4\n\n" +
                          "Features dual interface support with advanced\n" +
                          "sorting and searching algorithms.";
        
        JOptionPane.showMessageDialog(this, aboutText, "About", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void exitApplication() { 
        employeeManager.saveEmployees();
        System.exit(0);
    }
}

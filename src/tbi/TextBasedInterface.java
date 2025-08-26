package tbi;

import model.Employee;
import model.EmployeeManager;
import utils.SortingAlgorithms;
import java.time.LocalDate;
import java.util.*;

/**
 * TextBasedInterface provides a command-line interface for the Employee Management System
 * Implements comprehensive CRUD operations, search, and sort functionality
 * 
 * @author Saad
 * @version 1.0
 */
public class TextBasedInterface {
    private final EmployeeManager employeeManager;
    private final Scanner scanner;
    private boolean running;
    
    public TextBasedInterface() {
        this.employeeManager = new EmployeeManager();
        this.scanner = new Scanner(System.in);
        this.running = true;
    }
    
    public TextBasedInterface(EmployeeManager employeeManager) {
        this.employeeManager = employeeManager;
        this.scanner = new Scanner(System.in);
        this.running = true;
    }
    
    /**
     * Main entry point for the text-based interface
     */
    public void start() {
        displayWelcomeMessage();
        
        while (running) {
            try {
                displayMainMenu();
                int choice = getIntInput("Enter your choice: ");
                handleMenuChoice(choice);
            } catch (Exception e) {
                System.err.println("An error occurred: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }
        
        displayGoodbyeMessage();
    }
    
    /**
     * Display welcome message
     */
    private void displayWelcomeMessage() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("    EMPLOYEE MANAGEMENT SYSTEM - TEXT INTERFACE");
        System.out.println("=".repeat(60));
        System.out.println("Welcome to the Employee Management System!");
        System.out.println("Current employees in system: " + employeeManager.getEmployeeCount());
        System.out.println("=".repeat(60) + "\n");
    }
    
    /**
     * Display main menu
     */
    private void displayMainMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1.  Add Employee");
        System.out.println("2.  View All Employees");
        System.out.println("3.  Search Employees");
        System.out.println("4.  Update Employee");
        System.out.println("5.  Delete Employee");
        System.out.println("6.  Sort Employees");
        System.out.println("7.  Employee Statistics");
        System.out.println("8.  Advanced Search");
        System.out.println("9.  Range Search");
        System.out.println("10. Import/Export");
        System.out.println("11. Performance Testing");
        System.out.println("0.  Exit");
        System.out.println("-".repeat(20));
    }
    
    /**
     * Handle menu choice
     */
    private void handleMenuChoice(int choice) {
        switch (choice) {
            case 1:
                addEmployee();
                break;
            case 2:
                viewAllEmployees();
                break;
            case 3:
                searchEmployees();
                break;
            case 4:
                updateEmployee();
                break;
            case 5:
                deleteEmployee();
                break;
            case 6:
                sortEmployees();
                break;
            case 7:
                displayStatistics();
                break;
            case 8:
                advancedSearch();
                break;
            case 9:
                rangeSearch();
                break;
            case 10:
                importExportMenu();
                break;
            case 11:
                performanceTestingMenu();
                break;
            case 0:
                exitApplication();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    
    /**
     * Add new employee
     */
    private void addEmployee() {
        System.out.println("\n--- ADD NEW EMPLOYEE ---");
        
        try {
            Employee employee = new Employee();
            
            // Generate or input employee ID
            System.out.println("1. Auto-generate ID");
            System.out.println("2. Enter custom ID");
            int idChoice = getIntInput("Choose option: ");
            
            if (idChoice == 1) {
                employee.setEmployeeId(employeeManager.generateNextEmployeeId());
                System.out.println("Generated ID: " + employee.getEmployeeId());
            } else {
                String id = getStringInput("Employee ID (format: EMP001): ");
                if (!employeeManager.isValidEmployeeId(id)) {
                    System.out.println("Invalid or duplicate employee ID!");
                    return;
                }
                employee.setEmployeeId(id);
            }
            
            // Personal information
            employee.setFirstName(getStringInput("First Name: "));
            employee.setLastName(getStringInput("Last Name: "));
            employee.setEmail(getStringInput("Email: "));
            employee.setPhoneNumber(getStringInput("Phone Number: "));
            employee.setAddress(getStringInput("Address: "));
            
            // Date of birth
            LocalDate dob = getDateInput("Date of Birth (YYYY-MM-DD): ");
            employee.setDateOfBirth(dob);
            
            // Work information
            System.out.println("\nAvailable Departments: " + employeeManager.getUniqueDepartments());
            employee.setDepartment(getStringInput("Department: "));
            
            System.out.println("Available Positions: " + employeeManager.getUniquePositions());
            employee.setPosition(getStringInput("Position: "));
            
            double salary = getDoubleInput("Base Salary: $");
            employee.setBaseSalary(salary);
            
            double performance = getDoubleInput("Performance Rating (1.0-5.0): ");
            if (performance >= 1.0 && performance <= 5.0) {
                employee.setCurrentMonthPerformance(performance);
            } else {
                System.out.println("Invalid performance rating. Setting to 3.0 (Average)");
                employee.setCurrentMonthPerformance(3.0);
            }
            
            // Add employee
            if (employeeManager.addEmployee(employee)) {
                System.out.println("✓ Employee added successfully!");
                System.out.println("Employee Details:");
                displayEmployeeDetails(employee);
            } else {
                System.out.println("✗ Failed to add employee!");
            }
            
        } catch (Exception e) {
            System.err.println("Error adding employee: " + e.getMessage());
        }
    }
    
    /**
     * View all employees
     */
    private void viewAllEmployees() {
        System.out.println("\n--- ALL EMPLOYEES ---");
        
        List<Employee> employees = employeeManager.getAllEmployees();
        
        if (employees.isEmpty()) {
            System.out.println("No employees found in the system.");
            return;
        }
        
        System.out.println("Total Employees: " + employees.size());
        System.out.println("\n" + "-".repeat(110));
        System.out.printf("%-10s %-15s %-15s %-20s %-15s %-12s %-10s %s%n",
            "ID", "First Name", "Last Name", "Department", "Position", "Salary", "Performance", "Status");
        System.out.println("-".repeat(110));
        
        for (Employee emp : employees) {
            System.out.println(emp.toDisplayString());
        }
        
        System.out.println("-".repeat(110));
        
        // Options for detailed view
        String employeeId = getStringInput("\nEnter Employee ID for detailed view (or press Enter to continue): ");
        if (!employeeId.trim().isEmpty()) {
            Employee employee = employeeManager.findEmployeeById(employeeId);
            if (employee != null) {
                displayEmployeeDetails(employee);
            } else {
                System.out.println("Employee not found!");
            }
        }
    }
    
    /**
     * Search employees
     */
    private void searchEmployees() {
        System.out.println("\n--- SEARCH EMPLOYEES ---");
        
        System.out.println("Search Fields:");
        System.out.println("1. Employee ID");
        System.out.println("2. First Name");
        System.out.println("3. Last Name");
        System.out.println("4. Full Name");
        System.out.println("5. Department");
        System.out.println("6. Position");
        System.out.println("7. Email");
        
        int fieldChoice = getIntInput("Select field: ");
        String field = getSearchField(fieldChoice);
        
        if (field == null) {
            System.out.println("Invalid field selection!");
            return;
        }
        
        String searchTerm = getStringInput("Enter search term: ");
        
        System.out.println("\nSearch Algorithms:");
        System.out.println("1. Linear Search (default)");
        System.out.println("2. Binary Search (ID only, sorted data)");
        System.out.println("3. Hash Search (ID only)");
        System.out.println("4. Fuzzy Search");
        System.out.println("5. Parallel Search");
        
        int algoChoice = getIntInput("Select algorithm (1-5): ");
        String algorithm = getSearchAlgorithm(algoChoice);
        
        long startTime = System.nanoTime();
        List<Employee> results = employeeManager.searchEmployees(searchTerm, field, algorithm);
        long endTime = System.nanoTime();
        
        System.out.println("\n--- SEARCH RESULTS ---");
        System.out.println("Algorithm: " + algorithm);
        System.out.println("Search time: " + (endTime - startTime) / 1_000_000.0 + " ms");
        System.out.println("Results found: " + results.size());
        
        if (results.isEmpty()) {
            System.out.println("No employees found matching the search criteria.");
        } else {
            System.out.println("\n" + "-".repeat(110));
            System.out.printf("%-10s %-15s %-15s %-20s %-15s %-12s %-10s %s%n",
                "ID", "First Name", "Last Name", "Department", "Position", "Salary", "Performance", "Status");
            System.out.println("-".repeat(110));
            
            for (Employee emp : results) {
                System.out.println(emp.toDisplayString());
            }
            System.out.println("-".repeat(110));
        }
    }
    
    /**
     * Update employee
     */
    private void updateEmployee() {
        System.out.println("\n--- UPDATE EMPLOYEE ---");
        
        String employeeId = getStringInput("Enter Employee ID to update: ");
        Employee employee = employeeManager.findEmployeeById(employeeId);
        
        if (employee == null) {
            System.out.println("Employee not found!");
            return;
        }
        
        System.out.println("Current Employee Details:");
        displayEmployeeDetails(employee);
        
        System.out.println("\nWhat would you like to update?");
        System.out.println("1. Personal Information");
        System.out.println("2. Work Information");
        System.out.println("3. Performance Rating");
        System.out.println("4. Status (Active/Inactive)");
        
        int choice = getIntInput("Select option: ");
        
        switch (choice) {
            case 1:
                updatePersonalInfo(employee);
                break;
            case 2:
                updateWorkInfo(employee);
                break;
            case 3:
                updatePerformance(employee);
                break;
            case 4:
                updateStatus(employee);
                break;
            default:
                System.out.println("Invalid choice!");
                return;
        }
        
        if (employeeManager.updateEmployee(employee)) {
            System.out.println("✓ Employee updated successfully!");
        } else {
            System.out.println("✗ Failed to update employee!");
        }
    }
    
    /**
     * Delete employee
     */
    private void deleteEmployee() {
        System.out.println("\n--- DELETE EMPLOYEE ---");
        
        String employeeId = getStringInput("Enter Employee ID to delete: ");
        Employee employee = employeeManager.findEmployeeById(employeeId);
        
        if (employee == null) {
            System.out.println("Employee not found!");
            return;
        }
        
        System.out.println("Employee to delete:");
        displayEmployeeDetails(employee);
        
        String confirmation = getStringInput("Are you sure you want to delete this employee? (yes/no): ");
        
        if (confirmation.equalsIgnoreCase("yes") || confirmation.equalsIgnoreCase("y")) {
            if (employeeManager.deleteEmployee(employeeId)) {
                System.out.println("✓ Employee deleted successfully!");
            } else {
                System.out.println("✗ Failed to delete employee!");
            }
        } else {
            System.out.println("Delete operation cancelled.");
        }
    }
    
    /**
     * Sort employees
     */
    private void sortEmployees() {
        System.out.println("\n--- SORT EMPLOYEES ---");
        
        if (employeeManager.getEmployeeCount() == 0) {
            System.out.println("No employees to sort!");
            return;
        }
        
        System.out.println("Sort by:");
        System.out.println("1. Employee ID");
        System.out.println("2. First Name");
        System.out.println("3. Last Name");
        System.out.println("4. Department");
        System.out.println("5. Position");
        System.out.println("6. Salary");
        System.out.println("7. Performance");
        System.out.println("8. Hire Date");
        
        int criteriaChoice = getIntInput("Select criteria: ");
        SortingAlgorithms.SortCriteria criteria = getSortCriteria(criteriaChoice);
        
        if (criteria == null) {
            System.out.println("Invalid criteria selection!");
            return;
        }
        
        System.out.println("Sort order:");
        System.out.println("1. Ascending");
        System.out.println("2. Descending");
        boolean ascending = getIntInput("Select order: ") == 1;
        
        System.out.println("Sorting algorithms:");
        System.out.println("1. Quick Sort");
        System.out.println("2. Merge Sort");
        System.out.println("3. Heap Sort");
        System.out.println("4. Bubble Sort");
        System.out.println("5. Tim Sort (Java default)");
        
        int algoChoice = getIntInput("Select algorithm: ");
        String algorithm = getSortAlgorithm(algoChoice);
        
        if (algorithm == null) {
            System.out.println("Invalid algorithm selection!");
            return;
        }
        
        // Performance measurement
        long startTime = System.nanoTime();
        employeeManager.sortEmployees(criteria, ascending, algorithm);
        long endTime = System.nanoTime();
        
        System.out.println("\n✓ Employees sorted successfully!");
        System.out.println("Algorithm: " + algorithm);
        System.out.println("Sort time: " + (endTime - startTime) / 1_000_000.0 + " ms");
        System.out.println("Criteria: " + criteria);
        System.out.println("Order: " + (ascending ? "Ascending" : "Descending"));
        
        // Show sorted results
        String showResults = getStringInput("Display sorted results? (y/n): ");
        if (showResults.equalsIgnoreCase("y") || showResults.equalsIgnoreCase("yes")) {
            viewAllEmployees();
        }
    }
    
    /**
     * Display statistics
     */
    private void displayStatistics() {
        System.out.println("\n--- EMPLOYEE STATISTICS ---");
        
        Map<String, Object> stats = employeeManager.getStatistics();
        
        System.out.println("Overall Statistics:");
        System.out.println("- Total Employees: " + stats.get("totalEmployees"));
        System.out.println("- Active Employees: " + stats.get("activeEmployees"));
        System.out.println("- Inactive Employees: " + stats.get("inactiveEmployees"));
        
        System.out.printf("- Average Salary: $%.2f%n", (Double) stats.get("averageSalary"));
        System.out.printf("- Highest Salary: $%.2f%n", (Double) stats.get("maxSalary"));
        System.out.printf("- Lowest Salary: $%.2f%n", (Double) stats.get("minSalary"));
        System.out.printf("- Average Performance: %.1f/5.0%n", (Double) stats.get("averagePerformance"));
        
        // Department breakdown
        @SuppressWarnings("unchecked")
        Map<String, Long> deptBreakdown = (Map<String, Long>) stats.get("departmentBreakdown");
        System.out.println("\nDepartment Breakdown:");
        deptBreakdown.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .forEach(entry -> System.out.printf("- %s: %d employees%n", entry.getKey(), entry.getValue()));
        
        // Position breakdown
        @SuppressWarnings("unchecked")
        Map<String, Long> posBreakdown = (Map<String, Long>) stats.get("positionBreakdown");
        System.out.println("\nPosition Breakdown:");
        posBreakdown.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(10) // Show top 10 positions
            .forEach(entry -> System.out.printf("- %s: %d employees%n", entry.getKey(), entry.getValue()));
    }
    
    /**
     * Advanced search with multiple criteria
     */
    private void advancedSearch() {
        System.out.println("\n--- ADVANCED SEARCH ---");
        
        Map<String, String> criteria = new HashMap<>();
        
        System.out.println("Enter search criteria (press Enter to skip):");
        
        String department = getStringInput("Department: ");
        if (!department.trim().isEmpty()) criteria.put("department", department);
        
        String position = getStringInput("Position: ");
        if (!position.trim().isEmpty()) criteria.put("position", position);
        
        String firstName = getStringInput("First Name: ");
        if (!firstName.trim().isEmpty()) criteria.put("firstName", firstName);
        
        String lastName = getStringInput("Last Name: ");
        if (!lastName.trim().isEmpty()) criteria.put("lastName", lastName);
        
        if (criteria.isEmpty()) {
            System.out.println("No search criteria provided!");
            return;
        }
        
        long startTime = System.nanoTime();
        List<Employee> results = employeeManager.advancedSearch(criteria);
        long endTime = System.nanoTime();
        
        System.out.println("\n--- ADVANCED SEARCH RESULTS ---");
        System.out.println("Search criteria: " + criteria);
        System.out.println("Search time: " + (endTime - startTime) / 1_000_000.0 + " ms");
        System.out.println("Results found: " + results.size());
        
        if (!results.isEmpty()) {
            System.out.println("\n" + "-".repeat(110));
            System.out.printf("%-10s %-15s %-15s %-20s %-15s %-12s %-10s %s%n",
                "ID", "First Name", "Last Name", "Department", "Position", "Salary", "Performance", "Status");
            System.out.println("-".repeat(110));
            
            for (Employee emp : results) {
                System.out.println(emp.toDisplayString());
            }
            System.out.println("-".repeat(110));
        }
    }
    
    /**
     * Range search for numeric fields
     */
    private void rangeSearch() {
        System.out.println("\n--- RANGE SEARCH ---");
        
        System.out.println("Search by:");
        System.out.println("1. Salary Range");
        System.out.println("2. Performance Range");
        
        int choice = getIntInput("Select option: ");
        String field = choice == 1 ? "salary" : "performance";
        
        double minValue = getDoubleInput("Minimum " + field + ": ");
        double maxValue = getDoubleInput("Maximum " + field + ": ");
        
        if (minValue > maxValue) {
            System.out.println("Minimum value cannot be greater than maximum value!");
            return;
        }
        
        long startTime = System.nanoTime();
        List<Employee> results = employeeManager.rangeSearch(field, minValue, maxValue);
        long endTime = System.nanoTime();
        
        System.out.println("\n--- RANGE SEARCH RESULTS ---");
        System.out.printf("Field: %s (%.2f - %.2f)%n", field, minValue, maxValue);
        System.out.println("Search time: " + (endTime - startTime) / 1_000_000.0 + " ms");
        System.out.println("Results found: " + results.size());
        
        if (!results.isEmpty()) {
            System.out.println("\n" + "-".repeat(110));
            System.out.printf("%-10s %-15s %-15s %-20s %-15s %-12s %-10s %s%n",
                "ID", "First Name", "Last Name", "Department", "Position", "Salary", "Performance", "Status");
            System.out.println("-".repeat(110));
            
            for (Employee emp : results) {
                System.out.println(emp.toDisplayString());
            }
            System.out.println("-".repeat(110));
        }
    }
    
    /**
     * Import/Export menu
     */
    private void importExportMenu() {
        System.out.println("\n--- IMPORT/EXPORT ---");
        System.out.println("1. Export to CSV");
        System.out.println("2. Import from CSV");
        System.out.println("3. Export Report");
        System.out.println("4. Save Data");
        
        int choice = getIntInput("Select option: ");
        
        switch (choice) {
            case 1:
                exportToCSV();
                break;
            case 2:
                importFromCSV();
                break;
            case 3:
                exportReport();
                break;
            case 4:
                saveData();
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }
    
    /**
     * Performance testing menu
     */
    private void performanceTestingMenu() {
        System.out.println("\n--- PERFORMANCE TESTING ---");
        
        if (employeeManager.getEmployeeCount() < 10) {
            System.out.println("Need at least 10 employees for meaningful performance testing.");
            System.out.println("Current employee count: " + employeeManager.getEmployeeCount());
            return;
        }
        
        System.out.println("1. Sorting Algorithm Performance");
        System.out.println("2. Searching Algorithm Performance");
        
        int choice = getIntInput("Select test: ");
        
        switch (choice) {
            case 1:
                testSortingPerformance();
                break;
            case 2:
                testSearchingPerformance();
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }
    
    // Helper methods continue in next part...
    
    /**
     * Helper method - Get integer input from user
     */
    private int getIntInput(String prompt) {
        return TextBasedInterfaceHelper.getIntInput(scanner, prompt);
    }
    
    /**
     * Helper method - Get string input from user
     */
    private String getStringInput(String prompt) {
        return TextBasedInterfaceHelper.getStringInput(scanner, prompt);
    }
    
    /**
     * Helper method - Get double input from user
     */
    private double getDoubleInput(String prompt) {
        return TextBasedInterfaceHelper.getDoubleInput(scanner, prompt);
    }
    
    /**
     * Helper method - Get date input from user
     */
    private LocalDate getDateInput(String prompt) {
        return TextBasedInterfaceHelper.getDateInput(scanner, prompt);
    }
    
    /**
     * Helper method - Display employee details
     */
    private void displayEmployeeDetails(Employee employee) {
        TextBasedInterfaceHelper.displayEmployeeDetails(employee);
    }
    
    /**
     * Helper method - Display goodbye message
     */
    private void displayGoodbyeMessage() {
        TextBasedInterfaceHelper.displayGoodbyeMessage();
    }
    
    /**
     * Helper method - Exit application
     */
    private void exitApplication() {
        running = false;
        employeeManager.saveEmployees();
    }
    
    /**
     * Helper method - Get search field
     */
    private String getSearchField(int choice) {
        return TextBasedInterfaceHelper.getSearchField(choice);
    }
    
    /**
     * Helper method - Get search algorithm
     */
    private String getSearchAlgorithm(int choice) {
        return TextBasedInterfaceHelper.getSearchAlgorithm(choice);
    }
    
    /**
     * Helper method - Get sort criteria
     */
    private SortingAlgorithms.SortCriteria getSortCriteria(int choice) {
        return TextBasedInterfaceHelper.getSortCriteria(choice);
    }
    
    /**
     * Helper method - Get sort algorithm
     */
    private String getSortAlgorithm(int choice) {
        return TextBasedInterfaceHelper.getSortAlgorithm(choice);
    }
    
    /**
     * Update personal information
     */
    private void updatePersonalInfo(Employee employee) {
        TextBasedInterfaceHelper.updatePersonalInfo(employee, scanner);
    }
    
    /**
     * Update work information
     */
    private void updateWorkInfo(Employee employee) {
        TextBasedInterfaceHelper.updateWorkInfo(employee, scanner);
    }
    
    /**
     * Update performance rating
     */
    private void updatePerformance(Employee employee) {
        TextBasedInterfaceHelper.updatePerformance(employee, scanner);
    }
    
    /**
     * Update employee status
     */
    private void updateStatus(Employee employee) {
        TextBasedInterfaceHelper.updateStatus(employee, scanner);
    }
    
    /**
     * Export to CSV
     */
    private void exportToCSV() {
        TextBasedInterfaceHelper.exportToCSV(employeeManager, scanner);
    }
    
    /**
     * Import from CSV
     */
    private void importFromCSV() {
        TextBasedInterfaceHelper.importFromCSV(employeeManager, scanner);
    }
    
    /**
     * Export report
     */
    private void exportReport() {
        TextBasedInterfaceHelper.exportReport(employeeManager, scanner);
    }
    
    /**
     * Save data
     */
    private void saveData() {
        TextBasedInterfaceHelper.saveData(employeeManager);
    }
    
    /**
     * Test sorting performance
     */
    private void testSortingPerformance() {
        TextBasedInterfaceHelper.testSortingPerformance(employeeManager);
    }
    
    /**
     * Test searching performance
     */
    private void testSearchingPerformance() {
        TextBasedInterfaceHelper.testSearchingPerformance(employeeManager, scanner);
    }
}

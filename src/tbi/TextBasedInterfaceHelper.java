package tbi;

import model.Employee;
import model.EmployeeManager;
import utils.SortingAlgorithms;
import utils.SearchingAlgorithms;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * TextBasedInterface Helper Methods
 * Contains all utility and helper methods for the TBI
 * 
 * @author Saad
 * @version 1.0
 */
public class TextBasedInterfaceHelper {
    
    /**
     * Test sorting algorithm performance
     */
    public static void testSortingPerformance(EmployeeManager employeeManager) {
        System.out.println("\n--- SORTING PERFORMANCE TEST ---");
        
        List<Employee> employees = employeeManager.getAllEmployees();
        if (employees.size() < 10) {
            System.out.println("Need at least 10 employees for testing.");
            return;
        }
        
        System.out.println("Testing with " + employees.size() + " employees...");
        
        // Test all sorting algorithms
        Map<String, Long> results = SortingAlgorithms.performanceTest(employees, SortingAlgorithms.SortCriteria.EMPLOYEE_ID);
        
        System.out.println("\nSorting Performance Results (nanoseconds):");
        System.out.println("-".repeat(50));
        results.entrySet().stream()
            .sorted(Map.Entry.comparingByValue())
            .forEach(entry -> System.out.printf("%-15s: %,d ns (%.3f ms)%n", 
                entry.getKey(), entry.getValue(), entry.getValue() / 1_000_000.0));
        
        // Display complexity information
        System.out.println("\nAlgorithm Complexity Information:");
        System.out.println("-".repeat(50));
        System.out.println(SortingAlgorithms.getComplexityInfo("quicksort"));
        System.out.println(SortingAlgorithms.getComplexityInfo("mergesort"));
        System.out.println(SortingAlgorithms.getComplexityInfo("heapsort"));
        System.out.println(SortingAlgorithms.getComplexityInfo("timsort"));
    }
    
    /**
     * Test searching algorithm performance
     */
    public static void testSearchingPerformance(EmployeeManager employeeManager, Scanner scanner) {
        System.out.println("\n--- SEARCHING PERFORMANCE TEST ---");
        
        List<Employee> employees = employeeManager.getAllEmployees();
        if (employees.isEmpty()) {
            System.out.println("No employees to test with.");
            return;
        }
        
        System.out.print("Enter search term for testing: ");
        String searchTerm = scanner.nextLine().trim();
        
        if (searchTerm.isEmpty()) {
            // Use a random employee's first name
            Employee randomEmp = employees.get(new Random().nextInt(employees.size()));
            searchTerm = randomEmp.getFirstName();
            System.out.println("Using random search term: " + searchTerm);
        }
        
        System.out.println("Testing with " + employees.size() + " employees...");
        
        // Test search algorithms
        Map<String, Long> results = SearchingAlgorithms.performanceTest(employees, searchTerm);
        
        System.out.println("\nSearching Performance Results (nanoseconds):");
        System.out.println("-".repeat(50));
        results.entrySet().stream()
            .sorted(Map.Entry.comparingByValue())
            .forEach(entry -> System.out.printf("%-15s: %,d ns (%.3f ms)%n", 
                entry.getKey(), entry.getValue(), entry.getValue() / 1_000_000.0));
        
        // Display complexity information
        System.out.println("\nAlgorithm Complexity Information:");
        System.out.println("-".repeat(50));
        System.out.println(SearchingAlgorithms.getComplexityInfo("linear"));
        System.out.println(SearchingAlgorithms.getComplexityInfo("hash"));
        System.out.println(SearchingAlgorithms.getComplexityInfo("parallel"));
    }
    
    /**
     * Export to CSV
     */
    public static void exportToCSV(EmployeeManager employeeManager, Scanner scanner) {
        System.out.print("Enter CSV file path (or press Enter for default): ");
        String filePath = scanner.nextLine().trim();
        
        if (filePath.isEmpty()) {
            filePath = "data/employees_export.csv";
        }
        
        if (employeeManager.exportToCSV(filePath)) {
            System.out.println("✓ Employees exported to CSV successfully!");
            System.out.println("File: " + filePath);
        } else {
            System.out.println("✗ Failed to export employees to CSV!");
        }
    }
    
    /**
     * Import from CSV
     */
    public static void importFromCSV(EmployeeManager employeeManager, Scanner scanner) {
        System.out.print("Enter CSV file path: ");
        String filePath = scanner.nextLine().trim();
        
        if (filePath.isEmpty()) {
            System.out.println("File path cannot be empty!");
            return;
        }
        
        System.out.println("Import options:");
        System.out.println("1. Replace existing data");
        System.out.println("2. Add to existing data (skip duplicates)");
        
        System.out.print("Select option: ");
        int choice = getIntInput(scanner, "");
        boolean replaceExisting = choice == 1;
        
        int imported = employeeManager.importFromCSV(filePath, replaceExisting);
        
        if (imported > 0) {
            System.out.println("✓ Successfully imported " + imported + " employees!");
        } else {
            System.out.println("✗ No employees were imported!");
        }
    }
    
    /**
     * Export report
     */
    public static void exportReport(EmployeeManager employeeManager, Scanner scanner) {
        System.out.print("Enter report file path (or press Enter for default): ");
        String filePath = scanner.nextLine().trim();
        
        if (filePath.isEmpty()) {
            filePath = "data/employee_report.txt";
        }
        
        if (employeeManager.exportReport(filePath)) {
            System.out.println("✓ Report exported successfully!");
            System.out.println("File: " + filePath);
        } else {
            System.out.println("✗ Failed to export report!");
        }
    }
    
    /**
     * Save data
     */
    public static void saveData(EmployeeManager employeeManager) {
        if (employeeManager.saveEmployees()) {
            System.out.println("✓ Data saved successfully!");
        } else {
            System.out.println("✗ Failed to save data!");
        }
    }
    
    /**
     * Display employee details
     */
    public static void displayEmployeeDetails(Employee employee) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("EMPLOYEE DETAILS");
        System.out.println("=".repeat(50));
        System.out.println("Employee ID: " + employee.getEmployeeId());
        System.out.println("Name: " + employee.getFullName());
        System.out.println("Email: " + employee.getEmail());
        System.out.println("Phone: " + employee.getPhoneNumber());
        System.out.println("Address: " + employee.getAddress());
        
        if (employee.getDateOfBirth() != null) {
            System.out.println("Date of Birth: " + employee.getDateOfBirth().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        }
        
        if (employee.getHireDate() != null) {
            System.out.println("Hire Date: " + employee.getHireDate().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        }
        
        System.out.println("Department: " + employee.getDepartment());
        System.out.println("Position: " + employee.getPosition());
        System.out.printf("Base Salary: $%.2f%n", employee.getBaseSalary());
        System.out.printf("Current Monthly Salary: $%.2f%n", employee.getCurrentMonthlySalary());
        System.out.printf("Performance Rating: %.1f/5.0 (%s)%n", 
            employee.getCurrentMonthPerformance(), employee.getPerformanceRating());
        System.out.println("Status: " + (employee.isActive() ? "Active" : "Inactive"));
        System.out.println("=".repeat(50));
    }
    
    /**
     * Update personal information
     */
    public static void updatePersonalInfo(Employee employee, Scanner scanner) {
        System.out.println("Updating Personal Information:");
        
        System.out.print("First Name [" + employee.getFirstName() + "]: ");
        String firstName = scanner.nextLine().trim();
        if (!firstName.isEmpty()) employee.setFirstName(firstName);
        
        System.out.print("Last Name [" + employee.getLastName() + "]: ");
        String lastName = scanner.nextLine().trim();
        if (!lastName.isEmpty()) employee.setLastName(lastName);
        
        System.out.print("Email [" + employee.getEmail() + "]: ");
        String email = scanner.nextLine().trim();
        if (!email.isEmpty()) employee.setEmail(email);
        
        System.out.print("Phone [" + employee.getPhoneNumber() + "]: ");
        String phone = scanner.nextLine().trim();
        if (!phone.isEmpty()) employee.setPhoneNumber(phone);
        
        System.out.print("Address [" + employee.getAddress() + "]: ");
        String address = scanner.nextLine().trim();
        if (!address.isEmpty()) employee.setAddress(address);
    }
    
    /**
     * Update work information
     */
    public static void updateWorkInfo(Employee employee, Scanner scanner) {
        System.out.println("Updating Work Information:");
        
        System.out.print("Department [" + employee.getDepartment() + "]: ");
        String department = scanner.nextLine().trim();
        if (!department.isEmpty()) employee.setDepartment(department);
        
        System.out.print("Position [" + employee.getPosition() + "]: ");
        String position = scanner.nextLine().trim();
        if (!position.isEmpty()) employee.setPosition(position);
        
        System.out.printf("Base Salary [%.2f]: $", employee.getBaseSalary());
        String salaryStr = scanner.nextLine().trim();
        if (!salaryStr.isEmpty()) {
            try {
                double salary = Double.parseDouble(salaryStr);
                if (salary > 0) employee.setBaseSalary(salary);
            } catch (NumberFormatException e) {
                System.out.println("Invalid salary format. Keeping current value.");
            }
        }
    }
    
    /**
     * Update performance rating
     */
    public static void updatePerformance(Employee employee, Scanner scanner) {
        System.out.printf("Current Performance Rating: %.1f/5.0 (%s)%n", 
            employee.getCurrentMonthPerformance(), employee.getPerformanceRating());
        
        System.out.print("New Performance Rating (1.0-5.0): ");
        String performanceStr = scanner.nextLine().trim();
        
        if (!performanceStr.isEmpty()) {
            try {
                double performance = Double.parseDouble(performanceStr);
                if (performance >= 1.0 && performance <= 5.0) {
                    employee.setCurrentMonthPerformance(performance);
                    System.out.println("Performance rating updated successfully!");
                } else {
                    System.out.println("Performance rating must be between 1.0 and 5.0!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid performance rating format!");
            }
        }
    }
    
    /**
     * Update employee status
     */
    public static void updateStatus(Employee employee, Scanner scanner) {
        System.out.println("Current Status: " + (employee.isActive() ? "Active" : "Inactive"));
        System.out.println("1. Active");
        System.out.println("2. Inactive");
        
        int choice = getIntInput(scanner, "Select new status: ");
        if (choice == 1) {
            employee.setActive(true);
            System.out.println("Employee status set to Active.");
        } else if (choice == 2) {
            employee.setActive(false);
            System.out.println("Employee status set to Inactive.");
        } else {
            System.out.println("Invalid choice. Status unchanged.");
        }
    }
    
    /**
     * Get string input from user
     */
    public static String getStringInput(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    /**
     * Get integer input from user
     */
    public static int getIntInput(Scanner scanner, String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }
    
    /**
     * Get double input from user
     */
    public static double getDoubleInput(Scanner scanner, String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
    
    /**
     * Get date input from user
     */
    public static LocalDate getDateInput(Scanner scanner, String prompt) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) return null;
                return LocalDate.parse(input, formatter);
            } catch (DateTimeParseException e) {
                System.out.println("Please enter date in YYYY-MM-DD format.");
            }
        }
    }
    
    /**
     * Get search field from choice
     */
    public static String getSearchField(int choice) {
        switch (choice) {
            case 1: return "employeeId";
            case 2: return "firstName";
            case 3: return "lastName";
            case 4: return "fullname";
            case 5: return "department";
            case 6: return "position";
            case 7: return "email";
            default: return null;
        }
    }
    
    /**
     * Get search algorithm from choice
     */
    public static String getSearchAlgorithm(int choice) {
        switch (choice) {
            case 1: return "linear";
            case 2: return "binary";
            case 3: return "hash";
            case 4: return "fuzzy";
            case 5: return "parallel";
            default: return "linear";
        }
    }
    
    /**
     * Get sort criteria from choice
     */
    public static SortingAlgorithms.SortCriteria getSortCriteria(int choice) {
        switch (choice) {
            case 1: return SortingAlgorithms.SortCriteria.EMPLOYEE_ID;
            case 2: return SortingAlgorithms.SortCriteria.FIRST_NAME;
            case 3: return SortingAlgorithms.SortCriteria.LAST_NAME;
            case 4: return SortingAlgorithms.SortCriteria.DEPARTMENT;
            case 5: return SortingAlgorithms.SortCriteria.POSITION;
            case 6: return SortingAlgorithms.SortCriteria.SALARY;
            case 7: return SortingAlgorithms.SortCriteria.PERFORMANCE;
            case 8: return SortingAlgorithms.SortCriteria.HIRE_DATE;
            default: return null;
        }
    }
    
    /**
     * Get sort algorithm from choice
     */
    public static String getSortAlgorithm(int choice) {
        switch (choice) {
            case 1: return "quicksort";
            case 2: return "mergesort";
            case 3: return "heapsort";
            case 4: return "bubblesort";
            case 5: return "timsort";
            default: return null;
        }
    }
    
    /**
     * Display goodbye message
     */
    public static void displayGoodbyeMessage() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("    Thank you for using Employee Management System!");
        System.out.println("=".repeat(60));
        System.out.println("Data has been saved automatically.");
        System.out.println("Have a great day!");
    }
}

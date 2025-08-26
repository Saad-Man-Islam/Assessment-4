package model;

import utils.FileManager;
import utils.SortingAlgorithms;
import utils.SearchingAlgorithms;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * EmployeeManager class manages the core business logic for the Employee Management System
 * Provides CRUD operations, sorting, searching, and data persistence
 * 
 * @author Saad
 * @version 1.0
 */
public class EmployeeManager {
    private static final Logger LOGGER = Logger.getLogger(EmployeeManager.class.getName());
    private List<Employee> employees;
    private String dataFilePath;
    private boolean autoSave;
    
    /**
     * Constructor with default settings
     */
    public EmployeeManager() {
        this.employees = new ArrayList<>();
        this.dataFilePath = FileManager.getDefaultBinaryPath();
        this.autoSave = true;
        loadEmployees();
    }
    
    /**
     * Constructor with custom data file path
     */
    public EmployeeManager(String dataFilePath) {
        this.employees = new ArrayList<>();
        this.dataFilePath = dataFilePath;
        this.autoSave = true;
        loadEmployees();
    }
    
    /**
     * Add a new employee to the system
     * Time Complexity: O(1)
     * 
     * @param employee Employee to add
     * @return true if added successfully, false if employee already exists
     */
    public boolean addEmployee(Employee employee) {
        if (employee == null || !employee.isValid()) {
            LOGGER.warning("Attempted to add invalid employee");
            return false;
        }
        
        // Check for duplicate employee ID
        if (findEmployeeById(employee.getEmployeeId()) != null) {
            LOGGER.warning("Employee with ID " + employee.getEmployeeId() + " already exists");
            return false;
        }
        
        employees.add(employee);
        LOGGER.info("Added employee: " + employee.getEmployeeId());
        
        if (autoSave) {
            saveEmployees();
        }
        
        return true;
    }
    
    /**
     * Update an existing employee
     * Time Complexity: O(n)
     * 
     * @param updatedEmployee Updated employee data
     * @return true if updated successfully, false otherwise
     */
    public boolean updateEmployee(Employee updatedEmployee) {
        if (updatedEmployee == null || !updatedEmployee.isValid()) {
            LOGGER.warning("Attempted to update with invalid employee data");
            return false;
        }
        
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeId().equals(updatedEmployee.getEmployeeId())) {
                employees.set(i, updatedEmployee);
                LOGGER.info("Updated employee: " + updatedEmployee.getEmployeeId());
                
                if (autoSave) {
                    saveEmployees();
                }
                
                return true;
            }
        }
        
        LOGGER.warning("Employee not found for update: " + updatedEmployee.getEmployeeId());
        return false;
    }
    
    /**
     * Delete an employee by ID
     * Time Complexity: O(n)
     * 
     * @param employeeId Employee ID to delete
     * @return true if deleted successfully, false otherwise
     */
    public boolean deleteEmployee(String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            LOGGER.warning("Attempted to delete employee with null/empty ID");
            return false;
        }
        
        boolean removed = employees.removeIf(emp -> emp.getEmployeeId().equals(employeeId));
        
        if (removed) {
            LOGGER.info("Deleted employee: " + employeeId);
            if (autoSave) {
                saveEmployees();
            }
        } else {
            LOGGER.warning("Employee not found for deletion: " + employeeId);
        }
        
        return removed;
    }
    
    /**
     * Find employee by ID
     * Time Complexity: O(n)
     * 
     * @param employeeId Employee ID to search for
     * @return Employee if found, null otherwise
     */
    public Employee findEmployeeById(String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            return null;
        }
        
        return employees.stream()
            .filter(emp -> emp.getEmployeeId().equals(employeeId))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Get all employees
     * Time Complexity: O(1)
     * 
     * @return Defensive copy of employees list
     */
    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees);
    }
    
    /**
     * Get active employees only
     * Time Complexity: O(n)
     * 
     * @return List of active employees
     */
    public List<Employee> getActiveEmployees() {
        return employees.stream()
            .filter(Employee::isActive)
            .collect(Collectors.toList());
    }
    
    /**
     * Get employees by department
     * Time Complexity: O(n)
     * 
     * @param department Department name
     * @return List of employees in the department
     */
    public List<Employee> getEmployeesByDepartment(String department) {
        if (department == null) return new ArrayList<>();
        
        return employees.stream()
            .filter(emp -> department.equalsIgnoreCase(emp.getDepartment()))
            .collect(Collectors.toList());
    }
    
    /**
     * Search employees using various algorithms
     * 
     * @param searchTerm Search term
     * @param searchField Field to search in
     * @param algorithm Search algorithm to use
     * @return List of matching employees
     */
    public List<Employee> searchEmployees(String searchTerm, String searchField, String algorithm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllEmployees();
        }
        
        switch (algorithm.toLowerCase()) {
            case "linear":
                return SearchingAlgorithms.linearSearch(employees, searchTerm, searchField);
            case "binary":
                // For binary search, we need a sorted list
                List<Employee> sortedEmployees = new ArrayList<>(employees);
                SortingAlgorithms.quickSort(sortedEmployees, SortingAlgorithms.SortCriteria.EMPLOYEE_ID, true);
                Employee found = SearchingAlgorithms.binarySearch(sortedEmployees, searchTerm, searchField);
                return found != null ? Arrays.asList(found) : new ArrayList<>();
            case "hash":
                Employee hashFound = SearchingAlgorithms.hashSearch(employees, searchTerm);
                return hashFound != null ? Arrays.asList(hashFound) : new ArrayList<>();
            case "fuzzy":
                return SearchingAlgorithms.fuzzySearch(employees, searchTerm, searchField, 2);
            case "parallel":
                return SearchingAlgorithms.parallelSearch(employees, searchTerm, searchField);
            default:
                return SearchingAlgorithms.linearSearch(employees, searchTerm, searchField);
        }
    }
    
    /**
     * Advanced search with multiple criteria
     * 
     * @param criteria Search criteria map
     * @return List of matching employees
     */
    public List<Employee> advancedSearch(Map<String, String> criteria) {
        return SearchingAlgorithms.advancedSearch(employees, criteria);
    }
    
    /**
     * Range search for numeric fields
     * 
     * @param field Field to search (salary or performance)
     * @param minValue Minimum value
     * @param maxValue Maximum value
     * @return List of matching employees
     */
    public List<Employee> rangeSearch(String field, double minValue, double maxValue) {
        return SearchingAlgorithms.rangeSearch(employees, field, minValue, maxValue);
    }
    
    /**
     * Sort employees using various algorithms
     * 
     * @param criteria Sorting criteria
     * @param ascending Sort order
     * @param algorithm Sorting algorithm to use
     */
    public void sortEmployees(SortingAlgorithms.SortCriteria criteria, boolean ascending, String algorithm) {
        switch (algorithm.toLowerCase()) {
            case "quicksort":
                SortingAlgorithms.quickSort(employees, criteria, ascending);
                break;
            case "mergesort":
                SortingAlgorithms.mergeSort(employees, criteria, ascending);
                break;
            case "heapsort":
                SortingAlgorithms.heapSort(employees, criteria, ascending);
                break;
            case "bubblesort":
                SortingAlgorithms.bubbleSort(employees, criteria, ascending);
                break;
            case "timsort":
            default:
                SortingAlgorithms.timSort(employees, criteria, ascending);
                break;
        }
        
        LOGGER.info("Sorted employees by " + criteria + " using " + algorithm);
    }
    
    /**
     * Get system statistics
     * 
     * @return Map containing various statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalEmployees", employees.size());
        stats.put("activeEmployees", employees.stream().mapToLong(e -> e.isActive() ? 1 : 0).sum());
        stats.put("inactiveEmployees", employees.stream().mapToLong(e -> !e.isActive() ? 1 : 0).sum());
        
        // Salary statistics
        OptionalDouble avgSalary = employees.stream().mapToDouble(Employee::getCurrentMonthlySalary).average();
        OptionalDouble maxSalary = employees.stream().mapToDouble(Employee::getCurrentMonthlySalary).max();
        OptionalDouble minSalary = employees.stream().mapToDouble(Employee::getCurrentMonthlySalary).min();
        
        stats.put("averageSalary", avgSalary.orElse(0.0));
        stats.put("maxSalary", maxSalary.orElse(0.0));
        stats.put("minSalary", minSalary.orElse(0.0));
        
        // Performance statistics
        OptionalDouble avgPerformance = employees.stream().mapToDouble(Employee::getCurrentMonthPerformance).average();
        stats.put("averagePerformance", avgPerformance.orElse(0.0));
        
        // Department breakdown
        Map<String, Long> departmentCount = employees.stream()
            .collect(Collectors.groupingBy(Employee::getDepartment, Collectors.counting()));
        stats.put("departmentBreakdown", departmentCount);
        
        // Position breakdown
        Map<String, Long> positionCount = employees.stream()
            .collect(Collectors.groupingBy(Employee::getPosition, Collectors.counting()));
        stats.put("positionBreakdown", positionCount);
        
        return stats;
    }
    
    /**
     * Get unique departments
     * 
     * @return Set of unique department names
     */
    public Set<String> getUniqueDepartments() {
        return employees.stream()
            .map(Employee::getDepartment)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    }
    
    /**
     * Get unique positions
     * 
     * @return Set of unique position names
     */
    public Set<String> getUniquePositions() {
        return employees.stream()
            .map(Employee::getPosition)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    }
    
    /**
     * Validate employee ID format and uniqueness
     * 
     * @param employeeId Employee ID to validate
     * @return true if valid and unique, false otherwise
     */
    public boolean isValidEmployeeId(String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            return false;
        }
        
        // Check format (e.g., EMP001, EMP002)
        if (!employeeId.matches("^[A-Z]{3}\\d{3}$")) {
            return false;
        }
        
        // Check uniqueness
        return findEmployeeById(employeeId) == null;
    }
    
    /**
     * Generate next available employee ID
     * 
     * @return Next available employee ID
     */
    public String generateNextEmployeeId() {
        int maxNumber = 0;
        
        for (Employee emp : employees) {
            String id = emp.getEmployeeId();
            if (id != null && id.matches("^EMP\\d{3}$")) {
                try {
                    int number = Integer.parseInt(id.substring(3));
                    maxNumber = Math.max(maxNumber, number);
                } catch (NumberFormatException e) {
                    // Skip invalid format
                }
            }
        }
        
        return String.format("EMP%03d", maxNumber + 1);
    }
    
    /**
     * Load employees from file
     */
    public void loadEmployees() {
        List<Employee> loadedEmployees = FileManager.loadEmployeesFromBinary(dataFilePath);
        this.employees = loadedEmployees != null ? loadedEmployees : new ArrayList<>();
        LOGGER.info("Loaded " + employees.size() + " employees from file");
    }
    
    /**
     * Save employees to file
     */
    public boolean saveEmployees() {
        boolean success = FileManager.saveEmployeesToBinary(employees, dataFilePath);
        if (success) {
            LOGGER.info("Saved " + employees.size() + " employees to file");
        } else {
            LOGGER.severe("Failed to save employees to file");
        }
        return success;
    }
    
    /**
     * Export employees to CSV
     * 
     * @param filePath CSV file path
     * @return true if successful
     */
    public boolean exportToCSV(String filePath) {
        return FileManager.saveEmployeesToCSV(employees, filePath);
    }
    
    /**
     * Import employees from CSV
     * 
     * @param filePath CSV file path
     * @param replaceExisting Whether to replace existing data
     * @return Number of employees imported
     */
    public int importFromCSV(String filePath, boolean replaceExisting) {
        List<Employee> importedEmployees = FileManager.loadEmployeesFromCSV(filePath);
        
        if (replaceExisting) {
            employees.clear();
            employees.addAll(importedEmployees);
        } else {
            // Add only new employees (avoid duplicates)
            int added = 0;
            for (Employee emp : importedEmployees) {
                if (findEmployeeById(emp.getEmployeeId()) == null) {
                    employees.add(emp);
                    added++;
                }
            }
            LOGGER.info("Imported " + added + " new employees (skipped duplicates)");
            return added;
        }
        
        if (autoSave) {
            saveEmployees();
        }
        
        LOGGER.info("Imported " + importedEmployees.size() + " employees from CSV");
        return importedEmployees.size();
    }
    
    /**
     * Export detailed report
     * 
     * @param filePath Report file path
     * @return true if successful
     */
    public boolean exportReport(String filePath) {
        return FileManager.exportToReport(employees, filePath);
    }
    
    /**
     * Bulk update employee performance ratings
     * 
     * @param performanceUpdates Map of employee ID to performance rating
     * @return Number of employees updated
     */
    public int bulkUpdatePerformance(Map<String, Double> performanceUpdates) {
        int updated = 0;
        
        for (Map.Entry<String, Double> entry : performanceUpdates.entrySet()) {
            Employee emp = findEmployeeById(entry.getKey());
            if (emp != null && entry.getValue() >= 1.0 && entry.getValue() <= 5.0) {
                emp.setCurrentMonthPerformance(entry.getValue());
                updated++;
            }
        }
        
        if (updated > 0 && autoSave) {
            saveEmployees();
        }
        
        LOGGER.info("Bulk updated performance for " + updated + " employees");
        return updated;
    }
    
    // Getters and Setters
    public boolean isAutoSave() { return autoSave; }
    public void setAutoSave(boolean autoSave) { this.autoSave = autoSave; }
    
    public String getDataFilePath() { return dataFilePath; }
    public void setDataFilePath(String dataFilePath) { this.dataFilePath = dataFilePath; }
    
    public int getEmployeeCount() { return employees.size(); }
}

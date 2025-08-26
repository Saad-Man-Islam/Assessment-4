package utils;

import model.Employee;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * FileManager class handles all file operations for the Employee Management System
 * Supports both binary serialization and CSV format with robust error handling
 * 
 * @author Saad
 * @version 1.0
 */
public class FileManager {
    private static final Logger LOGGER = Logger.getLogger(FileManager.class.getName());
    private static final String DEFAULT_DATA_DIR = "data";
    private static final String EMPLOYEES_FILE = "employees.dat";
    private static final String EMPLOYEES_CSV = "employees.csv";
    private static final String BACKUP_DIR = "backup";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    /**
     * Save employees to binary file using serialization
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     * 
     * @param employees List of employees to save
     * @param filePath File path to save to
     * @return true if successful, false otherwise
     */
    public static boolean saveEmployeesToBinary(List<Employee> employees, String filePath) {
        try {
            // Create directory if it doesn't exist
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent());
            
            // Create backup before saving
            createBackup(filePath);
            
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
                oos.writeObject(employees);
                LOGGER.info("Successfully saved " + employees.size() + " employees to " + filePath);
                return true;
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error saving employees to binary file: " + filePath, e);
            return false;
        }
    }
    
    /**
     * Load employees from binary file using deserialization
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     * 
     * @param filePath File path to load from
     * @return List of employees or empty list if error
     */
    @SuppressWarnings("unchecked")
    public static List<Employee> loadEmployeesFromBinary(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                LOGGER.info("Binary file does not exist: " + filePath + ". Starting with empty list.");
                return new ArrayList<>();
            }
            
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
                List<Employee> employees = (List<Employee>) ois.readObject();
                LOGGER.info("Successfully loaded " + employees.size() + " employees from " + filePath);
                return employees;
            }
        } catch (IOException | ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Error loading employees from binary file: " + filePath, e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Save employees to CSV file
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     * 
     * @param employees List of employees to save
     * @param filePath File path to save to
     * @return true if successful, false otherwise
     */
    public static boolean saveEmployeesToCSV(List<Employee> employees, String filePath) {
        try {
            // Create directory if it doesn't exist
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent());
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
                // Write CSV header
                writer.println("EmployeeID,FirstName,LastName,Email,Phone,Address,DateOfBirth," +
                             "HireDate,Department,Position,BaseSalary,Performance,MonthlySalary,Active");
                
                // Write employee data
                for (Employee emp : employees) {
                    writer.printf("%s,%s,%s,%s,%s,\"%s\",%s,%s,%s,%s,%.2f,%.1f,%.2f,%s%n",
                        escapeCSV(emp.getEmployeeId()),
                        escapeCSV(emp.getFirstName()),
                        escapeCSV(emp.getLastName()),
                        escapeCSV(emp.getEmail()),
                        escapeCSV(emp.getPhoneNumber()),
                        escapeCSV(emp.getAddress()),
                        emp.getDateOfBirth() != null ? emp.getDateOfBirth().format(DATE_FORMATTER) : "",
                        emp.getHireDate() != null ? emp.getHireDate().format(DATE_FORMATTER) : "",
                        escapeCSV(emp.getDepartment()),
                        escapeCSV(emp.getPosition()),
                        emp.getBaseSalary(),
                        emp.getCurrentMonthPerformance(),
                        emp.getCurrentMonthlySalary(),
                        emp.isActive()
                    );
                }
                
                LOGGER.info("Successfully saved " + employees.size() + " employees to CSV: " + filePath);
                return true;
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error saving employees to CSV file: " + filePath, e);
            return false;
        }
    }
    
    /**
     * Load employees from CSV file
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     * 
     * @param filePath File path to load from
     * @return List of employees or empty list if error
     */
    public static List<Employee> loadEmployeesFromCSV(String filePath) {
        List<Employee> employees = new ArrayList<>();
        
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                LOGGER.info("CSV file does not exist: " + filePath + ". Starting with empty list.");
                return employees;
            }
            
            try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                String line = reader.readLine(); // Skip header
                
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    
                    Employee employee = parseCSVLine(line);
                    if (employee != null && employee.isValid()) {
                        employees.add(employee);
                    } else {
                        LOGGER.warning("Skipped invalid employee data: " + line);
                    }
                }
                
                LOGGER.info("Successfully loaded " + employees.size() + " employees from CSV: " + filePath);
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error loading employees from CSV file: " + filePath, e);
        }
        
        return employees;
    }
    
    /**
     * Export employees to formatted text report
     * 
     * @param employees List of employees to export
     * @param filePath File path to save to
     * @return true if successful, false otherwise
     */
    public static boolean exportToReport(List<Employee> employees, String filePath) {
        try {
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent());
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
                writer.println("=".repeat(100));
                writer.println("EMPLOYEE MANAGEMENT SYSTEM - DETAILED REPORT");
                writer.println("Generated on: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
                writer.println("Total Employees: " + employees.size());
                writer.println("=".repeat(100));
                writer.println();
                
                // Summary statistics
                long activeEmployees = employees.stream().mapToLong(e -> e.isActive() ? 1 : 0).sum();
                double avgSalary = employees.stream().mapToDouble(Employee::getCurrentMonthlySalary).average().orElse(0.0);
                double avgPerformance = employees.stream().mapToDouble(Employee::getCurrentMonthPerformance).average().orElse(0.0);
                
                writer.println("SUMMARY STATISTICS:");
                writer.printf("Active Employees: %d (%.1f%%)%n", activeEmployees, (activeEmployees * 100.0 / employees.size()));
                writer.printf("Average Monthly Salary: $%.2f%n", avgSalary);
                writer.printf("Average Performance Rating: %.1f/5.0%n", avgPerformance);
                writer.println();
                
                // Department breakdown
                Map<String, Long> departmentCount = new HashMap<>();
                employees.forEach(e -> departmentCount.merge(e.getDepartment(), 1L, Long::sum));
                
                writer.println("DEPARTMENT BREAKDOWN:");
                departmentCount.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .forEach(entry -> writer.printf("%-20s: %d employees%n", entry.getKey(), entry.getValue()));
                writer.println();
                
                // Detailed employee list
                writer.println("DETAILED EMPLOYEE LIST:");
                writer.println("-".repeat(100));
                writer.printf("%-10s %-15s %-15s %-20s %-15s %-12s %-10s %s%n",
                    "ID", "First Name", "Last Name", "Department", "Position", "Salary", "Performance", "Status");
                writer.println("-".repeat(100));
                
                employees.forEach(emp -> writer.println(emp.toDisplayString()));
                
                writer.println("-".repeat(100));
                writer.println("End of Report");
                
                LOGGER.info("Successfully exported report to: " + filePath);
                return true;
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error exporting report to file: " + filePath, e);
            return false;
        }
    }
    
    /**
     * Create backup of existing file
     */
    private static void createBackup(String originalPath) {
        try {
            File originalFile = new File(originalPath);
            if (originalFile.exists()) {
                Path backupDir = Paths.get(originalFile.getParent(), BACKUP_DIR);
                Files.createDirectories(backupDir);
                
                String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
                String backupName = originalFile.getName() + "." + timestamp + ".backup";
                Path backupPath = backupDir.resolve(backupName);
                
                Files.copy(originalFile.toPath(), backupPath, StandardCopyOption.REPLACE_EXISTING);
                LOGGER.info("Created backup: " + backupPath);
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Could not create backup for: " + originalPath, e);
        }
    }
    
    /**
     * Parse a single CSV line into Employee object
     */
    private static Employee parseCSVLine(String line) {
        try {
            String[] fields = parseCSVFields(line);
            if (fields.length < 14) {
                LOGGER.warning("Insufficient fields in CSV line: " + line);
                return null;
            }
            
            Employee employee = new Employee();
            employee.setEmployeeId(fields[0].trim());
            employee.setFirstName(fields[1].trim());
            employee.setLastName(fields[2].trim());
            employee.setEmail(fields[3].trim());
            employee.setPhoneNumber(fields[4].trim());
            employee.setAddress(fields[5].trim());
            
            // Parse dates
            if (!fields[6].trim().isEmpty()) {
                employee.setDateOfBirth(LocalDate.parse(fields[6].trim(), DATE_FORMATTER));
            }
            if (!fields[7].trim().isEmpty()) {
                employee.setHireDate(LocalDate.parse(fields[7].trim(), DATE_FORMATTER));
            }
            
            employee.setDepartment(fields[8].trim());
            employee.setPosition(fields[9].trim());
            employee.setBaseSalary(Double.parseDouble(fields[10].trim()));
            employee.setCurrentMonthPerformance(Double.parseDouble(fields[11].trim()));
            employee.setCurrentMonthlySalary(Double.parseDouble(fields[12].trim()));
            employee.setActive(Boolean.parseBoolean(fields[13].trim()));
            
            return employee;
        } catch (NumberFormatException | DateTimeParseException | ArrayIndexOutOfBoundsException e) {
            LOGGER.log(Level.WARNING, "Error parsing CSV line: " + line, e);
            return null;
        }
    }
    
    /**
     * Parse CSV fields handling quoted values
     */
    private static String[] parseCSVFields(String line) {
        List<String> fields = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder currentField = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        
        fields.add(currentField.toString());
        return fields.toArray(new String[0]);
    }
    
    /**
     * Escape CSV special characters
     */
    private static String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
    
    /**
     * Get default file paths
     */
    public static String getDefaultBinaryPath() {
        return Paths.get(DEFAULT_DATA_DIR, EMPLOYEES_FILE).toString();
    }
    
    public static String getDefaultCSVPath() {
        return Paths.get(DEFAULT_DATA_DIR, EMPLOYEES_CSV).toString();
    }
    
    /**
     * Check if file exists and is readable
     */
    public static boolean isFileAccessible(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.exists(path) && Files.isReadable(path);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get file size in bytes
     */
    public static long getFileSize(String filePath) {
        try {
            return Files.size(Paths.get(filePath));
        } catch (IOException e) {
            return -1;
        }
    }
    
    /**
     * Clean up old backup files (older than 30 days)
     */
    public static void cleanupOldBackups(String dataDir) {
        try {
            Path backupDir = Paths.get(dataDir, BACKUP_DIR);
            if (!Files.exists(backupDir)) return;
            
            long thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000);
            
            Files.list(backupDir)
                .filter(path -> {
                    try {
                        return Files.getLastModifiedTime(path).toMillis() < thirtyDaysAgo;
                    } catch (IOException e) {
                        return false;
                    }
                })
                .forEach(path -> {
                    try {
                        Files.delete(path);
                        LOGGER.info("Deleted old backup: " + path);
                    } catch (IOException e) {
                        LOGGER.log(Level.WARNING, "Could not delete old backup: " + path, e);
                    }
                });
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Error cleaning up old backups", e);
        }
    }
}

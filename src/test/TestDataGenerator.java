package test;

import model.Employee;
import model.EmployeeManager;
import java.time.LocalDate;
import java.util.*;

/**
 * TestDataGenerator creates sample employee data for testing the Employee Management System
 * Provides realistic test scenarios for performance testing and functionality validation
 * 
 * @author Saad
 * @version 1.0
 */
public class TestDataGenerator {
    
    // Sample data arrays
    private static final String[] FIRST_NAMES = {
        "Mohammed", "Abdul", "Shah", "Md", "Ahmed", "Hassan", "Fatima", "Ayesha",
        "Rashida", "Nasir", "Kamrul", "Rafiqul", "Aminul", "Jahangir", "Masud",
        "Ruma", "Salma", "Nasreen", "Rehana", "Shireen", "Arif", "Karim", "Rahman",
        "Sultana", "Begum", "Khatun", "Akter", "Parvin", "Jesmin", "Rokeya"
    };
    
    private static final String[] LAST_NAMES = {
        "Rahman", "Islam", "Ahmed", "Khan", "Hossain", "Ali", "Uddin", "Alam",
        "Hassan", "Miah", "Sheikh", "Chowdhury", "Begum", "Khatun", "Akter",
        "Sultana", "Bibi", "Molla", "Sarkar", "Mondal", "Das", "Roy", "Saha",
        "Dey", "Chakraborty", "Banik", "Paul", "Barua", "Talukder", "Bhuiyan"
    };
    
    private static final String[] DEPARTMENTS = {
        "Human Resources", "Information Technology", "Finance", "Marketing",
        "Operations", "Sales", "Research & Development", "Customer Service",
        "Administration", "Quality Assurance", "Textile & Garments", "Agriculture"
    };
    
    private static final String[] POSITIONS = {
        "Manager", "Senior Developer", "Junior Developer", "Analyst", "Specialist",
        "Coordinator", "Assistant", "Director", "Supervisor", "Representative",
        "Consultant", "Administrator", "Engineer", "Technician", "Associate"
    };
    
    private static final String[] DOMAINS = {
        "grameenphone.com", "robi.com.bd", "banglalink.com.bd", "teletalk.com.bd", "dhaka.edu.bd"
    };
    
    private Random random = new Random();
    
    /**
     * Generate a single random employee
     */
    public Employee generateRandomEmployee() {
        Employee employee = new Employee();
        
        // Generate basic information
        String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
        String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
        
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(firstName.toLowerCase() + "." + lastName.toLowerCase() + 
                         "@" + DOMAINS[random.nextInt(DOMAINS.length)]);
        
        // Generate phone number (Bangladesh format)
        employee.setPhoneNumber(String.format("+880 1%d %03d %04d", 
            random.nextInt(9) + 1, random.nextInt(900) + 100, random.nextInt(10000)));
        
        // Generate Bangladeshi address
        String[] areas = {"Dhanmondi", "Gulshan", "Banani", "Uttara", "Mirpur", "Mohammadpur", 
                         "Old Dhaka", "Wari", "Ramna", "Tejgaon", "Pallabi", "Badda"};
        String[] cities = {"Dhaka", "Chittagong", "Sylhet", "Rajshahi", "Khulna", "Barisal", 
                          "Rangpur", "Mymensingh", "Comilla", "Narayanganj"};
        
        employee.setAddress(String.format("House %d, Road %d, %s, %s-%04d",
            random.nextInt(999) + 1, 
            random.nextInt(50) + 1,
            areas[random.nextInt(areas.length)],
            cities[random.nextInt(cities.length)],
            random.nextInt(9999) + 1000));
        
        // Generate dates
        LocalDate dob = LocalDate.now().minusYears(random.nextInt(40) + 22); // Age 22-62
        employee.setDateOfBirth(dob);
        
        LocalDate hireDate = LocalDate.now().minusDays(random.nextInt(3650)); // Up to 10 years ago
        employee.setHireDate(hireDate);
        
        // Generate work information
        employee.setDepartment(DEPARTMENTS[random.nextInt(DEPARTMENTS.length)]);
        employee.setPosition(POSITIONS[random.nextInt(POSITIONS.length)]);
        
        // Generate salary (30k to 150k)
        double baseSalary = 30000 + random.nextDouble() * 120000;
        employee.setBaseSalary(Math.round(baseSalary * 100.0) / 100.0);
        
        // Generate performance rating (1.0 to 5.0)
        double performance = 1.0 + random.nextDouble() * 4.0;
        employee.setCurrentMonthPerformance(Math.round(performance * 10.0) / 10.0);
        
        // Random active status (90% active)
        employee.setActive(random.nextDouble() < 0.9);
        
        return employee;
    }
    
    /**
     * Generate a list of random employees with unique IDs
     */
    public List<Employee> generateEmployees(int count) {
        List<Employee> employees = new ArrayList<>();
        Set<String> usedIds = new HashSet<>();
        
        for (int i = 0; i < count; i++) {
            Employee employee = generateRandomEmployee();
            
            // Generate unique employee ID
            String employeeId;
            do {
                employeeId = String.format("EMP%03d", random.nextInt(999) + 1);
            } while (usedIds.contains(employeeId));
            
            employee.setEmployeeId(employeeId);
            usedIds.add(employeeId);
            employees.add(employee);
        }
        
        return employees;
    }
    
    /**
     * Generate employees with specific patterns for testing
     */
    public List<Employee> generateTestScenarios() {
        List<Employee> employees = new ArrayList<>();
        
        // Scenario 1: Same department employees
        for (int i = 0; i < 5; i++) {
            Employee emp = generateRandomEmployee();
            emp.setEmployeeId(String.format("IT%03d", i + 1));
            emp.setDepartment("Information Technology");
            emp.setPosition(i < 2 ? "Senior Developer" : "Junior Developer");
            employees.add(emp);
        }
        
        // Scenario 2: Performance range testing
        for (int i = 0; i < 5; i++) {
            Employee emp = generateRandomEmployee();
            emp.setEmployeeId(String.format("HR%03d", i + 1));
            emp.setDepartment("Human Resources");
            emp.setCurrentMonthPerformance(1.0 + i); // 1.0, 2.0, 3.0, 4.0, 5.0
            employees.add(emp);
        }
        
        // Scenario 3: Salary range testing
        double[] salaries = {35000, 50000, 75000, 100000, 125000};
        for (int i = 0; i < 5; i++) {
            Employee emp = generateRandomEmployee();
            emp.setEmployeeId(String.format("FIN%03d", i + 1));
            emp.setDepartment("Finance");
            emp.setBaseSalary(salaries[i]);
            employees.add(emp);
        }
        
        // Scenario 4: Name testing (for search algorithms)
        String[] testNames = {"Alice Johnson", "Bob Smith", "Charlie Brown", "Diana Prince", "Eve Adams"};
        for (int i = 0; i < testNames.length; i++) {
            Employee emp = generateRandomEmployee();
            String[] nameParts = testNames[i].split(" ");
            emp.setEmployeeId(String.format("TST%03d", i + 1));
            emp.setFirstName(nameParts[0]);
            emp.setLastName(nameParts[1]);
            emp.setEmail(nameParts[0].toLowerCase() + "." + nameParts[1].toLowerCase() + "@test.com");
            employees.add(emp);
        }
        
        return employees;
    }
    
    /**
     * Populate EmployeeManager with test data
     */
    public void populateEmployeeManager(EmployeeManager manager, int count) {
        List<Employee> employees = generateEmployees(count);
        
        for (Employee emp : employees) {
            manager.addEmployee(emp);
        }
        
        System.out.println("Generated " + count + " test employees.");
    }
    
    /**
     * Create performance test data of different sizes
     */
    public Map<String, List<Employee>> createPerformanceTestData() {
        Map<String, List<Employee>> testSets = new HashMap<>();
        
        // Small dataset
        testSets.put("Small (100)", generateEmployees(100));
        
        // Medium dataset
        testSets.put("Medium (1000)", generateEmployees(1000));
        
        // Large dataset
        testSets.put("Large (5000)", generateEmployees(5000));
        
        // Very large dataset (if system can handle it)
        testSets.put("Very Large (10000)", generateEmployees(10000));
        
        return testSets;
    }
    
    /**
     * Generate employees with specific sorting patterns
     */
    public List<Employee> generateSortingTestData() {
        List<Employee> employees = new ArrayList<>();
        
        // Pre-sorted data (best case for some algorithms)
        for (int i = 1; i <= 50; i++) {
            Employee emp = generateRandomEmployee();
            emp.setEmployeeId(String.format("SRT%03d", i));
            emp.setBaseSalary(30000 + i * 1000); // Sorted salaries
            employees.add(emp);
        }
        
        // Reverse sorted data (worst case for some algorithms)
        for (int i = 50; i >= 1; i--) {
            Employee emp = generateRandomEmployee();
            emp.setEmployeeId(String.format("REV%03d", 51 - i));
            emp.setCurrentMonthPerformance(1.0 + (i - 1) * 0.08); // Reverse sorted performance
            employees.add(emp);
        }
        
        // Random data
        employees.addAll(generateEmployees(100));
        
        return employees;
    }
    
    /**
     * Generate employees with duplicate data for testing edge cases
     */
    public List<Employee> generateDuplicateTestData() {
        List<Employee> employees = new ArrayList<>();
        
        // Create base employee
        Employee baseEmployee = generateRandomEmployee();
        baseEmployee.setEmployeeId("DUP001");
        baseEmployee.setFirstName("John");
        baseEmployee.setLastName("Duplicate");
        baseEmployee.setDepartment("Testing");
        
        employees.add(baseEmployee);
        
        // Create similar employees with slight variations
        for (int i = 2; i <= 10; i++) {
            Employee similar = new Employee();
            similar.setEmployeeId(String.format("DUP%03d", i));
            similar.setFirstName("John"); // Same first name
            similar.setLastName("Duplicate" + i); // Slightly different last name
            similar.setDepartment("Testing"); // Same department
            similar.setEmail("john.duplicate" + i + "@test.com");
            similar.setPhoneNumber(baseEmployee.getPhoneNumber());
            similar.setAddress(baseEmployee.getAddress());
            similar.setDateOfBirth(baseEmployee.getDateOfBirth());
            similar.setHireDate(baseEmployee.getHireDate());
            similar.setPosition(baseEmployee.getPosition());
            similar.setBaseSalary(baseEmployee.getBaseSalary());
            similar.setCurrentMonthPerformance(baseEmployee.getCurrentMonthPerformance());
            similar.setActive(true);
            
            employees.add(similar);
        }
        
        return employees;
    }
    
    /**
     * Display test data statistics
     */
    public void displayTestDataStatistics(List<Employee> employees) {
        System.out.println("\n=== TEST DATA STATISTICS ===");
        System.out.println("Total Employees: " + employees.size());
        
        // Department breakdown
        Map<String, Long> deptCount = new HashMap<>();
        for (Employee emp : employees) {
            deptCount.merge(emp.getDepartment(), 1L, Long::sum);
        }
        
        System.out.println("\nDepartment Breakdown:");
        deptCount.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .forEach(entry -> System.out.printf("  %s: %d employees%n", entry.getKey(), entry.getValue()));
        
        // Salary statistics
        DoubleSummaryStatistics salaryStats = employees.stream()
            .mapToDouble(Employee::getBaseSalary)
            .summaryStatistics();
        
        System.out.println("\nSalary Statistics:");
        System.out.printf("  Average: $%.2f%n", salaryStats.getAverage());
        System.out.printf("  Minimum: $%.2f%n", salaryStats.getMin());
        System.out.printf("  Maximum: $%.2f%n", salaryStats.getMax());
        
        // Performance statistics
        DoubleSummaryStatistics perfStats = employees.stream()
            .mapToDouble(Employee::getCurrentMonthPerformance)
            .summaryStatistics();
        
        System.out.println("\nPerformance Statistics:");
        System.out.printf("  Average: %.2f/5.0%n", perfStats.getAverage());
        System.out.printf("  Minimum: %.2f/5.0%n", perfStats.getMin());
        System.out.printf("  Maximum: %.2f/5.0%n", perfStats.getMax());
        
        System.out.println("=============================\n");
    }
    
    /**
     * Create a test CSV file with specified number of employees
     */
    public void createTestCSV(String filePath, int count) {
        List<Employee> employees = generateEmployees(count);
        
        try {
            // Create directory if it doesn't exist
            java.nio.file.Path path = java.nio.file.Paths.get(filePath);
            java.nio.file.Files.createDirectories(path.getParent());
            
            // Write CSV file
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(filePath))) {
                // Write header
                writer.println("employeeId,firstName,lastName,email,phoneNumber,address,dateOfBirth,hireDate,department,position,baseSalary,currentMonthPerformance,currentMonthlySalary,isActive");
                
                // Write employee data
                for (Employee emp : employees) {
                    writer.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%s,%s,\"%s\",\"%s\",%.2f,%.1f,%.2f,%s%n",
                        emp.getEmployeeId(),
                        emp.getFirstName(),
                        emp.getLastName(),
                        emp.getEmail(),
                        emp.getPhoneNumber(),
                        emp.getAddress(),
                        emp.getDateOfBirth(),
                        emp.getHireDate(),
                        emp.getDepartment(),
                        emp.getPosition(),
                        emp.getBaseSalary(),
                        emp.getCurrentMonthPerformance(),
                        emp.getCurrentMonthlySalary(),
                        emp.isActive()
                    );
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error creating CSV file: " + e.getMessage(), e);
        }
    }
    
    /**
     * Display a formatted list of employees
     */
    public void displayEmployeeList(String title, List<Employee> employees) {
        System.out.println("=============================");
        System.out.println(title.toUpperCase());
        System.out.println("=============================");
        
        if (employees.isEmpty()) {
            System.out.println("No employees to display.");
            return;
        }
        
        System.out.printf("%-8s %-20s %-25s %-15s %-12s%n", 
            "ID", "Name", "Department", "Position", "Salary");
        System.out.println("-".repeat(85));
        
        for (Employee emp : employees) {
            System.out.printf("%-8s %-20s %-25s %-15s $%-10.2f%n",
                emp.getEmployeeId(),
                emp.getFullName(),
                emp.getDepartment(),
                emp.getPosition(),
                emp.getCurrentMonthlySalary()
            );
        }
        
        // Statistics for the list
        java.util.DoubleSummaryStatistics salaryStats = employees.stream()
            .mapToDouble(Employee::getBaseSalary)
            .summaryStatistics();
        
        System.out.println("-".repeat(85));
        System.out.printf("Total Employees: %d | Avg Salary: $%.2f | Range: $%.2f - $%.2f%n",
            employees.size(),
            salaryStats.getAverage(),
            salaryStats.getMin(),
            salaryStats.getMax()
        );
        System.out.println("=============================\n");
    }
    
    /**
     * Main method to run TestDataGenerator standalone
     */
    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("BANGLADESH EMPLOYEE MANAGEMENT SYSTEM - TEST DATA GENERATOR");
        System.out.println("================================================================================");
        
        TestDataGenerator generator = new TestDataGenerator();
        
        // Generate sample employees
        System.out.println("Generating 10 sample Bangladeshi employees...\n");
        List<Employee> employees = generator.generateEmployees(10);
        
        // Display generated employees
        generator.displayEmployeeList("Generated Bangladeshi Employees", employees);
        
        // Generate test scenarios
        System.out.println("Generating test scenario employees...\n");
        List<Employee> scenarioEmployees = generator.generateTestScenarios();
        generator.displayEmployeeList("Test Scenario Employees", scenarioEmployees);
        
        // Create test CSV file
        try {
            generator.createTestCSV("data/bangladeshi_test_data.csv", 20);
            System.out.println("✅ Created CSV file: data/bangladeshi_test_data.csv with 20 employees");
        } catch (Exception e) {
            System.out.println("❌ Error creating CSV: " + e.getMessage());
        }
        
        System.out.println("\n🎉 Test data generation completed!");
        System.out.println("📁 Files created:");
        System.out.println("   - data/bangladeshi_test_data.csv");
        System.out.println("\n🔧 You can now use this data to test the Employee Management System.");
    }
}

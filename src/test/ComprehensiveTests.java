package test;

import model.Employee;
import model.EmployeeManager;
import utils.SortingAlgorithms;
import utils.SearchingAlgorithms;
import java.util.*;

/**
 * ComprehensiveTests provides extensive testing for the Employee Management System
 * Tests all major functionality including CRUD operations, sorting, searching, and performance
 * 
 * @author Saad
 * @version 1.0
 */
public class ComprehensiveTests {
    
    private TestDataGenerator dataGenerator;
    private EmployeeManager employeeManager;
    private int testsPassed = 0;
    private int testsTotal = 0;
    
    public ComprehensiveTests() {
        this.dataGenerator = new TestDataGenerator();
    }
    
    /**
     * Run all tests
     */
    public void runAllTests() {
        System.out.println("=".repeat(80));
        System.out.println("EMPLOYEE MANAGEMENT SYSTEM - COMPREHENSIVE TESTING");
        System.out.println("=".repeat(80));
        
        // Basic functionality tests
        testEmployeeModel();
        testEmployeeManager();
        testFileOperations();
        
        // Algorithm tests
        testSortingAlgorithms();
        testSearchingAlgorithms();
        
        // Performance tests
        testPerformance();
        
        // Edge case tests
        testEdgeCases();
        
        // Display final results
        displayTestResults();
    }
    
    /**
     * Test Employee model functionality
     */
    private void testEmployeeModel() {
        System.out.println("\n--- TESTING EMPLOYEE MODEL ---");
        
        // Test 1: Employee creation and validation
        testSection("Employee Creation and Validation", () -> {
            Employee emp = new Employee();
            emp.setEmployeeId("EMP001");
            emp.setFirstName("John");
            emp.setLastName("Doe");
            emp.setEmail("john.doe@company.com");
            emp.setBaseSalary(50000);
            
            assertTrue("Employee should be valid", emp.isValid());
            assertEquals("Full name should be correct", "John Doe", emp.getFullName());
            assertEquals("Employee ID should be correct", "EMP001", emp.getEmployeeId());
        });
        
        // Test 2: Performance rating calculation
        testSection("Performance Rating Calculation", () -> {
            Employee emp = dataGenerator.generateRandomEmployee();
            emp.setEmployeeId("TST001");
            
            emp.setCurrentMonthPerformance(4.8);
            assertEquals("Performance rating should be Excellent", "Excellent", emp.getPerformanceRating());
            
            emp.setCurrentMonthPerformance(3.7);
            assertEquals("Performance rating should be Good", "Good", emp.getPerformanceRating());
            
            emp.setCurrentMonthPerformance(2.5);
            assertEquals("Performance rating should be Average", "Average", emp.getPerformanceRating());
        });
        
        // Test 3: Salary calculation based on performance
        testSection("Salary Calculation Based on Performance", () -> {
            Employee emp = new Employee();
            emp.setEmployeeId("SAL001");
            emp.setFirstName("Test");
            emp.setLastName("User");
            emp.setEmail("test@test.com");
            emp.setBaseSalary(50000);
            
            emp.setCurrentMonthPerformance(5.0); // Excellent
            assertTrue("Salary should increase with excellent performance", 
                emp.getCurrentMonthlySalary() > emp.getBaseSalary());
            
            emp.setCurrentMonthPerformance(1.0); // Poor
            assertTrue("Salary should decrease with poor performance", 
                emp.getCurrentMonthlySalary() < emp.getBaseSalary());
        });
    }
    
    /**
     * Test EmployeeManager functionality
     */
    private void testEmployeeManager() {
        System.out.println("\n--- TESTING EMPLOYEE MANAGER ---");
        
        // Create a fresh manager for testing
        EmployeeManager testManager = new EmployeeManager();
        testManager.setAutoSave(false); // Disable auto-save for testing
        
        // Test 1: Add employees
        testSection("Add Employees", () -> {
            List<Employee> testEmployees = dataGenerator.generateEmployees(10);
            
            for (Employee emp : testEmployees) {
                assertTrue("Employee should be added successfully", testManager.addEmployee(emp));
            }
            
            assertEquals("Manager should contain 10 employees", 10, testManager.getEmployeeCount());
        });
        
        // Test 2: Find employee by ID
        testSection("Find Employee by ID", () -> {
            Employee testEmp = dataGenerator.generateRandomEmployee();
            testEmp.setEmployeeId("FIND001");
            testManager.addEmployee(testEmp);
            
            Employee found = testManager.findEmployeeById("FIND001");
            assertNotNull("Employee should be found", found);
            assertEquals("Found employee should have correct ID", "FIND001", found.getEmployeeId());
            
            Employee notFound = testManager.findEmployeeById("NOTEXIST");
            assertNull("Non-existent employee should not be found", notFound);
        });
        
        // Test 3: Update employee
        testSection("Update Employee", () -> {
            Employee original = testManager.findEmployeeById("FIND001");
            assertNotNull("Original employee should exist", original);
            
            original.setFirstName("Updated");
            original.setLastName("Name");
            
            assertTrue("Employee should be updated successfully", testManager.updateEmployee(original));
            
            Employee updated = testManager.findEmployeeById("FIND001");
            assertEquals("Updated employee should have new first name", "Updated", updated.getFirstName());
            assertEquals("Updated employee should have new last name", "Name", updated.getLastName());
        });
        
        // Test 4: Delete employee
        testSection("Delete Employee", () -> {
            int initialCount = testManager.getEmployeeCount();
            
            assertTrue("Employee should be deleted successfully", testManager.deleteEmployee("FIND001"));
            assertEquals("Employee count should decrease", initialCount - 1, testManager.getEmployeeCount());
            
            Employee deleted = testManager.findEmployeeById("FIND001");
            assertNull("Deleted employee should not be found", deleted);
        });
        
        // Test 5: Generate unique employee ID
        testSection("Generate Unique Employee ID", () -> {
            String id1 = testManager.generateNextEmployeeId();
            
            assertTrue("Generated ID should follow EMP### format", id1.matches("^EMP\\d{3}$"));
            assertTrue("Generated ID should be unique from database", testManager.isValidEmployeeId(id1));
            
            // Add employee with generated ID
            Employee emp = dataGenerator.generateRandomEmployee();
            emp.setEmployeeId(id1);
            testManager.addEmployee(emp);
            
            // Generate next ID should be different
            String id3 = testManager.generateNextEmployeeId();
            assertNotEquals("Next generated ID should be different", id1, id3);
        });
    }
    
    /**
     * Test file operations
     */
    private void testFileOperations() {
        System.out.println("\n--- TESTING FILE OPERATIONS ---");
        
        // Create test manager with sample data
        EmployeeManager fileTestManager = new EmployeeManager();
        fileTestManager.setAutoSave(false);
        
        List<Employee> testData = dataGenerator.generateEmployees(20);
        for (Employee emp : testData) {
            fileTestManager.addEmployee(emp);
        }
        
        // Test 1: Save and load binary data
        testSection("Save and Load Binary Data", () -> {
            assertTrue("Data should be saved successfully", fileTestManager.saveEmployees());
            
            EmployeeManager loadedManager = new EmployeeManager();
            loadedManager.loadEmployees();
            
            assertEquals("Loaded data should have same employee count", 
                fileTestManager.getEmployeeCount(), loadedManager.getEmployeeCount());
        });
        
        // Test 2: CSV export and import
        testSection("CSV Export and Import", () -> {
            String csvPath = "data/test_export.csv";
            
            assertTrue("CSV export should be successful", fileTestManager.exportToCSV(csvPath));
            
            EmployeeManager csvManager = new EmployeeManager();
            csvManager.setAutoSave(false);
            
            int imported = csvManager.importFromCSV(csvPath, true);
            assertTrue("Some employees should be imported", imported > 0);
            assertEquals("Imported count should match original", 
                fileTestManager.getEmployeeCount(), imported);
        });
        
        // Test 3: Report generation
        testSection("Report Generation", () -> {
            String reportPath = "data/test_report.txt";
            assertTrue("Report should be generated successfully", 
                fileTestManager.exportReport(reportPath));
        });
    }
    
    /**
     * Test sorting algorithms
     */
    private void testSortingAlgorithms() {
        System.out.println("\n--- TESTING SORTING ALGORITHMS ---");
        
        List<Employee> testData = dataGenerator.generateSortingTestData();
        
        // Test each sorting algorithm
        String[] algorithms = {"quicksort", "mergesort", "heapsort", "bubblesort", "timsort"};
        SortingAlgorithms.SortCriteria[] criteria = {
            SortingAlgorithms.SortCriteria.EMPLOYEE_ID,
            SortingAlgorithms.SortCriteria.SALARY,
            SortingAlgorithms.SortCriteria.PERFORMANCE
        };
        
        for (String algorithm : algorithms) {
            for (SortingAlgorithms.SortCriteria criterion : criteria) {
                testSection(String.format("Sort by %s using %s", criterion, algorithm), () -> {
                    List<Employee> sortTestData = new ArrayList<>(testData);
                    
                    // Test ascending order
                    SortingAlgorithms.quickSort(sortTestData, criterion, true); // Use quicksort as reference
                    List<Employee> reference = new ArrayList<>(sortTestData);
                    
                    // Test the actual algorithm
                    sortTestData = new ArrayList<>(testData);
                    switch (algorithm) {
                        case "quicksort":
                            SortingAlgorithms.quickSort(sortTestData, criterion, true);
                            break;
                        case "mergesort":
                            SortingAlgorithms.mergeSort(sortTestData, criterion, true);
                            break;
                        case "heapsort":
                            SortingAlgorithms.heapSort(sortTestData, criterion, true);
                            break;
                        case "bubblesort":
                            SortingAlgorithms.bubbleSort(sortTestData, criterion, true);
                            break;
                        case "timsort":
                            SortingAlgorithms.timSort(sortTestData, criterion, true);
                            break;
                    }
                    
                    // Verify sorting is correct by comparing with reference
                    assertTrue("Data should be sorted correctly", 
                        isSortedCorrectly(sortTestData, reference, criterion));
                });
            }
        }
    }
    
    /**
     * Test searching algorithms
     */
    private void testSearchingAlgorithms() {
        System.out.println("\n--- TESTING SEARCHING ALGORITHMS ---");
        
        // Create test data with known values
        List<Employee> searchTestData = dataGenerator.generateTestScenarios();
        EmployeeManager searchManager = new EmployeeManager();
        searchManager.setAutoSave(false);
        
        for (Employee emp : searchTestData) {
            searchManager.addEmployee(emp);
        }
        
        // Test 1: Linear search
        testSection("Linear Search", () -> {
            List<Employee> results = searchManager.searchEmployees("Alice", "firstName", "linear");
            assertTrue("Should find Alice", results.size() > 0);
            assertTrue("Result should contain Alice", 
                results.stream().anyMatch(emp -> emp.getFirstName().equals("Alice")));
        });
        
        // Test 2: Hash search
        testSection("Hash Search for Employee ID", () -> {
            List<Employee> results = searchManager.searchEmployees("TST001", "employeeId", "hash");
            assertEquals("Should find exactly one employee", 1, results.size());
            assertEquals("Should find correct employee", "TST001", results.get(0).getEmployeeId());
        });
        
        // Test 3: Fuzzy search
        testSection("Fuzzy Search", () -> {
            List<Employee> results = searchManager.searchEmployees("Jon", "firstName", "fuzzy");
            assertTrue("Fuzzy search should find similar names", results.size() > 0);
        });
        
        // Test 4: Range search
        testSection("Range Search", () -> {
            List<Employee> salaryResults = searchManager.rangeSearch("salary", 40000, 80000);
            assertTrue("Should find employees in salary range", salaryResults.size() > 0);
            
            for (Employee emp : salaryResults) {
                double salary = emp.getCurrentMonthlySalary();
                assertTrue("Employee salary should be in range", 
                    salary >= 40000 && salary <= 80000);
            }
        });
        
        // Test 5: Advanced search
        testSection("Advanced Search", () -> {
            Map<String, String> criteria = new HashMap<>();
            criteria.put("department", "Information Technology");
            criteria.put("position", "Developer");
            
            List<Employee> results = searchManager.advancedSearch(criteria);
            for (Employee emp : results) {
                assertTrue("Employee should match department criteria", 
                    emp.getDepartment().contains("Information Technology"));
                assertTrue("Employee should match position criteria", 
                    emp.getPosition().contains("Developer"));
            }
        });
    }
    
    /**
     * Test performance of algorithms
     */
    private void testPerformance() {
        System.out.println("\n--- TESTING ALGORITHM PERFORMANCE ---");
        
        Map<String, List<Employee>> testSets = dataGenerator.createPerformanceTestData();
        
        for (Map.Entry<String, List<Employee>> entry : testSets.entrySet()) {
            String datasetName = entry.getKey();
            List<Employee> dataset = entry.getValue();
            
            if (dataset.size() > 5000) {
                System.out.println("Skipping very large dataset for automated testing: " + datasetName);
                continue;
            }
            
            testSection("Performance Test - " + datasetName, () -> {
                System.out.printf("Testing with %d employees...%n", dataset.size());
                
                // Test sorting performance
                Map<String, Long> sortResults = SortingAlgorithms.performanceTest(
                    dataset, SortingAlgorithms.SortCriteria.EMPLOYEE_ID);
                
                System.out.println("Sorting Performance (nanoseconds):");
                sortResults.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue())
                    .forEach(result -> System.out.printf("  %-12s: %,d ns%n", 
                        result.getKey(), result.getValue()));
                
                // Test searching performance
                String searchTerm = dataset.get(0).getFirstName();
                Map<String, Long> searchResults = SearchingAlgorithms.performanceTest(dataset, searchTerm);
                
                System.out.println("Searching Performance (nanoseconds):");
                searchResults.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue())
                    .forEach(result -> System.out.printf("  %-15s: %,d ns%n", 
                        result.getKey(), result.getValue()));
                
                // Verify that algorithms completed successfully
                assertTrue("Sorting tests should complete", sortResults.size() > 0);
                assertTrue("Search tests should complete", searchResults.size() > 0);
            });
        }
    }
    
    /**
     * Test edge cases and error handling
     */
    private void testEdgeCases() {
        System.out.println("\n--- TESTING EDGE CASES ---");
        
        EmployeeManager edgeTestManager = new EmployeeManager();
        edgeTestManager.setAutoSave(false);
        
        // Test 1: Invalid employee data
        testSection("Invalid Employee Data Handling", () -> {
            Employee invalidEmp = new Employee();
            // Don't set required fields
            
            assertFalse("Invalid employee should not be added", edgeTestManager.addEmployee(invalidEmp));
            assertEquals("Employee count should remain 0", 0, edgeTestManager.getEmployeeCount());
        });
        
        // Test 2: Duplicate employee IDs
        testSection("Duplicate Employee ID Handling", () -> {
            Employee emp1 = dataGenerator.generateRandomEmployee();
            emp1.setEmployeeId("DUP001");
            
            Employee emp2 = dataGenerator.generateRandomEmployee();
            emp2.setEmployeeId("DUP001"); // Same ID
            
            assertTrue("First employee should be added", edgeTestManager.addEmployee(emp1));
            assertFalse("Duplicate employee should not be added", edgeTestManager.addEmployee(emp2));
            assertEquals("Only one employee should exist", 1, edgeTestManager.getEmployeeCount());
        });
        
        // Test 3: Empty search operations
        testSection("Empty Search Operations", () -> {
            List<Employee> emptyResults = edgeTestManager.searchEmployees("", "firstName", "linear");
            assertEquals("Empty search should return all employees", 
                edgeTestManager.getEmployeeCount(), emptyResults.size());
            
            List<Employee> noResults = edgeTestManager.searchEmployees("NONEXISTENT", "firstName", "linear");
            assertEquals("Search for non-existent data should return empty list", 0, noResults.size());
        });
        
        // Test 4: Sorting empty or single-element lists
        testSection("Sorting Edge Cases", () -> {
            List<Employee> emptyList = new ArrayList<>();
            SortingAlgorithms.quickSort(emptyList, SortingAlgorithms.SortCriteria.EMPLOYEE_ID, true);
            assertEquals("Empty list should remain empty after sorting", 0, emptyList.size());
            
            List<Employee> singleList = Arrays.asList(dataGenerator.generateRandomEmployee());
            singleList.get(0).setEmployeeId("SINGLE001");
            SortingAlgorithms.quickSort(singleList, SortingAlgorithms.SortCriteria.EMPLOYEE_ID, true);
            assertEquals("Single element list should remain unchanged", 1, singleList.size());
        });
        
        // Test 5: Performance boundaries
        testSection("Performance Rating Boundaries", () -> {
            Employee boundaryEmp = dataGenerator.generateRandomEmployee();
            boundaryEmp.setEmployeeId("BOUND001");
            
            // Test boundary values
            boundaryEmp.setCurrentMonthPerformance(1.0);
            assertTrue("Minimum performance should be valid", 
                Math.abs(boundaryEmp.getCurrentMonthPerformance() - 1.0) < 0.01);
            
            boundaryEmp.setCurrentMonthPerformance(5.0);
            assertTrue("Maximum performance should be valid", 
                Math.abs(boundaryEmp.getCurrentMonthPerformance() - 5.0) < 0.01);
            
            // Test invalid values (should be handled gracefully)
            boundaryEmp.setCurrentMonthPerformance(0.5); // Below minimum
            boundaryEmp.setCurrentMonthPerformance(5.5); // Above maximum
            // System should handle these gracefully without crashing
        });
    }
    
    // Helper methods for testing
    
    private void testSection(String sectionName, Runnable test) {
        testsTotal++;
        System.out.printf("Testing: %s... ", sectionName);
        
        try {
            test.run();
            testsPassed++;
            System.out.println("PASSED");
        } catch (AssertionError e) {
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void assertTrue(String message, boolean condition) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
    
    private void assertFalse(String message, boolean condition) {
        if (condition) {
            throw new AssertionError(message);
        }
    }
    
    private void assertEquals(String message, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(String.format("%s: expected <%s> but was <%s>", 
                message, expected, actual));
        }
    }
    
    private void assertNotEquals(String message, Object unexpected, Object actual) {
        if (Objects.equals(unexpected, actual)) {
            throw new AssertionError(String.format("%s: values should not be equal <%s>", 
                message, actual));
        }
    }
    
    private void assertNotNull(String message, Object object) {
        if (object == null) {
            throw new AssertionError(message + ": object was null");
        }
    }
    
    private void assertNull(String message, Object object) {
        if (object != null) {
            throw new AssertionError(message + ": expected null but was " + object);
        }
    }
    
    private boolean isSortedCorrectly(List<Employee> sorted, List<Employee> reference, 
                                     SortingAlgorithms.SortCriteria criteria) {
        if (sorted.size() != reference.size()) return false;
        
        for (int i = 0; i < sorted.size(); i++) {
            if (!sorted.get(i).getEmployeeId().equals(reference.get(i).getEmployeeId())) {
                return false;
            }
        }
        return true;
    }
    
    private void displayTestResults() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("TEST RESULTS SUMMARY");
        System.out.println("=".repeat(80));
        System.out.printf("Tests Passed: %d / %d%n", testsPassed, testsTotal);
        System.out.printf("Success Rate: %.1f%%%n", (testsPassed * 100.0 / testsTotal));
        
        if (testsPassed == testsTotal) {
            System.out.println("🎉 ALL TESTS PASSED! The Employee Management System is working correctly.");
        } else {
            System.out.println("⚠️  Some tests failed. Please review the implementation.");
        }
        
        System.out.println("=".repeat(80));
    }
    
    /**
     * Main method to run tests standalone
     */
    public static void main(String[] args) {
        ComprehensiveTests tests = new ComprehensiveTests();
        tests.runAllTests();
    }
}

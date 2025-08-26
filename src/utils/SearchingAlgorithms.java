package utils;

import model.Employee;
import java.util.*;
import java.util.stream.Collectors;

/**
 * SearchingAlgorithms class provides various searching algorithms for Employee objects
 * Implements different search strategies with complexity analysis
 * 
 * @author Saad
 * @version 1.0
 */
public class SearchingAlgorithms {
    
    /**
     * Linear Search implementation
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     * 
     * @param employees List of employees to search
     * @param searchTerm Search term
     * @param searchField Field to search in
     * @return List of matching employees
     */
    public static List<Employee> linearSearch(List<Employee> employees, String searchTerm, String searchField) {
        List<Employee> results = new ArrayList<>();
        String lowerSearchTerm = searchTerm.toLowerCase();
        
        for (Employee employee : employees) {
            if (matches(employee, lowerSearchTerm, searchField)) {
                results.add(employee);
            }
        }
        
        return results;
    }
    
    /**
     * Binary Search implementation (requires sorted list)
     * Time Complexity: O(log n)
     * Space Complexity: O(1)
     * 
     * @param employees Sorted list of employees
     * @param searchTerm Search term
     * @param searchField Field to search in
     * @return Employee if found, null otherwise
     */
    public static Employee binarySearch(List<Employee> employees, String searchTerm, String searchField) {
        if (!searchField.equals("employeeId")) {
            throw new IllegalArgumentException("Binary search only supported for employeeId on sorted lists");
        }
        
        int left = 0;
        int right = employees.size() - 1;
        
        while (left <= right) {
            int mid = left + (right - left) / 2;
            Employee midEmployee = employees.get(mid);
            int comparison = midEmployee.getEmployeeId().compareToIgnoreCase(searchTerm);
            
            if (comparison == 0) {
                return midEmployee;
            } else if (comparison < 0) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        
        return null; // Not found
    }
    
    /**
     * Hash-based search using HashMap
     * Time Complexity: O(1) average case, O(n) worst case
     * Space Complexity: O(n)
     * 
     * @param employees List of employees
     * @param searchTerm Search term
     * @return Employee if found, null otherwise
     */
    public static Employee hashSearch(List<Employee> employees, String employeeId) {
        Map<String, Employee> employeeMap = employees.stream()
            .collect(Collectors.toMap(Employee::getEmployeeId, emp -> emp, (existing, replacement) -> existing));
        
        return employeeMap.get(employeeId);
    }
    
    /**
     * Advanced search with multiple criteria
     * Time Complexity: O(n)
     * Space Complexity: O(m) where m is the number of results
     * 
     * @param employees List of employees to search
     * @param criteria Search criteria map
     * @return List of matching employees
     */
    public static List<Employee> advancedSearch(List<Employee> employees, Map<String, String> criteria) {
        return employees.stream()
            .filter(employee -> matchesAllCriteria(employee, criteria))
            .collect(Collectors.toList());
    }
    
    /**
     * Fuzzy search implementation using Levenshtein distance
     * Time Complexity: O(n * m * k) where m is string length, k is threshold
     * Space Complexity: O(m * k)
     * 
     * @param employees List of employees to search
     * @param searchTerm Search term
     * @param searchField Field to search in
     * @param threshold Maximum edit distance
     * @return List of matching employees
     */
    public static List<Employee> fuzzySearch(List<Employee> employees, String searchTerm, 
                                           String searchField, int threshold) {
        List<Employee> results = new ArrayList<>();
        
        for (Employee employee : employees) {
            String fieldValue = getFieldValue(employee, searchField);
            if (fieldValue != null && levenshteinDistance(searchTerm.toLowerCase(), 
                                                        fieldValue.toLowerCase()) <= threshold) {
                results.add(employee);
            }
        }
        
        return results;
    }
    
    /**
     * Range search for numeric fields
     * Time Complexity: O(n)
     * Space Complexity: O(m) where m is the number of results
     * 
     * @param employees List of employees to search
     * @param field Field to search in (salary or performance)
     * @param minValue Minimum value
     * @param maxValue Maximum value
     * @return List of matching employees
     */
    public static List<Employee> rangeSearch(List<Employee> employees, String field, 
                                           double minValue, double maxValue) {
        return employees.stream()
            .filter(employee -> {
                double value = getNumericFieldValue(employee, field);
                return value >= minValue && value <= maxValue;
            })
            .collect(Collectors.toList());
    }
    
    /**
     * Search by department with auto-complete suggestions
     * Time Complexity: O(n)
     * Space Complexity: O(k) where k is unique departments
     * 
     * @param employees List of employees
     * @param partialDepartment Partial department name
     * @return List of department suggestions
     */
    public static List<String> getDepartmentSuggestions(List<Employee> employees, String partialDepartment) {
        return employees.stream()
            .map(Employee::getDepartment)
            .distinct()
            .filter(dept -> dept.toLowerCase().contains(partialDepartment.toLowerCase()))
            .sorted()
            .collect(Collectors.toList());
    }
    
    /**
     * Multi-threaded search for large datasets
     * Time Complexity: O(n/p) where p is number of threads
     * Space Complexity: O(m) where m is the number of results
     * 
     * @param employees List of employees to search
     * @param searchTerm Search term
     * @param searchField Field to search in
     * @return List of matching employees
     */
    public static List<Employee> parallelSearch(List<Employee> employees, String searchTerm, String searchField) {
        return employees.parallelStream()
            .filter(employee -> matches(employee, searchTerm.toLowerCase(), searchField))
            .collect(Collectors.toList());
    }
    
    /**
     * Helper method to check if employee matches search criteria
     */
    private static boolean matches(Employee employee, String searchTerm, String searchField) {
        String fieldValue = getFieldValue(employee, searchField);
        return fieldValue != null && fieldValue.toLowerCase().contains(searchTerm);
    }
    
    /**
     * Helper method to check if employee matches all search criteria
     */
    private static boolean matchesAllCriteria(Employee employee, Map<String, String> criteria) {
        for (Map.Entry<String, String> criterion : criteria.entrySet()) {
            String field = criterion.getKey();
            String value = criterion.getValue().toLowerCase();
            String fieldValue = getFieldValue(employee, field);
            
            if (fieldValue == null || !fieldValue.toLowerCase().contains(value)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Helper method to get field value as string
     */
    private static String getFieldValue(Employee employee, String field) {
        switch (field.toLowerCase()) {
            case "employeeid":
                return employee.getEmployeeId();
            case "firstname":
                return employee.getFirstName();
            case "lastname":
                return employee.getLastName();
            case "fullname":
                return employee.getFullName();
            case "email":
                return employee.getEmail();
            case "phone":
                return employee.getPhoneNumber();
            case "address":
                return employee.getAddress();
            case "department":
                return employee.getDepartment();
            case "position":
                return employee.getPosition();
            case "salary":
                return String.valueOf(employee.getCurrentMonthlySalary());
            case "performance":
                return String.valueOf(employee.getCurrentMonthPerformance());
            case "status":
                return employee.isActive() ? "active" : "inactive";
            default:
                return null;
        }
    }
    
    /**
     * Helper method to get numeric field value
     */
    private static double getNumericFieldValue(Employee employee, String field) {
        switch (field.toLowerCase()) {
            case "salary":
                return employee.getCurrentMonthlySalary();
            case "performance":
                return employee.getCurrentMonthPerformance();
            case "basesalary":
                return employee.getBaseSalary();
            default:
                return 0.0;
        }
    }
    
    /**
     * Calculate Levenshtein distance between two strings
     * Time Complexity: O(m * n) where m, n are string lengths
     * Space Complexity: O(min(m, n))
     */
    private static int levenshteinDistance(String s1, String s2) {
        int[] costs = new int[s2.length() + 1];
        for (int i = 0; i <= s1.length(); i++) {
            int lastValue = i;
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) {
                    costs[j] = j;
                } else if (j > 0) {
                    int newValue = costs[j - 1];
                    if (s1.charAt(i - 1) != s2.charAt(j - 1)) {
                        newValue = Math.min(Math.min(newValue, lastValue), costs[j]) + 1;
                    }
                    costs[j - 1] = lastValue;
                    lastValue = newValue;
                }
            }
            if (i > 0) {
                costs[s2.length()] = lastValue;
            }
        }
        return costs[s2.length()];
    }
    
    /**
     * Get algorithm complexity information
     */
    public static String getComplexityInfo(String algorithm) {
        switch (algorithm.toLowerCase()) {
            case "linear":
                return "Linear Search - Time: O(n) | Space: O(1)";
            case "binary":
                return "Binary Search - Time: O(log n) | Space: O(1) | Requires sorted data";
            case "hash":
                return "Hash Search - Time: O(1) avg, O(n) worst | Space: O(n)";
            case "fuzzy":
                return "Fuzzy Search - Time: O(n * m * k) | Space: O(m * k)";
            case "range":
                return "Range Search - Time: O(n) | Space: O(m)";
            case "parallel":
                return "Parallel Search - Time: O(n/p) | Space: O(m) | p = threads";
            default:
                return "Unknown algorithm";
        }
    }
    
    /**
     * Performance testing method to compare search algorithms
     */
    public static Map<String, Long> performanceTest(List<Employee> employees, String searchTerm) {
        Map<String, Long> results = new HashMap<>();
        
        // Test Linear Search
        long startTime = System.nanoTime();
        linearSearch(employees, searchTerm, "firstName");
        results.put("LinearSearch", System.nanoTime() - startTime);
        
        // Test Hash Search (for employee ID)
        startTime = System.nanoTime();
        hashSearch(employees, searchTerm);
        results.put("HashSearch", System.nanoTime() - startTime);
        
        // Test Parallel Search
        startTime = System.nanoTime();
        parallelSearch(employees, searchTerm, "firstName");
        results.put("ParallelSearch", System.nanoTime() - startTime);
        
        return results;
    }
}

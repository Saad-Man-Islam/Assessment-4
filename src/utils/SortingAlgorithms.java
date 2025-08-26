package utils;

import model.Employee;
import java.util.*;

/**
 * SortingAlgorithms class provides various sorting algorithms for Employee objects
 * Implements different sorting strategies with complexity analysis
 * 
 * @author Saad
 * @version 1.0
 */
public class SortingAlgorithms {
    
    /**
     * Enum for different sorting criteria
     */
    public enum SortCriteria {
        EMPLOYEE_ID, FIRST_NAME, LAST_NAME, DEPARTMENT, POSITION, SALARY, PERFORMANCE, HIRE_DATE
    }
    
    /**
     * Quick Sort implementation for Employee objects
     * Time Complexity: O(n log n) average case, O(n²) worst case
     * Space Complexity: O(log n) for recursion stack
     * 
     * @param employees List of employees to sort
     * @param criteria Sorting criteria
     * @param ascending Sort order
     */
    public static void quickSort(List<Employee> employees, SortCriteria criteria, boolean ascending) {
        if (employees.size() <= 1) return;
        quickSortHelper(employees, 0, employees.size() - 1, criteria, ascending);
    }
    
    private static void quickSortHelper(List<Employee> employees, int low, int high, 
                                       SortCriteria criteria, boolean ascending) {
        if (low < high) {
            int pivotIndex = partition(employees, low, high, criteria, ascending);
            quickSortHelper(employees, low, pivotIndex - 1, criteria, ascending);
            quickSortHelper(employees, pivotIndex + 1, high, criteria, ascending);
        }
    }
    
    private static int partition(List<Employee> employees, int low, int high, 
                                SortCriteria criteria, boolean ascending) {
        Employee pivot = employees.get(high);
        int i = low - 1;
        
        for (int j = low; j < high; j++) {
            boolean shouldSwap = ascending ? 
                compareEmployees(employees.get(j), pivot, criteria) <= 0 :
                compareEmployees(employees.get(j), pivot, criteria) >= 0;
                
            if (shouldSwap) {
                i++;
                Collections.swap(employees, i, j);
            }
        }
        Collections.swap(employees, i + 1, high);
        return i + 1;
    }
    
    /**
     * Merge Sort implementation for Employee objects
     * Time Complexity: O(n log n) for all cases
     * Space Complexity: O(n) for temporary arrays
     * 
     * @param employees List of employees to sort
     * @param criteria Sorting criteria
     * @param ascending Sort order
     */
    public static void mergeSort(List<Employee> employees, SortCriteria criteria, boolean ascending) {
        if (employees.size() <= 1) return;
        mergeSortHelper(employees, 0, employees.size() - 1, criteria, ascending);
    }
    
    private static void mergeSortHelper(List<Employee> employees, int left, int right, 
                                       SortCriteria criteria, boolean ascending) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSortHelper(employees, left, mid, criteria, ascending);
            mergeSortHelper(employees, mid + 1, right, criteria, ascending);
            merge(employees, left, mid, right, criteria, ascending);
        }
    }
    
    private static void merge(List<Employee> employees, int left, int mid, int right, 
                             SortCriteria criteria, boolean ascending) {
        List<Employee> temp = new ArrayList<>(employees.subList(left, right + 1));
        int i = 0, j = mid - left + 1, k = left;
        
        while (i <= mid - left && j <= right - left) {
            boolean condition = ascending ? 
                compareEmployees(temp.get(i), temp.get(j), criteria) <= 0 :
                compareEmployees(temp.get(i), temp.get(j), criteria) >= 0;
                
            if (condition) {
                employees.set(k++, temp.get(i++));
            } else {
                employees.set(k++, temp.get(j++));
            }
        }
        
        while (i <= mid - left) employees.set(k++, temp.get(i++));
        while (j <= right - left) employees.set(k++, temp.get(j++));
    }
    
    /**
     * Heap Sort implementation for Employee objects
     * Time Complexity: O(n log n) for all cases
     * Space Complexity: O(1)
     * 
     * @param employees List of employees to sort
     * @param criteria Sorting criteria
     * @param ascending Sort order
     */
    public static void heapSort(List<Employee> employees, SortCriteria criteria, boolean ascending) {
        int n = employees.size();
        
        // Build max heap
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(employees, n, i, criteria, ascending);
        }
        
        // Extract elements from heap one by one
        for (int i = n - 1; i > 0; i--) {
            Collections.swap(employees, 0, i);
            heapify(employees, i, 0, criteria, ascending);
        }
    }
    
    private static void heapify(List<Employee> employees, int n, int i, 
                               SortCriteria criteria, boolean ascending) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;
        
        if (left < n) {
            boolean condition = ascending ? 
                compareEmployees(employees.get(left), employees.get(largest), criteria) > 0 :
                compareEmployees(employees.get(left), employees.get(largest), criteria) < 0;
            if (condition) largest = left;
        }
        
        if (right < n) {
            boolean condition = ascending ? 
                compareEmployees(employees.get(right), employees.get(largest), criteria) > 0 :
                compareEmployees(employees.get(right), employees.get(largest), criteria) < 0;
            if (condition) largest = right;
        }
        
        if (largest != i) {
            Collections.swap(employees, i, largest);
            heapify(employees, n, largest, criteria, ascending);
        }
    }
    
    /**
     * Bubble Sort implementation for Employee objects
     * Time Complexity: O(n²) for worst and average case, O(n) for best case
     * Space Complexity: O(1)
     * 
     * @param employees List of employees to sort
     * @param criteria Sorting criteria
     * @param ascending Sort order
     */
    public static void bubbleSort(List<Employee> employees, SortCriteria criteria, boolean ascending) {
        int n = employees.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                boolean shouldSwap = ascending ? 
                    compareEmployees(employees.get(j), employees.get(j + 1), criteria) > 0 :
                    compareEmployees(employees.get(j), employees.get(j + 1), criteria) < 0;
                    
                if (shouldSwap) {
                    Collections.swap(employees, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped) break; // Optimization: early termination if no swaps
        }
    }
    
    /**
     * Java's built-in sorting (TimSort)
     * Time Complexity: O(n log n) worst case, O(n) best case
     * Space Complexity: O(n)
     * 
     * @param employees List of employees to sort
     * @param criteria Sorting criteria
     * @param ascending Sort order
     */
    public static void timSort(List<Employee> employees, SortCriteria criteria, boolean ascending) {
        employees.sort((e1, e2) -> {
            int result = compareEmployees(e1, e2, criteria);
            return ascending ? result : -result;
        });
    }
    
    /**
     * Compare two employees based on specified criteria
     * 
     * @param e1 First employee
     * @param e2 Second employee
     * @param criteria Comparison criteria
     * @return Comparison result (-1, 0, 1)
     */
    private static int compareEmployees(Employee e1, Employee e2, SortCriteria criteria) {
        switch (criteria) {
            case EMPLOYEE_ID:
                return e1.getEmployeeId().compareTo(e2.getEmployeeId());
            case FIRST_NAME:
                return e1.getFirstName().compareTo(e2.getFirstName());
            case LAST_NAME:
                return e1.getLastName().compareTo(e2.getLastName());
            case DEPARTMENT:
                return e1.getDepartment().compareTo(e2.getDepartment());
            case POSITION:
                return e1.getPosition().compareTo(e2.getPosition());
            case SALARY:
                return Double.compare(e1.getCurrentMonthlySalary(), e2.getCurrentMonthlySalary());
            case PERFORMANCE:
                return Double.compare(e1.getCurrentMonthPerformance(), e2.getCurrentMonthPerformance());
            case HIRE_DATE:
                return e1.getHireDate().compareTo(e2.getHireDate());
            default:
                return e1.getEmployeeId().compareTo(e2.getEmployeeId());
        }
    }
    
    /**
     * Get algorithm complexity information
     * 
     * @param algorithm Algorithm name
     * @return Complexity information
     */
    public static String getComplexityInfo(String algorithm) {
        switch (algorithm.toLowerCase()) {
            case "quicksort":
                return "Quick Sort - Time: O(n log n) avg, O(n²) worst | Space: O(log n)";
            case "mergesort":
                return "Merge Sort - Time: O(n log n) all cases | Space: O(n)";
            case "heapsort":
                return "Heap Sort - Time: O(n log n) all cases | Space: O(1)";
            case "bubblesort":
                return "Bubble Sort - Time: O(n²) avg/worst, O(n) best | Space: O(1)";
            case "timsort":
                return "Tim Sort - Time: O(n log n) worst, O(n) best | Space: O(n)";
            default:
                return "Unknown algorithm";
        }
    }
    
    /**
     * Performance testing method to compare sorting algorithms
     * 
     * @param employees List of employees to test
     * @param criteria Sorting criteria
     * @return Performance results
     */
    public static Map<String, Long> performanceTest(List<Employee> employees, SortCriteria criteria) {
        Map<String, Long> results = new HashMap<>();
        
        // Test Quick Sort
        List<Employee> testList = new ArrayList<>(employees);
        long startTime = System.nanoTime();
        quickSort(testList, criteria, true);
        results.put("QuickSort", System.nanoTime() - startTime);
        
        // Test Merge Sort
        testList = new ArrayList<>(employees);
        startTime = System.nanoTime();
        mergeSort(testList, criteria, true);
        results.put("MergeSort", System.nanoTime() - startTime);
        
        // Test Heap Sort
        testList = new ArrayList<>(employees);
        startTime = System.nanoTime();
        heapSort(testList, criteria, true);
        results.put("HeapSort", System.nanoTime() - startTime);
        
        // Test Tim Sort
        testList = new ArrayList<>(employees);
        startTime = System.nanoTime();
        timSort(testList, criteria, true);
        results.put("TimSort", System.nanoTime() - startTime);
        
        return results;
    }
}

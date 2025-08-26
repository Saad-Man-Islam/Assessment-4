package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Employee class representing an employee in the Employee Management System
 * Implements Serializable for file operations and Comparable for sorting
 * 
 * @author Saad
 * @version 1.0
 */
public class Employee implements Serializable, Comparable<Employee> {
    private static final long serialVersionUID = 1L;
    
    // Employee personal details
    private String employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String address;
    private LocalDate dateOfBirth;
    private LocalDate hireDate;
    private String department;
    private String position;
    private double baseSalary;
    
    // Performance and salary tracking
    private double currentMonthPerformance;
    private double currentMonthlySalary;
    private boolean isActive;
    
    /**
     * Default constructor
     */
    public Employee() {
        this.isActive = true;
        this.hireDate = LocalDate.now();
    }
    
    /**
     * Parameterized constructor
     */
    public Employee(String employeeId, String firstName, String lastName, String email, 
                   String phoneNumber, String address, LocalDate dateOfBirth, 
                   String department, String position, double baseSalary) {
        this();
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.department = department;
        this.position = position;
        this.baseSalary = baseSalary;
        this.currentMonthlySalary = baseSalary;
    }
    
    // Getters and Setters
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getFullName() { return firstName + " " + lastName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    
    public double getBaseSalary() { return baseSalary; }
    public void setBaseSalary(double baseSalary) { 
        this.baseSalary = baseSalary; 
        // Update monthly salary based on performance
        updateMonthlySalary();
    }
    
    public double getCurrentMonthPerformance() { return currentMonthPerformance; }
    public void setCurrentMonthPerformance(double performance) { 
        this.currentMonthPerformance = performance; 
        updateMonthlySalary();
    }
    
    public double getCurrentMonthlySalary() { return currentMonthlySalary; }
    public void setCurrentMonthlySalary(double currentMonthlySalary) { 
        this.currentMonthlySalary = currentMonthlySalary; 
    }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { this.isActive = active; }
    
    /**
     * Updates monthly salary based on performance rating
     * Performance rating: 1.0-5.0 scale
     * Salary adjustment: -20% to +20% based on performance
     */
    private void updateMonthlySalary() {
        if (currentMonthPerformance >= 1.0 && currentMonthPerformance <= 5.0) {
            // Performance bonus/penalty calculation
            double performanceMultiplier = 0.8 + (currentMonthPerformance - 1.0) * 0.1;
            this.currentMonthlySalary = baseSalary * performanceMultiplier;
        } else {
            this.currentMonthlySalary = baseSalary;
        }
    }
    
    /**
     * Get performance rating as a descriptive string
     */
    public String getPerformanceRating() {
        if (currentMonthPerformance >= 4.5) return "Excellent";
        else if (currentMonthPerformance >= 3.5) return "Good";
        else if (currentMonthPerformance >= 2.5) return "Average";
        else if (currentMonthPerformance >= 1.5) return "Below Average";
        else return "Poor";
    }
    
    /**
     * Validates employee data
     */
    public boolean isValid() {
        return employeeId != null && !employeeId.trim().isEmpty() &&
               firstName != null && !firstName.trim().isEmpty() &&
               lastName != null && !lastName.trim().isEmpty() &&
               email != null && email.contains("@") &&
               baseSalary > 0;
    }
    
    @Override
    public int compareTo(Employee other) {
        // Default comparison by employee ID
        return this.employeeId.compareTo(other.employeeId);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Employee employee = (Employee) obj;
        return Objects.equals(employeeId, employee.employeeId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(employeeId);
    }
    
    @Override
    public String toString() {
        return String.format("Employee{ID='%s', Name='%s %s', Department='%s', Position='%s', Salary=%.2f, Performance=%.1f, Active=%s}",
                employeeId, firstName, lastName, department, position, currentMonthlySalary, currentMonthPerformance, isActive);
    }
    
    /**
     * Returns a formatted string for display purposes
     */
    public String toDisplayString() {
        return String.format("%-10s %-15s %-15s %-20s %-15s $%-10.2f %-10s %s",
                employeeId, firstName, lastName, department, position, 
                currentMonthlySalary, getPerformanceRating(), isActive ? "Active" : "Inactive");
    }
}

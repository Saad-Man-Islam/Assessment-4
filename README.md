# Employee Management System (EMS) - Quick Start Guide

## Overview

A comprehensive Java application with dual interface support (GUI/TBI) for managing employee data with advanced sorting and searching algorithms.

## Quick Start

### 1. Compilation

```powershell
cd "k:\Saad\Assessment 4\EMS_Project\src"
javac EmployeeManagementSystem.java
```

### 2. Run Application

```powershell
java EmployeeManagementSystem
```

**Note**: The application will display startup information and prompt you to choose between GUI and Text-Based Interface.

### 3. Run Tests

```powershell
java test.ComprehensiveTests
```

### 4. Generate Test Data

```powershell
java test.TestDataGenerator
```

## Features

- **Dual Interface**: Choose between GUI or Text-Based Interface at startup
- **5 Sorting Algorithms**: QuickSort, MergeSort, HeapSort, BubbleSort, TimSort with performance comparison
- **7 Search Algorithms**: Linear, Binary, Hash, Fuzzy, Parallel, Advanced, Range search
- **Data Persistence**: Binary (.dat) and CSV format support with automatic backups
- **Bangladeshi Test Data**: Authentic employee data with local names, addresses, and contact information
- **Performance Testing**: Algorithm comparison and benchmarking with detailed timing
- **Statistics & Reports**: Comprehensive analytics and formatted report generation
- **Error Handling**: Robust validation, recovery, and user-friendly error messages
- **Professional UI**: Clean Swing GUI with real-time search and sorting capabilities

## File Structure

```
src/
├── EmployeeManagementSystem.java  # Main launcher
├── model/                         # Data models and business logic
├── gui/                          # Graphical user interface
├── tbi/                          # Text-based interface
├── utils/                        # Algorithms and utilities
└── test/                         # Testing framework
```

## Key Classes

- `Employee`: Core data model with validation and salary calculations
- `EmployeeManager`: Business logic facade with CRUD operations and statistics
- `SortingAlgorithms`: All sorting implementations with performance testing
- `SearchingAlgorithms`: All search implementations including advanced algorithms
- `MainGUI`: Professional Swing interface with dialogs and real-time updates
- `TextBasedInterface`: Feature-complete console interface with formatted output
- `FileManager`: File I/O operations for binary/CSV persistence and backups
- `TestDataGenerator`: Bangladeshi employee data generator for comprehensive testing
- `ComprehensiveTests`: Full test suite covering all functionality and edge cases

## System Requirements

- **Java**: JDK 8 or higher
- **OS**: Windows, macOS, or Linux
- **Memory**: 256MB RAM minimum
- **Storage**: 50MB available space

---

**Course**: ICT711 Programming and Algorithms T125  
**Assessment**: Assessment 4 - Individual Assignment  
**Student**: Saad  
**Date**: August 2025

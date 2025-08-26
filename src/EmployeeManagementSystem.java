import model.EmployeeManager;
import gui.MainGUI;
import tbi.TextBasedInterface;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Main application launcher for the Employee Management System
 * Provides users with the choice between GUI and Text-Based Interface
 * 
 * @author Saad
 * @version 1.0
 */
public class EmployeeManagementSystem {
    
    /**
     * Main entry point of the application
     */
    public static void main(String[] args) {
        // Display application information
        displayApplicationInfo();
        
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }
        
        // Show interface selection dialog
        showInterfaceSelectionDialog();
    }
    
    /**
     * Show dialog for interface selection
     */
    private static void showInterfaceSelectionDialog() {
        // Create custom dialog
        JDialog dialog = new JDialog();
        dialog.setTitle("Employee Management System - Interface Selection");
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setModal(true);
        dialog.setResizable(false);
        
        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        
        // Create application icon
        JLabel iconLabel = new JLabel();
        iconLabel.setIcon(createApplicationIcon());
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel titleLabel = new JLabel("Employee Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        
        JLabel subtitleLabel = new JLabel("Choose your preferred interface", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
        subtitleLabel.setForeground(Color.GRAY);
        
        headerPanel.add(iconLabel, BorderLayout.NORTH);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        // Center panel with interface options
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // GUI option button
        JButton guiButton = new JButton();
        guiButton.setLayout(new BorderLayout());
        guiButton.setPreferredSize(new Dimension(300, 80));
        guiButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedBevelBorder(),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        JLabel guiLabel = new JLabel("Graphical User Interface (GUI)", SwingConstants.LEFT);
        guiLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        
        JLabel guiDesc = new JLabel("<html>Intuitive point-and-click interface with<br>tables, forms, and visual feedback</html>");
        guiDesc.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        guiDesc.setForeground(Color.DARK_GRAY);
        
        JPanel guiContent = new JPanel(new BorderLayout());
        guiContent.add(guiLabel, BorderLayout.NORTH);
        guiContent.add(guiDesc, BorderLayout.CENTER);
        
        guiButton.add(guiContent, BorderLayout.CENTER);
        guiButton.add(new JLabel("🖥️", SwingConstants.CENTER), BorderLayout.EAST);
        
        // TBI option button
        JButton tbiButton = new JButton();
        tbiButton.setLayout(new BorderLayout());
        tbiButton.setPreferredSize(new Dimension(300, 80));
        tbiButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedBevelBorder(),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        JLabel tbiLabel = new JLabel("Text-Based Interface (TBI)", SwingConstants.LEFT);
        tbiLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        
        JLabel tbiDesc = new JLabel("<html>Command-line style interface with<br>menu-driven navigation and text input</html>");
        tbiDesc.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        tbiDesc.setForeground(Color.DARK_GRAY);
        
        JPanel tbiContent = new JPanel(new BorderLayout());
        tbiContent.add(tbiLabel, BorderLayout.NORTH);
        tbiContent.add(tbiDesc, BorderLayout.CENTER);
        
        tbiButton.add(tbiContent, BorderLayout.CENTER);
        tbiButton.add(new JLabel("⌨️", SwingConstants.CENTER), BorderLayout.EAST);
        
        centerPanel.add(guiButton);
        centerPanel.add(tbiButton);
        
        // Bottom panel with additional options
        JPanel bottomPanel = new JPanel(new FlowLayout());
        
        JButton exitButton = new JButton("Exit");
        exitButton.setPreferredSize(new Dimension(80, 30));
        bottomPanel.add(exitButton);
        
        // Add event listeners
        guiButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                launchGUI();
            }
        });
        
        tbiButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                launchTBI();
            }
        });
        
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        // Assemble dialog
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }
    
    /**
     * Launch the GUI interface
     */
    private static void launchGUI() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    EmployeeManager employeeManager = new EmployeeManager();
                    new MainGUI(employeeManager);
                    System.out.println("GUI interface launched successfully.");
                } catch (Exception e) {
                    System.err.println("Error launching GUI: " + e.getMessage());
                    e.printStackTrace();
                    
                    JOptionPane.showMessageDialog(null, 
                        "Error launching GUI interface.\nFalling back to Text-Based Interface.", 
                        "Launch Error", 
                        JOptionPane.ERROR_MESSAGE);
                    
                    launchTBI();
                }
            }
        });
    }
    
    /**
     * Launch the Text-Based Interface
     */
    private static void launchTBI() {
        // Run TBI in a separate thread to avoid blocking the EDT
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    System.out.println("\nLaunching Text-Based Interface...\n");
                    EmployeeManager employeeManager = new EmployeeManager();
                    TextBasedInterface tbi = new TextBasedInterface(employeeManager);
                    tbi.start();
                } catch (Exception e) {
                    System.err.println("Error launching Text-Based Interface: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }).start();
    }
    
    /**
     * Create application icon
     */
    private static ImageIcon createApplicationIcon() {
        // Create a simple icon programmatically
        java.awt.image.BufferedImage icon = new java.awt.image.BufferedImage(48, 48, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Background circle
        g2d.setColor(new Color(70, 130, 180));
        g2d.fillOval(4, 4, 40, 40);
        
        // Employee icon (simplified person)
        g2d.setColor(Color.WHITE);
        // Head
        g2d.fillOval(18, 12, 12, 12);
        // Body
        g2d.fillRoundRect(16, 24, 16, 16, 8, 8);
        
        g2d.dispose();
        return new ImageIcon(icon);
    }
    
    /**
     * Display application information
     */
    public static void displayApplicationInfo() {
        System.out.println("=".repeat(60));
        System.out.println("    EMPLOYEE MANAGEMENT SYSTEM");
        System.out.println("    ICT711 Programming and Algorithms T125");
        System.out.println("    Assessment 4 - Individual Assignment");
        System.out.println("=".repeat(60));
        System.out.println("Author: Saad");
        System.out.println("Version: 1.0");
        System.out.println("Date: August 25, 2025");
        System.out.println();
        System.out.println("Features:");
        System.out.println("- Dual Interface Support (GUI & TBI)");
        System.out.println("- Advanced Sorting Algorithms (QuickSort, MergeSort, HeapSort, BubbleSort, TimSort)");
        System.out.println("- Comprehensive Search Functionality (Linear, Binary, Hash, Fuzzy, Parallel)");
        System.out.println("- Performance Testing & Analysis");
        System.out.println("- Data Import/Export (CSV & Binary)");
        System.out.println("- Robust Error Handling & Validation");
        System.out.println("- Complete CRUD Operations");
        System.out.println("- Statistical Analysis & Reporting");
        System.out.println();
        System.out.println("How to Run:");
        System.out.println("1. Compile: javac -d . src\\*.java src\\model\\*.java src\\gui\\*.java src\\tbi\\*.java src\\utils\\*.java");
        System.out.println("2. Run: java EmployeeManagementSystem");
        System.out.println();
        System.out.println("Interface Selection Dialog will appear shortly...");
        System.out.println("=".repeat(60));
        System.out.println();
    }
}

package com.mycompany.labopr.views;

import com.mycompany.labopr.data.DataFacade;
import com.mycompany.labopr.database.DatabaseDAO;
import com.mycompany.labopr.ui.panels.*;
import com.mycompany.labopr.ui.factories.PanelFactory;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import java.awt.*;

/**
 * Refactored MainApp using DataFacade, ButtonFactory, and PanelFactory
 * All UI components created through centralized factories for consistent styling
 */
public class MainApp extends JFrame implements UITheme.ThemeChangeListener {

    private final DataFacade dataFacade;
    private SidebarPanel sidebarPanel;
    private JPanel mainContentArea;
    private DashboardPanel dashboardPanel;
    private TransactionsPanel transactionsPanel;
    private BudgetsPanel budgetsPanel;
    private SettingsPanel settingsPanel;

    public MainApp() {
        // Initialize DataFacade (singleton)
        this.dataFacade = DataFacade.getInstance();
        
        setTitle("KwarTrack - Main Application");
        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        UITheme.addThemeChangeListener(this);

        initializeComponents();
        updateTheme();

        setVisible(true);
    }

    private void initializeComponents() {
        // Create sidebar using PanelFactory
        String[] buttonLabels = {"Dashboard", "Transactions", "Budgets/Goals", "Settings"};
        sidebarPanel = PanelFactory.createSidebarPanel(buttonLabels, this::handleNavigation, this::handleLogout);
        
        add(sidebarPanel, BorderLayout.WEST);

        // Create main content area using PanelFactory
        mainContentArea = PanelFactory.createBorderPanel();
        mainContentArea.setBackground(UITheme.PRIMARY_GREEN);
        
        // Create welcome panel using factory methods
        JPanel welcomePanel = PanelFactory.createPaddedPanel(20);
        welcomePanel.setBackground(UITheme.PRIMARY_GREEN);
        
        JLabel welcomeLabel = PanelFactory.createLabel(
            "Welcome! Select a menu item from the sidebar.", 18, false);
        welcomePanel.add(welcomeLabel, BorderLayout.CENTER);
        
        mainContentArea.add(welcomePanel, BorderLayout.CENTER);
        add(mainContentArea, BorderLayout.CENTER);
        
        // Set default active button to Dashboard
        sidebarPanel.setActiveButton(0);
        // Immediately load dashboard
        handleNavigation(0);
    }

    private void handleNavigation(int index) {
        sidebarPanel.setActiveButton(index);
        
        // Remove existing center component
        Component centerComp = ((BorderLayout) mainContentArea.getLayout())
            .getLayoutComponent(BorderLayout.CENTER);
        if (centerComp != null) {
            mainContentArea.remove(centerComp);
        }
        
        switch (index) {
            case 0: // Dashboard
                displayDashboard();
                break;
            case 1: // Transactions
                displayTransactions();
                break;
            case 2: // Budgets/Goals
                displayBudgets();
                break;
            case 3: // Settings
                displaySettings();
                break;
        }
        
        mainContentArea.revalidate();
        mainContentArea.repaint();
    }
    
    private void displayDashboard() {
        if (dashboardPanel == null) {
            // Create dashboard panel using PanelFactory with DataFacade
            dashboardPanel = PanelFactory.createDashboardPanel(this, dataFacade);
        }
        mainContentArea.add(dashboardPanel, BorderLayout.CENTER);
        mainContentArea.setBackground(UITheme.PRIMARY_GREEN);
    }
    
    private void displayTransactions() {
        if (transactionsPanel == null) {
            // Create transactions panel using PanelFactory with DataFacade
            transactionsPanel = PanelFactory.createTransactionsPanel(this, dataFacade);
        }
        mainContentArea.add(transactionsPanel, BorderLayout.CENTER);
        mainContentArea.setBackground(UITheme.PRIMARY_GREEN);
    }
    
    private void displayBudgets() {
        if (budgetsPanel == null) {
            // Create budgets panel using PanelFactory with DataFacade
            budgetsPanel = PanelFactory.createBudgetsPanel(this, dataFacade);
        }
        mainContentArea.add(budgetsPanel, BorderLayout.CENTER);
        mainContentArea.setBackground(UITheme.PRIMARY_GREEN);
    }
    
    private void displaySettings() {
        if (settingsPanel == null) {
            // Create settings panel using PanelFactory with DataFacade
            settingsPanel = PanelFactory.createSettingsPanel(this, dataFacade);
        }
        mainContentArea.add(settingsPanel, BorderLayout.CENTER);
        mainContentArea.setBackground(UITheme.PRIMARY_GREEN);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Logout",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Clear the user session
            DatabaseDAO.clearSession();
            
            dispose();
            new GUI().setVisible(true);
        }
    }

    @Override
    public void onThemeChanged() {
        updateTheme();
    }

    private void updateTheme() {
        // Sidebar updates itself via its theme listener
        mainContentArea.setBackground(UITheme.PRIMARY_GREEN);
        repaint();
    }

    @Override
    public void dispose() {
        // Cleanup all panels
        if (dashboardPanel != null) {
            dashboardPanel.cleanup();
        }
        
        if (transactionsPanel != null) {
            transactionsPanel.cleanup();
        }
        
        if (budgetsPanel != null) {
            budgetsPanel.cleanup();
        }
        
        if (settingsPanel != null) {
            settingsPanel.cleanup();
        }
        
        if (sidebarPanel != null) {
            sidebarPanel.cleanup();
        }
        
        UITheme.removeThemeChangeListener(this);
        super.dispose();
    }
}
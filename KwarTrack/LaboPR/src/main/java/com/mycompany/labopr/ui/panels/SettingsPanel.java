package com.mycompany.labopr.ui.panels;

import com.mycompany.labopr.data.DataFacade;
import com.mycompany.labopr.database.DatabaseDAO;
import com.mycompany.labopr.observer.PanelObserver;
import com.mycompany.labopr.observer.Refreshable;
import com.mycompany.labopr.ui.factories.ButtonFactory;
import com.mycompany.labopr.ui.factories.PanelFactory;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import java.awt.*;

/**
 * Refactored SettingsPanel using ButtonFactory and PanelFactory
 * Manages user settings and account preferences
 */
public class SettingsPanel extends JPanel implements Refreshable, UITheme.ThemeChangeListener {
    
    private final JFrame parentFrame;
    private final DataFacade dataFacade;
    
    // UI Components
    private JPanel headerPanel;
    private JPanel contentPanel;
    private JTextField balanceField;
    private JLabel usernameLabel;
    private JLabel currentBalanceLabel;
    
    public SettingsPanel(JFrame parentFrame, DataFacade dataFacade) {
        this.parentFrame = parentFrame;
        this.dataFacade = dataFacade;
        
        setLayout(new BorderLayout());
        setBackground(UITheme.PRIMARY_GREEN);
        
        // Register observers
        PanelObserver.getInstance().registerObserver(this);
        UITheme.addThemeChangeListener(this);
        
        initializeComponents();
        refreshData();
    }
    
    private void initializeComponents() {
        // Main container
        JPanel mainContainer = PanelFactory.createVerticalPanel();
        mainContainer.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Header
        headerPanel = createHeader();
        mainContainer.add(headerPanel);
        mainContainer.add(PanelFactory.createVerticalSpacer(30));
        
        // Content sections
        contentPanel = PanelFactory.createVerticalPanel();
        contentPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Account Information Section
        contentPanel.add(createAccountSection());
        contentPanel.add(PanelFactory.createVerticalSpacer(20));
        
        // Balance Management Section
        contentPanel.add(createBalanceSection());
        contentPanel.add(PanelFactory.createVerticalSpacer(20));
        
        // Theme Section
        contentPanel.add(createThemeSection());
        contentPanel.add(PanelFactory.createVerticalSpacer(20));
        
        // Data Management Section
        contentPanel.add(createDataManagementSection());
        
        mainContainer.add(contentPanel);
        mainContainer.add(PanelFactory.createVerticalGlue());
        
        // Wrap in scroll pane
        JScrollPane scrollPane = PanelFactory.createScrollPane(mainContainer);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Create header with title
     */
    private JPanel createHeader() {
        JPanel header = PanelFactory.createBorderPanel();
        
        JLabel titleLabel = PanelFactory.createSectionHeader("Settings");
        titleLabel.setForeground(UITheme.TEXT_COLOR);
        header.add(titleLabel, BorderLayout.WEST);
        
        return header;
    }
    
    /**
     * Create account information section
     */
    private JPanel createAccountSection() {
        JPanel section = PanelFactory.createSectionPanel("Account Information");
        
        // Username display
        JPanel usernameRow = PanelFactory.createFlowPanel(FlowLayout.LEFT, 10, 5);
        usernameRow.setOpaque(false);
        
        JLabel usernameFieldLabel = new JLabel("Username:");
        usernameFieldLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        usernameFieldLabel.setPreferredSize(new Dimension(120, 25));
        
        usernameLabel = new JLabel("Loading...");
        usernameLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        
        usernameRow.add(usernameFieldLabel);
        usernameRow.add(usernameLabel);
        section.add(usernameRow);
        
        section.add(PanelFactory.createVerticalSpacer(10));
        
        // Current balance display
        JPanel balanceRow = PanelFactory.createFlowPanel(FlowLayout.LEFT, 10, 5);
        balanceRow.setOpaque(false);
        
        JLabel balanceFieldLabel = new JLabel("Current Balance:");
        balanceFieldLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        balanceFieldLabel.setPreferredSize(new Dimension(120, 25));
        
        currentBalanceLabel = new JLabel("₱0.00");
        currentBalanceLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        currentBalanceLabel.setForeground(new Color(0x4CAF50));
        
        balanceRow.add(balanceFieldLabel);
        balanceRow.add(currentBalanceLabel);
        section.add(balanceRow);
        
        return section;
    }
    
    /**
     * Create balance management section
     */
    private JPanel createBalanceSection() {
        JPanel section = PanelFactory.createSectionPanel("Balance Management");
        
        JLabel infoLabel = new JLabel("Set your starting balance (one-time setup)");
        infoLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.ITALIC, 12));
        infoLabel.setForeground(Color.GRAY);
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.add(infoLabel);
        
        section.add(PanelFactory.createVerticalSpacer(15));
        
        // Balance input
        balanceField = new JTextField(20);
        balanceField.setPreferredSize(new Dimension(300, 30));
        JPanel fieldRow = PanelFactory.createFieldRow("Starting Balance:", balanceField);
        fieldRow.setMaximumSize(new Dimension(500, 40));
        section.add(fieldRow);
        
        section.add(PanelFactory.createVerticalSpacer(15));
        
        // Update button
        JButton updateBalanceBtn = ButtonFactory.createSuccessButton("Update Balance");
        updateBalanceBtn.setPreferredSize(new Dimension(180, 40));
        updateBalanceBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateBalanceBtn.addActionListener(e -> handleUpdateBalance());
        
        JPanel buttonPanel = PanelFactory.createFlowPanel(FlowLayout.LEFT);
        buttonPanel.setOpaque(false);
        buttonPanel.add(updateBalanceBtn);
        section.add(buttonPanel);
        
        return section;
    }
    
    /**
     * Create theme section
     */
    private JPanel createThemeSection() {
        JPanel section = PanelFactory.createSectionPanel("Appearance");
        
        JLabel themeLabel = new JLabel("Current theme: " + (UITheme.isDarkMode() ? "Dark" : "Light"));
        themeLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        themeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.add(themeLabel);
        
        section.add(PanelFactory.createVerticalSpacer(15));
        
        // Theme toggle button
        JButton toggleThemeBtn = ButtonFactory.createDarkModeButton();
        toggleThemeBtn.setPreferredSize(new Dimension(150, 40));
        toggleThemeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel buttonPanel = PanelFactory.createFlowPanel(FlowLayout.LEFT);
        buttonPanel.setOpaque(false);
        buttonPanel.add(toggleThemeBtn);
        section.add(buttonPanel);
        
        return section;
    }
    
    /**
     * Create data management section
     */
    private JPanel createDataManagementSection() {
        JPanel section = PanelFactory.createSectionPanel("Data Management");
        
        JLabel warningLabel = new JLabel("⚠ Warning: These actions cannot be undone");
        warningLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 12));
        warningLabel.setForeground(new Color(0xFF5722));
        warningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.add(warningLabel);
        
        section.add(PanelFactory.createVerticalSpacer(15));
        
        // Clear data buttons
        JPanel buttonsPanel = PanelFactory.createFlowPanel(FlowLayout.LEFT, 10, 10);
        buttonsPanel.setOpaque(false);
        
        JButton clearTransactionsBtn = ButtonFactory.createDangerButton("Clear Transactions");
        clearTransactionsBtn.setPreferredSize(new Dimension(180, 40));
        clearTransactionsBtn.addActionListener(e -> handleClearTransactions());
        
        JButton clearBudgetsBtn = ButtonFactory.createDangerButton("Clear Budgets");
        clearBudgetsBtn.setPreferredSize(new Dimension(180, 40));
        clearBudgetsBtn.addActionListener(e -> handleClearBudgets());
        
        JButton clearAllDataBtn = ButtonFactory.createDangerButton("Clear All Data");
        clearAllDataBtn.setPreferredSize(new Dimension(180, 40));
        clearAllDataBtn.addActionListener(e -> handleClearAllData());
        
        buttonsPanel.add(clearTransactionsBtn);
        buttonsPanel.add(clearBudgetsBtn);
        buttonsPanel.add(clearAllDataBtn);
        
        section.add(buttonsPanel);
        
        return section;
    }
    
    /**
     * Handle updating balance
     */
    private void handleUpdateBalance() {
        String balanceText = balanceField.getText().trim();
        
        if (balanceText.isEmpty()) {
            JOptionPane.showMessageDialog(
                parentFrame,
                "Please enter a balance amount.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        
        try {
            double balance = Double.parseDouble(balanceText);
            
            if (balance < 0) {
                JOptionPane.showMessageDialog(
                    parentFrame,
                    "Balance cannot be negative.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(
                parentFrame,
                "Set starting balance to ₱" + String.format("%,.2f", balance) + "?",
                "Confirm Balance Update",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                dataFacade.setBalance(balance);
                PanelObserver.getInstance().notifyObservers();
                
                JOptionPane.showMessageDialog(
                    parentFrame,
                    "Balance updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );
                
                balanceField.setText("");
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                parentFrame,
                "Invalid balance format. Please enter a valid number.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    /**
     * Handle clearing transactions
     */
    private void handleClearTransactions() {
        int confirm = JOptionPane.showConfirmDialog(
            parentFrame,
            "Are you sure you want to delete all transactions?\nThis action cannot be undone!",
            "Confirm Clear Transactions",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            dataFacade.clearAllTransactions();
            PanelObserver.getInstance().notifyObservers();
            
            JOptionPane.showMessageDialog(
                parentFrame,
                "All transactions have been cleared.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
    
    /**
     * Handle clearing budgets
     */
    private void handleClearBudgets() {
        int confirm = JOptionPane.showConfirmDialog(
            parentFrame,
            "Are you sure you want to delete all budget goals?\nThis action cannot be undone!",
            "Confirm Clear Budgets",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            dataFacade.clearAllBudgets();
            PanelObserver.getInstance().notifyObservers();
            
            JOptionPane.showMessageDialog(
                parentFrame,
                "All budget goals have been cleared.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
    
    /**
     * Handle clearing all data
     */
    private void handleClearAllData() {
        int confirm = JOptionPane.showConfirmDialog(
            parentFrame,
            "Are you sure you want to delete ALL data (transactions, budgets, balance)?\nThis action cannot be undone!",
            "Confirm Clear All Data",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            dataFacade.clearAllData();
            PanelObserver.getInstance().notifyObservers();
            
            JOptionPane.showMessageDialog(
                parentFrame,
                "All data has been cleared.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
    
    @Override
    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Update username
                Integer userId = DatabaseDAO.getCurrentUserId();
                String username = userId != null ? 
                    DatabaseDAO.getInstance().getUsername(userId) : "Unknown";
                usernameLabel.setText(username);
                
                // Update current balance
                Double balance = dataFacade.getCurrentBalance();
                currentBalanceLabel.setText("₱" + String.format("%,.2f", balance != null ? balance : 0.0));
                
                revalidate();
                repaint();
                
            } catch (Exception e) {
                System.err.println("Error refreshing settings: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    @Override
    public void onThemeChanged() {
        setBackground(UITheme.PRIMARY_GREEN);
        if (headerPanel != null) {
            Component[] components = headerPanel.getComponents();
            for (Component comp : components) {
                if (comp instanceof JLabel) {
                    ((JLabel) comp).setForeground(UITheme.TEXT_COLOR);
                }
            }
        }
        repaint();
    }
    
    /**
     * Cleanup when panel is disposed
     */
    public void cleanup() {
        PanelObserver.getInstance().unregisterObserver(this);
        UITheme.removeThemeChangeListener(this);
    }
}
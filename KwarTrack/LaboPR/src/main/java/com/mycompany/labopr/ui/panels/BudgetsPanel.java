package com.mycompany.labopr.ui.panels;

import com.mycompany.labopr.data.DataFacade;
import com.mycompany.labopr.data.BudgetData;
import com.mycompany.labopr.observer.PanelObserver;
import com.mycompany.labopr.observer.Refreshable;
import com.mycompany.labopr.ui.dialogs.BudgetGoalDialog;
import com.mycompany.labopr.ui.factories.ButtonFactory;
import com.mycompany.labopr.ui.factories.PanelFactory;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Refactored BudgetsPanel using ButtonFactory and PanelFactory
 * Manages budget goals and tracks spending by category
 */
public class BudgetsPanel extends JPanel implements Refreshable, UITheme.ThemeChangeListener {
    
    private final JFrame parentFrame;
    private final DataFacade dataFacade;
    
    // UI Components
    private JPanel headerPanel;
    private JPanel buttonPanel;
    private JTable budgetTable;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;
    private JComboBox<String> monthCombo;
    
    // Buttons
    private JButton addGoalBtn;
    private JButton setAllGoalsBtn;
    private JButton editGoalBtn;
    private JButton deleteGoalBtn;
    
    public BudgetsPanel(JFrame parentFrame, DataFacade dataFacade) {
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
        mainContainer.add(PanelFactory.createVerticalSpacer(20));
        
        // Action buttons
        buttonPanel = createButtonPanel();
        mainContainer.add(buttonPanel);
        mainContainer.add(PanelFactory.createVerticalSpacer(20));
        
        // Table
        JPanel tablePanel = createTablePanel();
        mainContainer.add(tablePanel);
        
        // Wrap in scroll pane
        scrollPane = PanelFactory.createScrollPane(mainContainer);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Create header with title and month selector
     */
    private JPanel createHeader() {
        JPanel header = PanelFactory.createBorderPanel();
        
        // Title
        JLabel titleLabel = PanelFactory.createSectionHeader("Budget Goals");
        titleLabel.setForeground(UITheme.TEXT_COLOR);
        header.add(titleLabel, BorderLayout.WEST);
        
        // Month selector
        JPanel monthPanel = PanelFactory.createFlowPanel(FlowLayout.RIGHT, 10, 0);
        
        JLabel monthLabel = new JLabel("Month:");
        monthLabel.setForeground(UITheme.TEXT_COLOR);
        monthLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        
        monthCombo = new JComboBox<>(generateMonthOptions());
        monthCombo.setPreferredSize(new Dimension(150, 30));
        monthCombo.addActionListener(e -> refreshData());
        
        monthPanel.add(monthLabel);
        monthPanel.add(monthCombo);
        header.add(monthPanel, BorderLayout.EAST);
        
        return header;
    }
    
    /**
     * Create button panel with all action buttons
     */
    private JPanel createButtonPanel() {
        JPanel panel = PanelFactory.createFlowPanel(FlowLayout.LEFT, 10, 0);
        
        // Add goal button
        addGoalBtn = ButtonFactory.createSuccessButton("Add Goal");
        addGoalBtn.setPreferredSize(new Dimension(120, 35));
        addGoalBtn.addActionListener(e -> handleAddGoal());
        
        // Set all goals button
        setAllGoalsBtn = ButtonFactory.createThemedButton("Set All Goals", true);
        setAllGoalsBtn.setPreferredSize(new Dimension(150, 35));
        setAllGoalsBtn.addActionListener(e -> handleSetAllGoals());
        
        // Edit goal button
        editGoalBtn = ButtonFactory.createSmallButton("Edit");
        editGoalBtn.addActionListener(e -> handleEditGoal());
        editGoalBtn.setEnabled(false);
        
        // Delete goal button
        deleteGoalBtn = ButtonFactory.createDangerButton("Delete");
        deleteGoalBtn.setPreferredSize(new Dimension(100, 35));
        deleteGoalBtn.addActionListener(e -> handleDeleteGoal());
        deleteGoalBtn.setEnabled(false);
        
        // Add all buttons
        panel.add(addGoalBtn);
        panel.add(setAllGoalsBtn);
        panel.add(PanelFactory.createHorizontalSpacer(20));
        panel.add(editGoalBtn);
        panel.add(deleteGoalBtn);
        
        return panel;
    }
    
    /**
     * Create table panel with budget data
     */
    private JPanel createTablePanel() {
        JPanel panel = PanelFactory.createBorderPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(0xcccccc), 1));
        
        // Table model
        String[] columns = {"Category", "Goal (₱)", "Spent (₱)", "Remaining (₱)", "Progress (%)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // Table
        budgetTable = new JTable(tableModel);
        budgetTable.setRowHeight(35);
        budgetTable.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 13));
        budgetTable.getTableHeader().setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        budgetTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Column widths
        budgetTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        budgetTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        budgetTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        budgetTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        budgetTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        
        // Selection listener
        budgetTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = budgetTable.getSelectedRow() != -1;
                editGoalBtn.setEnabled(hasSelection);
                deleteGoalBtn.setEnabled(hasSelection);
            }
        });
        
        JScrollPane tableScroll = new JScrollPane(budgetTable);
        tableScroll.setPreferredSize(new Dimension(0, 400));
        panel.add(tableScroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Handle adding a single budget goal
     */
    private void handleAddGoal() {
        String selectedMonth = (String) monthCombo.getSelectedItem();
        BudgetGoalDialog dialog = new BudgetGoalDialog(parentFrame, selectedMonth);
        
        if (dialog.showDialog()) {
            PanelObserver.getInstance().notifyObservers();
        }
    }
    
    /**
     * Handle setting all budget goals at once
     */
    private void handleSetAllGoals() {
        String selectedMonth = (String) monthCombo.getSelectedItem();
        BudgetGoalDialog dialog = new BudgetGoalDialog(parentFrame, selectedMonth, true);
        
        if (dialog.showDialog()) {
            PanelObserver.getInstance().notifyObservers();
        }
    }
    
    /**
     * Handle editing a budget goal
     */
    private void handleEditGoal() {
        int selectedRow = budgetTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        String category = (String) tableModel.getValueAt(selectedRow, 0);
        String goalStr = tableModel.getValueAt(selectedRow, 1).toString().replace("₱", "").replace(",", "");
        double currentGoal = Double.parseDouble(goalStr);
        String selectedMonth = (String) monthCombo.getSelectedItem();
        
        BudgetGoalDialog dialog = new BudgetGoalDialog(parentFrame, selectedMonth, category, currentGoal);
        
        if (dialog.showDialog()) {
            PanelObserver.getInstance().notifyObservers();
        }
    }
    
    /**
     * Handle deleting a budget goal
     */
    private void handleDeleteGoal() {
        int selectedRow = budgetTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int confirm = JOptionPane.showConfirmDialog(
            parentFrame,
            "Are you sure you want to delete this budget goal?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            String category = (String) tableModel.getValueAt(selectedRow, 0);
            String selectedMonth = (String) monthCombo.getSelectedItem();
            
            dataFacade.deleteBudgetGoal(category, selectedMonth);
            PanelObserver.getInstance().notifyObservers();
        }
    }
    
    /**
     * Generate month options for dropdown (current month + past/future months)
     */
    private String[] generateMonthOptions() {
        List<String> months = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        Calendar cal = Calendar.getInstance();
        
        // Add past 3 months
        for (int i = 3; i > 0; i--) {
            cal.add(Calendar.MONTH, -1);
            months.add(sdf.format(cal.getTime()));
        }
        
        // Add current month
        cal = Calendar.getInstance();
        months.add(sdf.format(cal.getTime()));
        
        // Add future 3 months
        for (int i = 0; i < 3; i++) {
            cal.add(Calendar.MONTH, 1);
            months.add(sdf.format(cal.getTime()));
        }
        
        return months.toArray(new String[0]);
    }
    
    @Override
    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Clear table
                tableModel.setRowCount(0);
                
                String selectedMonth = (String) monthCombo.getSelectedItem();
                
                // Get budget data
                Map<String, BudgetData.BudgetProgress> progressMap = 
                    dataFacade.getBudgetProgressForMonth(selectedMonth);
                
                // Populate table
                List<String> categories = new ArrayList<>(progressMap.keySet());
                Collections.sort(categories);
                
                for (String category : categories) {
                    BudgetData.BudgetProgress progress = progressMap.get(category);
                    
                    tableModel.addRow(new Object[]{
                        category,
                        "₱" + String.format("%,.2f", progress.goal),
                        "₱" + String.format("%,.2f", progress.spent),
                        "₱" + String.format("%,.2f", progress.remaining),
                        String.format("%.1f%%", progress.percentageUsed)
                    });
                }
                
                revalidate();
                repaint();
                
            } catch (Exception e) {
                System.err.println("Error refreshing budgets: " + e.getMessage());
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
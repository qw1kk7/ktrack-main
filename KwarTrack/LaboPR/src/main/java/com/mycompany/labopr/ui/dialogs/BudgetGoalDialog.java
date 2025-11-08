package com.mycompany.labopr.ui.dialogs;

import com.mycompany.labopr.data.BudgetData;
import com.mycompany.labopr.data.TransactionData;
import com.mycompany.labopr.ui.builders.DialogBuilder;
import com.mycompany.labopr.ui.factories.ButtonFactory;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Fully refactored BudgetGoalDialog using DialogBuilder pattern
 * Supports three modes: single goal add, single goal edit, and set all goals
 */
public class BudgetGoalDialog {
    private final JFrame parent;
    private final String selectedMonth;
    private final String preselectedCategory;
    private final double currentGoal;
    private final boolean isSetAllMode;
    
    private JComboBox<String> categoryCombo;
    private JTextField goalField;
    private Map<String, JTextField> categoryFields;
    private boolean confirmed = false;
    
    // Constructor for single goal (add)
    public BudgetGoalDialog(JFrame parent, String month) {
        this(parent, month, null, 0, false);
    }
    
    // Constructor for editing specific category
    public BudgetGoalDialog(JFrame parent, String month, String category, double currentGoal) {
        this(parent, month, category, currentGoal, false);
    }
    
    // Constructor for set all goals mode
    public BudgetGoalDialog(JFrame parent, String month, boolean setAllMode) {
        this(parent, month, null, 0, setAllMode);
    }
    
    private BudgetGoalDialog(JFrame parent, String month, String category, double currentGoal, boolean setAllMode) {
        this.parent = parent;
        this.selectedMonth = month;
        this.preselectedCategory = category;
        this.currentGoal = currentGoal;
        this.isSetAllMode = setAllMode;
    }
    
    /**
     * Shows the dialog and returns whether user confirmed
     */
    public boolean showDialog() {
        if (isSetAllMode) {
            return showSetAllDialog();
        } else {
            return showSingleGoalDialog();
        }
    }
    
    /**
     * Shows dialog for adding/editing a single goal
     */
    private boolean showSingleGoalDialog() {
        JPanel contentPanel = buildSingleGoalContentPanel();
        
        JButton saveBtn = ButtonFactory.createRoundedButton("Save");
        saveBtn.setPreferredSize(new Dimension(100, 40));
        
        JButton cancelBtn = ButtonFactory.createRoundedButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(100, 40));
        
        String title = preselectedCategory == null ? "Add Budget Goal" : "Edit Budget Goal";
        
        JDialog dialog = new DialogBuilder(parent, title)
            .size(450, 300)
            .modal(true)
            .content(contentPanel)
            .buttons(cancelBtn, saveBtn)
            .theme(UITheme.LIGHTER_PRIMARY_GREEN)
            .build();
        
        setupSingleGoalActions(dialog, saveBtn, cancelBtn);
        
        dialog.setVisible(true);
        return confirmed;
    }
    
    /**
     * Shows dialog for setting all goals at once
     */
    private boolean showSetAllDialog() {
        this.categoryFields = new HashMap<>();
        
        JPanel topPanel = buildSetAllTopPanel();
        JPanel contentPanel = buildSetAllContentPanel();
        
        JButton saveBtn = ButtonFactory.createRoundedButton("Save All");
        saveBtn.setPreferredSize(new Dimension(120, 40));
        
        JButton cancelBtn = ButtonFactory.createRoundedButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(120, 40));
        
        JDialog dialog = new DialogBuilder(parent, "Set All Budget Goals")
            .size(500, 600)
            .modal(true)
            .north(topPanel)
            .content(contentPanel)
            .buttons(cancelBtn, saveBtn)
            .theme(UITheme.LIGHTER_PRIMARY_GREEN)
            .build();
        
        setupSetAllActions(dialog, saveBtn, cancelBtn);
        
        dialog.setVisible(true);
        return confirmed;
    }
    
    /**
     * Builds content panel for single goal mode
     */
    private JPanel buildSingleGoalContentPanel() {
        JPanel contentPanel = DialogBuilder.createStyledPanel();
        
        // Month label
        JLabel monthLabel = new JLabel("Month: " + selectedMonth);
        monthLabel.setForeground(UITheme.TEXT_COLOR);
        monthLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        monthLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(monthLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        
        // Category dropdown
        Set<String> categories = TransactionData.getCategories("Expenses");
        String[] categoryArray = categories.toArray(new String[0]);
        Arrays.sort(categoryArray);
        
        categoryCombo = new JComboBox<>(categoryArray);
        categoryCombo.setMaximumSize(new Dimension(350, 30));
        
        if (preselectedCategory != null) {
            categoryCombo.setSelectedItem(preselectedCategory);
            categoryCombo.setEnabled(false); // Don't allow changing category when editing
        }
        
        contentPanel.add(DialogBuilder.createFieldRow("Category:", categoryCombo));
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Goal field
        goalField = new JTextField(currentGoal > 0 ? String.valueOf(currentGoal) : "", 20);
        contentPanel.add(DialogBuilder.createFieldRow("Goal Amount (₱):", goalField));
        
        return contentPanel;
    }
    
    /**
     * Builds top panel for set all mode
     */
    private JPanel buildSetAllTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel monthLabel = new JLabel("Set Goals for Month: " + selectedMonth);
        monthLabel.setForeground(UITheme.TEXT_COLOR);
        monthLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 18));
        topPanel.add(monthLabel);
        
        return topPanel;
    }
    
    /**
     * Builds content panel for set all mode with scrollable category list
     */
    private JPanel buildSetAllContentPanel() {
        JPanel categoriesPanel = new JPanel();
        categoriesPanel.setLayout(new BoxLayout(categoriesPanel, BoxLayout.Y_AXIS));
        categoriesPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        categoriesPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Get all expense categories
        Set<String> categories = TransactionData.getCategories("Expenses");
        List<String> sortedCategories = new ArrayList<>(categories);
        Collections.sort(sortedCategories);
        
        // Get existing goals for this month
        Map<String, Double> existingGoals = BudgetData.getBudgetGoalsForMonth(selectedMonth);
        
        for (String category : sortedCategories) {
            JPanel rowPanel = new JPanel(new BorderLayout(10, 0));
            rowPanel.setOpaque(false);
            rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            
            JLabel categoryLabel = new JLabel(category);
            categoryLabel.setForeground(UITheme.TEXT_COLOR);
            categoryLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
            categoryLabel.setPreferredSize(new Dimension(200, 30));
            
            JTextField goalField = new JTextField(10);
            goalField.setPreferredSize(new Dimension(150, 30));
            
            // Pre-fill existing goal if available
            if (existingGoals.containsKey(category)) {
                goalField.setText(String.valueOf(existingGoals.get(category)));
            }
            
            categoryFields.put(category, goalField);
            
            rowPanel.add(categoryLabel, BorderLayout.WEST);
            
            JPanel fieldWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            fieldWrapper.setOpaque(false);
            JLabel pesoLabel = new JLabel("₱ ");
            pesoLabel.setForeground(UITheme.TEXT_COLOR);
            pesoLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
            fieldWrapper.add(pesoLabel);
            fieldWrapper.add(goalField);
            
            rowPanel.add(fieldWrapper, BorderLayout.CENTER);
            
            categoriesPanel.add(rowPanel);
            categoriesPanel.add(Box.createVerticalStrut(10));
        }
        
        JScrollPane scrollPane = new JScrollPane(categoriesPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(UITheme.PRIMARY_GREEN);
        
        // Wrap scroll pane in a panel for proper layout
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBackground(UITheme.PRIMARY_GREEN);
        wrapperPanel.add(scrollPane, BorderLayout.CENTER);
        
        return wrapperPanel;
    }
    
    /**
     * Sets up actions for single goal mode
     */
    private void setupSingleGoalActions(JDialog dialog, JButton saveBtn, JButton cancelBtn) {
        saveBtn.addActionListener(e -> handleSaveSingle(dialog));
        cancelBtn.addActionListener(e -> dialog.dispose());
    }
    
    /**
     * Sets up actions for set all mode
     */
    private void setupSetAllActions(JDialog dialog, JButton saveBtn, JButton cancelBtn) {
        saveBtn.addActionListener(e -> handleSaveAll(dialog));
        cancelBtn.addActionListener(e -> dialog.dispose());
    }
    
    /**
     * Handles saving a single goal with validation
     */
    private void handleSaveSingle(JDialog dialog) {
        // Validate category
        String category = (String) categoryCombo.getSelectedItem();
        if (category == null || category.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Please select a category.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validate goal
        String goalText = goalField.getText().trim();
        if (goalText.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Please enter a goal amount.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double goal;
        try {
            goal = Double.parseDouble(goalText);
            if (goal < 0) {
                JOptionPane.showMessageDialog(dialog, "Goal must be non-negative.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialog, "Invalid amount format.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Save budget goal
        BudgetData.BudgetGoal budgetGoal = new BudgetData.BudgetGoal(category, selectedMonth, goal);
        BudgetData.saveBudgetGoal(budgetGoal);
        
        confirmed = true;
        dialog.dispose();
    }
    
    /**
     * Handles saving all goals with validation
     */
    private void handleSaveAll(JDialog dialog) {
        List<BudgetData.BudgetGoal> goals = new ArrayList<>();
        
        for (Map.Entry<String, JTextField> entry : categoryFields.entrySet()) {
            String category = entry.getKey();
            String goalText = entry.getValue().getText().trim();
            
            if (!goalText.isEmpty()) {
                try {
                    double goal = Double.parseDouble(goalText);
                    if (goal >= 0) {
                        goals.add(new BudgetData.BudgetGoal(category, selectedMonth, goal));
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(
                        dialog,
                        "Invalid amount for category: " + category,
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }
            }
        }
        
        if (goals.isEmpty()) {
            JOptionPane.showMessageDialog(
                dialog,
                "Please enter at least one goal.",
                "Error",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        BudgetData.saveBudgetGoals(goals);
        confirmed = true;
        dialog.dispose();
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}
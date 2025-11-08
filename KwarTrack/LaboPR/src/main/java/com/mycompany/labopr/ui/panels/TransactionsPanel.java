package com.mycompany.labopr.ui.panels;

import com.mycompany.labopr.data.DataFacade;
import com.mycompany.labopr.data.TransactionData;
import com.mycompany.labopr.observer.PanelObserver;
import com.mycompany.labopr.observer.Refreshable;
import com.mycompany.labopr.ui.dialogs.TransactionDialog;
import com.mycompany.labopr.ui.dialogs.EditTransactionDialog;
import com.mycompany.labopr.ui.factories.ButtonFactory;
import com.mycompany.labopr.ui.factories.PanelFactory;
import com.mycompany.labopr.ui.theme.UITheme;
import com.mycompany.labopr.utils.TransactionCaretaker;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Refactored TransactionsPanel using ButtonFactory and PanelFactory
 * Manages income and expense transactions with undo/redo support
 */
public class TransactionsPanel extends JPanel implements Refreshable, UITheme.ThemeChangeListener {
    
    private final JFrame parentFrame;
    private final DataFacade dataFacade;
    private final TransactionCaretaker caretaker;
    
    // UI Components
    private JPanel headerPanel;
    private JPanel buttonPanel;
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;
    private JComboBox<String> filterCombo;
    
    // Buttons
    private JButton addIncomeBtn;
    private JButton addExpenseBtn;
    private JButton editBtn;
    private JButton deleteBtn;
    private JButton undoBtn;
    private JButton redoBtn;
    
    public TransactionsPanel(JFrame parentFrame, DataFacade dataFacade) {
        this.parentFrame = parentFrame;
        this.dataFacade = dataFacade;
        this.caretaker = new TransactionCaretaker();
        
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
     * Create header with title and filter
     */
    private JPanel createHeader() {
        JPanel header = PanelFactory.createBorderPanel();
        
        // Title
        JLabel titleLabel = PanelFactory.createSectionHeader("Transactions");
        titleLabel.setForeground(UITheme.TEXT_COLOR);
        header.add(titleLabel, BorderLayout.WEST);
        
        // Filter dropdown
        JPanel filterPanel = PanelFactory.createFlowPanel(FlowLayout.RIGHT, 10, 0);
        
        JLabel filterLabel = new JLabel("Filter:");
        filterLabel.setForeground(UITheme.TEXT_COLOR);
        filterLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        
        filterCombo = new JComboBox<>(new String[]{"All", "Income", "Expenses"});
        filterCombo.setPreferredSize(new Dimension(150, 30));
        filterCombo.addActionListener(e -> refreshData());
        
        filterPanel.add(filterLabel);
        filterPanel.add(filterCombo);
        header.add(filterPanel, BorderLayout.EAST);
        
        return header;
    }
    
    /**
     * Create button panel with all action buttons
     */
    private JPanel createButtonPanel() {
        JPanel panel = PanelFactory.createFlowPanel(FlowLayout.LEFT, 10, 0);
        
        // Add transaction buttons
        addIncomeBtn = ButtonFactory.createSuccessButton("Add Income");
        addIncomeBtn.addActionListener(e -> handleAddTransaction("Income"));
        
        addExpenseBtn = ButtonFactory.createThemedButton("Add Expense", true);
        addExpenseBtn.addActionListener(e -> handleAddTransaction("Expenses"));
        
        // Edit/Delete buttons
        editBtn = ButtonFactory.createSmallButton("Edit");
        editBtn.addActionListener(e -> handleEditTransaction());
        editBtn.setEnabled(false);
        
        deleteBtn = ButtonFactory.createDangerButton("Delete");
        deleteBtn.setPreferredSize(new Dimension(100, 35));
        deleteBtn.addActionListener(e -> handleDeleteTransaction());
        deleteBtn.setEnabled(false);
        
        // Undo/Redo buttons
        undoBtn = ButtonFactory.createSmallButton("Undo");
        undoBtn.addActionListener(e -> handleUndo());
        undoBtn.setEnabled(false);
        
        redoBtn = ButtonFactory.createSmallButton("Redo");
        redoBtn.addActionListener(e -> handleRedo());
        redoBtn.setEnabled(false);
        
        // Add all buttons
        panel.add(addIncomeBtn);
        panel.add(addExpenseBtn);
        panel.add(PanelFactory.createHorizontalSpacer(20));
        panel.add(editBtn);
        panel.add(deleteBtn);
        panel.add(PanelFactory.createHorizontalSpacer(20));
        panel.add(undoBtn);
        panel.add(redoBtn);
        
        return panel;
    }
    
    /**
     * Create table panel with transaction data
     */
    private JPanel createTablePanel() {
        JPanel panel = PanelFactory.createBorderPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(0xcccccc), 1));
        
        // Table model
        String[] columns = {"Type", "Date", "Category", "Amount", "Comment"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // Table
        transactionTable = new JTable(tableModel);
        transactionTable.setRowHeight(30);
        transactionTable.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 13));
        transactionTable.getTableHeader().setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Column widths
        transactionTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        transactionTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        transactionTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        transactionTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        transactionTable.getColumnModel().getColumn(4).setPreferredWidth(250);
        
        // Selection listener
        transactionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = transactionTable.getSelectedRow() != -1;
                editBtn.setEnabled(hasSelection);
                deleteBtn.setEnabled(hasSelection);
            }
        });
        
        JScrollPane tableScroll = new JScrollPane(transactionTable);
        tableScroll.setPreferredSize(new Dimension(0, 400));
        panel.add(tableScroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Handle adding a new transaction
     */
    private void handleAddTransaction(String type) {
        // Save state before modification
        caretaker.saveState();
        
        TransactionDialog dialog = new TransactionDialog(parentFrame, type);
        if (dialog.showDialog()) {
            // Transaction was saved in dialog
            PanelObserver.getInstance().notifyObservers();
            updateUndoRedoButtons();
        }
    }
    
    /**
     * Handle editing a transaction
     */
    private void handleEditTransaction() {
        int selectedRow = transactionTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        // Save state before modification
        caretaker.saveState();
        
        // Get transaction data
        String type = (String) tableModel.getValueAt(selectedRow, 0);
        String date = (String) tableModel.getValueAt(selectedRow, 1);
        String category = (String) tableModel.getValueAt(selectedRow, 2);
        String amountStr = tableModel.getValueAt(selectedRow, 3).toString().replace("₱", "").replace(",", "");
        double amount = Double.parseDouble(amountStr);
        String comment = (String) tableModel.getValueAt(selectedRow, 4);
        
        // Show edit dialog
        EditTransactionDialog dialog = new EditTransactionDialog(
            parentFrame, type, date, category, amount, comment
        );
        
        if (dialog.showDialog()) {
            TransactionData.Transaction updatedTransaction = dialog.getUpdatedTransaction();
            
            // Update transaction
            List<TransactionData.Transaction> transactions = dataFacade.getAllTransactions();
            if (selectedRow < transactions.size()) {
                TransactionData.Transaction oldTransaction = transactions.get(selectedRow);
                dataFacade.updateTransaction(oldTransaction, updatedTransaction);
                
                PanelObserver.getInstance().notifyObservers();
                updateUndoRedoButtons();
            }
        }
    }
    
    /**
     * Handle deleting a transaction
     */
    private void handleDeleteTransaction() {
        int selectedRow = transactionTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int confirm = JOptionPane.showConfirmDialog(
            parentFrame,
            "Are you sure you want to delete this transaction?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Save state before modification
            caretaker.saveState();
            
            // Get and delete transaction
            List<TransactionData.Transaction> transactions = dataFacade.getAllTransactions();
            if (selectedRow < transactions.size()) {
                TransactionData.Transaction transaction = transactions.get(selectedRow);
                dataFacade.deleteTransaction(transaction);
                
                PanelObserver.getInstance().notifyObservers();
                updateUndoRedoButtons();
            }
        }
    }
    
    /**
     * Handle undo operation
     */
    private void handleUndo() {
        if (caretaker.undo()) {
            PanelObserver.getInstance().notifyObservers();
            updateUndoRedoButtons();
        }
    }
    
    /**
     * Handle redo operation
     */
    private void handleRedo() {
        if (caretaker.redo()) {
            PanelObserver.getInstance().notifyObservers();
            updateUndoRedoButtons();
        }
    }
    
    /**
     * Update undo/redo button states
     */
    private void updateUndoRedoButtons() {
        undoBtn.setEnabled(caretaker.canUndo());
        redoBtn.setEnabled(caretaker.canRedo());
    }
    
    @Override
    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Clear table
                tableModel.setRowCount(0);
                
                // Get filtered transactions
                String filter = (String) filterCombo.getSelectedItem();
                List<TransactionData.Transaction> transactions;
                
                if ("All".equals(filter)) {
                    transactions = dataFacade.getAllTransactions();
                } else {
                    transactions = dataFacade.getTransactionsByType(filter);
                }
                
                // Populate table
                for (TransactionData.Transaction t : transactions) {
                    tableModel.addRow(new Object[]{
                        t.type,
                        t.date,
                        t.category,
                        "₱" + String.format("%,.2f", t.amount),
                        t.comment
                    });
                }
                
                updateUndoRedoButtons();
                revalidate();
                repaint();
                
            } catch (Exception e) {
                System.err.println("Error refreshing transactions: " + e.getMessage());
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
package com.mycompany.labopr.ui.builders;

import com.mycompany.labopr.ui.factories.PanelFactory;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import java.awt.*;

/**
 * Refactored DialogBuilder using PanelFactory for consistent panel creation
 * Fluent builder pattern for creating styled dialogs
 */
public class DialogBuilder {
    private final JFrame parent;
    private final String title;
    private int width = 400;
    private int height = 300;
    private boolean modal = true;
    private JPanel northPanel;
    private JPanel centerPanel;
    private JPanel southPanel;
    private Color backgroundColor = UITheme.LIGHTER_PRIMARY_GREEN;
    
    /**
     * Create a new DialogBuilder
     */
    public DialogBuilder(JFrame parent, String title) {
        this.parent = parent;
        this.title = title;
    }
    
    /**
     * Set dialog size
     */
    public DialogBuilder size(int width, int height) {
        this.width = width;
        this.height = height;
        return this;
    }
    
    /**
     * Set modal state
     */
    public DialogBuilder modal(boolean modal) {
        this.modal = modal;
        return this;
    }
    
    /**
     * Set north panel content
     */
    public DialogBuilder north(JPanel panel) {
        this.northPanel = panel;
        return this;
    }
    
    /**
     * Set center panel content (main content)
     */
    public DialogBuilder content(JPanel panel) {
        this.centerPanel = panel;
        return this;
    }
    
    /**
     * Set south panel content (usually buttons)
     */
    public DialogBuilder south(JPanel panel) {
        this.southPanel = panel;
        return this;
    }
    
    /**
     * Set dialog buttons (creates button panel automatically)
     */
    public DialogBuilder buttons(JButton... buttons) {
        this.southPanel = PanelFactory.createButtonRow(buttons);
        this.southPanel.setBackground(backgroundColor);
        this.southPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        return this;
    }
    
    /**
     * Set dialog theme color
     */
    public DialogBuilder theme(Color color) {
        this.backgroundColor = color;
        return this;
    }
    
    /**
     * Build and return the configured dialog
     */
    public JDialog build() {
        JDialog dialog = new JDialog(parent, title, modal);
        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());
        
        // Set main background
        dialog.getContentPane().setBackground(backgroundColor);
        
        // Add panels
        if (northPanel != null) {
            dialog.add(northPanel, BorderLayout.NORTH);
        }
        
        if (centerPanel != null) {
            // Wrap content in scroll pane if it's a large dialog
            if (height > 500) {
                JScrollPane scrollPane = PanelFactory.createScrollPane(centerPanel);
                scrollPane.getViewport().setBackground(backgroundColor);
                dialog.add(scrollPane, BorderLayout.CENTER);
            } else {
                dialog.add(centerPanel, BorderLayout.CENTER);
            }
        }
        
        if (southPanel != null) {
            dialog.add(southPanel, BorderLayout.SOUTH);
        }
        
        return dialog;
    }
    
    // ==================== STATIC UTILITY METHODS ====================
    
    /**
     * Create a styled content panel for dialogs
     */
    public static JPanel createStyledPanel() {
        JPanel panel = PanelFactory.createVerticalPanel();
        panel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        return panel;
    }
    
    /**
     * Create a field row (label + component)
     */
    public static JPanel createFieldRow(String labelText, JComponent field) {
        return PanelFactory.createFieldRow(labelText, field);
    }
    
    /**
     * Create a label for dialogs
     */
    public static JLabel createDialogLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.TEXT_COLOR);
        label.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
    
    /**
     * Create a title label for dialogs
     */
    public static JLabel createDialogTitle(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.TEXT_COLOR);
        label.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 18));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}
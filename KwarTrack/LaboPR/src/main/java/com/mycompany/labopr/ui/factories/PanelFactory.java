package com.mycompany.labopr.ui.factories;

import com.mycompany.labopr.data.DataFacade;
import com.mycompany.labopr.ui.panels.*;
import com.mycompany.labopr.ui.composite.CompositePanel;
import com.mycompany.labopr.ui.composite.MetricCardComponent;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Enhanced PanelFactory with additional panel variants
 * Centralized panel creation for consistent styling across the application
 */
public class PanelFactory {

    // ==================== BASIC PANELS ====================

    /**
     * Create a basic panel with BorderLayout
     */
    public static JPanel createBorderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBackground(UITheme.PRIMARY_GREEN);
        return panel;
    }

    /**
     * Create a basic panel with BorderLayout and custom spacing
     */
    public static JPanel createBorderPanel(int hgap, int vgap) {
        JPanel panel = new JPanel(new BorderLayout(hgap, vgap));
        panel.setOpaque(false);
        panel.setBackground(UITheme.PRIMARY_GREEN);
        return panel;
    }

    /**
     * Create a panel with FlowLayout (left aligned)
     */
    public static JPanel createFlowPanel() {
        return createFlowPanel(FlowLayout.LEFT);
    }

    /**
     * Create a panel with FlowLayout (custom alignment)
     */
    public static JPanel createFlowPanel(int alignment) {
        JPanel panel = new JPanel(new FlowLayout(alignment));
        panel.setOpaque(false);
        panel.setBackground(UITheme.PRIMARY_GREEN);
        return panel;
    }

    /**
     * Create a panel with FlowLayout (custom alignment and spacing)
     */
    public static JPanel createFlowPanel(int alignment, int hgap, int vgap) {
        JPanel panel = new JPanel(new FlowLayout(alignment, hgap, vgap));
        panel.setOpaque(false);
        panel.setBackground(UITheme.PRIMARY_GREEN);
        return panel;
    }

    /**
     * Create a panel with BoxLayout (vertical)
     */
    public static JPanel createVerticalPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBackground(UITheme.PRIMARY_GREEN);
        return panel;
    }

    /**
     * Create a panel with BoxLayout (horizontal)
     */
    public static JPanel createHorizontalPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setOpaque(false);
        panel.setBackground(UITheme.PRIMARY_GREEN);
        return panel;
    }

    /**
     * Create a panel with GridLayout
     */
    public static JPanel createGridPanel(int rows, int cols) {
        return createGridPanel(rows, cols, 10, 10);
    }

    /**
     * Create a panel with GridLayout and custom spacing
     */
    public static JPanel createGridPanel(int rows, int cols, int hgap, int vgap) {
        JPanel panel = new JPanel(new GridLayout(rows, cols, hgap, vgap));
        panel.setOpaque(false);
        panel.setBackground(UITheme.PRIMARY_GREEN);
        return panel;
    }

    /**
     * Create a panel with custom color background
     */
    public static JPanel createThemedPanel(Color bgColor) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);
        panel.setOpaque(true);
        return panel;
    }

    /**
     * Create a panel with padding (empty border)
     */
    public static JPanel createPaddedPanel(int padding) {
        return createPaddedPanel(padding, padding, padding, padding);
    }

    /**
     * Create a panel with custom padding on each side
     */
    public static JPanel createPaddedPanel(int top, int left, int bottom, int right) {
        JPanel panel = createBorderPanel();
        panel.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
        return panel;
    }

    /**
     * Create a card-style panel (white background with border and padding)
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xcccccc), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        return panel;
    }

    /**
     * Create a card panel with custom max width
     */
    public static JPanel createCardPanel(int maxWidth) {
        JPanel panel = createCardPanel();
        panel.setMaximumSize(new Dimension(maxWidth, Integer.MAX_VALUE));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return panel;
    }

    // ==================== NAVIGATION PANELS ====================
    
    /**
     * Create a navigation panel (for header/navigation bars)
     */
    public static JPanel createNavPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        panel.setBackground(UITheme.PRIMARY_GREEN);
        return panel;
    }
    
    /**
     * Create a sidebar panel with navigation buttons
     */
    public static SidebarPanel createSidebarPanel(String[] buttonLabels, 
                                                   Consumer<Integer> navigationHandler, 
                                                   Runnable logoutHandler) {
        return new SidebarPanel(buttonLabels, navigationHandler, logoutHandler);
    }
    
    // ==================== LABEL CREATION ====================

    /**
     * Create a logo label from resource path
     */
    public static JLabel createLogoLabel(String path, int width, int height) {
        JLabel label = new JLabel();
        ImageIcon icon = UITheme.getCachedLogo(path, width, height);
        if (icon != null) {
            label.setIcon(icon);
        } else {
            label.setText("KwarTrack");
            label.setForeground(UITheme.TEXT_COLOR);
            label.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, UITheme.FONT_LARGE));
        }
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    /**
     * Create a styled label
     */
    public static JLabel createLabel(String text, int fontSize, boolean bold) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(UITheme.TEXT_COLOR);
        label.setFont(new Font(UITheme.FONT_FAMILY, bold ? Font.BOLD : Font.PLAIN, fontSize));
        return label;
    }

    /**
     * Create a title label (large, bold, centered)
     */
    public static JLabel createTitleLabel(String text) {
        return createLabel(text, UITheme.FONT_LARGE, true);
    }

    /**
     * Create a subtitle label (medium size, regular)
     */
    public static JLabel createSubtitleLabel(String text) {
        return createLabel(text, UITheme.FONT_MEDIUM, false);
    }

    /**
     * Create a section header label
     */
    public static JLabel createSectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 20));
        label.setForeground(new Color(0x333333));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
    
    // ==================== FEATURE PANELS (WITH DATAFACADE) ====================
    
    /**
     * Create a DashboardPanel with DataFacade dependency
     */
    public static DashboardPanel createDashboardPanel(JFrame parentFrame, DataFacade dataFacade) {
        return new DashboardPanel(parentFrame, dataFacade);
    }
    
    /**
     * Create a TransactionsPanel with DataFacade dependency
     */
    public static TransactionsPanel createTransactionsPanel(JFrame parentFrame, DataFacade dataFacade) {
        return new TransactionsPanel(parentFrame, dataFacade);
    }
    
    /**
     * Create a BudgetsPanel with DataFacade dependency
     */
    public static BudgetsPanel createBudgetsPanel(JFrame parentFrame, DataFacade dataFacade) {
        return new BudgetsPanel(parentFrame, dataFacade);
    }
    
    /**
     * Create a SettingsPanel with DataFacade dependency
     */
    public static SettingsPanel createSettingsPanel(JFrame parentFrame, DataFacade dataFacade) {
        return new SettingsPanel(parentFrame, dataFacade);
    }
    
    /**
     * Create a ChartPanel for pie charts
     */
    public static ChartPanel createPieChartPanel(String title, java.util.Map<String, Double> data) {
        return new ChartPanel(title, data);
    }
    
    /**
     * Create a ChartPanel for bar/trend charts
     */
    public static ChartPanel createBarChartPanel(String title, 
                                                  java.util.Map<String, com.mycompany.labopr.data.AnalyticsData.MonthlyData> data) {
        return new ChartPanel(title, data, true);
    }
    
    // ==================== COMPOSITE PANELS ====================
    
    /**
     * Create a CompositePanel with specified layout
     */
    public static CompositePanel createCompositePanel(LayoutManager layout) {
        return new CompositePanel(layout);
    }
    
    /**
     * Create a MetricCardComponent
     */
    public static MetricCardComponent createMetricCard(String label, double value, Color accentColor) {
        return new MetricCardComponent(label, value, accentColor);
    }
    
    /**
     * Create a MetricCardComponent for percentage values
     */
    public static MetricCardComponent createPercentageMetricCard(String label, double value, Color accentColor) {
        return new MetricCardComponent(label, value, accentColor, true);
    }
    
    // ==================== UTILITY PANELS ====================
    
    /**
     * Create a section panel with title (used in settings and other areas)
     */
    public static JPanel createSectionPanel(String title) {
        JPanel panel = createCardPanel(800);
        
        JLabel titleLabel = createSectionHeader(title);
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(15));
        
        return panel;
    }
    
    /**
     * Create a field row panel (label + field component)
     */
    public static JPanel createFieldRow(String labelText, JComponent field) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        label.setForeground(new Color(0x333333));
        label.setPreferredSize(new Dimension(120, 25));
        
        if (field instanceof JTextField) {
            field.setPreferredSize(new Dimension(300, 30));
        } else if (field instanceof JComboBox) {
            field.setPreferredSize(new Dimension(200, 30));
        }
        
        row.add(label);
        row.add(field);
        
        return row;
    }

    /**
     * Create a button row panel (for dialog buttons)
     */
    public static JPanel createButtonRow(JButton... buttons) {
        JPanel row = createFlowPanel(FlowLayout.RIGHT, 10, 0);
        for (JButton button : buttons) {
            row.add(button);
        }
        return row;
    }

    /**
     * Create a centered button panel
     */
    public static JPanel createCenteredButtonPanel(JButton button) {
        JPanel panel = createFlowPanel(FlowLayout.CENTER);
        panel.add(button);
        return panel;
    }
    
    /**
     * Create a top category card for analytics
     */
    public static JPanel createTopCategoryCard(int rank, String category, double amount, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor, 2),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        card.setPreferredSize(new Dimension(220, 90));
        
        JLabel rankLabel = new JLabel("#" + rank);
        rankLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        rankLabel.setForeground(accentColor);
        rankLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel categoryLabel = new JLabel(category);
        categoryLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        categoryLabel.setForeground(Color.DARK_GRAY);
        categoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel amountLabel = new JLabel("₱" + String.format("%,.2f", amount));
        amountLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 18));
        amountLabel.setForeground(Color.BLACK);
        amountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(rankLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(categoryLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(amountLabel);
        
        return card;
    }

    /**
     * Create a scroll pane with themed styling
     */
    public static JScrollPane createScrollPane(Component view) {
        JScrollPane scrollPane = new JScrollPane(view);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(UITheme.PRIMARY_GREEN);
        scrollPane.setBorder(null);
        return scrollPane;
    }

    /**
     * Create a spacer component (vertical)
     */
    public static Component createVerticalSpacer(int height) {
        return Box.createVerticalStrut(height);
    }

    /**
     * Create a spacer component (horizontal)
     */
    public static Component createHorizontalSpacer(int width) {
        return Box.createHorizontalStrut(width);
    }

    /**
     * Create a glue component (vertical)
     */
    public static Component createVerticalGlue() {
        return Box.createVerticalGlue();
    }

    /**
     * Create a glue component (horizontal)
     */
    public static Component createHorizontalGlue() {
        return Box.createHorizontalGlue();
    }
}
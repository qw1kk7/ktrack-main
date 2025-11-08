package com.mycompany.labopr.ui.panels;

import com.mycompany.labopr.data.DataFacade;
import com.mycompany.labopr.data.AnalyticsData;
import com.mycompany.labopr.observer.PanelObserver;
import com.mycompany.labopr.observer.Refreshable;
import com.mycompany.labopr.ui.factories.ButtonFactory;
import com.mycompany.labopr.ui.factories.PanelFactory;
import com.mycompany.labopr.ui.composite.CompositePanel;
import com.mycompany.labopr.ui.composite.MetricCardComponent;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * Refactored DashboardPanel using ButtonFactory and PanelFactory
 * Displays financial overview with metrics and charts
 */
public class DashboardPanel extends JPanel implements Refreshable, UITheme.ThemeChangeListener {
    
    private final JFrame parentFrame;
    private final DataFacade dataFacade;
    
    // UI Components
    private JPanel headerPanel;
    private CompositePanel metricsPanel;
    private JPanel chartsPanel;
    private JScrollPane scrollPane;
    
    // Metric cards
    private MetricCardComponent balanceCard;
    private MetricCardComponent incomeCard;
    private MetricCardComponent expensesCard;
    private MetricCardComponent savingsRateCard;
    
    // Charts
    private ChartPanel expensesChart;
    private ChartPanel incomeChart;
    
    public DashboardPanel(JFrame parentFrame, DataFacade dataFacade) {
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
        
        // Metrics section
        metricsPanel = createMetricsPanel();
        mainContainer.add(metricsPanel.getPanel());
        mainContainer.add(PanelFactory.createVerticalSpacer(30));
        
        // Charts section
        chartsPanel = createChartsPanel();
        mainContainer.add(chartsPanel);
        
        // Wrap in scroll pane
        scrollPane = PanelFactory.createScrollPane(mainContainer);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Create header with title and refresh button
     */
    private JPanel createHeader() {
        JPanel header = PanelFactory.createBorderPanel();
        
        // Title
        JLabel titleLabel = PanelFactory.createSectionHeader("Dashboard");
        titleLabel.setForeground(UITheme.TEXT_COLOR);
        header.add(titleLabel, BorderLayout.WEST);
        
        // Refresh button
        JButton refreshBtn = ButtonFactory.createSmallButton("Refresh");
        refreshBtn.addActionListener(e -> refreshData());
        
        JPanel buttonPanel = PanelFactory.createFlowPanel(FlowLayout.RIGHT);
        buttonPanel.add(refreshBtn);
        header.add(buttonPanel, BorderLayout.EAST);
        
        return header;
    }
    
    /**
     * Create metrics panel with financial cards using Composite Pattern
     */
    private CompositePanel createMetricsPanel() {
        CompositePanel composite = PanelFactory.createCompositePanel(new GridLayout(1, 4, 20, 0));
        composite.setBackground(UITheme.PRIMARY_GREEN);
        composite.setOpaque(false);
        
        // Create metric cards
        balanceCard = PanelFactory.createMetricCard("Current Balance", 0.0, new Color(0x4CAF50));
        incomeCard = PanelFactory.createMetricCard("Total Income", 0.0, new Color(0x2196F3));
        expensesCard = PanelFactory.createMetricCard("Total Expenses", 0.0, new Color(0xFF5722));
        savingsRateCard = PanelFactory.createPercentageMetricCard("Savings Rate", 0.0, new Color(0x9C27B0));
        
        // Add cards to composite
        composite.addChild(balanceCard);
        composite.addChild(incomeCard);
        composite.addChild(expensesCard);
        composite.addChild(savingsRateCard);
        
        return composite;
    }
    
    /**
     * Create charts panel
     */
    private JPanel createChartsPanel() {
        JPanel chartsContainer = PanelFactory.createGridPanel(1, 2, 20, 0);
        chartsContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        
        // Initialize empty charts
        expensesChart = PanelFactory.createPieChartPanel("Expenses by Category", Map.of());
        incomeChart = PanelFactory.createPieChartPanel("Income by Category", Map.of());
        
        chartsContainer.add(expensesChart);
        chartsContainer.add(incomeChart);
        
        return chartsContainer;
    }
    
    @Override
    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Get financial summary
                AnalyticsData.FinancialSummary summary = dataFacade.getFinancialSummary();
                
                // Update metric cards
                balanceCard.setValue(summary.currentBalance);
                incomeCard.setValue(summary.totalIncome);
                expensesCard.setValue(summary.totalExpenses);
                savingsRateCard.setValue(summary.savingsRate);
                
                // Update metrics panel
                metricsPanel.update();
                
                // Update charts
                updateCharts();
                
                revalidate();
                repaint();
                
            } catch (Exception e) {
                System.err.println("Error refreshing dashboard: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    /**
     * Update chart data
     */
    private void updateCharts() {
        // Get chart data from DataFacade
        Map<String, Double> expensesData = dataFacade.getExpensesByCategory();
        Map<String, Double> incomeData = dataFacade.getIncomeByCategory();
        
        // Remove old charts
        Component parent = chartsPanel.getParent();
        if (parent != null) {
            parent.remove(chartsPanel);
        }
        
        // Create new charts with updated data
        chartsPanel = PanelFactory.createGridPanel(1, 2, 20, 0);
        chartsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        
        expensesChart = PanelFactory.createPieChartPanel("Expenses by Category", expensesData);
        incomeChart = PanelFactory.createPieChartPanel("Income by Category", incomeData);
        
        chartsPanel.add(expensesChart);
        chartsPanel.add(incomeChart);
        
        if (parent != null) {
            parent.add(chartsPanel);
        }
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
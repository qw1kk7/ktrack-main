package com.mycompany.labopr.ui.factories;

import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Enhanced ButtonFactory with additional button variants
 * Centralized button creation for consistent styling across the application
 */
public class ButtonFactory {

    // Hover colors
    private static final Color LIGHT_HOVER_COLOR = Color.decode("#cfffba");
    private static final Color DARK_HOVER_COLOR = Color.LIGHT_GRAY;

    /**
     * Create a standard rounded button with theme styling
     */
    public static JButton createRoundedButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), UITheme.BUTTON_RADIUS, UITheme.BUTTON_RADIUS);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBackground(UITheme.BUTTON_BG);
        btn.setForeground(UITheme.BUTTON_TEXT);
        btn.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, UITheme.FONT_BUTTON));
        btn.setPreferredSize(UITheme.ACTION_BUTTON_SIZE);
        btn.setMaximumSize(UITheme.ACTION_BUTTON_SIZE);
        
        addHoverEffect(btn, UITheme.BUTTON_BG);
        
        return btn;
    }

    /**
     * Create a rounded button with custom size
     */
    public static JButton createRoundedButton(String text, int width, int height) {
        JButton btn = createRoundedButton(text);
        Dimension customSize = new Dimension(width, height);
        btn.setPreferredSize(customSize);
        btn.setMaximumSize(customSize);
        return btn;
    }

    /**
     * Create a navigation button for header/navigation bars
     */
    public static JButton createNavButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBackground(UITheme.BUTTON_BG);
        btn.setForeground(UITheme.isDarkMode() ? Color.BLACK : UITheme.BUTTON_TEXT);
        btn.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, UITheme.FONT_NAV));
        btn.setPreferredSize(UITheme.NAV_BUTTON_SIZE);
        
        addHoverEffect(btn, UITheme.BUTTON_BG);
        
        return btn;
    }

    /**
     * Create a themed button (primary or secondary styling)
     */
    public static JButton createThemedButton(String text, boolean isPrimary) {
        JButton btn = createRoundedButton(text);
        
        if (!isPrimary) {
            // Secondary button styling
            btn.setBackground(Color.WHITE);
            btn.setForeground(UITheme.isDarkMode() ? Color.BLACK : new Color(0x7ed957));
            btn.setBorder(BorderFactory.createLineBorder(UITheme.BUTTON_BG, 2));
        }
        
        return btn;
    }

    /**
     * Create a small action button (for tables, cards, etc.)
     */
    public static JButton createSmallButton(String text) {
        return createRoundedButton(text, 100, 35);
    }

    /**
     * Create an icon button with tooltip
     */
    public static JButton createIconButton(Icon icon, String tooltip) {
        JButton btn = new JButton(icon) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBackground(UITheme.BUTTON_BG);
        btn.setToolTipText(tooltip);
        btn.setPreferredSize(new Dimension(40, 40));
        
        addHoverEffect(btn, UITheme.BUTTON_BG);
        
        return btn;
    }

    /**
     * Create the dark mode toggle button
     */
    public static JButton createDarkModeButton() {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        updateDarkModeButtonAppearance(btn);
        
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 12));
        btn.setPreferredSize(UITheme.DARKMODE_BUTTON_SIZE);
        btn.setMaximumSize(UITheme.DARKMODE_BUTTON_SIZE);
        
        Color originalBg = btn.getBackground();
        addHoverEffect(btn, originalBg);
        
        btn.addActionListener(e -> {
            UITheme.toggleDarkMode();
            updateDarkModeButtonAppearance(btn);
            Color newOriginalBg = btn.getBackground();
            addHoverEffect(btn, newOriginalBg);
        });
        
        return btn;
    }

    /**
     * Create a sidebar navigation button
     */
    public static JButton createSidebarButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        btn.setPreferredSize(new Dimension(200, 50));
        btn.setMaximumSize(new Dimension(200, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        addHoverEffect(btn, Color.WHITE);
        
        return btn;
    }

    /**
     * Create a danger/delete button (red styling)
     */
    public static JButton createDangerButton(String text) {
        JButton btn = createRoundedButton(text);
        btn.setBackground(new Color(0xff4444));
        btn.setForeground(Color.WHITE);
        addHoverEffect(btn, new Color(0xff4444));
        return btn;
    }

    /**
     * Create a success/confirm button (green styling)
     */
    public static JButton createSuccessButton(String text) {
        JButton btn = createRoundedButton(text);
        btn.setBackground(new Color(0x4CAF50));
        btn.setForeground(Color.WHITE);
        addHoverEffect(btn, new Color(0x4CAF50));
        return btn;
    }

    // ==================== PRIVATE HELPER METHODS ====================

    private static void updateDarkModeButtonAppearance(JButton btn) {
        if (UITheme.isDarkMode()) {
            btn.setText("Light Mode");
            btn.setBackground(UITheme.LIGHT_BUTTON_BG);
            btn.setForeground(Color.BLACK);
        } else {
            btn.setText("Dark Mode");
            btn.setBackground(Color.DARK_GRAY);
            btn.setForeground(Color.WHITE);
        }
    }
    
    private static void addHoverEffect(JButton btn, Color originalBg) {
        // Remove existing mouse listeners to avoid duplicates
        for (MouseAdapter adapter : btn.getListeners(MouseAdapter.class)) {
            btn.removeMouseListener(adapter);
        }
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                Color hoverColor = UITheme.isDarkMode() ? DARK_HOVER_COLOR : LIGHT_HOVER_COLOR;
                btn.setBackground(hoverColor);
                btn.setForeground(Color.BLACK);
                btn.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(originalBg);
                
                // Restore original text color based on button type and theme
                if (btn.getText().equals("Dark Mode")) {
                    btn.setForeground(Color.WHITE);
                } else if (btn.getText().equals("Light Mode")) {
                    btn.setForeground(Color.BLACK);
                } else {
                    if (UITheme.isDarkMode()) {
                        btn.setForeground(Color.BLACK);
                    } else {
                        btn.setForeground(UITheme.BUTTON_TEXT);
                    }
                }
                btn.repaint();
            }
        });
    }
    
    /**
     * Update button appearance when theme changes
     */
    public static void updateButtonForThemeChange(JButton btn) {
        if (btn.getText().equals("Dark Mode") || btn.getText().equals("Light Mode")) {
            return;
        }
        
        boolean isNavButton = btn.getPreferredSize().equals(UITheme.NAV_BUTTON_SIZE);
        
        Color newBg;
        Color newFg;
        
        if (isNavButton) {
            newBg = UITheme.isDarkMode() ? Color.WHITE : UITheme.BUTTON_BG;
            newFg = UITheme.isDarkMode() ? Color.BLACK : UITheme.BUTTON_TEXT;
        } else {
            newBg = UITheme.BUTTON_BG;
            newFg = UITheme.isDarkMode() ? Color.BLACK : UITheme.BUTTON_TEXT;
        }
        
        btn.setBackground(newBg);
        btn.setForeground(newFg);
        
        addHoverEffect(btn, newBg);
        btn.repaint();
    }
}
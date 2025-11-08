package com.mycompany.labopr.ui.dialogs;

import com.mycompany.labopr.database.DatabaseDAO;
import com.mycompany.labopr.views.Landing;
import com.mycompany.labopr.ui.builders.DialogBuilder;
import com.mycompany.labopr.ui.factories.ButtonFactory;
import com.mycompany.labopr.ui.theme.UITheme;

import javax.swing.*;
import java.awt.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Refactored AuthDialogs using DialogBuilder pattern
 * Provides consistent dialog creation for login and signup functionality
 */
public class AuthDialogs {

    // -------------------- LOGIN --------------------
    public static void handleLogin(JFrame parent) {
        JPanel contentPanel = DialogBuilder.createStyledPanel();
        
        // Username field
        JTextField usernameField = new JTextField(20);
        contentPanel.add(DialogBuilder.createFieldRow("Username:", usernameField));
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Password field
        JPasswordField passwordField = new JPasswordField(20);
        contentPanel.add(DialogBuilder.createFieldRow("Password:", passwordField));
        contentPanel.add(Box.createVerticalStrut(20));
        
        // Info label
        JLabel infoLabel = new JLabel("Enter your credentials to login");
        infoLabel.setForeground(UITheme.TEXT_COLOR);
        infoLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.ITALIC, 12));
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(infoLabel);
        
        // Create buttons
        JButton loginBtn = ButtonFactory.createRoundedButton("Login");
        loginBtn.setPreferredSize(new Dimension(120, 40));
        
        JButton cancelBtn = ButtonFactory.createRoundedButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(120, 40));
        
        // Build and show dialog
        JDialog dialog = new DialogBuilder(parent, "Login")
            .size(450, 300)
            .modal(true)
            .content(contentPanel)
            .buttons(cancelBtn, loginBtn)
            .theme(UITheme.LIGHTER_PRIMARY_GREEN)
            .build();
        
        // Button actions
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a username.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String passwordHash = hashPassword(password);
            Integer userId = DatabaseDAO.getInstance().authenticateUser(username, passwordHash);
            
            if (userId != null) {
                DatabaseDAO.setCurrentUserId(userId);
                JOptionPane.showMessageDialog(dialog, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                parent.dispose();
                new Landing().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(dialog, "Invalid username or password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        // Enter key support
        passwordField.addActionListener(e -> loginBtn.doClick());
        
        dialog.setVisible(true);
    }

    // -------------------- SIGN UP --------------------
    public static void handleSignUp(JFrame parent) {
        JPanel contentPanel = DialogBuilder.createStyledPanel();
        
        // Username field
        JTextField usernameField = new JTextField(20);
        contentPanel.add(DialogBuilder.createFieldRow("Choose Username:", usernameField));
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Password field
        JPasswordField passwordField = new JPasswordField(20);
        contentPanel.add(DialogBuilder.createFieldRow("Choose Password:", passwordField));
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Confirm password field
        JPasswordField confirmPasswordField = new JPasswordField(20);
        contentPanel.add(DialogBuilder.createFieldRow("Confirm Password:", confirmPasswordField));
        contentPanel.add(Box.createVerticalStrut(20));
        
        // Info label
        JLabel infoLabel = new JLabel("Create a new account to get started");
        infoLabel.setForeground(UITheme.TEXT_COLOR);
        infoLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.ITALIC, 12));
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(infoLabel);
        
        // Create buttons
        JButton signUpBtn = ButtonFactory.createRoundedButton("Sign Up");
        signUpBtn.setPreferredSize(new Dimension(120, 40));
        
        JButton cancelBtn = ButtonFactory.createRoundedButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(120, 40));
        
        // Build and show dialog
        JDialog dialog = new DialogBuilder(parent, "Sign Up")
            .size(450, 400)
            .modal(true)
            .content(contentPanel)
            .buttons(cancelBtn, signUpBtn)
            .theme(UITheme.LIGHTER_PRIMARY_GREEN)
            .build();
        
        // Button actions
        signUpBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            // Validation
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a username.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (username.length() < 3) {
                JOptionPane.showMessageDialog(dialog, "Username must be at least 3 characters.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (password.length() < 6) {
                JOptionPane.showMessageDialog(dialog, "Password must be at least 6 characters.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(dialog, "Passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check if username exists
            if (DatabaseDAO.getInstance().userExists(username)) {
                JOptionPane.showMessageDialog(dialog, "Username already exists! Please choose another.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Create user
            String passwordHash = hashPassword(password);
            boolean success = DatabaseDAO.getInstance().createUser(username, passwordHash);
            
            if (success) {
                JOptionPane.showMessageDialog(dialog, "Sign up successful! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to create account. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        // Enter key support
        confirmPasswordField.addActionListener(e -> signUpBtn.doClick());
        
        dialog.setVisible(true);
    }

    // -------------------- PASSWORD HASHING --------------------
    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
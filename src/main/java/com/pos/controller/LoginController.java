package com.pos.controller;

import com.pos.util.DBConnection;
import com.pos.view.LoginView;
import com.pos.view.ItemView;
import com.pos.view.InvoiceView;
import com.pos.view.HistoryView;
import javax.swing.*;
import java.sql.*;
import java.awt.*;

public class LoginController {
    private LoginView view;

    public LoginController(LoginView view) {
        this.view = view;
    }

    public void login(String username, String password) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?")) {
            ps.setString(1, username);
            ps.setString(2, password); // In production, hash passwords
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                view.dispose();
                // Open main dashboard or ItemView
                JFrame dashboard = new JFrame("POS Dashboard");
                dashboard.setSize(600, 400);
                dashboard.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                dashboard.setLocationRelativeTo(null);
                JPanel panel = new JPanel(new FlowLayout());
                JButton itemButton = new JButton("Item Management");
                JButton invoiceButton = new JButton("Create Invoice");
                JButton historyButton = new JButton("Invoice History");
                JButton toggleThemeButton = new JButton("Toggle Theme");
                itemButton.setFont(new Font("Arial", Font.BOLD, 18));
                invoiceButton.setFont(new Font("Arial", Font.BOLD, 18));
                historyButton.setFont(new Font("Arial", Font.BOLD, 18));
                toggleThemeButton.setFont(new Font("Arial", Font.BOLD, 18));
                panel.add(itemButton);
                panel.add(invoiceButton);
                panel.add(historyButton);
                panel.add(toggleThemeButton);
                dashboard.add(panel);
                itemButton.addActionListener(e -> { java.util.Objects.requireNonNull(e); new ItemView(new ItemController(new ItemView(null))).setVisible(true); });
                invoiceButton.addActionListener(e -> { java.util.Objects.requireNonNull(e); new InvoiceView(new InvoiceController(new InvoiceView(null))).setVisible(true); });
                historyButton.addActionListener(e -> { java.util.Objects.requireNonNull(e); new HistoryView(new HistoryController(new HistoryView(null))).setVisible(true); });
                toggleThemeButton.addActionListener(e -> { java.util.Objects.requireNonNull(e); com.pos.util.ThemeManager.toggleTheme(); });
                dashboard.setVisible(true);
            } else {
                view.showError("Invalid credentials");
            }
        } catch (SQLException e) {
            view.showError("Database error: " + e.getMessage());
        }
    }
}
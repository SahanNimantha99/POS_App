package com.pos.view;

import com.pos.controller.HistoryController;
import com.pos.util.ThemeManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HistoryView extends JFrame {
    private JTable historyTable = new JTable();
    private JTextField fromDate = new JTextField("YYYY-MM-DD", 10),
            toDate = new JTextField("YYYY-MM-DD", 10), invSearch = new JTextField(20);
    private JButton searchButton = new JButton("Search"), viewButton = new JButton("View Details"),
            cancelButton = new JButton("Cancel Invoice");
    private HistoryController controller;

    public HistoryView(HistoryController controller) {
        this.controller = controller;
        setTitle("Invoice History");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top: Search
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Search Invoices"));
        topPanel.add(new JLabel("From Date:"));
        topPanel.add(fromDate);
        topPanel.add(new JLabel("To Date:"));
        topPanel.add(toDate);
        topPanel.add(new JLabel("Invoice #:"));
        topPanel.add(invSearch);
        topPanel.add(searchButton);
        searchButton.setFont(new Font("Arial", Font.BOLD, 16));

        // Center: Table
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Invoice #", "Date", "Billing Type", "Total", "Status"}, 0);
        historyTable.setModel(model);
        JScrollPane tableScroll = new JScrollPane(historyTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Invoice History"));

        // Bottom: Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.add(viewButton);
        bottomPanel.add(cancelButton);
        viewButton.setFont(new Font("Arial", Font.BOLD, 16));
        cancelButton.setFont(new Font("Arial", Font.BOLD, 16));

        add(topPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        searchButton.addActionListener(e -> controller.searchInvoices(fromDate.getText(), toDate.getText(), invSearch.getText()));
        viewButton.addActionListener(e -> controller.viewDetails());
        cancelButton.addActionListener(e -> controller.cancelInvoice());
        historyTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) controller.viewDetails();
            }
        });

        ThemeManager.updateTheme();
        controller.loadInvoices();
    }

    public void populateTable(DefaultTableModel model) {
        historyTable.setModel(model);
    }

    public int getSelectedInvoiceId() {
        int row = historyTable.getSelectedRow();
        return row >= 0 ? (int) historyTable.getValueAt(row, 0) : -1;
    }

    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
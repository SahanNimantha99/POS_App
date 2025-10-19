package com.pos.view;

import com.pos.controller.InvoiceController;
import com.pos.model.InvoiceItem;
import com.pos.util.ThemeManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;

public class InvoiceView extends JFrame {
    private JComboBox<String> categorySearch = new JComboBox<>(new String[]{"All", "Electronics", "Clothing", "Food"}),
            billingType = new JComboBox<>(new String[]{"Retail", "Wholesale"});
    private JTextField itemSearch = new JTextField(20), codeSearch = new JTextField(20), quantityField = new JTextField(5);
    private JButton addItemButton = new JButton("Add to Invoice"), saveButton = new JButton("Save Invoice");
    private JTable invoiceTable = new JTable();
    private JLabel subtotalLabel = new JLabel("Subtotal: 0.00"), grandTotalLabel = new JLabel("Grand Total: 0.00");
    private JTextField discountField = new JTextField("0", 10);
    private InvoiceController controller;

    public InvoiceView(InvoiceController controller) {
        this.controller = controller;
        setTitle("Create Invoice");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top: Search and Add
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Add Item"));
        topPanel.add(new JLabel("Category:"));
        topPanel.add(categorySearch);
        topPanel.add(new JLabel("Item Name:"));
        topPanel.add(itemSearch);
        topPanel.add(new JLabel("Code:"));
        topPanel.add(codeSearch);
        topPanel.add(new JLabel("Quantity:"));
        topPanel.add(quantityField);
        topPanel.add(addItemButton);
        addItemButton.setFont(new Font("Arial", Font.BOLD, 20));

        // Center: Table
        DefaultTableModel model = new DefaultTableModel(
                new String[] { "Item ID", "Name", "Quantity", "Price", "Total" }, 0);
        invoiceTable.setModel(model);
        JScrollPane tableScroll = new JScrollPane(invoiceTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Invoice Items"));

        // Bottom: Totals
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        bottomPanel.add(new JLabel("Billing Type:"), gbc);
        gbc.gridx = 1;
        bottomPanel.add(billingType, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        bottomPanel.add(new JLabel("Discount:"), gbc);
        gbc.gridx = 1;
        bottomPanel.add(discountField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        bottomPanel.add(subtotalLabel, gbc);
        gbc.gridx = 1;
        bottomPanel.add(grandTotalLabel, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        bottomPanel.add(saveButton, gbc);
        saveButton.setFont(new Font("Arial", Font.BOLD, 20));

        add(topPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        addItemButton.addActionListener(e -> controller.addItemToInvoice(
                (String) categorySearch.getSelectedItem(), itemSearch.getText(), codeSearch.getText(),
                parseInt(quantityField.getText())));
        saveButton.addActionListener(e -> controller.saveInvoice(parseDouble(discountField.getText())));
        billingType.addActionListener(e -> controller.updatePrices());
        discountField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                controller.calculateTotals(parseDouble(discountField.getText()));
            }
        });

        // Keyboard Shortcuts
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "newInvoice");
        getRootPane().getActionMap().put("newInvoice", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.clearInvoice();
            }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "saveInvoice");
        getRootPane().getActionMap().put("saveInvoice", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.saveInvoice(parseDouble(discountField.getText()));
            }
        });

        ThemeManager.updateTheme();
    }
    
    // Add getter for discountField
    public String getDiscountField() {
        return discountField.getText();
    }

    public void updateTable(List<InvoiceItem> items) {
        DefaultTableModel model = (DefaultTableModel) invoiceTable.getModel();
        model.setRowCount(0);
        for (InvoiceItem item : items) {
            model.addRow(new Object[]{item.getItemId(), controller.getItemName(item.getItemId()),
                    item.getQuantity(), item.getPrice(), item.getTotal()});
        }
    }

    public void updateTotals(double subtotal, double grandTotal) {
        subtotalLabel.setText(String.format("Subtotal: %.2f", subtotal));
        grandTotalLabel.setText(String.format("Grand Total: %.2f", grandTotal));
    }

    public void clearFields() {
        itemSearch.setText("");
        codeSearch.setText("");
        quantityField.setText("");
        categorySearch.setSelectedIndex(0);
        discountField.setText("0");
        ((DefaultTableModel) invoiceTable.getModel()).setRowCount(0);
        updateTotals(0, 0);
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
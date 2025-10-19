package com.pos.controller;

import com.pos.model.Invoice;
import com.pos.model.InvoiceItem;
import com.pos.model.Item;
import com.pos.util.DBConnection;
import com.pos.view.InvoiceView;
import com.pos.view.PrintPreviewDialog;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InvoiceController {
    private InvoiceView view;
    private Invoice invoice;
    private List<InvoiceItem> invoiceItems = new ArrayList<>();
    private double subtotal = 0.0;

    public InvoiceController(InvoiceView view) {
        this.view = view;
    }

    public void addItemToInvoice(String category, String name, String code, int quantity) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM items WHERE (category = ? OR ? = 'All') AND (name LIKE ? OR code LIKE ?) AND status = 'Active'")) {
            String likeQuery = "%" + (name.isEmpty() ? code : name) + "%";
            ps.setString(1, category);
            ps.setString(2, category);
            ps.setString(3, likeQuery);
            ps.setString(4, likeQuery);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Item item = new Item(rs.getString("name"), rs.getString("image_path"), rs.getString("code"),
                        rs.getDouble("cost"), rs.getDouble("wholesale_price"), rs.getDouble("retail_price"),
                        rs.getDouble("label_price"), rs.getDouble("credit_price"), rs.getString("category"),
                        rs.getString("status"));
                item.setId(rs.getInt("id"));
                double price = invoice.getBillingType().equals("Retail") ? item.getRetailPrice() : item.getWholesalePrice();
                double total = price * quantity;
                InvoiceItem invoiceItem = new InvoiceItem(0, 0, item.getId(), quantity, price, total);
                invoiceItems.add(invoiceItem);
                subtotal += total;
                view.updateTable(invoiceItems);
                view.updateTotals(subtotal, subtotal);
            } else {
                view.showError("Item not found or inactive");
            }
        } catch (SQLException e) {
            view.showError("Error adding item: " + e.getMessage());
        }
    }

    public void saveInvoice(double discount) {
        if (invoiceItems.isEmpty()) {
            view.showError("No items in invoice");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            String invoiceNumber = "INV-" + System.currentTimeMillis();
            String date = LocalDate.now().toString();
            String billingType = (String) invoice.getBillingType();
            double grandTotal = subtotal - discount;

            // Insert Invoice
            PreparedStatement psInvoice = conn.prepareStatement(
                    "INSERT INTO invoices (invoice_number, date, billing_type, subtotal, discount, grand_total, status) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            psInvoice.setString(1, invoiceNumber);
            psInvoice.setString(2, date);
            psInvoice.setString(3, billingType);
            psInvoice.setDouble(4, subtotal);
            psInvoice.setDouble(5, discount);
            psInvoice.setDouble(6, grandTotal);
            psInvoice.setString(7, "Active");
            psInvoice.executeUpdate();
            ResultSet rs = psInvoice.getGeneratedKeys();
            int invoiceId = rs.next() ? rs.getInt(1) : -1;

            // Insert Invoice Items
            PreparedStatement psItems = conn.prepareStatement(
                    "INSERT INTO invoice_items (invoice_id, item_id, quantity, price, total) VALUES (?, ?, ?, ?, ?)");
            for (InvoiceItem item : invoiceItems) {
                psItems.setInt(1, invoiceId);
                psItems.setInt(2, item.getItemId());
                psItems.setInt(3, item.getQuantity());
                psItems.setDouble(4, item.getPrice());
                psItems.setDouble(5, item.getTotal());
                psItems.executeUpdate();
            }

            Invoice invoice = new Invoice(invoiceId, invoiceNumber, date, billingType, "Active",
                    subtotal, discount, grandTotal, new ArrayList<>(invoiceItems));
            view.showMessage("Invoice saved successfully!");
            new PrintPreviewDialog(view, invoice).setVisible(true);
            clearInvoice();
        } catch (SQLException e) {
            view.showError("Error saving invoice: " + e.getMessage());
        }
    }

    public void updatePrices() {
        subtotal = 0.0;
        String billingType = (String) invoice.getBillingType();
        try (Connection conn = DBConnection.getConnection()) {
            for (InvoiceItem item : invoiceItems) {
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM items WHERE id = ?");
                ps.setInt(1, item.getItemId());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    double price = billingType.equals("Retail") ? rs.getDouble("retail_price") : rs.getDouble("wholesale_price");
                    item.setPrice(price);
                    item.setTotal(price * item.getQuantity());
                    subtotal += item.getTotal();
                }
            }
            view.updateTable(invoiceItems);
            view.updateTotals(subtotal, subtotal - parseDouble(view.getDiscountField()));
        } catch (SQLException e) {
            view.showError("Error updating prices: " + e.getMessage());
        }
    }

    public void calculateTotals(double discount) {
        view.updateTotals(subtotal, subtotal - discount);
    }

    public void clearInvoice() {
        invoiceItems.clear();
        subtotal = 0.0;
        view.clearFields();
    }

    public String getItemName(int itemId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT name FROM items WHERE id = ?")) {
            ps.setInt(1, itemId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString("name") : "Unknown";
        } catch (SQLException e) {
            return "Error";
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
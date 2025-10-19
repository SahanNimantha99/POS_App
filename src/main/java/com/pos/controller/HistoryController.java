package com.pos.controller;

import com.pos.model.Invoice;
import com.pos.model.InvoiceItem;
import com.pos.util.DBConnection;
import com.pos.view.HistoryView;
import com.pos.view.PrintPreviewDialog;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class HistoryController {
    private HistoryView view;

    public HistoryController(HistoryView view) {
        this.view = view;
    }

    public void loadInvoices() {
        List<Invoice> invoices = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM invoices")) {
            while (rs.next()) {
                Invoice invoice = new Invoice(rs.getInt("id"), rs.getString("invoice_number"),
                        rs.getString("date"), rs.getString("billing_type"), rs.getString("status"),
                        rs.getDouble("subtotal"), rs.getDouble("discount"), rs.getDouble("grand_total"), null);
                invoices.add(invoice);
            }
        } catch (SQLException e) {
            view.showError("Error loading invoices: " + e.getMessage());
        }
        updateTable(invoices);
    }

    public void searchInvoices(String fromDate, String toDate, String invoiceNumber) {
        List<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT * FROM invoices WHERE 1=1";
        if (!fromDate.equals("YYYY-MM-DD") && !fromDate.isEmpty()) {
            sql += " AND date >= ?";
        }
        if (!toDate.equals("YYYY-MM-DD") && !toDate.isEmpty()) {
            sql += " AND date <= ?";
        }
        if (!invoiceNumber.isEmpty()) {
            sql += " AND invoice_number LIKE ?";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (!fromDate.equals("YYYY-MM-DD") && !fromDate.isEmpty()) {
                ps.setString(paramIndex++, fromDate);
            }
            if (!toDate.equals("YYYY-MM-DD") && !toDate.isEmpty()) {
                ps.setString(paramIndex++, toDate);
            }
            if (!invoiceNumber.isEmpty()) {
                ps.setString(paramIndex, "%" + invoiceNumber + "%");
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Invoice invoice = new Invoice(rs.getInt("id"), rs.getString("invoice_number"),
                        rs.getString("date"), rs.getString("billing_type"), rs.getString("status"),
                        rs.getDouble("subtotal"), rs.getDouble("discount"), rs.getDouble("grand_total"), null);
                invoices.add(invoice);
            }
        } catch (SQLException e) {
            view.showError("Search error: " + e.getMessage());
        }
        updateTable(invoices);
    }

    public void viewDetails() {
        int id = view.getSelectedInvoiceId();
        if (id == -1) {
            view.showError("Select an invoice to view");
            return;
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM invoices WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                List<InvoiceItem> items = new ArrayList<>();
                PreparedStatement psItems = conn.prepareStatement("SELECT * FROM invoice_items WHERE invoice_id = ?");
                psItems.setInt(1, id);
                ResultSet rsItems = psItems.executeQuery();
                while (rsItems.next()) {
                    items.add(new InvoiceItem(rsItems.getInt("id"), rsItems.getInt("invoice_id"),
                            rsItems.getInt("item_id"), rsItems.getInt("quantity"),
                            rsItems.getDouble("price"), rsItems.getDouble("total")));
                }
                Invoice invoice = new Invoice(rs.getInt("id"), rs.getString("invoice_number"),
                        rs.getString("date"), rs.getString("billing_type"), rs.getString("status"),
                        rs.getDouble("subtotal"), rs.getDouble("discount"), rs.getDouble("grand_total"), items);
                new PrintPreviewDialog(view, invoice).setVisible(true);
            }
        } catch (SQLException e) {
            view.showError("Error loading invoice: " + e.getMessage());
        }
    }

    public void cancelInvoice() {
        int id = view.getSelectedInvoiceId();
        if (id == -1) {
            view.showError("Select an invoice to cancel");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(view, "Cancel invoice?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE invoices SET status = 'Cancelled' WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                view.showMessage("Invoice cancelled successfully!");
                loadInvoices();
            } catch (SQLException e) {
                view.showError("Error cancelling invoice: " + e.getMessage());
            }
        }
    }

    private void updateTable(List<Invoice> invoices) {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Invoice #", "Date", "Billing Type", "Total", "Status"}, 0);
        for (Invoice invoice : invoices) {
            model.addRow(new Object[]{invoice.getId(), invoice.getInvoiceNumber(), invoice.getDate(),
                    invoice.getBillingType(), invoice.getGrandTotal(), invoice.getStatus()});
        }
        view.populateTable(model);
    }
}
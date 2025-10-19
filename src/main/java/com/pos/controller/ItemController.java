package com.pos.controller;

import com.pos.model.Item;
import com.pos.util.DBConnection;
import com.pos.util.Validator;
import com.pos.view.ItemView;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class ItemController {
    private ItemView view;

    public ItemController(ItemView view) {
        this.view = view;
    }

    public void addOrUpdateItem(Item item, boolean isEdit, int editItemId) {
        if (!Validator.validateItemFields(item.getName(), item.getCode(), String.valueOf(item.getCost()),
                String.valueOf(item.getWholesalePrice()), String.valueOf(item.getRetailPrice()),
                String.valueOf(item.getLabelPrice()), String.valueOf(item.getCreditPrice()), item.getCategory())) {
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            String sql = isEdit ?
                    "UPDATE items SET name=?, image_path=?, code=?, cost=?, wholesale_price=?, retail_price=?, " +
                            "label_price=?, credit_price=?, category=?, status=? WHERE id=?" :
                    "INSERT INTO items (name, image_path, code, cost, wholesale_price, retail_price, " +
                            "label_price, credit_price, category, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, item.getName());
            ps.setString(2, item.getImagePath());
            ps.setString(3, item.getCode());
            ps.setDouble(4, item.getCost());
            ps.setDouble(5, item.getWholesalePrice());
            ps.setDouble(6, item.getRetailPrice());
            ps.setDouble(7, item.getLabelPrice());
            ps.setDouble(8, item.getCreditPrice());
            ps.setString(9, item.getCategory());
            ps.setString(10, item.getStatus());
            if (isEdit) ps.setInt(11, editItemId);
            ps.executeUpdate();
            view.showMessage("Item " + (isEdit ? "updated" : "added") + " successfully!");
            view.clearFields();
            loadItems();
        } catch (SQLException e) {
            view.showError("Error saving item: " + e.getMessage());
        }
    }

    public void searchItems(String query) {
        List<Item> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM items WHERE name LIKE ? OR code LIKE ? OR category LIKE ?")) {
            String likeQuery = "%" + query + "%";
            ps.setString(1, likeQuery);
            ps.setString(2, likeQuery);
            ps.setString(3, likeQuery);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(new Item(rs.getString("name"), rs.getString("image_path"), rs.getString("code"),
                        rs.getDouble("cost"), rs.getDouble("wholesale_price"), rs.getDouble("retail_price"),
                        rs.getDouble("label_price"), rs.getDouble("credit_price"), rs.getString("category"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            view.showError("Search error: " + e.getMessage());
        }
        updateTable(items);
    }

    public void editSelectedItem() {
        int id = view.getSelectedItemId();
        if (id == -1) {
            view.showError("Select an item to edit");
            return;
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM items WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Item item = new Item(rs.getString("name"), rs.getString("image_path"), rs.getString("code"),
                        rs.getDouble("cost"), rs.getDouble("wholesale_price"), rs.getDouble("retail_price"),
                        rs.getDouble("label_price"), rs.getDouble("credit_price"), rs.getString("category"),
                        rs.getString("status"));
                item.setId(rs.getInt("id"));
                view.setFieldsForEdit(item);
            }
        } catch (SQLException e) {
            view.showError("Error loading item: " + e.getMessage());
        }
    }

    public void deleteSelectedItem() {
        int id = view.getSelectedItemId();
        if (id == -1) {
            view.showError("Select an item to delete");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(view, "Delete item?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM items WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                view.showMessage("Item deleted successfully!");
                loadItems();
            } catch (SQLException e) {
                view.showError("Error deleting item: " + e.getMessage());
            }
        }
    }

    public void loadItems() {
        List<Item> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM items")) {
            while (rs.next()) {
                Item item = new Item(rs.getString("name"), rs.getString("image_path"), rs.getString("code"),
                        rs.getDouble("cost"), rs.getDouble("wholesale_price"), rs.getDouble("retail_price"),
                        rs.getDouble("label_price"), rs.getDouble("credit_price"), rs.getString("category"),
                        rs.getString("status"));
                item.setId(rs.getInt("id"));
                items.add(item);
            }
        } catch (SQLException e) {
            view.showError("Error loading items: " + e.getMessage());
        }
        updateTable(items);
    }

    private void updateTable(List<Item> items) {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Code", "Cost", "Wholesale", "Retail", "Category", "Status"}, 0);
        for (Item item : items) {
            model.addRow(new Object[]{item.getId(), item.getName(), item.getCode(), item.getCost(),
                    item.getWholesalePrice(), item.getRetailPrice(), item.getCategory(), item.getStatus()});
        }
        view.populateTable(model);
    }
}
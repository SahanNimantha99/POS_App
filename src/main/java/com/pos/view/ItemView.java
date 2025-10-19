package com.pos.view;

import com.pos.controller.ItemController;
import com.pos.model.Item;
import com.pos.util.ThemeManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;

public class ItemView extends JFrame {
    private JTextField nameField = new JTextField(20), codeField = new JTextField(20),
            costField = new JTextField(10), wsPriceField = new JTextField(10),
            retPriceField = new JTextField(10), labPriceField = new JTextField(10),
            credPriceField = new JTextField(10);
    private JComboBox<String> categoryCombo = new JComboBox<>(new String[]{"Electronics", "Clothing", "Food"});
    private JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Active", "Inactive"});
    private JButton addButton = new JButton("Add Item"), browseImage = new JButton("Browse Image"),
            searchButton = new JButton("Search"), editButton = new JButton("Edit"), deleteButton = new JButton("Delete");
    private JTextField searchField = new JTextField(20);
    private JTable itemTable = new JTable();
    private String imagePath;
    private ItemController controller;
    private boolean isEditMode = false;
    private int editItemId = -1;

    public ItemView(ItemController controller) {
        this.controller = controller;
        setTitle("Item Management");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Add Panel
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBorder(BorderFactory.createTitledBorder("Add/Edit Item"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; addPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; addPanel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; addPanel.add(new JLabel("Code:"), gbc);
        gbc.gridx = 1; addPanel.add(codeField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; addPanel.add(new JLabel("Cost:"), gbc);
        gbc.gridx = 1; addPanel.add(costField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; addPanel.add(new JLabel("Wholesale Price:"), gbc);
        gbc.gridx = 1; addPanel.add(wsPriceField, gbc);
        gbc.gridx = 0; gbc.gridy = 4; addPanel.add(new JLabel("Retail Price:"), gbc);
        gbc.gridx = 1; addPanel.add(retPriceField, gbc);
        gbc.gridx = 0; gbc.gridy = 5; addPanel.add(new JLabel("Label Price:"), gbc);
        gbc.gridx = 1; addPanel.add(labPriceField, gbc);
        gbc.gridx = 0; gbc.gridy = 6; addPanel.add(new JLabel("Credit Price:"), gbc);
        gbc.gridx = 1; addPanel.add(credPriceField, gbc);
        gbc.gridx = 0; gbc.gridy = 7; addPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; addPanel.add(categoryCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 8; addPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; addPanel.add(statusCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 9; addPanel.add(new JLabel("Image:"), gbc);
        gbc.gridx = 1; addPanel.add(browseImage, gbc);
        gbc.gridx = 0; gbc.gridy = 10; gbc.gridwidth = 2; addPanel.add(addButton, gbc);

        addButton.setFont(new Font("Arial", Font.BOLD, 18));
        browseImage.setFont(new Font("Arial", Font.BOLD, 16));

        // Table Panel
        JScrollPane tableScroll = new JScrollPane(itemTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Items"));

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(editButton);
        searchPanel.add(deleteButton);
        searchButton.setFont(new Font("Arial", Font.BOLD, 16));
        editButton.setFont(new Font("Arial", Font.BOLD, 16));
        deleteButton.setFont(new Font("Arial", Font.BOLD, 16));

        // Layout
        add(addPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(searchPanel, BorderLayout.SOUTH);

        // Listeners
        addButton.addActionListener(e -> controller.addOrUpdateItem(getItemFromFields(), isEditMode, editItemId));
        browseImage.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                imagePath = fc.getSelectedFile().getPath();
            }
        });
        searchButton.addActionListener(e -> controller.searchItems(searchField.getText()));
        editButton.addActionListener(e -> controller.editSelectedItem());
        deleteButton.addActionListener(e -> controller.deleteSelectedItem());
        itemTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) controller.editSelectedItem();
            }
        });

        // Keyboard Shortcuts
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "newItem");
        getRootPane().getActionMap().put("newItem", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                clearFields();
                isEditMode = false;
                editItemId = -1;
            }
        });

        ThemeManager.updateTheme();
        controller.loadItems();
    }

    public Item getItemFromFields() {
        return new Item(nameField.getText(), imagePath, codeField.getText(),
                parseDouble(costField.getText()), parseDouble(wsPriceField.getText()),
                parseDouble(retPriceField.getText()), parseDouble(labPriceField.getText()),
                parseDouble(credPriceField.getText()), (String) categoryCombo.getSelectedItem(),
                (String) statusCombo.getSelectedItem());
    }

    public void setFieldsForEdit(Item item) {
        isEditMode = true;
        editItemId = item.getId();
        nameField.setText(item.getName());
        codeField.setText(item.getCode());
        costField.setText(String.valueOf(item.getCost()));
        wsPriceField.setText(String.valueOf(item.getWholesalePrice()));
        retPriceField.setText(String.valueOf(item.getRetailPrice()));
        labPriceField.setText(String.valueOf(item.getLabelPrice()));
        credPriceField.setText(String.valueOf(item.getCreditPrice()));
        categoryCombo.setSelectedItem(item.getCategory());
        statusCombo.setSelectedItem(item.getStatus());
        imagePath = item.getImagePath();
    }

    public void populateTable(DefaultTableModel model) {
        itemTable.setModel(model);
    }

    public int getSelectedItemId() {
        int row = itemTable.getSelectedRow();
        return row >= 0 ? (int) itemTable.getValueAt(row, 0) : -1;
    }

    public void clearFields() {
        nameField.setText("");
        codeField.setText("");
        costField.setText("");
        wsPriceField.setText("");
        retPriceField.setText("");
        labPriceField.setText("");
        credPriceField.setText("");
        categoryCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        imagePath = null;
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
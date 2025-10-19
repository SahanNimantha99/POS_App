package com.pos.util;

import javax.swing.JOptionPane;

public class Validator {
    public static boolean validateItemFields(String name, String code, String cost, String wsPrice,
                                            String retPrice, String labPrice, String credPrice, String cat) {
        if (name.isEmpty() || code.isEmpty() || cost.isEmpty() || wsPrice.isEmpty() ||
            retPrice.isEmpty() || labPrice.isEmpty() || credPrice.isEmpty() || cat.isEmpty()) {
            JOptionPane.showMessageDialog(null, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            Double.parseDouble(cost);
            Double.parseDouble(wsPrice);
            Double.parseDouble(retPrice);
            Double.parseDouble(labPrice);
            Double.parseDouble(credPrice);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Prices must be numbers!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
}
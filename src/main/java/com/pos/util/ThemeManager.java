package com.pos.util;

import javax.swing.*;
import java.awt.*;

public class ThemeManager {
    private static boolean isDarkMode = false;

    public static void toggleTheme() {
        isDarkMode = !isDarkMode;
        updateTheme();
    }

    public static void updateTheme() {
        Color bg = isDarkMode ? Color.DARK_GRAY : Color.WHITE;
        Color fg = isDarkMode ? Color.WHITE : Color.BLACK;
        UIManager.put("Panel.background", bg);
        UIManager.put("Label.foreground", fg);
        UIManager.put("TextField.background", bg);
        UIManager.put("TextField.foreground", fg);
        UIManager.put("Button.background", isDarkMode ? new Color(70, 70, 70) : Color.LIGHT_GRAY);
        UIManager.put("Button.foreground", fg);
        for (Window window : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(window);
        }
    }

    public static Color getBackground() { return isDarkMode ? Color.DARK_GRAY : Color.WHITE; }
    public static Color getForeground() { return isDarkMode ? Color.WHITE : Color.BLACK; }
}
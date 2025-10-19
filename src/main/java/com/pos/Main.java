package com.pos;

import com.pos.util.ThemeManager;
import com.pos.view.LoginView;
import com.pos.controller.LoginController;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ThemeManager.updateTheme();
            LoginView loginView = new LoginView();
            LoginController controller = new LoginController(loginView);
            loginView.setController(controller);
            loginView.setVisible(true);
        });
    }
}
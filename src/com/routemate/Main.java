package com.routemate;

import com.routemate.dao.DatabaseConnection;
import com.routemate.ui.LoginFrame;
import com.routemate.ui.UITheme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        DatabaseConnection.initializeDatabase();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            UITheme.applyThemeDefaults();
            new LoginFrame().setVisible(true);
        });
    }
}

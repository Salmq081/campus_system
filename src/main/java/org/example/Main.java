package org.example;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // the default look is fine too
        }
        SampleData.load();
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}

package org.example;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        UiStyle.install();
        SampleData.load();
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}

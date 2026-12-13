package ems;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        // Run Swing UI on Event Dispatch Thread (Best Practice)
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
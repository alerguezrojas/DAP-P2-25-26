package parte2;

import parte2.ui.MainFrame;

import javax.swing.*;

public class MainParte2 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}

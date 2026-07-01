package dev.lzzgabriel.javagraph;

import javax.swing.*;

public class App {

    static void main() throws UnsupportedLookAndFeelException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");

        SwingUtilities.invokeLater(() -> new GraphFrame().start());
    }

}

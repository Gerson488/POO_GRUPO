package tetris;

import javax.swing.SwingUtilities;

public class Tetris {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuEntrada menu = new MenuEntrada();
            menu.setVisible(true);
        });
    }
}
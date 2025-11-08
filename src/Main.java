import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Selectie frame = new Selectie();
            frame.setVisible(true);
        });
    }
}
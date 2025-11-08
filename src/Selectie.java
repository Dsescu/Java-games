import javax.swing.*;
import java.awt.*;

public class Selectie extends JFrame {

    public Selectie() {
        setTitle("Selecteaza jocul");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 1, 10, 10)); // 4 butoane pe verticală

        JButton cc = createButton("Candy Crush", new Color(255, 182, 193));
        JButton tt = createButton("X si 0", new Color(173, 216, 230));
        JButton ttt = createButton("X si 0 - 2 jucatori", new Color(144, 238, 144));
        JButton joc2 = createButton("2048", new Color(195, 177, 225));

        cc.addActionListener(e -> launchcc());
        tt.addActionListener(e -> launchtt());
        ttt.addActionListener(e -> launchttt());
        joc2.addActionListener(e -> launchjoc2());
        panel.add(cc);
        panel.add(tt);
        panel.add(ttt);
        panel.add(joc2);

        add(panel);
    }

    private JButton createButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 20));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return b;
    }

    private void launchcc() {
        new CandyCrush();
    }

    private void launchtt(){
        new tictactoe();
    }
    private void launchttt() {
        new tictac();
    }

    private void launchjoc2() {
        SwingUtilities.invokeLater(() -> {
            joc_2048 joc = new joc_2048();
            joc.setVisible(true);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Selectie frame = new Selectie();
            frame.setVisible(true);
        });
    }
}

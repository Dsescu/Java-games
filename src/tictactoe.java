import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class tictactoe extends JFrame implements ActionListener {
    private final JButton[][] b = new JButton[3][3];
    private boolean x = false; // false = O, true = X
    private boolean incepeCalculatorul = true; // alternează cine începe

    public tictactoe() {
        setTitle("Tic Tac Toe");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 3));
        init();
        setVisible(true);

        // Start primul joc (O = calculatorul)
        if (incepeCalculatorul) {
            make_move();
            x = true;
        }
    }

    private void init() {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++) {
                b[i][j] = create_b();
                add(b[i][j]);
            }
    }

    private JButton create_b() {
        JButton b1 = new JButton("");
        b1.setFont(new Font("Arial", Font.BOLD, 60));
        b1.setFocusPainted(false);
        b1.addActionListener(this);
        return b1;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton b1 = (JButton) e.getSource();
        if (!b1.getText().equals("")) return;

        if (x) {
            b1.setText("X");
            x = false;
            if (!isFull()) {
                if (win()) {
                    rezultat("Ai castigat!");
                    reset();
                    return;
                }
            } else {
                rezultat("Remiza");
                reset();
                return;
            }
        } else {
            return; // Dacă nu e rândul jucătorului, ignorăm click-ul
        }

        if (!x) {
            make_move();
            x = true;
            if (!isFull()) {
                if (win()) {
                    rezultat("Ai pierdut!");
                    reset();
                    return;
                }
            } else {
                rezultat("Remiza");
                reset();
                return;
            }
        }
    }

    private void make_move() {
        int x = -1, y = -1;
        int s = Integer.MIN_VALUE;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (b[i][j].getText().equals("")) {
                    b[i][j].setText("O");
                    int scor = evaluare(false);
                    b[i][j].setText("");
                    if (scor >= s) {
                        x = i;
                        y = j;
                        s = scor;
                    }
                }
            }
        }

        if (x != -1 && y != -1) {
            b[x][y].setText("O");
        }
    }

    private int evaluare(boolean v) {
        if (win()) {
            return v ? -1 : 1;
        }
        if (isFull()) return 0;

        int val = v ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (b[i][j].getText().equals("")) {
                    b[i][j].setText(v ? "O" : "X");
                    int crt = evaluare(!v);
                    b[i][j].setText("");
                    val = v ? Math.max(val, crt) : Math.min(val, crt);
                }
            }
        }
        return val;
    }

    private boolean isFull() {
        for (JButton[] row : b)
            for (JButton b1 : row)
                if (b1.getText().equals("")) return false;
        return true;
    }

    private void reset() {
        for (JButton[] row : b)
            for (JButton b1 : row)
                b1.setText("");

        // se alternează cine începe
        incepeCalculatorul = !incepeCalculatorul;
        x = !incepeCalculatorul;

        if (incepeCalculatorul) {
            make_move();
            x = true;
        }
    }

    private boolean win() {
        return linii() || coloane() || diagonale();
    }

    private boolean linii() {
        for (int i = 0; i < 3; i++)
            if (verif_linie(b[i][0], b[i][1], b[i][2])) return true;
        return false;
    }

    private boolean coloane() {
        for (int i = 0; i < 3; i++)
            if (verif_linie(b[0][i], b[1][i], b[2][i])) return true;
        return false;
    }

    private boolean diagonale() {
        return verif_linie(b[0][0], b[1][1], b[2][2]) || verif_linie(b[0][2], b[1][1], b[2][0]);
    }

    private boolean verif_linie(JButton b0, JButton b1, JButton b2) {
        String t0 = b0.getText(), t1 = b1.getText(), t2 = b2.getText();
        return !t0.equals("") && t0.equals(t1) && t1.equals(t2);
    }

    private void rezultat(String r) {
        JOptionPane.showMessageDialog(this, r);
    }

    public static void main(String[] args) {
        new tictactoe();
    }
}

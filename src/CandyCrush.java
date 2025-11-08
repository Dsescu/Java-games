import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class CandyCrush extends JFrame {
    private final ImageIcon[] poze = new ImageIcon[6];
    private final Color[] culori = new Color[6];
    private final JButton[][] butoane = new JButton[8][10];
    private final JLabel afisaj = new JLabel();

    private int selectieX = -1, selectieY = -1;
    private int punctaj = 0, mutariRamase = 30;

    private static final Random random = new Random();

    public CandyCrush() {
        configurareInterfata();
        incarcaResurse();
        genereazaTabla();
        verificaValidari();
    }

    private void configurareInterfata() {
        setTitle("Candy Crush");
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        afisaj.setPreferredSize(new Dimension(80, 80));
        afisaj.setFont(new Font("Arial", Font.BOLD, 20));
        afisaj.setText("   Scor: " + punctaj + "         Mutări: " + mutariRamase);
        add(afisaj, BorderLayout.NORTH);

        JPanel tablaPanel = new JPanel(new GridLayout(8, 10));
        add(tablaPanel, BorderLayout.CENTER);

        for (int linie = 0; linie < 8; linie++) {
            for (int coloana = 0; coloana < 10; coloana++) {
                butoane[linie][coloana] = new JButton();
                tablaPanel.add(butoane[linie][coloana]);
            }
        }

        setVisible(true);
    }

    private void incarcaResurse() {

        try {
            poze[0] = new ImageIcon(getClass().getResource("/f1.jpg"));
            poze[1] = new ImageIcon(getClass().getResource("/f2.jpg"));
            poze[2] = new ImageIcon(getClass().getResource("/f3.jpg"));
            poze[3] = new ImageIcon(getClass().getResource("/f4.jpg"));
            poze[4] = new ImageIcon(getClass().getResource("/f5.jpg"));
            poze[5] = new ImageIcon(getClass().getResource("/f6.jpg"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea imaginilor. Verifică resursele!", "Eroare", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        culori[0] = Color.WHITE;
        culori[1] = Color.WHITE;
        culori[2] = Color.WHITE;
        culori[3] = Color.WHITE;
        culori[4] = Color.WHITE;
        culori[5] = Color.WHITE;
    }

    private void genereazaTabla() {
        for (int linie = 0; linie < 8; linie++) {
            for (int coloana = 0; coloana < 10; coloana++) {
                int indice = random.nextInt(6);
                JButton buton = butoane[linie][coloana];
                buton.setActionCommand(String.valueOf(indice));
                buton.setBackground(culori[indice]);
                buton.setIcon(poze[indice]);
                buton.setOpaque(true);
                buton.setBorderPainted(false);
                buton.addActionListener(new Mutare());
            }
        }
    }

    private void schimbaButoane(int x1, int y1, int x2, int y2) {
        String temp = butoane[x2][y2].getActionCommand();
        butoane[x2][y2].setActionCommand(butoane[x1][y1].getActionCommand());
        butoane[x1][y1].setActionCommand(temp);

        Color tempCuloare = butoane[x2][y2].getBackground();
        butoane[x2][y2].setBackground(butoane[x1][y1].getBackground());
        butoane[x1][y1].setBackground(tempCuloare);

        Icon tempIcon = butoane[x2][y2].getIcon();
        butoane[x2][y2].setIcon(butoane[x1][y1].getIcon());
        butoane[x1][y1].setIcon(tempIcon);
    }

    private void verificaValidari() {
        boolean modificari = false;

        for (int linie = 0; linie < 8; linie++) {
            for (int coloana = 0; coloana < 8; coloana++) {
                if (coloana + 2 < 10 &&
                        butoane[linie][coloana].getActionCommand().equals(butoane[linie][coloana + 1].getActionCommand()) &&
                        butoane[linie][coloana].getActionCommand().equals(butoane[linie][coloana + 2].getActionCommand())) {
                    modificari = true;
                    actualizeazaCelula(linie, coloana);
                    actualizeazaCelula(linie, coloana + 1);
                    actualizeazaCelula(linie, coloana + 2);
                    punctaj += 15;
                }
            }
        }

        for (int coloana = 0; coloana < 10; coloana++) {
            for (int linie = 0; linie < 6; linie++) {
                if (linie + 2 < 8 &&
                        butoane[linie][coloana].getActionCommand().equals(butoane[linie + 1][coloana].getActionCommand()) &&
                        butoane[linie][coloana].getActionCommand().equals(butoane[linie + 2][coloana].getActionCommand())) {
                    modificari = true;
                    actualizeazaCelula(linie, coloana);
                    actualizeazaCelula(linie + 1, coloana);
                    actualizeazaCelula(linie + 2, coloana);
                    punctaj += 15;
                }
            }
        }

        if (modificari) verificaValidari();

        afisaj.setText("   Scor: " + punctaj + "         Mutări: " + mutariRamase);
    }

    private void actualizeazaCelula(int linie, int coloana) {
        int indiceNou = random.nextInt(6);
        butoane[linie][coloana].setActionCommand(String.valueOf(indiceNou));
        butoane[linie][coloana].setBackground(culori[indiceNou]);
        butoane[linie][coloana].setIcon(poze[indiceNou]);
    }

    private class Mutare implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent eveniment) {
            for (int linie = 0; linie < 8; linie++) {
                for (int coloana = 0; coloana < 10; coloana++) {
                    if (eveniment.getSource() == butoane[linie][coloana]) {
                        if (selectieX == -1 && selectieY == -1) {
                            selectieX = linie;
                            selectieY = coloana;
                        } else {
                            if (suntAdiacente(selectieX, selectieY, linie, coloana)) {
                                schimbaButoane(selectieX, selectieY, linie, coloana);
                                verificaValidari();
                                mutariRamase--;

                                if (mutariRamase == 0) {
                                    int optiune = JOptionPane.showConfirmDialog(null, "Scorul tău este: " + punctaj + ". Dorești să începi un joc nou?", "Joc Terminat", JOptionPane.YES_NO_OPTION);
                                    if (optiune == JOptionPane.YES_OPTION) {
                                        new CandyCrush();
                                        dispose();
                                    } else {
                                        System.exit(0);
                                    }
                                }
                                selectieX = -1;
                                selectieY = -1;
                            } else {
                                selectieX = -1;
                                selectieY = -1;
                            }
                        }
                        afisaj.setText("   Scor: " + punctaj + "         Mutări: " + mutariRamase);
                    }
                }
            }
        }

        private boolean suntAdiacente(int x1, int y1, int x2, int y2) {
            return (Math.abs(x1 - x2) + Math.abs(y1 - y2)) == 1;
        }
    }

    public static void main(String[] args) {
        new CandyCrush();
    }
}

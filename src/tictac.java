import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class tictac extends JFrame implements ActionListener {
   private final JButton[][] b=new JButton[3][3];
   private boolean x=true;

   public tictac() {
       setTitle("Tic Tac Toe - prieteni");
       setSize(400,400);
       setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       setLayout(new GridLayout(3,3));
       init();
       setVisible(true);


   }

   private void set_frame() {
       setTitle("Tic Tac Toe  ");
       setSize(400,400);
       setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       setLayout(new GridLayout(3,3));
       setVisible(true);
   }

    private void init() {
       for(int i=0;i<3;i++)
           for(int j=0;j<3;j++)
           {
               b[i][j]=create_b();
               add(b[i][j]);
           }
    }

    private JButton create_b() {
       JButton b1=new JButton("");
       b1.setFont(new Font("Arial",Font.BOLD,60));
       b1.setFocusPainted(false);
       b1.addActionListener(this);
       return b1;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
       JButton b1=(JButton)e.getSource();
       if(!b1.getText().equals("")) return;

        b1.setText(x?"X":"O");

       if(win()) {
           if(x)
           {
               rezultat("X castiga!");
               reset();
               return ;
           }
           else {
               rezultat("O castiga!");
               reset();
               return ;
           }
       }
       else if(isFull())
       {
           rezultat("Remiza");
           reset();
           return ;
       }
        x=!x;

    }

    private boolean isFull() {
       for(JButton[] i: b)
       {
           for(JButton b1: i){
               if(b1.getText().equals(""))
                   return false;
           }
       }
       return true;
    }

    private void reset() {
        for(JButton[] i: b)
        {
            for(JButton b1: i){
                b1.setText("");
            }
        }
        x=true;
    }

    private boolean win() {
       return linii() || coloane() || diagonale();
    }

    private boolean linii() {
       for(int i=0;i<3;i++)
       {
           if(verif_linie(b[i][0],b[i][1],b[i][2]))
           {
               return true;
           }
       }
        return false;
    }

    private boolean coloane() {
        for(int i=0;i<3;i++)
        {
            if(verif_linie(b[0][i],b[1][i],b[2][i]))
            {
                return true;
            }
        }
        return false;
    }

    private boolean diagonale() {
       return verif_linie(b[0][0],b[1][1],b[2][2]) || verif_linie(b[0][2],b[1][1],b[2][0]);
    }

    private boolean verif_linie(JButton b0, JButton b1, JButton b2) {
       String t0=b0.getText();
       String t1=b1.getText();
       String t2=b2.getText();
       return !t0.equals("") && t0.equals(t1) && t1.equals(t2);
    }

    private void rezultat(String r) {
       JOptionPane.showMessageDialog(this,r);
    }

    public static void main(String[] args) {
        new tictac();
    }
}

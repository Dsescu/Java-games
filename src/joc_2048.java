import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class joc_2048 extends JFrame {
    private static final int grid_s=5;
    private static final int patrat_s=100;
    private static final int spatiu =10;
    private static final Font font=new Font("Arial",Font.BOLD,24);

    private final Patrat[][] grid;
    private boolean made_move;
    private boolean game_over;

    public joc_2048() {
        grid=new Patrat[grid_s][grid_s];
        setTitle("2048");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(grid_s*patrat_s +(grid_s +1)*spatiu,grid_s*patrat_s +(grid_s +1)*spatiu+50);
        setLocationRelativeTo(null);
        setResizable(false);

        initializare();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if(!game_over)
                {
                    switch(e.getKeyCode())
                    {
                        case KeyEvent.VK_UP ->mutare(Dir.sus);
                        case KeyEvent.VK_DOWN -> mutare(Dir.jos);
                        case KeyEvent.VK_LEFT -> mutare(Dir.stanga);
                        case KeyEvent.VK_RIGHT -> mutare(Dir.dreapta);
                    }
                }
                repaint();
            }
        });


    }

    private void initializare() {
        for(int i=0;i<grid_s;i++)
            for(int j=0;j<grid_s;j++)
            {
                grid[i][j]=new Patrat();
            }
        add_patrat();
        add_patrat();
    }

    private void add_patrat() {
        List<Point> ptr =new ArrayList<>();//patrate goale
        for(int i=0;i<grid_s;i++)
        {
            for(int j=0;j<grid_s;j++)
            {
                if(grid[i][j].is_empty())
                {
                    ptr.add(new Point(i,j));
                }
            }
        }
        if(!ptr.isEmpty())
        {
            Point pct=ptr.get(new Random().nextInt(ptr.size()));
            grid[pct.x][pct.y].setVal(Math.random() <0.9? 2 :4 );
        }
    }

    private void mutare(Dir d)
    {
        made_move =false;
        switch(d)
        {
            case sus -> mutareSus();
            case jos -> mutareJos();
            case stanga -> mutareStanga();
            case dreapta -> mutareDreapta();
        }
        if(made_move)
        {
            add_patrat();
            if(verif_sfarsit())
            {
                game_over=true;
            }
        }
    }

    private boolean verif_sfarsit() {
        for(int i=0;i<grid_s;i++){
            for(int j=0;j<grid_s;j++){
                if(grid[i][j].is_empty()) return false;
            }
        }
        return true;
    }

    private void mutareSus() {
        for(int j=0;j<grid_s;j++){
            Patrat[] col=new Patrat[grid_s];
            for(int i=0;i<grid_s;i++)
            {
                col[i]=grid[i][j];
            }
            made_move |= combina(col);
            for(int i=0;i<grid_s;i++)
            {
                grid[i][j]=col[i];
            }
        }
    }

    private void mutareJos() {
        for(int j=0;j<grid_s;j++){
            Patrat[] col=new Patrat[grid_s];
            for(int i=0;i<grid_s;i++)
            {
                col[i]=grid[grid_s - 1 - i][j];
            }
            made_move |= combina(col);
            for(int i=0;i<grid_s;i++)
            {
                grid[grid_s - 1 - i][j]=col[i];
            }
        }
    }

    private void mutareStanga() {
        for(int i=0;i<grid_s;i++){
            Patrat[] lin=grid[i];
            made_move |= combina(lin);
        }
    }

    private void mutareDreapta() {
        for(int i=0;i<grid_s;i++){
            Patrat[] lin=new Patrat[grid_s];
            for(int j=0;j<grid_s;j++)
            {
                lin[j]=grid[i][grid_s - 1 - j];
            }
            made_move |= combina(lin);
            for(int j=0;j<grid_s;j++)
            {
                grid[i][grid_s - 1 - j]=lin[j];
            }
        }
    }

    private boolean combina(Patrat[] col) {
        boolean move=false;
        int count=0;
        for(Patrat p:col)
        {
            if(p.getVal()!=0)
            {
                count++;
            }
        }
        int[] val=new int[count];
        int index=0;
        for(Patrat p:col)
        {
            if(p.getVal()!=0){
                val[index]=p.getVal();
                index++;
            }
        }
        List<Integer> valComb=new ArrayList<>();
        for(int i=0;i<val.length;i++)
        {
            if(i<val.length-1&&val[i]==val[i+1])
            {
                valComb.add(val[i]*2);
                i++;
            }
            else valComb.add(val[i]);
        }

        while(valComb.size()<col.length)
        {
            valComb.add(0);
        }
        for(int i=0;i<col.length;i++)
        {
            if(col[i].getVal() != valComb.get(i))
            {
                move=true;
            }
            col[i].setVal(valComb.get(i));
        }
        return move;
    }

    private enum Dir { sus, jos, stanga, dreapta}

    @Override
    public void paint(Graphics g)
    {
        super.paint(g);
        Graphics2D g2=(Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for(int i=0;i<grid_s;i++)
            for(int j=0;j<grid_s;j++)
            {
                int x=spatiu+j*(patrat_s+spatiu);
                int y=spatiu+i*(patrat_s+spatiu)+50;
                grid[i][j].desenare(g2,x,y,patrat_s);
            }
        if(game_over){
            g2.setColor(new Color(100,100,100,100));
            g2.fillRect(0,0,getWidth(),getHeight());
            g2.setColor(Color.white);
            g2.setFont(new Font("Verdana", Font.BOLD, 45));
            g2.drawString("Joc terminat!",100, getHeight()/2);
        }
    }



    private static class Patrat{
        private int val;

        public Patrat() {
            val=0;
        }

        public int getVal() {
            return val;
        }

        public void setVal(int val) {
            this.val = val;
        }

        public boolean is_empty()
        {
            return val==0;
        }

        public void desenare(Graphics2D g, int x, int y, int size){
            g.setColor(val==0? Color.LIGHT_GRAY : culoareaVal());
            g.fillRect(x,y,size,size);

            if(val !=0){
                g.setColor(Color.BLACK);
                g.setFont(font);
                String v=String.valueOf(val);
                FontMetrics fm=g.getFontMetrics(font);
                int latime_txt=fm.stringWidth(v);
                int inaltime_txt= fm.getAscent();
                g.drawString(v,x+(size-latime_txt)/2,y+(size-inaltime_txt)/2-5);
            }

        }

        private Color culoareaVal() {
            return switch(val){
                case 2 -> new Color(0xFF0080);
                case 4 -> new Color(0xFFE4B3);
                case 8 -> new Color(0xFFB5B1);
                case 16 -> new Color(0xFFB4D8);
                case 32 -> new Color(0xA1E9FF);
                case 64 -> new Color(0xB4FFC1);
                case 128 -> new Color(0xFFDF91);
                case 256 -> new Color(0x98FF98);
                case 512 -> new Color(0xFF6961);
                case 1024 -> new Color(0xFFE4D47);
                case 2048 -> new Color(0xFFE9D43);
                default -> Color.GRAY;
//castig la 208??? FFDDC1
            };
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            joc_2048 joc = new joc_2048();
            joc.setVisible(true);
        });
    }

}
